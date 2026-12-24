# Coldboot Launcher (`coldboot.launcher`)

A local-only, subscription-free Android home-screen launcher (`minSdk 29` / Android 10+) built in Kotlin + Jetpack Compose with pluggable theme renderers.

## Features

- **4 Pluggable Themes** sharing a single immutable `HomeState`:
  - **Minimalist** — AMOLED black, circular battery/clock ring, collapsible app folders, pinned apps, plus customizable font style (`Sans`/`Mono`/`Serif`), text scale, and alignment.
  - **Tactical HUD** — 3 chamfered polygonal cores bound to your 3 app groups, bus connector lines, live telemetry, 4 color palettes, Japanese/English headers, and hardware-accelerated AGSL `RuntimeShader` CRT scanlines + vignette on Android 13+ (Canvas fallback on Android 10–12).
  - **Terminal** — Retro Unix/CLI aesthetic with expandable `~/groups/*` directories and `~/bin` executables.
  - **Paper** — High-contrast daylight / e-ink Swiss editorial theme with automatic light status & navigation bar adaptation.
- **Mindful Focus Tools (100% Local, Zero Extra Permissions):**
  - Mark distraction apps as Mindful (`◷`) for a configurable 3s / 5s / 10s countdown pause.
  - Tracks today’s local launch count per app and how many distractions you paused/aborted today.
  - Optional 1-line **Daily Focus Intention** rendered cleanly across every theme.
- **Fast Navigation & Daily-Driver Utilities:**
  - Swipe up for the A–Z app drawer (with right-edge **alphabet fast-scrubber**, **Recently Launched** quick strip, IME Go, and **Auto-Launch Single Match**).
  - Swipe left for Camera (or any custom app), swipe right for Phone (or any custom app).
  - Tap the clock, date, or battery readout to jump straight to Alarms, Calendar, or Battery Settings.
  - Long-press or tap `⋯` on any app to pin, rename, assign a group, toggle Mindful Delay, bind swipe shortcuts, open **App Info**, or **Uninstall**.
- **Hiragana Script Pad (Built-In Language Learning)** — Complete 46-character offline Gojūon Hiragana drawing pad (accessible via `あ` or embedded directly on the lower Home canvas) inspired by top-rated Kana writing apps:
  - Velocity-sensitive calligraphic brush + haptic feedback.
  - Ghost Trace Guide (highlights the next stroke + start point), Active Recall Quiz Mode, and an interactive **50音 Gojūon Chart** color-coded by Mastery Tier (`New` → `Mastered ★`).
  - On match, reveals your strokes overlaid against the **animated ideal stroke order**, an `S`/`A+`/`A`/`B`/`C` accuracy grade, a visual mnemonic, an example Japanese word, and offline Japanese TTS pronunciation (`🔊`).
- **Offline Auto-Categorize** — One-tap **Auto-Organize** sorts installed apps into Productivity, Comms, and Media using a 4-layer local classifier (curated popular apps + Android system intent capabilities + `ApplicationInfo.category` + keyword fallback), preserving your manual edits by default.
- **JSON Backup & Restore** — Export/import your entire launcher config via Android’s Storage Access Framework with zero storage permissions.
- **Zero Cloud / Zero Subscription** — Everything persists locally via Jetpack DataStore.

## Download Test APK (No PC Needed)

Every push to `main` automatically builds and updates the rolling debug APK release:

- **Direct APK download:** https://github.com/coldbootlaboratories/coldboot-launcher/releases/download/latest-debug/coldboot-launcher-debug.apk
- **Release page:** https://github.com/coldbootlaboratories/coldboot-launcher/releases/tag/latest-debug

Tap the `.apk` on your Android 10+ phone to install, then press Home and select **Coldboot**. Starting with **v0.5.0**, debug builds use a consistent debug signing key so future test APKs install right over your previous build without losing settings or Hiragana mastery progress.

## Build & Install (From Source)

```bash
# Run unit tests and build debug APK
./gradlew testDebugUnitTest assembleDebug

# Install onto a connected Android 10+ device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

After installing, press the Home button (or go to **Settings → Apps → Default apps → Home app**) and select **Coldboot**.
