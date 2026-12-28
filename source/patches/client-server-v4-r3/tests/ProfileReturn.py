"""One local profile and two copy-only test worlds. No connection to any external service."""
from LabControls import Drive
from pathlib import Path
import subprocess as sp,time,sys,hashlib
root=Path('lab')
J,B,S=sys.argv[1:]
d=Drive('harness14-p')
def sha(p):return hashlib.sha256(Path(p).read_bytes()).hexdigest()
def cycle(site,version,port,index):
 paired=site=='harness14'
 assert site in ('harness14','switch14')
 base=root/site
 assert not base.exists() or (base/'done').is_file()
 assert (root/'harness14/done').is_file()
 if (d.d/'view.txt').is_file():(d.d/'view.txt').rename(d.d/('before-switch-'+str(time.time_ns())+'.txt'))
 h=sp.Popen([sys.executable,'-S','tests/rig.py',site,J,B,'0',version,str(port),'v4'])
 try:
  sp.run([sys.executable,'-S','tests/route3.py','harness14-p','Angler','login'],check=True,timeout=490)
  jar=d.d/'game/client.jar'
  assert sha(jar)==sha(Path(B)/'client.jar')
  assert sha(d.d/'game/server.jar')==sha(S if paired else 'base/v128.jar')
  s=d.run('Profile '+str(index)+' '+site,'terrain\nsleep 800\ncapture profile'+str(index),550)
  if paired:assert 'amount=200 paired=true' in s
  else:assert 'amount=-1 paired=false' in s and 'coin=null' in s
  print('PROFILE',index,sha(jar),sha(d.d/'game/server.jar'),s.splitlines()[-1][:120],flush=True)
  s=d.run('Reopen bank '+site,'say ::bank',2600,lambda s:',762,' in s)
  if paired:assert '315x1' in s
  else:assert '315x1' not in next(x for x in s.splitlines() if x.startswith('inv 95 '))
  d.run('Leave '+site,'click 488 35\nsleep 1300\nclick 752 9\nsleep 1650\nclick 640 375',4600,lambda s:'state 10 ' in s,26)
 finally:
  if (base/'isolated.txt').is_file():(base/'done').touch()
  assert h.wait(timeout=120)==0
for i,(site,version,port) in enumerate([('harness14',S,46093),('switch14','v128',46103),('harness14',S,46093)]):
 cycle(site,version,port,i)
print('PASS same profile enabled 1.4 to V12.8 and back')
