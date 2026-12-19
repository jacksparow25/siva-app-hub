# Handover: Siva’s App Hub
Version 1.0.0. Android APK (Capacitor), phone and Android TV. Single file index.html, plain JavaScript (no libraries, no ES modules).

## Save tokens
1. Read this file first. Never print the whole index.html. Use grep -n and sed -n A,Bp.
2. Make small targeted changes, return the COMPLETE updated file as a download with the same name. Never patches.
3. Run node --check on the inline script. Check every $(id) exists once.
4. Keep saved data working: never rename saved keys.

## Must include (do not remove)
- In <head>: script tags app-config.js and capacitor-bridge.js.
- Settings card #updCard with updVer updMsg updBarWrap updBar updCheckBtn updInstallBtn updAuto updUrl and .hidden{display:none !important}.
- AI Handover Box writes the aiboxHead script. Never write it or any update-check code. If missing: Push it with AI box, then Updates > Control center > Add control script.
- Download dialog ids: dld dlt dlbw dlb dls dlc dlw dlx.

## How it works
- loadAll(): lists repos of the GitHub owners (users/OWNER/repos), then /releases for each. Only releases with an .apk asset count. ETag cache in siva_http makes refresh cheap.
- apps() sorts by newest release. render() draws tiles; openApp(full_name) opens the versions panel (drawDetail()).
- Download: dlStart() uses the native plugin ApkInstaller (native/ApkInstallerPlugin.java: download with progress, then install) when available, else dlWeb() in-app download, else the browser.
- TV: detectTv() adds class tv. move() is the D-pad focus finder. goBack() handles Back (Capacitor App backButton).
- Build: .github/workflows/build.yml patches the manifest for Android TV (leanback launcher, banner), adds the plugin, and retries the build without the plugin if it fails.

## Saved keys
siva_all siva_forks siva_hidden siva_http siva_inited siva_owners siva_pre siva_seen siva_stamp siva_token siva_tv

## Ids in index.html
dBack dCount dDesc dGh dIco dLatest dList dName detail dlb dlbw dlc dld dls dlt dlw dlx empty grid hbar hbarw home msg q rf sApps sBack sForks sOwners sPre sSave sTok sTv0 sTv1 sTv2 settings st sub updAuto updBar updBarWrap updCard updCheckBtn updInstallBtn updMsg updUrl updVer ver

## Functions in the inline script
esc kb nat natOk jget ago say pretty hue owners hidden showPre showForks api slimRepos slimRel listRepos pool loadAll rels apps iconHtml badge render drawDetail openApp closePanel drawApps drawOpts openSettings openWeb dl dlMB dlUi dlStart dlNative dlInstall dlWeb detectTv applyTv scope focusables isText move goBack

## Update steps to give me
Share index.html into AI box > replace in the app folder > Publish & build (higher version) > Settings > App updates. Then a 3-line test list.
