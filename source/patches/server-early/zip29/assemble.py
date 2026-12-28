"""Assemble the V10.10 offline installer from release29/World29.jar."""
import argparse
import hashlib
import io
import json
import os
from pathlib import Path, PurePosixPath
import runpy
import sys
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parent
SOURCE = ROOT.parent / 'zip28' / 'Source'
RELEASE = ROOT.parent / 'release29'
CURRENT = 'V10.10'
TARGET = 'core/game/system/command/sets/LocalEconomy.class'
MILESTONE = 'Summoning and Skill Merchants'
SUPPORTED = {
    'V10.3': '3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147',
    'V10.4': '9E60A27AE7CEF1C79AEDAC3ED900B043757D5BC3A6AF0578FB5760AFB5E65A1E',
    'V10.5': 'F327F023B2745449FB9F792A954BF1DB8B94DB72B1C721F52C61ACF7BB52D75D',
    'V10.6': '5A61E9A3CA7D4C519944696088DE13B8F63A69C24E3804C345DC0784B35DB1BC',
    'V10.7': 'CF5F57AC3F7611EFC715C0D41745ECB8C27035E72963ECCDF3FE00521BA67E30',
    'V10.8': 'CB81889B7E29DA203B3EF32AAC12222CB14B85771CAD1DED5085F2CEF20C5D84',
    'V10.9': '0FD4D9321B02CD5A9EF2A681752357F2A15C401D3A9E3158C8D3D561C4FFA0D9',
}


def sha(data):
    return hashlib.sha256(data).hexdigest().upper()


def save(path, data):
    path = path.absolute()
    assert path.resolve() == path and path.is_relative_to(ROOT)
    if path.exists() and path.read_bytes() == data:
        return
    temp = path.with_suffix('.building')
    assert temp.resolve() == temp
    temp.write_bytes(data)
    os.replace(temp, path)
    assert path.read_bytes() == data


def dummy_target(binary):
    before = ROOT.parent / 'zip28'
    proto = runpy.run_path(str(before / 'assemble.py'))
    with zipfile.ZipFile(io.BytesIO(binary)) as reader:
        entries = {n: reader.read(n) for n in reader.namelist()}
    runpy.run_path(str(before / 'demo_module.py'))['patch'](entries)
    chunks, repl = proto['script_helpers']()
    parts = chunks(entries[TARGET])
    pieces = [p[1] for p in parts]
    pieces[-1] += b'\n// installer-only test version 29\n'
    entries[TARGET] = repl(entries[TARGET], parts, pieces)
    return proto['rebuild'](binary, entries, {TARGET, 'core/game/world/map/Point.class'})


def verify_records(baseline, target, dummy):
    def records(data):
        with zipfile.ZipFile(io.BytesIO(data)) as z:
            rows = {}
            items = sorted(z.infolist(), key=lambda i: i.header_offset)
            offsets = [i.header_offset for i in items]+[z.start_dir]
            assert offsets[0] == 0
            for i, obj in enumerate(items):
                raw = memoryview(data)[offsets[i]:offsets[i+1]]
                name = obj.filename
                assert name not in rows
                content = z.read(obj)
                rows[name] = sha(content), sha(raw), content[:4] == b'\xca\xfe\xba\xbe'
            return rows
    old = records(baseline)
    new = records(target)
    assert new.keys() >= old.keys()
    assert ('installer/test/Example.class' in new) == dummy
    keep = 0
    for name, (h, rec, bytecode) in new.items():
        if name in old and old[name][0] == h:
            assert old[name][1] == rec, 'Recompressed unmodified record: '+name
            keep += 1
        else:
            assert name.endswith('.class') and bytecode
            assert not name.startswith('/') and '..' not in PurePosixPath(name).parts
            assert '\\' not in name and ':' not in name and PurePosixPath(name).as_posix() == name
            print('Update' if name in old else 'Add', name)
    assert new[TARGET][0] != old[TARGET][0]
    assert new['core/game/system/MoneyPouch.class'][0] == old['core/game/system/MoneyPouch.class'][0]
    msg = f'Verified {keep} unmodified local JAR records byte-for-byte, {len(new)-len(old)} new and {len(old)-keep} changed.'
    print(msg)
    Path('records.txt').write_text(msg+'\n', encoding='ascii')
    return len(new)-keep


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--dummy', action='store_true')
    args = parser.parse_args()
    if sys.flags.optimize:
        parser.error('Checks must be enabled.')
    out = ROOT / 'Demo' if args.dummy else ROOT
    out.mkdir(exist_ok=True)
    assert out.resolve() == out
    os.chdir(out)
    sources = out/'Source'
    sources.mkdir(exist_ok=True)
    for version, h in SUPPORTED.items():
        name = version + '.jar'
        data = (SOURCE / name).read_bytes()
        assert sha(data) == h, name
        save(sources / name, data)
    baseline = (sources/'V10.9.jar').read_bytes()
    target = dummy_target(baseline) if args.dummy else (RELEASE / 'World29.jar').read_bytes()
    assert sha(target) not in SUPPORTED.values()
    changed = verify_records(baseline, target, args.dummy)
    save(sources / (CURRENT+'.jar'), target)
    config = dict(folder='LivingWorld-'+CURRENT, current=CURRENT, milestone=MILESTONE,
                  hash=sha(target), sources=SUPPORTED, changes={'V10.9': changed})
    del data, baseline, target
    Path('build.json').write_text(json.dumps(config, indent=2)+'\n', encoding='ascii')
    import delta
    delta.main()
    runpy.run_path(str(ROOT/'build.py'))


if __name__ == '__main__':
    main()
