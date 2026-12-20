# Handover: Siva’s App Hub
Version 1.1.0. Android APK (Capacitor), phone and Android TV. Single file index.html, plain JavaScript (no libraries, no modules).

## Save tokens
1. Read this file first. Never print the whole index.html. Use grep -n and sed -n A,Bp.
2. Small targeted changes, return the COMPLETE updated file with the same name. Never patches.
3. node --check the inline script. Check every $(id) exists once. Never rename saved keys.

## Must include (do not remove)
- In <head>: script tags app-config.js and capacitor-bridge.js.
- #updCard with updVer updMsg updBarWrap updBar updCheckBtn updInstallBtn updAuto updUrl and .hidden{display:none !important}.
- AI Handover Box writes the aiboxHead script. Never write it or any update-check code. If missing: Push with AI box, then Updates > Control center > Add control script.
- Download dialog ids: dld dlt dlbw dlb dls dlc dlw dlx.
- NEVER ship a catalog.json in the zip. It lives in the hub repo and is written by owner mode or AI box.

## How it works
- loadAll(): reads catalog.json (api, ETag cache), then repos of the owners (local siva_owners + catalog owners), extra catalog repos, releases per repo (only .apk assets), then adds catalog links (linkRepo). Overrides per repo (catalog over): name, icon, label, pin, hide.
- catalog.json: owners[], repos[], links[{id,name,desc,icon,label,pin,hide,versions[{t,url,size,date,notes}]}], over{owner/repo:{name,icon,label,pin,hide}}.
- Owner mode: checkOwn() asks GitHub if the token can push to the hub repo. catMutate(fn) re-reads the file, applies fn, writes it back (sha). edOpen/edSave is the add/edit dialog.
- apps() sorts pinned first, then newest. render() draws tiles. openApp() then drawDetail() show versions.
- Download: dlStart() uses native ApkInstaller (native/ApkInstallerPlugin.java) when available, else dlWeb(), else the browser. The token is only sent to api.github.com.
- TV: detectTv() adds class tv. move() is the D-pad focus finder. goBack() handles Back.
- Build: build.yml patches the manifest for Android TV, adds the plugin, retries the build without the plugin if it fails.

## Saved keys
siva_all siva_catrepo siva_forks siva_hidden siva_http siva_inited siva_owners siva_pre siva_seen siva_stamp siva_token siva_tv

## Ids in index.html
ad dBack dCount dDesc dEdit dGh dIco dLatest dList dName detail dlb dlbw dlc dld dls dlt dlw dlx edDel edDesc edHide edIcon edK0 edK1 edK2 edKind edLabel edName edNotes edPin edSave edT edVal edValL edVer edVers edX edd empty grid hbar hbarw home msg q rf sAcc sApps sBack sCat sForks sOwn sOwners sPre sSave sTok sTv0 sTv1 sTv2 settings st sub updAuto updBar updBarWrap updCard updCheckBtn updInstallBtn updMsg updUrl updVer ver

## Functions in the inline script
esc kb nat natOk jget ago say pretty title dstr hue CATREPO owners hidden showPre showForks api slimRepos slimRel listRepos pool slimCat catNorm linkRepo loadAll rels lastD apps iconHtml badge render drawDetail openApp closePanel drawApps drawOpts openSettings openWeb dl dlMB dlUi dlStart dlNative dlInstall dlWeb detectTv applyTv scope focusables isText move goBack b64 ghw checkOwn ownUi drawAcc catMutate V slugOf edShow edOpen edDone

## Update steps to give me
Share index.html into AI box > replace in the app folder > Publish & build (higher version) > Settings > App updates. Then a 3-line test list.
