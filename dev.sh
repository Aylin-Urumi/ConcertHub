#!/bin/sh
set -eu
cd "$(dirname "$0")"
export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$(brew --prefix postgresql@17)/bin:$PATH"
if [ -z "${CONCERTHUB_DB_PASSWORD:-}" ]; then
    export CONCERTHUB_DB_PASSWORD="$(cat "$HOME/.config/concerthub/db-password")"
fi
exec mvn "$@"
