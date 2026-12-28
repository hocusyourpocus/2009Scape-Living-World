from pathlib import Path
import hashlib,struct,zipfile,os,shutil,datetime,json,sys,sqlite3,socket
BASE='C0CB1DAC230A6F42084A41B460652374F5D149060BF43CBA3B5A018A962FEA52'
ECON='core/game/system/command/sets/LocalEconomy.class'
RESOURCE='local/livingworld/Autonomy11.js'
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
def build(src,dst):
    if sha(src)!=BASE:raise RuntimeError('Requires exact Quest Completion V3 server build.')
    code=(HERE/'Autonomy11.js').read_bytes()
    with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst,'w') as z:
        if a.namelist().count(ECON)!=1 or RESOURCE in a.namelist():raise RuntimeError('Unexpected jar entries')
        for r in a.infolist():z.writestr(r,pool_patch(a.read(r)) if r.filename==ECON else a.read(r))
        z.writestr(RESOURCE,code,compress_type=zipfile.ZIP_DEFLATED)
    with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst) as z:
        assert z.testzip() is None
        assert z.namelist()==a.namelist()+[RESOURCE]
        assert all((r.CRC,r.file_size)==(z.getinfo(r.filename).CRC,z.getinfo(r.filename).file_size) for r in a.infolist() if r.filename!=ECON)
    return sha(dst)
def install(game):
    ensure_closed()
    jar=game/'server.jar'
    if sha(jar)!=BASE:raise SystemExit('Requires V10.10 maintenance with Quest Completion V3 installed. Nothing changed.')
    stamp=datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f')
    backup=game/('livingworld-v11-backup-'+stamp);backup.mkdir()
    shutil.copy2(jar,backup/'server.jar')
    tmp=game/('server.jar.v11-'+stamp+'.tmp')
    launcher=game.parent/'launch.bat'
    old_target=500
    db=game/'data/eco/grandexchange.db'
    if db.exists():
        try:
            with sqlite3.connect(str(db),timeout=2) as conn:
                row=conn.execute('SELECT state FROM hybrid_world_v2').fetchone()
                if row:old_target=max(0,min(500,int(json.loads(row[0])['settings']['worldTarget'])))
        except (sqlite3.Error,ValueError,KeyError,TypeError):pass
    cfg=None
    try:
        after=build(jar,tmp)
        manifest={'before':BASE,'after':after,'oldTarget':old_target}
        if launcher.exists():
            data=launcher.read_bytes()
            old=b'-Xmx2G -Xms2G -jar server.jar';new=b'-Xmx4G -Xms2G -jar server.jar'
            if data.count(old)==1:
                shutil.copy2(launcher,backup/'launch.bat');cfg=launcher.with_name('launch.bat.v11.tmp');cfg.write_bytes(data.replace(old,new));manifest['launcher_before']=sha(launcher);manifest['launcher_after']=sha(cfg)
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
    for b in sorted(game.glob('livingworld-v11-backup-*'),reverse=True):
        m=b/'manifest.json'
        if not m.exists():continue
        mf=json.loads(m.read_text())
        if mf['after']!=current:continue
        if sha(b/'server.jar')!=BASE:raise RuntimeError('Backup hash mismatch')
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
        tmp=game/'server.jar.v11rollback.tmp'
        try:shutil.copy2(b/'server.jar',tmp);os.replace(tmp,jar)
        finally:
            if tmp.exists():tmp.unlink()
        if restore_launcher:
            cfg=launcher.with_name('launch.bat.v11rollback.tmp')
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


