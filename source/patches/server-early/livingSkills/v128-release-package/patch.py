from pathlib import Path
import argparse, base64, datetime, hashlib, json, os, shutil, socket, sys, zipfile

HERE = Path(__file__).resolve().parent
PAYLOAD = json.loads((HERE / 'payload.json').read_text(encoding='utf-8'))
BASES = PAYLOAD['bases']
RELEASE = PAYLOAD['release_fingerprint']
RESOURCE = 'local/livingworld/Autonomy11.js'
LABEL = 'Living World V12.8'
BACKUP_PREFIX = 'livingworld-v12.8-backup-'

def digest(b): return hashlib.sha256(b).hexdigest().upper()
def sha(p):
    h = hashlib.sha256()
    with p.open('rb') as f:
        for part in iter(lambda: f.read(1024 * 1024), b''): h.update(part)
    return h.hexdigest().upper()

def fingerprint(p):
    h = hashlib.sha256()
    with zipfile.ZipFile(p) as z:
        for i in z.infolist():
            h.update(i.filename.encode('utf-8')); h.update(b'\0'); h.update(hashlib.sha256(z.read(i)).digest())
    return h.hexdigest().upper()

def ensure_closed():
    try:
        with socket.create_connection(('127.0.0.1', 43595), timeout=.35): pass
    except OSError: return
    raise RuntimeError('A local server is listening on port 43595. Close the game and server console first.')

def transform(name, old, spec):
    if digest(old) != spec['before']: raise RuntimeError('Unexpected original entry: ' + name)
    if name == RESOURCE:
        out = (HERE / 'Autonomy11.js').read_bytes()
        for marker in (b'skillprobe126', b'farmprobe', b'experienceMultiplier', b'hunterProbe126', b'qa:'):
            if marker in out: raise RuntimeError('Test-only code in release payload')
    else:
        result = bytearray(); pos = 0
        for start, end, encoded in spec['changes']:
            if not pos <= start <= end <= len(old): raise RuntimeError('Invalid delta: ' + name)
            result.extend(old[pos:start]); result.extend(base64.b64decode(encoded, validate=True)); pos = end
        result.extend(old[pos:]); out = bytes(result)
    if digest(out) != spec['after']: raise RuntimeError('Payload checksum mismatch: ' + name)
    return out

def build(src, dst):
    base = fingerprint(src)
    if base not in BASES: raise RuntimeError('This patch requires verified V12.5, V12.6 or V12.7. No changes made.')
    entries = BASES[base]['entries']; changed = set(entries)
    with zipfile.ZipFile(src) as a, zipfile.ZipFile(dst, 'w') as z:
        names = a.namelist()
        if any(names.count(n) != 1 for n in changed): raise RuntimeError('Unexpected or duplicate patch entry')
        for i in a.infolist():
            old = a.read(i)
            z.writestr(i, transform(i.filename, old, entries[i.filename]) if i.filename in changed else old)
    with zipfile.ZipFile(dst) as z:
        if z.testzip() is not None or z.namelist() != names: raise RuntimeError('Generated server JAR failed validation')
    if fingerprint(dst) != RELEASE: raise RuntimeError('Generated server does not match the tested release fingerprint')
    return sha(dst)

def install(game):
    ensure_closed(); jar = game / 'server.jar'
    if not jar.is_file(): raise RuntimeError('server.jar not found in ' + str(game))
    current = fingerprint(jar)
    if current == RELEASE:
        print(LABEL + ' is already installed. No changes made.'); return
    if current not in BASES: raise RuntimeError('Unrecognized server. Install verified V12.5, V12.6 or V12.7 first. Nothing changed.')
    before = sha(jar); stamp = datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f')
    backup = game / (BACKUP_PREFIX + stamp); tmp = game / ('server.jar.v12.8-' + stamp + '.tmp')
    try:
        after = build(jar, tmp)
        if sha(jar) != before: raise RuntimeError('server.jar changed during validation; close it and try again.')
        backup.mkdir(); shutil.copy2(jar, backup / 'server.jar')
        if sha(backup / 'server.jar') != before: raise RuntimeError('Backup verification failed')
        (backup / 'manifest.json').write_text(json.dumps({'before':before,'after':after,'base':current,'release':RELEASE},indent=2), encoding='utf-8')
        os.replace(tmp, jar)
        if sha(jar) != after: raise RuntimeError('Installed JAR checksum mismatch; restore the backup.')
    finally:
        if tmp.exists(): tmp.unlink()
    print('Installed ' + LABEL + '\nBackup: ' + str(backup) + '\nSHA256: ' + after)
    print('Player files, economy database, launcher and cache were not changed.')

def rollback(game):
    ensure_closed(); jar = game / 'server.jar'
    if not jar.is_file(): raise RuntimeError('server.jar not found')
    current = sha(jar)
    for backup in sorted(game.glob(BACKUP_PREFIX + '*'), reverse=True):
        m = backup / 'manifest.json'
        if not m.is_file(): continue
        state = json.loads(m.read_text(encoding='utf-8'))
        if state.get('after') != current or state.get('release') != RELEASE: continue
        prev = backup / 'server.jar'
        if not prev.is_file() or sha(prev) != state.get('before') or state.get('base') not in BASES or fingerprint(prev) != state.get('base'):
            raise RuntimeError('Backup verification failed. Nothing changed.')
        tmp = game / 'server.jar.v12.8-rollback.tmp'
        if tmp.exists(): raise RuntimeError('Rollback temporary file already exists. Nothing changed.')
        try:
            shutil.copy2(prev, tmp); os.replace(tmp, jar)
        finally:
            if tmp.exists(): tmp.unlink()
        print('Restored verified ' + BASES[state['base']]['version'] + ' server. Backup preserved; all saves retained.'); return
    raise RuntimeError('No matching verified backup for the current server. Nothing changed.')

def main():
    if sys.version_info < (3,8): raise RuntimeError('Python 3.8 or newer is required.')
    p = argparse.ArgumentParser(description=LABEL)
    p.add_argument('action',choices=('install','rollback'))
    p.add_argument('game',nargs='?',type=Path,default=Path.home()/'2009scape/singleplayer/game')
    a = p.parse_args(); {'install':install,'rollback':rollback}[a.action](a.game.resolve())

if __name__ == '__main__':
    try: main()
    except (RuntimeError, OSError, ValueError, zipfile.BadZipFile, KeyError) as e:
        print('ERROR:', e, file=sys.stderr); sys.exit(1)
