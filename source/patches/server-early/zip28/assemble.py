"""Construct an exact V10.9 JAR and optionally a six-input Windows installer.

Run from zip28 using Python 3.12. The test payload is isolated in Demo/.
"""
from pathlib import Path, PurePosixPath
import argparse
import contextlib
import hashlib
import importlib.util
import io
import json
import os
import struct
import sys
import zipfile
import zlib

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parent
WORKSPACE = ROOT.parent
BASES = WORKSPACE / 'zip27' / 'Source'
MILESTONE = 'Farm Vendors'
TARGET = 'core/game/system/command/sets/LocalEconomy.class'
V3 = '3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147'
V4 = '9E60A27AE7CEF1C79AEDAC3ED900B043757D5BC3A6AF0578FB5760AFB5E65A1E'
V5 = 'F327F023B2745449FB9F792A954BF1DB8B94DB72B1C721F52C61ACF7BB52D75D'
V6 = '5A61E9A3CA7D4C519944696088DE13B8F63A69C24E3804C345DC0784B35DB1BC'
V7 = 'CF5F57AC3F7611EFC715C0D41745ECB8C27035E72963ECCDF3FE00521BA67E30'
V8 = 'CB81889B7E29DA203B3EF32AAC12222CB14B85771CAD1DED5085F2CEF20C5D84'
SUPPORTED = {'V10.3': V3, 'V10.4': V4, 'V10.5': V5, 'V10.6': V6, 'V10.7': V7, 'V10.8': V8}
INTRO = b'\xca\xfe\xba\xbe'


def sha(data):
    return hashlib.sha256(data).hexdigest().upper()


def check(ok, message):
    if not ok:
        raise ValueError(message)


def load_module(path, name):
    spec = importlib.util.spec_from_file_location(name, path)
    check(spec and spec.loader, f'Cannot load {path}')
    module = importlib.util.module_from_spec(spec)
    sys.modules[name] = module
    spec.loader.exec_module(module)
    return module


def write_program(folder, name, content):
    folder.mkdir(exist_ok=True)
    check(folder.resolve().is_relative_to(ROOT), f'Unexpected output folder {folder}')
    path = folder / (name + '.jar')
    check(path.resolve().is_relative_to(folder.resolve()), f'Unexpected output path {path}')
    if not path.is_file() or sha(path.read_bytes()) != sha(content):
        with (folder / (name + '.building')).open('wb') as f:
            f.write(content)
        os.replace(folder / (name + '.building'), path)
    check(sha(path.read_bytes()) == sha(content), f'Output verification failed for {path}')


def inputs(folder):
    # Only use the six known offline releases. No running server access.
    for name, expected in SUPPORTED.items():
        old = folder / (name + '.jar')
        if not old.is_file():
            old = BASES / (name + '.jar')
        raw = old.read_bytes()
        check(sha(raw) == expected, f'Unexpected {name} JAR digest for {old}')
        write_program(folder, name, raw)
    return (folder / 'V10.8.jar').read_bytes()


def script_helpers():
    helpers, marker, _ = (WORKSPACE / 'trade19/patchB.py').read_text().partition('with zipfile.ZipFile(')
    check(marker, 'Constant-pool helper boundary missing')
    api = {}
    exec(helpers, api)
    return api['chunks'], api['repl']


def update_script(original, script):
    chunks, repl = script_helpers()
    parts = chunks(original)
    before = b''.join(p[1] for p in parts)
    check(before == (WORKSPACE / 'zip27/World27.js').read_bytes(), 'Unexpected baseline LocalEconomy script')
    if before == script:
        return original
    text = script.decode('utf-8')
    check(text and '\0' not in text and max(map(ord, text)) <= 0xffff, 'Unsupported modified UTF-8 input')
    size = (len(text) + len(parts) - 1) // len(parts)
    pieces = [text[i*size:(i+1)*size].encode('utf-8') for i in range(len(parts))]
    check(all(200 < len(p) < 65535 for p in pieces), 'Script exceeds the class pool layout')
    return repl(original, parts, pieces)


def report_edit(history, name, source, old, new):
    trail = history.setdefault(name, [])
    if trail:
        print('WARNING: sequential edits to', name, '->'.join([e['module'] for e in trail]+[source]))
        check(trail[-1]['after'] == old, f'Unexpected patch input for {name}')
        if any(e['before'] == new for e in trail):
            print('WARNING: module rolled back one or more earlier edits to', name)
    trail.append({'module': source, 'before': old, 'after': new})


def invoke(entries, modules, history):
    check(isinstance(modules, list), 'mods.json must be an array')
    for i, file in enumerate(modules):
        check(isinstance(file, str) and not Path(file).is_absolute(), 'Use relative module paths')
        p = (ROOT / file).resolve(strict=True)
        check(p.suffix == '.py' and p.is_relative_to(WORKSPACE), f'Bad patch module {p}')
        snapshot = {n: sha(b) for n, b in entries.items()}
        original_path = sys.path[:]
        modules_before = set(sys.modules)
        try:
            sys.path.insert(0, str(p.parent))
            with contextlib.chdir(p.parent):
                mod = load_module(p, f'install28_mod_{i}')
                mod.patch(entries)
        finally:
            sys.path[:] = original_path
            # Avoid sharing similarly named per-patch helper modules across directories.
            for name in sorted(set(sys.modules) - modules_before):
                module_file = getattr(sys.modules[name], '__file__', None)
                if module_file and Path(module_file).resolve().is_relative_to(WORKSPACE):
                    sys.modules.pop(name, None)
        check(snapshot.keys() <= entries.keys(), f'{file} removed archive entries')
        changed = sorted(n for n, b in entries.items() if sha(b) != snapshot.get(n))
        print(file, len(changed), 'updates')
        for n in changed:
            print(' ', n)
            report_edit(history, n, file, snapshot.get(n), sha(entries[n]))
            entries[n] = changed_bytes(n, entries[n])


def changed_bytes(name, payload):
    check(isinstance(name, str) and name.endswith('.class') and '/' not in name[:1] and
          '\\' not in name and ':' not in name and '..' not in PurePosixPath(name).parts and
          PurePosixPath(name).as_posix() == name, f'Not a valid class path {name!r}')
    check(isinstance(payload, (bytes, bytearray)) and payload.startswith(INTRO), f'Invalid class {name}')
    return bytes(payload)


def central_records(data, infos, pos):
    for info in infos:
        check(data[pos:pos+4] == b'PK\x01\x02' and struct.unpack_from('<I', data, pos+42)[0] == info.header_offset,
              'Unexpected central directory order')
        end = pos + 46 + sum(struct.unpack_from('<HHH', data, pos+28))
        yield info.filename, bytearray(data[pos:end])
        pos = end
    check(pos + 22 == len(data) and data[pos:pos+4] == b'PK\x05\x06', 'Unrecognized end record')


def rebuild(raw, entries, changes):
    # Copy unchanged local records exactly, updating only their central offsets.
    with zipfile.ZipFile(io.BytesIO(raw)) as src:
        infos = src.infolist()
        central = dict(central_records(raw, infos, src.start_dir))
        cd = src.start_dir
    check(infos[0].header_offset == 0 and len(central) == len(infos), 'Unexpected JAR layout')
    result = bytearray()
    offsets = [i.header_offset for i in infos] + [cd]
    for i, item in enumerate(infos):
        start, end = offsets[i:i+2]
        name = item.filename
        header = central[name]
        check(start < end and raw[start:start+4] == b'PK\x03\x04', f'Invalid local record {name}')
        struct.pack_into('<I', header, 42, len(result))
        if name not in changes:
            result.extend(memoryview(raw)[start:end])
            continue
        check(item.compress_type == zipfile.ZIP_DEFLATED and item.flag_bits == 2056,
              f'Unsupported class compression for {name}')
        payload = changed_bytes(name, entries[name])
        data_pos = start + 30 + sum(struct.unpack_from('<HH', raw, start+26))
        stop = data_pos + item.compress_size
        check(raw[start+14:start+26] == bytes(12) and
              raw[stop:end] == struct.pack('<4sIII', b'PK\x07\x08', item.CRC, item.compress_size, item.file_size),
              f'Unrecognized class descriptor for {name}')
        enc = zlib.compressobj(level=9, wbits=-15)
        compressed = enc.compress(payload) + enc.flush()
        sizes = struct.pack('<III', zlib.crc32(payload), len(compressed), len(payload))
        result.extend(raw[start:data_pos])
        result.extend(compressed)
        result.extend(b'PK\x07\x08' + sizes)
        header[16:28] = sizes
    new_names = sorted(entries.keys() - central.keys())
    if new_names:
        # Produce standard ZIP records for added classes, never for existing entries.
        tmp = io.BytesIO()
        with zipfile.ZipFile(tmp, 'w', zipfile.ZIP_DEFLATED) as extra:
            for name in new_names:
                info = zipfile.ZipInfo(name, date_time=(2009, 1, 1, 0, 0, 0))
                info.create_system = 3
                info.external_attr = 0o100644 << 16
                extra.writestr(info, changed_bytes(name, entries[name]), zipfile.ZIP_DEFLATED, 9)
        temp = tmp.getvalue()
        with zipfile.ZipFile(io.BytesIO(temp)) as extra:
            for name, rec in central_records(temp, extra.infolist(), extra.start_dir):
                struct.pack_into('<I', rec, 42, len(result) + extra.getinfo(name).header_offset)
                central[name] = rec
            result.extend(temp[:extra.start_dir])
    check(len(entries) == len(central) < 65535, 'Unexpected entry count')
    central_start = len(result)
    for rec in central.values():
        result.extend(rec)
    result.extend(struct.pack('<4sHHHHIIH', b'PK\x05\x06', 0, 0, len(central), len(central),
                              len(result)-central_start, central_start, 0))
    with zipfile.ZipFile(io.BytesIO(result)) as jar:
        check(jar.namelist() == list(central), 'Archive order/bounds mismatch')
        for n in jar.namelist():
            check(jar.read(n) == entries[n], f'Failed decompression or checksum for {n}')
    return result


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--installer', action='store_true')
    ap.add_argument('--dummy', action='store_true', help='Use isolated Demo folder for installer testing only')
    args = ap.parse_args()
    check(sys.flags.optimize == 0, 'Do not disable builder checks with -O')
    os.chdir(ROOT)
    out = ROOT / 'Demo' if args.dummy else ROOT
    out.mkdir(exist_ok=True)
    check(out.resolve().is_relative_to(ROOT), 'Build folder is outside zip28')
    source = out / 'Source'
    raw = inputs(source)
    if args.dummy:
        script = (WORKSPACE / 'zip27/World27.js').read_bytes() + b'\n// installer-only test\n'
        modules = ['demo_module.py', 'demo_second.py']
    else:
        script = (ROOT / 'World28.js').read_bytes().decode('utf-8-sig').encode('utf-8')
        mods = ROOT / 'mods.json'
        modules = json.loads(mods.read_text(encoding='utf-8-sig')) if mods.is_file() else []
        check(b'var farm23=' in script, 'World28.js is missing the Lumbridge farm routine')
    with zipfile.ZipFile(io.BytesIO(raw)) as src:
        entries = {n: src.read(n) for n in src.namelist()}
        check(len(entries) == len(src.namelist()), 'Duplicate filenames in baseline')
    prior = dict(entries)
    history = {}
    entries[TARGET] = update_script(entries[TARGET], script)
    if entries[TARGET] != prior[TARGET]:
        report_edit(history, TARGET, 'World28.js', sha(prior[TARGET]), sha(entries[TARGET]))
    invoke(entries, modules, history)
    chunks, _ = script_helpers()
    check(b''.join(p[1] for p in chunks(entries[TARGET])) == script, 'Native patch altered the worker script')
    changed = {n for n, val in entries.items() if prior.get(n) != val}
    check(changed, 'No change to V10.8')
    check('installer/test/Example.class' not in entries or args.dummy, 'Unexpected fixture class in release')
    if args.dummy:
        check(len(history['core/game/world/map/Point.class']) == 2, 'Sequential update was lost')
    (out / 'module-edits.json').write_text(json.dumps(history, indent=2, sort_keys=True)+'\n',encoding='utf-8')
    changes = {}
    for label in SUPPORTED:
        if label == 'V10.8':
            changes[label] = len(changed)
            continue
        with zipfile.ZipFile(source / (label+'.jar')) as old:
            check(set(old.namelist()) <= set(entries), 'New archive must cover all baseline classes')
            changes[label] = sum(1 for name, value in entries.items() if name not in old.NameToInfo or
                                 old.getinfo(name).CRC != zlib.crc32(value) or old.getinfo(name).file_size != len(value))
    result = rebuild(raw, entries, changed)
    del raw, entries, prior
    write_program(source, 'V10.9', result)
    conf = dict(folder='LivingWorld-V10.9', current='V10.9', milestone=MILESTONE,
                hash=sha(result), sources=SUPPORTED, changes=changes)
    del result
    (out / 'build.json').write_text(json.dumps(conf, indent=2) + '\n', encoding='ascii')
    print('Verified', conf['current'], conf['hash'], conf['changes'])
    if args.installer:
        os.chdir(out)
        import delta
        delta.main()
        load_module(ROOT / 'build.py', 'build28_installers')


if __name__ == '__main__':
    main()
