#!/usr/bin/env bash
# Hard rules 1–4 of CLAUDE.md (see tools/check_neutral.py): exits 1 and lists every finding.
#   scripts/check-neutral.sh [--staged | <paths…>]
cd "$(dirname "$0")/.." || exit 2
exec python3 tools/check_neutral.py "$@"
