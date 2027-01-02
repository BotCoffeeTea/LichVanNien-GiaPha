# Metrics — Lịch Vạn Niên & Gia Phả Việt

Baseline measured on 2027-01-01 from the repository at commit `11f99c6` (branch
`design/heritage-modern`) with repository search/file tools and GitHub Actions history. No shell,
emulator or device is available in this environment, so runtime metrics and coverage are marked
"no baseline yet" rather than guessed.

## Indicators and baseline

| # | Indicator | Direction | Baseline | How to reproduce |
|---|---|---|---|---|
| M1 | JVM unit test methods (`@Test`) | higher | 175 in 32 files (was 171 in 31 files) | `grep -rE '^\s*@Test' app/src/test \| wc -l` (here: search `@Test` in `app/src/test`) |
| M2 | Test Kotlin files | higher | 32 | `find app/src/test -name '*.kt' \| wc -l` |
| M3 | Main Kotlin source files | context | 112 | `find app/src/main -name '*.kt' \| wc -l` |
| M4 | Files over the 800-line convention | lower | 0 (largest `SoGioTab.kt`, 718 lines; `GiaPhaTab.kt` 709 lines) | `wc -l $(find app/src/main -name '*.kt') \| sort -n \| tail` |
| M5 | TODO/FIXME/XXX/HACK markers in Kotlin sources | lower | 0 | `grep -rnE '\b(TODO\|FIXME\|XXX\|HACK)\b' app/src/main --include='*.kt'` |
| M6 | Duplicate Sổ Giỗ JSON readers | lower | 1 (`GioBookRepository.read`; the lock-screen bar now uses it too — AIC-2) | search `lv_anniversary_book_v1.json` readers in `app/src/main` |
| M7 | Picked document import size bound | bounded | `TextInputLimit`: 2,000,000 chars for event backup/Sổ Giỗ/CSV, 10,000,000 for Gia phả archive JSON; `EventBackup.readLimited` delegates (AIC-3, AIC-28) | `TextInputLimit.kt`, `EventBackup.kt`, `EventBackupControls.kt`, `GiaPhaTab.kt`, `SoGioTab.kt` |
| M8 | README references to non-existent packages/files | lower | 0 (was 3: `ui/family`, `ui/prayers`, `family_members.json` — fixed in AIC-1) | compare README structure/data sections with `app/src/main/java/com/lichvannien/giapha/ui` and JSON store names |
| M9 | Shared icon-only controls without accessibility label | lower | 0 (was 2: legacy `AppHeader` back and `FavoriteStar` — fixed in AIC-4) | review `com.lichvannien.giapha.ui.Theme.kt` and `com.lichvannien.giapha.ui.vankhan.VanKhanScreen.kt` |
| M10 | Android lint warnings | lower | 25 (all dependency/version notices) at run 53163701439 | CI log `Lint report summary`, artifact `android-lint-report` |
| M10b | Detekt findings (curated rule set in `config/detekt/detekt.yml`) | lower | 0 at ratcheted thresholds CyclomaticComplexMethod 95 / LongMethod 500 (run 53315637531); first run found 12 complexity findings (worst: MemberFormScreen 102, GiaPhaTab 554 lines, kinship 91, ModernPrayerRenderer 457 lines — renderer split AIC-15, kinship extracted AIC-17, family UI/tree split AIC-21, screen sections split AIC-22) | CI step `Static analysis (detekt)`, report `app/build/reports/detekt/detekt.txt` |
| M10c | Instrumented Compose/RemoteViews UI tests | higher | 31 test methods in 18 files (`LichTopBarTest` ×2, `AppHeaderTest`, `VanKhanFavoritesTest`, `ClassicalPrayerFillTest`, `EventDetailScreenTest` ×2, `HolidayDetailDialogTest`, `MonthObservancesScreenTest`, `DayDetailScreenTest` ×2, `TreeBitmapTest` ×2, `SettingsScreenTest`, `AppearanceScreenTest`, `PermissionsScreenTest`, `AutoWallpaperScreenTest`, `WallpaperScreenTest` ×3, `EventEditorScreenTest` ×4, `MemberFormScreenTest` ×2, `WidgetLayoutTest` ×3, `WidgetRenderingTest` ×2), all pass on an API 30 emulator (latest run 53315637531) | CI job `instrumented`, report artifact `android-instrumented-test-report` |
| M11 | Android lint errors | lower | 0 | same as M10 |
| M12 | CI job durations | lower | build job 2m 48s (unit + APK, JaCoCo, detekt, ktlint, lint) and instrumented job 4m 14s (total 4m 18s) in run 53315637531; earlier: build 3m 20s / instrumented 3m 45s in run 53310122593, build 3m 29s / instrumented 3m 32s in run 53306069061, build 2m 50s / instrumented 3m 6s in run 53309670863 | GitHub Actions run page / checks |
| M13 | Debug APK size | lower | no baseline yet (artifact uploaded, size not read here) | download `lich-van-nien-debug-apk` artifact from the run page |
| M14 | Cold start time / memory | lower | no baseline yet (no device) | Android Studio profiler or Macrobenchmark on a device |
| M15 | Unit test coverage (JaCoCo, debug unit tests) | higher | LINE 14.9% (2039/13656), BRANCH 8.1% (1086/13483), INSTRUCTION 10.0% (17162/172199), COMPLEXITY 9.2% (912/9904), METHOD 16.1% (504/3127), CLASS 10.2% (89/869) — run 53315637531; **ratchet floor in CI: LINE ≥ 12.5%**; earlier baselines: LINE 14.9% (run 53310122593), 15.0% (run 53306069061 and run 53309670863), 14.9% (run 53294350625), 15.0% (run 53291325517), 14.3% (run 53265002114), 14.6% (run 53259197303), 14.7% (`4eb66e8`), 13.7% (`be88450`), 13.0% (`0b7370e`), 11.3% (`1353bfc`), 11.2% (`8fc3830`) | `./gradlew :app:jacocoTestReport`, numbers printed in the CI `Code coverage (JaCoCo)` step and job summary; report artifact `android-coverage-report` |
| M16 | Dependency vulnerabilities | lower | no offline scanner; Dependabot configured (weekly `gradle` and `github-actions` checks, max 5 PRs each) in `.github/dependabot.yml` | GitHub Insights → Dependency graph / Dependabot alerts |
| M17 | Runtime dependencies | lower | 15 `implementation` entries (one Compose BOM platform); no dynamic versions; upgraded to AGP 8.9.1, Kotlin 2.1.20, Compose BOM 2025.05.00, compileSdk/targetSdk 36 | `app/build.gradle.kts`, `gradle/libs.versions.toml` |
| M18 | SDK level | higher | compileSdk/targetSdk 36 (was 35), minSdk 26; Gradle 8.14.3 (was 8.11.1, AIC-12) | `app/build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties` |
| M19 | Kotlin style rules gated by ktlint | higher | 2 curated rules enabled (`no-wildcard-imports`, `no-trailing-spaces`) in `.editorconfig` via ktlint plugin 15.0.1; `ktlintFormat` available; remaining standard rules staged (TD-13) | `./gradlew :app:ktlintCheck`, CI step `Kotlin style (ktlint)` |

## Protected indicators (must not regress)

- P1: every `@Test` in `app/src/test` passes in GitHub Actions.
- P2: `:app:assembleDebug` builds and uploads the APK artifact.
- P3: `:app:lintDebug`, `:app:detekt` and `:app:ktlintCheck` pass (no lint errors, no detekt findings,
  curated ktlint rules clean; lint warning count is read from the CI log — 25 before the SDK 36
  upgrade, not re-read after it), JaCoCo LINE coverage stays ≥ 12.5%, and the `instrumented` job's
  Compose tests pass on API 30.
- P4: public behaviour and stored data formats stay compatible (events JSON, Sổ Giỗ JSON, Gia phả
  JSON/CSV, preferences keys, exported backup JSON); no feature is removed.
- P5: no new runtime dependency without an explicit reason and risk note.
- P6: no secrets committed.

## Accept-bar for a change ("better" definition)

A change is kept only if it improves at least one indicator above, does not worsen P1–P6, survives
the adversarial review in `IMPROVEMENT_LOG.md`, and carries before/after evidence from a real CI run
(or an exact static count when no runtime measurement applies).

## Cycle results

| Cycle | Axis | Indicator move | CI evidence |
|---|---|---|---|
| AIC-1 | DX / docs | M8 stale README references 3 → 0; commands listed 1 → 3; README 62 → 100 lines | docs commit `3b760af`, run 53169069955 PASS |
| AIC-2 | Code quality / reliability | M6 duplicate Sổ Giỗ readers 2 → 1; `LockscreenCalendar.kt` 254 → 235 lines | commit `943465d`, run 53169186389 PASS |
| AIC-3 | Reliability / input boundary | M7 import read unbounded → 2,000,000 chars; M1 135 → 137 | commit `dc9ef57`, run 53169636289 PASS |
| AIC-4 | Accessibility | M9 unlabeled shared icon-only controls 2 → 0 | commit `8938704`, run 53169666333 PASS |
| AIC-5 | Tooling: coverage + static analysis | M15 baseline measured (LINE 11.2%); M10b detekt 12 → 0; wildcard imports 5 → 0 | commits `4832c09`, `297aba8`, `8fc3830`, `e8b8cee`; builds in runs 53171821862 (failed, config), 53172500981 (failed, findings), 53173274590 PASS |
| AIC-6 | Testing: instrumentation | M10c 0 → 2 Compose tests passing on emulator API 30 | commit `fc40cd1`, run 53173298743 PASS (build + instrumented) |
| AIC-7 | Build: TD-10 upgrade | M18 compileSdk/targetSdk 35 → 36; AGP 8.9.1 / Kotlin 2.1.20 / Gradle 8.11.1 / Compose BOM 2025.05.00; M15 LINE 11.3% | commit `1353bfc`, run 53173336103 PASS (build + instrumented) |
| AIC-8 | Testing: prayer renderer + warnings | M15 LINE 11.3% → 13.0% (BRANCH 6.4% → 7.0%); M1 137 → 146; compiler warnings 4 → 0 | commits `0b7370e`, `7ae99eb`, runs 53175977498 and 53176863465 PASS (build + instrumented) |
| AIC-9 | CI/security guardrails | coverage ratchet floor LINE ≥ 11.0%; M16 Dependabot configured for Gradle + Actions | commit `cdc6b49`, run 53175995928 PASS (build + instrumented) |
| AIC-10 | Testing: favorites flow | M10c 2 → 4 instrumented tests (3 files); favorites star/chip flow verified on emulator | commit `b166e33`, run 53232535070 PASS (build + instrumented) |
| AIC-11 | CI maintenance | GitHub Actions at Node 24 majors; CI annotations 2 → 1 | commit `04e72fc`, run 53232566831 PASS (build + instrumented) |
| AIC-12 | Build maintenance | M18 Gradle 8.11.1 → 8.14.3 with AGP 8.9.1 unchanged | commit `b783ca2`, run 53238289745 PASS (build + instrumented) |
| AIC-13 | Code style tooling | ktlint 15.0.1 added; M19 2 curated rules gated + formatter tasks | commit `9eae953`, run 53238311790 PASS (build + instrumented) |
| AIC-14 | Testing: prayer profile fill | M10c 4 → 5 instrumented tests (4 files); fill/restore flow verified on emulator | commit `76002fb`, run 53238334081 PASS (build + instrumented) |
| AIC-15 | Code quality: complexity (TD-12) | `ModernPrayerRenderer.render` 457 lines → 14 + two helpers; templates unchanged; detekt thresholds +2 params; M15 LINE measured 13.7% | commits `d2ff9f8` (compile failure), `be88450` (fix), run 53239690047 PASS (build + instrumented) |
| AIC-16 | Structure: single package root | `com.lichviet.offline` references in `app/` 179 → 0; files moved 36; TD-5 closed | commits `61619be`, `b911785`, run 53247857997 PASS (build + instrumented) |
| AIC-17 | Correctness: kinship terms | kinship tests 0 → 9; M1 146 → 155; `GiaPhaHelpers.kt` 669 → 494 lines; `KinshipCalculator` extracted | commits `266f973`, `5e315be`; runs 53251831468 and 53253049133 PASS (build + instrumented) |
| AIC-18 | Reliability: giỗ notifications | `GiReminderPlanner` pure planner with Cáo Giỗ precedence and stable ids; M1 155 → 160; CI coverage floor 11.0% → 12.5% | commit `5e315be`, run 53251831468 PASS (build + instrumented) |
| AIC-19 | Correctness: giỗ calendar days across DST | `resolveOccurrence` uses `LocalDate`/`ChronoUnit`; M1 160 → 161; M15 14.6% at floor 12.5% | commit `be60ed1`, run 53253049133 PASS (build + instrumented) |
| AIC-20 | Reliability: giỗ alarm local time + reschedule | one-shot exact/inexact alarm, reschedule on fire and boot/time/timezone/date/package change; `GiReminderSchedule` + 4 tests; M1 161 → 165; TD-6 closed | commit `4eb66e8`, run 53255032414 PASS (build + instrumented) |
| AIC-21 | Testing: Compose screens + complexity (TD-12) | M10c 5 → 13 instrumented tests (9 files); `MemberFormScreen`, `GiaPhaTab` dialogs and `buildTreeBitmap` split; detekt Cyclomatic 105 → 95, LongMethod 560 → 500; M10b 0 findings | commits `ad7b9b5`, `b5cae3d` (instrumented fail 2 tests), `e998c5f` (fix), run 53259197303 PASS (build + instrumented) |
| AIC-22 | Testing: settings/wallpaper/event/member forms + complexity (TD-12) | M10c 13 → 25 instrumented tests (16 files); GiaPhaTab filters, MemberForm sections, MemberDetail, SoGioTab, EventEditorScreen and PhotoEditor split into helpers; M4 0 files over 800 (largest 704); M15 LINE 14.6% → 14.3%; M10b 0 findings | commits `63c73a5`, `1e77d9a` (file split), run 53265002114 PASS (build + instrumented) |
| AIC-23 | Widgets: four shared-data variants per design spec | M1 165 → 171 JVM tests (31 files); M10c 25 → 28 emulator tests (17 files) including RemoteViews inflation; M3 104 → 111 main files; M15 LINE 14.3% → 15.0% (2039/13625), BRANCH 8.0% → 8.1%; M10b 0 findings; 4 widget providers share one resolver/model, no second calendar algorithm, one inexact midnight alarm; M12 build 3m55s / instrumented 3m36s (total 3m55s) | commits `c699c8a`, `8b7992f`, `4aca3e6` (instrumented fail caught RemoteViews issues), `9729c5e` (fix), run 53279920042 PASS (build + instrumented) |
| AIC-24 | Widget performance + emulator renderer actions | M10c 28 → 30 emulator tests (18 files) with RemoteViews.apply action assertions; `updateAll` skips model/file load when zero widgets; M1 171 unchanged; M15 LINE 15.0% / BRANCH 8.0%; M10b 0 findings | commits `5d99af9`, `a017b1e` (fixture fix), run 53291325517 PASS (build + instrumented) |
| AIC-25 | Widget clock freshness | clock updates every minute from system local time via a pure `WidgetClockSchedule` (next-minute +500 ms, 24h `HH:mm`), an inexact non-wakeup per-minute `setWindow` alarm and partial RemoteViews clock update without loading events/Sổ Giỗ; M1 171 → 173 JVM tests (32 files); M3 111 → 113 main files; M15 LINE 15.0% → 14.9% (2041/13680), BRANCH 8.0% (1084/13471); M10b 0 findings; M12 build 2m 20s / instrumented 3m 36s (total 3m 40s) | commit `d89d09d`, run 53294350625 PASS (build + instrumented) |
| AIC-26 | Widget clock via framework TextClock | all four widget layouts use supported `TextClock` (`HH:mm` both modes) instead of app alarm + partial update; removes `WidgetClockSchedule`, `WidgetClockTicker`, tick action and 2 JVM tests; M1 173 → 171 tests (31 files); M3 113 → 111 main files; M15 LINE 14.9% → 15.0% (2037/13623), BRANCH 8.0% (1084/13467); M10b 0 findings; M12 build 3m 29s / instrumented 3m 32s (total 3m 35s) | commit `47b0c7f` (branch `fix/audit-hardening`), run 53306069061 PASS (build + instrumented) |
| AIC-27 | Solar terms on their start date | `LunarCalendar.solarTerm` samples local end-of-day so term days match Vietnamese almanac and the imported prayer renderer for every day of 2024; adds 2 tests (known dates + exhaustive 366-day cross-engine check); M1 171 → 173 (31 files); M15 unchanged LINE 15.0% / BRANCH 8.0%; M10b 0 findings; M12 build 2m 50s / instrumented 3m 6s (total 3m 10s) | commit `c1664d4`, run 53309670863 PASS (build + instrumented) |
| AIC-28 | Bounded, off-main-thread Gia phả/Sổ Giỗ imports | shared `TextInputLimit` caps picked documents (2M chars events/Sổ Giỗ/CSV, 10M Gia phả archive JSON) and GiaPhaTab/SoGioTab read on `Dispatchers.IO`; M1 173 → 175 tests (32 files); M3 111 → 112 main files; M4 largest `SoGioTab.kt` 718 lines (0 over 800); M15 LINE 14.9% (2039/13645), BRANCH 8.1% (1086/13475); M10b 0 findings; M12 build 3m 20s / instrumented 3m 45s (total 3m 48s) | commit `bebfa71`, run 53310122593 PASS (build + instrumented) |
| AIC-29 | Lunar leap month preserved in event editor | editor keeps existing `lunarLeap` through preview/validation/save, takes it from `solarToLunar` on calendar switch, clears it on field edit and shows "Tháng nhuận"; adds 1 emulator round-trip test; M10c 30 → 31 tests (18 files); M1 unchanged 175 (32 files); M15 LINE 14.9% (2039/13656), BRANCH 8.1% (1086/13483); M10b 0 findings (after fixing `LongParameterList 14/14`); M12 build 2m 48s / instrumented 4m 14s (total 4m 18s) | commits `46db8ab` (detekt failure), `d1e229a` (fix), run 53315637531 PASS (build + instrumented) |
