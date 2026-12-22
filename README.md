# c³

**A calculator, calendar and clock that talk to each other.** Pin a result, an event or a stopwatch time to the
scratchpad ribbon, turn calendar blocks into countdown timers, and keep everything in one calm, monochrome app.

> ⚠️ **Beta.** c³ is new. Please don't rely on it as your only alarm yet; test it on your phone first.

![License: MIT](https://img.shields.io/badge/license-MIT-blue)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3ddc84)
![No internet permission](https://img.shields.io/badge/internet-none-success)

| Calculator (Light) | Calculator (Dark) | Calendar | Alarms |
|---|---|---|---|
| ![](docs/screenshots/01-home_light.png) | ![](docs/screenshots/02-home_dark.png) | ![](docs/screenshots/03-calendar.png) | ![](docs/screenshots/04-alarm.png) |
| Stopwatch | Timer | Scratchpad Pin | Snake Easter Egg |
| ![](docs/screenshots/05-stopwatch.png) | ![](docs/screenshots/06-timer.png) | ![](docs/screenshots/07-pin.png) | ![](docs/screenshots/08-snake_egg.png) |

## Features

- **Calculator** with a full expression parser, scientific mode (rotate to landscape, or tap **SCI**), DEG/RAD, percent
  maths, history you can multi-select and delete, and smooth One UI–style typing animations.
- **Scratchpad ribbon:** pin results, calendar events and stopwatch times as sticky notes. Rename them ("Groceries",
  "Bills"), read the exact value, schedule a time chip back onto the calendar.
- **Calendar** with a daily agenda, events with duration and an hourly rate or tag, one-tap "Launch timer", and
  multi-select delete.
- **Clock:** alarms (exact, full-screen, snooze, restored after reboot), a big stopwatch with fastest/slowest lap
  highlighting, and a background-safe timer.
- **Home-screen widget:** next alarm and quick-launch buttons.
- **Gestures:** swipe between tabs (they loop), or slide the tab indicator. Built for portrait and landscape.
- A small hidden surprise. Try long-pressing the logo.

## Install

1. Open the [**Releases**](../../releases) page and download the latest `c3-vX.Y.Z.apk`.
2. Android will ask to allow *Install unknown apps* for your browser or file manager: allow it for this install.
3. Open the APK. Requires **Android 9 or newer**.
4. Optional: verify the download with `sha256sum -c c3-vX.Y.Z.apk.sha256`.

**For reliable alarms**, allow notifications and *Alarms & reminders*, and set c³'s battery usage to **Unrestricted**
in Android settings (some phones, notably Samsung and Xiaomi, otherwise delay or kill background alarms).

## Permissions, and why

| Permission | Why |
|---|---|
| Notifications | Timer and alarm notifications |
| Alarms & reminders (exact alarms) | Fire alarms on time |
| Full-screen notifications | Show the alarm screen over the lock screen |
| Foreground service | Keep a running timer alive in the background |
| Receive boot completed | Re-arm your alarms after a restart |
| Vibrate | Alarm and timer vibration |

## Privacy

c³ declares **no internet permission**, so it cannot send anything anywhere. There are no accounts, ads or analytics.
Your alarms, events, history and notes stay in the app's private storage on your device. (If you have Android's own
device backup turned on, it may include app data, as it does for most apps.)

## Known limitations

- A running **timer or stopwatch is lost** if Android kills the app process (alarms and pinned notes are saved).
- Heavy battery optimisation can delay alarms on some phones (see Install).
- The widget refreshes when alarms change, not every minute.
- Phone layouts only so far; tablets are untested.

## Build from source

```bash
./gradlew testDebugUnitTest assembleDebug      # JDK 17, Android SDK 35
```

The debug APK ends up in `app/build/outputs/apk/debug/`. `./gradlew assembleRelease` builds the R8-minified release
variant; without signing secrets it is signed with the debug key (for testing only). Publishing is automated by
`.github/workflows/release.yml`; see [docs/RELEASING.md](docs/RELEASING.md).

**Fonts:** the app looks for Geist Serif and Space Grotesk in `app/src/main/res/font/` (see
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)). Without them it falls back to system fonts, so the build never
depends on them.

## Roadmap ideas

Unit conversion, keeping a running timer across process death, more themes, translations, tablet layouts,
F-Droid listing. Suggestions welcome in [Issues](../../issues).

## Support the project

c³ is free and open source. If it's useful to you, you can support its development through **GitHub Sponsors** (the
*Sponsor* button at the top of this repository). It's entirely optional and doesn't buy support or features. Starring
the repo and sharing feedback helps just as much.

## License and credits

Code: [MIT](LICENSE) © 2026 Likhin S. Fonts and libraries: see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

c³ is an independent project with an industrial, monochrome look inspired by that design style. It is **not affiliated
with or endorsed by Nothing Technology Limited**, and uses none of their assets.

## How it was made

Designed, directed and tested by Likhin S, with AI assistance (Claude by Anthropic) for much of the code.
