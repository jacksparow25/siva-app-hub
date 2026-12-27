package __APPID__;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.Base64;
import com.getcapacitor.JSArray;
import java.io.ByteArrayOutputStream;
import java.util.List;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

// Downloads an APK to the app cache with progress, then opens the Android installer.
@CapacitorPlugin(name = "ApkInstaller")
public class ApkInstallerPlugin extends Plugin {
    private volatile boolean cancelled = false;

    private File apkDir() {
        File d = new File(getContext().getCacheDir(), "apk");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    private String clean(String n) {
        return n.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private void emit(long got, long total, long speed) {
        final JSObject d = new JSObject();
        d.put("got", got);
        d.put("total", total);
        d.put("speed", speed);
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                notifyListeners("progress", d);
            }
        });
    }

    @PluginMethod
    public void download(final PluginCall call) {
        final String urlStr = call.getString("url");
        final String nm = call.getString("name");
        if (urlStr == null || nm == null) {
            call.reject("url and name are needed");
            return;
        }
        final String name = clean(nm);
        cancelled = false;
        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection c = null;
                try {
                    File dir = apkDir();
                    File[] old = dir.listFiles();
                    if (old != null) for (File f : old) f.delete();
                    File out = new File(dir, name);
                    c = (HttpURLConnection) new URL(urlStr).openConnection();
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(30000);
                    c.setInstanceFollowRedirects(true);
                    c.setRequestProperty("User-Agent", "SivaAppHub");
                    int code = c.getResponseCode();
                    if (code >= 400) throw new Exception("HTTP " + code);
                    long total = c.getContentLength();
                    InputStream in = c.getInputStream();
                    OutputStream os = new FileOutputStream(out);
                    byte[] buf = new byte[65536];
                    long got = 0, last = System.currentTimeMillis(), lastGot = 0, speed = 0;
                    int n;
                    try {
                        while ((n = in.read(buf)) != -1) {
                            if (cancelled) throw new Exception("cancelled");
                            os.write(buf, 0, n);
                            got += n;
                            long now = System.currentTimeMillis();
                            if (now - last >= 400) {
                                speed = (got - lastGot) * 1000 / (now - last);
                                lastGot = got;
                                last = now;
                                emit(got, total, speed);
                            }
                        }
                    } finally {
                        os.close();
                        in.close();
                    }
                    emit(got, total, speed);
                    JSObject r = new JSObject();
                    r.put("name", name);
                    r.put("size", got);
                    call.resolve(r);
                } catch (Exception e) {
                    File f = new File(apkDir(), name);
                    if (f.exists() && cancelled) f.delete();
                    String m = e.getMessage();
                    call.reject(m == null ? "download failed" : m);
                } finally {
                    if (c != null) c.disconnect();
                }
            }
        }).start();
    }

    @PluginMethod
    public void install(PluginCall call) {
        String nm = call.getString("name");
        if (nm == null) {
            call.reject("name is needed");
            return;
        }
        File f = new File(apkDir(), clean(nm));
        if (!f.exists()) {
            call.reject("The downloaded file is gone. Download it again.");
            return;
        }
        Context ctx = getContext();
        JSObject r = new JSObject();
        if (Build.VERSION.SDK_INT >= 26 && !ctx.getPackageManager().canRequestPackageInstalls()) {
            try {
                Intent s = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.getPackageName()));
                s.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(s);
            } catch (Exception e) {
                // The message in the app explains what to allow.
            }
            r.put("needsPermission", true);
            call.resolve(r);
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", f);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            r.put("started", true);
            call.resolve(r);
        } catch (Exception e) {
            String m = e.getMessage();
            call.reject(m == null ? "cannot open the installer" : m);
        }
    }

    private String iconOf(Drawable d) {
        try {
            int w = 96, h = 96;
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            d.setBounds(0, 0, w, h);
            d.draw(c);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            b.compress(Bitmap.CompressFormat.PNG, 90, bo);
            return "data:image/png;base64," + Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    // Lists the apps the user installed (not system apps) with their real icons.
    @PluginMethod
    public void listApps(final PluginCall call) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    PackageManager pm = getContext().getPackageManager();
                    List<PackageInfo> all = pm.getInstalledPackages(0);
                    JSArray arr = new JSArray();
                    for (PackageInfo p : all) {
                        ApplicationInfo ai = p.applicationInfo;
                        if (ai == null) continue;
                        if ((ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0) continue;
                        if ((ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
                        if (pm.getLaunchIntentForPackage(p.packageName) == null) continue;
                        JSObject o = new JSObject();
                        o.put("pkg", p.packageName);
                        o.put("name", String.valueOf(pm.getApplicationLabel(ai)));
                        o.put("ver", p.versionName == null ? "" : p.versionName);
                        o.put("t", p.lastUpdateTime);
                        o.put("icon", iconOf(pm.getApplicationIcon(ai)));
                        arr.put(o);
                    }
                    JSObject r = new JSObject();
                    r.put("apps", arr);
                    call.resolve(r);
                } catch (Exception e) {
                    String m = e.getMessage();
                    call.reject(m == null ? "could not list apps" : m);
                }
            }
        }).start();
    }

    // Opens Android's own uninstall confirmation for one app.
    @PluginMethod
    public void uninstall(PluginCall call) {
        String pkg = call.getString("pkg");
        if (pkg == null || pkg.length() == 0) {
            call.reject("pkg is needed");
            return;
        }
        try {
            Intent i = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
            call.resolve();
        } catch (Exception e) {
            String m = e.getMessage();
            call.reject(m == null ? "cannot open the uninstaller" : m);
        }
    }

    // Opens one installed app.
    @PluginMethod
    public void launch(PluginCall call) {
        String pkg = call.getString("pkg");
        if (pkg == null || pkg.length() == 0) {
            call.reject("pkg is needed");
            return;
        }
        try {
            Intent i = getContext().getPackageManager().getLaunchIntentForPackage(pkg);
            if (i == null) {
                call.reject("this app cannot be opened");
                return;
            }
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
            call.resolve();
        } catch (Exception e) {
            String m = e.getMessage();
            call.reject(m == null ? "cannot open the app" : m);
        }
    }

    @PluginMethod
    public void cancel(PluginCall call) {
        cancelled = true;
        call.resolve();
    }
}
