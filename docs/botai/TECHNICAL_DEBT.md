# Technical Debt

| ID | Severity | Area | Description | Suggested action |
|---|---|---|---|---|
| TD-1 | Medium | UI consistency | Imported Văn Khấn/Gia Tiên screens use their own gold/red theme, emoji icons and typography, different from the VHM Heritage Modern shell. | Decide whether to restyle imported screens to VHM tokens (large design task) or keep the hybrid look. |
| TD-2 | Low | Tests | Compose instrumentation tests now exist (2 header tests on an API 30 emulator in CI); screen flows, SAF pickers, print/WebView and bitmap rendering are still only JVM/compile checked plus the manual device checklist. Coverage is LINE 11.3%. | Add screen-flow instrumentation tests and a coverage threshold as flows are covered. |
| TD-3 | Low | Assets | `prayers.json` is no longer loaded by the app; only `PrayerSuggestionTest` reads it for id checks. | Move the check to a richer source or keep as regression fixture. |
| TD-4 | Low | Dead code | `com.lichviet.offline.ui.LichVietTheme`/`PaperBackground` and some helpers are unused in the host app. | Remove on the next import sync, keeping diff against upstream small. |
| TD-5 | Low | Package naming | Imported code lives under `com.lichviet.offline`, host under `com.lichvannien.giapha`. | Acceptable for now; renaming would touch every imported file. |
| TD-6 | Low | Reminder policy | Gi reminders use `setInexactRepeating` (doze may delay); the app's own event reminders use exact alarms. | Optionally unify scheduling when exact-alarm permission is granted. |
| TD-7 | Low | Backup | `android:allowBackup="true"` copies filesDir JSON (sổ giỗ, gia phả) to cloud backup, not encrypted. | Document or disable per product decision. |
| TD-8 | Low | Docs | Legacy architecture sections still mention old design notes; BOTAI reports are snapshot-based. | Update when architecture changes again. |
| TD-9 | Closed | CI | Android lint triaged: actionable warnings fixed in `5be5d8b`; remaining warnings are dependency version notices. | Tracked by TD-10. |
| TD-10 | Closed | Build | Upgraded in AIC-7: AGP 8.9.1, Kotlin 2.1.20, Gradle 8.11.1, Compose BOM 2025.05.00, compileSdk/targetSdk 36, core-ktx 1.16.0, activity 1.10.1, lifecycle/navigation 2.9.0, WorkManager 2.10.1, coroutines 1.10.2. | Closed by run 53173336103 (build + emulator supported tests). |
| TD-12 | Medium | Code complexity | Detekt found 12 complexity hotspots before ratcheting thresholds: worst MemberFormScreen (complexity 102), GiaPhaHelpers.kinship (91, depth 6), GiaPhaTab (78, 554 lines), SoGioTab (49), ModernPrayerRenderer.render (70, 457 lines), MemberDetailScreen (70), buildTreeBitmap (52), EventEditorScreen (43), PhotoEditor (42). Thresholds are set at those values. | Split these functions/composables incrementally and lower the detekt thresholds as each lands. |
| TD-11 | Low | Reliability | OEM battery savers (Xiaomi/Redmi/POCO) can still delay alarms and WorkManager in the background; the daily refresh catches up when the app resumes or on boot, and the UI documents autostart/battery settings. | Verify the midnight alarm on the target device; consider a foreground service only if OEM delays remain unacceptable. |
