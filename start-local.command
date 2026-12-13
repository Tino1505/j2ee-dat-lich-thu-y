#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ ! -f release/cun-cung.jar ]; then
  ./scripts/package.sh
fi
mkdir -p database/local
if [ ! -f database/local/cuncung.mv.db ]; then
  java -Dloader.main=org.h2.tools.RunScript -cp release/cun-cung.jar \
    org.springframework.boot.loader.launch.PropertiesLauncher \
    -url 'jdbc:h2:file:./database/local/cuncung;MODE=MSSQLServer;DATABASE_TO_LOWER=TRUE' \
    -user sa -script database/h2/demo.sql
fi
printf '\nCún Cưng: http://localhost:%s\nDữ liệu lưu tại database/local. Dừng bằng Ctrl+C.\n\n' "${PORT:-8080}"
exec java -jar release/cun-cung.jar --spring.profiles.active=local
