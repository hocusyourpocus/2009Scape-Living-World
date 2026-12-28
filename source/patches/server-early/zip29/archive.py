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
from assemble import ROOT, SUPPORTED, MILESTONE, TARGET, RELEASE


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
    root = Path('LivingWorld-V10.10')
    base = json.loads(get('build.json'))
    info = json.loads(get('release-meta.json'))
    assert all(info[k] == v for k, v in base.items())
    assert info['folder'] == root.name and info['current'] == 'V10.10'
    assert info['milestone'] == MILESTONE and info['sources'] == SUPPORTED
    revision = info['hash']
    assert revision == digest('Source/V10.10.jar')
    assert info['payload'] == digest(root/'Files/Update.gz')
    assert revision in get(root/'Files/Setup.ps1') and info['payload'] in get(root/'Files/Setup.ps1')
    install = get('install-checks.log')
    assert install.count('PASS ') == 112 and install.strip().endswith('FINISHED 112') and revision in install
    assert 'Checked payload '+info['payload'] in install
    assert 'Checked setup '+digest(root/'Files/Setup.ps1') in install
    if not demo:
        assert digest(RELEASE/'World29.jar') == revision
    for k, h in SUPPORTED.items():
        assert digest('Source/'+k+'.jar') == h and 'PASS '+k+' exact backup and installation' in install
    csv_data = list(csv.reader(io.StringIO(get(root/'Review/Server-changes.csv'))))
    assert csv_data[0] == ['Server entry', *['From '+key for key in SUPPORTED], 'Result SHA-256']
    changes = {row[0]: row[1:] for row in csv_data[1:]}
    assert len(changes) == len(csv_data)-1
    for col, k in enumerate(SUPPORTED):
        assert sum(row[col] != 'Keep' for row in changes.values()) == info['changes'][k]
    unchanged = info['entries'] - info['changes']['V10.9']
    added = sum(row[-2] == 'Add' for row in changes.values())
    modified = info['changes']['V10.9']-added
    records = get('records.txt').strip()
    assert records == (f'Verified {unchanged} unmodified local JAR records byte-for-byte, '
                       f'{added} new and {modified} changed.')
    with zipfile.ZipFile('Source/V10.10.jar') as jar:
        assert len(jar.infolist()) == info['entries']
        for path, row in changes.items():
            assert row[-1] == hashlib.sha256(jar.read(path)).hexdigest().upper()
        assert TARGET in changes and changes[TARGET][-2] == 'Update'
        if demo:
            assert changes['installer/test/Example.class'][-2] == 'Add'
        else:
            assert 'installer/test/Example.class' not in jar.namelist()
            assert changes['core/game/system/MoneyPouch.class'][-2] == 'Keep'
            assert changes['core/game/system/MoneyPouch.class'][-3] == 'Keep'
            assert changes['core/game/system/MoneyPouch.class'][-4] == 'Add'
    files = ['Install.cmd', 'Uninstall.cmd', 'Verify.cmd', 'Files/Setup.ps1',
             'Files/Update.gz', 'Review/Server-changes.csv']
    for file in files[:3]:
        assert digest(root/'Files/Setup.ps1') in get(root/file) and 'V10.10' in get(root/file)
    def write(name, contents):
        assert name.lower() not in {x.lower() for x in files} and (root/name).resolve().is_relative_to(root.resolve())
        (root/name).write_bytes(contents)
        files.append(name)
    def note(name, text):
        assert text.strip() and '%%' not in text and not re.search(r'(?i)C:\\Users\\', text)
        write(name, ('\r\n'.join(text.strip().splitlines())+'\r\n').encode('utf-8-sig'))
    note('Review/Installer-checks.txt', install)
    previous_files = {
        'GE-items.csv': 'BA371DF0C1D4E0252C195C22AE17A75E0452BBE7746BC946FC0FAE6A6D6A3014',
        'Farming-destinations.csv': '749C72DE0DA7FBE0A163C987C30F1576FC6BC5B7ABB923E305BB9C0E77908C19',
        'Vendor-stock.csv': 'B6869433CD2B4C5308A3A49335AD066F91066F8B4429FB2A19DD2FF0200A6EB9',
        'Farm-vendors.csv': '94FF30905987DAAA11C58C0503E1F40CD8A74C95E8B6B935F2355C78C766C543',
    }
    input_dir = Path('fixture-notes') if demo else RELEASE
    if demo:
        input_dir.mkdir(exist_ok=True)
        (input_dir/'Readme.txt').write_text('V10.10 installer-only fixture')
        (input_dir/'Tests.txt').write_text('Synthetic test. Do not distribute.')
        (input_dir/'Fixture.csv').write_text('Vendor,Level\nTester,2\n')
    docs = {f.name: f for f in input_dir.iterdir() if f.suffix.lower() in ('.csv', '.txt')}
    assert 'Readme.txt' in docs and 'Tests.txt' in docs and 'V10.10' in get(docs['Readme.txt'])
    assert all(f.resolve().parent==input_dir.resolve() and f.is_file() for f in docs.values())
    for name, h in previous_files.items():
        if name not in docs:
            earlier = ROOT.parent/'zip28/LivingWorld-V10.9'/name
            assert digest(earlier) == h
            write(name, earlier.read_bytes())
    for name, f in sorted(docs.items()):
        data = get(f)
        if name.lower().endswith('.csv'):
            rows = list(csv.reader(io.StringIO(data)))
            assert len(rows) > 1 and len(rows[0]) >= 2 and all(len(row) == len(rows[0]) for row in rows), name
        if name == 'Tests.txt':
            note('Review/Tests.txt', data+'\n\nInstalled server SHA-256\n'+revision+'\n\n'+records)
        else:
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
    out = Path('2009Scape-Living-World-V10.10.zip')
    assert out.resolve().parent == ROOT and not out.is_symlink()
    out.write_bytes(buf.getvalue())
    assert out.read_bytes() == buf.getvalue()
    print('Verified', len(files), 'files,', out.name, out.stat().st_size, digest(out))


if __name__ == '__main__':
    main()
