#!/usr/bin/env bash
# Read-only site recon (docs/LEVELING.md): shop, auction, the account's hangars → local/recon/<date>-<account>/.
# Buys and installs nothing. The master password is asked in the terminal (or ORBIT_MASTER_PASSWORD).
#   scripts/site-recon.sh [account] [page …]
# Works with the build's classes without touching the installed program (it need not be stopped).
set -euo pipefail
cd "$(dirname "$0")/.."
unset ELECTRON_RUN_AS_NODE
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
./gradlew -q :app:compileJava :app:processResources
CP="app/build/classes/java/main:app/build/resources/main"
for jar in app/build/install/orbit/lib/*.jar; do
  case "$jar" in */app-*.jar) ;; *) CP="$CP:$jar" ;; esac
done
exec "$JAVA_HOME/bin/java" -cp "$CP" orbit.app.SiteRecon "${@:-7}"
