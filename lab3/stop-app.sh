#!/bin/sh
set -eu
pid_file="$HOME/lab3-local/apache-tomcat-11.0.26/tomcat.pid"
pid=$(cat "$pid_file")
kill -TERM "$pid"

for attempt in $(seq 1 15); do
    if ! kill -0 "$pid" 2>/dev/null; then
        if [ "$(cat "$pid_file" 2>/dev/null || true)" = "$pid" ]; then rm -f "$pid_file"; fi
        echo 'Tomcat остановлен.'
        exit 0
    fi
    sleep 1
done

echo 'Tomcat ещё завершает работу.' >&2
exit 1
