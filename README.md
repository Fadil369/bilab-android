# B.I.Lab — Android

**BrainSAIT Innovation Lab** learning companion for Android. A bilingual (English / العربية) app that turns the lab's ten programs into a challenge feed, a dialect-aware coach, and an evidence-based badge wallet.

| | |
|---|---|
| **Package** | `com.brainsait.bilab` |
| **Version** | 2.2.0 (versionCode 5) |
| **Min SDK** | 24 (Android 7.0) |
| **Target / Compile SDK** | 36 |
| **Permissions** | None requested (no INTERNET; ORCID / website links open in the browser) |
| **Size (release)** | ~1.9 MB (R8 minified + resource shrunk) |

## Download

Latest signed APK: [**B.I.Lab 2.2.0**](https://github.com/Fadil369/bilab-android/releases/tag/v2.2.0) — `bilab-2.2.0.apk` (~1.9 MB) with `SHA256SUMS.txt`. Get it from the [B.I.Lab Programs "Get the app" card](https://fadil369.github.io/bilab/programs/#app).

## Google Play

The signed App Bundle and the store listing kit (en-US + ar texts, 512² icon, 1024×500 feature graphic, five phone screenshots) live in `fastlane/metadata/android/`. Track plan, upload commands and the current account status are in [docs/PLAY_RELEASE.md](docs/PLAY_RELEASE.md).

The Play listing is not live yet: no Play Console developer account exists for the signing owner, so the website "Get the app" card currently installs the signed APK from GitHub Releases, with the Play listing URL pre-wired behind `data-play-live`.

## Screenshots

| Splash | Coach (home) | Challenge feed | Challenge detail |
|---|---|---|---|
| ![Splash](docs/screenshots/01-splash.png) | ![Home](docs/screenshots/02-home-coach.png) | ![Challenges](docs/screenshots/03-challenges.png) | ![Detail](docs/screenshots/04-challenge-detail.png) |

| Badge wallet | Profile | العربية (RTL) | التحديات (RTL) |
|---|---|---|---|
| ![Badges](docs/screenshots/05-badge-wallet.png) | ![Profile](docs/screenshots/06-profile.png) | ![Arabic home](docs/screenshots/07-home-arabic.png) | ![Arabic challenges](docs/screenshots/08-challenges-arabic.png) |

## What's inside

- **Dr.El fadil (د. الفاضل) — dialect-aware coach.** Greeting and daily tip adapt to the chosen Arabic dialect (MSA / Najdi / Hijazi) or English, and to the learner's name and time of day.
- **Challenge feed.** All ten B.I.Lab programs (BedSense Arduino monitoring → Health Digital Transformation) with track filters, per-challenge detail sheets, outcomes and XP.
- **Badge wallet.** Maker → Builder → Clinical Builder → Lead → Fellow. Levels unlock at XP thresholds; earned badges record their date. Evidence, not attendance.
- **Profile & settings.** Display name, app language (persisted per app, also exposed to Android 13+ per-app language settings via `localeConfig`), coaching dialect, share progress, reset progress.
- **ORCID.** Dr. Mohamed El Fadil's ORCID iD (`0009-0003-7485-3575`) is linked from the coach screen and profile.
- **Design system.** BrainSAIT "Clinical Aurora": ink base, electric blue hero gradient, gold/cyan accents, Space Grotesk display type (bundled OFL static instances), Material 3 components.
- **Accessibility.** 48dp touch targets, content descriptions on interactive icons, text scaling friendly layouts, full RTL mirroring, localized strings in `values/` and `values-ar/`.

## Architecture

```
app/src/main/java/com/brainsait/bilab/
├── BilabApp.kt                 Application; owns the ProgressRepository
├── MainActivity.kt             Edge-to-edge shell, 4-tab bottom nav, back handling
├── data/
│   ├── Models.kt               Lang, Dialect, Localized, Track, Challenge, BadgeDef
│   ├── Catalog.kt              10 challenges, 8 tracks, 5 badges (bilingual content)
│   ├── BadgeLogic.kt           Thresholds, next badge, progress %, newly earned
│   ├── CoachEngine.kt          Dialect-aware greetings and rotating tips
│   └── ProgressRepository.kt   SharedPreferences + JSON, StateFlow, corrupt-data safe
├── ui/home/                    HomeFragment (coach)
├── ui/challenges/              ChallengesFragment, ChallengeAdapter (ListAdapter), ChallengeSheet (BottomSheet)
├── ui/badges/                  BadgesFragment, BadgeAdapter
├── ui/profile/                 ProfileFragment
└── util/Ext.kt                 repo accessor, locale helper, dp, openUrl, snack
```

State flows one way: `ProgressRepository.state` (StateFlow) → fragments collect with `repeatOnLifecycle(STARTED)` → `ListAdapter`/`DiffUtil` re-render. XP is derived from completed challenge IDs so it can never drift. Persistence is a single JSON blob in private SharedPreferences; unreadable data falls back to an empty state instead of crashing.

## Build

Requirements: JDK 17+, Android SDK (compileSdk 36), Gradle wrapper included.

```bash
./gradlew assembleDebug        # debug build → app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # JVM unit tests (BadgeLogic, Catalog, CoachEngine)
./gradlew assembleRelease      # signed release (needs keystore.properties, see below)
```

Install on a connected device:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Release signing

Release builds are signed with a local keystore that is **not** committed:

- Keystore: `~/keys/bilab-release.jks` (alias `bilab`, RSA 2048, valid 10,000 days). **Back it up** — losing it means future updates can't be signed for the same app identity.
- `keystore.properties` in the repo root (gitignored):

```properties
storeFile=/absolute/path/to/bilab-release.jks
storePassword=…
keyAlias=bilab
keyPassword=…
```

Without that file `assembleRelease` still builds an unsigned APK; the `release` build type only attaches the signing config when the properties file exists.

Release hardening: R8 minify + resource shrinking, `allowBackup=false`, no exported components besides the launcher activity, no dangerous permissions, no network permission at all.

## Release process (GitHub Releases)

1. `./gradlew clean testReleaseUnitTest assembleRelease`
2. Verify: `apksigner verify --print-certs app-release.apk` and `aapt dump badging app-release.apk`
3. Tag and publish:

```bash
git tag -a v2.0.0 -m "B.I.Lab 2.0.0"
git push origin main --tags
gh release create v2.0.0 app/build/outputs/apk/release/app-release.apk \
  --title "B.I.Lab 2.0.0" --notes-file RELEASE_NOTES.md
```

The published APK is the same artifact that was installed and tested on a physical device (Android 17 / HyperOS).

## Notes for HyperOS / MIUI testers

MIUI blocks `adb install` unless *Developer options → Install via USB* is enabled, and even then shows an 8-second confirmation dialog on the device. If `adb install` fails with `INSTALL_FAILED_USER_RESTRICTED`, keep the screen on and tap **Install** in the dialog while the command is waiting.

## Fonts

Space Grotesk (SIL Open Font License 1.1) is bundled as three static instances (500/600/700) derived from the variable font; Arabic text falls back to the system Noto Naskh Arabic.

## Credits

BrainSAIT Ltd — B.I.Lab, Riyadh. Founder: Dr. Mohamed El Fadil · [ORCID 0009-0003-7485-3575](https://orcid.org/0009-0003-7485-3575) · [B.I.Lab programs](https://fadil369.github.io/bilab/programs/)
