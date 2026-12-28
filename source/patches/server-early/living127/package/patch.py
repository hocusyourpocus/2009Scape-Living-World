from pathlib import Path
import hashlib,struct,zipfile,os,shutil,datetime,json,sys,sqlite3,socket
import quest_patch, identity_patch, level99_patch
BASE_FINGERPRINTS={'2F68D0C9E24C3FEC328ED8048C8FEE232EE2B638FE50BBEA7BEF807E9B996FAC':'V124','9A4D34C80980968D66C60F5900D3690ECB29E59864E8B9E407BBD676F628EFBB':'V123','E43B4037ADBB1BC9AAD975EE8A0627F3EDCFDDF013A68387008A5F260C027915':'V123N','C49AB6CF57CDC7C9F917D41AA72D6EFB9FFA66CA3ED23FE540A4A15CE3266921':'V122','2C7F373AD10681BB39E5BC193D61B3B0231EF51B100E38FEF2157661FB0460B8':'V121','63482E3908616F94F1F6DBCF65B357A981C419D0108D43BA20FC5A0B380A724A':'V12','B8D2F00D096E5720814DFE205AE5B09B1BC4C71614ECD534FFD5A6A49E4D756E': 'V10', '1A1BFC442FD7D3B2ACFB967247B537AB4F1AC59B9EB0AF9ED2F53BCD38A49E6D': 'V3', 'B294FD0FFC39D3F0AE56D71A8FFE2A87E183C9F03D198881815A2F043D3C706A': 'V11'}
ECON='core/game/system/command/sets/LocalEconomy.class'
RESOURCE='local/livingworld/Autonomy11.js'
IDENTITY='local/livingworld/IdentityIndex.class'
HERE=Path(__file__).resolve().parent
def sha(p):
    h=hashlib.sha256()
    with open(p,'rb') as f:
        for chunk in iter(lambda:f.read(1024*1024),b''):h.update(chunk)
    return h.hexdigest().upper()
def ensure_closed():
    try:
        with socket.create_connection(('127.0.0.1',43595),timeout=.3):pass
    except OSError:return
    raise SystemExit('A local server is listening on port 43595. Close it before installing or uninstalling.')
def pool_patch(b):
    n=struct.unpack_from('>H',b,8)[0];p=10;out=[b[:10]]
    pairs=[
        (b'worldTarget:500,boats:',b'worldTarget:1800,boats:'),
        (b'::worldbots [0-500]',b'::worldbots [0-1800]'),
        (b'+args[1]>500',b'+args[1]>1800'),
        (b'Use ::worldbots 0 to 500',b'Use ::worldbots 0 to 1800'),
        (b' settleTown();dockOrders();',b' v11.settle();dockOrders();'),
        (b'st.setString(1,JSON.stringify(S))',b'st.setString(1,v11.serialize())'),
        (b'unfilled=goal-online-(pcQueue?pcQueue.left:0)',b'unfilled=v11.capacity(goal,online,pcQueue?pcQueue.left:0)'),
        (b'var w=list[i],road=roads[(i*137)%roads.length]\n if(!allowedRoad21(road,w))road=openRoads21[(i*137)%openRoads21.length]',b'var w=list[i],road=v11.road(w,i)'),
        (b'unfilled--;nameField.set(b,new java.lang.String(w.name));restoreLook(b,w);outfit(b,w.job,w)',b'unfilled--;nameField.set(b,new java.lang.String(w.name));restoreLook(b,w);outfit(b,w.job,w);v11.spawned(residents[i],i)'),
        (b'var v=residents[j]\n if(activeWorker(v))AI.deregister(v.b.getUid())',b'var v=residents[j]\n if(activeWorker(v)){v11.depart(v);AI.deregister(v.b.getUid())}'),
        (b' if((msg=benchTalk(r,t,phrase,p))){}',b' if((msg=v11.chat(r,t,phrase,p))){}\n else if((msg=benchTalk(r,t,phrase,p))){}'),
        (b'var TownPulse=Java.extend(Pulse,',b"var v11=eval(String(new java.lang.String(J('core.game.system.command.sets.LocalEconomy').class.getResourceAsStream('/local/livingworld/Autonomy11.js').readAllBytes(),'UTF-8')))\nvar TownPulse=Java.extend(Pulse,"),
        (b' age++\n if(age%10===0)gather()',b' age++;v11.begin()\n if(age%10===0)gather()'),
        (b'min(residents.length,12);k++',b'min(residents.length,v11.budget());k++'),
        (b'if(v)walkTown(v,i)',b'if(v)v11.walk(v,i)'),
        (b' var way=PF.find(l,new L(r[t],r[t+1],0)),q=way.getPoints().peekLast()',b' if(!v11.path())return\n var way=PF.find(l,new L(r[t],r[t+1],0)),q=way.getPoints().peekLast()'),
        (b' }catch(e){if(!lastFault||age-lastFault>=30)',b' v11.after()\n }catch(e){if(!lastFault||age-lastFault>=30)'),
        (b' if(!msg&&raw.indexOf(r.name)>=0)',b' if(!msg&&raw.indexOf(r.name)>=0)'),
    ]
    pairs=pairs[:-1]
    hits=[0]*len(pairs)
    for i in range(1,n):
        # long/double occupy two constant-pool slots
        if p<0:raise RuntimeError('bad pool')
        if getattr(pool_patch,'skip',False):pool_patch.skip=False;continue
        a=p;t=b[p];p+=1
        if t==1:
            l=struct.unpack_from('>H',b,p)[0];p+=2;v=b[p:p+l];p+=l
            for j,(old,new) in enumerate(pairs):
                c=v.count(old)
                if c:hits[j]+=c;v=v.replace(old,new)
            if len(v)>65535:raise RuntimeError('constant too long')
            out.extend((b'\x01'+struct.pack('>H',len(v)),v))
        else:
            l={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t];p+=l
            out.append(b[a:p])
            if t in (5,6):pool_patch.skip=True
    if hits!=[1]*len(pairs):raise RuntimeError('Unexpected patch anchors: '+str(hits))
    out.append(b[p:]);return b''.join(out)

def fingerprint(path):
    h=hashlib.sha256()
    with zipfile.ZipFile(path) as z:
        for i in z.infolist():
            h.update(i.filename.encode('utf8'));h.update(b'\0');h.update(hashlib.sha256(z.read(i)).digest())
    return h.hexdigest().upper()
def classify(src):
    return BASE_FINGERPRINTS.get(fingerprint(src))
def build(src,dst):
    version=classify(src)
    if not version:raise RuntimeError('Requires verified V10.10 maintenance, Quest Completion V3, Living World V11.6, or V12/V12.1/V12.2/V12.3 (with or without announcements)/V12.4.')
    mid=None
    try:
        if version=='V10':
            mid=dst.with_name(dst.name+'.quest.tmp');quest_patch.BASE=quest_patch.sha(src);quest_patch.build(src,mid)
            if classify(mid)!='V3':raise RuntimeError('Bundled quest stage did not match verified V3 contents')
            src=mid;version='V3'
        code=(HERE/'Autonomy11.js').read_bytes()
        with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst,'w') as z:
            if (IDENTITY in a.namelist())!=(version in ('V121','V122','V123','V123N','V124')) or a.namelist().count(ECON)!=1 or (RESOURCE in a.namelist())!=(version in ('V11','V12','V121','V122','V123','V123N','V124')):raise RuntimeError('Unexpected jar entries')
            for r in a.infolist():
                data=a.read(r.filename)
                if r.filename==ECON:
                    if version=='V3':data=pool_patch(data)
                    if version not in ('V121','V122','V123','V123N','V124'):data=identity_patch.apply(data)
                if r.filename==RESOURCE:data=code
                if r.filename==level99_patch.TARGET and version not in ('V123N','V124'):data=level99_patch.modify(data)
                z.writestr(r,data)
            if version=='V3':z.writestr(RESOURCE,code,compress_type=zipfile.ZIP_DEFLATED)
            if version not in ('V121','V122','V123','V123N','V124'):z.writestr(IDENTITY,(HERE/IDENTITY).read_bytes(),compress_type=zipfile.ZIP_DEFLATED)
            if version not in ('V123N','V124'):z.writestr(level99_patch.HELPER,(HERE/level99_patch.HELPER).read_bytes(),compress_type=zipfile.ZIP_DEFLATED)
        with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst) as z:
            assert z.testzip() is None
            assert z.namelist()==a.namelist()+([RESOURCE] if version=='V3' else [])+([IDENTITY] if version not in ('V121','V122','V123','V123N','V124') else [])+([level99_patch.HELPER] if version not in ('V123N','V124') else [])
            assert all((r.CRC,r.file_size)==(z.getinfo(r.filename).CRC,z.getinfo(r.filename).file_size) for r in a.infolist() if r.filename not in (ECON,RESOURCE,level99_patch.TARGET))
        return sha(dst)
    finally:
        if mid and mid.exists():mid.unlink()
def install(game):
    ensure_closed()
    jar=game/'server.jar'
    before=sha(jar);version=classify(jar)
    if not version:raise SystemExit('Requires V10.10 maintenance, Quest Completion V3 V11.6, or V12/V12.1/V12.2/V12.3 (with or without announcements)/V12.4. Nothing changed.')
    stamp=datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f')
    backup=game/('livingworld-v12.5-backup-'+stamp);backup.mkdir()
    shutil.copy2(jar,backup/'server.jar')
    tmp=game/('server.jar.v12.5-'+stamp+'.tmp')
    launcher=game.parent/'launch.bat'
    old_target=1800 if version in ('V11','V12','V121','V122','V123','V123N','V124') else 500
    db=game/'data/eco/grandexchange.db'
    if db.exists():
        try:
            with sqlite3.connect(str(db),timeout=2) as conn:
                row=conn.execute('SELECT state FROM hybrid_world_v2').fetchone()
                if row:old_target=max(0,min(1800 if version in ('V11','V12','V121','V122','V123','V123N','V124') else 500,int(json.loads(row[0])['settings']['worldTarget'])))
        except (sqlite3.Error,ValueError,KeyError,TypeError):pass
    cfg=None
    try:
        after=build(jar,tmp)
        manifest={'before':before,'after':after,'oldTarget':old_target}
        if launcher.exists():
            data=launcher.read_bytes()
            old=b'-Xmx2G -Xms2G -jar server.jar';new=b'-Xmx4G -Xms2G -jar server.jar'
            if data.count(old)==1:
                shutil.copy2(launcher,backup/'launch.bat');cfg=launcher.with_name('launch.bat.v12.5.tmp');cfg.write_bytes(data.replace(old,new));manifest['launcher_before']=sha(launcher);manifest['launcher_after']=sha(cfg)
        (backup/'manifest.json').write_text(json.dumps(manifest,indent=2))
        os.replace(tmp,jar)
        if cfg:
            try:os.replace(cfg,launcher)
            except OSError:
                shutil.copy2(backup/'server.jar',tmp);os.replace(tmp,jar);raise
        else:print('Launcher unchanged. Ensure server maximum heap is at least 4 GiB for 1800 bots.')
    finally:
        if tmp.exists():tmp.unlink()
        if cfg and cfg.exists():cfg.unlink()
    print('Installed; backup:',backup,'\nSHA256:',after)
def rollback(game):
    ensure_closed()
    jar=game/'server.jar';current=sha(jar)
    for b in sorted(game.glob('livingworld-v12.5-backup-*'),reverse=True):
        m=b/'manifest.json'
        if not m.exists():continue
        mf=json.loads(m.read_text())
        if mf['after']!=current:continue
        if sha(b/'server.jar')!=mf['before'] or not classify(b/'server.jar'):raise RuntimeError('Backup hash mismatch')
        launcher=game.parent/'launch.bat'
        restore_launcher='launcher_after' in mf and launcher.exists() and sha(launcher)==mf['launcher_after']
        if restore_launcher and sha(b/'launch.bat')!=mf['launcher_before']:raise RuntimeError('Launcher backup hash mismatch')
        db=game/'data/eco/grandexchange.db'
        if db.exists():
            with sqlite3.connect(str(db),timeout=2) as conn:
                table=conn.execute("SELECT 1 FROM sqlite_master WHERE type='table' AND name='hybrid_world_v2'").fetchone()
                row=conn.execute('SELECT state FROM hybrid_world_v2').fetchone() if table else None
                if row:
                    state=json.loads(row[0]);state['settings']['worldTarget']=mf.get('oldTarget',500)
                    conn.execute('UPDATE hybrid_world_v2 SET state=?',(json.dumps(state,separators=(',',':')),))
        tmp=game/'server.jar.v12.5rollback.tmp'
        try:shutil.copy2(b/'server.jar',tmp);os.replace(tmp,jar)
        finally:
            if tmp.exists():tmp.unlink()
        if restore_launcher:
            cfg=launcher.with_name('launch.bat.v12.5rollback.tmp')
            try:shutil.copy2(b/'launch.bat',cfg);os.replace(cfg,launcher)
            finally:
                if cfg.exists():cfg.unlink()
        elif 'launcher_after' in mf:print('Launcher edited since install; preserved your changes.')
        print('Rollback complete. Backup preserved; saved bot data retained.');return
    raise SystemExit('No matching backup; current server untouched.')
if __name__=='__main__':
    act=sys.argv[1]
    if act=='build': print(build(Path(sys.argv[2]),Path(sys.argv[3])))
    else:
        g=Path(sys.argv[2]).resolve() if len(sys.argv)>2 else Path.home()/'2009scape/singleplayer/game'
        if act=='install':install(g)
        elif act=='rollback':rollback(g)
        else:raise SystemExit('Use install or rollback.')



