#!/usr/bin/env python3
"""Renders layout previews of the wallpaper overlay over every template.

This mirrors WallpaperRenderer's geometry so the layout can be reviewed without
an Android device. It is a development aid only; the app draws the real
wallpaper with Android Canvas.
"""
import base64
import io
import os
import subprocess
import tempfile

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
B64 = os.path.join(ROOT, "app/src/main/assets/wallpapers/giay-do-template.webp.b64")
ASSETS = os.path.join(ROOT, "app/src/main/assets/wallpapers")
OUT_DIR = os.path.join(ROOT, "design/previews")

SERIF_CANDIDATES = [
    ("/usr/share/fonts/truetype/noto/NotoSerif-Regular.ttf",
     "/usr/share/fonts/truetype/noto/NotoSerif-Bold.ttf",
     "/usr/share/fonts/truetype/noto/NotoSerif-BoldItalic.ttf"),
    ("/usr/share/fonts/truetype/dejavu/DejaVuSerif.ttf",
     "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf",
     "/usr/share/fonts/truetype/dejavu/DejaVuSerif-BoldItalic.ttf"),
]
SANS_CANDIDATES = [
    ("/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf",
     "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf",
     "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"),
    ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
     "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
     "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"),
]


def pick(candidates):
    for group in candidates:
        if all(os.path.exists(p) for p in group):
            return group
    raise SystemExit("no usable fonts found")


SERIF = pick(SERIF_CANDIDATES)
SANS = pick(SANS_CANDIDATES)

W, H = 1080, 2400

RASTER_LAYOUT = dict(
    brand=True, ornament=True, brand_baseline=168, ornament_y=212,
    weekday_top=300, clock_baseline=570, clock_size=282, month_line=652,
    plaque=True, plaque_center=756,
    headings=850, numbers=1050, numbers_size=225, months=1118,
    hours1=1238, hours2=1288,
    navy_center=1416, left_panel_center=310, right_panel_center=836,
    left_col=298, right_col=788,
    icon_left=120, title_left=168, count_right=500,
    events_start=1490, events_spacing=56,
    right_start=1490, right_spacing=58,
    banner=1774,
)

SVG_LAYOUT = dict(
    brand=True, ornament=False, brand_baseline=232, ornament_y=174,
    weekday_top=318, clock_baseline=610, clock_size=250, month_line=705,
    plaque=False, plaque_center=0,
    headings=880, numbers=1075, numbers_size=210, months=1140,
    hours1=1248, hours2=1298,
    navy_center=1451, left_panel_center=283, right_panel_center=797,
    left_col=298, right_col=788,
    icon_left=88, title_left=136, count_right=494,
    events_start=1530, events_spacing=60,
    right_start=1532, right_spacing=60,
    banner=1849,
)


def palette(name):
    if name == "giay-do":
        return dict(ink=(16, 34, 57), red=(165, 38, 36), muted=(118, 80, 47), cream=(248, 240, 220))
    if name == "royal":
        return dict(ink=(16, 34, 57), red=(142, 33, 30), muted=(101, 69, 31), cream=(255, 240, 207))
    if name == "dong-son":
        return dict(ink=(248, 240, 220), red=(233, 201, 142), muted=(240, 221, 184), cream=(248, 240, 220))
    return dict(ink=(16, 34, 57), red=(165, 38, 36), muted=(118, 80, 47), cream=(255, 248, 230))


def load_raster():
    with open(B64, "r") as fh:
        raw = base64.b64decode(fh.read())
    return Image.open(io.BytesIO(raw)).convert("RGB").resize((W, H), Image.LANCZOS)


def load_svg(name):
    src = os.path.join(ASSETS, name + ".svg")
    with tempfile.NamedTemporaryFile(suffix=".png", delete=False) as tmp:
        png = tmp.name
    subprocess.run(
        ["rsvg-convert", "-w", str(W), "-h", str(H), "-o", png, src],
        check=True,
    )
    img = Image.open(png).convert("RGB")
    os.unlink(png)
    return img.resize((W, H), Image.LANCZOS)


def render(template_img, name, layout):
    colors = palette(name)
    img = template_img.copy()
    draw = ImageDraw.Draw(img)

    def font(path, size):
        return ImageFont.truetype(path, size)

    def text_w(f, value):
        return draw.textlength(value, font=f)

    def fit_font(path, value, size, max_width, min_size=18):
        current = size
        while current > min_size and text_w(font(path, current), value) > max_width:
            current -= 1
        return font(path, current)

    def centered(value, cx, baseline, size, color, bold=True, serif=True, max_width=None, italic=False):
        path = (SERIF if serif else SANS)[2 if (bold and italic) else (1 if bold else 0)]
        f = font(path, size)
        if max_width is not None:
            f = fit_font(path, value, size, max_width)
        draw.text((cx - text_w(f, value) / 2, baseline), value, font=f, fill=color, anchor="ls")

    def left_text(value, x, baseline, size, color, bold=True, serif=True):
        path = (SERIF if serif else SANS)[1 if bold else 0]
        draw.text((x, baseline), value, font=font(path, size), fill=color, anchor="ls")

    def right_text(value, right, baseline, size, color, bold=True, serif=True):
        path = (SERIF if serif else SANS)[1 if bold else 0]
        f = font(path, size)
        draw.text((right - text_w(f, value), baseline), value, font=f, fill=color, anchor="ls")

    ink, red, muted, cream = colors["ink"], colors["red"], colors["muted"], colors["cream"]

    # --- Top block ---
    if layout["brand"]:
        centered("LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", 540, layout["brand_baseline"], 34, red, max_width=820)
    if layout["ornament"]:
        y = layout["ornament_y"]
        draw.line((350, y, 484, y), fill=red, width=3)
        draw.line((596, y, 730, y), fill=red, width=3)
        for dx, dy in ((0, -6), (-14, 2), (14, 2)):
            draw.ellipse((540 + dx - 9, y + dy - 12, 540 + dx + 9, y + dy + 4), outline=red, width=3)
    left_text("THỨ NĂM", 88, layout["weekday_top"], 42, ink)
    centered("11:06", 540, layout["clock_baseline"], layout["clock_size"], ink, max_width=720)
    centered("Tháng 12  ·  2026", 540, layout["month_line"], 46, muted)
    y = layout["month_line"] - 14
    draw.line((110, y, 300, y), fill=muted, width=2)
    draw.line((780, y, 970, y), fill=muted, width=2)
    if layout["plaque"]:
        centered("Thứ Năm", 540, layout["plaque_center"] + 18, 50, cream)

    # --- Calendar frame ---
    centered("Dương Lịch", layout["left_col"], layout["headings"], 40, ink)
    centered("Âm Lịch", layout["right_col"], layout["headings"], 40, ink)
    centered("31", layout["left_col"], layout["numbers"], layout["numbers_size"], ink)
    centered("23", layout["right_col"], layout["numbers"], layout["numbers_size"], red)
    centered("Tháng 12 - 2026", layout["left_col"], layout["months"], 36, muted)
    centered("Tháng 11 - 2026", layout["right_col"], layout["months"], 36, muted)
    centered("Tý (23-1h), Dần (3-5h), Mão (5-7h)", 540, layout["hours1"], 28, ink,
             bold=False, serif=False, max_width=880)
    centered("Ngọ (11-13h), Mùi (13-15h), Dậu (17-19h)", 540, layout["hours2"], 28, ink,
             bold=False, serif=False, max_width=880)

    # --- Information panels ---
    centered("Sự Kiện Sắp Tới", layout["left_panel_center"], layout["navy_center"] + 11, 30, cream)
    centered("Ngày Kỷ Mão", layout["right_panel_center"], layout["navy_center"] + 11, 30, cream)

    def icon_cake(x0, y0, x1, y1):
        draw.rounded_rectangle((x0 + 2, y0 + (y1 - y0) * 0.55, x1 - 2, y1), radius=4, fill=red)
        draw.rounded_rectangle((x0 + 7, y0 + (y1 - y0) * 0.34, x1 - 7, y0 + (y1 - y0) * 0.55), radius=3, fill=red)
        for i in range(3):
            cx = x0 + (x1 - x0) * (0.25 + 0.25 * i)
            draw.rectangle((cx - 1.5, y0 + 4, cx + 1.5, y0 + (y1 - y0) * 0.32), fill=red)
            draw.ellipse((cx - 3, y0, cx + 3, y0 + 7), fill=red)

    def icon_temple(x0, y0, x1, y1):
        dx = x1 - x0
        draw.polygon([(x0, y0 + (y1 - y0) * 0.42), (x0 + dx / 2, y0), (x1, y0 + (y1 - y0) * 0.42)], fill=red)
        draw.rectangle((x0 + 3, y0 + (y1 - y0) * 0.44, x1 - 3, y0 + (y1 - y0) * 0.58), fill=red)
        for i in range(3):
            cx = x0 + dx * (0.22 + 0.28 * i)
            draw.rectangle((cx - 2.5, y0 + (y1 - y0) * 0.58, cx + 2.5, y1 - 3), fill=red)
        draw.rectangle((x0, y1 - 3, x1, y1), fill=red)

    def icon_gift(x0, y0, x1, y1):
        h = y1 - y0
        draw.rectangle((x0 + 3, y0 + h * 0.34, x1 - 3, y1), fill=red)
        draw.rectangle((x0 + 1, y0 + h * 0.24, x1 - 1, y0 + h * 0.4), fill=red)
        draw.rectangle(((x0 + x1) / 2 - 2, y0 + h * 0.24, (x0 + x1) / 2 + 2, y1), fill=cream)
        draw.ellipse((x0 + 4, y0, (x0 + x1) / 2, y0 + h * 0.26), outline=red, width=4)
        draw.ellipse(((x0 + x1) / 2, y0, x1 - 4, y0 + h * 0.26), outline=red, width=4)

    icons = [icon_cake, icon_temple, icon_gift]
    events = [("Thôi Nôi", "135 Ngày"), ("Giỗ Ông Nội", "137 Ngày"), ("Sinh Nhật Tôi", "150 Ngày")]
    for i, (title, count) in enumerate(events):
        baseline = layout["events_start"] + i * layout["events_spacing"]
        ix0, ix1 = layout["icon_left"], layout["icon_left"] + 38
        icons[i](ix0, baseline - 40, ix1, baseline)
        left_text(title, layout["title_left"], baseline, 30, ink)
        right_text(count, layout["count_right"], baseline, 26, ink, bold=False, serif=False)
    centered("Tháng Canh Tý", layout["right_panel_center"], layout["right_start"], 32, ink)
    centered("Năm Bính Ngọ", layout["right_panel_center"], layout["right_start"] + layout["right_spacing"], 32, ink)
    centered("Tiết Đông Chí", layout["right_panel_center"], layout["right_start"] + 2 * layout["right_spacing"], 30, red)

    # --- Tet countdown banner ---
    centered("Còn 37 ngày nữa tới Tết Nguyên Đán", 540, layout["banner"], 38, cream,
             italic=True, max_width=700)
    return img


def main():
    targets = [
        ("giay-do", load_raster(), RASTER_LAYOUT),
        ("royal", load_svg("royal"), SVG_LAYOUT),
        ("dong-son", load_svg("dong-son"), SVG_LAYOUT),
        ("minimal", load_svg("minimal"), SVG_LAYOUT),
    ]
    for name, template_img, layout in targets:
        img = render(template_img, name, layout)
        out = os.path.join(OUT_DIR, f"wallpaper-{name}-layout-preview.jpg")
        img.resize((540, 1200), Image.LANCZOS).save(out, quality=88)
        print("saved", out)
        if name == "giay-do":
            template_img.resize((W, H), Image.LANCZOS).save(
                os.path.join(OUT_DIR, "giay-do-template-decoded.jpg"), quality=88)


if __name__ == "__main__":
    main()
