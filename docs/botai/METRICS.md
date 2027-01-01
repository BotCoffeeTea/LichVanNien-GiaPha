# Metrics — Lịch Vạn Niên & Gia Phả Việt

Baseline measured on 2027-01-01 from the repository at commit `11f99c6` (branch
`design/heritage-modern`) with repository search/file tools and GitHub Actions history. No shell,
emulator or device is available in this environment, so runtime metrics and coverage are marked
"no baseline yet" rather than guessed.

## Indicators and baseline

| # | Indicator | Direction | Baseline | How to reproduce |
|---|---|---|---|---|
| M1 | JVM unit test methods (`@Test`) | higher | 135 in 25 files | `grep -rE '^\s*@Test' app/src/test \| wc -l` (here: search `@Test` in `app/src/test`) |
| M2 | Test Kotlin files | higher | 25 | `find app/src/test -name '*.kt' \| wc -l` |
| M3 | Main Kotlin source files | context | 99 | `find app/src/main -name '*.kt' \| wc -l` |
| M4 | Files over the 800-line convention | lower | 0 (largest `SoGioTab.kt`, 774 lines) | `wc -l $(find app/src/main -name '*.kt') \| sort -n \| tail` |
| M5 | TODO/FIXME/XXX/HACK markers in Kotlin sources | lower | 0 | `grep -rnE '\b(TODO\|FIXME\|XXX\|HACK)\b' app/src/main --include='*.kt'` |
| M6 | Duplicate Sổ Giỗ JSON readers | lower | 2 (`GioBookRepository.read`, `LockscreenCalendar.loadAnniversaries`) | search `lv_anniversary_book_v1.json` readers in `app/src/main` |
| M7 | Event backup import size bound | bounded | none (`bufferedReader().readText()`, unlimited) | `EventBackupControls.kt` import launcher |
| M8 | README references to non-existent packages/files | lower | 0 (was 3: `ui/family`, `ui/prayers`, `family_members.json` — fixed in AIC-1) | compare README structure/data sections with `app/src/main/java/com/lichvannien/giapha/ui` and JSON store names |
| M9 | Shared icon-only controls without accessibility label | lower | 2 (legacy `AppHeader` back "⬅", `FavoriteStar` ★/☆) | review `com.lichviet.offline.ui.Theme.kt` and `ui/vankhan/VanKhanScreen.kt` |
| M10 | Android lint warnings | lower | 25 (all dependency/version notices) at run 53163701439 | CI log `Lint report summary`, artifact `android-lint-report` |
| M11 | Android lint errors | lower | 0 | same as M10 |
| M12 | CI job duration (unit tests + APK + lint) | lower | 3m26s–4m56s over the last five runs | GitHub Actions run page / checks |
| M13 | Debug APK size | lower | no baseline yet (artifact uploaded, size not read here) | download `lich-van-nien-debug-apk` artifact from the run page |
| M14 | Cold start time / memory | lower | no baseline yet (no device) | Android Studio profiler or Macrobenchmark on a device |
| M15 | Unit test line coverage | higher | no baseline yet (no coverage tool configured) | add JaCoCo and run `./gradlew :app:testDebugUnitTest jacocoTestReport` |
| M16 | Dependency vulnerabilities | lower | no baseline yet (no scanner configured) | e.g. OWASP dependency-check or Dependabot alerts on GitHub |
| M17 | Runtime dependencies | lower | 15 `implementation` entries (one Compose BOM platform); no dynamic versions | `app/build.gradle.kts`, `gradle/libs.versions.toml` |

## Protected indicators (must not regress)

- P1: every `@Test` in `app/src/test` passes in GitHub Actions.
- P2: `:app:assembleDebug` builds and uploads the APK artifact.
- P3: `:app:lintDebug` passes with no errors and no more than 25 warnings.
- P4: public behaviour and stored data formats stay compatible (events JSON, Sổ Giỗ JSON, Gia phả
  JSON/CSV, preferences keys, exported backup JSON); no feature is removed.
- P5: no new runtime dependency without an explicit reason and risk note.
- P6: no secrets committed.

## Accept-bar for a change ("better" definition)

A change is kept only if it improves at least one indicator above, does not worsen P1–P6, survives
the adversarial review in `IMPROVEMENT_LOG.md`, and carries before/after evidence from a real CI run
(or an exact static count when no runtime measurement applies).
