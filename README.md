# Siva’s App Hub

One app that lists all my APK apps, on Android phones and Android TV.
Tap an app to see every version. Download and install from inside the hub.

## How apps show up
The hub reads my GitHub account (Settings > GitHub account, default jacksparow25).
Every public repository that has an APK in a release is listed. Publish a new app
or a new version with AI Handover Box and it appears on the next Refresh. Nothing to add by hand.

## Put it on GitHub (phone only)
1. AI Handover Box > Files > add this zip (or add the files) as a new app folder.
2. Publish & build: name `Sivas-App-Hub`, title `Siva’s App Hub`, version 1.0.0.
3. When the build is green, open the release and install the APK.
4. Then: Updates > Control center > Add control script (adds in-app updates).

## Android TV
- The app has a TV launcher entry and banner. It appears in the TV home row.
- Remote: arrows move, OK opens or downloads, Back goes back.
- First install from the hub: Android asks to allow “Install unknown apps” for this app. Allow it once, press Back, choose Install again.
- To put the APK on a TV the first time: open the GitHub release page in the TV browser, or use “Send files to TV”, or a USB stick.

## Files
- index.html: the whole app.
- native/: small Android code that downloads and opens the installer. If it fails to build, the workflow builds again without it and downloads open the normal way.
- .github/workflows/build.yml: builds the APK (phone and TV). Run workflow, higher version each time.
- capacitor.config.json, package.json, app-config.js, icon.png, tv-banner.png: build files.
- capacitor-bridge.js: added by AI Handover Box when you publish (not in this zip).
