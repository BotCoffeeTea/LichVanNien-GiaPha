#!/usr/bin/env python3
"""Renders a layout preview of the wallpaper overlay on the Giay Do template.

This mirrors WallpaperRenderer's proposed geometry so the layout can be reviewed
without an Android device. It is a development aid only; the app draws the real
wallpaper with Android Canvas.
"""
import base64
import io
import os

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
B64 = os.path.join(ROOT, "app/src/main/assets/wallpapers/giay-do-template.webp.b64")
OUT = os.path.join(ROOT, "design/previews/wallpaper-giay-do-layout-preview.jpg")
RAW = os.path.join(ROOT, "design/previews/giay-do-template-decoded.jpg")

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

NAVY = (16, 34, 57)
RED = (165, 38, 36)
BROWN = (118, 80, 47)
CREAM = (248, 240, 220)

W, H = 1080, 2400

with open(B64, "r") as fh:
    raw = base64.b64decode(fh.read())
template = Image.open(io.BytesIO(raw)).convert("RGB")
template.resize((W, H), Image.LANCZOS).save(RAW, quality=88)

img = template.resize((W, H), Image.LANCZOS)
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


def draw_centered(value, cx, baseline, size, color, bold=True, serif=True, max_width=None, italic=False):
    path = (SERIF if serif else SANS)[2 if (bold and italic) else (1 if bold else 0)]
    f = font(path, size)
    if max_width is not None:
        f = fit_font(path, value, size, max_width)
    draw.text((cx - text_w(f, value) / 2, baseline), value, font=f, fill=color, anchor="ls")


def draw_left(value, x, baseline, size, color, bold=True, serif=True):
    path = (SERIF if serif else SANS)[1 if bold else 0]
    draw.text((x, baseline), value, font=font(path, size), fill=color, anchor="ls")


def draw_right(value, right, baseline, size, color, bold=True, serif=True):
    path = (SERIF if serif else SANS)[1 if bold else 0]
    f = font(path, size)
    draw.text((right - text_w(f, value), baseline), value, font=f, fill=color, anchor="ls")


# --- Top block ---
draw_centered("LỊCH VẠN NIÊN  ·  GIA PHẢ VIỆT", 540, 168, 34, RED, max_width=820)
draw.line((350, 212, 484, 212), fill=RED, width=3)
draw.line((596, 212, 730, 212), fill=RED, width=3)
# Simple lotus mark at the divider centre.
for dx, dy in ((0, -6), (-14, 2), (14, 2)):
    draw.ellipse((540 + dx - 9, 212 + dy - 12, 540 + dx + 9, 212 + dy + 4), outline=RED, width=3)
draw_left("THỨ NĂM", 88, 300, 42, NAVY)
draw_centered("11:06", 540, 570, 282, NAVY, max_width=720)
draw_centered("Tháng 12  ·  2026", 540, 652, 46, BROWN)
draw.line((110, 638, 300, 638), fill=BROWN, width=2)
draw.line((780, 638, 970, 638), fill=BROWN, width=2)
draw_centered("Thứ Năm", 540, 774, 50, CREAM)

# --- Calendar frame ---
draw_centered("Dương Lịch", 290, 850, 40, NAVY)
draw_centered("Âm Lịch", 790, 850, 40, NAVY)
draw_centered("31", 290, 1040, 225, NAVY)
draw_centered("23", 790, 1040, 225, RED)
draw_centered("Tháng 12 - 2026", 290, 1105, 36, BROWN)
draw_centered("Tháng 11 - 2026", 790, 1105, 36, BROWN)
draw_centered("Tý (23-1h), Dần (3-5h), Mão (5-7h)", 540, 1255, 28, NAVY, bold=False, serif=False, max_width=900)
draw_centered("Ngọ (11-13h), Mùi (13-15h), Dậu (17-19h)", 540, 1300, 28, NAVY, bold=False, serif=False, max_width=900)

# --- Information panels ---
draw_centered("Sự Kiện Sắp Tới", 330, 1422, 30, CREAM)
draw_centered("Ngày Kỷ Mão", 750, 1422, 30, CREAM)
events = [("Thôi Nôi", "135 Ngày"), ("Giỗ Ông Nội", "137 Ngày"), ("Sinh Nhật Tôi", "150 Ngày")]
for i, (title, count) in enumerate(events):
    baseline = 1500 + i * 60
    draw.ellipse((110, baseline - 38, 146, baseline - 2), outline=RED, width=4)
    draw_left(title, 168, baseline, 30, NAVY)
    draw_right(count, 505, baseline, 26, NAVY, bold=False, serif=False)
draw_centered("Tháng Canh Tý", 790, 1502, 32, NAVY)
draw_centered("Năm Bính Ngọ", 790, 1564, 32, NAVY)
draw_centered("Tiết Đông Chí", 790, 1626, 30, RED)

# --- Tet countdown banner ---
draw_centered("Còn 37 ngày nữa tới Tết Nguyên Đán", 540, 1772, 38, CREAM, italic=True, max_width=700)

img.resize((540, 1200), Image.LANCZOS).save(OUT, quality=88)
print("saved", OUT)
