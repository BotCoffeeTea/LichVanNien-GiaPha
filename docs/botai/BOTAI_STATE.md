# BOTAI State — Lịch Vạn Niên & Gia Phả Việt

- Repository: `BotCoffeeTea/LichVanNien-GiaPha`, branch `design/heritage-modern`
- Last verified code commit: `223dac7` (CI green: run 53085905110, unit tests + debug APK + Android lint). Earlier verified: `3a87e3c` (run 53025719902), `e78a3de` (run 53025149230), `5be5d8b` (run 53024508490).
- Execution mode: role-based single agent (see `AGENT_REGISTRY.json`); no parallel agents claimed.

## Current capability map
- Calendar/lunar core, events & exact reminders, wallpaper (4 templates + custom photo editor), settings,
  Vietnamese Heritage Modern theme and navigation shell.
- Văn Khấn suite (sớ khấn & A4 print, 88 cổ văn, phong tục/cách thờ/thọ mai/mẹo vặt) and Gia Tiên suite
  (sổ giỗ & lễ chạp, gia phả & vai vế, tranh phả đồ, hồ sơ thành viên) imported from Lịch Việt Offline
  (`com.lichviet.offline`), hosted lazily inside the Gia phả and Văn khấn tabs.

## Quality gates (this cycle)
- G1 Architecture — PASS with known hybrid styling (TD-1).
- G2 Functional correctness — PASS by build + unit tests only; annual lunar events now match the regular month in leap years (consistent with scheduling); on-device flows untested (T-07).
- G3 Security — PASS, FileProvider narrowed, print title escaped, notification permission checked at each notify call; residual notes in `SECURITY_REPORT.md`.
- G4 Performance — PASS by design change (lazy VM; export bitmaps capped to 12 MP / 12k side); no device measurements (`PERFORMANCE_REPORT.md`).
- G5 Reliability — daily lock-screen refresh now uses a midnight AlarmManager alarm that renders directly (goAsync) with WorkManager as backup and catch-up on app resume/boot; gi reminder reschedule + file-store read fixed; alarms still inexact when exact-alarm permission is denied.
- G6 Regression — existing unit suites plus new gi/lunar/CSV/bitmap-budget/print/wallpaper-lines/leap-event/daily-refresh-rules tests pass in CI.
- G7 CI/CD — unit tests, debug APK and Android lint (`:app:lintDebug`, text summary in log, report uploaded) succeeded on run 53085905110; lint remains at 25 version-notice warnings (TD-10).
- G8 Independent audit — limited: single-agent self-audit; no second agent exists in this environment.

## Next actions
1. Install APK from run 53085905110 on a Xiaomi/Redmi/POCO Android 13 device and run `docs/BACKLOG.md` QA list, including the midnight lock-screen refresh across two days.
2. Decide whether imported suites keep their gold/red look or are restyled to VHM.
3. Plan a dedicated dependency/compileSdk upgrade cycle (AGP, Kotlin, Compose BOM, targetSdk 36; TD-10) and add emulator-based UI smoke tests to CI.
