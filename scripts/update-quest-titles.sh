#!/usr/bin/env bash
# Quest titles from the game's texts (resource_quest.xml on the CDN) → reference/maps/quest-titles-ru.json.
#   scripts/update-quest-titles.sh [language]
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -I tools/update_quest_titles.py "${1:-ru}"
