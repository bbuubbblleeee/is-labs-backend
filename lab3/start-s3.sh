#!/bin/sh
set -eu
cd "$(dirname "$0")"

if lsof -nP -iTCP:8333 -sTCP:LISTEN >/dev/null; then
    echo 'Порт 8333 уже занят.' >&2
    exit 1
fi

nohup "$HOME/lab3-local/seaweedfs/weed" mini -dir="$HOME/lab3-local/seaweedfs/data" \
    -ip=127.0.0.1 -ip.bind=127.0.0.1 -s3.port=8333 -webdav=false -admin.ui=true \
    -s3.port.iceberg=0 -s3.port.lance=0 -filer.disableDirListing \
    -s3.config="$PWD/s3.json" -bucket=organization-imports \
    > "$HOME/lab3-local/seaweedfs/weed.log" 2>&1 &
pid=$!

for attempt in 1 2 3 4 5; do
    sleep 1
    if lsof -nP -a -p "$pid" -iTCP:8333 -sTCP:LISTEN >/dev/null; then
        echo "$pid" > "$HOME/lab3-local/seaweedfs/weed.pid"
        exit 0
    fi
    kill -0 "$pid" 2>/dev/null || break
done

kill "$pid" 2>/dev/null || true
echo 'SeaweedFS не открыл порт 8333. Подробности в weed.log.' >&2
exit 1
