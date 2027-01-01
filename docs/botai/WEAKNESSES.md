# Known Weaknesses — Lịch Vạn Niên & Gia Phả Việt

Weaknesses known at baseline that are not (or cannot be) fixed in the current cycle, with the reason.

## Environment-blocked

- **No on-device QA** (T-07): no Android device or emulator here, so UI flows, TalkBack labels,
  permission dialogs, notification delivery, widgets and lock-screen bar are compile- and
  unit-verified only; the checklist is `docs/BACKLOG.md`.
- **No local build/test/lint**: every build, unit test and lint run is on GitHub Actions, so each
  experiment costs one CI run (~3–5 minutes) and cannot be iterated locally.
- **No runtime measurement**: cold start, memory, battery and APK size have no baseline yet (M13,
  M14); only artifact upload is confirmed.

## Tooling gaps

- **No coverage report** (M15): no JaCoCo task configured, so line/branch coverage is unknown.
- **No Kotlin style/static gate**: no ktlint or detekt; style rests on `kotlin.code.style=official`
  and review. Android lint is the only analyzer.
- **No dependency vulnerability scan** (M16) and no Dependabot/Security policy file.
- **No instrumentation/UI tests**: Compose screens have no automated UI checks; pure logic is tested.

## Accepted trade-offs

- **Hybrid design systems** (TD-1, ADR-001): imported Văn Khấn/Gia Tiên screens keep their gold/red
  styling next to the VHM host theme; decide restyle or keep as a product decision (T-08).
- **Lock-screen bar and widget read Sổ Giỗ directly from the file store** (ADR-005) instead of the
  in-memory repository: required because they run outside the activity; shared reader
  `GioBookRepository.read` is the single source where possible.
- **Giỗ de-duplication is date-scoped** (ADR-007): moving a giỗ date in Sổ Giỗ leaves the old
  reminder event at its old date until "Tạo nhắc" is pressed again; both rows show meanwhile by
  design, instead of hiding the new date.
- **Widget/lock-screen may still see both a Sổ Giỗ anniversary and its reminder event** as candidate
  items; only the nearest single line is displayed, so the duplicate is not visible to users.
- **Dependency/compileSdk upgrade deferred** (TD-10, T-18): AGP 8.7.3, Kotlin 2.0.21, Compose BOM
  2024.12.01, compileSdk/targetSdk 35; upgrading needs full regression and, for targetSdk 36, a
  dedicated cycle. CI also shows Node 20 deprecation warnings for checkout/setup-java/upload-artifact/
  setup-gradle (action updates not done here to avoid unrelated CI churn).
- **Imported suite data uses two lunar calendars** (host `core.calendar.LunarCalendar` and
  `com.lichviet.offline.data.LunarCalendar`): kept to preserve upstream behaviour; consistency on
  the same dates is covered by tests for the paths that merge them.
