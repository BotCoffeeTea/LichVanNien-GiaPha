# Design system

## Direction

Vietnamese almanac heritage with a calm, modern reading surface: warm rice paper, jade ink, brass accents. No gradients other than the single hero card wash; no emoji icons.

## Tokens

Defined in `ui/theme/Color.kt`, `ui/theme/Type.kt`, `ui/theme/Theme.kt`.

| Token | Light | Dark | Use |
|---|---|---|---|
| background | `#F7F2E8` | `#101713` | page background |
| surface | `#FFFDF8` | `#1A241E` | cards, bottom bar |
| primary | `#2F6B55` | `#8FC9AC` | actions, selected, lunar emphasis |
| secondary | `#B8863B` | `#E2C28A` | holidays, brass accent |
| tertiary | `#B4553C` | `#E6A08E` | events, alert emphasis |
| onSurfaceVariant | `#66736A` | `#A9B5AC` | meta text |

- Display type: system serif, large day number 64–70sp.
- Body: system sans, 14–16sp, line height 1.4–1.5.
- Shapes: 14dp small, 20dp medium, 26dp large, 32dp extra large.
- Spacing: 8 / 10 / 14 / 16 / 18 / 24dp.

## Shared components

In `ui/components/`:

- `LichTopBar`, `SectionCard`, `SectionTitle`, `Pill`, `EmptyState`, `LoadingState`, `ErrorState`, `InfoRow`, `MemberAvatar`.
- `DateField`, `TimeField`, `ChoiceChipRow`, `FormLabel`, `FormError`.

## Screens and ownership

- `ui/calendar`: read today, browse month, inspect a day and its auspicious hours.
- `ui/family`: tree/list of members, member detail, member form.
- `ui/events`: event list and event form with reminder settings.
- `ui/prayers`: prayer library and reader with copy/share.
- `ui/settings`: theme, wallpaper automation, notification and alarm permissions.
- `ui/wallpaper`: preview and set lock-screen wallpaper.

## Rules for new features

1. Add a package under `ui/<feature>` and a model/repository under `data/`; register in `AppContainer`.
2. Use existing theme tokens and shared components before creating a new one.
3. Every list has an explicit empty state; every form shows errors next to the action or field.
4. Touch targets are at least 44dp; icon-only buttons carry `contentDescription`.
5. Phone width 360dp is the baseline; large screens center content at 720dp max where practical.
6. Keep files under 800 lines; split layout/geometry helpers when a screen grows.
