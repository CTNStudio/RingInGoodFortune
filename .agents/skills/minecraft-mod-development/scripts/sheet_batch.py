"""Batch existing text cells through an already authorized Tencent Docs MCP adapter."""

PROJECT = 'DVFVTV0d6bXRGc0tW'
VIEW = 'vabcde'
VERSIONS = {'1.20.1', '1.21.1', '26.1.2'}
SHEETS = {
    'HWnQY1': ('机制名称', {'核心规则与数值', '验收要点'}),
    'bSDLMk': ('进度ID', {'触发条件与描述'}),
    '9PssBL': ('注册 ID', {'交互/引信/伤害'}),
    'pan2fN': ('注册 ID', {'物理/碰撞/交互特性'}),
    'C0P86B': ('注册 ID', {'方块交互与特性'}),
}


def plain(field):
    items = field.get('text_value', {}).get('items', [])
    if any(item.get('type') != 'text' for item in items):
        raise ValueError('Rich text requires manual review')
    return ''.join(item['text'] for item in items)


class SheetBatch:
    def __init__(self, call):
        self.call = call
        self.schemas = {}

    def request(self, action, sheet, **params):
        result = self.call('smartsheet.' + action, file_id=PROJECT, sheet_id=sheet, **params)
        if not isinstance(result, dict) or result.get('error'):
            raise RuntimeError('Unexpected MCP result: ' + action + '; check state before retrying')
        return result

    def schema(self, sheet):
        if sheet not in self.schemas:
            views = self.request('list_views', sheet, view_ids=[VIEW])['views']
            if not any(view['view_id'] == VIEW for view in views):
                raise ValueError('Missing team view')
            fields = self.request('list_fields', sheet, view_id=VIEW)['fields']
            self.schemas[sheet] = {field['field_title']: field['field_type'] for field in fields}
        return self.schemas[sheet]

    def read(self, sheet, names):
        rows = {}
        while True:
            page = self.request('list_records', sheet, view_id=VIEW, limit=100, offset=len(rows), field_titles=sorted(names))
            for record in page['records']:
                key = record['record_id']
                if key in rows:
                    raise ValueError('Duplicate row during pagination')
                rows[key] = {value['field']: value for value in record['field_values']}
            if not page['has_more']:
                return rows
            if not page['records']:
                raise ValueError('Incomplete pagination')

    def update(self, sheet, changes, *, apply=False):
        """changes: {record_id: (expected_name_or_id, {column: (old_text, new_text)})}."""
        identity, editable = SHEETS[sheet]
        names = {name for _, edits in changes.values() for name in edits}
        if not names or not names <= editable | VERSIONS:
            raise ValueError('Only allowlisted Java progress and design text fields can change')
        schema = self.schema(sheet)
        if any(schema.get(name) != 'text' for name in names | {identity}):
            raise ValueError('Unexpected field type')
        protected = {name for name, kind in schema.items() if '负责' in name or kind == 'checkbox'}
        columns = names | protected | {identity}
        before = self.read(sheet, columns)
        writes = []
        for key, (expected, edits) in changes.items():
            row = before[key]
            if not expected or plain(row[identity]) != expected:
                raise ValueError('Record identity changed: ' + key)
            values = []
            for name, (old, new) in edits.items():
                if not isinstance(new, str) or not new.strip():
                    raise ValueError('Cannot clear a cell')
                current = plain(row.get(name, {}))
                if current == new:
                    continue
                if current != old:
                    raise ValueError('Stale text: ' + key + ' / ' + name)
                values.append({'field': name, 'text_value': {'items': [{'type': 'text', 'text': new}]}})
            if values:
                writes.append({'record_id': key, 'field_values': values})
        if len(writes) > 100:
            raise ValueError('Split large changes into batches of at most 100 rows')
        if writes and apply:
            self.request('update_records', sheet, records=writes)
            after = self.read(sheet, columns)
            if before.keys() != after.keys() or any(row.get(name) != after[key].get(name)
                    for key, row in before.items() for name in protected | {identity}):
                raise RuntimeError('Rows or protected fields changed; review before retrying')
            for key, (_, edits) in changes.items():
                for name, (_, new) in edits.items():
                    if plain(after[key].get(name, {})) != new:
                        raise RuntimeError('Readback mismatch: ' + key + ' / ' + name)
        return {entry['record_id']: [value['field'] for value in entry['field_values']] for entry in writes}
