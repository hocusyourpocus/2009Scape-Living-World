import json,re,sys
from pathlib import Path
P,O,N,G=[json.loads(Path(n+'.json').read_text()) for n in ['paths','objects','npcs','grid']]
def dist(a,b):
 x,y,z=a[:3];u,v,w=b[:3];return max(abs(x-u),abs(y-v)) if z==w else 1000
def pick(a,key,r=10,num=7,types='on'):
 nodes=sorted([u for u in ((O if 'o' in types else [])+(N if 'n' in types else [])) if re.search(key,u[4],re.I) and dist(a,u)<=r],key=lambda e:dist(a,e))[:num]
 return '; '.join(f'{x},{y}/{i} {n} '+(' '.join(str(u)+','+str(v) for u,v in t[2]) if len(t)>1 else t[0]) for x,y,z,i,n,*t in nodes)
def table():
 for i,a in enumerate(P):
  p=a[0];l=a[-1]
  print(i,','.join(map(str,p[:2])),pick(p,r'bank|chest|exchange clerk|coop',6,1),'->',','.join(map(str,l)),pick(l,'rock|flax|spinning|fishing spot|range|ellis|cow$|bank|exchange clerk|aubury|tree|oak|yew|willow|maple|well$|fountain|water source|waterpump|apothecary|herb|farm|chest|trader|waterpump|port sarim|altar|counter|furnace|anvil',7,2))
if __name__=='__main__':table()
