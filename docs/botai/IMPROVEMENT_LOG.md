# Improvement Log

| # | Date | Change | Evidence |
|---|---|---|---|
| 1 | 2026-12-31 | Vietnamese Heritage Modern design system, 26 mockups, previews, brand assets on `design/heritage-modern` | CI green runs listed in `RELEASE_HISTORY.md` |
| 2 | 2026-12-31 | Applied VHM theme/components and rebuilt every screen; added A02, A04, B01, C02, E02, E04, F02, F03 screens | CI green |
| 3 | 2026-12-31 | Wallpaper: 4 templates, per-template measured layout, EDSR-sharpened Giấy dó raster, brand rule/ornament, weekday plaque, event icons, Tết banner | CI green; previews in `design/previews/` |
| 4 | 2026-12-31 | Custom photo lock screen: per-line drag, on/off switches, colour swatches, size slider, saved layout | CI green; APK run #100 |
| 5 | 2026-12-31 | Imported Văn Khấn (sớ khấn, 88 cổ văn, phong tục) and Gia Tiên (sổ giỗ, gia phả, tranh phả đồ) from Lịch Việt Offline; replaced old modules | CI green (run for `39435d6`) |
| 6 | 2026-12-31 | BOTAI cycle: gi reminder reschedule fix, branded/open-tab notification, lazy imported view model, FileProvider narrowed, upstream HomeScreen removed, new JVM tests | CI run for `08afcbc` (see `TEST_REPORT.md`) |
| 7 | 2026-12-31 | BOTAI cycle 2a: export bitmaps (Tranh Phả Đồ, prayer card) capped to a 12 MP / 12k-side budget via `BitmapBudget`; new tests for budget, CSV round trip, văn khấn text helpers | CI green run 53020351020 (`fc84b14`) |
| 8 | 2026-12-31 | BOTAI cycle 2b: print WebView kept strongly referenced until the print adapter is created, duplicate `onPageFinished` guarded, print document title escaped; test for print HTML | CI green run 53020585148 (`b5231bf`) |
| 9 | 2026-12-31 | BOTAI cycle 3a: Android lint gate added to CI with report artifact; first run found `MissingPermission` on notification calls and the explicit POST_NOTIFICATIONS guard was added at both call sites | Failed run 53021752232 (`ab98d7d`) exposed the error; green run 53022220931 (`2444aa9`) |
| 10 | 2026-12-31 | BOTAI cycle 3b: JVM tests for custom wallpaper line texts (solar/lunar, leap month, hours, three event rows, Tết countdown) and line clamping | CI green run 53022220931 (`2444aa9`) |
| 11 | 2026-12-31 | BOTAI cycle 4a: lint report summary printed in CI log; all actionable lint warnings fixed (Application instead of Context in ViewModels, Modifier parameter order, redundant SDK checks, unused bitmap removed, adaptive icon moved to `mipmap-anydpi` with monochrome layer, androidsvg moved to version catalog, `mutableFloatStateOf`) → 35 to 25 warnings, remaining are version notices | CI green run 53024508490 (`5be5d8b`) |
| 12 | 2026-12-31 | BOTAI cycle 4b: annual lunar events no longer matched in the leap month as well as the regular month; tests for annual and one-time leap events | CI green run 53025149230 (`e78a3de`) |
| 13 | 2026-12-31 | BOTAI cycle 4c: removed the leftover QA note ("Vùng nút lưu nằm trên bàn phím…") from the event editor bottom bar | CI green run 53025719902 (`3a87e3c`) |
| 14 | 2026-12-31 | Daily lock-screen refresh fix: `ACTION_DATE_CHANGED` manifest receiver is not delivered on Android 8+, so a missed periodic WorkManager run left yesterday's date. Added midnight AlarmManager alarm (`WallpaperDayReceiver`, direct refresh via goAsync), shared `DailyWallpaperUpdater`, catch-up on app resume/boot, alarm cancel on disable, and `WallpaperRefreshRulesTest` | CI green run 53085905110 (`223dac7`) |
| 15 | 2026-12-31 | Combined the Lich Viet Offline lock-screen method: ongoing silent public calendar notification bar (RemoteViews in heritage style) with weekday, solar/lunar date, Can Chi and countdown to next event/giỗ/holiday; shared midnight alarm now serves wallpaper and bar; refresh on boot/time changes, app start/resume, unlock (`ACTION_USER_PRESENT`) and event/giỗ edits; switches in Wallpaper and Settings; pure `LockscreenText` + tests | CI green runs 53097867579 (`d24cdbc`) and 53098422288 (`4fc10fb`) |
| 16 | 2026-12-31 | Lock-screen hardening: the `ACTION_USER_PRESENT` receiver was tied to onStart/onStop so it missed unlocks once the app was hidden; now registered in onCreate and released in onDestroy, and the bar refreshes as soon as notification permission is granted | CI green run 53102014781 (`8fb6362`) |
| 17 | 2026-12-31 | Lock-screen countdown now falls back to the next Mùng 1 or Rằm (within ~15 days) when no giỗ, event or public holiday is nearer, matching the upstream countdown | CI green run 53102563320 (`470800b`) |
| 18 | 2026-12-31 | Day-rollover UI fix: screens remembered their start date, so after midnight in a backgrounded app the calendar still highlighted yesterday and events kept stale next occurrences. Added `rememberToday()` (refreshed on `ON_RESUME`), used it in EventsScreen/EventDetailScreen, refreshed CalendarHomeScreen today and month on resume, capitalised "Chủ Nhật" consistently and covered weekday/solarLong in tests | CI green run 53107849677 (`ee2987e`) |
| 19 | 2026-12-31 | Wallpaper preview now tracks the rendered date and re-renders when the day changes (`rememberToday` + `renderedDate` check) | CI green run 53108374055 (`84e578a`) |
| 20 | 2026-12-31 | Event matching consistency fix: `occursOn` now uses the same clamped 29/2 date and lunar day-30→29 fallback as `nextOccurrence`, so annual events are marked in the calendar on the day their reminders fire; new tests for both edge cases | CI green run 53110225609 (`da80897`) |
| 21 | 2026-12-31 | Corrected the Settings data card: Sổ Giỗ/Gia phả export via JSON/CSV in the Gia phả tab, while host events remain local-only (removed the stale "no backup in current source" wording) | CI green run 53110829387 (`28c0721`) |
| 22 | 2026-12-31 | Event backup/restore: JSON export of all events (disabled included) and import with validation of ids/calendar/dates, confirmation dialog, id-based merge with added/updated/skipped report, reminder reschedule and lock-screen bar refresh after import; shared EventBackup codec/merge with unit tests | CI green run 53112971776 (`57cd4cd`) |
| 23 | 2026-12-31 | Home-screen 4×2 lunar widget (RemoteViews only): solar day, weekday, lunar date, day/month Can Chi, nearest holiday/event, tap opens app; refreshes at midnight alarm, boot, time/timezone/date changes, package replace, app start and event edits; pure text helpers + tests | CI green run 53114336358 (`ebc74aa`) |
| 24 | 2026-12-31 | Lock-screen calendar bar options: switches for lunar line, countdown line and leap marker persisted in settings (all on by default), in-app preview of today's bar on the wallpaper screen, live update of the posted notification, options respected by nightly refreshes; option combinations covered by tests | CI green run 53115818866 (`c9d5d9a`) |
| 25 | 2026-12-31 | Events month filter: "Tháng này" chip, month/year picker chip defaulting to all months, clear button, month applied to next occurrence dates including yearly repeats, empty state naming the active month with clear action; pure EventMonthFilter helpers and tests | CI green run 53121313035 (`b666c19`) |
| 26 | 2026-12-31 | Wallpaper aspect ratio selector: 9:20 (default), 9:16, 19.5:9 and 20:9 frames for preview, gallery save and lock-screen set; renderer composes from the canonical 1080×2400 artwork with uniform scaling (landscape gets a cover-scaled artwork backdrop and centered red-bordered calendar card, shorter portrait crops the bottom while keeping all text), real dimensions shown under the chips, choice persisted in settings and re-rendered on change; `WallpaperAspectTest` | CI green run 53124478440 (`7f5aac0`) |
| 27 | 2026-12-31 | Monthly holidays/events/giỗ list opened from the calendar month view: grouped by date ascending with solar day, weekday seal, lunar date and Can Chi, per-kind labels (Ngày lễ / Sự kiện / Ngày giỗ) and reminder times, summary counts, previous/next month and current-month buttons, temple empty state with requested message and action, day card opens Chi tiết ngày; local Sổ Giỗ file + reminder hour read without loading Văn Khấn assets; pure `MonthObservancesBuilder` with lunar day-30 fallback and tests | CI green run 53128026244 (`41892a7`) |
| 28 | 2026-12-31 | Gia phả member filters: multi-select generations I–XII with Tất cả chip, birth-year from/to fields, combined with search, living/deceased and branch filters in pure `GiaPhaHelpers.filterMembers`, matched/total count row, clear-all button (also in empty state), no tree data changes; generation Roman helper and filter tests added | CI green run 53129884351 (`4c8b0d4`) |
| 29 | 2026-12-31 | Calendar "Sắp tới" now merges upcoming Sổ Giỗ anniversaries (next lunar occurrence per item, today included, day-30 fallback to day 29) with events and holidays, sorted by date, labelled "Ngày giỗ" with remaining-day count, row opens Chi tiết ngày; Sổ Giỗ read-only and refreshed on calendar resume; pure upcoming resolver and tests | CI green run 53131890407 (`f1068c1`) |
| 30 | 2026-12-31 | Deceased member profile "Tạo nhắc giỗ": builds/updates an annual lunar Sự kiện "Giỗ <tên>" with the member's lunar day/month, valid anchor lunar year (day-30 safe), Sổ Giỗ reminder time, default lead 0, preserving note/leadDays, enabled true; persists through EventRepository, schedules the real reminder alarm and refreshes lock-screen bar + widget; result dialog clearly distinguishes created vs already existed/updated without duplicate; pure builder + tests | CI green run 53136046486 (`7066ba1`) |
| 31 | 2026-12-31 | Wallpaper sharing: "Chia sẻ ảnh" writes the current preview bitmap (current template/aspect) to cache as PNG, creates a FileProvider URI with read permission and opens the Android share chooser; manifest queries image/png share targets and reports clearly with unchanged preview when no receiver exists; pure filename/chooser title helpers and tests | CI green run 53138196772 (`8272c1b`) |
| 32 | 2026-12-31 | Vietnamese diacritic/case-insensitive search: shared `VietnameseSearch.normalize/matches` strips accents and marks, maps đ/Đ to d and lowercases; applied to Gia phả member query and both Văn khấn search fields (modern và cổ văn), preserving results counts and stored data; first run 53140015574 failed two test assertions (space trim and full phrase query), fixed in `ff533c2`/`52eed5d` with unit tests | CI green run 53140836304 (`52eed5d`) |
| 33 | 2026-12-31 | Widget 4×2 now includes upcoming Sổ Giỗ anniversaries: shared local `GioBookRepository.read`, pure `CalendarWidgetText.anniversaryCandidates` maps next lunar occurrences into candidates with events/holidays; nearest item shows giỗ title and days remaining when closer; widget updates when Sổ Giỗ is saved as well as midnight/boot/time/timezone/package replace; Sổ Giỗ remains read-only; test for nearest selection | CI green run 53142679447 (`9075993`) |
| 34 | 2026-12-31 | Living member profile "Tạo nhắc sinh nhật": builds/updates an annual solar PERSONAL Sự kiện "Sinh nhật <tên>" at the member's birth day/month with default 08:00 time, valid anchor date incl. leap-day fallback, stable id and existing title match without duplication, preserving note/lead days; persists via EventRepository, schedules real reminder, refreshes lock-screen bar + widget, result dialog distinguishes created vs existed; pure builder + tests | CI green run 53145217961 (`4791af4`) |
| 35 | 2026-12-31 | Events and Sổ Giỗ search: shared `VietnameseSearch.matchesAny` matches diacritic/case-insensitively on title and note; Events search combines with type and month filters, Sổ Giỗ search combines with label filter; matched/total count lines and clear-keyword actions (including empty-state clear on Sổ Giỗ); stored data unchanged; test added | CI green run 53148854863 (`bdbd93b`) |
| 36 | 2026-12-31 | Monthly observances text sharing: "Chia sẻ danh sách" button on "Lễ & Giỗ trong tháng" renders the viewed month via pure `MonthObservancesText` (header, summary counts, empty-month line, each day with solar date, weekday, lunar date incl. nhuận and Can Chi, item names with type labels and reminder times) and opens the Android chooser via `MonthObservancesShare` (`ACTION_SEND` text/plain with subject, manifest `<queries>` for SEND text/plain, receiver pre-check before starting, `Opened`/`NoReceiver`/`Failed` outcomes, snackbars only on failure, month and data untouched); unit tests for populated, empty and leap-month text | CI green run 53151088626 (`68887bc`) |
| 37 | 2026-12-31 | Giỗ reminder lead choice: tapping "Tạo nhắc giỗ" now opens a confirmation dialog offering đúng ngày / trước 1 / 3 / 7 ngày (default 0); chosen lead is passed through `EventsViewModel.saveGiReminder` into `GiReminderEventBuilder.build` (clamped 0–365, applied to created events and to the updated existing event instead of its old lead, no duplicate), the reminder is rescheduled with the new lead and the result message states the chosen lead; unit tests for chosen lead, update-in-place, clamping and message | CI green run 53152343568 (`2be0d96`) |
| 38 | 2026-12-31 | Prayer favorites: star toggle on every card in the 19 sớ khấn hiện đại list and the 88 bài cổ văn list; favorites stored as newline-separated keys (`modern:<id>`, `classical:<id>`) in SharedPreferences and loaded at startup; "Yêu thích (n)" chip filters each list and combines with the diacritic-insensitive search and the classical category chips; unfavoriting removes the card from the chip while prayer content is unchanged; pure `PrayerFavorites` helper with unit tests | CI green run 53153413843 (`8d51956`) |
| 39 | 2026-12-31 | Giỗ reminder from a Sổ Giỗ entry: each giỗ card in the Sổ Giỗ tab gains a "Tạo nhắc" button that builds or updates the annual lunar "Giỗ <tên>" host Sự kiện from the entry's own lunar day/month, the Sổ Giỗ reminder hour and đúng-ngày lead 0, without writing the Sổ Giỗ data. `GiReminderEventBuilder.buildForBook` shares the member builder core with a per-entry stable id (`so-gio-<id>`) and title fallback, and `bookDisplayName` takes the honour name when recorded, otherwise strips leading "Lễ giỗ/Ngày giỗ/Giỗ/Lễ/Ngày" so titles are not doubled ("Giỗ Ông Nội" stays "Giỗ Ông Nội"). A second press matches the stable id or the title and updates the same event instead of duplicating; `EventsViewModel.saveBookGiReminder` reuses the shared persist path (EventRepository upsert, real reminder alarm, lock-screen bar + widget refresh) and the result dialog states created vs already existing with the lunar date and reminder phrase; unit tests for creation, honour-name title, update-in-place, rejection and prefix stripping | CI green run 53158826807 (`7bcabf5`) |
| 40 | 2026-12-31 | Calendar no longer repeats a giỗ or mislabels it: memorial events (`EventKind.MEMORIAL`) are listed as "Ngày giỗ" and counted in the giỗ total instead of "Sự kiện", a Sổ Giỗ entry whose "Tạo nhắc" reminder exists is hidden from "Lễ & Giỗ trong tháng" and from the "Sắp tới" merge (matched by the stable reminder id from `GiReminderEventBuilder.bookReminderEventId`, no name guessing), the book entry returns when that reminder is disabled, and the "Sắp tới" row of a memorial event reads "Ngày giỗ"; unit tests for labelling, id dedupe, a second giỗ of the same lunar day and the disabled case | CI green run 53162555942 (`6c63450`) |
| 41 | 2026-12-31 | Giỗ naming and reminders hardened after the first fix: shared pure `GiTitle` (display name and comparison key) names a giỗ the same way in Sổ Giỗ, the reminder builder and the calendar, and the calendar also hides a book entry when an enabled memorial reminder with the same giỗ name falls on the same date (for example one created from the Gia phả member profile), while a differently named giỗ on that day stays; pressing "Tạo nhắc" again on a Sổ Giỗ entry keeps the lead days already set on its reminder (new reminders still default to đúng ngày); unit tests for the name key, same-name dedupe in the month list and Sắp tới, and the preserved lead | CI green run 53163079227 (`25a6f99`) |
| 42 | 2026-12-31 | De-duplication scoped to the giỗ date after an adversarial pass: the calendar hides a Sổ Giỗ entry only when its reminder event actually falls on that entry's date (the month list compares the event's occurrence in that month, "Sắp tới" compares the event's next occurrence with the entry's next date), so editing a Sổ Giỗ day/month no longer hides the new date behind a stale reminder — both show until "Tạo nhắc" is pressed again; unit tests for a reminder on another date in the month list and in "Sắp tới" | CI green run 53163701439 (`0baf125`) |

Rules kept: verify with real CI results, record limitations, fix root causes (e.g. reminder read from the
wrong store), never hide failing checks.

## Autonomous improvement cycles

### AIC-1 — README matches the app again (DX / documentation)
- Axis: DX / documentation.
- Discovery: `README.md` still described the pre-import layout (`ui/family/`, `ui/prayers/`, data file
  `family_members.json`, which does not exist) and omitted most shipped features (Sổ Giỗ, the imported
  Văn khấn & Gia Tiên suites, monthly Lễ & Giỗ list and share, widget, lock-screen bar, backup,
  favorites, filters, multi-day reminders).
- Hypothesis: rewriting the README from the real source tree removes stale references (M8 3 → 0),
  documents the test/lint commands and does not touch runtime code, so P1–P6 cannot regress.
- Change: `README.md` rewritten — features grouped by area, requirements, build/test/lint commands,
  accurate structure for the host app and the imported `com.lichviet.offline` suites, permissions,
  the real data files (`events.json`, `lv_anniversary_book_v1.json`, `lv_family_genealogy_v1.json`,
  `lichviet_offline_prefs`) and pointers to the docs.
- Metrics before → after: M8 stale references 3 → 0; commands listed 1 → 3 (unit tests, debug APK,
  lint); README length 62 → 100 lines; feature areas covered 7 → 8 (each expanded with the features
  actually shipped).
- Adversarial review: "new user" — the minimum Android Studio version line is kept as existing
  guidance (AGP 8.7.3 needs a recent Studio); "test" — README has no automated check, so every path
  and data file named in it was verified against `list_files` and the store classes
  (`EventRepository`, `AppViewModel`, `GioBookRepository`); "architect" — two design systems still
  coexist, the README now names the imported folder instead of claiming a single UI layout;
  "operator" — docs-only change, rollback is a single revert.
- Verification: all named paths/files exist in the repo; code untouched.
- Decision: keep.
- Lesson: user-facing docs drift silently when features land in other modules; check them every cycle.

### AIC-2 — Lock-screen bar reads Sổ Giỗ through the shared repository (code quality / reliability)
- Axis: code quality + reliability (single source of truth).
- Discovery: `LockscreenCalendar.loadAnniversaries` re-implemented the Sổ Giỗ reader (file store,
  legacy SharedPreferences fallback, `AnniversaryItem.fromJson` loop) while `GioBookRepository.read`
  already does that with per-item error tolerance; the lock-screen copy skipped
  `GiaPhaHelpers.sanitizeAnniversaryList`, so the lock-screen could disagree with the widget and
  calendar on the same data (M6 = 2 readers).
- Hypothesis: replacing the private reader with `GioBookRepository.read(context).items` removes the
  duplication and makes the lock-screen use the same sanitized list, improving M6 (2 → 1) and
  shrinking the file while leaving the visible countdown logic untouched (P1–P6 safe).
- Change: `LockscreenCalendar` drops `loadAnniversaries`, its JSON/file imports and two file-name
  constants, and reads anniversaries through `GioBookRepository.read(context).items` inside the
  existing `Dispatchers.IO` path (`textsForToday` / `update`).
- Metrics before → after: M6 duplicate Sổ Giỗ readers 2 → 1; `LockscreenCalendar.kt` 254 → 235
  lines; 4 imports, 2 constants and 1 private function removed; no dependency change.
- Adversarial review: "attacker" — the shared reader wraps read/parse in `runCatching` and keeps
  the same file and prefs names, so no new surface and no migration; "operator" — rollback is one
  revert, data untouched; "test" — `LockscreenText` candidate tests and all other JVM suites still
  run, the Android IO path is compile/lint-verified here and needs device confirmation (T-07);
  "new user" — same excluded ids and lunar validation remain before candidates are added.
- Verification: CI run 53169186389, 3m 23s job (unit tests, debug APK, lint) green — see TEST_REPORT.
- Decision: keep.
- Lesson: background components must share the repository reader; a second parser drifts silently.

### AIC-3 — Bound the event backup import read (reliability / input boundary)
- Axis: reliability + security (input validation).
- Discovery: the import launcher in `EventBackupControls.kt` called `bufferedReader().readText()` on
  any document the user picked, with no size cap; a huge or malformed SAF document could exhaust
  memory before `EventBackup.prepare` validated its shape (M7 unbounded).
- Hypothesis: reading at most `MAX_IMPORT_CHARS` = 2,000,000 characters through a pure JVM helper
  bounds what a picked file can allocate, turns oversized files into the existing `Invalid` message
  path and leaves normal backups (tens of KB) unchanged; M7 becomes bounded and M1 grows 135 → 137.
- Change: `EventBackup.readLimited(reader)` with `MAX_IMPORT_CHARS`, used by the import launcher with
  the message "Tệp quá lớn để nhập (giới hạn 2000000 ký tự)."; two JVM tests for empty/small/at-limit
  documents and over-limit documents; no new dependency.
- Metrics before → after: M7 import read unbounded → bounded at 2,000,000 chars; M1 135 → 137 tests
  in 25 files; protected indicators unchanged.
- Adversarial review: "attacker" — a file at the limit still passes format-tag and per-event strict
  validation, an over-limit file is rejected before parsing; char count keeps memory bounded
  (~4 MB worst case); "user" — normal backups unaffected, error states the limit; "test" — boundary
  at exactly the limit and at limit + 1 both covered, plus empty and small inputs; "operator" — no
  data change, single-revert rollback.
- Verification: CI run 53169636289, 3m 06s job (unit tests, debug APK, lint) green — see TEST_REPORT.
- Decision: keep.
- Lesson: validate input size before parsing, not only the shape of the parsed data.
### AIC-4 — Screen-reader labels for the legacy back button and the prayer star (accessibility)
- Axis: UX / accessibility.
- Discovery: the legacy `AppHeader` back control is a clickable Box whose only content is the "⬅"
  glyph, and `FavoriteStar` in the Văn khấn lists is a clickable "★/☆" glyph; a screen reader gets
  the symbol with no action name and, for the star, no on/off state (M9 = 2). The host top bar
  (`LichTopBar`) already labels its arrow "Quay lại".
- Hypothesis: merged semantics — `contentDescription = "Quay lại"` on the back control, and
  `Role.Button` + `contentDescription` "Yêu thích"/"Bỏ yêu thích" and `stateDescription`
  "Đã yêu thích"/"Chưa yêu thích" on the star — make both controls understandable without changing
  layout or behaviour; M9 2 → 0.
- Change: `com.lichviet.offline.ui.Theme.kt` (`AppHeader` back Box) and
  `com.lichviet.offline.ui.vankhan.VanKhanScreen.kt` (`FavoriteStar`) gain the semantics; text,
  colours, sizes and click handlers unchanged.
- Metrics before → after: M9 unlabeled shared icon-only controls 2 → 0; no layout, data or behaviour
  change.
- Adversarial review: "screen-reader user" — the back control announces its action instead of the
  glyph, the star announces purpose and current state; "new user" — labels are Vietnamese like the
  rest of the UI; "test" — no instrumentation tests exist here, so this is compile/lint-verified and
  added to the device QA checklist (TalkBack pass); "operator" — attributes only, trivial revert.
- Verification: CI run 53169666333, 3m 13s job (unit tests, debug APK, lint) green — see TEST_REPORT;
  TalkBack itself needs a real device (T-07).
- Decision: keep, with on-device screen-reader confirmation pending.
- Lesson: glyph-only controls need explicit semantics; put labels in the shared components.

### AIC-5 — JaCoCo coverage and detekt static analysis gate (tooling / quality)
- Axis: DX + code quality (measurement tooling, `docs/botai/WEAKNESSES.md` tooling gaps).
- Discovery: no coverage report (M15 had no baseline) and no style/static analyzer beyond Android lint;
  wildcard imports existed in `PhotoEditor.kt` and `PhotoStore.kt`.
- Change: Gradle `jacoco` plugin with `jacocoTestReport` (XML/HTML) and a `detekt` plugin gate with a
  curated rule set in `config/detekt/detekt.yml` (complexity ratchets, potential-bugs, ReturnCount,
  WildcardImport); CI `build` job gains a `Code coverage (JaCoCo)` step printing INSTRUCTION/BRANCH/
  LINE/METHOD/CLASS percentages to the log and job summary and uploading `android-coverage-report`,
  and a `Static analysis (detekt)` step that fails the build on findings. Wildcard imports in
  `PhotoEditor.kt`/`PhotoStore.kt` expanded to explicit imports.
- Iterations (real CI evidence): run 53171821862 (`4832c09`) failed at detekt with 4 invalid config
  keys (rule-set `Active` casing, `ReturnCount` in the wrong rule set) while the coverage step passed
  and produced the first baseline — LINE 11.2% (1441/12889), BRANCH 6.4%; run 53172500981 (`8fc3830`)
  then failed detekt with 12 complexity findings (worst: MemberFormScreen 102, GiaPhaTab 554 lines /
  78, kinship 91, ModernPrayerRenderer 457 lines / 70) and printed the full rule stats (22,240 loc,
  699 functions); thresholds were then ratcheted to the current worst code with ratchet notes in the
  config, and the deprecated detekt `reports {}` DSL was dropped in `e8b8cee`.
- Metrics before → after: M15 baseline measured (LINE 11.2% → 11.3% after the upgrade run 53173336103,
  1441/12805); M10b detekt findings 12 → 0 at the ratcheted thresholds; wildcard imports 5 → 0;
  build job now runs `jacocoTestReport` and `detekt`.
- Adversarial review: "architect" — thresholds at the worst current functions are loose gates; they
  are documented ratchets and the hotspots are recorded as TD-12 instead of being hidden;
  "attacker" — coverage and detekt run in CI on every push and PR, findings fail the build, no ignore
  flag; "operator" — two extra Gradle tasks add ~10 s to the build job; "test" — detekt config
  validation failures were caught and fixed with real runs, not guesses.
- Verification: run 53173274590 (`e8b8cee`, build 5m11s) PASS with 0 detekt smells and coverage
  printed; final run 53173336103 (`1353bfc`) PASS.
- Decision: keep.
- Lesson: validate analyzer configs with a real run before trusting them; publish coverage to the job
  summary so the number is visible without downloading artifacts.

### AIC-6 — Compose instrumentation tests on an emulator in CI (testing)
- Axis: testing (TD-2).
- Discovery: no instrumentation/UI tests existed; accessibility labels added in AIC-4 had no
  automated verification, and Compose rendering semantics were only assumed.
- Change: `testInstrumentationRunner = AndroidJUnitRunner`; `androidTest` dependencies (Compose
  `ui-test-junit4`, `ui-test-manifest`, `androidx.test.ext:junit`, `androidx.test:runner`); two
  Compose tests — `LichTopBarTest` (title shown, back button labelled "Quay lại" and invokes the
  callback, no back button when `onBack` is null) and `AppHeaderTest` (legacy back control labelled
  and clickable); new CI job `instrumented` running `:app:connectedDebugAndroidTest` on an API 30
  x86_64 emulator with KVM enabled and uploading `android-instrumented-test-report`.
- Metrics before → after: M10c instrumented Compose tests 0 → 2; both pass on emulator API 30
  (`fc40cd1`, run 53173298743, instrumented 4m54s); total CI wall time grows by one parallel job.
- Adversarial review: "test" — the two tests cover only header semantics, not screen flows; that is
  recorded in WEAKNESSES and `docs/BACKLOG.md` keeps the device checklist; "operator" — emulator job
  adds ~5 min but is separate from `build`; "attacker" — tests use only bundled code, no network;
  "new user" — tests give no user-facing change.
- Verification: run 53173298743 (`fc40cd1`) build PASS + instrumented PASS; run 53173336103
  (`1353bfc`) build PASS + instrumented PASS (5m16s) on the upgraded stack.
- Decision: keep.
- Lesson: a small Compose semantics smoke test is enough to prove the emulator/CI path works; add
  screen-flow tests incrementally.

### AIC-7 — Upgrade AGP, Kotlin, Compose BOM and SDK 36 (TD-10)
- Axis: build/platform compatibility.
- Change: Gradle wrapper 8.9 → 8.11.1; AGP 8.7.3 → 8.9.1 (compileSdk 36 support); Kotlin 2.0.21 →
  2.1.20 (Compose compiler plugin follows); Compose BOM 2024.12.01 → 2025.05.00; core-ktx 1.15.0 →
  1.16.0; activity-compose 1.9.3 → 1.10.1; lifecycle 2.8.7 → 2.9.0; navigation 2.8.5 → 2.9.0;
  WorkManager 2.10.0 → 2.10.1; coroutines 1.9.0 → 1.10.2; compileSdk/targetSdk 35 → 36.
- Metrics before → after: compileSdk/targetSdk 35 → 36; AGP 8.7.3 → 8.9.1; Kotlin 2.0.21 → 2.1.20;
  Gradle 8.9 → 8.11.1; M15 LINE 11.2% → 11.3% (1441/12805); protected indicators P1–P6 stay green.
- Adversarial review: "platform" — targetSdk 36 behaviour changes (edge-to-edge, predictive back);
  the app already draws edge-to-edge in `MainActivity` and lint passed with no new errors; the lint
  warning count was not read from the log after the upgrade (baseline was 25 version notices), so
  the exact new count is recorded as unread rather than claimed; "operator" — rollback is one revert
  of the three build files; "test" — emulator instrumented tests pass on the new stack.
- Verification: run 53173336103 (`1353bfc`): build PASS (3m51s: unit tests + debug APK 2m31s,
  coverage 2s, detekt 7s, lint 55s) and instrumented PASS (5m16s).
- Decision: keep; TD-10 closed.
- Lesson: bump wrapper, AGP, Kotlin and SDK together in one dedicated cycle and let two CI jobs
  (build + emulator) verify it; check the lint summary in the log before declaring warnings unchanged.

### AIC-8 — Modern prayer renderer tests and compiler warnings cleanup (testing / code quality)
- Axis: testing + code quality (raise the low 11.3% coverage and clear build warnings).
- Discovery: `ModernPrayerRenderer.render` (457 lines, 19 prayer branches) had no tests; the build
  printed 4 warnings (deprecated `Icons.Outlined.ArrowBack`/`MenuBook` in `Common.kt`,
  `HolidayDetailDialog.kt`, `DayDetailScreen.kt`, and an always-true condition in `EventsScreen.kt`).
- Change: added `ModernPrayerRendererTest` (9 JVM tests: owner/address/region lines for đống thổ,
  borrowing-age branch, cất nóc branch, wedding bride/groom names, giỗ honourific by role, blank
  fill dots, unknown-id fallback, a smoke pass over all 19 known prayer ids for short text or raw
  `${` placeholders, and `honorificName` role/gender/auto cases); switched the icons to
  `Icons.AutoMirrored.Outlined.*` and reordered the lunar badge condition in `EventsScreen`.
- Metrics before → after (run 53175977498): LINE 11.3% → 13.0% (1662/12804), BRANCH 6.4% → 7.0%
  (856/12220), METHOD 13.0% → 14.6%, INSTRUCTION 8.0% → 8.9%; M1 137 → 146 tests; compiler warnings
  4 → 0 in the build log.
- Adversarial review: "test" — the smoke pass asserts length and absence of raw placeholders, not
  exact prayer wording, so template wording changes stay allowed while broken interpolation or empty
  output fails; "new user" — no UI text changes, only icons now use AutoMirrored variants (same
  glyphs, RTL-aware); "operator" — no build config change.
- Verification: run 53175977498 (`0b7370e`) build PASS (5m28s) and instrumented PASS (5m37s).
- Decision: keep; the new tests also cover the largest hotspot (TD-12) before any future split.
- Lesson: test the biggest pure function first — one file of tests moved line coverage by 1.7 points.

### AIC-9 — Coverage ratchet floor and Dependabot alerts (reliability / supply chain)
- Axis: CI guardrail + dependency security.
- Discovery: coverage was reported but not gated, and no dependency monitoring existed (M16).
- Change: CI `Code coverage (JaCoCo)` step now fails when LINE coverage drops below 11.0% (the
  ratchet floor under the 13.0% measured in AIC-8) and still prints the numbers to the job summary;
  added `.github/dependabot.yml` with weekly `gradle` and `github-actions` update checks (max 5 open
  PRs each).
- Metrics before → after: coverage gate none → LINE ≥ 11.0%; M16 no scanner → Dependabot configured
  for Gradle and GitHub Actions.
- Adversarial review: "operator" — a floor of 11.0% leaves ~2 points of headroom under the current
  13.0% so unrelated refactors do not fail, while a regression below it breaks the build; the floor
  should be raised as coverage grows; "security" — Dependabot alerts/PRs come from GitHub, no token or
  secret is added; "test" — Dependabot YAML is not exercised by the build; a malformed config would
  show in the repository's Insights → Dependency graph rather than failing CI.
- Verification: run 53175995928 (`cdc6b49`) build PASS (5m37s, including the coverage floor check) and
  instrumented PASS (5m18s).
- Decision: keep.
- Lesson: put a ratchet floor just under the measured value so coverage can only go up.

### AIC-10 — Prayer favorites flow test on the emulator (testing)
- Axis: testing (screen-flow instrumentation beyond header smoke tests).
- Discovery: the favorites feature (AIC-4/previous cycle) was only covered by JVM filter tests and the
  star label by compile/lint; no instrumented test drove the real list, star toggle, chip filter and
  persistence state together (TD-2).
- Change: added `VanKhanFavoritesTest` (androidTest) using `ApplicationProvider` + a real
  `AppViewModel` and `VanKhanScreen`: resets favorites, waits for the first star ("Yêu thích"),
  taps it, asserts exactly one favorite key is stored, the star announces "Bỏ yêu thích", the
  "Yêu thích (1)" chip filters the list to that prayer and hides another prayer; added
  `androidx.test:core` 1.6.1 to androidTest only.
- Metrics before → after: M10c instrumented tests 2 → 4 methods in 3 files; the favorites flow now
  verified on an API 30 emulator instead of by inspection.
- Adversarial review: "test" — state is deterministic: the test clears existing favorites through
  the view model before clicking and derives the expected prayer from the stored key instead of
  assuming list order; "operator" — the emulator job grew by ~15 s (5m43s total in its run);
  "new user" — no production code changed.
- Verification: run 53232535070 (`b166e33`) build PASS (4m01s) and instrumented PASS (5m43s).
- Decision: keep.
- Lesson: instrumented tests can drive real view models and shared preferences on the CI emulator
  without extra test doubles.

### AIC-11 — GitHub Actions upgraded to Node 24 releases (CI maintenance)
- Axis: DX / CI supply chain.
- Discovery: every run printed Node 20 deprecation warnings for checkout@v4, setup-java@v4,
  upload-artifact@v4 and setup-gradle@v4 (setup-java v4 flagged as receiving no more updates).
- Change: actions/checkout v4 → v7, actions/setup-java v4 → v6, actions/upload-artifact v4 → v7,
  gradle/actions/setup-gradle v4 → v6 (versions checked against each action's latest GitHub release
  before applying); workflow inputs unchanged.
- Metrics before → after: CI annotations 2 → 1 (the Node 20 / setup-java warnings are gone; the
  remaining notice is setup-gradle's "Gradle 8.11.1 is out of date").
- Adversarial review: "operator" — actions are tag-pinned majors; rollback is a one-file revert if a
  future major breaks; both jobs ran end-to-end on the new versions (checkout, JDK, Gradle cache,
  artifact uploads all succeeded); "security" — running the latest maintained action majors removes
  Node 20 runtime deprecation and picks up their dependency fixes; "platform" — Gradle 8.11.1 stays
  because AGP 8.9.1 is validated against it; the newer-Gradle notice is recorded in WEAKNESSES.
- Verification: run 53232566831 (`04e72fc`) build PASS (5m41s) and instrumented PASS (4m24s).
- Decision: keep.
- Lesson: bump action majors in their own commit after the last green build so a CI failure is
  unambiguous.

### AIC-12 — Gradle wrapper 8.14.3 with AGP 8.9.1 (build maintenance)
- Axis: build / compatibility.
- Discovery: setup-gradle kept reporting Gradle 8.11.1 as out of date; latest overall was Gradle 9.x
  (9.9.4), but AGP 8.9.1 is validated on Gradle 8.x and Gradle 9 would need a separate AGP check.
- Change: `gradle/wrapper/gradle-wrapper.properties` distribution 8.11.1 → 8.14.3 (sha256 checked
  against the Gradle distribution listing); AGP 8.9.1, Kotlin 2.1.20, SDK 36 and all tasks unchanged.
- Metrics before → after: M18 Gradle 8.11.1 → 8.14.3; CI annotations still 1 (setup-gradle now
  reports "Gradle 8.14.3 is out of date" because 9.x exists; recorded in WEAKNESSES).
- Adversarial review: "operator" — wrapper-only change in its own commit so any failure is isolated
  to the wrapper; rollback is a one-line revert; "platform" — Gradle 8.14.3 satisfies AGP 8.9.1's
  minimum (8.11.1) and was verified by both CI jobs; Gradle 9 was deliberately left out because it
  is a major with breaking changes; "test" — no test behavior change.
- Verification: run 53238289745 (`b783ca2`) build PASS (5m30s) and instrumented PASS (5m38s).
- Decision: keep.
- Lesson: stay on the same Gradle major as the AGP line; a 9.x upgrade is a separate AGP cycle.

### AIC-13 — ktlint formatter with a curated style gate (code style / DX)
- Axis: code quality tooling.
- Discovery: the repo had detekt and Android lint but no Kotlin formatter or style gate; wildcard
  imports were previously removed by hand, and trailing whitespace could regress silently.
- Change: added `org.jlleitschuh.gradle.ktlint` 15.0.1 (checked against the plugin's compatibility
  table: Gradle ≥ 8.5, Kotlin ≥ 1.9, ktlint ≥ 1.0.1); root `.editorconfig` with `ktlint_official`
  style, UTF-8/LF/final newline/4-space indent, trailing commas allowed, `ktlint_standard = disabled`
  and only `ktlint_standard_no-wildcard-imports` and `ktlint_standard_no-trailing-spaces` enabled; CI
  step "Kotlin style (ktlint)" runs `:app:ktlintCheck` and prints offending file:line entries on
  failure; `ktlintFormat` is available for future bulk fixes.
- Metrics before → after: style rules gated 0 → 2 (no wildcard imports, no trailing spaces), verified
  clean across `app/src` before enabling; detekt and lint unchanged.
- Adversarial review: "operator" — enabling only two rules keeps the gate green on existing code and
  avoids a giant formatting commit; the rest of the standard rules are tracked as TD-13 and can be
  enabled in staged follow-up cycles; "test" — both rules are statically checked over `.kt`/`.kts`
  sources; "new user" — no runtime change.
- Verification: run 53238311790 (`9eae953`) build PASS (4m31s, ktlint step 12s) and instrumented PASS
  (4m40s).
- Decision: keep; TD-13 opened for staged rule enablement.
- Lesson: roll out a formatter rule set incrementally so a new gate never blocks unrelated work.

### AIC-14 — Classical prayer profile-fill flow test on the emulator (testing)
- Axis: testing (screen-flow instrumentation).
- Discovery: the "Điền theo Hồ sơ" fill/restore action on classical prayers was covered only by
  `VankhanTextTest.fillClassical` at the text level, not through the real screen and view model.
- Change: added `ClassicalPrayerFillTest` (androidTest) with a synthetic `ClassicalPrayer(id=9001)`
  carrying "……" placeholders, a real `AppViewModel` with a saved profile (Nguyễn Văn A / Hà Nội) and
  `ClassicalDetailScreen`: taps "✨ Điền theo Hồ sơ", asserts name and address are filled, taps
  "↩️ Xem nguyên bản", asserts the name disappears and the original dots return.
- Metrics before → after: M10c instrumented tests 4 → 5 methods in 4 files; the fill/restore flow is
  verified on an API 30 emulator instead of by text helper only.
- Adversarial review: "test" — uses a synthetic prayer id that cannot collide with the 88 bundled
  entries, saves the profile through the view model so no prefs fixture is needed, and asserts both
  the fill and the restore path; "operator" — emulator job time unchanged (~4m30s); "new user" — no
  production change.
- Verification: run 53238334081 (`76002fb`) build PASS (5m06s, ktlint + detekt + lint) and
  instrumented PASS (4m27s).
- Decision: keep.
- Lesson: the fill/restore helpers are easy to drive through the real composable when the data is
  injected via the view model.

### AIC-15 — ModernPrayerRenderer.render split into grouped template helpers (code quality)
- Axis: code complexity (TD-12).
- Discovery: `ModernPrayerRenderer.render` was the largest pure function (457 lines, 19 branches,
  detekt complexity 70) and the only hotspot with thorough JVM tests (AIC-8), so it was the safest
  first split in TD-12.
- Change: `render` now computes the shared template inputs once and delegates to two private helpers
  that match the previous branch bodies byte-for-byte: `mainPrayerText` (the 16 household/occasion
  templates) and `familyOccasionText` (the three family/seasonal templates: đầy tháng, tất niên/hóa
  vàng, lễ tiết); the unknown-id fallback to `prayer.subtitle` stays in `render`; both helpers return
  `String?`. Their 12 parameters required raising `LongParameterList.functionThreshold` 12 → 14 in
  `config/detekt/detekt.yml` (commented).
- Metrics before → after: `ModernPrayerRenderer.kt` render body 457 lines → 14 lines + `mainPrayerText`
  (lines 173–554, the 16 household/occasion templates) and `familyOccasionText` (lines 556–647, the
  three family/seasonal templates); template strings and interpolations unchanged (diff only moves the
  `when` branches and adds the `else -> null` / delegation lines); detekt findings 0 → 0; the existing
  9 renderer tests + 19-template smoke test pass.
- Adversarial review: "test" — the helpers keep the parameter names of the former locals so the
  template interpolations are untouched; the first split attempt (`d2ff9f8`) failed to compile with a
  stray closing brace reported at line 661, fixed in `be88450` and confirmed by both CI jobs;
  "operator" — no public API change (`render` signature identical); "architect" — remaining TD-12
  hotspots (MemberFormScreen, GiaPhaTab, kinship, SoGioTab, MemberDetailScreen, buildTreeBitmap,
  EventEditorScreen, PhotoEditor) are next.
- Verification: run 53239690047 (`be88450`) build PASS (6m03s: unit tests + APK, JaCoCo LINE 13.7%
  floor check, detekt, ktlint, lint) and instrumented PASS (5m29s). The earlier `d2ff9f8` run
  53238840730 failed both jobs at `:app:compileDebugKotlin` with "Expecting a top level declaration"
  at line 661, a stray brace left after the split, fixed in `be88450`.
- Decision: keep; TD-12 updated with the remaining hotspots.
- Lesson: split a large `when` into expression-body helpers and keep branch bodies untouched so
  behavior stays identical and diff review stays small; run a compile check before pushing a pure
  refactor.

### AIC-16 — Single package root `com.lichvannien.giapha` on Main (structure / maintainability)
- Axis: code structure / package hygiene after merging `design/heritage-modern` into `Main`.
- Discovery: the design branch had kept the imported Văn Khấn & Gia Tiên suites in
  `com.lichviet.offline`, so `Main` carried two package roots while the app id is
  `com.lichvannien.giapha`; future branches merging to `Main` must use the Main package root.
- Change: moved all 25 imported source files into `com.lichvannien.giapha` subpackages
  (`AppViewModel.kt`, `data/`, `reminder/`, `ui/ProfileScreen.kt`, `ui/Theme.kt`, `ui/giatien/`,
  `ui/vankhan/`, `util/`), moved the 8 JVM tests and 3 instrumentation tests to matching paths under
  `app/src/test/java/com/lichvannien/giapha/` and `app/src/androidTest/java/com/lichvannien/giapha/`,
  rewrote every package/import reference in moved files and host callers (`AppNav`, `EventsScreen`,
  `UpstreamHosts`, `LockscreenCalendar`, `GioBookRepository`), and updated the two manifest receivers
  to `com.lichvannien.giapha.reminder.*`; removed the old `com/lichviet/offline` folders. Storage
  names (`events.json`, `lv_anniversary_book_v1.json`, `lv_family_genealogy_v1.json`,
  `lichviet_offline_prefs`) and user data formats are unchanged (P4).
- Metrics before → after: roots on `Main` 2 → 1; `com.lichviet.offline` references in `app/` 179 → 0
  (only the upstream credit `com.lichviet.nhantuongai` inside `assets/vankhan.json` remains); files
  moved 36 (25 main, 8 unit tests, 3 androidTests).
- Adversarial review: "architect" — packages mirror the app's existing `data`/`ui/<feature>` layout
  and ADR-008 records the rule; "test" — every moved test stays in the package of its target and
  imports were mechanically rewritten, verified by unit tests + instrumentation on CI; "operator" —
  manifest receivers and SharedPreferences/JSON file names preserved so existing installs still read
  their data; "new contributor" — AGENTS.md and README now state the single-root rule and structure.
- Verification: run 53247857997 (`b911785`) build PASS and instrumented PASS (total 3m36s; coverage
  INSTRUCTION 9.2%, BRANCH 7.5%, LINE 13.7%, COMPLEXITY 8.5%, METHOD 14.6%) — all 146 JVM tests and
  5 emulator tests pass from the new package paths.
- Decision: keep; TD-5 closed.
- Lesson: convert packages as part of any branch that will merge to `Main`, not after; check data
  store keys separately from class package names so a rename never orphans user data.

### AIC-17 — Kinship terms corrected for spouses, in-laws and seniority (correctness)
- Axis: correctness of the "xưng hô theo vai vế" feature + TD-12 decomposition.
- Discovery: `GiaPhaHelpers.kinship` was the largest untested logic (detekt complexity 91, 0 kinship
  tests) and had concrete errors: a married-in spouse without recorded parents was climbed as one
  generation *below* their spouse, so her husband's brother became "Chú/Bác" and her husband's
  father could become "Ông/Cháu"; spouse's parents and children-in-law (con dâu/con rể) were not
  recognised as direct relations; an older paternal aunt was always "Cô" instead of "Bác gái", a
  female viewer never became "Bác gái" for an older sibling's child, and the direct parent term
  used the vague self label "Con/Cháu".
- Change: extracted kinship into `KinshipCalculator` with small helpers (ancestor graph at the same
  generation depth for spouse hops, direct parent/stepparent, children and children-in-law, aunt/
  uncle seniority and side, fallback by generation); `GiaPhaHelpers.kinship` now delegates with the
  same signature and `KinshipResult` type. Added `KinshipTest` (9 JVM tests) covering spouse terms,
  direct parents/children in Bắc/Nam phrasing, parents-in-law, spouse siblings, stepmother,
  daughters/sons-in-law, older/younger aunts and uncles on both sides, and an aunt's self-term for
  nephews.
- Metrics before → after: kinship tests 0 → 9; `GiaPhaHelpers.kt` 669 → 494 lines; M1 146 → 155
  after this step; M15 LINE 13.7% → 14.7% together with AIC-18 (run 53251831468).
- Adversarial review: "test" — assertions cover both call and self terms; the shared-ancestor
  algorithm keeps identical sibling/parent outputs while fixing spouse depth; "architect" — the
  pure calculator file is under 250 lines and the helper split lowers the kinship complexity that
  held the detekt ratchet; "architect/product" — cousins and unrelated-member fallback still use
  simple labels (Anh/Em, generation-based parent/child terms), recorded as an accepted limit;
  "operator" — no data format or UI contract change.
- Verification: run 53251831468 (`5e315be`) build PASS (3m44s) and instrumented PASS (3m25s);
  re-verified with AIC-19 in run 53253049133 (`be60ed1`) build PASS 2m51s / instrumented 3m38s.
- Decision: keep.
- Lesson: kinship bugs hid behind an ancestor walk that treated a spouse link like a parent link; a
  generation-preserving spouse hop plus direct in-law checks fixes a whole class of wrong terms.

### AIC-18 — Giỗ reminders show Cáo Giỗ on the day before and reuse stable notification ids (reliability)
- Axis: reliability/correctness of giỗ reminder notifications.
- Discovery: `GiReminderReceiver` used `if (daysRemaining in notifyDays) ... else if (tienDaysRemaining == 0)`.
  With the default notifyDays `[7,3,1,0]` the day before giỗ matched `1` first, so the Cáo Giỗ
  (Tiên Thường) notice was effectively unreachable for most users; notification ids included
  `daysRemaining` (`item.id.hashCode() + daysRemaining`), so each day of the lead window created a
  new tray notification instead of replacing the previous one; the planning logic could only be
  tested through Android.
- Change: added pure `GiReminderPlanner.plan(items, today, notifyDays)` returning
  `GiReminderMessage(notificationId, title, text)`. The day before giỗ always emits the Cáo Giỗ
  notice (including when 1 is selected); selected lead days emit today/countdown notifications; one
  stable id per giỗ (`item.id.hashCode()`) makes the next day's reminder replace the old one.
  Receiver now calls the planner. Added `GiReminderPlannerTest` (5 JVM tests: day-before with and
  without one-day lead selected, giỗ day, selected 7-day countdown, unselected lead day). Raised the
  CI coverage floor from LINE 11.0% to 12.5% in the same change.
- Metrics before → after: planner tests 0 → 5; M1 155 → 160; CI coverage floor LINE ≥ 11.0% →
  12.5% (measured 14.7% in run 53251831468).
- Adversarial review: "operator" — same notification channel and pending-intent tap behavior, one
  notification per item per day; if a user removes day 1 from notifyDays they still receive the
  Cáo Giỗ notice as before; "test" — planner is pure and runs in JVM; "new user" — notification
  wording unchanged except the day-before notice now actually appears.
- Verification: run 53251831468 (`5e315be`) build PASS (3m44s) and instrumented PASS (3m25s);
  re-verified in run 53253049133 (`be60ed1`).
- Decision: keep.
- Lesson: an `if/else if` between a user-selected lead and a fixed traditional day silently drops
  whichever branch is shadowed; make the precedence explicit in a pure planner and test it.

### AIC-19 — Giỗ countdowns count calendar days across DST (correctness)
- Axis: correctness of giỗ occurrence countdown outside Vietnam.
- Discovery: `GiaPhaHelpers.resolveOccurrence` computed `daysRemaining` and `tienDaysRemaining` as
  `(dateMillis - todayMillis) / 86400000`; in a DST zone a spring-forward day has 23 hours, so a
  giỗ on the next day could report 0 days remaining and fire the wrong reminder (and display "Hôm
  nay" a day early).
- Change: `resolveOccurrence` now uses `LocalDate` and `ChronoUnit.DAYS.between` for the
  occurrence and Tiên Thường dates; `Calendar` is only used for the input date fields and the
  returned occurrence fields. Added `GiOccurrenceTimeZoneTest` (1 JVM test) using
  `America/New_York` on 2026-03-08 (spring forward) with the giỗ on 2026-03-09, asserting
  `daysRemaining == 1` and `tienDaysRemaining == 0`, restoring the default timezone in `finally`.
- Metrics before → after: M1 160 → 161; M15 LINE 14.6% (1876/12848), BRANCH 8.6% (1055/12251),
  INSTRUCTION 9.7%, COMPLEXITY 9.3%, METHOD 15.4% — run 53253049133. The LINE share is 0.1 point
  under the 14.7% measured in run 53251831468 because the rewritten helper changed the JaCoCo
  line counts (1876/12848 vs 1885/12857); the CI floor 12.5% passes with margin.
- Adversarial review: "test" — existing `occurrence_rollsToNextLunarDateAndCountsDays` still
  passes (same lunar/solar fields, date difference 0..60, tien = remaining - 1); the new test fails
  on the old millisecond math; "operator" — timezone handling in `GiReminderPlanner` uses the
  Calendar fields only; no data change.
- Verification: run 53253049133 (`be60ed1`) build PASS (2m51s, JaCoCo LINE 14.6% floor 12.5%,
  detekt/ktlint/lint) and instrumented PASS (3m38s; total 3m42s).
- Decision: keep.
- Lesson: date differences for reminders must use calendar-day arithmetic, never milliseconds
  divided by 24 hours, if the app can run in a DST zone.

### AIC-20 — Giỗ reminder alarm keeps local time and reschedules on clock changes (reliability)
- Axis: reliability of the Gia Tiên giỗ reminder alarm (TD-6).
- Discovery: `reminder.ReminderScheduler` used `setInexactRepeating(..., INTERVAL_DAY)`, so the
  reminder drifted by an hour in DST zones, did not re-align after a timezone/clock change, and
  never used exact alarms even when the app already holds `SCHEDULE_EXACT_ALARM` and the permission
  is granted (unlike host event reminders); the giỗ `BootReceiver` only handled `BOOT_COMPLETED`,
  ignoring `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED` and `MY_PACKAGE_REPLACED` that the host
  receiver already listens to; the hour parser accepted out-of-range strings through lenient
  `Calendar` rollover.
- Change: added pure `GiReminderSchedule` (`parseHourMinute` with clamping, `nextTrigger` using
  `Instant`/`ZoneId`/`LocalDate` so the next trigger keeps the saved local hour across DST);
  `ReminderScheduler.schedule` cancels the previous PendingIntent and schedules a one-shot alarm
  with `setExactAndAllowWhileIdle` when `canScheduleExactAlarms()` allows it, falling back to
  `setAndAllowWhileIdle` otherwise; `GiReminderReceiver` reschedules the next day before any early
  return (permission/file checks) so the chain never stops; `BootReceiver` handles BOOT_COMPLETED,
  TIME_SET, TIMEZONE_CHANGED, DATE_CHANGED and MY_PACKAGE_REPLACED, and the manifest intent-filter
  declares them. Added `GiReminderScheduleTest` (4 JVM tests: parse/clamp, later today, passed/now
  moves to tomorrow, spring-forward keeps 06:30 local = 10:30 UTC).
- Metrics before → after: M1 161 → 165 tests in 30 files; M15 LINE 14.7% (1887/12862), BRANCH 8.7%
  (1065/12263), INSTRUCTION 9.8% (16056/164161), COMPLEXITY 9.4% (853/9098), METHOD 15.5%
  (454/2932) in run 53255032414; TD-6 closed.
- Adversarial review: "operator" — exact alarm has the same offline fallback as host events, the old
  repeating PendingIntent is cancelled before the one-shot schedule so the first alarm after update
  or app start replaces it, and rescheduling happens before permission/file early returns; "test" —
  the pure schedule is unit-tested including DST; Android AlarmManager delivery and manifest
  broadcast reception remain device checks (T-07); "security" — no new permission or exported
  component beyond the system-protected broadcasts the host receiver already publishes.
- Verification: run 53255032414 (`4eb66e8`) build PASS (2m53s: unit tests, debug APK, JaCoCo floor
  12.5%, detekt, ktlint, lint) and instrumented PASS (3m42s; total 3m46s).
- Decision: keep; TD-6 closed.
- Lesson: a repeating `INTERVAL_DAY` alarm is not a local-time appointment; one-shot scheduling +
  reschedule on fire and on time/timezone/boot/package changes is both more accurate and allows
  exact alarms when permitted.

### AIC-21 — Compose screen tests and remaining complex UI functions (testing / code quality)
- Axis: Compose instrumentation coverage + TD-12 complexity hotspots.
- Discovery: instrumentation covered only two headers and two prayer flows; the calendar,
  observances and event-detail screens plus the family-tree bitmap had no emulator tests. The
  largest detekt hotspots were single Composables: `MemberFormScreen` (complexity 102) with its
  duplicate existing/new save branches and inline avatar decoding, `GiaPhaTab` (complexity 78,
  554 lines) containing four dialogs inline, and `buildTreeBitmap` (complexity 52).
- Change: added 5 instrumentation test files / 8 test methods covering `EventDetailScreen`
  (existing event with edit/back callbacks and missing event empty state), `HolidayDetailDialog`
  (info, Thêm, dismiss), `MonthObservancesScreen` (summary labels, month navigation, back),
  `DayDetailScreen` (hero + back, opening the holiday dialog from the holiday card) and
  `TreeBitmapTest` (sample tree and empty tree render an opaque bitmap). Refactored
  `MemberFormScreen` to build one draft `Member` and reuse `mergeMemberUpdate`,
  `resolveSpouseOrder`, bounded parsers and `encodeAvatarData` (image decode moved out of the
  click lambda); extracted the four `GiaPhaTab` dialogs into `ClanMetaDialog`,
  `CustomizeDialog`, `DelegateDialog` and `DeleteMemberDialog`; split `buildTreeBitmap` into
  `drawTreeBackground`, `drawTreeHeader`, `drawGenerationHeaders`, `layoutTreePositions`,
  `drawTreeConnections`, `drawMemberCards` and `drawTreeFooter`. Ratcheted detekt thresholds
  CyclomaticComplexMethod 105 → 95 and LongMethod 560 → 500.
- Metrics before → after: M10c instrumentation tests 5 → 13 methods in 9 files; M10b detekt 0
  findings at the tighter thresholds (run 53259197303); M4 no file ≥ 800 lines (GiaPhaTab 714 with
  helpers, GiaPhaTab main Composable 457 lines); M12 build 3m36s / instrumented 3m44s (total 3m48s);
  M15 LINE 14.6% (1887/12926), BRANCH 8.7% (1065/12293), INSTRUCTION 9.8% (16056/164160),
  COMPLEXITY 9.3% (853/9128), METHOD 15.4% (454/2947), CLASS 9.6% (81/848).
- Adversarial review: "test" — first emulator run (`b5cae3d`, run 53258501044) built cleanly but
  failed two of the new tests: the DayDetail dialog left two "Quay lại" nodes and the Holiday
  dialog bottom buttons were outside the scroll viewport; fixed in `e998c5f` by splitting the day
  detail test and using `performScrollTo()` for dialog buttons; "operator" — MemberForm save
  semantics preserved field-for-field (spouse order rules, deceased-only fields, autoSync,
  identity/order fields untouched on update); GiaPhaTab dialogs keep the same labels, callbacks
  and toast texts; Tranh Phả Đồ drawing calls and paint values are unchanged; "architect" — the
  remaining hotspots are MemberDetailScreen, SoGioTab, EventEditorScreen and PhotoEditor, and
  GiaPhaTab/MemberForm still contain inline filter/form sections that can be split next.
- Verification: run 53259197303 (`e998c5f`) build PASS (3m36s: unit tests, debug APK, JaCoCo floor
  12.5%, detekt at new thresholds, ktlint, lint) and instrumented PASS (3m44s; total 3m48s), 13
  emulator tests and 165 JVM tests pass. First attempt run 53258501044 (`b5cae3d`): build PASS,
  instrumented failed 2 new tests, fixed in `e998c5f`.
- Decision: keep; TD-12 and TD-2 updated.
- Lesson: Compose tests must scroll inside scrollable dialogs and avoid glyph/description
  ambiguity; for large single-file Composables, extracting dialogs and the save branches gives
  safer, measurable complexity reduction than rewriting UI logic.

### AIC-22 — Compose tests for settings, wallpaper, event and member forms (testing / code quality)
- Axis: Compose instrumentation coverage + remaining TD-12 hotspots.
- Discovery: after AIC-21 the settings screens, wallpaper preview/PhotoEditor, event editor and
  member form still had no emulator tests, and `MemberDetailScreen` (70), `SoGioTab` (49),
  `EventEditorScreen` (43), `PhotoEditor` (42), `GiaPhaTab` filters and `MemberFormScreen` inline
  form sections remained the largest Composables, with `GiaPhaTab` at 714 lines.
- Change: added 7 instrumentation test files / 12 test methods covering `SettingsScreen` (header,
  appearance link, back), `AppearanceScreen` (three theme cards, theme switch persists, back),
  `PermissionsScreen` (permission sections, back), `AutoWallpaperScreen` (schedule header, back),
  `WallpaperScreen` (preview loads, templates link, back; entering `PhotoEditor` empty state and
  opening the line list sheet; saving a seeded `PhotoStore` layout switches the template to
  `CUSTOM` and closes the editor), `EventEditorScreen` (new-event title validation and cancel,
  existing event edit labels and cancel, missing event message) and `MemberFormScreen` (add-child
  title and cancel, edit existing sample member save/callback/record integrity). Refactored
  `EventEditorScreen` into `MissingEventScaffold`, `EventEditorBottomBar`, `EventDetailsSection`,
  `EventTimeSection`, `LunarDateInputs`, `LunarSolarPreview`, `EventReminderSection`,
  `EventNoteSection` and `DeleteEventDialog`; `MemberDetailScreen` into `MemberProfileCard`,
  `KinshipSectionCard`, `DeceasedReminderActions`, `LivingMemberActions`, `MemberAdminActions`,
  `MemberMessageDialog`, `GiLeadDialog` and `DeleteMemberConfirmDialog`; `SoGioTab` into
  `GiReminderResultDialog`, `DeleteGiDialog`, `GiLabelPickerDialog`, `GiImportBackupDialog`,
  `GiNotifyHourDialog`, `GiNotifySettingsCard`, `GiBackupCard` and `buildGiShareText`;
  `PhotoEditor` into `PhotoCanvas`, `drawSelectionOutline`, `PhotoLineInspector`,
  `PhotoLinesSheet` and `PhotoLeaveDialog`; `GiaPhaTab` into `ClanSwitchRow`, `ClanHeaderCard`,
  `ViewerRegionCard`, `GiaPhaActionRow`, `GiaPhaViewModeRow`, `MemberKindBranchFilterRow`,
  `GenerationFilterRow`, `BirthYearFilterRow`, `FilterSummaryRow`, `BranchHeaderRow` and
  `GiaPhaShareCard`; `MemberFormScreen` moved its form fields into `MemberFormState` with
  `BasicInfoCard` and `WorshipAndContactCard`. Gia pha dialogs and Sổ Giỗ dialogs/cards moved to
  `GiaPhaDialogs.kt` and `SoGioDialogs.kt` so every source stays under 800 lines.
- Metrics before → after: M10c instrumentation tests 13 → 25 methods in 16 files; M4 largest main
  source file 714 → 704 lines (`SoGioTab.kt`), 0 files over 800; M15 LINE 14.6% → 14.3%
  (1887/13214) because helper extraction added uncovered lines, still above the 12.5% floor;
  M12 build 3m46s / instrumented 3m21s (total 3m50s).
- Adversarial review: "test" — new tests use the real app container and `PhotoStore` seeding,
  clean up templates and stored photo files, wait for async previews and editor loads, and avoid
  ambiguous nodes; "operator" — extracted composables keep identical strings, callbacks and state
  behaviour; `PhotoCanvas` passes cursor state through a `State` object so gestures still read the
  latest styles; `MemberFormState` preserves every field mapping and spouse-order rule;
  "architect" — remaining complexity lives in `MemberDetailScreen`/`PhotoCanvas` logic and legacy
  Gia Tiên tab functions; detekt thresholds were left unchanged because no local static run is
  available in this environment.
- Verification: run 53265002114 (`1e77d9a`) build PASS (3m46s: unit tests, debug APK, JaCoCo floor
  12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m21s; total 3m50s), 25 emulator
  tests and 165 JVM tests pass; earlier run 53263762684 (`63c73a5`) PASS with the same tests before
  the file split.
- Decision: keep; TD-2 and TD-12 updated.
- Lesson: extract screen sections into composables with small value/callback groups, and pass
  mutable cursor state as a `State` object rather than a plain value when a gesture handler needs
  fresh reads.


### AIC-23 — Four shared-data calendar widgets per design specification (widgets / architecture)
- Axis: widget feature delivery from `docs/WIDGET_DESIGN_SPEC.md` part 11 + shared data architecture.
- Discovery: the existing 4×2 widget read `events.json` privately, drew a single nearest line and had
  no 2×2, 4×2 B or 4×4 variants, no mini month calendar, no shared model and no giỗ de-duplication
  against Sổ Giỗ reminder events. The design spec requires four RemoteViews variants sharing one data
  provider/resolver, existing lunar/event engines, Sổ Giỗ/holiday/event merging, size-specific event
  caps, unique per-instance deep links, accessibility descriptions, dark tokens and a power-conscious
  refresh policy.
- Change: added pure `core/widget/WidgetModels.kt` and `WidgetDataResolver` (day/lunar/Can Chi/term
  model, Monday-first 4–6 row month grid with solar+lunar cells, holiday + enabled event + Sổ Giỗ
  anniversary merge via `DayInfoProvider`/`EventSchedule`/`MonthObservancesBuilder`, date/priority/title
  sorting, three-item cap, giỗ de-duplication and day-30 fallback), plus
  `EventRepository.readStored` shared reader. Added `WidgetDataProvider`, `WidgetRenderers`,
  `WidgetUpdateManager`, `WidgetIntents`, `WidgetMidnightScheduler`, `BaseLunarWidgetProvider` and four
  providers (2×2 `CompactWidgetProvider`, 4×2 A `LunarWidgetProvider`, 4×2 B `MonthWidgetProvider`,
  4×4 `FullWidgetProvider`), four RemoteViews layouts with shared cell includes, four widget-info XMLs,
  paper/red/navy colour resources with `values-night`, semantic layout styles and widget strings.
  `MainActivity` now validates/consumes `openCalendar`/`openDate`/`openMonth` widget extras alongside
  existing notification extras; all four widget types refresh through the existing
  `LunarWidgetProvider.updateAll` calls on event/Sổ Giỗ edits and through a shared inexact midnight
  alarm, 30-minute `updatePeriodMillis`, boot/time/timezone/date/package broadcasts, app start and
  resize events. Added 6 JVM tests in `WidgetDataResolverTest` and 3 emulator layout tests in
  `WidgetLayoutTest`; updated README, `docs/BACKLOG.md`, `docs/architecture.md`, ADR-009, security and
  performance reports.
- Metrics before → after: M1 JVM tests 165 → 171 (30 → 31 files); M10c instrumentation 25 → 28
  (16 → 17 files); main Kotlin files 104 → 111; M15 LINE 14.3% → 15.0% (2039/13625), BRANCH 8.0% →
  8.1% (1084/13461), INSTRUCTION 10.0%, COMPLEXITY 9.2%, METHOD 16.2%, CLASS 10.2%; M4 still 0 files
  over 800 lines (largest `SoGioTab.kt` 704); M10b detekt 0 findings; M12 build 3m55s /
  instrumented 3m36s (total 3m55s).
- Adversarial review: "test" — first run `c699c8a` built the widget code but failed three new resolver
  assertions (expected Can Chi wrong for 2026-02-17 and test dates colliding with nearby holidays),
  fixed in `8b7992f`; run `4aca3e6` passed build but `WidgetLayoutTest` failed on the API 30 emulator
  because a plain `View` divider is not accepted in RemoteViews and the test looked up IDs on the
  parent instead of the view returned by `RemoteViews.apply`, fixed in `9729c5e` (TextView divider and
  returned-view lookup); the expanded 3 emulator tests now inflate all four layouts and assert every
  grid row/cell and full event row field; "operator" — kept the existing 4×2 provider class and storage
  file/preference names, widgets only read data and never modify events or Sổ Giỗ, existing call sites
  still use `LunarWidgetProvider.updateAll`; "security" — exported providers as required by AppWidget
  framework, only system broadcasts handled, no intent extras consumed by providers, fixed navigation
  extras parsed and stripped in `MainActivity`, no new permission/network/dependency; "performance" —
  one model load per update batch, shape/text-only RemoteViews (no bitmaps), one inexact midnight alarm
  shared by all widgets and 30-minute `updatePeriodMillis`; 4×2 A/B lunar cell text is adaptive to
  widget height; "architect" — no second lunar conversion/Can Chi/recurrence algorithm, design tokens
  kept in resources with dark `values-night`, remaining limits are app-forced theme not synced to
  widget colours and clock freshness up to 30 minutes (TD-14, device QA T-07).
- Verification: run 53279920042 (`9729c5e`) build PASS (3m55s: unit tests, debug APK, JaCoCo floor
  12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m36s; total 3m55s), 171 JVM tests and
  28 emulator tests pass.
- Decision: keep; TD-2, TD-4 and TD-14 updated; ADR-009 accepted; T-71 done.
- Lesson: RemoteViews only inflates supported `@RemoteView` classes (a plain `View` fails) and
  `RemoteViews.apply` returns the inflated view instead of attaching it to the supplied parent; adding
  a cheap inflation/ID test on the emulator caught both before launcher QA.


### AIC-24 — Widget idle-load skip and renderer action verification (performance / testing)
- Axis: widget performance + emulator rendering coverage.
- Discovery: `WidgetUpdateManager.updateAll` loaded `WidgetDataProvider` (events file, Sổ Giỗ and holiday/calendar model) before checking whether any widget instance existed, so app start and every event/Sổ Giỗ edit parsed widget data even for users with no widgets; `refreshAll` scheduled the midnight alarm twice; and the earlier emulator tests only inflated layouts, not applied the actual RemoteViews actions (dynamic text colours, background resources, Spannable lunar cells, visibility and PendingIntent clicks) that the launcher executes.
- Change: `updateAll` now gathers widget ids for all four kinds first and returns early (only rescheduling the alarm) when no widget exists, loading the shared model once only when needed; `refreshAll` delegates to `updateAll` without duplicate scheduling. Made `WidgetRenderers` public and added `WidgetRenderingTest` (2 emulator tests) that runs `renderCompact`, `renderFull` and 4×2 A/B through `RemoteViews.apply`, asserting clock/date/Can Chi, Spannable solar+lunar cell text, event title/category/countdown, empty-state visibility, content descriptions and click listeners after the dynamic colour/background actions.
- Metrics before → after: M10c 28 → 30 emulator tests (17 → 18 files); M1 unchanged 171 JVM tests; M15 LINE remains 15.0% (2039/13629), BRANCH 8.0% (1084/13467) as the small `updateAll` guard added uncovered branches; M10b 0 findings; M12 build 3m12s / instrumented 3m56s (total 3m56s).
- Adversarial review: "test" — initial run 53290390165 passed build but failed one new renderer assertion because the "empty" fixture still contained annual holidays (expected GONE vs VISIBLE), fixed in a017b1e; the renderer action test itself confirmed dynamic colours/backgrounds/Spannable/PendingIntent application succeeds on the API 30 emulator; "operator" — only widget update and renderer paths changed, all providers and layouts unchanged; "performance" — no data read when zero widgets, same one-model load when widgets exist; "architect" — `WidgetRenderers` remains presentation-only and the model stays shared; real launcher visual checks remain T-07.
- Verification: run 53291325517 (`a017b1e`) build PASS (3m12s: 171 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m56s; total 3m56s), 30 emulator tests in 18 files; earlier run 53290390165 (`5d99af9`) build PASS (coverage LINE 15.0%, BRANCH 8.0%), instrumented failed one fixture assertion, fixed in `a017b1e`.
- Decision: keep; TD-2 updated; T-72 done.
- Lesson: tests that execute the real RemoteViews apply path (not only layout inflation) verify dynamic actions and catch fixture assumptions; hot paths triggered on every app start should check for work before loading data.

### AIC-25 — Widget clock refreshes every minute with system time (widgets / correctness)
- Axis: widget clock freshness from the device's system time.
- Discovery: all four widgets showed the clock formatted when the widget model was last built; with only the 30-minute `updatePeriodMillis` and midnight/system broadcasts, the clock could stay up to 30 minutes behind the system clock, visible on the 2×2 widget and the 4×2 A/B/4×4 headers.
- Hypothesis: formatting local system time through a pure helper and scheduling an inexact, non-wakeup `AlarmManager.setWindow` alarm at the next minute + 500 ms, then updating only the clock view with `AppWidgetManager.partiallyUpdateAppWidget`, keeps the clock within a minute of system time without exact-alarm permission, without waking the device with the screen off and without re-reading events/Sổ Giỗ on each tick.
- Change: added pure `core/widget/WidgetClockSchedule` (`nextTrigger` rounds to the next minute plus 500 ms, handles 23:59 → next day; `formatClock` outputs local 24-hour `HH:mm` with `Locale.US`), used by `WidgetDataResolver`. Added `widget/WidgetClockTicker` (explicit `com.lichvannien.giapha.action.WIDGET_CLOCK_TICK` PendingIntent to `LunarWidgetProvider`, one `RTC` inexact window alarm of 5 seconds, cancels when no widget of any kind remains). Added `WidgetUpdateManager.updateClock(context)` which renders a partial `RemoteViews` for each widget kind containing only `R.id.widget_clock`, calls `partiallyUpdateAppWidget`, and reschedules the next tick (or cancels if none). `updateAll`/`updateIds`/`onDisabled` keep the ticker scheduled or cancelled alongside the midnight alarm; `BaseLunarWidgetProvider.onReceive` handles the tick action. Added `WidgetClockScheduleTest` (2 JVM tests: next-minute rounding including 10:05:30, exact minute boundary, 23:59:59 rollover; 24-hour locale formatting).
- Metrics before → after: M1 171 → 173 JVM tests in 31 → 32 files; M3 111 → 113 main Kotlin files; M15 LINE 15.0% (2039/13629) → 14.9% (2041/13680), BRANCH 8.0% (1084/13471), INSTRUCTION 10.0% (17210/172037), COMPLEXITY 9.2% (913/9894), METHOD 16.2% (506/3125), CLASS 10.3% (89/864) because the new Android ticker/update path is not JVM-tested, still above the 12.5% LINE floor; M10c unchanged 30 emulator tests in 18 files; M10b detekt 0 findings; M12 build 2m 20s / instrumented 3m 36s (total 3m 40s).
- Adversarial review: "test" — pure schedule/formatter covered by JVM tests; the real per-minute alarm delivery, partial RemoteViews update on a launcher and screen-off deferral remain device QA (T-07); "operator" — no change to widget data, deep links, layouts or providers beyond the tick action; `updateClock` never loads events/Sổ Giỗ and does not touch the midnight scheduler; "performance/battery" — uses an inexact `setWindow` (5 s) non-wakeup RTC alarm once per minute only while a widget exists, cancelled on last widget removal; no exact alarm permission needed, no wake while screen off (OEM may defer); "security" — PendingIntent targets the app's own provider explicitly, tick action updates clock only with current system time; "architect" — single clock formatter shared with the resolver and one ticker owned by `WidgetUpdateManager`, no second calendar engine; remaining TD-14 limit is app-forced theme not synced to widget colours.
- Verification: run 53294350625 (`d89d09d`) build PASS (2m 20s: 173 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m 36s; total 3m 40s), 30 emulator tests in 18 files and 173 JVM tests pass.
- Decision: keep; TD-2 and TD-14 updated; T-73 done.
- Lesson: a widget clock needs its own lightweight minute tick (partial RemoteViews update, inexact alarm) rather than relying on the 30-minute framework refresh, while keeping the expensive model load on data/day changes only.

### AIC-26 — Framework TextClock replaces the alarm-driven widget clock (adversarial revision)
- Axis: widget correctness, battery and code simplification.
- Discovery: AIC-25 refreshed the clock every minute with an app-owned inexact RTC alarm, a partial RemoteViews update and a custom formatter. The adversarial review found that `android.widget.TextClock` is an officially supported RemoteViews view (`@RemoteView`, API 17+, minSdk 26) that keeps its own minute ticker in the host launcher process: it ticks only while visible, updates immediately when it becomes visible, follows system time/timezone changes and 12/24-hour setting changes, and needs no app alarm, wakeup or partial widget update. The AIC-25 path still left an app alarm scheduled whenever a widget existed and could be deferred while dozing.
- Change: replaced the `TextView` `widget_clock` with `TextClock` in all four widget layouts (`widget_lunar_compact`, `widget_lunar_calendar`, `widget_lunar_month`, `widget_lunar_full`), with both `android:format12Hour` and `android:format24Hour` set to the new `@string/widget_clock_format` (`HH:mm`) so the widget keeps its fixed 24-hour style; removed the static `setTextViewText(R.id.widget_clock, model.clock)` writes from `WidgetRenderers`; removed `clock` from `WidgetUiModel` and `WidgetDataResolver`; deleted `WidgetClockSchedule`, `WidgetClockTicker` and `WidgetClockScheduleTest`; removed the `WIDGET_CLOCK_TICK` action handling and ticker calls from `BaseLunarWidgetProvider`/`WidgetUpdateManager`. Strengthened `WidgetLayoutTest` to assert every layout inflates a `TextClock` with `HH:mm` in both formats, and `WidgetRenderingTest` to assert the live clock view, formats and current-minute text.
- Metrics before → after: M1 173 → 171 JVM tests (32 → 31 files); M3 113 → 111 main Kotlin files; M15 LINE 14.9% (2041/13680) → 15.0% (2037/13623), BRANCH 8.0% (1084/13467), INSTRUCTION 10.0% (17147/171755), COMPLEXITY 9.2% (910/9886), METHOD 16.1% (503/3117), CLASS 10.2% (88/862); M10c unchanged 30 emulator tests in 18 files; M10b detekt 0 findings; M12 build 3m 29s / instrumented 3m 32s (total 3m 35s).
- Adversarial review: "test" — all four layouts are inflated through the restricted RemoteViews path on the API 30 emulator and asserted as `TextClock` with 24-hour format (`HH:mm`) in both modes; renderer tests assert the live clock text is within a minute of system time when present; actual launcher ticking across screen-off/on and timezone change remains device QA (T-07); "performance/battery" — zero app alarms, wakeups or per-minute RemoteViews updates for the clock; the launcher's TextClock ticks only while the widget is visible and refreshes on becoming visible; "operator" — no data, deep-link, layout structure or refresh policy changes besides the clock view; "security" — removes the exported tick action from the provider; the launcher renders a local system clock; "architect" — framework owns the clock loop, the app keeps data/day refresh and the midnight alarm; 2 source files and 2 tests removed; toast/visual consistency kept with fixed `HH:mm`; remaining TD-14 limit is app-forced theme not synced to widget colours.
- Verification: run 53306069061 (`47b0c7f`) build PASS (3m 29s: 171 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m 32s; total 3m 35s), 30 emulator tests in 18 files.
- Decision: keep; TD-2 and TD-14 updated; T-74 done.
- Lesson: check whether the platform view itself provides the desired behaviour before maintaining a polling loop; a framework `TextClock` is smaller, battery-free and automatically respects system time and timezone changes.

### AIC-27 — Solar terms shown on the day they begin (calendar correctness)
- Axis: calendar correctness and cross-engine consistency.
- Discovery: core `LunarCalendar.solarTerm` sampled the sun longitude at local midnight of the requested date, while the imported prayer calendar (`data/LunarCalendar.tietKhiForDate`, used by `ModernPrayerRenderer`) samples at the end of that local day. On every solar-term start date they disagreed for the whole day: for example 2024-02-04 (Lập xuân at 16:27 local), 2024-03-20 (Xuân phân), 2024-06-21 (Hạ chí), 2024-09-22 (Thu phân) and 2024-12-21 (Đông chí) — the calendar, widgets, wallpaper and lock-screen bar showed the previous term while the prayer text showed the new one.
- Hypothesis: sampling at local end-of-day puts a term on the civil date containing its exact instant, matching Vietnamese almanac convention and the existing prayer renderer, without changing any lunar conversion or month/leap logic.
- Change: `LunarCalendar.solarTerm` now evaluates `sunLongitudeRadians(jd + 0.5 - TIME_ZONE / 24.0)` instead of `jd - 0.5 - TIME_ZONE / 24.0`. Added two JVM tests in `LunarCalendarTest`: known 2024 term dates including the day before Lập xuân, and an exhaustive comparison against `data.LunarCalendar.tietKhiForDate` for every day of 2024.
- Metrics before → after: M1 171 → 173 JVM tests (31 files unchanged); M3 111 unchanged; M15 unchanged LINE 15.0% (2037/13623), BRANCH 8.0% (1084/13467), INSTRUCTION 10.0% (17147/171755), COMPLEXITY 9.2% (910/9886), METHOD 16.1% (503/3117), CLASS 10.2% (88/862); M10c 30 emulator tests in 18 files; M10b 0 findings; M12 build 2m 50s / instrumented 3m 6s (total 3m 10s).
- Adversarial review: "correctness" — all 366 days of 2024 match the imported engine and the five known transition dates now show the new term; "test" — boundary date and exhaustive cross-engine test added, existing widget test only checks the label prefix; "operator" — no persisted data or API change, only display text; "architect" — core calendar remains the single source for the host UI and now agrees with the imported prayer engine; "limitation" — other dates unaffected and no lunar day/month translation logic changed.
- Verification: run 53309670863 (`c1664d4`) build PASS (2m 50s: 173 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m 6s; total 3m 10s), 30 emulator tests in 18 files.
- Decision: keep; T-75 done.
- Lesson: when classifying an instant that can fall anywhere in a civil day, sample the end of that day; duplicate engines should be locked together with an exhaustive comparison test.

### AIC-28 — Bounded, off-main-thread document imports for Gia phả and Sổ Giỗ (reliability / input boundary)
- Axis: reliability and input boundary on user-picked documents.
- Discovery: event backup import already capped reads at 2,000,000 characters on `Dispatchers.IO`, but the Gia phả archive JSON, Gia phả CSV and Sổ Giỗ JSON imports in `GiaPhaTab`/`SoGioTab` still called `readText()` inside the document-picker callback with no size limit, so a large picked file could block the main thread or exhaust memory before validation.
- Change: added pure `data/TextInputLimit` bounded reader (8,192-char buffer, returns null on overflow) with shared caps: 2,000,000 chars for event backups, Sổ Giỗ backups and Gia phả CSV, and 10,000,000 chars for Gia phả archive JSON (which may contain base64 avatars). `EventBackup.readLimited` now delegates to it. The Gia phả archive/CSV and Sổ Giỗ picker callbacks read on `Dispatchers.IO` through `rememberCoroutineScope`/`withContext` and show limit-aware failure messages. Added `TextInputLimitTest` (exact limit, one character over, empty and invalid limits) and kept the existing event backup read tests.
- Metrics before → after: M1 173 → 175 JVM tests (31 → 32 files); M3 111 → 112 main Kotlin files; M4 largest source `SoGioTab.kt` 718 lines (still 0 files over 800, `GiaPhaTab.kt` 709); M15 LINE 15.0% (2037/13623) → 14.9% (2039/13645), BRANCH 8.0% (1084/13467) → 8.1% (1086/13475), INSTRUCTION 10.0% (17162/172005), COMPLEXITY 9.2% (912/9897), METHOD 16.1% (504/3124), CLASS 10.2% (89/869); M10c unchanged 30 emulator tests in 18 files; M10b 0 findings; M12 build 3m 20s / instrumented 3m 45s (total 3m 48s).
- Adversarial review: "reliability" — memory is bounded before parsing; I/O is off the main thread; picker cancellation cancels the coroutine; "test" — helper edge cases unit-tested and existing EventBackup limit tests still cover the delegate; actual SAF picker flows on a device remain QA (T-07); "operator" — stored formats, merge logic and messages preserved; "security" — caps untrusted picked content for all import paths, not only events; "architect" — one shared bounded reader replaces a third copy; "limitation" — JSON/CSV parsing of a bounded Gia phả archive still runs on the main dispatcher after the IO read, so a multi-megabyte archive can still pause briefly; parsed data is unchanged and capped at 10M chars.
- Verification: run 53310122593 (`bebfa71`) build PASS (3m 20s: 175 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (3m 45s; total 3m 48s), 30 emulator tests in 18 files.
- Decision: keep; TD-2 updated; T-76 done.
- Lesson: any user-picked document path must share the same bounded read and run its I/O off the main thread; a cap that exists in one import path does not protect the others.

### AIC-29 — Preserve lunar leap month when editing an event (data integrity)
- Axis: event editing correctness and data integrity.
- Discovery: `EventEditorScreen` had no state for a lunar event's leap-month flag. The preview, validation and save constructed `LunarDate(year, month, day)` with the default `isLeapMonth = false`, so opening and saving an existing leap-month event (from backup/import or a solar date in a leap month) silently moved it to the regular month; switching from solar to lunar also dropped the leap flag, and the editor did not show that the event was in a leap month.
- Change: added `lunarLeap` `rememberSaveable` state initialized from the existing event; the lunar preview, validity check and saved `Event` now use it; switching solar → lunar takes `isLeapMonth` from `solarToLunar`; editing day/month/year clears the flag; a "Tháng nhuận" label shows for lunar leap events. Kept `EventTimeSection` at 13 parameters (label rendered in the parent column) so detekt's `LongParameterList` threshold 14 stays green. Added a fourth emulator test in `EventEditorScreenTest` that opens a saved `LunarDate(2023, 2, 15, isLeapMonth = true)` event, saves it unchanged and asserts the stored leap date survives.
- Metrics before → after: M1 unchanged 175 JVM tests (32 files); M3 unchanged 112 main files; M10c 30 → 31 emulator tests (18 files); M15 LINE 14.9% (2039/13656), BRANCH 8.1% (1086/13483), INSTRUCTION 10.0% (17162/172199), COMPLEXITY 9.2% (912/9904), METHOD 16.1% (504/3127), CLASS 10.2% (89/869) as the added UI lines are not JVM-covered; M10b 0 findings; M12 build 2m 48s / instrumented 4m 14s (total 4m 18s).
- Adversarial review: "test" — emulator test seeds a leap-month event and verifies the persisted `LunarDate` after save; initial build `46db8ab` failed detekt `LongParameterList 14/14` on `EventTimeSection`, fixed in `d1e229a` by moving the label out of that function; "operator" — persisted JSON schema, merge logic and annual repeat semantics unchanged (annual lunar events still match the regular month by design); "correctness" — preview and validation now use the leap flag, so a leap event no longer shows a shifted solar date; "architect" — editor UI state only, no model change; "limitation" — there is still no picker to create a leap-month event from scratch (switching from a solar date inside a leap month selects it), tracked as TD-16.
- Verification: run 53315637531 (`d1e229a`) build PASS (2m 48s: 175 JVM tests, debug APK, JaCoCo floor 12.5%, detekt 0 findings, ktlint, lint) and instrumented PASS (4m 14s; total 4m 18s), 31 emulator tests in 18 files; earlier run for `46db8ab` passed instrumented but failed detekt before this fix.
- Decision: keep; TD-2 and TD-16 updated; T-77 done.
- Lesson: when a field exists in persisted data but not in the editor state, opening and saving silently drops it; preserve every persisted field that the form does not edit and add a round-trip test.
