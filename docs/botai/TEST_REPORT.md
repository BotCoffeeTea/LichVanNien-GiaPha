# Test Report

## Verified in CI
- Run 53022220931, commit `2444aa9` — `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:lintDebug` PASS (2m 26s job, APK and lint report uploaded).
- Run 53021752232, commit `ab98d7d` — lint gate added; failed with one `MissingPermission` error in `NotificationChannels`, fixed in `da3c682`/`2444aa9`.
- Run 53020585148, commit `b5231bf` — PASS (1m 35s job).
- Run 53020351020, commit `fc84b14` — PASS (1m 47s job).
- Run 53018810336, commit `08afcbc` — PASS (1m 47s job).
- Previous verified code commit: 39435d6 (run 53017152706) — PASS after the Văn Khấn/Gia Tiên import.

## JVM unit tests currently in `app/src/test`
- `core/calendar`: `LunarCalendarTest`, `HolidayCatalogTest`, `CalendarFormatTest`, `PrayerSuggestionTest`.
- `core/events`: `EventScheduleTest` (recurrence, leap/lunar rollover, reminder instants).
- `core/family`: removed with the old Gia Phả feature.
- Imported suites: `com.lichviet.offline.GiaPhaHelpersTest` (days-in-month, age text, gi milestones,
  honorific names, member ordering, sample tree, anniversary sanitizing, next gi occurrence, CSV round
  trip with quotes/newlines/separators/BOM) and `com.lichviet.offline.LichVietLunarCalendarTest`
  (Tết 2024 round trip, full-moon round trip, invalid lunar day rejection).
- Export/rendering helpers: `BitmapBudgetTest` (small bitmaps unchanged, large bitmaps scaled to budget,
  long-side cap, invalid sizes), `ui.vankhan.VankhanTextTest` (`escapeHtml`, `fillClassical`),
  `util.ExportUtilsTest` (print HTML title escaping), and `wallpaper.WallpaperLinesTest` (custom line
  texts for solar/lunar dates, leap month, hours, three events, Tết countdown and line clamping).

## Static analysis
- GitHub Actions runs `:app:lintDebug`; errors fail the build and the report (`lint-results-debug.*`) is
  uploaded as artifact `android-lint-report`. Warnings are not yet triaged (TD-9).

## Not covered (evidence-based limitations)
- No Android instrumentation/UI tests; screen behavior, insets, permission dialogs and file pickers were
  not executed here.
- No device measurements for startup time, memory or reminder delivery timing.
- `ExportUtils` printing/sharing (WebView/PrintManager interaction), SAF import/export and Tranh Phả Đồ
  bitmap rendering are compile-checked and partly unit-tested, not exercised on a device.

## Next verification step
Install the APK from run 53022220931 on a real Android 13 device and follow `docs/BACKLOG.md`.
