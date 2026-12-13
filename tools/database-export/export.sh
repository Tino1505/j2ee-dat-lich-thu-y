#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
CUNCUNG_EXPORT_JAR="${1:-release/cun-cung.jar}"
CUNCUNG_EXPORT_OUTPUT="$(pwd)/database"
CUNCUNG_EXPORT_TEMP="$(mktemp -d "${TMPDIR:-/tmp}/cuncung-db-export.XXXXXX")"
trap 'rm -rf "$CUNCUNG_EXPORT_TEMP"' EXIT
python3 - "$CUNCUNG_EXPORT_JAR" "$CUNCUNG_EXPORT_TEMP" <<'PY'
import sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as jar:
    for name in jar.namelist():
        if name.startswith(('BOOT-INF/classes/', 'BOOT-INF/lib/')):
            jar.extract(name, sys.argv[2])
PY
CUNCUNG_EXPORT_CP="$CUNCUNG_EXPORT_TEMP/BOOT-INF/classes:$CUNCUNG_EXPORT_TEMP/BOOT-INF/lib/*"
javac -encoding UTF-8 -cp "$CUNCUNG_EXPORT_CP" -d "$CUNCUNG_EXPORT_TEMP" tools/database-export/ExportDemoDatabase.java
java -cp "$CUNCUNG_EXPORT_TEMP:$CUNCUNG_EXPORT_CP" ExportDemoDatabase "$CUNCUNG_EXPORT_OUTPUT"
python3 tools/database-export/check-schema.py
