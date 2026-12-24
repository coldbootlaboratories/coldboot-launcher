# Coldboot Launcher (`coldboot.launcher`)

A local-only, subscription-free Android home-screen launcher (`minSdk 29` / Android 10+) built in Kotlin + Jetpack Compose with pluggable theme renderers.

## Features

- **3 Pluggable Themes** sharing a single `HomeState`:
  - **Minimalist** — AMOLED black, circular battery/clock ring, collapsible app folders, pinned apps, plus customizable font style (`Sans`/`Mono`/`Serif`), text scale, and alignment.
  - **Tactical HUD** — 3 chamfered polygonal cores bound to your 3 app groups, bus connector lines, live telemetry, 4 color palettes, Japanese/English headers, and CRT scanlines.
  - **Terminal** — Retro Unix/CLI aesthetic with expandable `~/groups/*` directories and `~/bin` executables.
- **Mindful Launch Delay** — Mark distraction apps as Mindful (`◷`) to require a configurable 3s / 5s / 10s pause before opening.
- **Swipe Gestures** — Swipe up for the A–Z app drawer, swipe left for Camera (or any custom app), swipe right for Phone (or any custom app).
- **Auto-Launch Single Match** — Typing in the app drawer immediately launches the app once search narrows to 1 match.
- **Zero Cloud / Zero Subscription** — Everything persists locally via Jetpack DataStore.

## Download Test APK (No PC Needed)

Every push to `main` automatically builds and updates the rolling debug APK release:

- **Direct APK download:** https://github.com/coldbootlaboratories/coldboot-launcher/releases/download/latest-debug/coldboot-launcher-debug.apk
- **Release page:** https://github.com/coldbootlaboratories/coldboot-launcher/releases/tag/latest-debug

Tap the `.apk` on your Android 10+ phone to install, then press Home and select **Coldboot**.

## Build & Install (From Source)

```bash
# Run unit tests and build debug APK
./gradlew testDebugUnitTest assembleDebug

# Install onto a connected Android 10+ device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

After installing, press the Home button (or go to **Settings → Apps → Default apps → Home app**) and select **Coldboot**.
