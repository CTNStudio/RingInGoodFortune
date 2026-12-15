import argparse
import difflib
import hashlib
import json
import re
from pathlib import Path

from yearecho import GENERATED, JAVA, MAIN, MOD, project

TARGETS = ('1.20.1', '26.1.2')


def selected(root, name):
    if not re.fullmatch(r'[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*\.(?:json|java)', name):
        raise ValueError('Invalid relative path: ' + name)
    path = (root / name).resolve()
    if not path.is_relative_to(root.resolve()):
        raise ValueError('Path escapes source root')
    return path


def read(path):
    return path.read_text(encoding='utf8') if path.is_file() else None


def adapt(text, version):
    text = re.sub(r'\bYearEcho(?=Block|Item|Entity|Data|Criteria|Creative|Recipe|Sounds)', 'Mod', text).replace('YearEcho.id(', 'YearEcho.identifier(')
    if version == '1.20.1':
        return text.replace('net.neoforged.neoforge.', 'net.minecraftforge.')
    return re.sub(r'\bResourceLocation\b', 'Identifier', text)


def merge(before, after, target):
    if target == after:
        return target
    if before == target:
        return after
    if before is None or target is None:
        raise ValueError('Divergent new or missing target; port manually')
    old, new = before.splitlines(True), after.splitlines(True)
    matcher = difflib.SequenceMatcher(None, old, new, autojunk=False)
    for group in matcher.get_grouped_opcodes(3):
        original = ''.join(old[group[0][1]:group[-1][2]])
        replacement = ''.join(new[group[0][3]:group[-1][4]])
        if original and target.count(original) == 1:
            target = target.replace(original, replacement, 1)
        elif not replacement or target.count(replacement) != 1:
            raise ValueError('Ambiguous or version-specific hunk; port manually')
    return target


def patch(path, current, updated):
    if current == updated:
        return []
    name = path.relative_to(MAIN.parent).as_posix()
    if current is None:
        return ['*** Add File: ' + name] + ['+' + line for line in updated.splitlines()]
    changes = list(difflib.unified_diff(current.splitlines(), updated.splitlines(), n=4, lineterm=''))[2:]
    if not changes:
        return []
    return ['*** Update File: ' + name] + ['@@' if line.startswith('@@ ') else line for line in changes]


def sources(options):
    token = hashlib.sha256(options.name.encode()).hexdigest()[:20]
    snapshot = MAIN / 'build/yearecho-flow' / (token + '.json')
    source = read(selected(MAIN / JAVA, options.name))
    targets = {}
    for version in options.versions:
        path = selected(project(version) / JAVA, adapt(options.name, version))
        targets[version] = path, read(path)
    if options.mode == 'capture':
        snapshot.parent.mkdir(parents=True, exist_ok=True)
        baseline = {'source': source, 'targets': {version: content for version, (_, content) in targets.items()}}
        snapshot.write_text(json.dumps(baseline, ensure_ascii=False), encoding='utf8')
        print('Captured current worktrees:', options.name)
        return []
    if source is None:
        raise ValueError('Source deletion is not supported')
    baseline = json.loads(snapshot.read_text(encoding='utf8'))
    changes = []
    for version, (path, current) in targets.items():
        if current != baseline['targets'][version]:
            raise ValueError('Target changed since capture: ' + version)
        prior = baseline['source']
        if prior == source:
            continue
        updated = merge(adapt(prior, version) if prior is not None else None, adapt(source, version), current)
        changes.extend(patch(path, current, updated))
    return changes


def resource(options):
    name = options.name
    if not name.startswith(('assets/' + MOD + '/', 'data/' + MOD + '/', 'data/c/')):
        raise ValueError('Specify the exact converted Forge resource path')
    folder = MAIN / 'build/port-resources/1.20.1'
    source = selected(folder, name)
    original = name
    for plural, singular in [('advancements', 'advancement'), ('recipes', 'recipe'), ('loot_tables', 'loot_table'),
                             ('tags/blocks', 'tags/block'), ('tags/items', 'tags/item'), ('tags/entity_types', 'tags/entity_type')]:
        original = original.replace('/' + plural + '/', '/' + singular + '/')
    primary = selected(MAIN / GENERATED, original)
    if not primary.is_file() or source.stat().st_mtime_ns < primary.stat().st_mtime_ns:
        raise ValueError('Missing input or stale conversion; regenerate data first')
    path = selected(project('1.20.1') / GENERATED, name)
    current, updated = read(path), read(source)
    values = json.loads(updated)
    if '/lang/' in name:
        if not options.keys:
            raise ValueError('Language files require exact --keys')
        existing = json.loads(current or '{}')
        for key in options.keys:
            existing[key] = values[key]
        if current and existing == json.loads(current):
            return []
        updated = json.dumps(existing, ensure_ascii=False, indent=2, sort_keys=True) + '\n'
    elif options.keys:
        raise ValueError('--keys is only valid for language files')
    return patch(path, current, updated)


def main():
    parser = argparse.ArgumentParser(description='Generate a reviewable apply_patch proposal, never write to src.')
    parser.add_argument('mode', choices=['capture', 'source', 'resource'])
    parser.add_argument('name')
    parser.add_argument('--versions', nargs='+', choices=TARGETS)
    parser.add_argument('--keys', nargs='+')
    options = parser.parse_args()
    if options.mode == 'resource':
        if options.versions or not options.name.endswith('.json'):
            parser.error('resource targets Forge JSON only')
        changes = resource(options)
    else:
        if options.keys or not options.name.endswith('.java'):
            parser.error('capture/source requires a Java path')
        options.versions = list(dict.fromkeys(options.versions or TARGETS))
        changes = sources(options)
    if not changes:
        if options.mode != 'capture':
            print('No changes')
        return
    if len(changes) > 300 or sum(map(len, changes)) > 24000:
        raise ValueError('Proposal too large; split the change')
    print('*** Begin Patch', *changes, '*** End Patch', sep='\n')


if __name__ == '__main__':
    try:
        main()
    except (KeyError, OSError, ValueError) as failure:
        raise SystemExit(str(failure))
