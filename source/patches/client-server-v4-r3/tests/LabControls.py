"""Drive only the named disposable local session. Retain observed UI evidence without account or chat content."""
import re,time,sys,json,math,hashlib
from pathlib import Path
ROOT=Path('lab')
class Drive:
 def __init__(self,n):
  assert re.fullmatch(r'(pair|quiettest|clear14|longtest|repeat14|harness14|switch14|play14|play13|playoff)-[a-z0-9]+',n)
  self.d=ROOT/n
  assert (self.d/'isolated.txt').is_file()
  self.queue=self.d/'cmd.txt'
  self.evidence=self.d/'interactions.jsonl'
 def view(self):
  try:return (self.d/'view.txt').read_text(errors='replace')
  except OSError:return ''
 def wait(self,op,timeout=30):
  t=time.monotonic()
  while time.monotonic()-t<timeout:
   s=self.view()
   if s and op(s):return s
   time.sleep(.135)
  raise TimeoutError('timeout '+str(timeout)+' '+self.view()[:140])
 def record(self,label,s,verbose=True):
  assert re.fullmatch(r'[A-Za-z0-9 .,()_+/%-]{1,120}',label)
  item=dict(ms=int(time.time()*1000),event=label,details=[x for x in s.splitlines() if x.startswith(('state ','SELF ','UI ','TITLE ','inv 93 ','inv 95 ','MENU ','op','state=','Bank search '))])
  if verbose:print(label,*[x for x in item['details'] if x.startswith(('SELF ','state ','MENU ','op'))][:5],flush=True)
  with self.evidence.open('a') as out:out.write(json.dumps(item)+'\n')
 def run(self,label,cmd,delay=640,op=None,timeout=35,verbose=True):
  assert not self.queue.exists() and (self.d/'isolated.txt').is_file()
  tmp=self.d/'driver.tmp'
  tmp.write_text(cmd+'\nsleep '+str(delay)+'\n');tmp.rename(self.queue)
  s=self.wait(lambda s:not self.queue.exists() and (not op or op(s)),timeout)
  self.record(label,s,verbose)
  return s
 def close(self):return self.run('dismiss','move 382 220\nkey 27',400,lambda s:'MENU false' in s,verbose=False)
 def choose(self,op,label,delay=1700):
  s=self.view()
  menu=re.search(r'MENU true (\d+),(\d+),(\d+),(\d+)',s)
  assert menu
  choices=re.findall(r'(?m)^op\d+ (.+)$',s)
  found=[i for i,t in enumerate(choices) if re.search(op,t,re.I)]
  if not found:raise ValueError('missing '+op+' choices '+str(choices)[:410])
  x,y,w,h=map(int,menu.groups());yy=y+26+found[0]*15
  assert yy<y+h
  return self.run(label,f'click {x+w//2} {yy}',delay)
 def label(self,label):self.record(label,self.view())
if __name__=='__main__':
 d=Drive(sys.argv[1])
 if sys.argv[2]=='select':d.choose(sys.argv[3],sys.argv[4],int(sys.argv[5]) if len(sys.argv)>5 else 1500)
 elif sys.argv[2]=='log':d.label(sys.argv[3])
 else:d.run(sys.argv[2],sys.argv[3].replace('@','\n'),int(sys.argv[4]) if len(sys.argv)>4 else 750)
