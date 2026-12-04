#!/usr/bin/env bash
# Refreshes the NPC table (number -> name) from the client after a game patch. Details: tools/update_npcs.py
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
exec python3 -I tools/update_npcs.py "$@"
