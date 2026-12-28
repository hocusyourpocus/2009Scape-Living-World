import os,sys,subprocess,hashlib,shutil,tempfile,zipfile,json
from pathlib import Path
BASE=Path(sys.argv[1]).resolve(); PATCH=Path(sys.argv[2]).resolve()
passed=0
def check(ok,name):
    global passed
    if not ok:raise AssertionError(name)
    passed+=1; print('PASS '+name)
def state(path):
    return {str(p.relative_to(path)):hashlib.sha256(p.read_bytes()).hexdigest() for p in path.rglob('*') if p.is_file() and not any(x.startswith('.livingworld-client') for x in p.relative_to(path).parts)}
def call(mode,path,success):
    p=subprocess.run([sys.executable,str(PATCH/'patch_client.py'),mode,str(path)],capture_output=True,text=True)
    if (p.returncode==0)!=success:
        print(p.stdout,p.stderr);raise AssertionError(mode+' unexpected exit')
    return p
with tempfile.TemporaryDirectory(prefix='lwclient-installer-test-') as tmp:
    root=Path(tmp);game=root/'game';shutil.copytree(BASE,game)
    # Sentinel fixtures demonstrate unrelated files are not touched, not actual saves/cache.
    for relative in ('server.jar','data/cache/sentinel','data/players/sentinel','plugins/plsto','launch.bat'):
        p=game/relative;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b'UNRELATED SYNTHETIC DATA')
    before=state(game)
    call('install',game,True)
    after=state(game)
    changed={k for k in before.keys()|after.keys() if before.get(k)!=after.get(k)}
    check(changed=={'client.jar','plugins/LoginTimer/plugin.class','plugins/MiniMenuQOL/plugin.class','plugins/RememberMyLogin/plugin.class','plugins/XPDropPlugin/plugin.class'},'install changes only five intended files')
    call('verify',game,True);check(True,'installed verification')
    call('install',game,True);check(after==state(game),'idempotent re-install')
    target=game/'plugins/LoginTimer/plugin.class';old=target.read_bytes();target.unlink()
    call('verify',game,False);check(True,'removed patched plugin detected')
    target.write_bytes(old)
    call('rollback',game,True);check(before==state(game),'byte-exact rollback including unchanged settings/server/cache/saves')
    bad=root/'bad';shutil.copytree(BASE,bad)
    with (bad/'client.jar').open('ab') as f:f.write(b'x')
    snap=state(bad);call('install',bad,False);check(snap==state(bad),'unknown client hash rejected without changes')
    badp=root/'badplugin';shutil.copytree(BASE,badp)
    with (badp/'plugins/XPDropPlugin/plugin.class').open('ab') as f:f.write(b'x')
    snap=state(badp);call('install',badp,False);check(snap==state(badp),'unknown plugin hash rejected without changes')
    skip=root/'skip';shutil.copytree(BASE,skip);shutil.rmtree(skip/'plugins/XPDropPlugin')
    call('install',skip,True);call('verify',skip,True);check(not (skip/'plugins/XPDropPlugin').exists(),'missing optional plugin not installed')
    call('rollback',skip,True);check(not (skip/'plugins/XPDropPlugin').exists(),'optional plugin rollback preserves absence')
    cfg=root/'custom';shutil.copytree(BASE,cfg)
    (cfg/'plugins').rename(cfg/'customPlugins')
    c=json.loads((cfg/'config.json').read_text());c['pluginsFolder']='customPlugins';(cfg/'config.json').write_text(json.dumps(c))
    snap=state(cfg);call('install',cfg,True);call('rollback',cfg,True);check(snap==state(cfg),'custom in-game plugin folder install/rollback')
    outside=root/'outside';shutil.copytree(BASE,outside)
    c=json.loads((outside/'config.json').read_text());c['pluginsFolder']='../untrusted';(outside/'config.json').write_text(json.dumps(c))
    snap=state(outside);call('install',outside,False);check(snap==state(outside),'out-of-game plugin folder rejected')
    contaminated=root/'contaminated';shutil.copytree(BASE,contaminated)
    call('install',contaminated,True)
    with (contaminated/'client.jar').open('ab') as f:f.write(b'x')
    snap=state(contaminated);call('rollback',contaminated,False);check(snap==state(contaminated),'rollback refuses independently modified client')
print('INSTALLER TESTS PASSED',passed)
if len(sys.argv)>3:
    V1=Path(sys.argv[3]).resolve()
    with tempfile.TemporaryDirectory(prefix='lwclient-upgrade-test-') as tmp:
        game=Path(tmp)/'game';shutil.copytree(BASE,game)
        pristine=state(game)
        def v1(mode,success=True):
            p=subprocess.run([sys.executable,str(V1/'patch_client.py'),mode,str(game)],capture_output=True,text=True)
            if (p.returncode==0)!=success:raise AssertionError(p.stdout+p.stderr)
        v1('install');prior=state(game)
        call('install',game,True);call('verify',game,True)
        check(state(game)!=prior,'V1 upgraded to cumulative V2')
        call('rollback',game,True);check(state(game)==prior,'V2 rollback restores exact V1 state')
        v1('verify');v1('rollback');check(state(game)==pristine,'V1 rollback after V2 rollback restores original')
        v1('install')
        with (game/'client.jar').open('ab') as f:f.write(b'altered')
        original=state(game);call('install',game,False);check(state(game)==original,'altered V1 rejected without writes')
    print('CUMULATIVE INSTALLER TESTS PASSED',passed)

if len(sys.argv)>4:
    V2=Path(sys.argv[4]).resolve()
    with tempfile.TemporaryDirectory(prefix='lwclient-v2-upgrade-') as tmp:
        game=Path(tmp)/'game';shutil.copytree(BASE,game)
        orig=state(game)
        def old(version,mode):
            r=subprocess.run([sys.executable,str(version/'patch_client.py'),mode,str(game)],capture_output=True,text=True)
            if r.returncode:raise AssertionError(r.stdout+r.stderr)
        old(V2,'install');v2=state(game)
        call('install',game,True);call('verify',game,True)
        check(state(game)!=v2,'verified direct V2 upgrades to V3')
        call('rollback',game,True);check(state(game)==v2,'V3 rollback restores exact direct V2')
        old(V2,'rollback');check(state(game)==orig,'direct V2 rollback restores pristine original')
        old(V1,'install');v1=state(game);old(V2,'install');v2=state(game)
        call('install',game,True);call('verify',game,True)
        check(state(game)!=v2,'V1-to-V2 chain upgrades to V3')
        call('rollback',game,True);check(state(game)==v2,'V3 chain rollback restores byte-exact V2')
        old(V2,'rollback');check(state(game)==v1,'V2 chain rollback restores byte-exact V1')
        old(V1,'rollback');check(state(game)==orig,'V1 chain rollback restores original')
        old(V2,'install')
        with (game/'client.jar').open('ab') as f:f.write(b'unknown')
        prev=state(game);call('install',game,False);check(state(game)==prev,'unknown modified V2 rejected without changes')
    print('V3 CUMULATIVE INSTALLER TESTS PASSED',passed)
