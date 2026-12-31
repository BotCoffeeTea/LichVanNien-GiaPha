# Architecture Decisions (BOTAI)

## ADR-001 — Keep imported Văn Khấn & Gia Tiên code in `com.lichviet.offline`
Status: accepted.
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
