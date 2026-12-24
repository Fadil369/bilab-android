# B.I.Lab 2.4.0 — release notes

Reminder automation and richer sharing.

- **Daily practice reminder**: Profile → About has a reminder switch. It asks for the Android 13+ notification permission, then schedules a daily WorkManager notification ("Time to practice") that opens the app. Turning it off cancels the work; the choice persists.
- **Share my progress now carries your context**: the shared line includes your badge, XP and `https://fadil369.github.io/bilab/app/?to=challenges` — the recipient lands on the challenge feed (or the install page).
- Verified on device: toggle → permission prompt → grant → periodic `ReminderWorker` job scheduled, notification channel created; completing a challenge raised points 550 → 850.
- Version 2.4.0, versionCode 7, package `com.brainsait.bilab`; signed with the same release key. 21 unit tests pass.

# B.I.Lab 2.3.0 — release notes

Telegram-connected update: the app, the web hand-off and the B.I.Lab Telegram assistant now carry your context with you.

- **Telegram assistant built in**: the Profile → About card opens `https://t.me/hack_369_bot?start=lab` — the bilingual B.I.Lab bot (programs, badge wallet, coach, app install).
- **Share any challenge with its context**: the challenge sheet has a Share button that sends the challenge title plus `https://fadil369.github.io/bilab/app/?to=challenge/<id>` — the recipient's phone opens the app straight on that challenge (or the install page if the app is missing). Works with Telegram, WhatsApp and every other share target.
- **More forgiving deep links**: `?to=challenges?track=iot` style targets from older bot messages now resolve to the right track instead of the error state.
- Verified end to end on device: app → Telegram (`t.me/hack_369_bot?start=lab` opens the bot hub), bot keyboard → app (verified App Links), challenge sheet → system share sheet.
- Version 2.3.0, versionCode 6, package `com.brainsait.bilab`; signed with the same release key as 2.0.0/2.1.0/2.2.0. 21 unit tests pass.

# B.I.Lab 2.2.0 — release notes

Deep-link and channel hand-off update.

- **Deep links into the app**: `bilab://open/coach`, `/challenges`, `/challenges?track=iot`, `/track/{id}`, `/challenge/{id}` (also `/program/{id}`), `/badges`, `/profile`.
- **Verified web links**: `https://fadil369.github.io/bilab/app/?to=challenge/bedsense` opens the app through Android App Links (`autoVerify`, `assetlinks.json` published at the domain root) and falls back to an install page when the app is absent.
- **Safe error state**: unknown targets show a localized "link doesn't point to anything" message and never open an empty screen.
- Version 2.2.0, versionCode 5, package `com.brainsait.bilab`; signed with the same release key as 2.0.0/2.1.0.

# B.I.Lab 2.1.0 — release notes

Coach identity and store-readiness update.

- **Coach name** is now **Dr.El fadil (د. الفاضل)** in the coach header, profile prompt, avatar content description and both English and Arabic resources. The avatar monogram follows the app language (`F` / `د`).
- **Get the app**: the B.I.Lab Programs site now carries a "Get the app" card that installs this release, with the Google Play listing URL pre-wired in the same link.
- **Privacy policy** published at https://fadil369.github.io/bilab/privacy/ for store listing and data-safety review.
- Version 2.1.0, versionCode 4, package `com.brainsait.bilab`. Signed with the same release key as 2.0.0, so it installs over it as an update.

# B.I.Lab 2.0.0 — release notes

The first production release of the redesigned **B.I.Lab** Android app.

## Highlights

- **New visual identity** — BrainSAIT "Clinical Aurora" design system: ink base, electric-blue hero gradient, gold/cyan accents, Space Grotesk display type, Material 3 components.
- **New information architecture** — four tabs: Coach, Challenges, Badges, Profile, with preserved scroll state and predictive-back friendly navigation.
- **Dialect-aware coach — Dr.El fadil (د. الفاضل)** — greeting and daily tip adapt to MSA / Najdi / Hijazi or English, plus the learner's name and time of day.
- **Challenge feed** — all 10 B.I.Lab programs with track filters, detail bottom sheets, three learning outcomes per challenge and XP rewards.
- **Badge wallet** — Maker → Builder → Clinical Builder → Lead → Fellow ladder with progress ring, thresholds and earned dates.
- **Bilingual by design** — full English/Arabic resources, RTL mirroring, per-app language (Android 13+ settings aware), persisted across restarts.
- **Release readiness** — adaptive + legacy launcher icons, Android 12+ splash screen, edge-to-edge insets, R8 minify + resource shrinking, signed release, no permissions requested.

## Fixes from the 1.x preview

- Snackbars no longer cover the bottom navigation (anchored above it).
- Challenge bottom sheet content clears the gesture bar.
- Language switch and name personalisation persist correctly.
- Status bar overlap on Android 15+ edge-to-edge devices fixed.

## Verification

- Unit tests: `BadgeLogicTest`, `CatalogTest`, `CoachEngineTest` (debug + release variants).
- Installed and exercised on a physical Android 17 device: cold start, all tabs, filter chips, detail sheet, challenge completion (XP + badge unlock + earned date), process-death persistence, EN ↔ AR switching, dialect switching, reset dialog.
- Published APK is the tested artifact (signed, `com.brainsait.bilab`, versionCode 3, versionName 2.0.0).
