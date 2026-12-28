from LabControls import Drive
import time,re,sys
from pathlib import Path
site=Path('lab/play14')
d=Drive('play14-h')
assert (site/'isolated.txt').read_text().strip()=='loopback only'
def say(action,after=2):
 assert action in ('list','checkhome','own','visit','houseleave')
 ch=site/'interplay.in';temp=site/'housing.tmp'
 assert not ch.exists()
 temp.write_text(action+' Farley'+(' '+bot if action!='list' else ''))
 temp.rename(ch)
 t=time.monotonic()
 while ch.exists() and time.monotonic()-t<10:time.sleep(.1)
 time.sleep(after)
 rows=[r for r in (site/'Host.log').read_text(errors='ignore').splitlines() if r.startswith('INTERPLAY ')]
 print(rows[-1],flush=True)
 return '\n'.join(rows[-18:])
def go(label,cmd,delay=1500):
 return d.run(label,cmd,delay,timeout=45)
def snapshot(tag):
 s=go(tag+' map','terrain\nsleep 500\nclick 542 138\nsleep 2300\nterrain\nsleep 620\ncapture '+tag,330)
 assert 'shell=755' in s
 go('Exit '+tag+' map','click 748 16',2150)
def visit(who,tag):
 status=say(who,7)
 print(d.view().splitlines()[1],flush=True)
 check=say('checkhome',2)
 if 'Home '+('own' if who=='own' else 'other')+' location' not in check.splitlines()[-1]:
  go('Inspect house status','capture '+tag+'Err',300)
  raise RuntimeError('House not ready')
 snapshot(tag)
def leave(tele=False):
 if tele:go('Teleport out','say ::tele 2953 3224 0',4800)
 else:say('houseleave',6)
 s=go('Outside','terrain\nsleep 470\ncapture outside',400)
 print(s.splitlines()[1],flush=True)
assert 'SELF Farley ' in d.wait(lambda s:'SELF Farley ' in s,10)
go('Stage by portal','say ::tele 2953 3224 0',4850)
bots=re.findall(r'(Ridge\d+) at ',say('list'))
bot=bots[0]
print('host',bot,flush=True)
visit('own','ownA')
leave()
visit('visit','otherB')
leave(True)
visit('own','againA')
leave()
print('Completed A B A')
