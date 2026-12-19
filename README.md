# c³ (C-Cube)

Native Android utility app that unifies a **Calculator**, **Calendar** and **Clock** (alarm, stopwatch, timer)
through a shared **Scratchpad Ribbon** ("Smart Time-Block Math"), styled as a Nothing OS–inspired industrial
monochrome UI. 100% Kotlin + Jetpack Compose, MVVM, Room, Coroutines/Flow.
`minSdk 28` (Android 9) · `targetSdk / compileSdk 35`.

## Build
```bash
gradle wrapper --gradle-version 8.9   # once, if gradlew is not present
./gradlew testDebugUnitTest assembleDebug
```
Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk` (installable). Signing, in priority order:
1. Your own key, if `C3_KEYSTORE_PATH`, `C3_KEYSTORE_PASSWORD`, `C3_KEY_ALIAS`, `C3_KEY_PASSWORD` are set.
2. The bundled **dev key** `app/c3-dev.jks` (password `c3devkey`, alias `c3dev`). It is public, so it is for
   sideloading/testing only, never the Play Store. Every build uses the same key, so updates install over each other.
3. The Android debug key, if the dev key file is missing.

Create your own key:
```bash
keytool -genkeypair -v -keystore my-release.jks -alias c3 -keyalg RSA -keysize 2048 -validity 36500
base64 -w0 my-release.jks     # paste into the C3_KEYSTORE_BASE64 repository secret
```
Release builds use R8 (`isMinifyEnabled = true`). If a release build ever misbehaves, set it to `false` in `app/build.gradle.kts`.

### GitHub Actions
`.github/workflows/android-ci.yml` runs on every push/PR: unit tests, debug build, release build, and uploads both APKs
(`c3-app-debug`, `c3-app-release`). To get a **signed** release APK, add repository secrets
`C3_KEYSTORE_BASE64` (base64 of your `.jks`), `C3_KEYSTORE_PASSWORD`, `C3_KEY_ALIAS`, `C3_KEY_PASSWORD`.
If the Gradle wrapper jar is not committed, CI generates it.

## Fonts (optional; the build never depends on them)
Both are open source (SIL OFL). Drop the files into `app/src/main/res/font/` (lowercase, underscores):
- Display (logo, readouts, headers): `geist_serif.ttf` (also accepted: `geist_serif_regular`, `geist_mono`, `geist`, `ntype82`)
- Body/keypad/chips: `space_grotesk_regular.ttf`, `space_grotesk_medium.ttf`, `space_grotesk_bold.ttf`

Sizes are set in `Type.kt`. Without the files the app falls back to system Monospace / SansSerif.

## Features
- **Scratchpad Ribbon** (persistent top bar): pinned results, calendar events and clock times live here as sticky notes. Tap or long-press a chip to open its note card: rename it ("Groceries", "Bills"), read the exact value, schedule it as a block (time chips) or remove it. Chips never feed back into the calculator. Saved in Room, so they survive app kills.
- **Calculator:** typed characters glide in from the right while the others slide left; the result slides in with a left-slide. A History panel (clock icon) opens with a horizontal pan. Rotating to landscape, or tapping `SCI`, shows the scientific keypad (sin/cos/tan, inverses, ln/log, powers, roots, factorial, π, e, DEG/RAD).
- **Calculator (basics):** own expression parser (`+ − × ÷ % ( )`), `STD | SCI` switch (SCI rotates to the scientific landscape layout), `PIN` to ribbon.
  The expression and mode are saved and restored even after swiping the app away from Recents.
- **Clock:** Alarm (Room, exact alarms, full-screen ring, snooze/dismiss, re-armed after reboot), Stopwatch (laps, send to ribbon),
  Timer (foreground service, notification, backup alarm, send to ribbon).
- **Calendar:** month grid, daily agenda, events with duration and rate/tag. Launch a timer from an event, pin its hours,
  or schedule a ribbon chip as a block.
- **Widget:** "c³" shows the next enabled alarm and quick-launch pills for Calc, Cal and Timer.
  Long-press the home screen → Widgets → c³.

## Permissions
Notifications (Android 13+), exact alarms (`SCHEDULE_EXACT_ALARM` on 12/12L with an in-app prompt, `USE_EXACT_ALARM` on 13+),
foreground service (timer), full-screen intent (alarm ring), boot completed (re-arm alarms).

## Known limits
- A running timer or stopwatch is lost if Android kills the app process (alarms and chips are persisted).
- Release lint is off so it cannot block the APK; run `./gradlew lintDebug` separately.

## Easter egg
Long-press the `c³` logo for a minimalist dot-matrix Snake (swipe to steer, tap to start/pause).

## Gestures
- **Swipe sideways** anywhere in the content (portrait and landscape) to move Calc → Cal → Clock → Calc and around again (right-to-left = next). In landscape, picking a tab on the side rail switches with a vertical slide instead. Swipes that start on the calculator display scroll it rather than switching tabs. Tapping the bottom bar / rail slides to the tab too.
- **Long-press** an event, alarm or calculator-history entry to start selecting. Tap to select more, then Delete (items slide out). Deleting an event also unpins any chip that was pinned from it.
- **Tab bar slide:** touch the current tab in the bottom bar (or the side rail in landscape) and slide to the tab you want; the content follows as you cross each tab.
