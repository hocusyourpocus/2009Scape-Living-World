"""Seal the verified installer, extracted client evidence and release notes. Never include a game tree."""
from qualification import *
from results import render
SECTIONS=('Source/Client16','reports/Clients16')
L=K/ZNAME
def content(folder,extensions=None):
 assert folder.is_dir()
 for f in sorted(folder.rglob('*')):
  assert not f.is_symlink() and f.resolve().is_relative_to(folder)
  if not f.is_file():continue
  name=f.relative_to(folder).as_posix()
  if extensions is not None and f.suffix.lower() not in extensions:continue
  yield (name,f.read_bytes())
def core():
 with ZipFile(P) as z:
  assert z.testzip() is None
  contents={}
  for n in z.namelist():
   assert n.startswith(ROOT_NAME+'/')
   name=n[len(ROOT_NAME)+1:]
   if name!='SHA256SUMS.txt':contents[name]=z.read(n)
  assert z.read(ROOT_NAME+'/SHA256SUMS.txt')==('\n'.join(digest(b)+'  '+n for n,b in sorted(contents.items()))+'\n').encode('utf8')
  assert 'NOT-FOR-USE.txt' not in contents
  return contents
def validated():
 assert sha(C/'candidate.jar')==sha(OUT/'V3/server.jar')
 assert sha(P)==H
 assert read(DOCS/'reports/freeze.json')['C']['server'].upper()==sha(OUT/'V3/server.jar')
 assert read(NATIVE)['jar'].upper()==sha(OUT/'V3/server.jar')
 matrix=read(K/'matrix.json')
 assert set(matrix)==set((*VARIANTS,'safety'))
 assert len(matrix['safety'])==7
 meta={row['ver']:row for row in read(K/'catalogs.json')}
 assert set(meta)==set(VARIANTS)
 for v in matrix:
  stamp=read(K/('done-'+H[:8]+'-'+v+'.json'))
  assert stamp['signature']==H and matrix[v]==stamp['data']
 for v in VARIANTS:
  r=matrix[v]
  assert r['start']==r['restored'] and r['archives']>=2
  assert r['server.jar']['catalog']==meta[v]['sNew'] and r['client.jar']['catalog']==meta[v]['cNew']
 for v in VERSIONS:
  host=read(Q/(v+'-server.json'))
  ui=read(Q/(v+'-client.json'))
  runtime=read(Q/(v+'-boot.json'))
  assert ui['trial']==host['trial']==runtime['trial']==H
  assert runtime['client']==ui['target']==matrix[v]['client.jar']['hash']
  assert runtime['server']==matrix[v]['server.jar']['hash']
  with ZipFile(K/'installed'/v/'server.jar')as actual,ZipFile(C/'candidate.jar')as agreed:
   script=actual.read(SCRIPT)
   assert script==agreed.read(SCRIPT)
   start=script.index(b'function findPortal14(')
   end=script.index(b'function approachPortal14(',start)
   assert digest(script[start:end])=='47EA861F012BED7460AEE11ACFDFCDC44A0F412ECED353511FA4F2855D7DF14D'
  assert len(runtime['boots'])==2 and len(runtime['pair'])==2
  assert all(t['result'].endswith('zero-then-64' if v=='V4R2' else 'classic')for t in runtime['boots'])
  assert runtime['boots'][0]['phase']=='default' and runtime['boots'][1]['phase']=='off'
  assert ui['source']==digest(bjson(outputs(NATIVE)))
  assert ui['nativeRows']>0 and len(ui['private'])==(1 if v=='V3' else 2)
  if v!='V3':
   assert host['archive']==runtime['server'] and len(host['checks'])>=78
  assert 'PASS' in host['legacy']
  print('Evidence checked',v,ui['nativeRows'],'native lines',flush=True)
 return True
def additions():
 a,b=SECTIONS
 yield b+'/Summary.md',render(K,Q)
 for n in ('catalogs.json','matrix.json','sources.json','Installer.md','Compatibility.md','Player-review.md'):
  yield b+'/'+n,(K/n).read_bytes()
 for n,d in content(Q,{'.png','.json'}):yield b+'/'+n,d
 for folder in ('src','tests'):
  for n,d in content(K/folder,{'.java','.js','.ps1'}):yield a+'/'+folder+'/'+n,d
 for n in ('DEVELOPMENT.md','base.py','clients.py','factory.py','testinstall.py','boot.py','clientchecks.py','hostchecks.py','ui.py','qualification.py','release.py','verify_input.py','results.py','Patch.ps1','Install.cmd','Restore.cmd','RestoreWorld.cmd','Check.cmd','Recover.cmd'):
  yield a+'/'+n,(K/n).read_bytes()
 for n in ('RuntimeLab.java',):yield a+'/tests/'+n,(W/'v13/nativeC'/n).read_bytes()
 yield a+'/tests/budget.tsv',(OLD/'v4/budget.tsv').read_bytes()
 for v in ('V3','V4'):
  for tag,n in (('budget','NativeBudget.java'),('render','ChatScreen.java')):
   yield a+'/tests/'+v+'/'+n,(OLD/'v4'/(tag+'-'+v)/n).read_bytes()
 yield a+'/delta.py',(W/'v12/delta.py').read_bytes()
 yield 'VerifyFiles.ps1',crlf((K/'VerifyFiles.ps1').read_text('ascii'))
 yield 'INSTALL.txt',crlf((K/'INSTALL.txt').read_text(encoding='utf8'))
def verify_title(n):
 assert n.strip()==n and not n.startswith(('/','\\')) and not any(t in n for t in ('\\','..',':'))
 bad={'private-backup','worlds','__pycache__','.git','players','playerstats','eco'}
 assert not set(n.lower().split('/'))&bad,n
 assert not n.lower().endswith(('.jar','.sqlite','.db','.pyc','.dmp','.dll','.exe','.bak')),n
def package():
 assert validated()
 files=core()
 def add(n,data):
  verify_title(n)
  assert n not in files,n
  if n.endswith(('.md','.json','.txt','.py','.ps1','.htm','.html','.js','.csv','.log')):
   assert str(Path.home()).lower().encode('utf8') not in data.lower() and Path.home().as_posix().lower().encode('utf8') not in data.lower(),n
  files[n]=data
 for n,d in additions():add(n,d)
 docs=DOCS
 assert docs.is_dir() and any(docs.iterdir())
 for n,d in content(docs):add(n,d)
 print(len(files)+1,'release files, longest relative name',max(map(len,files)))
 writezip(L,files)
 with tempfile.TemporaryDirectory(prefix='z-',dir=K)as f:
  folder=extract(L,Path(f))
  assert all((folder/n).read_bytes()==b for n,b in files.items())
  run(PS,'-NoProfile','-ExecutionPolicy','Bypass','-File',folder/'VerifyFiles.ps1')
 print('Clean extraction and checksums verified.',sha(L))
def smoke(v='V3'):
 assert v in VERSIONS
 record={'package':sha(L),'version':v}
 with tempfile.TemporaryDirectory(prefix='verify-',dir=K)as f:
  root=Path(f);patch=extract(L,root)
  for n,b in core().items():assert (patch/n).read_bytes()==b
  lab=helpers();fixture=root/'fixture';lab.setup(fixture)
  game=fixture/'game'
  for n in ('server.jar','client.jar'):shutil.copyfile(source(v)/n,game/n)
  prior=snapshot(game);saves=saved(game)
  record['check']=call(patch,game,'Check',expect='Compatible')
  assert snapshot(game)==prior
  record['install']=call(patch,game,'Install',expect='Installed Cognitive')
  assert saved(game)==saves
  installed=snapshot(game)
  for n in ('server.jar','client.jar'):assert sha(game/n)==read(K/'matrix.json')[v][n]['hash']
  record['repeat']=call(patch,game,'Install',expect='already installed')
  assert snapshot(game)==installed
  record['f6']=pair(v,game)
  shutil.copyfile(K/'tests/boot.js',fixture/'lab.js')
  started=time.monotonic()
  msg=run(JDK/'java.exe','-XX:ActiveProcessorCount=1','-XX:TieredStopAtLevel=1','-XX:-UsePerfData','-Xmx2450m','-Xss6m','-Djava.awt.headless=true','-Djava.io.tmpdir='+str(fixture/'tmp'),'-Duser.home='+str(fixture),'-cp','server.jar;..','RuntimeLab',cwd=game,timeout=720,log=False)
  result=[s for s in msg.splitlines() if s.startswith('BOOT_PASS default')]
  assert len(result)==1 and 'LAB_FINISHED' in msg and 'LAB_FAILURE' not in msg and 'Exception' not in msg,msg[-900:]
  record['boot']=result[0];record['startupSeconds']=round(time.monotonic()-started,3)
  db=game/'data/eco/grandexchange.db'
  with sqlite3.connect(db)as dbx:assert dbx.execute('PRAGMA integrity_check').fetchall()==[('ok',)]
  dbx.close()
  played=snapshot(game);assert played!=installed
  print('Installed ZIP boot + native checks passed',record['boot'],flush=True)
  record['restore']=call(patch,game,'Restore',expect='Prior software and world restored')
  assert snapshot(game)==prior and sha(L)==record['package']
  backups=[snapshot(p/'before') for p in (fixture/'game.LW16').iterdir()]
  assert played in backups and prior in backups
  record['restored']=digest(bjson(prior));record['after']=digest(bjson(played))
  dump(K/('final-smoke-'+v+'.json'),record)
  print('PASS clean final ZIP',record)
if __name__=='__main__':
 if sys.argv[1]=='final':package()
 elif sys.argv[1]=='smoke':smoke(*(sys.argv[2:]))
 elif sys.argv[1]=='verify':validated()
 else:raise SystemExit('Use final, smoke or verify')