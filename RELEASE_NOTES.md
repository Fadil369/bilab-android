# B.I.Lab 2.0.0 — release notes

The first production release of the redesigned **B.I.Lab** Android app.

## Highlights

- **New visual identity** — BrainSAIT "Clinical Aurora" design system: ink base, electric-blue hero gradient, gold/cyan accents, Space Grotesk display type, Material 3 components.
- **New information architecture** — four tabs: Coach, Challenges, Badges, Profile, with preserved scroll state and predictive-back friendly navigation.
- **Dialect-aware coach (Fadil)** — greeting and daily tip adapt to MSA / Najdi / Hijazi or English, plus the learner's name and time of day.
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
