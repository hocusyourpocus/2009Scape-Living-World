from pathlib import Path
import os, sys, subprocess as sp, tempfile, json, hashlib, zipfile, shutil, time
from zipfile import ZipFile
K=Path(__file__).resolve().parent
C=K.parent;D=C.parent;workspace=D/'kit'
W=D.parent;OLD=W/'i15';SRC=workspace/'source'
DOCS=C/'docs'
NATIVE=C/'native/final/C/log.json'
V4=workspace/'Living-World-Client-V4'
PS=Path(os.environ['SystemRoot'])/'System32/WindowsPowerShell/v1.0/powershell.exe'
JDK=Path('D:/2009Scape-Bridge/Toolchain/jdk11/bin')
V4J=V4/'Source'
R2=next(D.glob('Living-World-Client-V4-Testing-R2.zip'))
exports=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
env={'creationflags':sp.BELOW_NORMAL_PRIORITY_CLASS}
def run(*args,cwd=K,timeout=320,expect=0,log=True):
 r=sp.run([str(i) for i in args],cwd=cwd,capture_output=True,timeout=timeout,**env)
 msg=(r.stdout+r.stderr).decode('utf-8',errors='replace')
 if r.returncode!=expect:raise RuntimeError(f"Failed {args[0]} ({r.returncode}): {msg[-2800:]}")
 if log:print(msg[-620:],flush=True)
 return msg
def java(*args,cp,cwd=K,**opts):
 return run(JDK/'java.exe','-Xverify:all','-Xmx512m','-Xss3m','-Djava.awt.headless=true','-XX:ActiveProcessorCount=1','-XX:TieredStopAtLevel=1','-XX:-UsePerfData',f'-Duser.home={K}/lab',f'-Djava.io.tmpdir={K}/lab',*exports,'-cp',cp,*args,cwd=cwd,**opts)
def javac(*args,cp,out):
 out.mkdir(exist_ok=True,parents=True)
 return run(JDK/'javac.exe','-proc:none','-J-XX:ActiveProcessorCount=1','-J-Xmx256m',*exports,'-encoding','UTF-8','-cp',cp,'-d',out,*args,log=False)
def digest(b):return hashlib.sha256(b).hexdigest().upper()
def sha(p):
 with Path(p).open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest().upper()
def dump(path,obj):
 path.write_text(json.dumps(obj,indent=2)+'\n',encoding='utf8')
def prepare():
 assert sha(R2)=='449C6332E34C93BC3DCD9951347A93FBD345B9898E85FAD6A6EA643E5162CB25'
 p15=OLD/'kit'/'Living-World-Cognitive-Bots-1.5-Integrated.zip'
 assert sha(p15)=='DE58BAA2AAD53C33B662B150BC9C6A09920009CAE0956344BFD4D1AD02582935'
 assert sha(OLD/'candidate.jar')=='7131DA562F9693B730FA8E5FC5CFC4F0D1D8B416E07F6D561C70DCE32ABD80D5'
 for l in (V4/'files.sha256').read_text(encoding='utf-8-sig').splitlines():
  h,n=l.split('  ',1); assert sha(V4/n)==h.upper()
 (K/'lab').mkdir(exist_ok=True)
 for ver in ('V3','V4R1','V4R2','R214','R2122'):(SRC/ver).mkdir(parents=True,exist_ok=True)
 for ver,folder,h in [('V3',OLD/'kit/verified14/game','52F3C30E4A4B01CAE11BCB23674CF246D2EDE56418AB212C757597FBEE679FE1'),('V4R1',OLD/'v4','A38F600AC81D6EE266DB007836922D9BEE0716FA67843D08D11F004A3A9C7082')]:
  dest=SRC/ver
  if not (dest/'server.jar').exists():
   with tempfile.TemporaryDirectory(dir=K) as temp:
    with ZipFile(p15) as z:z.extractall(temp)
    for name in ['client.jar','server.jar']:shutil.copyfile(folder/name,dest/name)
    run(PS,'-NoProfile','-ExecutionPolicy','Bypass','-File',Path(temp)/'Cognitive-Bots-1.5/Patch.ps1','-Action','Install','-NonInteractive','-ServerJar',dest/'server.jar')
  assert sha(dest/'server.jar')==h
 client=SRC/'V4R2/client.jar'
 atlas=OLD/'v4/atlas.bin'
 c3=SRC/'V3/client.jar'
 if not client.exists():java('PatchClient',c3,client,V4/'client',atlas,cp=f'{V4}/bin;{c3}',cwd=V4)
 java('Verify',cp=f'{V4}/bin;{client}',cwd=V4)
 for ver,s in [('V4R2',SRC/'V3/server.jar'),('R214',OLD/'kit/verified14/game/server.jar'),('R2122',W/'v13/base.jar')]:
  dest=SRC/ver
  if client.parent!=dest:shutil.copyfile(client,dest/'client.jar')
  if not (dest/'server.jar').exists():java('PatchServer',s,dest/'server.jar',V4/'server',cp=f'{V4}/bin;{s}',cwd=V4)
 fp={}
 for ver in ('V3','V4R1','V4R2','R214','R2122'):
  fp[ver]={n:sha(SRC/ver/n) for n in ('server.jar','client.jar')}
  print(ver,fp[ver])
 dump(K/'sources.json',fp)
if __name__=='__main__':prepare()
