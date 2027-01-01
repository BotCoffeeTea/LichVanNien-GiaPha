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

- **Coverage is measured but low** (M15: LINE 11.3%, BRANCH 6.4%): JaCoCo now runs in CI, but only
  pure logic has JVM tests; Compose screens and legacy state code are untested and there is no
  coverage threshold gate yet.
- **Detekt is a curated gate with ratcheted thresholds**: no ktlint/formatter gate; complexity
  thresholds sit at the current worst functions (TD-12), and style rules such as magic numbers or
  naming are not enabled yet. Android lint remains the only manifest/resource analyzer.
- **Instrumentation tests are smoke-level**: two Compose tests (host and legacy headers) run on an
  API 30 emulator in CI; screen flows, permissions, pickers, widgets and notifications still rely on
  the manual `docs/BACKLOG.md` checklist.
- **No dependency vulnerability scan** (M16) and no Dependabot/Security policy file.
- **Compiler warnings**: `Icons.Outlined.ArrowBack`/`MenuBook` deprecations (AutoMirrored versions
  exist) and one "Condition is always 'true'" warning in `EventsScreen` remain as warnings only.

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
- **Stack is upgraded but not the latest** (TD-10 closed): AGP 8.9.1, Kotlin 2.1.20, Compose BOM
  2025.05.00, compileSdk/targetSdk 36; newer releases exist. The lint warning count after the upgrade
  was not read from the log (lint passed with 0 errors; baseline before the upgrade was 25 version
  notices), and CI still shows Node 20 deprecation warnings for the action versions in use.
- **Imported suite data uses two lunar calendars** (host `core.calendar.LunarCalendar` and
  `com.lichviet.offline.data.LunarCalendar`): kept to preserve upstream behaviour; consistency on
  the same dates is covered by tests for the paths that merge them.
