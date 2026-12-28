"""Bundle only the verified offline delta, Windows launchers and release notes."""
import csv
import hashlib
import io
import json
import os
from pathlib import Path
import re
import sys
import zipfile

sys.dont_write_bytecode = True
from assemble import ROOT, SUPPORTED, MILESTONE, TARGET


def get(path):
    data = Path(path).read_bytes()
    return data.decode('utf-16' if data.startswith((b'\xff\xfe', b'\xfe\xff')) else 'utf-8-sig')


def digest(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest().upper()


def main():
    if sys.flags.optimize or sys.argv[1:] not in ([], ['--dummy']):
        raise RuntimeError('Run archive.py with checks enabled and no arguments for a release.')
    demo = '--dummy' in sys.argv
    os.chdir(ROOT/'Demo' if demo else ROOT)
    root = Path('LivingWorld-V10.9')
    base = json.loads(get('build.json'))
    info = json.loads(get('release-meta.json'))
    assert all(info[k] == v for k, v in base.items())
    assert info['folder'] == root.name and info['current'] == 'V10.9'
    assert info['milestone'] == MILESTONE and info['sources'] == SUPPORTED
    revision = info['hash']
    assert revision == digest('Source/V10.9.jar')
    assert info['payload'] == digest(root/'Files/Update.gz')
    assert revision in get(root/'Files/Setup.ps1') and info['payload'] in get(root/'Files/Setup.ps1')
    install = get('install-checks.log')
    assert install.count('PASS ') == 94 and install.strip().endswith('FINISHED 94') and revision in install
    for k, h in SUPPORTED.items():
        assert digest('Source/'+k+'.jar') == h and 'PASS '+k+' exact backup and installation' in install
    csv_data = list(csv.reader(io.StringIO(get(root/'Review/Server-changes.csv'))))
    assert csv_data[0] == ['Server entry', *['From '+key for key in SUPPORTED], 'Result SHA-256']
    changes = {row[0]: row[1:] for row in csv_data[1:]}
    assert len(changes) == len(csv_data)-1
    for col, k in enumerate(SUPPORTED):
        assert sum(row[col] != 'Keep' for row in changes.values()) == info['changes'][k]
    unchanged = info['entries'] - info['changes']['V10.8']
    added = sum(row[-2] == 'Add' for row in changes.values())
    modified = info['changes']['V10.8']-added
    records = get('records.txt').strip()
    assert records == (f'Verified {unchanged} unmodified local JAR records byte-for-byte, '
                       f'{added} new and {modified} changed.')
    with zipfile.ZipFile('Source/V10.9.jar') as jar:
        assert len(jar.infolist()) == info['entries']
        for path, row in changes.items():
            assert row[-1] == hashlib.sha256(jar.read(path)).hexdigest().upper()
        assert TARGET in changes and changes[TARGET][-2] == 'Update'
        if demo:
            assert changes['installer/test/Example.class'][-2] == 'Add'
        else:
            assert 'installer/test/Example.class' not in jar.namelist()
            assert changes['core/game/system/MoneyPouch.class'][-2] == 'Keep'
            assert changes['core/game/system/MoneyPouch.class'][-3] == 'Add'
    files = ['Install.cmd', 'Uninstall.cmd', 'Verify.cmd', 'Files/Setup.ps1',
             'Files/Update.gz', 'Review/Server-changes.csv']
    for file in files[:3]:
        assert digest(root/'Files/Setup.ps1') in get(root/file) and 'V10.9' in get(root/file)
    def write(name, contents):
        assert name not in files and (root/name).resolve().is_relative_to(root.resolve())
        (root/name).write_bytes(contents)
        files.append(name)
    def note(name, text):
        assert text.strip() and '%%' not in text and not re.search(r'(?i)C:\\Users\\', text)
        write(name, ('\r\n'.join(text.strip().splitlines())+'\r\n').encode('utf-8-sig'))
    note('Readme.txt', get('Readme.txt'))
    note('Review/Installer-checks.txt', install)
    note('Review/Tests.txt', get('Tests.txt')+'\n\nInstalled server SHA-256\n'+revision+'\n\n'+records)
    for name, h in [('GE-items.csv','BA371DF0C1D4E0252C195C22AE17A75E0452BBE7746BC946FC0FAE6A6D6A3014'),
                    ('Farming-destinations.csv','749C72DE0DA7FBE0A163C987C30F1576FC6BC5B7ABB923E305BB9C0E77908C19')]:
        earlier = ROOT.parent/'zip27/LivingWorld-V10.8'/name
        assert digest(earlier) == h
        write(name, earlier.read_bytes())
    for name in ['Farm-vendors.csv','Vendor-stock.csv']:
        data = get(name)
        rows = list(csv.reader(io.StringIO(data)))
        assert len(rows) > 1 and len(rows[0]) >= 2 and all(len(row) == len(rows[0]) for row in rows)
        if name == 'Farm-vendors.csv':
            assert len(rows) == 46 and len({tuple(row) for row in rows[1:]}) == 45
        note(name, data)
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name in sorted(files):
            path = root/name
            assert path.is_file() and path.resolve().is_relative_to(root.resolve())
            z.write(path, root.name+'/'+name)
    with zipfile.ZipFile(buf) as z:
        assert z.testzip() is None and len(z.namelist()) == len(set(files))
        for name in files:
            assert z.read(root.name+'/'+name) == (root/name).read_bytes()
    if demo:
        print('Checked the installer fixture in memory only.', len(files), 'files')
        return
    out = Path('2009Scape-Living-World-V10.9.zip')
    assert out.resolve().parent == ROOT and not out.is_symlink()
    out.write_bytes(buf.getvalue())
    assert out.read_bytes() == buf.getvalue()
    print('Verified', len(files), 'files,', out.name, out.stat().st_size, digest(out))


if __name__ == '__main__':
    main()
