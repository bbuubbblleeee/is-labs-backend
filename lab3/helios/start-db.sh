#!/bin/sh
set -eu
export LD_LIBRARY_PATH="$HOME/lab3-helios/postgresql/pkg/usr/local/lib"
"$HOME/lab3-helios/postgresql/pkg/usr/local/bin/pg_ctl" \
    -D "$HOME/lab3-helios/postgresql/data" \
    -l "$HOME/lab3-helios/postgresql/postgres.log" start
