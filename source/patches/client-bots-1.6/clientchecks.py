from clients import *
def checks(client,ver,cwd=None):
 cwd=cwd or K/'qa'
 cwd.mkdir(exist_ok=True,parents=True)
 with tempfile.TemporaryDirectory(dir=cwd)as t:
  target=Path(t)
  src=[K/'tests/ClientChecks.java']
  if ver!='V3':src.append(K/'tests/V4Display.java')
  javac(*src,cp=client,out=target)
  results=[]
  for f in src:
   msg=java('rt4.'+f.stem,ver,cp=f'{target};{client}',cwd=cwd)
   assert 'PASS '+ver+' ' in msg
   results.extend(t for t in msg.splitlines() if t.startswith('PASS '))
  return results
if __name__=='__main__':
 if 'build' in sys.argv:clients()
 for ver in VERSIONS:checks(OUT/ver/'client.jar',ver)
