#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
mkdir -p "$HOME/lab3-local/jmeter-results"
"$HOME/lab3-local/apache-jmeter-5.6.3/bin/jmeter" -n -t jmeter/lab2.jmx \
    -Jhost=localhost -Jport=8080 -Jadmin_user="${LAB3_ADMIN_USER:-bubble}" \
    -Jadmin_password="${LAB3_ADMIN_PASSWORD:?Укажите LAB3_ADMIN_PASSWORD}" \
    -l "$HOME/lab3-local/jmeter-results/jmeter-$(date +%Y%m%d-%H%M%S).jtl"
