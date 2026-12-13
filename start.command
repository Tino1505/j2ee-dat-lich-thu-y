#!/bin/sh
set -eu
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  printf 'Cần Java 21 để chạy Cún Cưng.\n'
  exit 1
fi
if [ ! -f release/cun-cung.jar ]; then
  ./scripts/package.sh
fi
printf '\nCún Cưng: http://localhost:%s\nDừng ứng dụng bằng Ctrl+C.\n\n' "${PORT:-8080}"
exec java -jar release/cun-cung.jar --spring.profiles.active=demo
