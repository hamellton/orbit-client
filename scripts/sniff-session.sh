#!/usr/bin/env bash
# Starts the sniffer and the official DarkOrbit client through it (macOS).
#
#   scripts/sniff-session.sh [--observe] [path to DarkOrbit Client.app]
#
# The sniffer writes its log to logs/sniffer.log and session recordings to recordings/.
# --observe: the bot window (orbit observe) is started instead of the sniffer — the minimap is built from the traffic
# of the official client, so it can be compared with the game; recordings are written the same way.
# Close the client to stop the sniffer.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OBSERVE=0
if [[ "${1:-}" == "--observe" ]]; then
  OBSERVE=1
  shift
fi
APP="${1:-$ROOT/../DO Client/DarkOrbit Client.app}"
PORT="${SNIFFER_PORT:-1080}"
# Game servers of cluster 22 (GE1): one IP, ports 6001-6007. Resolved via public DNS so a
# hosts-file redirect cannot make the sniffer connect to itself.
GAME_HOST="${GAME_HOST:-gameserver-22-01-public.prod.darkorbit.com}"
GAME_PORTS="${GAME_PORTS:-6001-6007}"
GAME_IP="${GAME_IP:-$(dig +short @1.1.1.1 "$GAME_HOST" | tail -1)}"
[[ -n "$GAME_IP" ]] || { echo "Could not resolve the IP of the game server $GAME_HOST" >&2; exit 1; }

JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null)" || {
  echo "Java 21 not found. Install Temurin 21." >&2; exit 1; }
export JAVA_HOME

cd "$ROOT"
if [[ "$OBSERVE" == 1 ]]; then
  ./gradlew -q :app:installDist
  SNIFFER_CMD=(app/build/install/orbit/bin/orbit observe)
else
  ./gradlew -q :sniffer:installDist
  SNIFFER_CMD=(sniffer/build/install/sniffer/bin/sniffer)
fi
mkdir -p logs

if lsof -nP -iTCP:"$PORT" -sTCP:LISTEN >/dev/null 2>&1; then
  echo "Port $PORT is already in use — assuming the sniffer is already running."
  SNIFFER_PID=""
else
  "${SNIFFER_CMD[@]}" --port "$PORT" --direct "$GAME_IP:$GAME_PORTS" &
  SNIFFER_PID=$!
  # stop the sniffer on Ctrl+C or any exit, not only after the client closes
  trap 'kill "$SNIFFER_PID" 2>/dev/null || true' EXIT INT TERM
  sleep 2
fi

echo "Starting the client: site via socks5://127.0.0.1:$PORT, game via 127.0.0.1:$GAME_PORTS → $GAME_IP"
# Terminals inside VSCode/Electron apps inherit ELECTRON_RUN_AS_NODE=1, which turns the
# client into a plain Node process that rejects Chromium switches.
env -u ELECTRON_RUN_AS_NODE "$APP/Contents/MacOS/DarkOrbit Client" \
  --proxy-server="socks5://127.0.0.1:$PORT" \
  --proxy-bypass-list="<-loopback>" \
  --host-resolver-rules="MAP *.prod.darkorbit.com 127.0.0.1" || true

echo "Done. Recordings: $ROOT/recordings"
