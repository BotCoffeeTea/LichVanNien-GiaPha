<!-- handoff 001 skill=implement status=done_with_concerns -->
# Implement handoff

## What changed

- Added a native Android app (Kotlin, Jetpack Compose Material 3) under `app/`.
- Built the lunar calendar core in `core/calendar` from the public-domain Ho Ngoc Duc / Meeus algorithm, with can-chi, 24 solar terms, auspicious hours, Vietnamese solar and lunar holidays.
- Added JSON-backed on-device repositories for family members and personal events, plus SharedPreferences settings; no account, no network.
- Added reminder scheduling with configurable lead days, reminder time, annual recurrence, notification channel, boot/time-change rescheduling, and an exact-alarm permission shortcut.
- Added lock-screen wallpaper rendering with Canvas (1080x2400), MediaStore saving, WallpaperManager lock-screen setting, daily WorkManager refresh, date-change receiver, and app-start catch-up.
- Added Compose screens for calendar home, month grid, day detail, family tree/list, member detail/editor, events list/editor, prayer library/detail, settings, and wallpaper preview.
- Added 10 Vietnamese prayer texts in `assets/prayers.json`, copy/share actions, and contextual prayer suggestions.
- Added unit tests for lunar conversion, holidays, event scheduling, family tree rules, and family tree layout.
- Added Gradle wrapper, GitHub Actions APK build workflow, README, AGENTS, architecture/requirement/backlog/design docs.

## Decisions

- **Lưu dữ liệu bằng JSON thay vì Room** — Chose: JSON repositories with StateFlow — because the data is small and the build stays free of KSP/Room codegen; Also considered: Room — adds schema and codegen weight for little benefit at this size.
- **Không dùng DI framework** — Chose: `AppContainer` + `AppViewModelFactory` — because wiring is explicit and easy to extend; Also considered: Hilt — extra KSP setup and boilerplate.
- **Một module, tách package theo feature** — Chose: single `app` module — because the app is small; Also considered: multi-module — premature split.
- **Màu giấy dó – xanh rêu – vàng đồng** — Chose: custom Material 3 palette; Also considered: dynamic Material You — would weaken the Vietnamese almanac identity.

## Deviations

- **Không build được APK tại chỗ** — Plan said verify with `./gradlew testDebugUnitTest assembleDebug`; Found: this device has no Android SDK, JDK or shell; Chose: added Gradle wrapper and GitHub Actions workflow, and verified the lunar algorithm by running a JavaScript port against the reference implementation for 528 dates (2020–2030), 0 mismatches
- **Không render được Compose UI tại chỗ** — Plan said inspect rendered UI; Found: no emulator/device available; Chose: static UI review against the design spec and Material 3 constraints; recorded as a limitation

## Verification

- Lunar conversion port vs reference `vanng822/amlich` (Ho Ngoc Duc): 528 sampled dates across 2020–2030, 0 mismatches.
- Known dates checked: Tết 2024-02-10, Tết 2025-01-29, Tết 2026-02-17, leap month 2023 (01/04/2023 = 11/2/2023 nhuận), Giỗ Tổ 2024-04-18.
- Static import/reference review of all 52 Kotlin sources; prayer suggestion IDs all exist in `prayers.json`; manifest permissions/routes match code.
- Not executed on this device: Gradle compile, JVM unit tests, Android instrumentation/emulator journeys.
