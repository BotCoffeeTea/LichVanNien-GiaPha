# Test Report

## Verified in CI (GitHub Actions run 53018810336, commit 08afcbc)
- `:app:testDebugUnitTest` and `:app:assembleDebug` — PASS (1m 47s job, APK uploaded).
- Previous verified code commit: 39435d6 (run 53017152706) — PASS after the Văn Khấn/Gia Tiên import.

## JVM unit tests currently in `app/src/test`
- `core/calendar`: `LunarCalendarTest`, `HolidayCatalogTest`, `CalendarFormatTest`, `PrayerSuggestionTest`.
- `core/events`: `EventScheduleTest` (recurrence, leap/lunar rollover, reminder instants).
- `core/family`: removed with the old Gia Phả feature.
- New for the imported suites: `com.lichviet.offline.GiaPhaHelpersTest` (days-in-month, age text, gi
  milestones, honorific names, member ordering, sample tree, anniversary sanitizing, next gi occurrence)
  and `com.lichviet.offline.LichVietLunarCalendarTest` (Tết 2024 round trip, full-moon round trip,
  invalid lunar day rejection).

## Not covered (evidence-based limitations)
- No Android instrumentation/UI tests; screen behavior, insets, permission dialogs and file pickers were
  not executed here.
- No device measurements for startup time, memory or reminder delivery timing.
- `ExportUtils` printing/sharing, SAF import/export and Tranh Phả Đồ bitmap rendering only compile-checked.

## Next verification step
Install the APK from run 53018810336 on a real Android 13 device and follow `docs/BACKLOG.md`.
