# Technical Debt

| ID | Severity | Area | Description | Suggested action |
|---|---|---|---|---|
| TD-1 | Medium | UI consistency | Imported Văn Khấn/Gia Tiên screens use their own gold/red theme, emoji icons and typography, different from the VHM Heritage Modern shell. | Decide whether to restyle imported screens to VHM tokens (large design task) or keep the hybrid look. |
| TD-2 | Medium | Tests | No instrumentation/Compose UI tests exist; all verification is JVM tests + build. Print/WebView, SAF pickers and bitmap rendering are only compile/unit checked. | Add device/emulator smoke checklist run; instrumented tests would need CI emulator. |
| TD-3 | Low | Assets | `prayers.json` is no longer loaded by the app; only `PrayerSuggestionTest` reads it for id checks. | Move the check to a richer source or keep as regression fixture. |
| TD-4 | Low | Dead code | `com.lichviet.offline.ui.LichVietTheme`/`PaperBackground` and some helpers are unused in the host app. | Remove on the next import sync, keeping diff against upstream small. |
| TD-5 | Low | Package naming | Imported code lives under `com.lichviet.offline`, host under `com.lichvannien.giapha`. | Acceptable for now; renaming would touch every imported file. |
| TD-6 | Low | Reminder policy | Gi reminders use `setInexactRepeating` (doze may delay); the app's own event reminders use exact alarms. | Optionally unify scheduling when exact-alarm permission is granted. |
| TD-7 | Low | Backup | `android:allowBackup="true"` copies filesDir JSON (sổ giỗ, gia phả) to cloud backup, not encrypted. | Document or disable per product decision. |
| TD-8 | Low | Docs | Legacy architecture sections still mention old design notes; BOTAI reports are snapshot-based. | Update when architecture changes again. |
| TD-9 | Closed | CI | Android lint triaged: actionable warnings fixed in `5be5d8b`; remaining warnings are dependency version notices. | Tracked by TD-10. |
| TD-10 | Low | Build | AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, targetSdk 35 are behind current releases (25 lint version notices). | Upgrade in a dedicated cycle with full regression (AGP/Kotlin compatibility, compileSdk/targetSdk 36). |
| TD-11 | Low | Reliability | OEM battery savers (Xiaomi/Redmi/POCO) can still delay alarms and WorkManager in the background; the daily refresh catches up when the app resumes or on boot, and the UI documents autostart/battery settings. | Verify the midnight alarm on the target device; consider a foreground service only if OEM delays remain unacceptable. |
