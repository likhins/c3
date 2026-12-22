# Contributing

c³ is a small personal project, and bug reports and pull requests are welcome.

- **Bugs:** open an issue with the template (device, Android version, steps). For crashes, `adb logcat -b crash` helps.
- **Features:** please open an issue to discuss before writing code, so we can check it fits the design.
- **Build:** `./gradlew testDebugUnitTest assembleDebug` (JDK 17). Fonts are optional; see the README.
- **Style:** Kotlin + Jetpack Compose, follow the surrounding code. Keep the monochrome look: Signal Red is for live or
  active states only. Add unit tests for pure logic (parsers, formatters, state reducers).
- By contributing you agree your work is released under the MIT license.
