# Google Play release runbook — B.I.Lab (`com.brainsait.bilab`)

Last checked: 23 December 2026.

## Current status

- **Play Console account: blocked.** The Google accounts signed in on this Mac (`brainsait3@gmail.com`, and two others) land on *Creating a developer account* or the public Play business page — there is no Play developer account and no app list yet. Creating one is a one-time US$25 registration with identity/organisation verification that only the account owner can complete in the browser. Nothing was purchased or created.
- **No public listing exists.** `https://play.google.com/store/apps/details?id=com.brainsait.bilab` returns “requested URL was not found”.
- The website “Get the app” card therefore points at the verified install destination — the signed `v2.1.0` APK on GitHub Releases — and carries the Google Play URL in `data-play-url` with `data-play-live="false"`. Flip that flag when the listing is live (see below).
- **Everything the Play upload needs is prepared:** signed AAB, store listing texts (en-US + ar), icon, feature graphic, screenshots, privacy policy URL, data-safety answers and an upload script.

## Artifacts (v2.1.0, versionCode 4)

| Artifact | Path / URL | SHA-256 |
| --- | --- | --- |
| App Bundle (Play upload) | `app/build/outputs/bundle/release/app-release.aab` (also attached to the GitHub release) | `0f8944a5aa529a2733b7bab2b32e6129fc5cb37d411e7e48216f83ebc728ea3d` |
| Signed APK (direct install) | `app/build/outputs/apk/release/app-release.apk` | `204a5e0274c59af0f7a5d839fad967bf845e44ee5f4fe805b4dab1ffd94bde70` |
| Upload/release key | `~/keys/bilab-release.jks` (alias `bilab`) | cert SHA-256 `53aa3a1f…6bc4f7c` |

Re-build at any time:

```sh
./gradlew clean testReleaseUnitTest bundleRelease assembleRelease
```

## 1. Create the developer account (owner action, once)

1. Open <https://play.google.com/console> while signed in as the intended owner. Organisation accounts need a D-U-N-S number; personal accounts need an ID check.
2. Complete registration and the US$25 one-time fee, accept the Developer Distribution Agreement.
3. Under **Setup → API access**, link a Google Cloud project and create a service account with **Release manager** (or Admin) app permissions. Download its JSON key to `~/keys/play-service-account.json` (never commit it; `*.json` keys are ignored by `.gitignore` via `keystore.properties` pattern — keep it outside the repo).

## 2. Create the app

1. **Create app**: name `B.I.Lab`, default language `English (United States)`, type *App*, *Free*.
2. **App access**: “All functionality in my app is available without special access” (no login).
3. **Ads**: “No, my app does not contain ads”.
4. **Content rating**: category *Reference, News, or Educational*; answer No to all violence/sexual/profanity/drugs/gambling questions; expected rating *Everyone / 3+*.
5. **Target audience**: 18+ (avoids Families requirements; the app is for university students and professionals).
6. **Data safety**: *No data collected* and *No data shared*. The app stores name/progress locally only and has no INTERNET permission; confirm “No” to data collection and “Yes” to encrypted in transit being not applicable.
7. **Privacy policy URL**: `https://fadil369.github.io/bilab/privacy/`
8. **Store listing**: copy from `fastlane/metadata/android/en-US/` (title, short description, full description) and `fastlane/metadata/android/ar/`. Upload `images/icon.png` (512²), `images/featureGraphic.png` (1024×500), and `images/phoneScreenshots/` (5 shots, 1280×2276).
9. **App category**: *Education*. Contact email: `elfadil369@icloud.com`.

## 3. Release tracks

Recommended order — internal testing first, production last:

| Track | Purpose | Rollout |
| --- | --- | --- |
| **Internal testing** (first) | Owner + lab team install from a Play opt-in link in minutes, no review wait. | 100% to the internal list |
| **Closed testing (alpha)** | Partner university testers (PNU / academy). New personal developer accounts must keep this track populated with the tester count and 14-day window Play Console currently requires before applying for production. | 100% to the closed list |
| **Production** | Public listing. | Staged: 10% → 50% → 100% with crash/vitals review between steps |

### Upload with the script

```sh
gcloud auth activate-service-account --key-file ~/keys/play-service-account.json
python3 tools/play_upload.py --track internal            # validate, discard edit
python3 tools/play_upload.py --track internal --commit   # publish to internal testing
python3 tools/play_upload.py --tracks                    # read back tracks/releases
```

The script creates an edit, uploads `app-release.aab`, sets the track release with en-US/ar release notes, then commits. Tester emails and the opt-in link are managed in Console → **Testing → Internal testing → Testers** (the Play API does not manage testers).

### Manual upload (Console)

**Testing → Internal testing → Create new release → Upload** `app-release.aab` → release notes → **Review release → Start rollout to Internal testing**. Then add tester emails, save, and share the *Join on the web* opt-in link.

## 4. Switch the website card to Google Play once the listing is public

In `bilab/programs/index.html` (brainsait-ghpages), on the `#getAppCta` link:

```html
data-play-live="true"
```

The card's script then points the primary button at
`https://play.google.com/store/apps/details?id=com.brainsait.bilab`. Verify with:

```sh
curl -sI https://play.google.com/store/apps/details?id=com.brainsait.bilab | head -1
```

and confirm the rendered button with a mobile viewport.

## 5. Post-publish verification

- Play Console shows the release on the intended track with versionCode 4 / 2.1.0.
- Install from the Play opt-in link on a clean device; confirm app name, icon, coach `Dr.El fadil (د. الفاضل)`, all four tabs and Arabic.
- Pre-launch report: no crashes, no accessibility blockers, no security warnings.
