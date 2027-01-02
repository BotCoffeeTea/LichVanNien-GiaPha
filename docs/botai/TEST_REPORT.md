# Test Report

## Verified in CI
- Run 53315637531, commit `d1e229a` (branch `fix/audit-hardening`, not yet merged to `Main`) — `build` PASS (2m 48s: 175 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (4m 14s, total 4m 18s): 31 Compose/bitmap/RemoteViews emulator tests in 18 files pass; coverage INSTRUCTION 10.0% (17162/172199), BRANCH 8.1% (1086/13483), LINE 14.9% (2039/13656), COMPLEXITY 9.2% (912/9904), METHOD 16.1% (504/3127), CLASS 10.2% (89/869). This run verifies the lunar leap-month flag is preserved when editing an existing event; preceding commit `46db8ab` passed instrumented but failed build at detekt (`LongParameterList 14/14` on `EventTimeSection`), fixed in `d1e229a`.
- Run 53310122593, commit `bebfa71` (branch `fix/audit-hardening`, not yet merged to `Main`) — `build` PASS (3m 20s: 175 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (3m 45s, total 3m 48s): 30 Compose/bitmap/RemoteViews emulator tests in 18 files pass; coverage INSTRUCTION 10.0% (17162/172005), BRANCH 8.1% (1086/13475), LINE 14.9% (2039/13645), COMPLEXITY 9.2% (912/9897), METHOD 16.1% (504/3124), CLASS 10.2% (89/869). This run verifies the shared bounded `TextInputLimit` reader and background document reads for Gia phả archive/CSV and Sổ Giỗ backups, after the solar-term correction below; real SAF picker flows on a device remain QA (T-07).
- Run 53309670863, commit `c1664d4` (branch `fix/audit-hardening`) — `build` PASS (2m 50s: 173 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (3m 6s, total 3m 10s): 30 emulator tests in 18 files pass; coverage INSTRUCTION 10.0% (17147/171755), BRANCH 8.0% (1084/13467), LINE 15.0% (2037/13623), COMPLEXITY 9.2% (910/9886), METHOD 16.1% (503/3117), CLASS 10.2% (88/862). This run verifies solar terms are shown on the local date containing the term instant (all 366 days of 2024 match the imported prayer calendar).
- Run 53306069061, commit `47b0c7f` (branch `fix/audit-hardening`, not yet merged to `Main`) — `build` PASS (3m 29s: 171 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (3m 32s, total 3m 35s): 30 Compose/bitmap/RemoteViews emulator tests in 18 files pass; coverage INSTRUCTION 10.0% (17147/171755), BRANCH 8.0% (1084/13467), LINE 15.0% (2037/13623), COMPLEXITY 9.2% (910/9886), METHOD 16.1% (503/3117), CLASS 10.2% (88/862). This run verifies the widget clock moved to the framework `TextClock` (all four layouts inflate `TextClock` with `HH:mm` in both modes) and the removal of the app alarm/partial-update ticker; real launcher ticking across screen off/on remains device QA (T-07).
- Run 53294350625, commit `d89d09d` — `build` PASS (2m 20s: 173 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (3m 36s, total 3m 40s): 30 Compose/bitmap/RemoteViews emulator tests in 18 files pass; coverage INSTRUCTION 10.0% (17210/172037), BRANCH 8.0% (1084/13471), LINE 14.9% (2041/13680), COMPLEXITY 9.2% (913/9894), METHOD 16.2% (506/3125), CLASS 10.3% (89/864). This run verifies the widget clock updating from system local time every minute through a pure schedule/formatter, an inexact non-wakeup alarm and partial RemoteViews clock update; real per-minute delivery on a launcher remains device QA (T-07).
- Run 53291325517, commit `a017b1e` — `build` PASS (3m12s: 171 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (3m56s, total 3m56s): 30 Compose/bitmap/RemoteViews emulator tests in 18 files pass; coverage INSTRUCTION 10.0% (17184/171816), BRANCH 8.0% (1084/13467), LINE 15.0% (2039/13629), COMPLEXITY 9.2% (911/9887), METHOD 16.2% (504/3118), CLASS 10.2% (88/862). This run verifies widget idle-load skipping and full RemoteViews renderer action application; first attempt `5d99af9` build PASS and instrumented failed one new renderer fixture assertion (holiday data still present in the “empty” fixture), fixed in `a017b1e`.
- Run 53279920042, commit `9729c5e` — `build` PASS (3m55s: unit tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and `instrumented` PASS (3m36s, total 3m55s): 28 Compose/bitmap/RemoteViews emulator tests in 17 files and 171 JVM tests pass; coverage INSTRUCTION 10.0% (17184/171794), BRANCH 8.1% (1084/13461), LINE 15.0% (2039/13625), COMPLEXITY 9.2% (911/9884), METHOD 16.2% (504/3118), CLASS 10.2% (88/862). This run delivers the four-shared-data widget suite from `docs/WIDGET_DESIGN_SPEC.md`; the first attempt `c699c8a` failed three new resolver assertions (wrong expected Can Chi and test dates near holidays), fixed in `8b7992f`; `4aca3e6` passed build but its new `WidgetLayoutTest` failed on the emulator because a plain `View` divider is rejected by RemoteViews and the test asserted on the parent instead of the returned inflated view, fixed in `9729c5e`.
- Run 53265002114, commit `1e77d9a` — `build` PASS (3m 46s: unit tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings at CyclomaticComplexMethod 95 / LongMethod 500, ktlint, lint) and `instrumented` PASS (3m 21s, total 3m 50s): 25 Compose/bitmap emulator tests in 16 files and 165 JVM tests pass; coverage INSTRUCTION 9.5% (16056/168953), BRANCH 8.0% (1065/13375), LINE 14.3% (1887/13214), COMPLEXITY 8.8% (853/9735), METHOD 15.1% (454/3013), CLASS 9.6% (81/844).
- Run 53263762684, commit `63c73a5` — `build` PASS (2m 43s) and `instrumented` PASS (3m 58s, total 4m 2s): the same 25 emulator tests pass before the Gia pha / Sổ Giỗ file split.
- Run 53259197303, commit `e998c5f` — `build` PASS (3m 36s: unit tests, debug APK, JaCoCo floor 12.5%, detekt at tightened thresholds, ktlint, lint) and `instrumented` PASS (3m 44s, total 3m 48s): 13 Compose/bitmap emulator tests and 165 JVM tests pass; coverage INSTRUCTION 9.8% (16056/164160), BRANCH 8.7% (1065/12293), LINE 14.6% (1887/12926), COMPLEXITY 9.3% (853/9128), METHOD 15.4% (454/2947), CLASS 9.6% (81/848).
- Run 53258501044, commit `b5cae3d` — `build` PASS (3m 48s) and `instrumented` FAILED: two of the new tests failed (DayDetail dialog had two "Quay lại" nodes after dismissal; Holiday dialog "Thêm"/"Quay lại lịch" buttons were below the scroll viewport). Fixed in `e998c5f` by splitting the day detail test and using `performScrollTo()` on dialog buttons.
- Run 53255032414, commit `4eb66e8` — `build` PASS (2m 53s) and `instrumented` PASS (3m 42s, total 3m 46s): giỗ reminder alarm uses one-shot exact/inexact scheduling with reschedule on fire and on boot/time/timezone/date/package changes; `GiReminderSchedule` unit-tested (4 tests); coverage INSTRUCTION 9.8% (16056/164161), BRANCH 8.7% (1065/12263), LINE 14.7% (1887/12862), COMPLEXITY 9.4% (853/9098), METHOD 15.5% (454/2932); 165 JVM tests and 5 emulator tests pass.
- Run 53253049133, commit `be60ed1` — `build` PASS (2m 51s: unit tests, debug APK, JaCoCo floor 12.5%, detekt, ktlint, lint) and `instrumented` PASS (3m 38s, total 3m 42s): `GiaPhaHelpers.resolveOccurrence` now counts calendar days across DST; coverage INSTRUCTION 9.7% (15931/163981), BRANCH 8.6% (1055/12251), LINE 14.6% (1876/12848), COMPLEXITY 9.3% (844/9084), METHOD 15.4% (449/2924), CLASS 9.3% (79/845); 161 JVM tests and 5 emulator tests pass.
- Run 53251831468, commit `5e315be` — `build` PASS (3m 44s) and `instrumented` PASS (3m 25s): kinship terms fixed with 9 tests and giỗ reminder planning extracted to `GiReminderPlanner` with 5 tests (Cáo Giỗ notice on the day before when default `[7,3,1,0]` led days are selected, stable notification id per giỗ); coverage LINE 14.7% (1885/12857), BRANCH 8.6% (1055/12251); CI coverage floor raised to LINE 12.5%.
- Run 53247857997, commit `b911785` — `build` PASS and `instrumented` PASS (3m 36s total; coverage LINE 13.7% / BRANCH 7.5%, detekt/ktlint/lint pass): imported suites, tests and manifest receivers moved to `com.lichvannien.giapha`; all 146 JVM tests and 5 emulator tests pass.
- Run 53239690047, commit `be88450` — `build` PASS (6m 03s, including the ktlint, detekt and lint steps) and `instrumented` PASS (5m 29s): the renderer split compiles and the prayer tests/19-template smoke test pass; coverage INSTRUCTION 9.2% (14987/163770), BRANCH 7.5% (915/12225), LINE 13.7% (1749/12811), COMPLEXITY 8.5%.
- Run 53238334081, commit `76002fb` — `build` PASS (5m 06s, including the ktlint, detekt and lint steps) and `instrumented` PASS (4m 27s): `ClassicalPrayerFillTest` fills a classical prayer from the saved profile and restores the original text on the API 30 emulator.
- Run 53238311790, commit `9eae953` — `build` PASS (4m 31s, `Kotlin style (ktlint)` step PASS 12s) and `instrumented` PASS (4m 40s): ktlint plugin 15.0.1 with curated `.editorconfig` rules.
- Run 53238289745, commit `b783ca2` — `build` PASS (5m 30s) and `instrumented` PASS (5m 38s): Gradle wrapper 8.11.1 → 8.14.3 with AGP 8.9.1 and Kotlin 2.1.20 unchanged.
- Run 53238840730, commit `d2ff9f8` — both jobs failed at `:app:compileDebugKotlin` (`ModernPrayerRenderer.kt:661:1 Syntax error: Expecting a top level declaration`, a stray closing brace left by the renderer split); fixed in `be88450`, verified by the run listed below.
- Run 53232566831, commit `04e72fc` — `build` PASS (5m 41s) and `instrumented` PASS (4m 24s): GitHub Actions updated to checkout v7, setup-java v6, upload-artifact v7 and setup-gradle v6 (CI annotations 2 → 1, Node 20 warnings gone).
- Run 53232535070, commit `b166e33` — `build` PASS (4m 01s) and `instrumented` PASS (5m 43s): `VanKhanFavoritesTest` drives the prayer favorite star and "Yêu thích (1)" chip on an API 30 emulator.
- Run 53176863465, commit `7ae99eb` — `build` PASS (4m 40s) and `instrumented` PASS (4m 54s): smoke test over all 19 modern prayer templates (short text / raw `${` placeholders).
- Run 53175995928, commit `cdc6b49` — `build` PASS (5m 37s, including the new LINE ≥ 11.0% coverage floor check) and `instrumented` PASS (5m 18s): coverage ratchet floor and `.github/dependabot.yml`.
- Run 53175977498, commit `0b7370e` — `build` PASS (5m 28s) and `instrumented` PASS (5m 37s): `ModernPrayerRendererTest` (9 new tests) raises coverage to LINE 13.0% (1662/12804), BRANCH 7.0% (856/12220), METHOD 14.6%; compiler warnings cleared (AutoMirrored icons, redundant lunar condition).
- Run 53173336103, commit `1353bfc` — `build` PASS (3m 51s: unit tests + debug APK 2m 31s, JaCoCo 2s, detekt 7s, Android lint 55s) and `instrumented` PASS (5m 16s, API 30 emulator): AGP 8.9.1, Kotlin 2.1.20, Gradle 8.11.1, Compose BOM 2025.05.00, compileSdk/targetSdk 36; coverage LINE 11.3% (1441/12805), BRANCH 6.4%; detekt 0 findings after the ratchet.
- Run 53173298743, commit `fc40cd1` — `build` PASS (4m 57s) and `instrumented` PASS (4m 54s): two Compose instrumentation tests on an API 30 emulator; coverage printed to the job summary and uploaded as `android-coverage-report`.
- Run 53173274590, commit `e8b8cee` — `build` PASS (5m 11s): detekt 0 findings after ratcheting thresholds to the current code; coverage LINE 11.2%.
- Run 53172500981, commit `8fc3830` — failed at `:app:detekt` with 12 complexity findings (worst MemberFormScreen 102, GiaPhaTab 554 lines, kinship 91, ModernPrayerRenderer 457 lines); coverage step passed with the first baseline (LINE 11.2%, BRANCH 6.4%); fixed by ratcheting thresholds in `e8b8cee`.
- Run 53171821862, commit `4832c09` — failed at `:app:detekt` with 4 invalid config properties (rule-set `Active` casing, `ReturnCount` in the wrong rule set); the JaCoCo step passed and produced coverage; config fixed in `297aba8` and `8fc3830`.
- Run 53169666333, commit `8938704` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 13s job); accessibility labels on the legacy back button and prayer favorite star (AIC-4).
- Run 53169636289, commit `dc9ef57` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 06s job); 2,000,000-character cap on event backup import plus two new tests (AIC-3).
- Run 53169186389, commit `943465d` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 23s job); lock-screen bar reads Sổ Giỗ through the shared `GioBookRepository` (AIC-2).
- Run 53169069955, docs commit `3b760af` — PASS (4m 12s job); README rewrite and AIC-1 log (the preceding setup-docs commit `f2aee0f` has no check run recorded; the same docs series is verified by this run).
- Run 53163701439, commit `0baf125` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (4m 24s job); calendar giỗ de-duplication scoped to the reminder's own date.
- Run 53163079227, commit `25a6f99` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 26s job); giỗ name matching in the calendar, shared `GiTitle` helper and preserved reminder lead days.
- Run 53163556257, docs commit `f33d436` — PASS (4m 56s job); docs for the calendar giỗ de-duplication and reminder fixes.
- Run 53162555942, commit `6c63450` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 33s job); memorial events labelled "Ngày giỗ" and a Sổ Giỗ giỗ hidden once its reminder exists.
- Run 53158826807, commit `7bcabf5` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 37s job); "Tạo nhắc" on a Sổ Giỗ entry creates or updates the annual lunar giỗ reminder.
- Run 53159423814, docs commit `c2ef1bc` — PASS (3m 11s job); docs for the Sổ Giỗ giỗ reminder.
- Run 53153413843, commit `8d51956` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 00s job); prayer favorites with local persistence and filter chip.
- Run 53152986052, docs commit `b676034` — PASS (4m 45s job); docs for giỗ reminder lead choice.
- Run 53152343568, commit `2be0d96` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (4m 07s job); reminder lead choice when creating a giỗ reminder.
- Run 53151624491, docs commit `c577325` — PASS (2m 51s job); docs for monthly observances text sharing.
- Run 53151088626, commit `68887bc` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 26s job); sharing the monthly Lễ & Giỗ list as text.
- Run 53149923379, docs commit `c826aee` — PASS (3m 31s job); docs for Events and Sổ Giỗ search.
- Run 53148854863, commit `bdbd93b` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (4m 17s job); diacritic-insensitive search for Events and Sổ Giỗ.
- Run 53145217961, commit `4791af4` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 04s job); birthday reminder creation from member profile.
- Run 53142679447, commit `9075993` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (2m 50s job); Sổ Giỗ anniversaries in 4×2 widget.
- Run 53140836304, commit `52eed5d` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 32s job); diacritic-insensitive search in Gia phả and Văn khấn (fixes two failed test assertions from run 53140015574 for `cd2a792`).
- Run 53138196772, commit `8272c1b` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 25s job); wallpaper PNG sharing.
- Run 53136046486, commit `7066ba1` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 09s job); giỗ reminder creation from member profile.
- Run 53136692012, docs commit `0f89e58` — failed before compiling at `:app:checkDebugAarMetadata` because Maven Central returned HTTP 429 Too Many Requests for `androidsvg-aar-1.4.pom` (transient infrastructure); code is identical to verified `7066ba1`.
- Run 53131890407, commit `f1068c1` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 39s job); Sổ Giỗ anniversaries in calendar Sắp tới.
- Run 53129884351, commit `4c8b0d4` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 12s job); Gia phả generation and birth-year filters.
- Run 53128026244, commit `41892a7` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (4m 34s job); monthly holidays, events and giỗ list.
- Run 53124478440, commit `7f5aac0` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 23s job); wallpaper aspect ratio selector.
- Run 53121313035, commit `b666c19` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 18s job); event month filter.
- Run 53115818866, commit `c9d5d9a` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 13s job); lock-screen bar options and preview.
- Run 53114336358, commit `ebc74aa` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 29s job); 4×2 lunar widget.
- Run 53112971776, commit `57cd4cd` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (2m 41s job); event backup/restore.
- Run 53110829387, commit `28c0721` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 10s job).
- Run 53110225609, commit `da80897` — PASS (4m 30s job); occursOn edge-case fixes and tests.
- Run 53108374055, commit `84e578a` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 19s job).
- Run 53107849677, commit `ee2987e` — PASS (4m 44s job); day-rollover UI refresh and weekday formatting test.
- Run 53102563320, commit `470800b` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 48s job).
- Run 53102014781, commit `8fb6362` — PASS (4m 19s job).
- Run 53098422288, commit `4fc10fb` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (4m 22s job); lock-screen bar refresh on giỗ edits.
- Run 53097867579, commit `d24cdbc` — PASS (4m 32s job); lock-screen calendar bar feature.
- Run 53085905110, commit `223dac7` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (2m 51s job); daily wallpaper refresh fix.
- Run 53026280415, commit `36ad330` — PASS (4m 13s job, docs).
- Run 53025719902, commit `3a87e3c` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (3m 11s job).
- Run 53025149230, commit `e78a3de` — PASS (3m 29s job).
- Run 53024508490, commit `5be5d8b` — PASS (3m 27s job); lint warnings 35 → 25 (remaining are dependency/targetSdk upgrade notices).
- Run 53023650228, commit `235070d` — PASS (2m 40s job); lint summary now printed in the log.
- Run 53022220931, commit `2444aa9` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (2m 26s job, APK and lint report uploaded).
- Run 53021752232, commit `ab98d7d` — lint gate added; failed with one `MissingPermission` error in `NotificationChannels`, fixed in `da3c682`/`2444aa9`.
- Run 53020585148, commit `b5231bf` — PASS (1m 35s job).
- Run 53020351020, commit `fc84b14` — PASS (1m 47s job).
- Run 53018810336, commit `08afcbc` — PASS (1m 47s job).
- Previous verified code commit: 39435d6 (run 53017152706) — PASS after the Văn Khấn/Gia Tiên import.

## JVM unit tests currently in `app/src/test`
- `core/calendar`: `LunarCalendarTest` (Tết 2024 conversion, pre-Tết year rollover, leap month 2023,
  round trips, impossible lunar days, Can Chi stability, solar terms on their start date including
  Lập xuân/Xuân phân/Hạ chí/Thu phân/Đông chí 2024, and exhaustive agreement with the imported prayer
  calendar's `tietKhiForDate` for all 366 days of 2024), `HolidayCatalogTest`, `CalendarFormatTest` (lunar names, weekday
  title case and solarLong), `PrayerSuggestionTest`, `LockscreenTextTest` (solar/lunar/Can Chi lines,
  leap marker, countdown formats, nearest picker, visibility options), `CalendarWidgetTextTest`
  (solar day, weekday, lunar line with leap marker, day/month Can Chi, countdown formats, nearest picker,
  Sổ Giỗ anniversary candidates and nearest giỗ selection),
  `MonthObservancesTest` (grouping by date and ascending order, holiday/event/giỗ counts and labels,
  event reminder text, disabled events skipped, annual lunar event matching, empty month counts and
  giỗ day-30 fallback to day 29 in a short lunar month, upcoming Sổ Giỗ occurrences sorted with invalid
  entries skipped, today included, past occurrence rolling to next year and day-30 fallback; memorial
  events labelled and counted as giỗ, a book giỗ hidden when its reminder id exists on that date, a
  second giỗ of the same lunar day kept, the book giỗ returning when its reminder is disabled, the
  book giỗ staying visible when its reminder fell on another date, same-name memorial dedupe in the
  month list and Sắp tới while a differently named giỗ stays).
- `core/calendar`: `GiTitleTest` (comparison key ignoring the "Giỗ / Ngày giỗ / Lễ giỗ" prefix, spacing
  and case, honour name preference, and different names kept apart).
- `core/widget`: `WidgetDataResolverTest` (6 tests: clock/weekday/solar/lunar/Can Chi/term/month-grid
  formatting; Monday-first grid covers the full current month with lunar days, out-of-month flags and
  today marking; a 28-day month starting Monday uses exactly four rows; holiday/personal/memorial
  candidates merge with "Việt Nam"/"Gia đình"/"Cá nhân" categories and date-first sorting; the list
  caps at three while keeping a lunar day-30 giỗ on the core day-29 fallback; a Sổ Giỗ entry whose
  reminder event exists is not repeated).
- `core/calendar`: `MonthObservancesTextTest` (shared text includes header, month title, summary
  counts, ascending day lines with solar date/weekday/lunar date/Can Chi, item titles with type labels
  and reminder times; empty month prints zero counts and its message with no bullet lines; leap lunar
  month marked "nhuận" and missing reminders omitted; title format).
- `data/model`: `WallpaperAspectTest` (default 9:20 frame 1080 × 2400, real dimensions and orientation for
  9:16 / 19.5:9 / 20:9, size labels, fallback to the default for missing or unknown persisted values).
- `core/events`: `EventScheduleTest` (recurrence, leap/lunar rollover, reminder instants, annual lunar
  events in leap years matching only the regular month, one-time leap-month events matching that month,
  annual 29/2 events matching 28/2 in other years, annual lunar day-30 events matching the day-29 fallback)
  and `EventMonthFilterTest` (no month keeps all, chosen month matches only that month, label format).
- `core/family`: removed with the old Gia Phả feature.
- Imported suites (all under the single `com.lichvannien.giapha` package root since the merge): `com.lichvannien.giapha.GiaPhaHelpersTest` (days-in-month, age text, gi milestones,
  honorific names, member ordering, sample tree, anniversary sanitizing, next gi occurrence, generation
  Roman labels I–XII, member filtering by generation and birth-year range combined with query,
  living/deceased, branch and null birth-year cases, diacritic-insensitive member query, CSV round trip
  with quotes/newlines/separators/BOM), `com.lichvannien.giapha.data.VietnameseSearchTest` (diacritic and
  đ/Đ removal, case folding, trim, decomposed input, matching, real mismatches and title/note multi-field
  matching) and `com.lichvannien.giapha.data.PrayerFavoritesTest` (modern and classical favorite keys,
  toggle add/remove, encode/parse round trip with blank lines, empty/null input, favorites chip combined
  with diacritic-insensitive search in both lists and with the classical category filter, unfavoriting
  removes from results) and `com.lichvannien.giapha.LichVietLunarCalendarTest` (Tết 2024 round trip, full-moon round
  trip, invalid lunar day rejection).
- `com.lichvannien.giapha.KinshipTest` (9 tests: same/missing members, spouse terms, direct
  parents/children with Bắc/Nam phrasing, parents-in-law and con dâu, spouse siblings staying at the
  same generation, stepmother, con dâu/con rể, older/younger paternal and maternal aunts/uncles, and
  an aunt's self-term for nephews by seniority), `com.lichvannien.giapha.GiOccurrenceTimeZoneTest`
  (calendar-day countdown across US spring-forward in `America/New_York`),
  `com.lichvannien.giapha.reminder.GiReminderPlannerTest` (day-before Cáo Giỗ notice with and
  without 1-day lead selected, giỗ-day message, selected 7-day countdown, unselected day empty),
  and `com.lichvannien.giapha.reminder.GiReminderScheduleTest` (hour parsing/clamping, later-today
  trigger, passed/now moves to tomorrow, spring-forward keeps 06:30 local as 10:30 UTC) — added in
  AIC-17…AIC-20.
- Export/rendering helpers: `BitmapBudgetTest` (small bitmaps unchanged, large bitmaps scaled to budget,
  long-side cap, invalid sizes), `data.TextInputLimitTest` (exact limit accepted, limit + 1 rejected,
  empty input and negative limit), `ui.vankhan.VankhanTextTest` (`escapeHtml`, `fillClassical`),
  `com.lichvannien.giapha.data.ModernPrayerRendererTest` (9 tests: đống thổ owner/address/region lines
  for Bắc/Trung/Nam, borrowing-age branch, cất nóc owner and borrower branches, wedding bride/groom
  names, giỗ honourific by role, blank fill dots, unknown-id fallback, a smoke pass across all 19
  modern prayer ids for short text or raw `${` placeholders, and `honorificName` role/gender/auto
  cases),
  `util.ExportUtilsTest` (print HTML title escaping), `wallpaper.WallpaperLinesTest` (custom line
  texts for solar/lunar dates, leap month, hours, three events, Tết countdown and line clamping),
  `wallpaper.WallpaperShareTest` (PNG file name with date/template/measured size and chooser title
  naming current template/aspect),
  `wallpaper.WallpaperRefreshRulesTest` (next midnight refresh instant around 00:00–00:01 and due check),
  `core.calendar.LockscreenTextTest` (solar/lunar/Can Chi lines, leap month, countdown formats, nearest
  upcoming picker), and `com.lichvannien.giapha.data.EventBackupTest` (id merge adds, updates, skips
  duplicate ids, keeps disabled events and fields untouched when nothing is imported; bounded read
  returns empty/small/at-limit documents and rejects a document one character over the
  2,000,000-character cap) and
  `com.lichvannien.giapha.data.GiReminderEventBuilderTest` (annual lunar memorial event with requested
  time/title/lunar date, existing event update without duplicate preserving note but taking the newly
  chosen lead days, lead choices 0/1/3/7 applied with clamping for negative and >365 values, stable-id
  match after rename, valid anchor year for lunar day 30 in a short month, invalid input rejection,
  reminder time parsing and created/existing messages including the lead phrase, plus the Sổ Giỗ
  variant: `buildForBook` creating an annual lunar reminder on the entry's day/month with lead 0,
  honour-name title used once and the same event updated on a second press, rejection of a blank entry
  id or invalid lunar day, and `bookDisplayName` prefix stripping for "Giỗ", "Ngày Giỗ" and "Lễ giỗ"
  titles with whitespace collapsing) and
  `com.lichvannien.giapha.data.BirthdayReminderEventBuilderTest` (annual solar personal event with
  default 08:00, existing update preserving note/lead days, stable-id match after rename, leap-day
  anchor year, invalid birth date rejection and created/existing messages).

## Static analysis
- GitHub Actions runs `:app:lintDebug`; errors fail the build, a compact summary (error/warning counts and
  the first warnings) is printed in the log, and the report (`lint-results-debug.*`) is uploaded as
  artifact `android-lint-report`. Before the SDK 36 upgrade 25 warnings remained (version notices); the
  warning count after the upgrade was not read from the log (lint passed with 0 errors).
- `:app:detekt` runs with a curated config (`config/detekt/detekt.yml`): complexity ratchets
  (CyclomaticComplexMethod 95, LongMethod 500, NestedBlockDepth 7, TooManyFunctions 50, ReturnCount 12,
  LongParameterList 14, LargeClass 800, ComplexCondition 6), potential-bugs (EqualsWithHashCodeExist,
  InvalidRange, UnreachableCode) and WildcardImport. It failed first with 12 complexity findings; after
  ratcheting to the current worst code it reports 0 findings and 0 debt and blocks the build on new ones
  (`LongParameterList` was raised 12 → 14 for the two 12-parameter renderer helpers split in AIC-15;
  CyclomaticComplexMethod was lowered 105 → 95 and LongMethod 560 → 500 in AIC-21).
- ktlint: `org.jlleitschuh.gradle.ktlint` 15.0.1 is applied to `:app`; `.editorconfig` sets
  `ktlint_official` style, UTF-8/LF/final newline/4-space indent, trailing commas allowed,
  `ktlint_standard = disabled` and enables only `ktlint_standard_no-wildcard-imports` and
  `ktlint_standard_no-trailing-spaces`. CI runs `:app:ktlintCheck` in a "Kotlin style (ktlint)" step
  that prints offending `file:line` entries on failure; `:app:ktlintFormat` is available for future
  batches of rules (TD-13).
- JaCoCo: `:app:jacocoTestReport` writes XML/HTML from `testDebugUnitTest`; CI prints INSTRUCTION,
  BRANCH, LINE, METHOD, COMPLEXITY and CLASS percentages to the log and job summary and uploads the
  report as `android-coverage-report`. Latest measured baseline (run 53315637531): LINE 14.9%
  (2039/13656), BRANCH 8.1% (1086/13483), INSTRUCTION 10.0% (17162/172199), COMPLEXITY 9.2%
  (912/9904), METHOD 16.1% (504/3127), CLASS 10.2% (89/869) — low because only pure logic has unit
  tests; Compose and legacy state code are untested by JVM tests. The CI ratchet floor was raised
  from LINE 11.0% to 12.5% in AIC-18.

## Instrumented UI tests
- `app/src/androidTest/java/com/lichvannien/giapha/ui/components/LichTopBarTest.kt`: the host top bar
  shows its title, exposes a back button labelled "Quay lại" that invokes the callback, and has no back
  button when `onBack` is null.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/AppHeaderTest.kt`: the legacy header shows its
  title and its back control is labelled "Quay lại" and clickable.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/vankhan/VanKhanFavoritesTest.kt`: with a real
  `AppViewModel` and `VanKhanScreen` (window `subTab = 0`): tapping a "Yêu thích" star stores exactly
  one favorite for that prayer, the star becomes "Bỏ yêu thích", and the "Yêu thích (1)" chip filters
  the list to the favorited prayer while another prayer disappears.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/vankhan/ClassicalPrayerFillTest.kt`: with a real
  `AppViewModel` holding a saved profile (Nguyễn Văn A, Hà Nội) and `ClassicalDetailScreen` showing a
  synthetic prayer (id 9001) with "……" placeholders: "✨ Điền theo Hồ sơ" fills the owner name and
  address, then "↩️ Xem nguyên bản" removes the name and restores the original dots.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/events/EventDetailScreenTest.kt` (2 tests):
  with a real `LichGiaApp` container and `EventsViewModel`, an inserted event shows its title in
  `EventDetailScreen`, the "Sửa sự kiện" icon and back button invoke their callbacks; an unknown id
  shows the empty state and its "Quay lại" action.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/calendar/HolidayDetailDialogTest.kt`:
  `HolidayDetailDialog` shows the holiday name, major-holiday pill and info section; "Thêm",
  "Quay lại" and "Quay lại lịch" invoke add/dismiss callbacks (scroll-aware inside the dialog).
- `app/src/androidTest/java/com/lichvannien/giapha/ui/calendar/MonthObservancesScreenTest.kt`:
  `MonthObservancesScreen` shows its title, month label, share button and summary labels; the
  next/previous month buttons change the month label and back invokes its callback.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/calendar/DayDetailScreenTest.kt` (2 tests):
  `DayDetailScreen` renders the day hero and back button for 2026-01-01, and tapping the holiday
  card opens `HolidayDetailDialog` with its info section.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/giatien/TreeBitmapTest.kt` (2 tests):
  `buildTreeBitmap` renders an opaque ARGB_8888 bitmap for the sample tree and still renders for
  an empty tree.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/settings/SettingsScreenTest.kt`: with the
  real app container and `SettingsViewModel`, `SettingsScreen` shows its header, subtitle and
  theme section, the appearance link invokes its callback and the back arrow invokes `onBack`.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/settings/AppearanceScreenTest.kt`: the
  "Sáng", "Tối" and "Theo hệ thống" cards render, tapping "Tối" persists `ThemeMode.DARK` to
  `SettingsRepository` (restored afterwards) and back invokes its callback.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/settings/PermissionsScreenTest.kt`: the
  permission screen shows its title, notification and exact-alarm sections, and back invokes its
  callback.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/settings/AutoWallpaperScreenTest.kt`: the
  auto-wallpaper screen shows its WorkManager header and daily toggle row, and back invokes its
  callback.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/wallpaper/WallpaperScreenTest.kt` (3 tests):
  the wallpaper screen shows its header, waits for the real preview render and opens templates or
  back; entering `PhotoEditor` with no saved photo shows the empty prompt after loading and opens
  the line list sheet; a seeded `PhotoStore` layout loads in the editor, "Lưu bố cục" saves it,
  switches the template to `CUSTOM` and closes the editor (photo files and template restored).
- `app/src/androidTest/java/com/lichvannien/giapha/ui/events/EventEditorScreenTest.kt` (4 tests):
  a new event shows "Thêm sự kiện", saving with an empty title shows "Nhập tên sự kiện.", and
  cancel invokes back; an existing event shows "Sửa sự kiện" and "Lưu thay đổi" and cancels; a
  missing event id shows "Không tìm thấy sự kiện này." and its back action; editing a saved leap-month
  lunar event (`LunarDate(2023, 2, 15, isLeapMonth = true)`) and saving keeps the leap flag and exact
  lunar date in the repository.
- `app/src/androidTest/java/com/lichvannien/giapha/ui/giatien/MemberFormScreenTest.kt` (2 tests):
  the add-child form shows "Thêm Con" and the generation subtitle and its scrolled cancel button
  invokes back; editing the sample member shows the existing name and the scrolled save button
  persists and calls back with the record intact (sample tree reset afterwards).
- `app/src/androidTest/java/com/lichvannien/giapha/widget/WidgetLayoutTest.kt` (3 tests): all four
  widget layouts (2×2, 4×2 A, 4×2 B, 4×4) inflate through the restricted `RemoteViews.apply` path and
  contain their root/events panel; all three calendar layouts contain the six row containers and 42
  cell views; the 4×4 layout contains its day panel, Can Chi/tap panel, and all categorized event row
  fields plus empty state. The test caught a plain `View` divider rejected by RemoteViews and the
  `RemoteViews.apply` return-value pitfall during the widget cycle.
- `app/src/androidTest/java/com/lichvannien/giapha/widget/WidgetRenderingTest.kt` (2 tests):
  `WidgetRenderers` applies compact/full/A4×2/B4×2 RemoteViews and the emulator asserts clock/date/
  Can Chi, Spannable solar+lunar cell text, event title/category/countdown, empty-state visibility,
  content descriptions and click listeners after dynamic colour/background actions.
- CI job `instrumented` runs `:app:connectedDebugAndroidTest` on an API 30 x86_64 emulator (pixel_4,
  KVM enabled) and uploads `android-instrumented-test-report`. All 31 tests in 18 files pass in
  run 53315637531 (see the top of this report).

## Not covered (evidence-based limitations)
- Android instrumentation tests now cover the two header composables, the prayer flows, event
  detail, holiday dialog, monthly observances, day detail, the family-tree bitmap, the four
  settings screens, the wallpaper preview/photo editor (empty state, line list sheet and saving a
  seeded layout), the event editor, the member form and widget layout inflation on an API 30
  emulator; permission dialogs, SAF pickers, print/WebView, photo picking and cropping gestures,
  real launcher widget placement/resize/tap navigation and legacy screens are still checked by JVM
  tests, build/lint and the manual `docs/BACKLOG.md` checklist.
- JaCoCo coverage is 14.9% LINE / 8.1% BRANCH with a CI ratchet floor at 12.5% LINE; Compose and
  legacy state code remain mostly covered only by the manual checklist and the instrumented tests.
- Detekt thresholds are ratcheted at the current worst functions (TD-12), so the gate stops
  regressions rather than forcing a refactor; `ModernPrayerRenderer.render` was split in AIC-15,
  the family UI/tree functions in AIC-21 and the remaining screen sections in AIC-22; thresholds
  stay at CyclomaticComplexMethod 95 / LongMethod 500 until the next static run can measure the
  reduced hotspots. ktlint gates only two rules (no wildcard imports, no trailing spaces); the
  rest of the standard rule set is TD-13.
- No dependency vulnerability scanner is configured.
- No device measurements for startup time, memory or reminder delivery timing.
- The midnight alarm path (`WallpaperDayReceiver`, `WallpaperManager.setBitmap` while locked/dozing), the
  lock-screen calendar notification (RemoteViews layout, channel silence, lock-screen visibility) and the
  home-screen widget (RemoteViews rendering, launcher picker, midnight/reboot refresh) are compile- and
  unit-checked only; they must be verified on a real device across two days.
- `ExportUtils` printing/sharing (WebView/PrintManager interaction), SAF import/export and Tranh Phả Đồ
  bitmap rendering are compile-checked and partly unit-tested, not exercised on a device.
- The bounded event backup import (2,000,000-character cap and its message in the document picker)
  is unit- and compile-checked only; picking a real oversized document must be verified on a device
  (T-07).
- The screen-reader labels: the legacy back control's "Quay lại" label is asserted by
  `AppHeaderTest` on the emulator; the prayer star label/state and the actual TalkBack announcement
  and focus order still need a real device (T-07).
- The wallpaper aspect renderer for non-9:20 frames (9:16 bottom crop, landscape cover backdrop and
  centered bordered card, real output dimensions written to MediaStore/WallpaperManager) is compile- and
  enum/unit-checked only; it must be verified on a real device.
- The monthly observances screen layout (month navigator, summary row, day cards, temple empty state,
  navigation to day detail) and the local Sổ Giỗ file/prefs reader are compile- and unit-checked only;
  screen flows and real imported Sổ Giỗ data must be verified on a real device.
- The Gia phả generation/birth-year filter UI in the imported suite (chip rows, numeric fields, clear
  button and empty-state action) is compile- and helper-unit-checked only; visual layout and text input
  on device must be verified (T-07).
- The calendar "Sắp tới" merge of Sổ Giỗ anniversaries (layout, row tap to day detail and refresh after
  editing Sổ Giỗ) is compile- and unit-checked only; it must be verified on a real device with imported
  Sổ Giỗ data.
- The member-profile "Tạo nhắc giỗ" action (button flow, result dialog showing created vs already
  existing, actual AlarmManager reminder firing and the created event appearing in the Sự kiện tab) is
  compile- and builder-unit-checked only; it must be verified on a real device (T-07).
- The wallpaper "Chia sẻ ảnh" flow (FileProvider URI grant, Android chooser opening, receiving app
  handling the PNG and the no-receiver message) is compile- and pure-helper-unit-checked only; it must
  be verified on a real device (T-07).
- The diacritic-insensitive search fields in Gia phả and both Văn khấn lists are compile- and
  helper-unit-checked only; visual input and result lists must be verified on a real device (T-07).
- The widget 4×2 reading Sổ Giỗ and refreshing on Sổ Giỗ edits is compile-, resolver-unit- and
  RemoteViews-inflation-checked; actual launcher placement, resize, system dark mode, tap deep links
  and overnight/reboot refresh must be verified on a real device (T-07).
- The new 2×2, 4×2 B and 4×4 widget variants share the same resolver and RemoteViews layout tests;
  their launcher picker entries, real cell sizes, dark theme, resize threshold fallback (4×2 A/B
  lunar day shown only at ≥150dp/≥185dp) and per-instance tap navigation still require device QA
  (T-07).
- The widget clock now uses the framework `TextClock`; the emulator tests assert every layout inflates
  the clock with `HH:mm` in both 12/24-hour modes and the renderer leaves it to update itself, and
  this is compile/layout/RemoteViews-inflation checked; actual launcher ticking every minute, refresh
  when returning to the home screen after screen off, and time/timezone change behavior must be
  verified on a device (T-07).
- The bounded, background reads for Gia phả archive/CSV and Sổ Giỗ backups are unit-tested through
  `TextInputLimit`/`EventBackup` and compile-checked in the Compose screens; real SAF document
  pickers, cancellation and a multi-megabyte archive on a device must be verified (T-07). JSON/CSV
  parsing of a bounded Gia phả document still runs after the IO read on the main dispatcher.
- The event editor preserves an existing lunar leap-month flag (emulator round-trip test); creating a
  new leap-month event still needs switching from a solar date inside that leap month, because the
  editor has no leap-month selector yet (TD-16).
- The living-member "Tạo nhắc sinh nhật" action (button flow, result dialog created vs existing,
  actual AlarmManager reminder firing and event appearing in the Sự kiện tab) is compile- and
  builder-unit-checked only; it must be verified on a real device (T-07).
- The Events and Sổ Giỗ search fields, matched count lines and clear-keyword actions are compile- and
  helper-unit-checked only; their UI behavior and combined filters must be verified on a real device
  (T-07).
- The "Chia sẻ danh sách" flow on "Lễ & Giỗ trong tháng" (Android chooser opening, receiving app
  handling the text, receiver query on Android 11+ and the no-receiver snackbar) is compile- and
  pure-text-unit-checked only; it must be verified on a real device (T-07).
- The "Tạo nhắc giỗ" lead-days confirmation dialog (option rows, default selection, updating an
  existing event's lead and the reminder alarm firing at the chosen lead) is compile- and
  builder-unit-checked only; it must be verified on a real device (T-07).
- The prayer favorite star buttons, persisted favorites after app restart and the "Yêu thích" chip on
  both Văn khấn lists are compile- and helper-unit-checked only; visuals, tap targets and combined
  filtering must be verified on a real device (T-07).
- The Sổ Giỗ "Tạo nhắc" button (result dialog created vs already existing, the event appearing in the
  Sự kiện tab, the actual AlarmManager reminder firing with the Sổ Giỗ hour at đúng ngày and the
  lock-screen bar/widget refresh) is compile- and builder-unit-checked only; it must be verified on a
  real device (T-07).
- The calendar giỗ labelling and de-duplication ("Ngày giỗ" rows for memorial events, the Sổ Giỗ row
  hidden once its reminder exists on that date and returning when disabled or moved to another date, a
  preserved reminder lead after re-creating) is compile- and pure-builder-unit-checked only; the monthly
  list and "Sắp tới" must be verified on a real device with real Sổ Giỗ and event data (T-07).
- The giỗ reminder alarm delivery (one-shot exact alarm when `SCHEDULE_EXACT_ALARM` is granted,
  inexact fallback, daily rescheduling) and the manifest receivers for boot, manual time change,
  timezone change, date change and package replace are compile-, lint- and unit-checked only; actual
  delivery across a reboot, timezone change and DST transition must be verified on a real device
  (T-07).

## Next verification step
Install the APK from run 53315637531 on a real Android 13 device and follow `docs/BACKLOG.md` (including
the four widget variants, their launcher placement/resize/dark-mode/tap checks and the clock advancing
each minute and following manual time/timezone changes, lunar leap-month event editing, oversized
Gia phả/Sổ Giỗ imports, plus the classical prayer fill/restore, kinship in-law terms and giỗ reminder
checks).
