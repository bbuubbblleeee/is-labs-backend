#!/bin/sh
set -eu
cd "$HOME/lab3-helios/seaweedfs"

if sockstat -46l -P tcp -p 49121 | awk 'NR > 1 { found = 1 } END { exit !found }'; then
    echo 'Порт 49121 уже занят.' >&2
    exit 1
fi

nohup ./weed mini -dir="$PWD/data" -ip=127.0.0.1 -ip.bind=127.0.0.1 \
    -master.port=49122 -volume.port=49123 -filer.port=49124 -admin.port=49125 -s3.port=49121 \
    -admin.port.legacy=0 -webdav=false -admin.ui=false -s3.port.iceberg=0 -s3.port.lance=0 \
    -filer.disableDirListing -s3.config="$PWD/s3.json" -bucket=organization-imports \
    > "$PWD/weed.log" 2>&1 &
pid=$!

for attempt in $(jot 15); do
    sleep 1
    if sockstat -46l -P tcp -p 49121 | awk -v pid="$pid" '$3 == pid { found = 1 } END { exit !found }'; then
        echo "$pid" > "$PWD/weed.pid"
        exit 0
    fi
    kill -0 "$pid" 2>/dev/null || break
done

kill "$pid" 2>/dev/null || true
echo 'SeaweedFS не открыл порт 49121. Подробности в weed.log.' >&2
exit 1
