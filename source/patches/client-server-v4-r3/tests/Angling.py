"""Follow the native game actions in a separate test client, allowing the server to determine gains."""
from LabControls import *
d=Drive(sys.argv[1])
def bag(s,which='93'):
 b=next((x for x in s.splitlines() if x.startswith('inv '+which+' ')),'')
 return {int(slot):(int(id),int(n)) for slot,id,n in re.findall(r'(\d+):(\d+)x(\d+)',b)}
def pos(s):
 x,y,f=map(int,re.search(r'(?m)^SELF Angler (\d+),(\d+),(\d+)',s).groups())
 return x,y,f
def xp(s):return tuple(map(int,re.search(r'xp=(\d+),(\d+)',s).groups()))
def slot(s,item,last=False):
 idx=[k for k,v in bag(s).items() if v[0]==item][-1 if last else 0]
 return str(579+42*(idx%4))+' '+str(228+36*(idx//4))
def event(label,cmd,delay=1200,op=None,timeout=36):
 return d.run(label,cmd,delay,op,timeout)
def shot(label):return event(label,'capture '+label,250)
def ready(s):return 'state 30 ' in s and 'SELF Angler ' in s and 'shell=548' in s and 'MENU false' in s
def rclick(point,label):
 return event(label,'move '+point+'\nsleep 700\nright '+point,850,lambda s:'MENU true' in s)
def tele(x,y,z=0):
 return event('travel',f'say ::tele {x} {y} {z}',3300,lambda s:ready(s) and pos(s)==(x,y,z),24)
def initial():
 s=d.wait(ready,8);assert xp(s)==(0,0) and 'amount=125 ' in s and (303,1) in bag(s).values()
 event('resize','resizable\nsleep 2400\nsize 1296 759',4700,lambda s:'shell=746' in s and 'state 30 ' in s)
 shot('resized')
 event('fixed','fixed',4300,ready)
 event('Fishing goal','focus in\nkey 118\nsleep 1350\nclick 83 267\nsleep 1150\nclick 244 259\nsleep 1090\nclick 244 259\nsleep 1090\nclick 238 299',1100)
 shot('goaltwo')
def fish():
 s=d.view();sp=[(int(x),int(y)) for x,y in re.findall(r'npc 326 Fishing spot (\d+),(\d+)',s)]
 preferred=[(x,y) for x,y in sp if x in (3246,3247) and 3153<=y<=3157]
 if not preferred:preferred=[p for p in sp if p[1]>=3149]
 for x,y in preferred:
  tele(x-1,y)
  for point in ['328 198','333 209','312 186']:
   s=rclick(point,'net menu')
   if re.search(r'op\d+ Net .*Fishing spot',s):break
   d.close()
  else:continue
  d.choose('^Net .*Fishing spot','cast net',2200)
  s=d.wait(lambda s:ready(s) and xp(s)[0]>0,105)
  shot('catch')
  try:d.wait(lambda s:ready(s) and xp(s)[0]>=30,34)
  except TimeoutError:pass
  return
 raise RuntimeError('net spot moved')
def cook():
 if xp(d.view())[1]>0:return
 assert xp(d.view())[0]
 tele(3240,3149)
 for trial in range(2):
  s=d.view()
  if not any(v[0]==317 for v in bag(s).values()):raise RuntimeError('all shrimp burnt')
  if not any(v[0]==1511 for v in bag(s).values()):raise RuntimeError('no more kindling')
  start=pos(s)
  rclick(slot(s,590),'tinderbox')
  d.choose('^Use .*Tinderbox','start lighting',880)
  event('light logs','click '+slot(s,1511),2200)
  d.wait(lambda s:ready(s) and pos(s)!=start and 'fire catches' in s.lower(),30)
  time.sleep(2)
  s=shot('lit'+str(trial))
  rclick(slot(s,317,True),'raw fish')
  d.choose('^Use .*Raw shrimps','select shrimp',920)
  fire='327 198' if pos(s)[0]<start[0] else '202 198'
  rclick(fire,'fire menu')
  s=d.choose('^Use .*Raw shrimps.*Fire','use shrimp',2500)
  s=d.wait(lambda s:ready(s) and (',307,' in s or xp(s)[1]>0 or 'burn some shrimps' in s.lower()),15)
  if ',307,' in s:
   rclick('245 408','quantity')
   d.choose('Cook All','cook all',2400)
  time.sleep(4)
  s=shot('cooking'+str(trial))
  if xp(s)[1]>0:return
 raise RuntimeError('no cooking gain')
def finish():
 s=d.view()
 assert all(xp(s)) and any(v[0]==315 for v in bag(s).values())
 event('public chat','say Fishing has been good today.',1600,lambda s:'fishing has been good' in s.lower())
 shot('talked')
 event('bank','say ::bank',2700,lambda s:',762,' in s)
 before=bag(d.view())
 rclick(slot(d.view(),315),'bank cooked')
 d.choose(r'^Deposit-1 .*Shrimps','deposit shrimp',2200)
 s=d.wait(lambda s:len(bag(s))==len(before)-1 and any(v[0]==315 for v in bag(s,'95').values()))
 shot('banked')
 event('close bank','click 489 35',1800,lambda s:',762,' not in s)
 event('pouch','right 732 134',1900)
 shot('pouch')
 event('deposit','click 258 388\nsleep 1900\nclick 260 395',2800,lambda s:'amount=200 ' in s and all(v[0]!=995 for v in bag(s).values()))
 shot('stored')
 event('map','key 27\nsleep 1700\nclick 542 138',5500,lambda s:'mapVisible=true' in s or 'shell=755' in s)
 shot('reading')
 s=event('close map','click 748 15',2400,ready)
 (d.d/'receipt.json').write_text(json.dumps(dict(pos=pos(s),xp=xp(s),bag=bag(s),bank=bag(s,'95'))))
 event('logout','click 752 9\nsleep 2450\nclick 640 375',5000,lambda s:'state 10 ' in s,28)
def verify():
 s=d.wait(ready)
 event('return bank','say ::bank',3400,lambda s:',762,' in s)
 s=shot('returned')
 r=json.loads((d.d/'receipt.json').read_text())
 seen=json.loads(json.dumps(dict(pos=pos(s),xp=xp(s),bag=bag(s),bank=bag(s,'95'))))
 assert r==seen and 'amount=200 ' in s,(r,seen)
 print('PASS Angler restored',r)
for name in sys.argv[2:]:
 assert name in ('initial','fish','cook','finish','verify')
 globals()[name]()
