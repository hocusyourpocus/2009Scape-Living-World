from map24 import *
from pathlib import Path
from copy import deepcopy
import json,sys
paths=deepcopy(P)
# Every original save retains its worker, waypoint count and role index.
banks=[(3182,3436),(3094,3489),(3094,3491),(3094,3493),(2727,3493),(2724,3493),(2809,3441),(2809,3441),(2811,3441),(2811,3441),(3269,3167),(3257,3257),(3161,3489),(3168,3490),(3254,3420),(3092,3243),(3010,3355),(2722,3493),(2727,3493),(2727,3493),(3092,3243),(2807,3441),(3182,3438),(3182,3436),(3254,3420),(3168,3489),(3182,3440),(3253,3420),(3168,3490),(3161,3490),(2444,3083),(2444,3083),(3229,3300),(3182,3440),(3161,3489),(3092,3243),(3182,3438),(3094,3493),(3168,3489),(3161,3490)]
def anchor(pt):
 x,y=pt
 for u,v,z,id,n,w,h,p,o in O:
  if z: continue
  if n in ('Bank booth','Bank chest') and [x,y] in p:return [u,v,id]
  if n=='Desk' and abs(x-u)+abs(y-v)==1:return [u,v,id]
 if pt==(3257,3257):return [3257,3256,301]
 if pt==(3229,3300):return [3229,3301,36951]
 raise RuntimeError(pt)
keys=[anchor(b) for b in banks]
for i,(x,y) in enumerate(banks):paths[i][0]=[x,y,0]
for i,pt in {6:(2845,3430),7:(2817,3443),8:(2853,3424),9:(2818,3443),10:(3274,3193),11:(3258,3268),12:(3164,3493),13:(3165,3486),14:(3253,3402),21:(2817,3443),25:(3169,3491),27:(3252,3422),28:(3164,3486),29:(3165,3493),30:(2442,3089),31:(2444,3089),34:(3160,3487),35:(3010,3257),36:(3196,3405),38:(3164,3493),39:(3165,3486)}.items():
 paths[i][-1]=list(pt)+[0]
# Alternate resource faces are generated only from the installed map.
ids={0:[11954,11955,11956],1:[11930,11931,11932],4:[2646],5:[25824],7:[2728],9:[2728],15:[5551,5552,5553,1308],16:[1276,1278],17:[1281],18:[1307],19:[1309],21:[2728],33:[24265],36:[24091]}
objs={}
for i,allowed in ids.items():
 point=paths[i][-1]
 opts=[]
 for x,y,z,id,n,w,h,points,actions in O:
  if id not in allowed or z!=point[2] or dist([x,y,z],point)>7:continue
  for u,v in points:
   d=dist([u,v,z],point)
   if (d and i in (7,9,21,5)) or d>6:continue
   opts.append([u,v,z,x,y,id])
 opts=sorted(opts,key=lambda a:dist(a,point))
 assert opts and opts[0][:3]==point,(i,point,opts[:1])
 objs[i]=opts[:16]
for i in [12,13,28,29,38,39]:
 a=paths[i][-1]
 objs[i]=[a+anchor(tuple(a[:2]))]
npc={6:[2852,3427,14,333,312],8:[2853,3425,15,313],10:[3275,3193,6,2824],11:[3259,3266,10,81,397,1767],14:[3253,3402,6,553],20:[3085,3228,8,316],30:[2443,3089,6,1526],31:[2443,3089,6,1526],35:[3011,3257,7,583]}
# The remaining portable jobs must perform their craft in a verified work area.
portable=[22,23,25,26,27,34,37]
assert set(objs)|set(npc)|set(portable)|{2,3,24,32}==set(range(40))
def js(a):return json.dumps(a,separators=(',',':'))
sheet={'banks':keys,'sites':objs,'npc':npc,'portable':portable}
Path('matrix.json').write_text(js({'paths':paths,**sheet}))
for i,p in enumerate(paths):
 for x,y,z in [p[0],p[-1]]:
  if G.get(f'{x},{y},{z}',0x100)&0x12c0100:print('BLOCK',i,x,y,z)

def transform(s):
 def change(a,b):
  nonlocal s
  assert s.count(a)==1,(a,s.count(a))
  s=s.replace(a,b)
 change('var paths='+js(P),'var paths='+js(paths))
 change('function processWorkers(){',Path('crew.js').read_text().replace('ACTIVITY24',js(sheet))+'\nfunction processWorkers(){')
 change("if(i===32&&!farm23.ready(w,v,key,now))return", "if(i===32&&!farm23.ready(w,v,key,now))return\n if(!crew24.ready(w,v,i,key,now))return")
 change("if(i===32){farm23.walk(w,v,key,time);return}","if(i===32){farm23.walk(w,v,key,time);return}\n if(key==='work'&&!metal20.sites[i]){crew24.animate(w,v,i);return}\n if(crew24.go(w,v,i,key,time))return")
 change("if(i===32||metal20.sites[i])key='out';dest=path[1]","key='out';dest=path[1]")
 change("if(i===6)add(301,1)","if(i===3)add(4,1)\n if(i===33&&w.load)add(229,w.load)\n if(i===6)add(301,1)")
 change("if(v.tries>=3){AI.deregister(v.b.getUid());people[i]=null}","if(v.tries>=3){v.delay=time+30;w.activity='Waiting for the route to clear';v.tries=0}")
 change("lv>=31?1357:1355;atk=tool===1359?40:tool===1357?30:20","lv>=31?1357:lv>=21?1355:lv>=6?1353:1351;atk=tool===1359?40:tool===1357?30:tool===1355?20:tool===1353?5:1")
 for old,new in [('Flax picker\',1779,10,{},12,12,[2725,3492,2741,3444],827','Flax picker\',1779,10,{},12,12,[2725,3492,2741,3444],535'),("Water carrier',227,10,{},12,17,null,827","Water carrier',227,10,{},12,17,null,832"),("Herb gatherer',199,8,{},19,27,null,827","Herb gatherer',199,8,{},19,27,null,535"),("Essence miner',7936,20,{},14,47,[3254,3420,3253,3401],0","Essence miner',7936,20,{},14,47,[3254,3420,3253,3401],625")]:change(old,new)
 change("i===32?'Taking feathers to the coop':'Taking '+w.cargo+","i===32?'Taking feathers to the coop':i===11?'Taking hides to the farm handoff':'Taking '+w.cargo+")
 change("i===32?'Sorting feathers at the coop':'Banking'","i===32?'Sorting feathers at the coop':i===11?'Sorting hides at the farm':'Banking'")
 return s
if __name__=='__main__':
 s=transform(Path('../farm23/World23.js').read_bytes().decode())
 if 'full' in sys.argv:
  import importlib.util
  a=importlib.util.spec_from_file_location('rt',Path('../routes24/transform.py').resolve());m=importlib.util.module_from_spec(a);a.loader.exec_module(m);s=m.transform(s)
 s+='\n'+Path('canoeGuard.js').read_text()
 Path('../zip24/World24.js').write_bytes(s.encode())
 print('Built worker script',len(s))

