#!/bin/sh
set -eu
kill "$(cat "$HOME/lab3-local/seaweedfs/weed.pid")"
