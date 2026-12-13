#!/bin/bash
set -e

CATALINA_HOME=/home/jonathan/tomcat-dev/apache-tomcat-10.1.59
APP=Score-Calculator
OUT=build/$APP
LIB_DIR=src/main/webapp/WEB-INF/lib

for jar in "$LIB_DIR"/*.jar; do
	[ -e "$jar" ] || continue
	if ! unzip -t "$jar" >/dev/null 2>&1; then
		echo "ERREUR : JAR corrompu -> $jar"
		exit 1
	fi
done

rm -rf build
mkdir -p "$OUT/WEB-INF/classes"
cp -r src/main/webapp/. "$OUT/"

CP=""
for jar in "$CATALINA_HOME"/lib/*servlet*.jar; do
	[ -e "$jar" ] && CP="$CP:$jar"
done
for jar in "$LIB_DIR"/*.jar; do
	[ -e "$jar" ] && CP="$CP:$jar"
done

if [ -z "$CP" ]; then
	echo "ERREUR : classpath vide, vérifiez CATALINA_HOME=$CATALINA_HOME"
	exit 1
fi

javac -d "$OUT/WEB-INF/classes" -cp "$CP" \
	$(find src/main/java -name "*.java")

"$CATALINA_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
sleep 2
rm -rf "$CATALINA_HOME/webapps/$APP"
cp -r "$OUT" "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/catalina.sh" start