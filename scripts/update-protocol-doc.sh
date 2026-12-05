#!/usr/bin/env bash
# Regenerates the game protocol reference docs/api/protocol/ (index, requests, commands, modules, other, constants,
# schema.json) from reference/protocol/ (newest build) and, when recordings/ exist, counts the packets seen live.
# Run after scripts/update-protocol.sh. Needs JDK 21. Reads recordings/ locally only; writes no personal data
# (packet type names and counts only).
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21 2>/dev/null || true)}"
seen=""
if [ -d recordings ] && ls recordings/*.dorec recordings/*/*.dorec >/dev/null 2>&1; then
  ./gradlew -q :protocol:testFixturesClasses :protocol:classes :net:classes
  tmp="$(mktemp -d)"
  cp="protocol/build/classes/java/main:protocol/build/classes/java/testFixtures:net/build/classes/java/main:$(find ~/.gradle/caches -name 'lz4-java*.jar' | head -1)"
  "$JAVA_HOME/bin/javac" -d "$tmp" -cp "$cp" tools/ProtocolSeen.java
  "$JAVA_HOME/bin/java" -cp "$tmp:$cp" ProtocolSeen recordings > "$tmp/seen.tsv"
  seen="$tmp/seen.tsv"
fi
python3 tools/protocol_doc.py ${seen:+"$seen"}
