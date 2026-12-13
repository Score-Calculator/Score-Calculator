#!/usr/bin/env bash
#
# Build Score-Calculator and deploy it to a local Tomcat 11 (Jakarta EE 10).
#
# Usage:
#   scripts/deploy.sh               build, deploy, restart Tomcat, check the page
#   scripts/deploy.sh --build-only  build the exploded app in build/Score-Calculator
#   scripts/deploy.sh --no-restart  deploy without stopping/starting Tomcat
#
# Override anything with environment variables, e.g.:
#   TOMCAT_HOME=/opt/tomcat scripts/deploy.sh
#
set -euo pipefail

ROOT=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
APP=Score-Calculator
TOMCAT_HOME=${TOMCAT_HOME:-$HOME/.local/share/tomcat11/apache-tomcat-11.0.29}
SRC=$ROOT/src/main/java
WEBAPP=$ROOT/src/main/webapp
OUT=$ROOT/build/$APP
PORT=${PORT:-8080}
BASE_URL="http://localhost:$PORT/$APP"
SERVLET_API=$TOMCAT_HOME/lib/servlet-api.jar

BUILD_ONLY=0
RESTART=1
for arg in "$@"; do
  case "$arg" in
    --build-only) BUILD_ONLY=1 ;;
    --no-restart) RESTART=0 ;;
    -h|--help) sed -n '2,12p' "$0"; exit 0 ;;
    *) echo "unknown option: $arg" >&2; exit 2 ;;
  esac
done

say()  { printf '\033[1;34m==>\033[0m %s\n' "$*"; }
warn() { printf '\033[1;33m[!]\033[0m %s\n' "$*" >&2; }
die()  { printf '\033[1;31m[x]\033[0m %s\n' "$*" >&2; exit 1; }

# ---------------------------------------------------------------- checks ----
[ -f "$SERVLET_API" ] || die "servlet-api.jar not found: $SERVLET_API
Set TOMCAT_HOME to your Tomcat 11 directory."

command -v javac >/dev/null || die "javac not found on PATH."

# ---------------------------------------------------------------- build -----
say "Cleaning $OUT"
rm -rf "$OUT"
mkdir -p "$OUT/WEB-INF/classes"
cp -r "$WEBAPP"/. "$OUT"/

LIBS=$(find "$WEBAPP/WEB-INF/lib" -name '*.jar' -printf '%p:' 2>/dev/null || true)
CP="${SERVLET_API}:${LIBS%:}"

mapfile -t SOURCES < <(find "$SRC" -name '*.java' | sort)
[ "${#SOURCES[@]}" -gt 0 ] || die "no Java sources found under $SRC"

say "Compiling ${#SOURCES[@]} source files (release 17)"
javac --release 17 -encoding UTF-8 -Xlint:all \
      -cp "$CP" \
      -d "$OUT/WEB-INF/classes" \
      "${SOURCES[@]}" \
  || die "compilation failed"

say "Built $OUT"

if [ "$BUILD_ONLY" -eq 1 ]; then
  say "Build only - not deploying."
  exit 0
fi

# ---------------------------------------------------------------- deploy ----
CATALINA=$TOMCAT_HOME/bin/catalina.sh
[ -x "$CATALINA" ] || die "catalina.sh not found or not executable: $CATALINA"

if [ "$RESTART" -eq 1 ]; then
  say "Stopping Tomcat"
  "$CATALINA" stop >/dev/null 2>&1 || true
  # wait for the JVM to release the shutdown port
  for _ in $(seq 1 30); do
    pgrep -f "catalina.base=$TOMCAT_HOME" >/dev/null || break
    sleep 1
  done
fi

say "Deploying to $TOMCAT_HOME/webapps/$APP"
rm -rf "${TOMCAT_HOME:?}/webapps/$APP"
cp -r "$OUT" "$TOMCAT_HOME/webapps/$APP"

if [ "$RESTART" -eq 1 ]; then
  say "Starting Tomcat"
  "$CATALINA" start >/dev/null

  say "Waiting for $BASE_URL/professor"
  ok=0
  for _ in $(seq 1 40); do
    code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 2 \
             "$BASE_URL/professor" || true)
    case "$code" in
      200) say "OK  $BASE_URL/professor"; ok=1; break ;;
      000|"") sleep 1 ;;
      *)   warn "HTTP $code from $BASE_URL/professor"; ok=1; break ;;
    esac
  done
  if [ "$ok" -eq 0 ]; then
    warn "Tomcat did not answer in 40s - check $TOMCAT_HOME/logs/catalina.out"
  fi
else
  say "Deployed without restart - Tomcat will redeploy if autoDeploy is on."
fi

# ------------------------------------------------------------------ hints ---
param() { # param <context-param name>  -> value from web.xml
  sed -n "/<param-name>$1<\/param-name>/{n;s/.*<param-value>\(.*\)<\/param-value>.*/\1/p;q}" \
      "$WEBAPP/WEB-INF/web.xml"
}
DBUSER=$(param dbUser)
DBPASS=$(param dbPassword)

if command -v mysql >/dev/null; then
  if mysql -u "$DBUSER" -p"$DBPASS" -N \
           -e 'SELECT 1 FROM `Main`.`mention` LIMIT 1' >/dev/null 2>&1; then
    say "Database OK (user '$DBUSER')"
  else
    warn "Cannot read Main.mention as '$DBUSER' (see web.xml dbUser/dbPassword)."
    warn "The schema may not be loaded, or the user cannot log in over TCP."
    warn "  mysql -u root -p < database/db_demo.sql"
    warn "  CREATE USER '$DBUSER'@'localhost' IDENTIFIED BY '<password>';"
    warn "  GRANT ALL ON Main.* TO '$DBUSER'@'localhost';"
  fi
fi

say "Page:  $BASE_URL/professor"
say "Logs:  $TOMCAT_HOME/logs/catalina.out"
