#!/usr/bin/env bash
# Refreshes the map data (sizes, types) from the client after a game patch. Details: tools/update_maps.py
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
exec python3 -I tools/update_maps.py "$@"
