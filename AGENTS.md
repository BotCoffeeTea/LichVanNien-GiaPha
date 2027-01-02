# Project map

## Product

Android app **Lịch Vạn Niên & Gia Phả Việt**, package `com.lichvannien.giapha`.

## Commands

- Unit tests: `./gradlew :app:testDebugUnitTest`
- Build debug APK: `./gradlew :app:assembleDebug`
- Output: `app/build/outputs/apk/debug/app-debug.apk`
- Lint: `./gradlew :app:lintDebug`
- Static analysis: `./gradlew :app:detekt` (config in `config/detekt/detekt.yml`)
- Kotlin style: `./gradlew :app:ktlintCheck` / `./gradlew :app:ktlintFormat` (config in `.editorconfig`, currently a curated gate: no wildcard imports, no trailing spaces)
- Coverage: `./gradlew :app:jacocoTestReport` (`app/build/reports/jacoco/`)
- Instrumented UI tests: `./gradlew :app:connectedDebugAndroidTest` (needs an emulator or device; CI runs it on API 30)
- CI: `.github/workflows/android.yml` (jobs `build` and `instrumented`)

## Architecture

See `docs/architecture.md` and `DESIGN.md`.

- `core/calendar`: pure Kotlin lunar calendar, can-chi, solar terms, Vietnamese holidays. No Android dependency.
- `data`: models, JSON persistence, repositories, settings, `AppContainer`.
- `notification`: exact/inexact AlarmManager scheduling, notification channel, boot receiver.
- `wallpaper`: Canvas renderer, MediaStore save, lock-screen setter, WorkManager daily worker.
- `ui`: Compose Material 3, one package per feature, shared theme/components.
- `MainActivity` owns edge-to-edge and notification permission; `LichGiaApp` owns `AppContainer`.

## Conventions

- Kotlin 2.0, Compose BOM, no DI framework.
- Repositories expose `StateFlow` and suspend write methods.
- New feature: create `ui/<feature>`, its model/repository under `data`, register in `AppContainer`, route in `ui/AppNav.kt`.
- Main uses a single package root, `com.lichvannien.giapha`. Any branch or experiment merged into `Main` must convert its packages to `com.lichvannien.giapha` first (no `com.lichviet.offline` on `Main`).
- Dates use `java.time.LocalDate`; store ISO strings in JSON. Lunar dates use `LunarDate`.
- Keep files under 800 lines; split screen + layout + view model when larger.
- Vietnamese UI copy; code and comments in English.
- Never commit secrets; app has no secrets.

## Verification

- JVM tests in `app/src/test`.
- CI builds debug APK and runs unit tests.
- On-device QA checklist in `docs/BACKLOG.md`.
