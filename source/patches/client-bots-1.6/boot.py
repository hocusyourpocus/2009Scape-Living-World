from testinstall import *
import importlib.util, sqlite3
def helpers():
 spec=importlib.util.spec_from_file_location('runtimeSetup',OLD/'native/run.py')
 lab=importlib.util.module_from_spec(spec);spec.loader.exec_module(lab)
 return lab
def pair(version,path):
 with tempfile.TemporaryDirectory(dir=K)as folder:
  target=Path(folder);client=path/'client.jar'
  javac(K/'tests/PairCheck.java',out=target,cp=client)
  checks=[]
  for folder,tag in [(source(version),'legacy'),(path,'enabled')]:
   if tag=='legacy':
    shutil.copyfile(folder/'server.jar',target/'server.jar')
    folder=target
   raw=java('rt4.PairCheck',tag,cp=f'{target};{client}',cwd=folder)
   checks += [s for s in raw.splitlines() if s.startswith('PASS ')]
  assert len(checks)==2
  return checks
def boot(v,path,steps=('default','off')):
 report={'server':sha(path/'server.jar'),'client':sha(path/'client.jar'),'pair':pair(v,path),'boots':[]}
 with tempfile.TemporaryDirectory(dir=K)as folder:
  f=Path(folder)/'fixture'
  lab=helpers();lab.setup(f)
  for file in ('client.jar','server.jar'):shutil.copyfile(path/file,f/'game'/file)
  shutil.copyfile(K/'tests/boot.js',f/'lab.js')
  for step in steps:
   mode=[] if step=='default' else ['-Dlivingworld.individuality='+step]
   started=time.monotonic()
   msg=run(JDK/'java.exe','-XX:ActiveProcessorCount=1','-XX:TieredStopAtLevel=1','-XX:-UsePerfData','-Xmx2450m','-Xss6m','-Djava.awt.headless=true','-Djava.io.tmpdir='+str(f/'tmp'),'-Duser.home='+str(f),*mode,'-cp','server.jar;..','RuntimeLab',cwd=f/'game',timeout=620,log=False)
   result=[s for s in msg.splitlines() if s.startswith('BOOT_PASS '+step)]
   assert len(result)==1 and 'LAB_FINISHED' in msg and 'LAB_FAILURE' not in msg and 'Exception' not in msg,msg[-1400:]
   db=f/'game/data/eco/grandexchange.db'
   with sqlite3.connect(db)as dbx:assert dbx.execute('PRAGMA integrity_check').fetchall()==[('ok',)]
   dbx.close()
   d=dict(phase=step,seconds=round(time.monotonic()-started,3),result=result[0],integrity='ok')
   assert report['server']==sha(f/'game/server.jar') and report['client']==sha(f/'game/client.jar')
   report['boots'].append(d)
   print('PASS',v,d,flush=True)
 return report
if __name__=='__main__':
 if 'probe' in sys.argv:
  with tempfile.TemporaryDirectory(dir=K)as p:
   d=Path(p);shutil.copyfile(OUT/'V3/check.jar',d/'server.jar');shutil.copyfile(OUT/'V3/client.jar',d/'client.jar')
   boot('V3',d,('default',))
 else:
  for v in sys.argv[1:] or VERSIONS:dump(K/(v+'-boots.json'),boot(v,K/'installed'/v))