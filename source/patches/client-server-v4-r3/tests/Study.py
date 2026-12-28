"""Living World local test: paired short route, census and continuous regression."""
import sys,time,hashlib,json,re,statistics,os
from pathlib import Path
site=sys.argv[1];assert site in ['quiettest','longtest','repeat14','clear14']
root=Path('lab')/site
quiet=site in ('quiettest','clear14')
required=0 if quiet else 500
# The owner authorized moving on after the 30-minute checkpoint.
# repeat14 runs the three ten-minute comparison samples on the latest pair.
duration=1800 if quiet or site=='repeat14' else 7200
def ms():return time.time_ns()//1000000
def read(p):
 try:return p.read_text(errors='replace')
 except OSError:return ''
def digest(f):return hashlib.sha256(f.read_bytes()).hexdigest()
def need(b,s):
 if not b:raise RuntimeError(s)
def count():
 lines=read(root/'counts.csv').splitlines()
 for l in reversed(lines):
  if re.fullmatch(r'(\d+,){6}\d+',l):return list(map(int,l.split(',')))
 raise RuntimeError("cannot read population")
def log(stage,**extra):
 c=count()
 r=dict(ms=ms(),stage=stage,tick=c[1],bots=c[2],uids=c[3],players=c[4],heap=c[5],afterGC=c[6],**extra)
 with out.open('a') as f:f.write(json.dumps(r)+'\n')
 if stage in ('start','complete','abort','cycle','checkpoint','late'):print(r,flush=True)
def check():
 c=count()
 need(c[2:4]==[required,required] and c[4]>=2,'Census changed '+str(c))
 need(ms()-c[0]<35000,'Host stopped updating')
 need(not (root/'done').exists() and not (root/'pause').exists(),'Manually closed or paused')
 for a in clients:
  need(not (a.d/'game/livingworld-client-errors.log').exists(),a.key+' client error')
  need(time.time()-(a.d/'view.txt').stat().st_mtime<35,a.key+' no updates')
def wait(sec):
 target=time.monotonic()+max(0,sec)
 while time.monotonic()<target:
  time.sleep(max(0,min(4,target-time.monotonic())))
  check()
def panel(s):return bool(re.search(r'(?m)^UI (?:\d+,)*762,',s))
def mapview(s):return 'shell=755' in s or 'mapVisible=true' in s
def normal(s):return 'shell=548' in s and not panel(s) and not mapview(s)
def bag(s):return next((line for line in s.splitlines() if line.startswith('inv 93 ')),'')
class Client:
 def __init__(self,key,name):
  self.key=key;self.name=name
  self.d=Path(str(root)+'-'+key)
  self.cmd=self.d/'cmd.txt'
  need((self.d/'isolated.txt').exists(),'not private')
  expected='44bf7a52b94c5958fecb80d51fb578697006589691a641641560009e223a6ce9' if key=='p' else '5ab31e770e65e22776ba5329398737a69e754d0fab5a220c30f1d9533d1930e7'
  need(digest(self.d/'game/client.jar')==expected,'client revision mismatch')
  self.bag=bag(self.read())
  need(self.bag and normal(self.read()) and self.live(self.read()),key+' is not ready')
 def read(self):return read(self.d/'view.txt')
 def live(self,s):return 'state 30 ' in s and 'SELF '+self.name+' ' in s
 def send(self,step,cmd,cond,delay=350,timeout=26):
  need(not self.cmd.exists(),self.key+' still busy')
  t=ms()
  (self.d/'next.txt').write_text(cmd+'\nsleep '+str(delay)+'\n')
  (self.d/'next.txt').rename(self.cmd)
  while ms()-t<timeout*1000:
   s=self.read()
   if not self.cmd.exists() and self.live(s) and step=='map' and 'MENU true' in s and 'op1 World Map' in s and ms()-t>1750 and not mapview(s):
    loc=re.search(r'MENU true (\d+),(\d+),(\d+),(\d+) size=2',s)
    if loc and 'op0 Cancel' in s:
     log('map-choice',client=self.key)
     x,y,w,h=map(int,loc.groups())
     (self.d/'next.txt').write_text(f'click {x+w//2} {y+26}\nsleep 1650\n')
     (self.d/'next.txt').rename(self.cmd)
     continue
   if not self.cmd.exists() and self.live(s) and cond(s):
    log(step,client=self.key,latency=ms()-t,location=s.splitlines()[1].split()[2],ledger=hashlib.sha256(bag(s).encode()).hexdigest()[:12],pouch='state=OK amount=125' in s)
    return s
   time.sleep(.16)
  raise RuntimeError(self.key+' timeout '+step+' '+self.read()[:108])
 def route(self,i):
  msg=['Going to the bank','Anyone training Fishing','Checking the map','Time to cook some trout','I need some logs','How is everyone'][i%6]+('?' if i%6 in [1,5] else '.')
  self.send('chat','focus in\nsay '+msg,lambda s:normal(s) and msg.lower() in s.lower(),1150)
  self.send('bank','say ::bank',panel,1100)
  self.send('menu','right 52 107',lambda s:panel(s) and 'MENU true' in s and 'Withdraw-' in s,700)
  self.send('cancel','move 456 148',lambda s:'MENU false' in s,600)
  self.send('close bank','click 488 35',normal,950)
  self.send('map','move 542 138\nsleep 500\nclick 542 138',mapview,1600)
  wait(3)
  self.send('zoom','wheel 350 228 '+str(1 if i%2 else -1),mapview,850)
  self.send('close map','click 748 16',normal,950)
  s=self.send('game','move 445 152',lambda s:normal(s) and (self.key!='p' or 'state=OK amount=125' in s),750)
  need(self.bag==bag(s),self.key+' inventory changed')
need(digest(root/'game/server.jar')=='821b7a1c1cfbeec14c28fd4b6da2b21d1c7dc2f5a7f4d03315b5a635cd836553','wrong server')
out=root/('study-'+str(ms())+'.jsonl')
clients=[Client('p','Sable'),Client('o','River')]
recover='--resume-world' in sys.argv
try:
 check()
 if recover:
  assert site=='longtest'
  raw=next(root.glob('study-*.jsonl'))
  prior=[json.loads(ln) for ln in raw.read_text().splitlines()]
  assert prior[-1]['stage']=='abort' and prior[-1]['error'].startswith('o timeout map')
  start=prior[0]['ms'];out=root/'resume.jsonl'
  assert not out.exists()
  log('driver-restart',reason='V3 presented a World Map choice. Both clients still online, same host, continue current cycle.')
  a=clients[1];s=a.read()
  need('MENU true' in s and 'op1 World Map' in s,'unexpected map choice')
  a.send('map','click 542 164',mapview,1900)
  wait(3);a.send('zoom','wheel 350 228 1',mapview,850)
  a.send('close map','click 748 16',normal,950)
  a.send('game','move 445 152',normal,750)
  clients[0].route(7);log('cycle',i=7)
  wait((start+1440000-ms())/1000)
 else:
  start=ms();log('start',duration=duration)
 for i in range(8 if recover else 0,duration//180):
  if not (root/'hold').exists():
   for a in clients[::1 if i%2==0 else -1]:a.route(i)
   if not quiet and i>=10:
    a=clients[0]
    a.send('camera','drag 285 136 352 180 middle\nsleep 400\ndrag 352 180 285 136 middle',normal,650)
   log('cycle',i=i)
  else:log('manual',i=i)
  due=start+180000*(i+1)
  wait((due-ms())/1000)
  if (i+1)%5==0:log('checkpoint',elapsed=ms()-start)
  if recover and i==9:
   check()
   for a in clients:need(a.bag==bag(a.read()),'inventory at review')
   log('owner-review',elapsed=ms()-start)
   break
 check()
 for a in clients:need(a.bag==bag(a.read()),'final inventory')
 if not recover:log('complete',elapsed=ms()-start)
except BaseException as e:log('abort',error=str(e));raise
