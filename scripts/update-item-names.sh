#!/usr/bin/env bash
# Item names from the game's texts (resource_items.xml on the CDN) → reference/maps/item-names-ru.json.
#   scripts/update-item-names.sh [language]
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -I tools/update_item_names.py "${1:-ru}"
