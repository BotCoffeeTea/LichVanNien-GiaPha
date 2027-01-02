# Performance Report (BOTAI audit)

## Change measured by reasoning (no device profiler available)
- Imported `AppViewModel` parses `vankhan.json` (~600 KB, 88 items), `modern_prayers.json` and
  `offline_guides.json`, plus reads family/anniversary files in `init`. It used to be constructed at
  app launch in `AppNavHost`.
- Fix: `rememberLegacyViewModel()` resolves the view model through the activity `ViewModelStoreOwner`
  lazily from the Văn Khấn / Gia Tiên routes, so calendar/events/settings/wallpaper start-up avoids the
  asset parsing. Instance is still shared/persisted across those screens.
- FileProvider cache scope reduced (no performance effect, smaller exposure).

## Cycle 2: export bitmap budget
- `TranhPhaDo.buildTreeBitmap` sized its bitmap from family size (`maxGen * 300` by `maxRows * 190`), and
  `ModernPrayerScreen.buildPrayerCardBitmap` from prayer length (1080 × text height). Very large trees or
  long prayers could allocate tens of MB of ARGB_8888 and fail with OutOfMemory.
- Fix: `util.BitmapBudget.fitScale(width, height)` caps output at 12,000,000 pixels and 12,000 px on the
  long side; both renderers keep drawing in logical units after `canvas.scale(...)`. Normal trees and
  prayer cards keep their previous full resolution.

## Cycle 3: shared widget data pass
- All four widget variants render one immutable `WidgetUiModel` loaded once per update batch
  (`WidgetUpdateManager.updateAll` / `updateIds`), instead of each widget instance or provider reading
  local files and computing holidays separately. `updateAll` first collects widget ids for every variant
  and returns without reading events/Sổ Giỗ/model when no widget is placed, so app start and event/Sổ Giỗ
  edits do not parse widget data for users without widgets (AIC-24). `EventRepository.readStored` and
  `GioBookRepository.read` share the repository-owned local files; the resolver uses the existing
  `DayInfoProvider`, `EventSchedule` and `MonthObservancesBuilder` with no second lunar/conversion engine.
- RemoteViews layouts use shape drawables and text only (no bitmaps or large backgrounds); the month
  grid is 42 text cells with `values-night` colour resources for system dark mode.
- Refresh policy avoids exact alarms: `updatePeriodMillis` (30 minutes) and system triggers refresh
  the full model, a single inexact midnight `setAndAllowWhileIdle` alarm (shared across widget types)
  refreshes the date, and boot/time/timezone/date/package broadcasts plus app event/Sổ Giỗ edits
  update immediately. For the clock, every widget layout uses the framework `TextClock` (`HH:mm` in
  both 12/24-hour modes), which keeps its own minute ticker in the launcher process only while the
  widget is visible, updates immediately when visible and follows system time/timezone changes; the
  app schedules no clock alarm, wakes no process and sends no partial RemoteViews update per minute.

## Cycle 4: bounded, off-main-thread imports
- Event backup import was already capped at 2,000,000 characters and read on `Dispatchers.IO`, but
  Gia phả archive JSON, Gia phả CSV and Sổ Giỗ JSON pickers still used unbounded `readText()` in the
  main-thread document callback.
- Fix: shared pure `TextInputLimit.readLimited` caps the picked document as it streams (2,000,000
  chars for events, Sổ Giỗ and CSV; 10,000,000 chars for Gia phả archive JSON with base64 avatars)
  and `GiaPhaTab`/`SoGioTab` perform the read on `Dispatchers.IO` through `rememberCoroutineScope`, so
  picking a huge file cannot block the UI thread or allocate unbounded memory before validation.
  JSON/CSV parsing of the bounded text still runs on the main dispatcher after the read (TD-15).

## Already in place
- Calendar month grid, prayer library, family screens and wallpaper template previews compute content
  inside `remember` keyed on inputs.
- Wallpaper previews for the template chooser render at 270×600 instead of 1080×2400.
- Wallpaper raster is decoded once per render and recycled.

## Limitations
- No Macrobenchmark/startup timing or on-device frame metrics were captured (no device/emulator in this
  environment). Numbers must be measured on a Xiaomi/Redmi/POCO Android 13 device before claiming gains.
