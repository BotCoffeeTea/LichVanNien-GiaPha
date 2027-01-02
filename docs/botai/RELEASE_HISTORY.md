# Release History (branch `design/heritage-modern`)

All entries are debug builds validated by GitHub Actions (`Android build`: unit tests + assembleDebug)
and uploaded as artifact `lich-van-nien-debug-apk`. No production release has been made.

| Milestone | Commit | Notes |
|---|---|---|
| VHM design system + mockups | `a3e16b9` | 26 mockups, showcase, brand assets, docs |
| Applied VHM UI + new screens | `92227ed` etc. | All tabs and settings screens rebuilt |
| Wallpaper redesign + sharpen | `6f7c250`..`ae51e2a` | 4 measured templates, EDSR-sharpened Giấy dó art |
| Custom photo lock screen editor | `0515a32` | 18 independent lines, per-line switch/color/size, layout saved |
| Imported Văn Khấn & Gia Tiên | `39435d6` | Replaced old prayer/family features; APK run #102 |
| BOTAI hardening cycle | `08afcbc` | Reminder reschedule, notification behavior, lazy VM, FileProvider, tests |
| BOTAI cycle 2 — export robustness | `fc84b14`, `b5231bf` | Bitmap pixel budget, print WebView lifetime, title escaping, new JVM tests |
| BOTAI cycle 3 — lint gate, notification permission fix, wallpaper tests | `ab98d7d`, `da3c682`, `2444aa9` | Android lint runs in CI; POST_NOTIFICATIONS guarded at call sites; wallpaper line tests |
| BOTAI cycle 4 — lint triage, leap-year events, event editor copy | `235070d`, `5be5d8b`, `e78a3de`, `3a87e3c` | Lint summary in log; actionable warnings fixed; annual lunar events match regular month only; QA note removed |
| Daily lock-screen refresh fix | `223dac7` | Midnight AlarmManager alarm with direct render, shared daily updater, resume/boot catch-up, refresh rules tests |
| Lock-screen calendar bar (from Lich Việt Offline) | `d24cdbc`, `4fc10fb` | Ongoing silent public notification with lunar/solar bar and countdown; shared midnight alarm; refresh on boot/unlock/edits |
| Lock-screen hardening | `8fb6362`, `470800b` | Unlock receiver lives for the activity lifetime; permission-grant refresh; Mùng 1/Rằm countdown fallback |
| Day-rollover UI fixes | `ee2987e`, `84e578a` | `rememberToday` refresh on calendar/events, wallpaper preview by date, Chủ Nhật capitalization |
| Event edge cases and settings copy | `da80897`, `28c0721` | occursOn aligned with clamped 29/2 and lunar day-30 fallback; accurate storage/backup text |
| Event JSON backup and restore | `57cd4cd` | Export/import from Settings and Events with validation, confirmation and id merge |
| Home-screen lunar widget 4×2 | `ebc74aa` | RemoteViews widget with solar/lunar date, Can Chi and nearest holiday/event; automatic refresh |
| Lock-screen bar content options | `c9d5d9a` | Switches for lunar line, countdown and leap marker with in-app preview; saved and applied to notifications |
| Events month filter | `b666c19` | Month filter row with picker and clear action, empty-state month message, pure filter helpers |
| Wallpaper aspect ratio selector | `7f5aac0` | 9:20 default plus 9:16, 19.5:9 and 20:9 frames for preview, gallery save and lock-screen set; uniform artwork scaling, landscape backdrop with bordered card, persisted choice |
| Monthly holidays, events and giỗ list | `41892a7` | Month screen from the calendar with grouped day cards, lunar/Can Chi lines, type labels and reminder times, summary counts, month navigation, temple empty state and day-detail tap |
| Gia phả member filters | `4c8b0d4` | Multi-generation I–XII chips, birth-year range, combined search/kind/branch filters, matched count and clear-all |
| Sổ Giỗ anniversaries in calendar Sắp tới | `f1068c1` | Upcoming lunar anniversaries merged with events and holidays, sorted by date with Ngày giỗ label and day-detail tap |
| Giỗ reminder from member profile | `7066ba1` | Creates or updates annual lunar Sự kiện from a deceased member's lunar giỗ with real reminder scheduling and existing-event report |
| Wallpaper PNG sharing | `8272c1b` | Shares the current preview image through the Android share sheet with FileProvider and clear no-receiver message |
| Diacritic-insensitive Vietnamese search | `cd2a792`, `52eed5d` | Gia phả member search and Văn khấn searches ignore accents, đ/Đ and case while preserving data and counts |
| Sổ Giỗ anniversaries in 4×2 widget | `9075993` | Nearest Sổ Giỗ giỗ shown with days remaining alongside events and holidays; refreshes on Sổ Giỗ edits |
| Birthday reminder from member profile | `4791af4` | Creates or updates annual solar Sinh nhật Sự kiện from a living member's birth day/month with default 08:00 and existing-event report |
| Diacritic-insensitive search for Events and Sổ Giỗ | `bdbd93b` | Name/note search combined with existing filters, matched counts and clear-keyword actions |
| Share monthly Lễ & Giỗ list as text | `68887bc` | "Chia sẻ danh sách" builds plain text for the viewed month (summary, days, items, reminders) and opens Android text share sheet offline with clear no-receiver message |
| Reminder lead choice for giỗ reminders | `2be0d96` | "Tạo nhắc giỗ" dialog offers đúng ngày / trước 1 / 3 / 7 ngày; chosen lead saved on created or updated event and used for the real reminder |
| Prayer favorites | `8d51956` | Star toggle per prayer in both Văn khấn lists, persisted locally, with a "Yêu thích" filter chip combined with search and category filters |
| Giỗ reminder from a Sổ Giỗ entry | `7bcabf5` | "Tạo nhắc" on each giỗ card creates or updates the annual lunar "Giỗ <tên>" Sự kiện from the entry's day/month and Sổ Giỗ reminder hour (đúng ngày), schedules the real reminder, refreshes lock-screen bar and widget, reports created vs existing without duplicates, Sổ Giỗ untouched |
| Calendar giỗ labels and de-duplication | `6c63450` | Memorial events listed as "Ngày giỗ" and counted as giỗ; a Sổ Giỗ giỗ is hidden from "Lễ & Giỗ trong tháng" and "Sắp tới" once its reminder event exists (by stable id) and returns when disabled |
| Giỗ name matching and reminder lead | `25a6f99` | Shared `GiTitle` key hides a book giỗ also covered by a same-name memorial reminder on that date; re-creating a Sổ Giỗ reminder keeps its existing lead days |
| Giỗ de-duplication scoped to the date | `0baf125` | A book giỗ is hidden only when its reminder actually falls on that date, so an edited Sổ Giỗ day/month is not hidden behind a stale reminder |
| Autonomous improvement cycles AIC-1…AIC-4 | `3b760af`, `943465d`, `dc9ef57`, `8938704` | README accuracy, shared Sổ Giỗ reader on the lock-screen bar, 2,000,000-character backup import cap with tests, TalkBack labels on the legacy back button and prayer star |
| Tooling and platform cycles AIC-5…AIC-7 | `4832c09`, `e8b8cee`, `fc40cd1`, `1353bfc` | JaCoCo coverage report and detekt gate (0 findings at ratcheted thresholds), 2 Compose instrumentation tests on an API 30 emulator in CI, upgrade to AGP 8.9.1 / Kotlin 2.1.20 / Gradle 8.11.1 / Compose BOM 2025.05.00 / compileSdk+targetSdk 36 (TD-10 closed) |
| Quality guardrail cycles AIC-8…AIC-9 | `0b7370e`, `cdc6b49`, `7ae99eb` | 9 tests for ModernPrayerRenderer raise LINE coverage 11.3% → 13.0%, compiler warnings cleared, CI coverage floor at 11.0% LINE, Dependabot for Gradle and GitHub Actions |
| Flow test and Actions update cycles AIC-10…AIC-11 | `b166e33`, `04e72fc` | VanKhanFavoritesTest drives the favorites star and chip on the API 30 emulator; GitHub Actions moved to Node 24 majors (checkout v7, setup-java v6, upload-artifact v7, setup-gradle v6) |
| Build, style and quality cycles AIC-12…AIC-15 | `b783ca2`, `9eae953`, `76002fb`, `d2ff9f8`, `be88450` | Gradle wrapper 8.11.1 → 8.14.3 with AGP 8.9.1 unchanged; ktlint 15.0.1 formatter with a curated CI gate (no wildcard imports, no trailing spaces); ClassicalPrayerFillTest covers profile fill/restore on the emulator; ModernPrayerRenderer.render split into mainPrayerText and familyOccasionText helpers with templates unchanged |
| Merge design branch and single package root | `61619be`, `b911785` | Merged `design/heritage-modern` into `Main` (conflict in `WallpaperRenderer.kt` resolved with the design-branch renderer); moved all imported Văn Khấn / Gia Tiên code, tests and manifest receivers from `com.lichviet.offline` to `com.lichvannien.giapha` (ADR-008), keeping storage file and preference names unchanged |
| Correctness and reliability cycles AIC-17…AIC-19 | `266f973`, `5e315be`, `be60ed1` | Kinship terms fixed for spouse/in-law/child-in-law/seniority and moved to tested `KinshipCalculator`; giỗ reminder planner shows the Cáo Giỗ notice on the day before with one stable notification per giỗ and coverage floor raised to 12.5% LINE; giỗ countdowns use calendar days across DST (161 JVM tests) |
| Giỗ alarm reliability cycle AIC-20 | `4eb66e8` | Giỗ wake-up alarm switched from repeating 24h to one-shot exact (when permitted) or inexact alarms, rescheduled after each fire and on boot/time/timezone/date/package changes; local hour preserved across DST; `GiReminderSchedule` tests (165 JVM tests) |
| Compose screens and complexity cycle AIC-21 | `ad7b9b5`, `b5cae3d`, `e998c5f` | 8 new emulator tests (event detail, holiday dialog, monthly observances, day detail, tree bitmap) raise instrumentation to 13 tests in 9 files; MemberFormScreen save/copy, GiaPhaTab dialogs and buildTreeBitmap split into helpers; detekt thresholds lowered to Cyclomatic 95 / LongMethod 500 |
| Settings, wallpaper and forms cycle AIC-22 | `63c73a5`, `1e77d9a` | 12 new emulator tests (settings ×4, wallpaper preview/photo editor ×3, event editor ×3, member form ×2) raise instrumentation to 25 tests in 16 files; EventEditorScreen, MemberDetailScreen, SoGioTab, PhotoEditor, GiaPhaTab filters and MemberFormScreen form sections extracted into composables with all sources under 800 lines |
| Shared-data widget suite AIC-23 | `c699c8a`, `8b7992f`, `4aca3e6`, `9729c5e` | Four RemoteViews widgets per `docs/WIDGET_DESIGN_SPEC.md` (2×2, 4×2 A, 4×2 B, 4×4) share one `WidgetDataResolver`/`WidgetUiModel` over holidays, events and Sổ Giỗ with giỗ de-duplication and three-item cap; unique per-instance day/month/event deep links, adaptive lunar calendar cells, system dark colours, inexact midnight refresh and 30-minute `updatePeriodMillis`; 171 JVM tests and 28 emulator tests in 17 files; CI run 53279920042 green |
| Widget hardening cycle AIC-24 | `5d99af9`, `a017b1e` | `WidgetUpdateManager.updateAll` skips events/Sổ Giỗ/model loading when no widget instance exists and avoids duplicate midnight scheduling; `WidgetRenderingTest` applies all RemoteViews actions on the API 30 emulator (dynamic colours, backgrounds, Spannable cells, visibility, PendingIntent clicks), raising instrumentation to 30 tests in 18 files; CI run 53291325517 green |
| Widget clock cycle AIC-25 | `d89d09d` | All four widgets refresh their clock every minute from the system's local time with `WidgetClockSchedule` (next-minute +500 ms, 24-hour `HH:mm`), an inexact non-wakeup per-minute `setWindow` alarm and a partial RemoteViews update of only the clock view (no data reload, no exact alarm); ticker cancels when no widget remains and handles manual time/timezone changes; 2 new JVM tests (173 in 32 files), `docs/WIDGET_DESIGN_SPEC.md` committed; CI run 53294350625 green |

Previous verified APK artifacts are kept on the corresponding Actions runs (90-day retention).
Latest verified run is 53294350625 for `d89d09d` on `Main` (recorded in `TEST_REPORT.md`).
