#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source_font="${1:-/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc}"
font_number="${2:-2}"
output_font="$repo_root/demoShared/src/commonMain/composeResources/font/nativeui_demo_regular.otf"
text_file="$(mktemp)"
output_temp="$(mktemp --suffix=.otf)"
trap 'rm -f "$text_file" "$output_temp"' EXIT

printf '%s\n' ' !"#$%&'\''()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\]^_`abcdefghijklmnopqrstuvwxyz{|}~' > "$text_file"
while IFS= read -r -d '' source_file; do
    case "$source_file" in
        *.kt|*.json|*.html|*.md|*.txt) cat "$source_file" >> "$text_file" ;;
    esac
done < <(
    rg --files -0 \
        "$repo_root/demoShared/src/commonMain" \
        "$repo_root/nativeui/src/commonMain" \
        "$repo_root/webDemo/src/wasmJsMain" \
        | sort -z
)

python3 -m fontTools.subset "$source_font" \
    --font-number="$font_number" \
    --output-file="$output_temp" \
    --text-file="$text_file" \
    --unicodes='U+0020-024F,U+2000-206F,U+20A0-20CF,U+2100-214F,U+2190-22FF,U+2460-26FF,U+3000-303F,U+FF01-FF60' \
    --layout-features='*' \
    --name-IDs='*' \
    --name-languages='*' \
    --notdef-glyph \
    --notdef-outline \
    --recommended-glyphs \
    --no-hinting

python3 - "$output_temp" <<'PY'
from fontTools.ttLib import TTFont
import sys

font_path = sys.argv[1]
font = TTFont(font_path, recalcTimestamp=False)
name_table = font["name"]
values = {
    0: "Copyright 2010-2012 Google Corporation",
    1: "NativeUI Demo Sans",
    2: "Regular",
    3: "NativeUI Demo Sans Regular 2026-07-13",
    4: "NativeUI Demo Sans Regular",
    5: "Version 1.000; NativeUI demo subset 2026-07-13",
    6: "NativeUIDemoSans-Regular",
    13: "This Font Software is licensed under the SIL Open Font License, Version 1.1.",
    14: "https://openfontlicense.org",
    16: "NativeUI Demo Sans",
    17: "Regular",
}
for name_id in values:
    name_table.removeNames(nameID=name_id)
for name_id, value in values.items():
    name_table.setName(value, name_id, 3, 1, 0x409)
    name_table.setName(value, name_id, 1, 0, 0)
font.save(font_path)
PY

install -m 0644 "$output_temp" "$output_font"
sha256sum "$output_font"
