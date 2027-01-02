# Security Report (BOTAI audit)

Scope: app module `com.lichvannien.giapha` (including the imported Văn Khấn / Gia Tiên suites, now under the same package root).

## Findings verified in code
- No network permission, no accounts, no secrets in repository. All data stays on device.
- `FileProvider` authority `${applicationId}.fileprovider` is not exported and (after this cycle) only
  exposes `cache/exports/`; sharing uses read-grant flags.
- `GiReminderReceiver` is `exported="false"`. Both boot receivers are exported for the protected
  `BOOT_COMPLETED` broadcast only; they perform no privileged action from intent data. `WallpaperDayReceiver`
  is `exported="false"` and ignores intents with any other action; the exact midnight alarm is guarded by
  `canScheduleExactAlarms()` with an inexact while-idle fallback.
- The four widget receivers (`CompactWidgetProvider`, `LunarWidgetProvider`, `MonthWidgetProvider`,
  `FullWidgetProvider`) are exported as the App Widget framework requires; they only handle
  `APPWIDGET_UPDATE` and protected boot/time/date/package broadcasts, ignore intent extras, and render
  local read-only calendar, event and Sổ Giỗ data through RemoteViews without executing intent data.
  Widget taps carry fixed navigation extras (`openCalendar`, `openDate`, `openMonth`, `eventId`) that
  `MainActivity` validates with `LocalDate`/`YearMonth` parsing and consumes immediately. The clock is
  a framework `TextClock` rendered by the launcher from local system time; the app exposes no tick
  action or clock alarm.
- Print export loads local HTML in a `WebView` with `javaScriptEnabled = false`; the document title is
  HTML-escaped and the view reference is dropped once the print adapter is created.
- Notification calls check `POST_NOTIFICATIONS` (and notification-enabled state) directly before
  notifying; Android lint's `MissingPermission` gate now enforces this in CI. The lock-screen calendar
  notification is a public-visibility ongoing bar with only today's calendar and next event/giỗ/holiday
  title, shown on the lock screen by explicit user switch; the `ACTION_USER_PRESENT` receiver is registered
  with `RECEIVER_NOT_EXPORTED`.
- Reminder/file data is written through temp-file rename inside `filesDir`/`noBackupFilesDir`.
- User-picked import documents are read through the shared bounded reader: event backups, Sổ Giỗ
  backups and Gia phả CSV stop at 2,000,000 characters, Gia phả archive JSON at 10,000,000 characters;
  all are read on `Dispatchers.IO`, and oversized or unreadable files produce a clear message without
  changing stored data.
- Notification and widget tap extras (`eventId`, `openWallpaper`, `openFamily`, `openCalendar`,
  `openDate`, `openMonth`) are consumed from the intent so stale extras cannot retrigger navigation.

## Residual risks
- Local JSON data (sổ giỗ, gia phả, ảnh đính kèm base64) is unencrypted and `allowBackup` is true.
- Imported `MemberDetail`/`GiaPhaViews` start external `tel:`, `https://zalo.me`, and user-entered social
  URLs via `Intent`; values come from local user input only.
- Static analysis: Android lint runs in CI on the debug variant and blocks on errors; warnings are triaged
  and the remaining ones are dependency/targetSdk version notices (TD-10). detekt and ktlint
  (`:app:detekt`, `:app:ktlintCheck` with curated rules) also run in CI and block on findings.

Verdict: no blocking security issue found in the audited changes.
