#!/usr/bin/env bash
# Crafting reference docs/CRAFT.md: recipes from the decompiled client (ItemDataProvider.as, the newest in
# reference/decompiled/), names from the game's texts on the CDN, resource sources from reference/craft/sources-en.json.
#   scripts/update-craft-doc.sh [ItemDataProvider.as] [language] [resource_items.xml]
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -I tools/craft_doc.py "$@"
