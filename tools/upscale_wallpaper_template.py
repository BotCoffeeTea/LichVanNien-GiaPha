#!/usr/bin/env python3
"""Upscales the supplied 270x600 Giấy dó template to 1080x2400 using EDSR super-resolution,
then adds a light unsharp pass and fine paper grain so its crispness approaches the live text."""
import base64
import io
import os

import cv2
import numpy as np
from PIL import Image, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSET = os.path.join(ROOT, "app/src/main/assets/wallpapers/giay-do-template.webp.b64")
PREVIEW = os.path.join(ROOT, "design/previews/giay-do-template-hd.jpg")
CROP = os.path.join(ROOT, "design/previews/giay-do-template-hd-crop.jpg")
MODEL = os.environ.get("EDSR_MODEL", "/tmp/EDSR_x4.pb")
SRC = os.environ.get("SOURCE_B64", ASSET)

W, H = 1080, 2400

with open(SRC, "r") as fh:
    raw = base64.b64decode(fh.read())
img = Image.open(io.BytesIO(raw)).convert("RGB")
print("source size", img.size)

sr = cv2.dnn_superres.DnnSuperResImpl_create()
sr.readModel(MODEL)
sr.setModel("edsr", 4)
bgr = cv2.cvtColor(np.asarray(img), cv2.COLOR_RGB2BGR)
upsampled = sr.upsample(bgr)
upscaled = Image.fromarray(cv2.cvtColor(upsampled, cv2.COLOR_BGR2RGB))
if upscaled.size != (W, H):
    upscaled = upscaled.resize((W, H), Image.LANCZOS)

# Sharpening: EDSR reconstructs clean edges but tends to look slightly soft at 100%.
upscaled = upscaled.filter(ImageFilter.UnsharpMask(radius=1.1, percent=140, threshold=1))
upscaled = upscaled.filter(ImageFilter.UnsharpMask(radius=2.0, percent=45, threshold=3))

# Fine full-resolution paper grain: restores the print-like crispness of real paper stock.
arr = np.asarray(upscaled).astype(np.float32)
rng = np.random.default_rng(20261231)
fine = rng.normal(0.0, 3.0, size=(H, W, 1)).astype(np.float32)
base = rng.normal(0.0, 1.0, size=(H // 3, W // 24)).astype(np.float32)
streaks = np.asarray(
    Image.fromarray(base, mode="F").resize((W, H), Image.BICUBIC)
).astype(np.float32)[:, :, None] * 2.2
arr = np.clip(arr + fine + streaks, 0, 255).astype(np.uint8)
result = Image.fromarray(arr, mode="RGB")

buf = io.BytesIO()
result.save(buf, format="WEBP", quality=92, method=6)
data = buf.getvalue()
print("upscaled webp bytes", len(data))
with open(ASSET, "w") as fh:
    fh.write(base64.b64encode(data).decode("ascii"))

result.save(PREVIEW, quality=90)
result.crop((60, 700, 1020, 1360)).save(CROP, quality=92)
print("saved", PREVIEW, CROP)
