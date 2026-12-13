#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
CUNCUNG_BUILD_DIR="${CUNCUNG_BUILD_DIR:-${TMPDIR:-/tmp}/cuncung-build}"
./mvnw -B -ntp "-Dcuncung.build.directory=$CUNCUNG_BUILD_DIR" clean spotless:check verify
printf '\nJAR: %s/cun-cung-0.0.1-SNAPSHOT.jar\n' "$CUNCUNG_BUILD_DIR"
