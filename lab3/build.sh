#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
npm --prefix frontend run build
cd backend
./gradlew --no-daemon test war

webapps="$HOME/lab3-local/apache-tomcat-11.0.26/webapps"
if [ -d "$webapps" ]; then
    war_tmp=$(mktemp "$webapps/.ROOT.war.XXXXXX")
    trap 'rm -f "$war_tmp"' EXIT
    cp build/libs/app.war "$war_tmp"
    mv -f "$war_tmp" "$webapps/ROOT.war"
    printf 'WAR скопирован в %s\n' "$webapps/ROOT.war"
fi
