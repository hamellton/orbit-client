#!/usr/bin/env bash
# Sets up (or checks) the release server on an Ubuntu host (docs/UPDATE.md «The release server»). Run on the server
# by scripts/release-server.sh, which first uploads this folder to ~/orbit-build/incoming/ with, when it has them,
# ffdec.tgz (the decompiler) and state.tgz (the signing key and the release state). Safe to run again.
#
#   install.sh <public url> <port>
set -euo pipefail
URL="${1:?public url, e.g. http://host:8080/orbit/}"
PORT="${2:?port}"
B="$HOME/orbit-build"
IN="$B/incoming"
WEB=/srv/orbit-updates
log() { echo "[install] $*"; }

# 1. packages; needrestart only lists what it would restart: a restarted service (a virtual screen) must never take the
#    bots down with it
export DEBIAN_FRONTEND=noninteractive NEEDRESTART_MODE=l NEEDRESTART_SUSPEND=1
need=()
for p in nginx git openssl python3 openjdk-21-jdk-headless iptables-persistent; do
  dpkg -s "$p" >/dev/null 2>&1 || need+=("$p")
done
if [ ${#need[@]} -gt 0 ]; then
  log "installing ${need[*]}"
  sudo -E apt-get update -q >/dev/null
  sudo -E apt-get install -y -q "${need[@]}" >/dev/null
fi
JAVA_HOME="/usr/lib/jvm/java-21-openjdk-$(dpkg --print-architecture)"
[ -x "$JAVA_HOME/bin/javac" ] || { log "no JDK 21 in $JAVA_HOME"; exit 1; }

# 2. folders: the builder's state, the code (a bare repository the code is pushed into as a bundle, and its clone)
mkdir -p "$B/state/protocol" "$HOME/tools"
sudo mkdir -p "$WEB/orbit"
sudo chown -R "$USER:$USER" "$WEB"
if [ ! -d "$B/origin.git" ]; then
  git init -q --bare "$B/origin.git"
  git -C "$B/origin.git" symbolic-ref HEAD refs/heads/dev
fi

# 3. the signing key and the release state: brought along (a move keeps the bots' trust), else a new key
if [ -f "$IN/state.tgz" ]; then
  here=$(cat "$B/state/release" 2>/dev/null || echo 0)
  brought=$(tar xzf "$IN/state.tgz" -O release 2>/dev/null || echo 0)
  if [ -f "$B/state/key.pem" ] && ! tar xzf "$IN/state.tgz" -O key.pem | cmp -s - "$B/state/key.pem"; then
    log "this server has another signing key — kept; remove $B/state/key.pem to take the brought one"
  elif [ -f "$B/state/key.pem" ] && [ "$brought" -lt "$here" ]; then
    log "this server's release state is newer (release $here, brought $brought) — kept"
  else
    tar xzf "$IN/state.tgz" -C "$B/state"
    log "signing key and release state taken (version $(cat "$B/state/version" 2>/dev/null || echo none))"
  fi
fi
if [ ! -f "$B/state/key.pem" ]; then
  openssl genpkey -algorithm ed25519 -out "$B/state/key.pem"
  log "new signing key made — builds before it will not trust this server's releases"
fi
chmod 600 "$B/state/key.pem"
openssl pkey -in "$B/state/key.pem" -pubout -outform DER | base64 -w0 > "$B/state/pub.b64"

# 4. the decompiler for the protocol update after a patch
if [ -f "$IN/ffdec.tgz" ]; then
  tar xzf "$IN/ffdec.tgz" -C "$HOME/tools" 2>/dev/null
fi
FFDEC=$(ls -d "$HOME"/tools/ffdec-*/ffdec.jar 2>/dev/null | sort | tail -1 || true)
[ -n "$FFDEC" ] || log "no ffdec.jar in ~/tools: the patch watch cannot regenerate the protocol"

# 5. the builder's environment (scripts/release.sh reads it)
cat > "$B/env" <<EOF
export ORBIT_RELEASE_HOME=$B/state
export ORBIT_RELEASE_WEB=$WEB/orbit
export ORBIT_UPDATE_URL=$URL
export FFDEC_JAR=$FFDEC
export JAVA_HOME=$JAVA_HOME
EOF

# 6. nginx serves the folder on the port
sed -e "s|@PORT@|$PORT|g" -e "s|@WEB@|$WEB|g" "$IN/nginx-orbit-updates.conf" | sudo tee /etc/nginx/sites-available/orbit-updates >/dev/null
sudo ln -sf /etc/nginx/sites-available/orbit-updates /etc/nginx/sites-enabled/orbit-updates
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t -q
sudo systemctl enable -q --now nginx
sudo systemctl reload nginx

# 7. the host's own firewall (a cloud's network rules are opened apart: scripts/release-server.sh open-port)
if ! sudo iptables -C INPUT -p tcp -m state --state NEW -m tcp --dport "$PORT" -j ACCEPT 2>/dev/null; then
  pos=$(sudo iptables -S INPUT | grep -n -- '-j REJECT' | head -1 | cut -d: -f1 || true)
  if [ -n "$pos" ]; then
    sudo iptables -I INPUT "$((pos - 1))" -p tcp -m state --state NEW -m tcp --dport "$PORT" -j ACCEPT
  else
    sudo iptables -A INPUT -p tcp -m state --state NEW -m tcp --dport "$PORT" -j ACCEPT
  fi
  sudo netfilter-persistent save >/dev/null 2>&1 || true
  log "port $PORT opened in the host firewall"
fi

# 8. the patch watch every 10 minutes
for u in orbit-release-watch.service orbit-release-watch.timer; do
  sed -e "s|@USER@|$USER|g" -e "s|@HOME@|$HOME|g" "$IN/$u" | sudo tee "/etc/systemd/system/$u" >/dev/null
done
sudo systemctl daemon-reload
sudo systemctl enable -q --now orbit-release-watch.timer

curl -s -o /dev/null -w "[install] served locally: HTTP %{http_code} for /orbit/manifest.json\n" "http://127.0.0.1:$PORT/orbit/manifest.json" || true
log "done; public key $(cat "$B/state/pub.b64")"
