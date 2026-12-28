from boot import *
from ui import ui,outputs,hostchecks
P=K/'trial.zip'
Q=K/'evidence'
H=sha(P)
def read(p):return json.loads(p.read_text(encoding='utf8'))
def installed(v):
 a=K/'installed'/v
 if not (a/'ready.json').is_file():return None
 ready=read(a/'ready.json')
 if ready['trial']!=H:return None
 assert ready['server']==sha(a/'server.jar') and ready['client']==sha(a/'client.jar')
 return a
def legacy(v):
 client=source(v)/'client.jar'
 with ZipFile(client)as z:
  assert not any(b'::gp16 ' in z.read(n) for n in z.namelist() if n.endswith('.class'))
  assert 'rt4/Purse16.class' not in z.NameToInfo
  if v=='V3':assert 'rt4/V4.class' not in z.NameToInfo
 if v=='V3':return 'PASS no V4 or F6 opt-in protocol on unmodified V3'
 with tempfile.TemporaryDirectory(dir=K)as d:
  path=Path(d);javac(K/'tests/LegacyV4.java',cp=client,out=path)
  msg=java('rt4.LegacyV4',cp=f'{path};{client}',cwd=path)
  assert 'PASS 4' in msg
  return msg.strip()
def qualify(item,v):
 p=Q/(v+'-'+item+'.json')
 if p.is_file() and read(p).get('trial')==H:return True
 pairfolder=installed(v)
 if not pairfolder:return False
 if item=='boot':result=boot(v,pairfolder)
 elif item=='server':
  result=hostchecks(pairfolder/'server.jar') if v!='V3' else {}
  result['legacy']=legacy(v)
 elif item=='client':
  file=NATIVE
  if not file.exists():return False
  data=read(file);assert data['jar'].upper()==sha(OUT/'V3/server.jar')
  assert data['ok']
  rows=outputs(file)
  assert rows
  folder=Q/'displays';folder.mkdir(exist_ok=True)
  result=ui(v,pairfolder/'client.jar',rows,folder)
  result['source']=digest(bjson(rows))
 else:raise ValueError(item)
 result['trial']=H
 dump(p,result);print('PASS',v,item,flush=True);return True
def main():
 Q.mkdir(exist_ok=True)
 queue=[(item,v) for item in ('boot','server','client') for v in VERSIONS]
 if len(sys.argv)>1:queue=[(item,v) for item,v in queue if item in sys.argv[1:]]
 started=time.monotonic()
 while queue:
  for item,v in list(queue):
   if qualify(item,v):queue.remove((item,v));break
  else:
   if time.monotonic()-started>3300:raise RuntimeError(queue)
   time.sleep(3)
if __name__=='__main__':main()