#!/usr/bin/env python3
"""One-off probe: report exact panel geometry of the supplied Giay Do template."""
import base64
import io

import numpy as np
from PIL import Image

with open("app/src/main/assets/wallpapers/giay-do-template.webp.b64", "r") as fh:
    data = base64.b64decode(fh.read())
img = Image.open(io.BytesIO(data)).convert("RGB")
w, h = img.size
sx, sy = 1080 / w, 2400 / h
print(f"template size: {w}x{h}")
arr = np.asarray(img).astype(np.int16)
r, g, b = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2]
lum = 0.299 * r + 0.587 * g + 0.114 * b
red = (r > 110) & (g < 90) & (b < 85)
navy = (b > r + 15) & (b > 45) & (lum < 120)
ink = lum < 140


def bbox(mask, y0, y1, x0=0, x1=None):
    x1 = w if x1 is None else x1
    sub = mask[int(y0 / sy):int(y1 / sy), int(x0 / sx):int(x1 / sx)]
    ys, xs = np.where(sub)
    if len(xs) == 0:
        return None
    return (
        int(x0 + xs.min() * sx), int(x0 + xs.max() * sx),
        int(y0 + ys.min() * sy), int(y0 + ys.max() * sy),
    )


def show(label, box):
    print(f"{label}: {box}")


show("red plaque", bbox(red, 660, 840))
show("red banner", bbox(red, 1680, 1840))
show("navy left", bbox(navy, 1350, 1500, 0, 540))
show("navy right", bbox(navy, 1350, 1500, 540, 1080))

print("frame horizontal lines (rows with >45% ink in x 80..1000):")
rows = []
for y in range(int(740 / sy), int(1400 / sy)):
    seg = ink[y, int(80 / sx):int(1000 / sx)]
    if seg.mean() > 0.45:
        rows.append(int(y * sy))
print(" ", rows)

print("vertical ink lines (cols with >30% ink):")
for label, y0, y1 in (("frame", 760, 1330), ("lower", 1390, 1720)):
    cols = []
    for x in range(w):
        seg = ink[int(y0 / sy):int(y1 / sy), x]
        if seg.mean() > 0.30:
            cols.append(int(x * sx))
    print(f"  {label}: {cols}")

print("medallion ink rows near centre (y 1100..1280, x 460..620):")
for y in range(int(1100 / sy), int(1280 / sy)):
    seg = ink[y, int(460 / sx):int(620 / sx)]
    if seg.sum() > 0:
        xs = np.where(seg)[0]
        if len(xs) > 4:
            print(f"  y={int(y * sy)} z={int(460 + xs.min() * sx)}..{int(460 + xs.max() * sx)} n={len(xs)}")
