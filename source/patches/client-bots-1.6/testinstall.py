from factory import *
from concurrent.futures import ThreadPoolExecutor
from contextlib import contextmanager
def snapshot(root):
 h=hashlib.sha256();rows=[]
 for p in sorted(root.rglob('*')):
  n=p.relative_to(root).as_posix()
  if p.is_file():rows.append((n,sha(p)))
  else:rows.append((n+"/",""))
 return rows
def saved(root):return [item for item in snapshot(root) if item[0] not in ('client.jar','server.jar')]
def extract(package,root):
 with ZipFile(package)as z:
  assert z.testzip() is None and all(f.startswith(ROOT_NAME+'/') and '..' not in f and ':' not in f for f in z.namelist())
  z.extractall(root)
 patch=root/ROOT_NAME
 rows=(patch/'SHA256SUMS.txt').read_text(encoding='utf8').splitlines()
 for row in rows:
  h,n=row.split('  ',1);assert sha(patch/n)==h,n
 assert len(rows)+1==sum(f.is_file() for f in patch.rglob('*'))
 return patch
def sample(game,v):
 for n in ('data/players','data/world','data/characters','data/save','data/cache','worldprops','cache/empty dir','plugins'):(game/n).mkdir(exist_ok=True,parents=True)
 for name in ['client.jar','server.jar']:shutil.copyfile(source(v)/name, game/name)
 dump(game/'config.json',{'world':3,'ip_address':'127.0.0.1','money':'0','custom':'Scope16'})
 dump(game/'worldprops/config.json',{'bots':500,'xp':1.0,'custom':{'serverHost':'127.0.0.1'}})
 dump(game/'data/players/Hal.json',{'id':99,'inventory':[[995,1],[1511,22]],'pouch':2147483647,'friends':['Cal'],'skills':[1,2,5,1,99]})
 dump(game/'data/characters/Cal.json',{'location':[2187,3384,0],'friendship':64,'pouch':348978})
 dump(game/'data/world/snapshot.json',{'residents':[{'name':'Lambda','cash':348978,'xp':743,'contact':17}]})
 (game/'data/save/ledger.bak').write_bytes(b'gp 16 fixture \x00'+bytes(range(256))*7)
 (game/'plugins/debug-user.txt').write_text('fixture')
@contextmanager
def trial(package,v,base=None):
 with tempfile.TemporaryDirectory(prefix='i-',dir=K) as name:
  root=Path(name);patch=extract(package,root)
  game=root/'World One';sample(game,base or v)
  yield root,patch,game
def call(patch,game,action,code=0,expect='',receipt=None):
 start=time.monotonic()
 args=['-Receipt',str(receipt)] if receipt else ['-ServerJar',str(game/'server.jar')]
 msg=run(PS,'-NoProfile','-Sta','-ExecutionPolicy','Bypass','-File',patch/'Patch.ps1','-Action',action,'-NonInteractive',*args,expect=code,log=False)
 if expect and expect not in msg:raise RuntimeError(f"{expect}: {msg}")
 print(game.parent.name,action,'OK',round(time.monotonic()-start,2),msg.strip().splitlines()[-1][:92],flush=True)
 return round(time.monotonic()-start,3)
def exercise(package,v,quick=False,extra=False):
 t=ALIASES.get(v,v);dev=package.name=='dry.zip'
 with trial(package,v) as (root,patch,game):
  journal=game.with_name(game.name+'.LW16')
  prior=snapshot(game);personal=saved(game)
  record={'target':v,'start':digest(bjson(prior)),'data':digest(bjson(personal)),'timings':{}}
  times=record['timings']
  if not quick:
   times['check']=call(patch,game,'Check',expect='Compatible')
   assert not journal.exists() and snapshot(game)==prior
  times['install']=call(patch,game,'Install',expect='Installed Cognitive')
  assert saved(game)==personal
  roots=list(journal.iterdir());assert len(roots)==1 and snapshot(roots[0]/'before')==prior
  assert (roots[0]/'receipt.json').is_file() and (roots[0]/'complete.json').is_file()
  for n in ['server.jar','client.jar']:
   wanted=OUT/t/('preview.jar' if n=='server.jar' and dev else n)
   f=game/n;count=compare(wanted,f,order=v!='R2122')
   record[n]={'entries':count,'hash':sha(f),'catalog':catalog(f)}
  if not dev and package.name=='trial.zip' and v==t:
   ready=K/'installed'/v
   ready.mkdir(exist_ok=True,parents=True)
   for item in ('server.jar','client.jar'):shutil.copyfile(game/item,ready/item)
   dump(ready/'ready.json',{'trial':sha(package),'server':sha(ready/'server.jar'),'client':sha(ready/'client.jar')})
  dump(game/'data/players/Hal.json',{'pouch':99999999999999,'xp':1527,'contacts':75})
  (game/'cache/extra').write_text('new activity')
  post=snapshot(game)
  record['afterPlay']=digest(bjson(post))
  if not quick:
   times['repeat']=call(patch,game,'Install',expect='already installed')
   assert snapshot(game)==post and list(journal.iterdir())==roots
  if extra:
   old=roots[0]/'before/data/characters/Cal.json';contents=old.read_bytes()
   old.write_bytes(b'bad')
   times['bad backup']=call(patch,game,'Restore',1,'backup checksum mismatch')
   assert snapshot(game)==post
   old.write_bytes(contents)
   times['world reset']=call(patch,game,'RestoreWorld',expect='data restored')
   assert saved(game)==personal and sha(game/'server.jar')==record['server.jar']['hash']
   assert sha(game/'client.jar')==record['client.jar']['hash']
   (game/'data/save/late.json').write_text('{"pouch":100000000000000}')
  after=snapshot(game)
  times['restore']=call(patch,game,'Restore',expect='Prior software and world restored')
  assert snapshot(game)==prior
  archives=[snapshot(p/'before') for p in journal.iterdir() if (p/'before').is_dir()]
  assert prior in archives and post in archives and after in archives
  record['restored']=digest(bjson(snapshot(game)));record['archives']=len(archives)
  print('PASS',v,record['restored'],flush=True)
  return record
def safety(package):
 records={}
 with trial(package,'V3') as (root,patch,game):
  v3=game/'client.jar';backup=v3.read_bytes();shutil.copyfile(source('V4R2')/'client.jar',v3)
  prior=snapshot(game)
  records['crosspair']=call(patch,game,'Install',1,'Unsupported or mismatched')
  assert snapshot(game)==prior;v3.write_bytes(backup)
  with ZipFile(v3,'a')as z:z.writestr('extra.txt',b'modified')
  prior=snapshot(game)
  records['extra resource']=call(patch,game,'Install',1,'Unsupported or mismatched')
  assert snapshot(game)==prior;v3.write_bytes(backup)
  prior=snapshot(game)
  m=patch/'server-V3/patch.json';b=m.read_bytes()
  m.write_bytes(b+b' ')
  records['manifest']=call(patch,game,'Install',1,'damaged or mismatched')
  assert snapshot(game)==prior;m.write_bytes(b)
  p=next((patch/'server-V3/files').iterdir());raw=p.read_bytes();p.write_bytes(raw+b'\x00')
  records['payload']=call(patch,game,'Install',1,'Patch data damaged')
  assert snapshot(game)==prior;p.write_bytes(raw)
  script=patch/'Patch.ps1';clean=script.read_text(encoding='ascii')
  marker='[IO.Directory]::Move($stage,$game)'
  assert clean.count(marker)==1
  script.write_text(clean.replace(marker,marker+"\n        throw 'Controlled post-swap failure'"),encoding='ascii')
  records['post-swap']=call(patch,game,'Install',1,'previous world was restored automatically')
  assert snapshot(game)==prior
  marker='[IO.Directory]::Move($game,$before)'
  assert clean.count(marker)==1
  script.write_text(clean.replace(marker,marker+'\n    exit 47'),encoding='ascii')
  records['simulated interruption']=call(patch,game,'Install',47,'Recovery receipt')
  assert not game.exists()
  script.write_text(clean,encoding='ascii')
  receipt=next(p/'receipt.json' for p in root.glob('*.LW16/*') if (p/'before').is_dir())
  records['recovery']=call(patch,game,'Recover',expect='Recovered the previous',receipt=receipt)
  assert snapshot(game)==prior
 return records
def matrix(package,out,versions=VARIANTS,detailed=True):
 ident=sha(package)
 def work(v):
  stamp=K/('done-'+ident[:8]+'-'+v+'.json')
  if stamp.is_file() and detailed:
   stored=json.loads(stamp.read_text())
   if stored['signature']==ident:return stored['data']
  result=safety(package) if v=='safety' else exercise(package,v,not detailed,detailed and v=='V3')
  if detailed:dump(stamp,{'signature':ident,'data':result})
  return result
 with ThreadPoolExecutor(max_workers=2) as pool:
  checks={v:pool.submit(work,v) for v in versions}
  if detailed:checks['safety']=pool.submit(work,'safety')
  results={v:t.result() for v,t in checks.items()}
 dump(K/out,results);return results
if __name__=='__main__':
 pkg=K/sys.argv[1]
 if sys.argv[2]=='matrix':matrix(pkg,'matrix.json')
 elif sys.argv[2]=='safety':print(safety(pkg))
 else: print(exercise(pkg,sys.argv[2],extra='extra' in sys.argv))
