#!/usr/bin/env python3
"""Upscales the supplied 270x600 Giấy dó template to 1080x2400 with sharpening and fine paper grain."""
import base64
import io
import os

import numpy as np
from PIL import Image, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSET = os.path.join(ROOT, "app/src/main/assets/wallpapers/giay-do-template.webp.b64")
PREVIEW = os.path.join(ROOT, "design/previews/giay-do-template-hd.jpg")
CROP = os.path.join(ROOT, "design/previews/giay-do-template-hd-crop.jpg")

W, H = 1080, 2400

with open(ASSET, "r") as fh:
    raw = base64.b64decode(fh.read())
img = Image.open(io.BytesIO(raw)).convert("RGB")
print("source size", img.size)

if img.size != (W, H):
    stage = img.resize((W // 2, H // 2), Image.LANCZOS)
    stage = stage.filter(ImageFilter.UnsharpMask(radius=1.2, percent=110, threshold=2))
    upscaled = stage.resize((W, H), Image.LANCZOS)
    upscaled = upscaled.filter(ImageFilter.UnsharpMask(radius=1.8, percent=80, threshold=3))
else:
    upscaled = img

# Fine full-resolution paper grain: restores the print-like crispness the upscaled raster lost.
arr = np.asarray(upscaled).astype(np.float32)
rng = np.random.default_rng(20261231)
fine = rng.normal(0.0, 3.2, size=(H, W, 1)).astype(np.float32)
# Soft fibre streaks: low-frequency noise stretched horizontally.
base = rng.normal(0.0, 1.0, size=(H // 3, W // 24)).astype(np.float32)
streaks = np.asarray(
    Image.fromarray(base, mode="F").resize((W, H), Image.BICUBIC)
).astype(np.float32)[:, :, None] * 2.4
arr = np.clip(arr + fine + streaks, 0, 255).astype(np.uint8)
result = Image.fromarray(arr, mode="RGB")

buf = io.BytesIO()
result.save(buf, format="WEBP", quality=95, method=6)
data = buf.getvalue()
print("upscaled webp bytes", len(data))
with open(ASSET, "w") as fh:
    fh.write(base64.b64encode(data).decode("ascii"))

result.save(PREVIEW, quality=90)
result.crop((60, 700, 1020, 1360)).save(CROP, quality=92)
print("saved", PREVIEW, CROP)
