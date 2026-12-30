# Typography assets

The design system uses two open-license Vietnamese fonts:

- **Noto Serif** (SIL Open Font License 1.1) — display, hero date, screen titles, section titles.
- **Be Vietnam Pro** (SIL Open Font License 1.1) — body, forms, navigation, labels.

Bundling into Android (`app/src/main/res/font/`) is recommended in the implementation phase. Until then the Compose theme falls back to `FontFamily.Serif` / `FontFamily.SansSerif`, which support Vietnamese diacritics on Android.

Do not use calligraphy fonts for body text. Any decorative calligraphic element must remain an SVG asset, never a text style applied to user data.
