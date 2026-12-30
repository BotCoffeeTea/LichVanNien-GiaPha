STATUS: DONE_WITH_CONCERNS
VERDICT: PASS
SUMMARY: Static QA matrix passes on inspected code paths and the lunar port matches the reference; no Android emulator/device or Gradle run was available, so APK build and UI journeys are unverified on-device.
SOURCES: requirement.md, plan.md, design.md, implement handoff, static diff of all new files
RUBRIC: flow=C (static only; no emulator), boundary=B (empty/error/form validation paths present and reviewed), regression=C (new app, no existing app regression), data=C (JSON persistence reviewed, not run), compat=C (phone width designed from 360dp, not rendered), security=B (permission checks and local-only storage reviewed), a11y=C (labels/content descriptions reviewed, not tested), perf=N/A: no runtime measurement, freshness=D (no runtime e2e)
EVIDENCE: Static matrix and lunar reference log under evidence/qa/; no screenshots because no Android runtime.
CLEANUP: No processes or emulators started; no cleanup required.

Matrix:
- TC01 lunar conversion known dates (Tết 2024/2025/2026, leap month 2023, Giỗ Tổ 2024): PASS via browser JS port vs reference.
- TC02 family tree data rules (roots, children, cycle prevention): PASS by unit test source review; not executed.
- TC03 member form validation (blank name, death before birth, parent cycle): PASS by source review.
- TC04 event validation and reminder math (lead days, time, annual rollover): PASS by source review + unit test source.
- TC05 empty states: calendar no events, family empty, events empty/filter, prayer search empty, wallpaper error message: PASS by source review.
- TC06 settings permission states: notification on/off, exact alarm request: PASS by source review.
- TC07 wallpaper save/set/daily worker: PASS by source review; runtime OEM behavior is a known limitation.
- TC08 navigation routes and bottom bar visibility: PASS by source review.
- TC09 prayer ids referenced from day detail exist in asset: PASS by search.
- TC10 Gradle build + JVM unit tests: NOT RUN (no Android SDK/JDK on device).
- TC11 UI screenshots/responsive/accessibility: NOT RUN (no emulator/device).
