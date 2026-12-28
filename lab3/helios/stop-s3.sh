#!/bin/sh
set -eu
kill "$(cat "$HOME/lab3-helios/seaweedfs/weed.pid")"
