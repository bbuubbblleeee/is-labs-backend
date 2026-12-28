#!/bin/sh
set -eu
cd "$HOME/lab3-helios"
umask 077

tomcat="$HOME/apache-tomcat-11.0.26"
webapps="$tomcat/webapps"
war_tmp=$(mktemp "$webapps/.ROOT.war.XXXXXX")
trap 'rm -f "$war_tmp"' EXIT
cp app.war "$war_tmp"

backup="tomcat-backup-$(date +%Y%m%d-%H%M%S)"
mkdir "$backup"
cp -p "$webapps/ROOT.war" "$backup/"
cp jakarta.transaction-api-2.0.1.jar "$tomcat/lib/"
if [ -d "$webapps/ROOT" ]; then mv "$webapps/ROOT" "$backup/"; fi
mv -f "$war_tmp" "$webapps/ROOT.war"
printf 'WAR установлен. Резервная копия: %s/ROOT.war\n' "$PWD/$backup"
