#!/bin/sh
set -eu
export PATH="$(brew --prefix postgresql@17)/bin:$PATH"
config="$HOME/.config/concerthub"
data="$config/pg17"
umask 077
mkdir -p "$config"
if [ ! -f "$config/db-password" ]; then
    openssl rand -hex 24 > "$config/db-password"
fi
if [ ! -f "$data/PG_VERSION" ]; then
    initdb -D "$data" --encoding=UTF8 --locale=C --auth-local=peer --auth-host=scram-sha-256
fi
if ! pg_ctl -D "$data" status >/dev/null; then
    pg_ctl -D "$data" -l "$config/postgres.log" -o "-p 55432 -h 127.0.0.1 -k $config" start
fi
export PGHOST="$config" PGPORT=55432
if [ -z "$(psql -XAt -d postgres -c "select 1 from pg_roles where rolname='concerthub'")" ]; then
    pass="$(cat "$config/db-password")"
    printf "CREATE ROLE concerthub LOGIN PASSWORD '%s';\n" "$pass" | psql -X -v ON_ERROR_STOP=1 -d postgres
fi
if [ -z "$(psql -XAt -d postgres -c "select 1 from pg_database where datname='concerthub'")" ]; then
    createdb -O concerthub concerthub
fi
PGPASSWORD="$(cat "$config/db-password")" psql -X -h 127.0.0.1 -U concerthub -d concerthub -c 'select current_database(), current_user'
