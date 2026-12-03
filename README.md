# c³ (C-Cube)

Native Android utility app: Calculator + Calendar + Clock sharing a **Scratchpad Ribbon**.
Kotlin, Jetpack Compose, Room, MVVM. `minSdk 28`, `targetSdk/compileSdk 35`.

## Build
```
gradle wrapper --gradle-version 8.9   # once, if gradlew is not present
./gradlew testDebugUnitTest assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`. CI (`.github/workflows/android-ci.yml`) runs the same on every push/PR and uploads the APK artifact. If `gradle/wrapper/gradle-wrapper.jar` is not committed, CI generates the wrapper first.

## Fonts (optional; the build never depends on them)
Both are open source (SIL OFL). Drop the files into `app/src/main/res/font/` (lowercase, underscores):
- Display (logo, readouts, headers): `geist_serif.ttf` (also accepted: `geist_serif_regular`, `geist_mono`, `geist`, `ntype82`)
- Body/keypad/chips: `space_grotesk_regular.ttf`, `space_grotesk_medium.ttf`, `space_grotesk_bold.ttf`

Sizes are set in `Type.kt` (sp), not in the font files. Until files are added the app falls back to system Monospace / SansSerif.

## Phase 1 debug
Long-press the `c³` logo or the Scratchpad Ribbon to open the debug drawer (seed/remove/clear chips). Long-press a chip to remove it.

## Phase 2 — Calculator
- Keypad: digits, `+ − × ÷`, `%`, smart `( )`, backspace (long-press = clear), `C`, `=`.
- `NUM | HRS | MIN` sets how the result is read: raw number, decimal hours (also shown as H:MM), or minutes (shown as H:MM and decimal hours).
- `DAYS` shows today + result days as a date.
- `PIN` pushes the current result to the ribbon (unit follows the toggle: NUM→number, HRS→hours, MIN→minutes, DAYS→days).
- Tap a ribbon chip to insert it into the expression (converted to the active unit, e.g. a `90 min` chip becomes `1.5` in HRS mode).

## Phase 3 — Clock
- **Alarm:** Room-backed list, exact `AlarmManager` scheduling (Android 12+ permission handled with an in-app banner and an inexact fallback), full-screen alarm UI with Snooze (10 min) / Dismiss, re-armed after reboot.
- **Stopwatch:** `SystemClock.elapsedRealtime()`-based, laps with splits, "Send to Ribbon" pushes hours and minutes chips.
- **Timer:** presets + custom MIN/SEC steppers, Signal Red progress ring, foreground service + countdown notification, backup exact alarm, "Send to Ribbon" on pause/finish.

## Phase 4 — Calendar + two-way workflows
- **Calendar tab:** monochrome month grid (Signal Red dot on the selected day, grey dot on days with events), daily agenda timeline backed by Room (`events` table, DB v2 with a 1→2 migration that keeps alarms).
- **Events:** title, date, start time, duration, rate-or-tag. Numeric rates show earnings (`50/h = 75`).
- **Calendar → Clock:** `LAUNCH TIMER` on an event opens Clock → Timer preloaded with the event's duration (any running timer is reset).
- **Calendar → Scratchpad:** `PIN 1.5 h` pins the event's hours as a ribbon chip.
- **Calculator → Calendar:** long-press an hours/minutes chip → `SCHEDULE BLOCK` → pick date/time → saved and shown on the calendar. (Long-press on a chip now opens an action sheet: insert / schedule / remove.)
