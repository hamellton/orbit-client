#!/usr/bin/env bash
# Item reference (docs/ITEMS.md, docs/items/*.md) from the latest site recon (scripts/site-recon.sh) and the game's texts.
#   scripts/update-items-doc.sh [recon folder]
set -euo pipefail
cd "$(dirname "$0")/.."
dir="${1:-$(ls -d local/recon/*/ | sort | tail -1)}"
python3 -I tools/items_doc.py "$dir" .
