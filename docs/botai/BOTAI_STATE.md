# BOTAI State — Lịch Vạn Niên & Gia Phả Việt

- Repository: `BotCoffeeTea/LichVanNien-GiaPha`, branch `Main` (feature/design branches merge into `Main` with the single package root `com.lichvannien.giapha`)
- Last verified code commit: `1e77d9a` (CI green: run 53265002114, build + instrumented jobs; 3m50s total). Earlier verified: `63c73a5` (run 53263762684), `e998c5f` (run 53259197303), `4eb66e8` (run 53255032414), `be60ed1` (run 53253049133), `5e315be` (run 53251831468), `b911785` (run 53247857997), `be88450` (run 53239690047), `76002fb` (run 53238334081), `9eae953` (run 53238311790), `b783ca2` (run 53238289745), `04e72fc` (run 53232566831), `b166e33` (run 53232535070), `7ae99eb` (run 53176863465), `cdc6b49` (run 53175995928), `0b7370e` (run 53175977498), `1353bfc` (run 53173336103), `fc40cd1` (run 53173298743), `e8b8cee` (run 53173274590), `8938704` (run 53169666333), `dc9ef57` (run 53169636289), `943465d` (run 53169186389), `0baf125` (run 53163701439), `25a6f99` (run 53163079227), `6c63450` (run 53162555942), `7bcabf5` (run 53158826807), `8d51956` (run 53153413843), `2be0d96` (run 53152343568), `68887bc` (run 53151088626), `bdbd93b` (run 53148854863), `4791af4` (run 53145217961), `9075993` (run 53142679447), `52eed5d` (run 53140836304).
- Execution mode: role-based single agent (see `AGENT_REGISTRY.json`); no parallel agents claimed.

## Current capability map
- Calendar/lunar core, events & exact reminders, wallpaper (4 templates + custom photo editor + 9:20 default
  with 9:16, 19.5:9 and 20:9 aspect selector), monthly list of holidays, app events and Sổ Giỗ anniversaries
  reached from the calendar month view, calendar "Sắp tới" now merging upcoming Sổ Giỗ anniversaries with
  events and holidays, settings, Vietnamese Heritage Modern theme and navigation shell.
- Lock-screen calendar bar: ongoing silent public notification showing weekday, solar date, lunar date
  with Can Chi and a countdown to the next event, giỗ or holiday, refreshed at the midnight alarm, on
  boot/time changes, on unlock and when event or giỗ data changes (approach adopted from Lich Việt
  Offline, drawn in the heritage paper/red style).
- Home-screen lunar widget 4×2 (RemoteViews, no extra libraries): large solar day, weekday, lunar date
  with day/month Can Chi and the nearest upcoming holiday, event or Sổ Giỗ anniversary, refreshed at the
  midnight alarm, on boot, time/timezone/date changes, package replace, app start and event/Sổ Giỗ edits.
- Văn Khấn suite (sớ khấn & A4 print, 88 cổ văn, phong tục/cách thờ/thọ mai/mẹo vặt) and Gia Tiên suite
  (sổ giỗ & lễ chạp, gia phả & vai vế, tranh phả đồ, hồ sơ thành viên) imported from Lịch Việt Offline
  and now under the app's single package root `com.lichvannien.giapha` (ADR-008), hosted lazily inside the Gia phả and Văn khấn tabs; member filtering now
  supports multi-generation I–XII, birth-year range, combined search/living/deceased/branch filters,
  matched count and clear-all, and member profiles can create/update an annual lunar host giỗ reminder
  (deceased, with Sổ Giỗ reminder time and a chosen lead of 0, 1, 3 or 7 days, default on the day) or
  annual solar birthday reminder (living, default 08:00) with real alarm scheduling. The wallpaper screen also shares the current image (current template and
  aspect ratio) as PNG through the Android share sheet. Search in Gia phả members, both Văn khấn
  lists, Sự kiện and Sổ Giỗ is diacritic- and case-insensitive, with matched counts and clear-keyword
  actions where applicable. The "Lễ & Giỗ trong tháng" screen also shares the currently viewed month
  as plain text (summary counts, days with solar/lunar/Can Chi, item names, type labels and reminder
  times) through the Android text share sheet, offline, with clear feedback and unchanged data/month
  when no app can receive it. Both Văn khấn lists (19 sớ khấn hiện đại and 88 bài cổ văn) have a star
  toggle per prayer persisted locally in SharedPreferences, with a "Yêu thích" filter chip that combines
  with the diacritic-insensitive search and the classical category chips. Every giỗ card in the Sổ Giỗ
  tab now has a "Tạo nhắc" button that creates or updates the annual lunar "Giỗ <tên>" host Sự kiện from
  the entry's own lunar day/month and Sổ Giỗ reminder hour (đúng ngày, lead 0), schedules the real
  reminder, refreshes the lock-screen bar and widget, reports created vs already existing in a dialog
  without duplicating, and never modifies the Sổ Giỗ data. The calendar shows memorial events as
  "Ngày giỗ" (counted as giỗ) and no longer repeats a Sổ Giỗ giỗ once its reminder exists on that same
  date — matched by the stable reminder id or by the shared `GiTitle` comparison key — returning the
  book row when that reminder is disabled or falls on another date; re-creating a Sổ Giỗ reminder keeps
  the lead days already set on it.

## Quality gates (this cycle)
- G1 Architecture — PASS with known hybrid styling (TD-1).
- G2 Functional correctness — PASS by build + unit tests only; annual lunar events match the regular month in leap years; annual 29/2 and lunar day-30 events are marked in the calendar on the same clamped/fallback date used by scheduling and reminders; date-dependent screens refresh their "today" on resume; on-device flows untested (T-07).
- G3 Security — PASS, FileProvider narrowed, print title escaped, notification permission checked at each notify call; residual notes in `SECURITY_REPORT.md`.
- G4 Performance — PASS by design change (lazy VM; export bitmaps capped to 12 MP / 12k side); no device measurements (`PERFORMANCE_REPORT.md`).
- G5 Reliability — daily lock-screen refresh uses a midnight AlarmManager alarm that renders the new wallpaper directly (goAsync) and updates the lock-screen calendar notification, with WorkManager as backup and catch-up on app start/resume, boot, time changes and unlock (receiver registered for the activity lifetime, like upstream); the bar counts down to the nearest event/giỗ/holiday or Mùng 1/Rằm; gi reminder reschedule + file-store read fixed; giỗ reminder now uses one-shot exact/inexact alarms rescheduled after each fire and on boot/time/timezone/date/package changes (AIC-20).
- G6 Regression — JVM suites (165 tests in 30 files) plus `jacocoTestReport` coverage (LINE 14.3%, BRANCH 8.0%, CI floor 12.5%), `detekt` (0 findings at CyclomaticComplexMethod 95 / LongMethod 500), `lint` and `ktlintCheck` (2 curated rules) run in CI; 25 Compose/bitmap instrumentation tests in 16 files (headers, prayer favorites/fill, event detail, holiday dialog, monthly observances, day detail, tree bitmap, settings screens ×4, wallpaper preview/photo editor ×3, event editor ×3, member form ×2) pass on an API 30 emulator; kinship terms, giỗ reminder planning/scheduling, screen flows and the family-tree bitmap are covered; Dependabot monitors `gradle` and `github-actions` weekly.
- G7 CI/CD — job `build` (unit tests, debug APK, JaCoCo report + floor, detekt, ktlint, Android lint) and job `instrumented` (emulator API 30) succeeded on run 53265002114; stack: AGP 8.9.1, Kotlin 2.1.20, Gradle 8.14.3, Compose BOM 2025.05.00, compileSdk/targetSdk 36 (TD-10 closed); Actions on Node 24 majors (checkout v7, setup-java v6, upload-artifact v7, setup-gradle v6); single package root `com.lichvannien.giapha` on `Main` (ADR-008).
- G8 Independent audit — limited: single-agent self-audit; no second agent exists in this environment.

## Next actions
1. Install APK from run 53265002114 on a Xiaomi/Redmi/POCO Android 13 device and run `docs/BACKLOG.md` QA list, including creating a reminder from a Sổ Giỗ giỗ card ("Tạo nhắc", created vs already-existing dialog, the event appearing in the Sự kiện tab with a real alarm, Sổ Giỗ data unchanged, then "Lễ & Giỗ trong tháng" and "Sắp tới" showing that giỗ once with the "Ngày giỗ" label, the book row returning if the event is turned off or its date is changed), favoriting prayers in both Văn khấn lists, restarting the app to confirm favorites persist, and checking the "Yêu thích" chip with search and category filters, choosing the reminder lead (0, 1, 3, 7 days) in the "Tạo nhắc giỗ" dialog and re-creating it with a different lead (updates the same event and its reminder), sharing the monthly "Lễ & Giỗ trong tháng" list as text and its no-receiver message, diacritic-insensitive search on Events and Sổ Giỗ with counts/clear actions, creating/updating a birthday reminder from a living member profile (real event, no duplicate, leap-day birth, actual alarm), the widget showing Sổ Giỗ anniversaries and updating on Sổ Giỗ edits, diacritic-insensitive search in Gia phả and Văn khấn, sharing the wallpaper PNG and its no-receiver message, creating/updating a giỗ reminder from a deceased member profile, Sổ Giỗ anniversaries in "Sắp tới", the Gia phả generation/birth-year filters, the monthly holidays/events/giỗ list, the wallpaper aspect selector, the event month filter, the photo editor (line list toggles, saving a layout, leave dialog), lock-screen bar options and preview, the midnight refresh across two days, event backup/restore including an oversized file, the classical prayer profile fill and restore ("Điền theo Hồ sơ" / "Xem nguyên bản"), the kinship terms for spouse/in-laws/aunt-uncle seniority in a member profile, the Cáo Giỗ day-before notification and giỗ alarm rescheduling after boot/clock/timezone change, and the new TalkBack labels on the legacy back button and prayer favorite star.
2. Decide whether imported suites keep their gold/red look or are restyled to VHM.
3. Continue TD-12: lower detekt thresholds against the reduced hotspots (MemberDetailScreen, PhotoCanvas, legacy Gia Tiên tab functions) and bring LongParameterList back down; enable ktlint standard rules in staged batches (TD-13).
4. Plan a dedicated Gradle 9 + AGP upgrade cycle only after checking AGP compatibility, and add emulator flow tests for the remaining high-value screens (SAF pickers, print/WebView, legacy Văn khấn / Gia Tiên detail screens).
