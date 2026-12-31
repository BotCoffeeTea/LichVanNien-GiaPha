# Performance Report (BOTAI audit)

## Change measured by reasoning (no device profiler available)
- Imported `AppViewModel` parses `vankhan.json` (~600 KB, 88 items), `modern_prayers.json` and
  `offline_guides.json`, plus reads family/anniversary files in `init`. It used to be constructed at
  app launch in `AppNavHost`.
- Fix: `rememberLegacyViewModel()` resolves the view model through the activity `ViewModelStoreOwner`
  lazily from the Văn Khấn / Gia Tiên routes, so calendar/events/settings/wallpaper start-up avoids the
  asset parsing. Instance is still shared/persisted across those screens.
- FileProvider cache scope reduced (no performance effect, smaller exposure).

## Already in place
- Calendar month grid, prayer library, family screens and wallpaper template previews compute content
  inside `remember` keyed on inputs.
- Wallpaper previews for the template chooser render at 270×600 instead of 1080×2400.
- Wallpaper raster is decoded once per render and recycled.

## Limitations
- No Macrobenchmark/startup timing or on-device frame metrics were captured (no device/emulator in this
  environment). Numbers must be measured on a Xiaomi/Redmi/POCO Android 13 device before claiming gains.
