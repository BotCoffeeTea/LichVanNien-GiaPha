#!/usr/bin/env bash
# Export paper texture SVG masters to WebP for Android resources and design handoff.
# Requires: rsvg-convert (librsvg2-bin), cwebp (webp).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SRC="$ROOT/design/assets/paper"
mkdir -p "$SRC"

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

for name in paper_background paper_card paper_detail; do
  if [ ! -f "$SRC/$name.svg" ]; then
    echo "missing $SRC/$name.svg" >&2
    exit 1
  fi
  rsvg-convert -w 1080 -h 1920 "$SRC/$name.svg" -o "$TMP/$name.png"
  cwebp -quiet -q 82 "$TMP/$name.png" -o "$SRC/$name.webp"
  echo "exported $SRC/$name.webp"
done
