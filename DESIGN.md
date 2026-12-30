# Design system

Vietnamese Heritage Modern (VHM). Full specification lives in [`design/`](design/README.md) — audit, brand, tokens, typography, components, screen specs, navigation, states, responsive rules, wallpaper spec and QA checklist.

## Direction

Vietnamese almanac heritage on a real paper surface: golden dó paper (`#E8D5AE`) with a subtle fibre texture, cinnabar red (`#A52624`) for actions and the selected day, navy (`#172D49`) for management headers and secondary actions, ink brown (`#76502F`) for ornaments and secondary text. Selective Vietnamese motifs — lotus seal, Đông Sơn drum ring, temple silhouette, red stamp. No glassmorphism, neon, pastel, emoji icons or dynamic Material You colour.

## Tokens

Defined in `ui/theme/Color.kt`, `ui/theme/Type.kt`, `ui/theme/Theme.kt`. Screens must use `MaterialTheme.colorScheme.*` or the VHM tokens; never inline `Color(0x…)`.

| Token | Light | Dark | Use |
|---|---|---|---|
| background | `#E8D5AE` HeritagePaper + `drawable-nodpi/paper_background.webp` | `#171A1D` | page background |
| surface | `#F3E7CA` RicePaper | `#22272B` | cards, bottom bar |
| surfaceVariant | `#F8F0DC` LightPaper | `#35312A` | fields, raised surfaces |
| primary | `#A52624` CinnabarRed | `#D36A5D` | primary actions, selected day/tab, seals |
| secondary | `#172D49` NavyBlue | `#7892B2` | navy headers, secondary actions, icons |
| tertiary | `#76502F` InkBrown | `#C9A77A` | ornaments, prayer category pills |
| onBackground / onSurface | `#102239` DeepNavy | `#F0E6D4` | main text |
| onSurfaceVariant | `#806D53` MutedText | `#C0B39D` | meta, captions |
| outline / outlineVariant | `#BDA77D` / `#D3B887` 55% | `#6E6254` / `#4A4239` | card borders, dividers |
| error | `#A52624` | `#E58A7E` | form errors, destructive |
| success / warning | `#426B45` / `#A66A25` | `#7FA982` / `#D6A35C` | granted / pending states |

Header variants (`HeritageTopBarStyle`): **Navy** (calendar, family, settings, forms, wallpaper), **Red** (day detail, events list), **Paper** (prayer library and reader). Bottom bar: 5 fixed tabs — Lịch, Gia phả, Sự kiện, Văn khấn, Cài đặt.

Typography: Noto Serif for display/headings (`displayLarge` 68sp day number, `headlineMedium` 24sp screen title, `headlineSmall` 19sp section title); Be Vietnam Pro for body/UI (`bodyLarge` 16sp, `bodyMedium` 14sp, `bodySmall` 12sp, `labelMedium` 11sp overline). Until the font files are bundled in `res/font`, they map to the platform `FontFamily.Serif` / `FontFamily.SansSerif` fallback.

Shapes: 8dp extra small, 12dp small, 16dp medium, 20dp large (cards), 26dp extra large (hero). Spacing: 4 / 8 / 12 / 14 / 16 / 24dp.

## Shared components

In `ui/components/`:

- `LichTopBar(title, subtitle, onBack, actions, style, emblem)` — navy/red/paper header with gold hairline; `HeritageSeal` brand seal for the calendar header.
- `SectionCard`, `SectionTitle`, `Pill`, `EmptyState`, `LoadingState`, `ErrorState`, `InfoRow`, `MemberAvatar`, `ScreenWidth`.
- `DateField`, `TimeField`, `ChoiceChipRow`, `FormLabel`, `FormError`.

## Screens and ownership

- `ui/calendar`: read today, browse month (navy hero card, red header on day detail, cinnabar selected day); month/year picker dialog (A02) and holiday detail dialog (A04).
- `ui/family`: family overview tab (B01: stats, generation list, upcoming family events, quick actions), tree (B02) and searchable/filterable member list (B03), member detail and form.
- `ui/events`: event list (red header), event detail with confirm-delete (C02), and event form with reminder settings.
- `ui/prayers`: prayer library and reader with copy/share (paper header, LightPaper reading surface).
- `ui/settings`: fifth bottom tab — setting groups, appearance screen (F02), notification & permission screen (F03), auto-wallpaper settings (E04).
- `ui/wallpaper`: preview and set lock-screen wallpaper (E01), template chooser (E02) with four renderer templates persisted in settings.
- `WallpaperRenderer` paints in the 1080×2400 design space scaled to any output size, with palettes for Giấy dó, Hoàng gia, Đông Sơn and Tối giản; `WallpaperService` reads the saved template.

## Rules for new features

1. Add a package under `ui/<feature>` and a model/repository under `data/`; register in `AppContainer`; route in `ui/AppNav.kt`.
2. Use existing theme tokens and shared components before creating a new one; pick the header style from the screen family in `design/04_COLOR_TOKENS.md`.
3. Every list has an explicit empty state; every form shows errors next to the action or field.
4. Touch targets are at least 44dp; icon-only buttons carry `contentDescription`.
5. Phone width 360dp is the baseline; large screens center content at 720dp max where practical.
6. Keep files under 800 lines; split layout/geometry helpers when a screen grows.
