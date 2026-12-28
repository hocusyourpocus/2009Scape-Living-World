"""Local, disposable player and synthetic residents. Does not attach to an existing world."""
from LabControls import Drive
import time,re,sys
from pathlib import Path
name=sys.argv[1]
site=name.split('-')[0]
assert site in ('play14','play13','playoff')
d=Drive(name);base=Path('lab')/site
assert (base/'isolated.txt').read_text().strip()=='loopback only'
def send(s,delay=0):
 assert re.fullmatch(r'[a-zA-Z0-9 -]+',s)
 tmp=base/'staging.tmp';ch=base/'interplay.in'
 assert not ch.exists()
 tmp.write_text(s);tmp.rename(ch)
 for k in range(220):
  if not ch.is_file():break
  time.sleep(.05)
 assert not ch.is_file()
 time.sleep(delay)
def drive(key,action,delay=600):
 s=d.run(key,action,delay,verbose=False)
 print(key,s.splitlines()[1],flush=True)
 return s
def crowd():
 send('gather Farley',1.4)
 send('lines Farley')
 s=drive('Bank crowd','sleep 360\nsay Thanks for the help.\nsleep 490\ncapture voices\ndrag 280 150 315 175 middle\nsleep 400\ncapture turn')
 history=[x for x in s.splitlines() if re.match(r'^\d+ .*?>',x)][:10]
 print(*history,sep='\n')
 assert len(set(history))==10 and sum('7319.' in x for x in history)==1 and any('Thanks for the help' in x for x in history)
 assert sorted(int(x) for x in re.findall(r'Bank queue (\d+)\.', '\n'.join(history)))==list(range(1,9))
 d.label('Eight unique replies one human and one uncut warning')
def speaker(actor,kind,x,y,tag):
 send('place Farley '+actor+' '+x+' '+y,1.3)
 send(kind+' Farley '+actor+(' 70' if kind=='wide' else ''))
 s=drive(tag,'sleep 790\ncapture '+tag,240)
 print([t for t in s.splitlines() if t.startswith('2 '+actor+'>')][:1])
def seller(actor):
 send('place Farley '+actor+' 1 0',1.4)
 send('trade Farley '+actor,1.85)
 drive('Resident trade opened','capture initialTrade',180)
def stack():
 drive('Create crowded banker overlap','say ::npc 494 15 false\nsleep 2160\ncapture stack',400)
def monitor():
 s=d.view()
 m=re.search(r'MENU true (\d+),(\d+),(\d+),(\d+) size=(\d+)',s);assert m
 x,y,w,h,n=map(int,m.groups());rows=(h-22)//15
 print('Menu',m.groups(),rows)
 opts=re.findall(r'(?m)^op(\d+) Bank .*Banker',s)
 assert n>rows and opts
 walk=next(t for t in s.splitlines() if t.startswith('SELF ')).split()[2]
 drive('Scroll to last','wheel %d %d 999\nsleep 600\ncapture last'%(x+14,y+30))
 drive('Return to top','wheel %d %d -999\nsleep 620\ncapture first'%(x+14,y+30))
 g=n-1-int(opts[-1]);t=min(g,n-rows)
 drive('Last banker choice','wheel %d %d %d\nsleep 650\ncapture select\nclick %d %d'%(x+14,y+30,t,x+w//2,y+26+15*(g-t)),2900)
 s=d.view()
 assert ',762,' in s and 'MENU false' in s and walk in s.splitlines()[1]
 d.label('Bank open same tile')
 print('PASS scroll to last hit banker')
def exchange():
 s=d.wait(lambda s:'SELF Farley ' in s and 'shell=548' in s and 'state=OK' in s,30)
 assert 'amount=125 ' in s
 s=drive('Trade budget','say ::item 995 25000',2400)
 assert '995x25075' in s
 drive('Activity check','click 542 138\nsleep 2400\ncapture globe',400)
 s=d.wait(lambda s: 'shell=755' in s,10)
 s=drive('Finish map','click 748 16',2000)
 assert 'shell=548' in s
 crowd()
 buy()
def buy():
 for k in range(24):
  send('list Farley',.6)
  log=(base/'Host.log').read_text(errors='ignore').split(' list Farley')[-1]
  pool=re.findall(r'(Ridge\d+) at .*?bag=\{[^\n]*?1511=(\d+)',log)
  print('Suppliers',pool,flush=True)
  for a,n in sorted(pool,key=lambda a:-int(a[1])):
   if int(n)<2:continue
   seller(a)
   time.sleep(1)
   send('inspect Farley '+a,.6)
   log=(base/'Host.log').read_text(errors='ignore').split(' inspect Farley '+a)[-1]
   match=re.search(a+r' at .*?stage=0 .*?offer=\{1511=(\d+)\}',log)
   if not match:
    if 'with=Farley stage=0' in log:drive('Decline unexpected sale','click 260 182',1700)
    continue
   q=int(match[1])
   m=re.search(a+r': I am asking ([0-9,]+) gp',d.view(),re.I)
   if not m:
    drive('Decline without quote','click 260 182',1800)
    continue
   price=int(m[1].replace(',',''));assert 0<price<=25075
   send('offer Farley '+a+' 995 '+str(price),1.8)
   drive('Accept exact price','click 258 143\nsleep 2450\ncapture confirmTrade')
   send('inspect Farley '+a,.7)
   log=(base/'Host.log').read_text(errors='ignore').split(' inspect Farley '+a)[-1]
   assert 'stage=1' in log
   s=drive('Confirm second screen','click 224 312\nsleep 2300\ncapture bought')
   send('inspect Farley '+a,.6)
   log=(base/'Host.log').read_text(errors='ignore').split(' inspect Farley '+a)[-1]
   assert 'no-trade' in log and '1511='+str(q+2) in log.split(' no-trade')[0]
   assert '995x'+str(25075-price) in s and 'amount=125 ' in s
   print('PASS',site,a,price,q)
   d.label('Trade confirmed '+a+' '+str(price)+' GP '+str(q)+' logs')
   return
  time.sleep(8)
 raise RuntimeError('no suitable supplier')
fn=sys.argv[2]
assert fn in ('crowd','speaker','seller','stack','monitor','exchange','buy')
globals()[fn](*sys.argv[3:])
