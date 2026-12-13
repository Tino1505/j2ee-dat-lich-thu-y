#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
./scripts/verify.sh
CUNCUNG_BUILD_DIR="${CUNCUNG_BUILD_DIR:-${TMPDIR:-/tmp}/cuncung-build}"
mkdir -p release
cp "$CUNCUNG_BUILD_DIR/cun-cung-0.0.1-SNAPSHOT.jar" release/cun-cung.jar
printf '\nĐã tạo release/cun-cung.jar\n'
