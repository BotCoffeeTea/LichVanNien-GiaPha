# BOTAI State — Lịch Vạn Niên & Gia Phả Việt

- Repository: `BotCoffeeTea/LichVanNien-GiaPha`, branch `design/heritage-modern`
- Last verified code commit: `52eed5d` (CI green: run 53140836304, unit tests + debug APK + Android lint); includes `cd2a792` whose first run 53140015574 failed two VietnameseSearchTest assertions and was fixed in `ff533c2`/`52eed5d`. Earlier verified: `8272c1b` (run 53138196772), `7066ba1` (run 53136046486), `f1068c1` (run 53131890407). Docs commit `0f89e58` hit a transient Maven Central HTTP 429 before compiling (run 53136692012); documented and subsequent docs run `72f1327` passed (run 53137215186).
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
  with day/month Can Chi and the nearest upcoming holiday or event, refreshed at the midnight alarm, on
  boot/time/timezone/date changes, package replace, app start and event edits.
- Văn Khấn suite (sớ khấn & A4 print, 88 cổ văn, phong tục/cách thờ/thọ mai/mẹo vặt) and Gia Tiên suite
  (sổ giỗ & lễ chạp, gia phả & vai vế, tranh phả đồ, hồ sơ thành viên) imported from Lịch Việt Offline
  (`com.lichviet.offline`), hosted lazily inside the Gia phả and Văn khấn tabs; member filtering now
  supports multi-generation I–XII, birth-year range, combined search/living/deceased/branch filters,
  matched count and clear-all, and deceased member profiles can create/update an annual lunar host
  giỗ reminder event with real alarm scheduling. The wallpaper screen also shares the current image
  (current template and aspect ratio) as PNG through the Android share sheet. Search in Gia phả
  members and both Văn khấn lists is diacritic- and case-insensitive.

## Quality gates (this cycle)
- G1 Architecture — PASS with known hybrid styling (TD-1).
- G2 Functional correctness — PASS by build + unit tests only; annual lunar events match the regular month in leap years; annual 29/2 and lunar day-30 events are marked in the calendar on the same clamped/fallback date used by scheduling and reminders; date-dependent screens refresh their "today" on resume; on-device flows untested (T-07).
- G3 Security — PASS, FileProvider narrowed, print title escaped, notification permission checked at each notify call; residual notes in `SECURITY_REPORT.md`.
- G4 Performance — PASS by design change (lazy VM; export bitmaps capped to 12 MP / 12k side); no device measurements (`PERFORMANCE_REPORT.md`).
- G5 Reliability — daily lock-screen refresh uses a midnight AlarmManager alarm that renders the new wallpaper directly (goAsync) and updates the lock-screen calendar notification, with WorkManager as backup and catch-up on app start/resume, boot, time changes and unlock (receiver registered for the activity lifetime, like upstream); the bar counts down to the nearest event/giỗ/holiday or Mùng 1/Rằm; gi reminder reschedule + file-store read fixed; alarms inexact when exact-alarm permission is denied.
- G6 Regression — existing unit suites plus new gi/lunar/CSV/bitmap-budget/print/wallpaper-lines/leap-event/daily-refresh-rules/lockscreen-text tests pass in CI.
- G7 CI/CD — unit tests, debug APK and Android lint (`:app:lintDebug`, text summary in log, report uploaded) succeeded on run 53140836304; lint remains at version-notice warnings only (TD-10).
- G8 Independent audit — limited: single-agent self-audit; no second agent exists in this environment.

## Next actions
1. Install APK from run 53140836304 on a Xiaomi/Redmi/POCO Android 13 device and run `docs/BACKLOG.md` QA list, including diacritic-insensitive search in Gia phả and Văn khấn, sharing the wallpaper PNG and its no-receiver message, creating/updating a giỗ reminder from a deceased member profile, Sổ Giỗ anniversaries in "Sắp tới", the Gia phả generation/birth-year filters, the monthly holidays/events/giỗ list, the wallpaper aspect selector, the event month filter, lock-screen bar options and preview, the midnight refresh across two days, event backup/restore and the home-screen widget.
2. Decide whether imported suites keep their gold/red look or are restyled to VHM.
3. Plan a dedicated dependency/compileSdk upgrade cycle (AGP, Kotlin, Compose BOM, targetSdk 36; TD-10) and add emulator-based UI smoke tests to CI.
