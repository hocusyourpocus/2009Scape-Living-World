"""Install the original offline milestone hook without distributing the native class."""
import argparse, datetime, hashlib, json, os, shutil, socket, struct, zipfile
from pathlib import Path

ROOT=Path(__file__).resolve().parent
TARGET='core/game/node/entity/skill/LevelUp.class'
HELPER='local/livingworld/Level99News.class'
ORIGINAL='b6c5016e73cd9cefc2da750b4049dd761cae01221d2d014457d898c85b650521'
PREFIX='level99-announcements-backup-'

def sha(data): return hashlib.sha256(data).hexdigest()
def filehash(path):
    h=hashlib.sha256()
    with path.open('rb') as f:
        for chunk in iter(lambda:f.read(1024*1024),b''):h.update(chunk)
    return h.hexdigest()
def u2(n):return struct.pack('>H',n)
def utf(s):
    b=s.encode('ascii');return b'\x01'+u2(len(b))+b

def modify(data):
    if sha(data)!=ORIGINAL:raise ValueError('Unsupported LevelUp.class fingerprint; no game files changed.')
    n=struct.unpack_from('>H',data,8)[0];p=10;i=1
    while i<n:
        t=data[p];p+=1
        if t==1:
            l=struct.unpack_from('>H',data,p)[0];p+=2+l
        else:
            p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
            if t in (5,6):i+=1
        i+=1
    # Existing static-level 99 branch: skip AI; native human news; preserve human skillcape handling.
    old=bytes.fromhex('2a b6 00 16 9a 00 3c 2a b6 00 17 b2 00 0c 1b 32 ba 00 18 00 00 b8 00 19')
    # Call our shared news hook before the AI guard; keep the branch destination and length unchanged.
    new=bytes.fromhex('2a 1b 1c b8')+u2(n+5)+bytes.fromhex('2a b6 00 16 9a 00 36')+b'\x00'*11
    assert len(new)==len(old)==24
    tail=data[p:]
    if tail.count(old)!=1:raise ValueError('Native news instruction anchor mismatch')
    pool=utf('local/livingworld/Level99News')+b'\x07'+u2(n)+utf('announce')+utf('(Lcore/game/node/entity/player/Player;II)V')+b'\x0c'+u2(n+2)+u2(n+3)+b'\x0a'+u2(n+1)+u2(n+4)
    return data[:8]+u2(n+6)+data[10:p]+pool+tail.replace(old,new,1)

def build(src,dst):
    with zipfile.ZipFile(src) as a:
        if a.namelist().count(TARGET)!=1 or HELPER in a.namelist():raise ValueError('Already patched or unsupported server archive; nothing changed.')
        target=modify(a.read(TARGET))
        with zipfile.ZipFile(dst,'w') as z:
            for info in a.infolist():z.writestr(info,target if info.filename==TARGET else a.read(info))
            z.writestr(HELPER,(ROOT/HELPER).read_bytes(),compress_type=zipfile.ZIP_DEFLATED)
        with zipfile.ZipFile(dst) as z:
            if z.testzip() is not None or z.namelist()!=a.namelist()+[HELPER]:raise RuntimeError('Archive validation failed')
            for info in a.infolist():
                if info.filename!=TARGET and (info.CRC,info.file_size)!=(z.getinfo(info.filename).CRC,z.getinfo(info.filename).file_size):raise RuntimeError('Unrelated entry changed')
    return filehash(dst)

def ensure_closed():
    try:
        with socket.create_connection(('127.0.0.1',43595),timeout=.3):pass
    except OSError:return
    raise RuntimeError('Close the running 2009Scape server before proceeding.')

def install(game):
    ensure_closed();jar=game/'server.jar'
    before=filehash(jar);stamp=datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f');tmp=game/('server.jar.level99-'+stamp+'.tmp')
    try:
        after=build(jar,tmp)
        if filehash(jar)!=before:raise RuntimeError('Server changed while preparing patch; nothing installed.')
        backup=game/(PREFIX+stamp);backup.mkdir();shutil.copy2(jar,backup/'server.jar')
        if filehash(backup/'server.jar')!=before:raise RuntimeError('Backup verification failed')
        (backup/'manifest.json').write_text(json.dumps({'before':before,'after':after},indent=2))
        os.replace(tmp,jar)
        print('Installed level-99 announcements. Backup:',backup)
    finally:
        if tmp.exists():tmp.unlink()

def rollback(game):
    ensure_closed();jar=game/'server.jar';current=filehash(jar)
    for backup in sorted(game.glob(PREFIX+'*'),reverse=True):
        manifest=backup/'manifest.json'
        if not manifest.is_file():continue
        m=json.loads(manifest.read_text());src=backup/'server.jar'
        if m['after']!=current:continue
        if filehash(src)!=m['before']:raise RuntimeError('Backup verification failed')
        tmp=game/'server.jar.level99-rollback.tmp'
        try:
            shutil.copy2(src,tmp);os.replace(tmp,jar)
        finally:
            if tmp.exists():tmp.unlink()
        print('Restored previous server. Saved world and character data unchanged.');return
    raise RuntimeError('No exact matching backup; current server unchanged.')

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('action',choices=['install','rollback']);p.add_argument('game',type=Path,nargs='?',default=Path.home()/'2009scape/singleplayer/game');a=p.parse_args()
    (install if a.action=='install' else rollback)(a.game.resolve())
