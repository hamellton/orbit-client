#!/usr/bin/env bash
# Quest reference docs/QUESTS.md: every client quest by number (titles reference/maps/quest-titles-en.json),
# conditions and rewards from the server (local/quests-seen.json and other copies of it as arguments), the rest from
# reference/quests/research-en.json, NPCs: reference/quests/npc-notes-en.json and reference/maps/npc-maps.json.
#   scripts/update-quest-doc.sh [another quests-seen.json ...]
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -I tools/quest_doc.py "$@"
