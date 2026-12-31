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
sx, sy = 1080 / w, 2400 / h

arr = np.asarray(img).astype(np.int16)
r, g, b = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2]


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
                    x0 = min(x0, cx)
                    x1 = max(x1, cx)
                    y0 = min(y0, cy)
                    y1 = max(y1, cy)
                    for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
                        if 0 <= ny < rows and 0 <= nx < cols and mask[ny, nx] and not seen[ny, nx]:
                            seen[ny, nx] = True
                            q.append((ny, nx))
                if area >= min_area:
                    out.append((area, x0, y0, x1, y1))
    out.sort(reverse=True)
    return out


red = (r > 120) & (g < 90) & (b < 80)
navy = (r < 80) & (g < 100) & (b > 50) & (b > r + 10)

print("red components (1080x2400):")
for area, x0, y0, x1, y1 in components(red)[:12]:
    print(f"  area={area:7d}  x={x0 * sx:6.1f}..{x1 * sx:6.1f}  y={y0 * sy:6.1f}..{y1 * sy:6.1f}")
print("navy components (1080x2400):")
for area, x0, y0, x1, y1 in components(navy)[:12]:
    print(f"  area={area:7d}  x={x0 * sx:6.1f}..{x1 * sx:6.1f}  y={y0 * sy:6.1f}..{y1 * sy:6.1f}")

# Dark-ish ink (brown frame / ornaments) after ignoring paper colours.
lum = 0.299 * r + 0.587 * g + 0.114 * b
ink = lum < 150

print("horizontal ink runs by row (y, longest run x0..x1):")
last_printed = -10
for y in range(h):
    row = ink[y]
    if row.sum() < w * 0.30:
        continue
    xs = np.where(row)[0]
    if y - last_printed < 3:
        continue
    last_printed = y
    print(f"  y={y * sy:6.1f}  n={int(row.sum()):3d}  x={xs.min() * sx:6.1f}..{xs.max() * sx:6.1f}")

print("vertical ink runs by column (x, longest run y0..y1):")
last_printed = -10
for x in range(w):
    col = ink[:, x]
    if col.sum() < h * 0.12:
        continue
    ys = np.where(col)[0]
    if x - last_printed < 3:
        continue
    last_printed = x
    print(f"  x={x * sx:6.1f}  n={int(col.sum()):3d}  y={ys.min() * sy:6.1f}..{ys.max() * sy:6.1f}")
