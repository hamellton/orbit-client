#!/usr/bin/env bash
# The release builder for the bot's own updates (docs/UPDATE.md). Runs on the always-on build machine.
#
#   scripts/release.sh publish <commit> <version>   build <commit> as version <version> («major.minor.patch», higher
#                                                    than the last one) and publish it
#   scripts/release.sh watch              after a game patch: regenerate the protocol and publish the current
#                                         release's commit again with it as the next patch version (1.2.0 → 1.2.1);
#                                         nothing when the new client build keeps the same protocol hash
#                                         (run every 10 minutes by a timer)
#
# Environment (the machine's own, never in the repository):
#   ORBIT_RELEASE_HOME   state folder: release number, commit, generated protocol files, the private key
#                        (key.pem, Ed25519) and pub.b64 (its public key, X.509 base64)
#   ORBIT_RELEASE_WEB    the folder served over HTTP: manifest.json, manifest.sig, orbit-<n>.zip
#   ORBIT_UPDATE_URL     the address of ORBIT_RELEASE_WEB as the bots see it
#   FFDEC_JAR, JAVA_HOME as for scripts/update-protocol.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
: "${ORBIT_RELEASE_HOME:?}" "${ORBIT_RELEASE_WEB:?}" "${ORBIT_UPDATE_URL:?}"
STATE="$ORBIT_RELEASE_HOME"
mkdir -p "$STATE/protocol" "$ORBIT_RELEASE_WEB"
exec 9>"$STATE/lock"
flock -n 9 || { echo "another release run is busy"; exit 0; }
log() { echo "$(date -u '+%F %T') $*"; }

checkout() {
  cd "$ROOT"
  git fetch -q origin
  git clean -fq reference/protocol
  git checkout -q -f "$1"
  # protocol files generated here after a patch, missing from that commit
  for f in "$STATE"/protocol/*.json; do
    [ -e "$f" ] || continue
    [ -e "reference/protocol/$(basename "$f")" ] || cp "$f" reference/protocol/
  done
}

# 0 when $1 is a version «major.minor.patch» higher than $2 (or $2 is empty)
higher() {
  [[ "$1" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || return 1
  [ -z "$2" ] && return 0
  local a b
  IFS=. read -r -a a <<< "$1"
  IFS=. read -r -a b <<< "$2"
  for i in 0 1 2; do
    [ "${a[$i]}" -gt "${b[$i]}" ] && return 0
    [ "${a[$i]}" -lt "${b[$i]}" ] && return 1
  done
  return 1
}

build_and_publish() {
  local commit="$1" version="$2" n sha zip hash size last
  last=$(cat "$STATE/version" 2>/dev/null || true)
  if ! higher "$version" "$last"; then
    log "version «$version» is not a «major.minor.patch» higher than the last one «$last»"
    exit 1
  fi
  # the hidden sequence number decides what is newer; the version is what people see
  n=$(( $(cat "$STATE/release" 2>/dev/null || echo 0) + 1 ))
  sha=$(git -C "$ROOT" rev-parse "$commit")
  checkout "$sha"
  log "building version $version (sequence $n) from ${sha:0:8}"
  cd "$ROOT"
  nice -n 19 ./gradlew --no-daemon -q clean :protocol:test :game:test :app:distZip \
    -PorbitRelease="$n" -PorbitVersion="$version" -PorbitCommit="$sha" -PorbitUpdateUrl="$ORBIT_UPDATE_URL" -PorbitUpdateKey="$(cat "$STATE/pub.b64")"
  hash=$(sed -n 's/.*VERSION_HASH = "\([0-9a-f]*\)".*/\1/p' \
    protocol/build/generated/sources/protocol/java/orbit/protocol/gen/ProtocolVersion.java)
  [ -n "$hash" ] || { log "no protocol hash in the build"; exit 1; }
  zip="orbit-$n.zip"
  cp app/build/distributions/orbit-0.1.0.zip "$ORBIT_RELEASE_WEB/$zip.part"
  mv "$ORBIT_RELEASE_WEB/$zip.part" "$ORBIT_RELEASE_WEB/$zip"
  size=$(stat -c %s "$ORBIT_RELEASE_WEB/$zip")
  printf '{"release":%d,"version":"%s","commit":"%s","protocolHash":"%s","zip":"%s","sha256":"%s","size":%d,"committed":%d}\n' \
    "$n" "$version" "$sha" "$hash" "$zip" "$(sha256sum "$ORBIT_RELEASE_WEB/$zip" | cut -d' ' -f1)" "$size" \
    "$(git -C "$ROOT" log -1 --format=%ct "$sha")" > "$STATE/manifest.json"
  openssl pkeyutl -sign -rawin -inkey "$STATE/key.pem" -in "$STATE/manifest.json" -out "$STATE/manifest.sig"
  cp "$STATE/manifest.sig" "$ORBIT_RELEASE_WEB/manifest.sig.part"
  cp "$STATE/manifest.json" "$ORBIT_RELEASE_WEB/manifest.json.part"
  mv "$ORBIT_RELEASE_WEB/manifest.sig.part" "$ORBIT_RELEASE_WEB/manifest.sig"
  mv "$ORBIT_RELEASE_WEB/manifest.json.part" "$ORBIT_RELEASE_WEB/manifest.json"
  echo "$n" > "$STATE/release"
  echo "$version" > "$STATE/version"
  echo "$sha" > "$STATE/commit"
  # the three newest archives stay
  ls -1t "$ORBIT_RELEASE_WEB"/orbit-*.zip | tail -n +4 | xargs -r rm -f
  log "published version $version (sequence $n, ${sha:0:8}, protocol $hash)"
}

case "${1:-}" in
  publish)
    build_and_publish "${2:?commit}" "${3:?version, e.g. 1.2.0}"
    ;;
  watch)
    commit=$(cat "$STATE/commit" 2>/dev/null || true)
    [ -n "$commit" ] || { log "no release yet"; exit 0; }
    checkout "$commit"
    before=$(ls reference/protocol)
    python3 -I tools/update_protocol.py --skip-build > "$STATE/watch.log" 2>&1 || { log "protocol update failed"; tail -5 "$STATE/watch.log"; exit 1; }
    after=$(ls reference/protocol)
    if [ "$before" = "$after" ]; then
      exit 0
    fi
    for f in $(comm -13 <(echo "$before") <(echo "$after")); do cp "reference/protocol/$f" "$STATE/protocol/"; done
    log "game patch: new protocol files $(comm -13 <(echo "$before") <(echo "$after") | tr '\n' ' ')"
    # a new client build with the same packets (the same versionHash) needs no release: every bot would log out and
    # restart for nothing (2026-12-11: 1.0.4 and 1.0.10 were such, the second restarted an account stopped by hand)
    meta=$(ls -1 reference/protocol/meta-*.json | sort | tail -1)
    newhash=$(python3 -I -c 'import json,sys; print(json.load(open(sys.argv[1]))["versionHash"])' "$meta")
    oldhash=$(python3 -I -c 'import json,sys; print(json.load(open(sys.argv[1])).get("protocolHash",""))' "$STATE/manifest.json" 2>/dev/null || true)
    if [ -n "$newhash" ] && [ "$newhash" = "$oldhash" ]; then
      log "the same protocol ($newhash) in the new client build: no release"
      exit 0
    fi
    last=$(cat "$STATE/version" 2>/dev/null || echo 0.0.0)
    IFS=. read -r ma mi pa <<< "$last"
    build_and_publish "$commit" "$ma.$mi.$((pa + 1))"
    ;;
  *)
    sed -n '2,15p' "$0"; exit 2
    ;;
esac
