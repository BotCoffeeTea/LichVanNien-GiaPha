# Stack Profile — Lịch Vạn Niên & Gia Phả Việt

Detected from the repository files (no shell or device in this environment; static inspection with
file tools, plus GitHub Actions results). Nothing here is assumed from a template.

## Language and platform

- Kotlin `2.0.21` (`gradle/libs.versions.toml`), Kotlin Compose compiler plugin, JVM target 17.
- Android application, single Gradle module `:app`, `applicationId` `com.lichvannien.giapha`.
- `minSdk 26`, `compileSdk 35`, `targetSdk 35` (`app/build.gradle.kts`), `versionName 1.0.0`.
- UI: Jetpack Compose (BOM `2024.12.01`, Material 3, `material-icons-extended`),
  Navigation Compose `2.8.5`; two shared UI systems coexist: host VHM (`com.lichvannien.giapha.ui`,
  theme `ui/theme`) and the imported legacy Compose screens (`com.lichvannien.giapha.ui`, `ui/Theme.kt`).
- Libraries (`gradle/libs.versions.toml`): core-ktx `1.15.0`, activity-compose `1.9.3`,
  lifecycle `2.8.7`, WorkManager `2.10.0`, coroutines `1.9.0`, androidsvg `1.4`, JUnit `4.13.2`.
  No DI framework, no dynamic versions.

## Build and tooling

- Build tool: Gradle wrapper (`gradlew`), Gradle 8.9 (README; CI uses `gradle/actions/setup-gradle@v4`),
  AGP `8.7.3`, JDK 17 (`temurin` in CI).
- Entry points: `MainActivity` (edge-to-edge, notification permission), `LichGiaApp` (owns
  `AppContainer`), `ui/AppNav.kt` (routes), `ui/upstream/UpstreamHosts.kt` (legacy suite hosts).
- Source packages: `core/calendar`, `core/events`, `core/widget`, `data` (+`data/model`), `notification`, `reminder`,
  `wallpaper`, `widget`, `util`, `ui/*` (calendar, events, settings, wallpaper, components, theme,
  upstream, giatien, vankhan, profile) and the imported suite code now under the same
  `com.lichvannien.giapha` package root (`data`, `reminder`, `ui/giatien`, `ui/vankhan`, `util`).
- Data: local JSON files in app private storage and SharedPreferences; no network, no accounts, no
  secrets. `AndroidManifest.xml` declares notification, wallpaper, exact-alarm and boot permissions,
  FileProvider narrowed to `cache/exports/`, and `<queries>` for SEND image/png and text/plain.

## Tests, lint and CI

- Tests: JUnit 4 JVM unit tests in `app/src/test` — 31 files, 171 `@Test` methods (baseline was 25
  files, 135 methods); 28 Compose/bitmap/RemoteViews instrumentation tests in 17 files run on an API
  30 emulator in CI, and JaCoCo coverage is reported with a LINE ≥ 12.5% floor (latest LINE 15.0%).
- Static analysis: Android lint through `:app:lintDebug` (errors fail the build, compact summary
  printed in the log, text/HTML report uploaded as `android-lint-report`), detekt
  (`config/detekt/detekt.yml`, 0 findings at ratcheted thresholds) and ktlint (`:app:ktlintCheck`,
  curated `.editorconfig` rules; `:app:ktlintFormat` available).
- CI: `.github/workflows/android.yml` on `push` and `pull_request` — JDK 17, Gradle setup, jobs
  `build` (unit tests, `:app:assembleDebug`, JaCoCo + floor, detekt, ktlint, `:app:lintDebug`, artifact
  uploads) and `instrumented` (`:app:connectedDebugAndroidTest` on an API 30 emulator).
- Process docs: `AGENTS.md` (project map/conventions), `README.md` (user-facing), `DESIGN.md` and
  `design/` (VHM mockups/tokens), `docs/` (architecture, requirement, backlog, `docs/botai/*` process
  logs), `.babysit/` ticket state, `.claude/skills` agent skills.

## Measurement constraints (this environment)

- There is no shell and no Android device or emulator here: builds, unit tests and lint run on GitHub
  Actions and are verified with check status/logs; static counts are measured with repository search
  and file tools; runtime, coverage, APK size and startup time have no baseline yet.
- Missing measurement tooling (baseline findings, since mostly addressed): coverage report (done,
  JaCoCo with floor), ktlint/detekt (done; ktlint rules staged as TD-13), dependency vulnerability
  scan (Dependabot only), instrumentation/UI tests (done for Compose screens, prayer/event/family flows
  and RemoteViews widget layout inflation), APK size and cold-start
  measurement (still no device, T-07).

## Commands (for a machine with a terminal)

- Unit tests: `./gradlew :app:testDebugUnitTest`
- Debug APK: `./gradlew :app:assembleDebug`
- Lint: `./gradlew :app:lintDebug`
- Full CI equivalent: `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug`
