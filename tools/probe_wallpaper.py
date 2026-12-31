#!/usr/bin/env python3
"""One-off probe: report panel bounding boxes in the supplied Giay Do wallpaper template."""
import base64
import io

import numpy as np
from PIL import Image

with open("app/src/main/assets/wallpapers/giay-do-template.webp.b64", "r") as fh:
    data = base64.b64decode(fh.read())
img = Image.open(io.BytesIO(data)).convert("RGB")
w, h = img.size
print(f"template size: {w}x{h}")

arr = np.asarray(img).astype(np.int16)
r, g, b = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2]

red = (r > 120) & (g < 90) & (b < 80)
navy = (r < 70) & (g < 95) & (b > 50) & (b > r + 15)


def components(mask, min_area=400):
    from collections import deque

    seen = np.zeros(mask.shape, dtype=bool)
    out = []
    rows, cols = mask.shape
    for y in range(rows):
        for x in range(cols):
            if mask[y, x] and not seen[y, x]:
                q = deque([(y, x)])
                seen[y, x] = True
                x0 = x1 = x
                y0 = y1 = y
                area = 0
                while q:
                    cy, cx = q.popleft()
                    area += 1
                    if cx < x0:
                        x0 = cx
                    if cx > x1:
                        x1 = cx
                    if cy < y0:
                        y0 = cy
                    if cy > y1:
                        y1 = cy
                    for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
                        if 0 <= ny < rows and 0 <= nx < cols and mask[ny, nx] and not seen[ny, nx]:
                            seen[ny, nx] = True
                            q.append((ny, nx))
                if area >= min_area:
                    out.append((area, x0, y0, x1, y1))
    out.sort(reverse=True)
    return out


sx, sy = 1080 / w, 2400 / h
print("red components (area, x0,y0,x1,y1 in 1080x2400):")
for area, x0, y0, x1, y1 in components(red)[:12]:
    print(f"  area={area:7d}  x={x0 * sx:6.1f}..{x1 * sx:6.1f}  y={y0 * sy:6.1f}..{y1 * sy:6.1f}")

print("navy components (area, x0,y0,x1,y1 in 1080x2400):")
for area, x0, y0, x1, y1 in components(navy)[:12]:
    print(f"  area={area:7d}  x={x0 * sx:6.1f}..{x1 * sx:6.1f}  y={y0 * sy:6.1f}..{y1 * sy:6.1f}")

# Horizontal dark lines of the frame: rows where a long span is dark brown.
brown = (r < 140) & (g < 110) & (b < 90)
row_counts = brown.sum(axis=1)
print("rows with long dark horizontal runs (y in 2400, count):")
for y in range(0, h, max(1, h // 600)):
    if row_counts[y] > w * 0.35:
        print(f"  y={y * sy:6.1f}  count={int(row_counts[y])}")

col_counts = brown.sum(axis=0)
print("columns with long dark vertical runs (x in 1080, count):")
for x in range(0, w, max(1, w // 600)):
    if col_counts[x] > h * 0.25:
        print(f"  x={x * sx:6.1f}  count={int(col_counts[x])}")
