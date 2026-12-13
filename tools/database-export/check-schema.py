"""Đối chiếu tên bảng/cột của dữ liệu mẫu với migration SQL Server."""
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[2]
migrations = sorted((root / 'src/main/resources/db/migration/sqlserver').glob('V*.sql'))
schema = '-- Schema SQL Server V1–V3. Chỉ chạy trên database mới rỗng.\n\n' + '\n'.join(
    '-- ' + p.name + '\n' + p.read_text(encoding='utf-8') for p in migrations
)
(root / 'database/sqlserver/01-schema.sql').write_text(schema, encoding='utf-8')


def split_columns(value):
    parts, depth, start = [], 0, 0
    for index, char in enumerate(value):
        depth += (char == '(') - (char == ')')
        if char == ',' and depth == 0:
            parts.append(value[start:index].strip())
            start = index + 1
    parts.append(value[start:].strip())
    return parts


types = r'BIGINT|SMALLINT|TINYINT|INT|BIT|DATE|DATETIME2|TIME|NVARCHAR|VARCHAR|DECIMAL|NUMERIC'
columns = {}
for match in re.finditer(r'CREATE TABLE dbo\.(\w+)\s*\(', schema, re.I):
    start, depth = match.end(), 1
    end = start
    while depth:
        depth += (schema[end] == '(') - (schema[end] == ')')
        end += 1
    fields = set()
    for definition in split_columns(schema[start:end - 1]):
        field = re.match(r'\[?(\w+)\]?\s+(?:' + types + ')', definition, re.I)
        if field:
            fields.add(field[1].lower())
    columns[match[1].lower()] = fields
for match in re.finditer(r'ALTER TABLE dbo\.(\w+) ADD\s+([^;]+);', schema, re.I):
    for definition in split_columns(match[2]):
        field = re.match(r'(\w+)\s+(?:' + types + ')', definition, re.I)
        if field:
            columns[match[1].lower()].add(field[1].lower())

manifest = json.loads((root / 'database/demo-manifest.json').read_text(encoding='utf-8'))
counts = manifest['tables']
seed = (root / 'database/sqlserver/02-demo-data.sql').read_text(encoding='utf-8')
errors, populated = [], set()
for match in re.finditer(r'INSERT INTO dbo\.\[(\w+)\] \(([^)]+)\)', seed):
    table = match[1]
    fields = {f.strip('[] ') for f in match[2].split(',')}
    populated.add(table)
    if table not in columns or fields - columns[table]:
        errors.append({'table': table, 'missingColumns': sorted(fields - columns.get(table, set()))})
if errors:
    raise SystemExit(json.dumps(errors, ensure_ascii=False))
result = {
    'schemaTables': len(columns), 'exportTables': len(counts),
    'rows': sum(counts.values()), 'populatedTables': len(populated),
    'unknownColumns': [], 'sqlServerExecuted': False,
}
(root / 'docs/evidence/database-schema-check.json').write_text(
    json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8'
)
print(json.dumps(result, ensure_ascii=False))
