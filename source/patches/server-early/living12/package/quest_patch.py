"""Completion-only patch for one verified local server build. No save files are edited."""
from pathlib import Path
import datetime, hashlib, json, os, shutil, struct, sys, zipfile

BASE='1963f73f129b903f5a745b2817cd2a2843b1b758a5a1e0fccf91d46b6a8e7835'
REPO='core/game/node/entity/player/link/quest/QuestRepository.class'
ECON='core/game/system/command/sets/LocalEconomy.class'
BOT='core/game/bots/AIPlayer.class'
SAVER='core/game/node/entity/player/info/login/PlayerSaver.class'
API='core/api/ContentAPIKt.class'
HELPER='local/quest/AutoCompletedQuest'
HERE=Path(__file__).resolve().parent
U2=lambda n:struct.pack('>H',n)
U4=lambda n:struct.pack('>I',n)
def sha(path):
    with open(path,'rb') as f: return hashlib.file_digest(f,'sha256').hexdigest() if hasattr(hashlib,'file_digest') else hashlib.sha256(f.read()).hexdigest()
def pool(b):
    n=struct.unpack_from('>H',b,8)[0]; p=10; cp=[None]*n; i=1
    while i<n:
        t=b[p]; a=p; p+=1
        if t==1:
            l=int.from_bytes(b[p:p+2],'big'); p+=2
        else:l={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
        cp[i]=(t,b[p:p+l],a,p+l);p+=l;i+=1+(t in (5,6))
    return cp,p
def patch_economy(b):
    # Register after normal quest modules, before the existing journal button binder.
    replacements=[
        (b'// Bind only Read Journal buttons.',b"J('local.quest.AutoCompletedQuest').install();\n// Bind only Read Journal buttons."),
        (b'function compose(p,q,name,info){',b"function compose(p,q,name,info){\n  if(q && J('local.quest.AutoCompletedQuest').isMarker(q))return [green+'Completed'+dark+'   /   '+q.getQuestPoints()+(q.getQuestPoints()===1?' quest point':' quest points'),'',blue+'This quest is not playable in this build.',blue+'Marked complete by the local-world patch.',blue+'Quest points are included automatically.',blue+'No item or XP rewards were granted.'];")
    ]
    for anchor,new in replacements:
        cp,_=pool(b); hits=[(v,a,z) for c in cp if c and c[0]==1 for _,v,a,z in [c] if anchor in v]
        assert len(hits)==1 and hits[0][0].count(anchor)==1,anchor
        v,a,z=hits[0]; v=v.replace(anchor,new);assert len(v)<65535
        b=b[:a]+b'\x01'+U2(len(v))+v+b[z:]
    return b
def patch_repo(b):
    cp,p=pool(b); n=len(cp); utf=lambda s:b'\x01'+U2(len(s.encode()))+s.encode()
    desc='(Ljava/util/Map;Lcore/game/node/entity/player/link/quest/Quest;)I'
    extra=utf(HELPER)+b'\x07'+U2(n)+utf('stage')+utf(desc)+b'\x0c'+U2(n+2)+U2(n+3)+b'\x0a'+U2(n+1)+U2(n+4)
    b=b[:8]+U2(n+6)+b[10:p]+extra+b[p:]
    cp,p=pool(b); u2=lambda pos:struct.unpack_from('>H',b,pos)[0]; u4=lambda pos:struct.unpack_from('>I',b,pos)[0]
    def s(i):return cp[i][1].decode('utf8','replace')
    p+=6; p+=2+2*u2(p)
    for kind in ('field','method'):
        cnt=u2(p);p+=2
        for _ in range(cnt):
            _,name,d,attrs=struct.unpack_from('>HHHH',b,p);p+=8
            for _ in range(attrs):
                size=u4(p+2)
                if kind=='method' and s(name)=='getStage' and s(d)=='(Lcore/game/node/entity/player/link/quest/Quest;)I' and s(u2(p))=='Code':
                    c=p+6;cl=u4(c+4);old=b[c+8:c+8+cl]
                    assert old==bytes.fromhex('2ab400042bb6000cb8000db9002f0200c00030b60031ac'),old.hex()
                    assert u2(c+8+cl)==0
                    # Keep ordinary retrieval identical, except the helper returns stage 100 for marker objects.
                    new=bytes.fromhex('2ab400042b')+b'\xb8'+U2(n+5)+b'\xac'
                    blob=b[c:c+4]+U4(len(new))+new+U2(0)+U2(0)
                    return b[:p+2]+U4(len(blob))+blob+b[p+6+size:]
                p+=6+size
    raise RuntimeError('Expected stage method not found')
def patch_saver(b):
    cp,p=pool(b); n=len(cp); utf=lambda s:b'\x01'+U2(len(s.encode()))+s.encode()
    desc='(Lcore/game/node/entity/player/link/quest/QuestRepository;)Ljava/util/Map;'
    extra=utf(HELPER)+b'\x07'+U2(n)+utf('saveList')+utf(desc)+b'\x0c'+U2(n+2)+U2(n+3)+b'\x0a'+U2(n+1)+U2(n+4)
    b=b[:8]+U2(n+6)+b[10:p]+extra+b[p:]
    cp,p=pool(b);u2=lambda pos:struct.unpack_from('>H',b,pos)[0];u4=lambda pos:struct.unpack_from('>I',b,pos)[0]
    def s(i):return cp[i][1].decode('utf8','replace')
    p+=6;p+=2+2*u2(p)
    for kind in ('field','method'):
        cnt=u2(p);p+=2
        for _ in range(cnt):
            _,name,d,attrs=struct.unpack_from('>HHHH',b,p);p+=8
            for _ in range(attrs):
                size=u4(p+2)
                if kind=='method' and s(name)=='saveQuests' and s(d)=='(Lorg/json/simple/JSONObject;)V' and s(u2(p))=='Code':
                    c=p+6;cl=u4(c+4);old=b[c+8:c+8+cl]
                    expected=b'\xb6'+U2(1425)
                    assert old[50:53]==expected and old.count(expected)==1
                    return b[:c+8+50]+b'\xb8'+U2(n+5)+b[c+8+53:]
                p+=6+size
    raise RuntimeError('Expected quest saver method not found')
def add_helper_ref(b, name, desc):
    cp,p=pool(b);n=len(cp);utf=lambda s:b'\x01'+U2(len(s.encode()))+s.encode()
    extra=utf(HELPER)+b'\x07'+U2(n)+utf(name)+utf(desc)+b'\x0c'+U2(n+2)+U2(n+3)+b'\x0a'+U2(n+1)+U2(n+4)
    return b[:8]+U2(n+6)+b[10:p]+extra+b[p:],n+5
def edit_method(b,name,desc,edit,replace=False):
    cp,p=pool(b);u2=lambda pos:struct.unpack_from('>H',b,pos)[0];u4=lambda pos:struct.unpack_from('>I',b,pos)[0]
    def s(i):return cp[i][1].decode('utf8','replace')
    p+=6;p+=2+2*u2(p)
    for kind in ('field','method'):
        cnt=u2(p);p+=2
        for _ in range(cnt):
            _,n,d,attrs=struct.unpack_from('>HHHH',b,p);p+=8
            for _ in range(attrs):
                size=u4(p+2)
                if kind=='method' and s(n)==name and s(d)==desc and s(u2(p))=='Code':
                    c=p+6;cl=u4(c+4);old=b[c+8:c+8+cl];new=edit(old)
                    if not replace:
                        assert len(new)==len(old)
                        return b[:c+8]+new+b[c+8+cl:]
                    # Straight-line delegate; remove obsolete branch and local-debug tables.
                    assert u2(c+8+cl)==0
                    blob=b[c:c+4]+U4(len(new))+new+U2(0)+U2(0)
                    return b[:p+2]+U4(len(blob))+blob+b[p+6+size:]
                p+=6+size
    raise RuntimeError('Expected method not found: '+name)
def at_offset(old,pos,target,replacement):
    assert old[pos:pos+len(target)]==target and len(target)==len(replacement),(pos,old[pos:pos+len(target)].hex(),target.hex())
    return old[:pos]+replacement+old[pos+len(target):]
R='Lcore/game/node/entity/player/link/quest/QuestRepository;'
Q='Lcore/game/node/entity/player/link/quest/Quest;'
P='Lcore/game/node/entity/player/Player;'
E='Lcontent/data/Quests;'
def patch_points(b):
    b,i=add_helper_ref(b,'effectivePoints','(I)I')
    def getter(old):
        assert old==bytes.fromhex('2ab40013ac')
        return old[:-1]+b'\xb8'+U2(i)+b'\xac'
    b=edit_method(b,'getPoints','()I',getter,True)
    b,i=add_helper_ref(b,'visiblePoints','('+R+')I')
    b=edit_method(b,'syncronizeTab','('+P+')V',lambda old:at_offset(old,4,bytes.fromhex('b40013'),b'\xb8'+U2(i)))
    b,i=add_helper_ref(b,'earnedPoints','('+Q+')I')
    # The real-point accumulator must never include virtual credit.
    b=edit_method(b,'syncPoints','()V',lambda old:at_offset(old,47,bytes.fromhex('b60026'),b'\xb8'+U2(i)))
    return b
def patch_save_points(b):
    b,i=add_helper_ref(b,'basePoints','('+R+')I')
    return edit_method(b,'saveQuests','(Lorg/json/simple/JSONObject;)V',lambda old:at_offset(old,25,b'\xb6'+U2(1422),b'\xb8'+U2(i)))
def patch_requirements(b):
    desc='('+P+E+'Z)Z'
    b,i=add_helper_ref(b,'requirement',desc)
    def edit(old):
        assert len(old)==104 and old[:3]==bytes.fromhex('2a120a') and old[-1]==0xac
        return bytes.fromhex('2a2b1c')+b'\xb8'+U2(i)+b'\xac'
    return edit_method(b,'hasRequirement',desc,edit,True)
def patch_bot_recovery(b):
    # The last return is the original branch target. Extending precisely there
    # preserves every existing branch offset and verification frame.
    b,i=add_helper_ref(b,'recoverPit','('+P+')V')
    cp,p=pool(b);u2=lambda pos:struct.unpack_from('>H',b,pos)[0];u4=lambda pos:struct.unpack_from('>I',b,pos)[0]
    def s(i):return cp[i][1].decode('utf8','replace')
    p+=6;p+=2+2*u2(p)
    for kind in ('field','method'):
        cnt=u2(p);p+=2
        for _ in range(cnt):
            _,n,d,attrs=struct.unpack_from('>HHHH',b,p);p+=8
            for _ in range(attrs):
                size=u4(p+2)
                if kind=='method' and s(n)=='tick' and s(d)=='()V' and s(u2(p))=='Code':
                    c=p+6;cl=u4(c+4);old=b[c+8:c+8+cl]
                    assert old==bytes.fromhex('2ab7007b2ab6007cb6007d99000e2ab6007c2ab8007eb6007f2ab60023b600809d0003b1'),old.hex()
                    new=old[:-1]+b'\x2a\xb8'+U2(i)+b'\xb1'
                    blob=b[c:c+4]+U4(len(new))+new+b[c+8+cl:c+size]
                    return b[:p+2]+U4(len(blob))+blob+b[c+size:]
                p+=6+size
    raise RuntimeError('Expected AI tick not found')
def build(src,dst):
    assert sha(src)==BASE,'Incompatible base JAR'
    helper=(HERE/'AutoCompletedQuest.class').read_bytes()
    with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst,'w') as z:
        assert a.namelist().count(REPO)==a.namelist().count(ECON)==a.namelist().count(SAVER)==a.namelist().count(API)==a.namelist().count(BOT)==1
        assert HELPER+'.class' not in a.namelist()
        for r in a.infolist():
            b=a.read(r.filename)
            if r.filename==REPO:b=patch_points(patch_repo(b))
            if r.filename==ECON:b=patch_economy(b)
            if r.filename==SAVER:b=patch_save_points(patch_saver(b))
            if r.filename==API:b=patch_requirements(b)
            if r.filename==BOT:b=patch_bot_recovery(b)
            z.writestr(r,b)
        z.writestr(HELPER+'.class',helper,compress_type=zipfile.ZIP_DEFLATED)
    with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst) as z:
        assert a.namelist()+[HELPER+'.class']==z.namelist()
        for x,y in zip(a.infolist(),z.infolist()):
            if x.filename not in (REPO,ECON,SAVER,API,BOT):assert (x.CRC,x.file_size)==(y.CRC,y.file_size),x.filename
def backup_folders(game):
    return sorted(game.glob('quest-completion-v3-backup-*'),reverse=True)
def install(game):
    game=Path(game).resolve();jar=game/'server.jar'
    current=sha(jar)
    if current!=BASE:raise SystemExit('Requires the verified base V10.10 maintenance build. If V1 or V2 completion is installed, uninstall that version first. No changes made.')
    stamp=datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f')
    backup=game/('quest-completion-v3-backup-'+stamp);backup.mkdir()
    shutil.copy2(jar,backup/'server.jar')
    tmp=game/('server.jar.quest-'+stamp+'.tmp')
    try:
        build(jar,tmp)
        result={'before':current,'after':sha(tmp)}
        (backup/'manifest.json').write_text(json.dumps(result,indent=2),encoding='utf8')
        os.replace(tmp,jar)
    finally:
        if tmp.exists(): tmp.unlink()
    print('Installed. Backup:',backup,'\nBefore:',result['before'],'\nAfter:',result['after'])
def rollback(game):
    game=Path(game).resolve();jar=game/'server.jar'
    for backup in backup_folders(game):
        mf=backup/'manifest.json'
        if not mf.exists():continue
        m=json.loads(mf.read_text())
        if sha(jar)!=m['after']:continue
        assert sha(backup/'server.jar')==m['before']==BASE,'Backup integrity failed'
        tmp=game/('server.jar.quest-rollback-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f')+'.tmp')
        try:
            shutil.copy2(backup/'server.jar',tmp);os.replace(tmp,jar)
        finally:
            if tmp.exists():tmp.unlink()
        print('Rolled back. Backup retained:',backup);return
    raise SystemExit('No matching backup. Current server may have changed; no changes made.')
if __name__=='__main__':
    act=sys.argv[1] if len(sys.argv)>1 else 'install'
    game=sys.argv[2] if len(sys.argv)>2 else Path.home()/'2009scape/singleplayer/game'
    if act=='install':install(game)
    elif act=='rollback':rollback(game)
    else:raise SystemExit('Use install or rollback.')


