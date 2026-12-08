#!/usr/bin/env bash
# The release server for the bot's own updates, driven from the development machine (docs/UPDATE.md «The release
# server»). Everything the server needs is in the repository (deploy/release-server/); what belongs to one setup —
# which host, its address, the signing key and the release state — lies in local/release-server/ (never in git).
#
#   scripts/release-server.sh setup <ssh host> <public host or ip> [port]   set up a server (again: checks it)
#   scripts/release-server.sh sync                                           send the code (branch dev) to it
#   scripts/release-server.sh publish <patch|minor|major|X.Y.Z> [commit]     sync, build and publish the next version
#                                                                            (patch: a fix, minor: something new,
#                                                                            major: a big change; default commit: dev)
#   scripts/release-server.sh backup                                         copy the key and state back here
#   scripts/release-server.sh status                                         what is published, the patch watch
#   scripts/release-server.sh open-port                                      open the port in an OCI cloud network (oci CLI)
#   scripts/release-server.sh move <ssh host> <public host or ip> [port]     move to another server (see the doc)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
LOCAL="$ROOT/local/release-server"
CONF="$LOCAL/server.env"
FFDEC_DIR="$(dirname "${FFDEC_JAR:-$HOME/tools/ffdec-26.4.0/ffdec.jar}")"
mkdir -p "$LOCAL/state"
chmod 700 "$LOCAL"
log() { echo "[release-server] $*"; }

load() {
  [ -f "$CONF" ] || { log "no server yet: scripts/release-server.sh setup <ssh host> <public host> [port]"; exit 1; }
  # shellcheck disable=SC1090
  . "$CONF"
}

save_conf() { # host url port
  printf 'SERVER=%s\nURL=%s\nPORT=%s\n' "$1" "$2" "$3" > "$CONF"
}

# the key and the release state, from the server into local/release-server/state
backup_from() {
  ssh "$1" 'cd ~/orbit-build/state && tar czf - key.pem pub.b64 release version commit manifest.json manifest.sig protocol 2>/dev/null || true' \
    | tar xzf - -C "$LOCAL/state"
  chmod 600 "$LOCAL/state/key.pem"
  log "key and state kept in local/release-server/state (version $(cat "$LOCAL/state/version" 2>/dev/null || echo none))"
}

# the address and the key for builds made here (they then update themselves after a patch)
gradle_props() { # url
  local f="$HOME/.gradle/gradle.properties" pub
  pub=$(cat "$LOCAL/state/pub.b64")
  mkdir -p "$HOME/.gradle"
  touch "$f"
  grep -v -E '^orbitUpdate(Url|Key)=' "$f" > "$f.tmp" || true
  printf 'orbitUpdateUrl=%s\norbitUpdateKey=%s\n' "$1" "$pub" >> "$f.tmp"
  mv "$f.tmp" "$f"
}

setup_on() { # host public port
  local host="$1" url="http://$2:$3/orbit/" tmp
  tmp=$(mktemp -d)
  cp "$ROOT"/deploy/release-server/* "$tmp/"
  if [ -f "$LOCAL/state/key.pem" ]; then
    (cd "$LOCAL/state" && COPYFILE_DISABLE=1 tar --no-xattrs -czf "$tmp/state.tgz" -- *)
  fi
  if [ -f "$FFDEC_DIR/ffdec.jar" ]; then
    COPYFILE_DISABLE=1 tar --no-xattrs -czf "$tmp/ffdec.tgz" -C "$(dirname "$FFDEC_DIR")" "$(basename "$FFDEC_DIR")"
  fi
  ssh "$host" 'mkdir -p ~/orbit-build/incoming'
  scp -q "$tmp"/* "$host:orbit-build/incoming/"
  rm -rf "$tmp"
  ssh "$host" "bash ~/orbit-build/incoming/install.sh '$url' '$3'; rm -f ~/orbit-build/incoming/state.tgz"
  sync_to "$host"
  backup_from "$host"
  gradle_props "$url"
  if curl -s -m 10 -o /dev/null "$url"; then
    log "reachable from here: $url"
  else
    log "NOT reachable from here: $url — open port $3 in the cloud's network (open-port does it on OCI)"
  fi
}

sync_to() { # host
  local b
  b=$(mktemp -t orbit).bundle
  git -C "$ROOT" bundle create -q "$b" dev
  scp -q "$b" "$1:orbit-build/code.bundle"
  rm -f "$b"
  ssh "$1" 'cd ~/orbit-build && git -C origin.git fetch -q --force "$HOME/orbit-build/code.bundle" "refs/heads/*:refs/heads/*" && rm code.bundle \
    && { [ -d repo ] || git clone -q origin.git repo; } && git -C repo fetch -q origin && echo "[release-server] code on the server: $(git -C origin.git log --oneline -1 dev)"'
}

publish_on() { # host commit version
  # the builder itself from that commit: a script changed in it runs as changed (not the clone's older copy); its own
  # exit code is the step's (a failed build or test is a failed publish, its reason printed), the log kept on the server
  if ! ssh "$1" "cd ~/orbit-build && . ./env && git -C repo fetch -q origin && git -C repo clean -fq reference/protocol \
    && git -C repo checkout -q -f '$2' || exit 1
    repo/scripts/release.sh publish '$2' '$3' > publish-$3.log 2>&1; rc=\$?
    grep -E '^20[0-9]{2}-' publish-$3.log || true
    if [ \$rc -ne 0 ]; then
      grep -E -A3 'What went wrong|FAILED|rror' publish-$3.log | head -40
      for f in repo/*/build/test-results/test/*.xml; do
        grep -q '<failure' \"\$f\" 2>/dev/null && echo \"failed tests: \$(basename \"\$f\" .xml | sed 's/^TEST-//')\"
      done
      echo \"the whole log: ~/orbit-build/publish-$3.log\"
    fi
    exit \$rc"; then
    log "version $3 NOT published (the builder refused it or its build or tests failed, see above); nothing changed on the server"
    return 1
  fi
}

# the next version after the last published one: patch / minor / major, or a given «X.Y.Z»
next_version() { # kind
  local last ma mi pa
  last=$(cat "$LOCAL/state/version" 2>/dev/null || echo 0.0.0)
  IFS=. read -r ma mi pa <<< "$last"
  case "$1" in
    patch) echo "$ma.$mi.$((pa + 1))" ;;
    minor) echo "$ma.$((mi + 1)).0" ;;
    major) echo "$((ma + 1)).0.0" ;;
    *) echo "$1" ;;
  esac
}

case "${1:-}" in
  setup)
    host="${2:?ssh host}"; public="${3:?public host or ip}"; port="${4:-8080}"
    save_conf "$host" "http://$public:$port/orbit/" "$port"
    setup_on "$host" "$public" "$port"
    ;;
  sync)
    load; sync_to "$SERVER"
    ;;
  publish)
    load
    backup_from "$SERVER" >/dev/null # the last version, a patch one made by the timer too
    version=$(next_version "${2:?patch, minor, major or X.Y.Z}")
    commit="${3:-$(git -C "$ROOT" rev-parse dev)}"
    sync_to "$SERVER"
    publish_on "$SERVER" "$commit" "$version"
    backup_from "$SERVER"
    ;;
  backup)
    load; backup_from "$SERVER"
    ;;
  status)
    load
    echo "server $SERVER, $URL"
    curl -s -m 10 "${URL}manifest.json" || echo "(no manifest)"
    ssh "$SERVER" 'systemctl list-timers orbit-release-watch.timer --no-pager | sed -n 2p; tail -2 ~/orbit-build/state/watch.log 2>/dev/null'
    ;;
  open-port)
    load
    command -v oci >/dev/null || { log "no oci CLI here: open TCP $PORT in the cloud's console"; exit 1; }
    ip=$(echo "$URL" | sed -E 's|^https?://([^:/]+).*|\1|')
    t=$(grep -m1 '^tenancy' ~/.oci/config | cut -d= -f2 | tr -d ' ')
    for inst in $(oci compute instance list --compartment-id "$t" --lifecycle-state RUNNING --query 'data[].id' --raw-output | tr -d '[]",'); do
      vnic=$(oci compute instance list-vnics --instance-id "$inst" --query "data[?\"public-ip\"=='$ip'] | [0]" 2>/dev/null || true)
      [ -n "$vnic" ] && [ "$vnic" != "null" ] || continue
      subnet=$(echo "$vnic" | python3 -c 'import json,sys; print(json.load(sys.stdin)["subnet-id"])')
      for sl in $(oci network subnet get --subnet-id "$subnet" --query 'data."security-list-ids"' --raw-output | tr -d '[]",'); do
        rules=$(mktemp)
        oci network security-list get --security-list-id "$sl" --query 'data."ingress-security-rules"' > "$rules"
        if python3 - "$rules" "$PORT" <<'EOF'
import json, sys
r = json.load(open(sys.argv[1])); port = int(sys.argv[2])
if any((x.get("tcp-options") or {}).get("destination-port-range", {}).get("min") == port for x in r):
    sys.exit(1)
r.append({"protocol": "6", "source": "0.0.0.0/0", "source-type": "CIDR_BLOCK", "is-stateless": False,
          "description": "bot releases (static files)", "tcp-options": {"destination-port-range": {"min": port, "max": port}}})
json.dump(r, open(sys.argv[1], "w"))
EOF
        then
          oci network security-list update --security-list-id "$sl" --ingress-security-rules "file://$rules" --force >/dev/null
          log "port $PORT opened in the cloud network"
        else
          log "port $PORT already open in the cloud network"
        fi
        rm -f "$rules"
      done
    done
    ;;
  move)
    load
    old="$SERVER"; oldurl="$URL"
    host="${2:?new ssh host}"; public="${3:?new public host or ip}"; port="${4:-8080}"
    # 1. the newest key and state from the old server, when it still answers
    if ssh -o ConnectTimeout=10 "$old" true 2>/dev/null; then backup_from "$old"; else log "old server unreachable: the local copy is used"; fi
    # 2. the new server with the same key
    save_conf "$host" "http://$public:$port/orbit/" "$port"
    setup_on "$host" "$public" "$port"
    # 3. the current release's code again, built for the new address
    commit=$(cat "$LOCAL/state/commit")
    publish_on "$host" "$commit" "$(next_version patch)"
    backup_from "$host"
    # 4. that release also on the old server: the bots still asking there take it and ask the new server from then on
    if ssh -o ConnectTimeout=10 "$old" true 2>/dev/null; then
      n=$(cat "$LOCAL/state/release")
      tmp=$(mktemp -d)
      scp -q "$host:/srv/orbit-updates/orbit/orbit-$n.zip" "$host:/srv/orbit-updates/orbit/manifest.json" \
        "$host:/srv/orbit-updates/orbit/manifest.sig" "$tmp/"
      scp -q "$tmp/orbit-$n.zip" "$old:/srv/orbit-updates/orbit/orbit-$n.zip"
      scp -q "$tmp/manifest.sig" "$old:/srv/orbit-updates/orbit/manifest.sig"
      scp -q "$tmp/manifest.json" "$old:/srv/orbit-updates/orbit/manifest.json"
      rm -rf "$tmp"
      # the old server publishes nothing more by itself
      ssh "$old" 'sudo systemctl disable -q --now orbit-release-watch.timer' || true
      log "release $n is on both servers; keep the old one ($oldurl) serving until every bot has updated"
    else
      log "old server unreachable: bots that still ask it must get one release by hand (docs/UPDATE.md)"
    fi
    ;;
  *)
    sed -n '2,13p' "$0"; exit 2
    ;;
esac
