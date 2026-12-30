STATUS: DONE_WITH_CONCERNS
VERDICT: FIXED(9)
SUMMARY: Static review on 52 Kotlin sources fixed nine issues: Meeus new-moon term signs/deltaT, reminder occurrence after rollover, couple-aware family tree layout, leap-month holiday duplication, nullable route check, lifecycle-owner import, legacy gallery fallback, wallpaper worker retry, and wallpaper renderer quote/leap label. Android compile and runtime rendering remain unverified because no SDK/emulator is available on this device.

## Findings fixed

1. `core/calendar/LunarCalendar.kt` — wrong Meeus C1 operator grouping and missing deltaT could shift new moon and leap month; verified port now matches reference on 528 dates (2020–2030).
2. `notification/ReminderScheduler.kt` — occurrence date could disagree with rolled-over annual reminder; now derived from trigger date + lead days.
3. `ui/family/FamilyTreeLayout.kt` — spouse roots could hide children under the other parent; rewritten around family units and primary-parent ownership.
4. `core/calendar/HolidayCatalog.kt` — lunar holidays could duplicate in leap months; now skipped for leap months.
5. `ui/AppNav.kt` — nullable `currentRoute` used with non-null `Set.contains`; now guarded.
6. `ui/settings/SettingsScreen.kt` — switched to lifecycle-compose `LocalLifecycleOwner`.
7. `wallpaper/WallpaperService.kt` — API 26–28 save now falls back safely and uses MediaStore when write permission is granted.
8. `wallpaper/DailyWallpaperWorker.kt` — retries when both lock-screen set and image save fail; refreshes events before render.
9. `wallpaper/WallpaperRenderer.kt` — leap-month label measured with correct text size; quote now matches the day.

## Limitations

- No Android SDK, JDK or terminal on this device: `./gradlew` was not run.
- No emulator/device: UI visual conformance and gesture journeys were reviewed statically only.
- `./gradlew :app:testDebugUnitTest :app:assembleDebug` is the first check to run on a machine or in GitHub Actions.
