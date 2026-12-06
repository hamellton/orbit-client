#!/usr/bin/env bash
# Item reference (docs/ITEMS.md, docs/items/*.md) from the latest site recon holding the shop pages (scripts/site-recon.sh)
# and the game's English texts.
#   scripts/update-items-doc.sh [recon folder] [resource_items.xml]
set -euo pipefail
cd "$(dirname "$0")/.."
dir="${1:-}"
if [ -z "$dir" ]; then
  for d in local/recon/*/; do
    if ls "$d"*internalDock*.html >/dev/null 2>&1; then dir="$d"; fi
  done
fi
python3 -I tools/items_doc.py "$dir" . ${2:+"$2"}
