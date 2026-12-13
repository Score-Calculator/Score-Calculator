#!/usr/bin/env bash
set -e

CATALINA_HOME="${CATALINA_HOME:-/home/fiaro-iarilanja/.local/share/tomcat11/apache-tomcat-11.0.29}"
APP=Score-Calculator
OUT=build/$APP

rm -rf build
mkdir -p "$OUT"
cp -r src/main/webapp/. "$OUT/"
mkdir -p "$OUT/WEB-INF/classes"

javac -d "$OUT/WEB-INF/classes" \
      -cp "$CATALINA_HOME/lib/servlet-api.jar:src/main/webapp/WEB-INF/lib/*" \
      $(find src/main/java -name "*.java")

"$CATALINA_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
sleep 2

rm -rf "$CATALINA_HOME/webapps/$APP"
cp -r "$OUT" "$CATALINA_HOME/webapps/"

"$CATALINA_HOME/bin/catalina.sh" start
