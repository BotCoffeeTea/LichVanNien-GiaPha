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

- **Coverage is measured and gated but still low** (M15: LINE 14.9%, BRANCH 8.1%, floor LINE
  12.5%): JaCoCo runs in CI and fails below the floor, but Compose screens and legacy state code
  remain mostly untested by JVM tests; the floor should be raised as coverage grows.
- **Detekt and ktlint are curated gates with ratcheted thresholds**: ktlint 15.0.1 is wired up in CI
  with `ktlintFormat` available, but only two rules (`no-wildcard-imports`, `no-trailing-spaces`) are
  enabled in `.editorconfig`; the rest of the standard rule set is staged as TD-13 so enabling it can
  be done in reviewable batches. Complexity thresholds were lowered in AIC-21 (CyclomaticComplexMethod
  105 → 95, LongMethod 560 → 500) after splitting family UI/tree functions, and AIC-22 split the
  remaining screen sections into helpers, but the thresholds were not tightened again because no
  local static run is available; style rules such as magic numbers or naming are not enabled yet in
  detekt. Android lint remains the only manifest/resource analyzer.
- **Instrumentation tests are still thin**: 31 Compose/bitmap/RemoteViews tests in 18 files (headers, prayer
  favorites/fill flows, event detail, holiday dialog, monthly observances, day detail, tree bitmap,
  settings screens ×4, wallpaper preview/photo editor ×3, event editor ×4 (including lunar leap-month
  round trip), member form ×2, widget RemoteViews layout inflation ×3 and renderer action application
  ×2) run on an API 30 emulator in CI;
  SAF pickers, permission dialogs, print/WebView, photo cropping gestures, real launcher widget
  placement/resize/dark-mode checks, notifications and legacy screens still rely on the manual
  `docs/BACKLOG.md` checklist.
- **Dependency alerts are Dependabot-only** (M16): `.github/dependabot.yml` checks `gradle` and
  `github-actions` weekly, but no offline vulnerability scanner runs in CI.
- **Compiler warnings**: cleared in AIC-8 (icons moved to `Icons.AutoMirrored.Outlined.*` and the
  redundant lunar condition removed); GitHub Actions are on Node 24 majors (checkout v7, setup-java
  v6, upload-artifact v7, setup-gradle v6) since AIC-11, so the Node 20 annotations are gone. One
  notice remains: setup-gradle reports Gradle 8.14.3 as out of date because Gradle 9.x exists;
  Gradle was moved 8.11.1 → 8.14.3 (AIC-12) to stay on the 8.x line validated with AGP 8.9.1, and a
  Gradle 9 upgrade needs its own AGP compatibility cycle.

## Accepted trade-offs

- **Hybrid design systems** (TD-1, ADR-001): imported Văn Khấn/Gia Tiên screens keep their gold/red
  styling next to the VHM host theme; decide restyle or keep as a product decision (T-08).
- **Lock-screen bar and widgets read Sổ Giỗ/events from shared local readers** (ADR-005, ADR-009)
  instead of the in-memory repository: required because they run outside the activity; shared
  `GioBookRepository.read` and `EventRepository.readStored` are the single sources.
- **Widget clock is framework-bound; widget theme is app-forced-unaware**: the clock is a framework
  `TextClock` that updates every minute from system time while the widget is visible, resumes
  immediately when visible, and follows manual time/timezone and 12/24-hour setting changes with no
  app alarm or wakeup; it does not tick while hidden (screen off), which is intended. RemoteViews
  colours follow the system `values-night` uiMode, not the app's forced Sáng/Tối setting; 4×2 A/B
  calendar cells show lunar days only when the widget is tall enough and fall back to solar days when
  resized smaller (4×4 always shows both). Real launcher cell sizes, resize, dark mode, clock
  behaviour and TalkBack still need the device QA pass (T-07).
- **Giỗ de-duplication is date-scoped** (ADR-007): moving a giỗ date in Sổ Giỗ leaves the old
  reminder event at its old date until "Tạo nhắc" is pressed again; both rows show meanwhile by
  design, instead of hiding the new date.
- **Widget/lock-screen may still see both a Sổ Giỗ anniversary and its reminder event** as candidate
  items; only the nearest single line is displayed, so the duplicate is not visible to users.
- **Stack is upgraded but not the latest** (TD-10 closed): AGP 8.9.1, Kotlin 2.1.20, Compose BOM
  2025.05.00, compileSdk/targetSdk 36, Gradle 8.14.3; newer releases exist (setup-gradle reports
  Gradle 8.14.3 as out of date because 9.x is available; Gradle 9 needs an AGP check). The lint
  warning count after the upgrade was not read from the log (lint passed with 0 errors; baseline
  before the upgrade was 25 version notices).
- **Kinship terms remain simplified beyond close family**: direct parents/children, spouses,
  parents-in-law, children-in-law, step-parents, aunts/uncles with seniority and nephews are
  covered by tests, but cousins and unrelated members fall back to generic sibling or
  generation-based labels (no "họ" cousin distinction); fixing that needs a larger regional term
  table and product decision.
- **Imported suite data uses two lunar calendars** (host `core.calendar.LunarCalendar` and
  `com.lichvannien.giapha.data.LunarCalendar`): kept to preserve upstream behaviour (same package root
  now, different implementations); solar terms and the dates merged across engines are locked together
  by tests (`solarTerm` now matches the imported prayer calendar for all of 2024).
- **Bounded import reads still parse on the main thread**: Gia phả archive JSON/CSV and Sổ Giỗ JSON
  reads are capped (10M/2M/2M chars) and done on `Dispatchers.IO`, but JSON/CSV parsing after the read
  runs on the main dispatcher; a multi-megabyte Gia phả archive can still pause briefly before its
  data is applied. SAF picker flows themselves remain device QA (T-07).
- **Lunar leap-month picker missing**: the event editor preserves an existing event's leap-month flag
  and takes it from a solar date in a leap month when switching calendar type, but has no control to
  choose the leap month for a brand-new lunar event (TD-16). Annual lunar events match the regular
  month by design; one-time leap events round-trip correctly.
