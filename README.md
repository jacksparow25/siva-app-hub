# Siva’s App Hub 1.1.0

One app that lists all my APK apps, on Android phones and Android TV.
Tap an app to see every version. Download and install from inside the hub.

## The list everybody sees
- Auto: every public repo of the GitHub account (default jacksparow25) with an APK in a release.
- Shared: catalog.json in the hub repository (default jacksparow25/Sivas-App-Hub). It adds other accounts, other repos, direct APK links, names, icons, labels, pinned and hidden apps.
- Everybody reads it. Only the owner writes it.

## Owner mode
1. Settings > GitHub token: a token with write access to the hub repository (classic: repo, or fine-grained: Contents read and write).
2. Save. Add and Edit buttons appear. Saving updates catalog.json. Everybody sees it after their next refresh.
3. The same list can be edited in AI Handover Box > Updates > Siva’s App Hub list.
4. catalog.json is created on the first save. Never put a catalog.json in the zip or the publish would overwrite the list.

## Put it on GitHub (phone only)
1. AI Handover Box > Files > add this zip as a new app folder (or replace the old files).
2. Publish & build: name `Sivas-App-Hub`, title `Siva’s App Hub`, version 1.1.0 (higher than the last).
3. Install the APK from the release. Then Updates > Control center > Add control script.

## Android TV
- TV launcher entry and banner. Remote: arrows move, OK opens or downloads, Back goes back.
- First install from the hub: allow “Install unknown apps” for this app once, press Back, choose Install again.
- First time on a TV: open the GitHub release in the TV browser, send the file to the TV, or use a USB stick.

## Files
index.html (the app), native/ (downloads and opens the installer; the build retries without it if it fails),
.github/workflows/build.yml, capacitor.config.json, package.json, app-config.js, icon.png, tv-banner.png.
capacitor-bridge.js is added by AI Handover Box when you publish.
