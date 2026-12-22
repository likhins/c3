# Releasing c³

## 0. Replace the placeholders (once)

| Where | Replace |
|---|---|
| `.github/FUNDING.yml` | `YOUR-GITHUB-USERNAME` → your GitHub username |
| README / CHANGELOG links | add your repo URL if you want absolute links (relative ones already work on GitHub) |

## 1. Create your private signing key (once)

```bash
keytool -genkeypair -v -keystore c3-release.jks -alias c3 -keyalg RSA -keysize 4096 -validity 10000
```

- Pick strong passwords. **Back the `.jks` file and both passwords up in two places** (password manager + an offline
  copy). If you lose the key you can never ship an update that installs over existing installs.
- Never commit it (`*.jks` is in `.gitignore`).
- Encode it: `base64 -w0 c3-release.jks` (macOS: `base64 -i c3-release.jks`).
- In the repo: **Settings → Secrets and variables → Actions → New repository secret**, add:
  `C3_KEYSTORE_BASE64`, `C3_KEYSTORE_PASSWORD`, `C3_KEY_ALIAS` (here `c3`), `C3_KEY_PASSWORD`.

> The old development key that lived in earlier commits is no longer used for anything, so it is harmless. For a
> clean public history, consider publishing from a fresh repository (or squashing) and checking old commits for
> anything private.

## 2. Test before you tag

Tag a **pre-release** first (`v0.1.0-beta`): the workflow builds the signed APK and publishes it as a pre-release.
Install *that* file (uninstall any older c³ builds first: the app id changed to `dev.likhins.c3`) and check:

- [ ] Alarm fires with the screen off, and after a reboot; snooze and dismiss work
- [ ] Timer keeps running in the background; finish notification appears
- [ ] Widget shows the next alarm, buttons open the right tab
- [ ] Notification and exact-alarm permission flows on Android 13/14 (if you have such a device)
- [ ] Rotate on every tab; swipe tabs; calendar multi-delete; calculator history
- [ ] Nothing crashes on the signed (R8-minified) build. If something only breaks there, set
      `isMinifyEnabled = false` in `app/build.gradle.kts`, ship that, and report it.

## 3. Cut a release

1. Bump `versionCode` (+1, always increasing) and `versionName` in `app/build.gradle.kts`.
2. Add a section to `CHANGELOG.md`.
3. Commit, then `git tag v0.1.0-beta && git push origin v0.1.0-beta` (the tag must be `v` + versionName).
4. The workflow publishes the APK + `.sha256`. Tags with a `-` are marked pre-release automatically.
5. Verify locally: `apksigner verify --print-certs c3-v0.1.0-beta.apk` and compare the SHA-256.

If a release is bad: delete the GitHub Release and the tag, fix, bump versionName/versionCode, tag again.

## 4. GitHub Sponsors

1. Go to <https://github.com/sponsors> and set up your profile. Availability and payout setup depend on your country;
   GitHub shows what applies to you. You'll need payout/tax details.
2. Once approved, the **Sponsor** button appears automatically because `.github/FUNDING.yml` points at your username.
3. If Sponsors isn't available to you yet, uncomment `ko_fi:` or `buy_me_a_coffee:` in `FUNDING.yml`.
4. Donations may be taxable income where you live; check local rules.

## 5. Repository polish

- Description, topics (`android`, `kotlin`, `jetpack-compose`, `material3`, `calculator`, `alarm-clock`, `stopwatch`,
  `calendar`), and a 1280×640 social preview image.
- Add screenshots to `docs/screenshots/` and uncomment the table in the README.
- Settings → Code security: enable **Private vulnerability reporting**. Keep Issues on; consider Discussions.
- If you commit the font files, add each font's `OFL.txt` beside them (see `THIRD_PARTY_NOTICES.md`).
