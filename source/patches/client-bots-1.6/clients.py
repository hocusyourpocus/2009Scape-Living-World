from base import *
import warnings
OUT=K/'dest'
VERSIONS=('V3','V4R1','V4R2')
EXTRA={'R214':'V4R2','R2122':'V4R2'}
def rewrite(src,dest,classes,extras=None):
 extra={} if extras is None else extras
 changes={p.relative_to(classes).as_posix():p.read_bytes() for p in sorted(classes.rglob('*.class'))}
 changes.update(extra)
 dest.parent.mkdir(exist_ok=True,parents=True)
 assert dest.resolve().is_relative_to(K) and src.resolve()!=dest.resolve()
 with warnings.catch_warnings(),ZipFile(src)as z,ZipFile(dest,'w')as out:
  warnings.filterwarnings('ignore',message='Duplicate name: .*module-info.class.*')
  for old in z.infolist():
   new=changes.pop(old.filename,None)
   out.writestr(old,z.read(old) if new is None else new)
  for name,b in sorted(changes.items()):
   item=zipfile.ZipInfo(name,(2026,12,26,12,0,0));out.writestr(item,b,compress_type=zipfile.ZIP_DEFLATED)
 with ZipFile(dest)as z:assert z.testzip() is None
def tool():
 javac(K/'src/Patch16.java',cp=K,out=K/'tools')
def clients():
 tool()
 fp=json.loads((K/'sources.json').read_text())
 for ver in VERSIONS:
  src=SRC/ver/'client.jar';cc=OUT/ver/'client.jar'
  assert sha(src)==fp[ver]['client.jar']
  with tempfile.TemporaryDirectory(dir=K) as t:
   cls=Path(t)
   files=[K/'src/Purse16.java']
   if ver!='V3':files.append(K/'src/Purse16V4.java')
   javac(*files,cp=src,out=cls)
   java('Patch16',src,cls,'V3' if ver=='V3' else 'V4',cp=f'{K}/tools;{src}')
   rewrite(src,cc,cls)
   print(ver,sha(cc),flush=True)
   if ver!='V3':java("Verify",cp=f'{V4}/bin;{cc}',cwd=V4)
if __name__=='__main__': clients()
