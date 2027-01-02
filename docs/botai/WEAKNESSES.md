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

- **Coverage is measured and gated but still low** (M15: LINE 13.0%, BRANCH 7.0%, floor LINE
  11.0%): JaCoCo runs in CI and fails below the floor, but Compose screens and legacy state code
  remain mostly untested by JVM tests.
- **Detekt is a curated gate with ratcheted thresholds**: no ktlint/formatter gate; complexity
  thresholds sit at the current worst functions (TD-12), and style rules such as magic numbers or
  naming are not enabled yet. Android lint remains the only manifest/resource analyzer.
- **Instrumentation tests are still thin**: four Compose tests (two headers and the prayer favorites
  star/chip flow) run on an API 30 emulator in CI; other screen flows, permissions, pickers, widgets
  and notifications still rely on the manual `docs/BACKLOG.md` checklist.
- **Dependency alerts are Dependabot-only** (M16): `.github/dependabot.yml` checks `gradle` and
  `github-actions` weekly, but no offline vulnerability scanner runs in CI.
- **Compiler warnings**: cleared in AIC-8 (icons moved to `Icons.AutoMirrored.Outlined.*` and the
  redundant lunar condition removed); GitHub Actions are on Node 24 majors (checkout v7, setup-java
  v6, upload-artifact v7, setup-gradle v6) since AIC-11, so the Node 20 annotations are gone. One
  notice remains: setup-gradle reports Gradle 8.11.1 as out of date; a newer Gradle release needs an
  AGP compatibility check before bumping.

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
  2025.05.00, compileSdk/targetSdk 36, Gradle 8.11.1; newer releases exist (setup-gradle even reports
  Gradle 8.11.1 as out of date). The lint warning count after the upgrade was not read from the log
  (lint passed with 0 errors; baseline before the upgrade was 25 version notices).
- **Imported suite data uses two lunar calendars** (host `core.calendar.LunarCalendar` and
  `com.lichviet.offline.data.LunarCalendar`): kept to preserve upstream behaviour; consistency on
  the same dates is covered by tests for the paths that merge them.
