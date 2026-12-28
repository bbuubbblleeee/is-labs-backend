#!/bin/sh
set -eu
export CATALINA_HOME="$HOME/apache-tomcat-11.0.26"
export CATALINA_BASE="$CATALINA_HOME"
export CATALINA_PID="$CATALINA_BASE/tomcat.pid"
export JAVA_OPTS="${JAVA_OPTS:-} -Xms64m -Xmx384m"
export CATALINA_OPTS="${CATALINA_OPTS:-} -Dapp.config=file:$HOME/lab3-helios/db.properties -Dimport.jta.directory=$HOME/lab3-helios/tomcat-jta"
export CATALINA_LOGGING_CONFIG="-Djava.util.logging.config.file=$HOME/lab3-helios/console-logging.properties"

if [ -s "$CATALINA_PID" ] && kill -0 "$(cat "$CATALINA_PID")" 2>/dev/null; then
    echo 'Tomcat уже запущен.' >&2
    exit 1
fi

"$CATALINA_HOME/bin/catalina.sh" run &
pid=$!
trap 'rm -f "$CATALINA_PID"' EXIT
trap 'kill -TERM "$pid" 2>/dev/null || true; wait "$pid" || true; exit 0' HUP INT TERM
printf '%s\n' "$pid" > "$CATALINA_PID"

echo 'Ожидаю запуска приложения на http://127.0.0.1:48956…'
status=000
for attempt in $(jot 30); do
    kill -0 "$pid" 2>/dev/null || break
    status=$(curl --silent --output /dev/null --write-out '%{http_code}' --max-time 1 \
        http://127.0.0.1:48956/api/imports || true)
    case "$status" in
        401) echo 'Приложение запущено: http://127.0.0.1:48956'; break ;;
        000|'') sleep 1 ;;
        *) break ;;
    esac
done
if [ "$status" != 401 ] && kill -0 "$pid" 2>/dev/null; then
    printf 'Запуск приложения не подтверждён. Ответ /api/imports: %s\n' "${status:-нет ответа}" >&2
fi
wait "$pid"
