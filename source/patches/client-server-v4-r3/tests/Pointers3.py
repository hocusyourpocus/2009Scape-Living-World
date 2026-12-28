from LabControls import *
import csv
d=Drive(sys.argv[1]);path=d.d/'edges.csv'
def settings(s):
 return tuple(map(int,re.search(r'canvas (\d+)x(\d+)',s).groups()))+(float(re.search(r'scale=([\d.]+)',s)[1]),)
def layout():
 s=d.run('measure','layout',60,verbose=False)
 r=(d.d/'layout.txt').read_text().splitlines();print(r[0],s.splitlines()[0],flush=True)
 boxes={}
 for l in r[1:]:
  fields=l.split(' ',10);key=tuple(map(int,fields[:2]))
  boxes[key]=[*map(int,fields[2:10]),fields[10]]
 return boxes,settings(s),r[0]
def point(x,y,z):return str(math.ceil(x*z-.00001))+' '+str(math.ceil(y*z-.00001))
def run(mode,z):
 boxes,(w,h,ratio),display=layout()
 assert ratio==z and display.endswith(' 746'),(ratio,w,h,z,display)
 tab=boxes[746,44];assert tab[4]==1 and tab[2]>10
 x,y,ww,hh=tab[:4]
 s=d.view()
 if not boxes[746,96][4]:
  d.run('open inventory','click '+point(x+ww//2,y+hh//2,z),760,verbose=False)
  boxes,_,_=layout()
 assert boxes[746,96][4]
 inv=next(v for (root,index),v in boxes.items() if root==149 and v[5]==2)
 assert inv[4],inv
 # Widget 149 is attached to both native game shells. Anchor it to the visible one.
 inv[0],inv[1]=boxes[746,96][0]+15,boxes[746,96][1]+8
 for what,(left,top,bw,bh),expected in [
  ('tab',tab[:4],'Inventory'),
  ('chat',(6,h-21,50,18),'All'),
  ('slot',(inv[0]+32+inv[6],inv[1],32,32),'Small fishing net')]:
  for edge,a,b in [('center',bw//2,bh//2),('left',1,bh//2),('right',bw-2,bh//2),('top',bw//2,1),('bottom',bw//2,bh-2)]:
   if 'slotonly' in mode and what!='slot':continue
   target=point(left+a,top+b,z)
   label=f'{mode} {z} {what} {edge}'
   s=d.run(label,'move '+target+'\nsleep 535\nright '+target,740,verbose=False)
   ops=[re.sub(r'<[^>]*>','',t) for t in re.findall(r'(?m)^op\d+ (.+)$',s)]
   good='MENU true' in s and any(expected.lower() in op.lower() for op in ops)
   print(label,target,good,ops[:3],flush=True)
   new=not path.exists()
   with path.open('a',newline='') as f:
    writer=csv.writer(f)
    if new:writer.writerow(['ms','renderer','scale','type','point','physical_coordinates','matched','operations'])
    writer.writerow([int(time.time()*1000),mode,z,what,edge,target,good,' | '.join(ops)])
   d.close()
   assert good,(label,target,ops)
def setsize(current,target):
 if current==target:return
 seq=[1,1.1,1.25,1.5,1.75,2]
 assert seq.index(target)==seq.index(current)+1
 w,h,z=settings(d.view());assert z==current
 d.run('settings','key 119',720,lambda s:'panel=true' in s,verbose=False)
 d.run('increase scale','click '+point((w-354)//2+302,(h-314)//2+52,z),1650,lambda s:settings(s)[2]==target and 'state 30 ' in s,verbose=False)
 d.run('return to game','key 119',760,lambda s:'panel=false' in s,verbose=False)
if __name__=='__main__':
 for mode in sys.argv[2:]:
  if mode=='layout':layout();continue
  renderer=mode.split('-')[0]
  if renderer=='HD' and 'gl=true' not in d.view():d.run('HD switch','hd',5500,lambda s:'gl=true' in s and 'state 30 ' in s,65)
  if renderer=='SD' and 'gl=false' not in d.view():d.run('SD switch','sd',5500,lambda s:'gl=false' in s and 'state 30 ' in s,65)
  if 'shell=746' not in d.view():d.run('resizable','resizable',3000,lambda s:'shell=746' in s)
  if not 'resume' in mode:
   d.run('bounded size','focus in\nreset\nsleep 1100\nsize 1936 1119',2350,lambda s:'state 30 ' in s and 'scale=1.0' in s)
  z=settings(d.view())[2]
  for target in (1,1.1,1.25,1.5,1.75,2):
   if target<z:continue
   setsize(z,target);z=target
   run(renderer,z)
   if 'single' in mode:break
  if 'single' not in mode:
   d.run('reset','reset',2100,lambda s:settings(s)[2]==1)
   run(renderer,1)
