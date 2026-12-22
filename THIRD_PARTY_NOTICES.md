# Third-party notices

c³'s own source code is MIT-licensed (see `LICENSE`). It uses the following third-party material.

## Fonts (SIL Open Font License 1.1)

| Font | Used for | Upstream |
|---|---|---|
| **Geist / Geist Serif** | logo, readouts, headers | https://github.com/vercel/geist-font |
| **Space Grotesk** | body text, keypad, chips | https://github.com/floriankarsten/space-grotesk |

Both are licensed under the **SIL Open Font License, Version 1.1** (https://openfontlicense.org).
The OFL requires the license and each font's copyright notice to travel with the font files.
Because Android's `res/font/` directory only accepts font resources, keep the upstream license files outside `res/font/`—for example in `licenses/OFL-Geist.txt` and `licenses/OFL-SpaceGrotesk.txt`—unchanged, and leave the fonts themselves unmodified. 
The fonts are not modified by c³.
The font names are the property of their respective authors; this project is not endorsed by them.

## Libraries (Apache License 2.0)

Kotlin and kotlinx.coroutines, AndroidX (Core, Activity, Lifecycle, Navigation, Room) and Jetpack Compose
(including Material 3 and Material Icons) are used under the Apache License 2.0
(https://www.apache.org/licenses/LICENSE-2.0).

## Trademarks

c³ is **not affiliated with, endorsed by, or sponsored by Nothing Technology Limited**. "Nothing" and "Nothing OS"
are trademarks of their owners. The app's look is an independent, original interpretation of an industrial,
monochrome aesthetic and uses no Nothing logos, fonts or assets.
