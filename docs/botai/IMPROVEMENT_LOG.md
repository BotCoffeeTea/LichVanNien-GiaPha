# Improvement Log

| # | Date | Change | Evidence |
|---|---|---|---|
| 1 | 2026-12-31 | Vietnamese Heritage Modern design system, 26 mockups, previews, brand assets on `design/heritage-modern` | CI green runs listed in `RELEASE_HISTORY.md` |
| 2 | 2026-12-31 | Applied VHM theme/components and rebuilt every screen; added A02, A04, B01, C02, E02, E04, F02, F03 screens | CI green |
| 3 | 2026-12-31 | Wallpaper: 4 templates, per-template measured layout, EDSR-sharpened Giấy dó raster, brand rule/ornament, weekday plaque, event icons, Tết banner | CI green; previews in `design/previews/` |
| 4 | 2026-12-31 | Custom photo lock screen: per-line drag, on/off switches, colour swatches, size slider, saved layout | CI green; APK run #100 |
| 5 | 2026-12-31 | Imported Văn Khấn (sớ khấn, 88 cổ văn, phong tục) and Gia Tiên (sổ giỗ, gia phả, tranh phả đồ) from Lịch Việt Offline; replaced old modules | CI green (run for `39435d6`) |
| 6 | 2026-12-31 | BOTAI cycle: gi reminder reschedule fix, branded/open-tab notification, lazy imported view model, FileProvider narrowed, upstream HomeScreen removed, new JVM tests | CI run for `08afcbc` (see `TEST_REPORT.md`) |
| 7 | 2026-12-31 | BOTAI cycle 2a: export bitmaps (Tranh Phả Đồ, prayer card) capped to a 12 MP / 12k-side budget via `BitmapBudget`; new tests for budget, CSV round trip, văn khấn text helpers | CI green run 53020351020 (`fc84b14`) |
| 8 | 2026-12-31 | BOTAI cycle 2b: print WebView kept strongly referenced until the print adapter is created, duplicate `onPageFinished` guarded, print document title escaped; test for print HTML | CI green run 53020585148 (`b5231bf`) |
| 9 | 2026-12-31 | BOTAI cycle 3a: Android lint gate added to CI with report artifact; first run found `MissingPermission` on notification calls and the explicit POST_NOTIFICATIONS guard was added at both call sites | Failed run 53021752232 (`ab98d7d`) exposed the error; green run 53022220931 (`2444aa9`) |
| 10 | 2026-12-31 | BOTAI cycle 3b: JVM tests for custom wallpaper line texts (solar/lunar, leap month, hours, three event rows, Tết countdown) and line clamping | CI green run 53022220931 (`2444aa9`) |
| 11 | 2026-12-31 | BOTAI cycle 4a: lint report summary printed in CI log; all actionable lint warnings fixed (Application instead of Context in ViewModels, Modifier parameter order, redundant SDK checks, unused bitmap removed, adaptive icon moved to `mipmap-anydpi` with monochrome layer, androidsvg moved to version catalog, `mutableFloatStateOf`) → 35 to 25 warnings, remaining are version notices | CI green run 53024508490 (`5be5d8b`) |
| 12 | 2026-12-31 | BOTAI cycle 4b: annual lunar events no longer matched in the leap month as well as the regular month; tests for annual and one-time leap events | CI green run 53025149230 (`e78a3de`) |
| 13 | 2026-12-31 | BOTAI cycle 4c: removed the leftover QA note ("Vùng nút lưu nằm trên bàn phím…") from the event editor bottom bar | CI green run 53025719902 (`3a87e3c`) |
| 14 | 2026-12-31 | Daily lock-screen refresh fix: `ACTION_DATE_CHANGED` manifest receiver is not delivered on Android 8+, so a missed periodic WorkManager run left yesterday's date. Added midnight AlarmManager alarm (`WallpaperDayReceiver`, direct refresh via goAsync), shared `DailyWallpaperUpdater`, catch-up on app resume/boot, alarm cancel on disable, and `WallpaperRefreshRulesTest` | CI green run 53085905110 (`223dac7`) |
| 15 | 2026-12-31 | Combined the Lich Viet Offline lock-screen method: ongoing silent public calendar notification bar (RemoteViews in heritage style) with weekday, solar/lunar date, Can Chi and countdown to next event/giỗ/holiday; shared midnight alarm now serves wallpaper and bar; refresh on boot/time changes, app start/resume, unlock (`ACTION_USER_PRESENT`) and event/giỗ edits; switches in Wallpaper and Settings; pure `LockscreenText` + tests | CI green runs 53097867579 (`d24cdbc`) and 53098422288 (`4fc10fb`) |
| 16 | 2026-12-31 | Lock-screen hardening: the `ACTION_USER_PRESENT` receiver was tied to onStart/onStop so it missed unlocks once the app was hidden; now registered in onCreate and released in onDestroy, and the bar refreshes as soon as notification permission is granted | CI green run 53102014781 (`8fb6362`) |
| 17 | 2026-12-31 | Lock-screen countdown now falls back to the next Mùng 1 or Rằm (within ~15 days) when no giỗ, event or public holiday is nearer, matching the upstream countdown | CI green run 53102563320 (`470800b`) |

Rules kept: verify with real CI results, record limitations, fix root causes (e.g. reminder read from the
wrong store), never hide failing checks.
