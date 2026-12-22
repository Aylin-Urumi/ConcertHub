#!/bin/sh
set -eu
cd "$(dirname "$0")"
./setup-db.sh
config="$HOME/.config/concerthub"
umask 077
if [ ! -s "$config/admin-password" ]; then openssl rand -hex 12 > "$config/admin-password"; fi
export CONCERTHUB_ADMIN_PASSWORD="$(cat "$config/admin-password")"
export CONCERTHUB_DB_PASSWORD="$(cat "$config/db-password")"
exec "$(brew --prefix openjdk@21)/bin/java" -jar target/concerthub-0.0.1-SNAPSHOT.jar
