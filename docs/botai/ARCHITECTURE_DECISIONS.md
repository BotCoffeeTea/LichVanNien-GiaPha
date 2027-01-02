# Architecture Decisions (BOTAI)

## ADR-001 — Keep imported Văn Khấn & Gia Tiên code in `com.lichviet.offline`
Status: superseded by ADR-008 (package consolidated into `com.lichvannien.giapha`; code and assets otherwise kept).
Context: the features were taken verbatim from `BotCoffeeTea/Debug-rea-lichviet` (`lichviet-kotlin`).
Decision: keep original packages/files so imports, assets (`vankhan.json`, `modern_prayers.json`,
`offline_guides.json`) and data models stay intact; only fix host-specific references
(`MainActivity`, `R`, reminder file read).
Consequence: two visual design systems coexist (VHM chrome vs imported gold/red screens).

## ADR-002 — Host imported suites inside existing tabs
Status: accepted.
Decision: `ui/upstream/UpstreamHosts.kt` wraps the suites in the existing Gia phả and Văn khấn tabs;
detail screens get dedicated routes in `Routes.kt` (`giatien/*`) so system back and bottom-bar hiding
use the app's NavHost. Old local `ui/family` and `ui/prayers` modules, repositories and tests were removed.
Calendar's daily prayer suggestion maps to the matching modern prayer id.

## ADR-003 — Create the imported view model lazily, scoped to the activity
Status: accepted.
Decision: `rememberLegacyViewModel()` resolves `AppViewModel` through the activity's
`ViewModelStoreOwner` only when a Văn Khấn / Gia Tiên route composes.
Reason: `AppViewModel.init` parses a 600 KB `vankhan.json`; doing it during app launch caused avoidable
start-up work for users who stay on the calendar.

## ADR-004 — Narrow FileProvider to the exports folder
Status: accepted.
Decision: `res/xml/file_paths.xml` exposes only `cache/exports/`; sharing is only used for PNG/HTML
exports created by `ExportUtils`. `GiReminderReceiver` stays non-exported.

## ADR-005 — Gi reminders read the JSON file store
Status: accepted.
Decision: `GiReminderReceiver` reads `lv_anniversary_book_v1.json` from `filesDir` first (falling back to
legacy SharedPreferences), matching where `AppViewModel` stores sổ giỗ. Changing reminder hour now
reschedules the repeating alarm immediately.

## ADR-006 — Wallpaper never paints the lock-screen clock
Status: accepted.
Decision: the custom/generated walls keep a reserved band for the system clock; QR/date lines, brand
rule and lotus ornament surround it. Layout per template is measured against each artwork.

## ADR-007 — Calendar shows each giỗ once, scoped to its date
Status: accepted.
Context: Sổ Giỗ entries and their host Sự kiện reminders (created from Sổ Giỗ or a member profile) are
two records of the same giỗ; listing both repeated the giỗ and labelled the reminder "Sự kiện".
Decision: memorial events (`EventKind.MEMORIAL`) are listed as "Ngày giỗ"; a Sổ Giỗ entry is hidden
from "Lễ & Giỗ trong tháng" and "Sắp tới" only when an enabled reminder falls on that same date, matched
by the stable reminder id (`GiReminderEventBuilder.bookReminderEventId`) or by the shared
`GiTitle.key` name; the book row returns when the reminder is disabled or falls on another date.
Re-creating a Sổ Giỗ reminder keeps the lead days already set on the event.
Consequence: moving a giỗ date in Sổ Giỗ leaves the old reminder at its old date until "Tạo nhắc" is
pressed again; both are shown meanwhile instead of hiding the new date.

## ADR-008 — Single package root `com.lichvannien.giapha` on Main
Status: accepted.
Context: `design/heritage-modern` kept the imported Văn Khấn & Gia Tiên suites in `com.lichviet.offline`,
so after merging to `Main` the app had two package roots even though the application id is
`com.lichvannien.giapha`.
Decision: `Main` uses only `com.lichvannien.giapha`; the imported files were moved into
`com.lichvannien.giapha` subpackages (`AppViewModel`, `data`, `reminder`, `ui/giatien`, `ui/vankhan`,
`ui/ProfileScreen.kt`, `ui/Theme.kt`, `util`), with tests under the matching `app/src/test` and
`app/src/androidTest` paths and the manifest receiver names updated. Storage formats and preference
files (`events.json`, `lv_anniversary_book_v1.json`, `lv_family_genealogy_v1.json`,
`lichviet_offline_prefs`) were left unchanged so existing user data stays readable. Every future
feature branch must use `com.lichvannien.giapha` for all code before it is pushed/merged to `Main`.
Consequence: no `com.lichviet.offline` imports remain on `Main`; historical log entries and the
upstream credit in `vankhan.json` still mention the original source.

## ADR-009 — One shared data resolver and model for all calendar widgets
Status: accepted.
Context: the existing 4×2 widget read `events.json` itself and computed a single nearest line; the
widget design specification adds 2×2, 4×2 B and 4×4 variants that must show the same calendar, event
and Sổ Giỗ data without inventing another lunar or recurrence engine.
Decision: `core/widget/WidgetDataResolver` builds one immutable `WidgetUiModel` from
`DayInfoProvider`, `EventSchedule` and `MonthObservancesBuilder`, merging holidays, enabled app events
and Sổ Giỗ anniversaries (deduplicated by the shared giỗ rules) sorted by next occurrence and capped
at three items. `widget/WidgetDataProvider` loads events through `EventRepository.readStored` and
Sổ Giỗ through `GioBookRepository.read`; four RemoteViews providers (`CompactWidgetProvider`,
`LunarWidgetProvider` A, `MonthWidgetProvider` B, `FullWidgetProvider`) render the same model and
share one midnight scheduler and unique per-instance PendingIntents. 4×2 A/B calendar cells show the
lunar day when the widget has enough height and fall back to solar day only when resized smaller;
4×4 always shows both. Widget white/cream/red/navy colours live in `values/colors.xml` with
`values-night` dark tokens. The clock text is refreshed every minute from system local time through
pure `WidgetClockSchedule` (next minute + 500 ms, 24-hour `HH:mm`), `widget/WidgetClockTicker`
(one inexact non-wakeup `setWindow` RTC alarm, cancelled when no widget remains) and
`WidgetUpdateManager.updateClock` (partial RemoteViews update of only `R.id.widget_clock`, no event
or Sổ Giỗ read), alongside the midnight/30-minute refresh of the full model.
Consequence: event/Sổ Giỗ edits update every widget through `LunarWidgetProvider.updateAll`, and
the widget layer contains no lunar arithmetic, recurrence logic or direct JSON parsing.

