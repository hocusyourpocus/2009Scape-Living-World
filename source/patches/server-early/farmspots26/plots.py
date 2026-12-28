import csv, json, re, pathlib, collections
R=pathlib.Path
def get(f):return json.loads(R(f).read_text(encoding='utf-8-sig'))
def save(f,v):R(f).write_text(json.dumps(v,indent=2)+'\n',encoding='utf8')
rows=list(csv.reader(open('../econ/farmSites10.csv')))[1:]
geo={tuple(map(int,k.split(','))):v for k,v in get('../econ/farmGeo10.json').items()}
full=get('../econ/farmFull10.json')
occupied=set()
def occupy(x,y,z,w,h):
 for k in range(x,x+w):
  for m in range(y,y+h):occupied.add((k,m,z))
for (x,y,z),(i,f,c,w,h) in geo.items():
 if i:occupy(x,y,z,w,h)
for arr in full.values():
 for i,x,y,z,w,h in arr:occupy(x,y,z,w,h)
areas=['South Falador','Catherby','North Ardougne','Port Phasmatys','Harmony Island','Troll Stronghold','Wilderness','Falador Park','Taverley','Gnome Stronghold','Lumbridge','Varrock','Gnome Stronghold','Catherby','Gnome Village','Brimhaven','Lletya','Entrana','Lumbridge','McGrubor\'s Wood','Yanille','Champions\' Guild','Rimmington','South Ardougne','Etceteria','Etceteria','Port Sarim','Brimhaven','Draynor Manor','Canifis','Al Kharid','Draynor Manor','Tai Bwo Wannai']
types=['Allotment','Herb','Flower','Fruit tree','Spirit tree','Hops','Tree','Bush','Belladonna','Mushroom','Cactus','Evil turnip','Calquat tree']
def kind(k):
 for t in types:
  if t=='Tree' and 'CALQUAT' in k:continue
  if '_'+t.upper().replace(' ','_')+'_' in '_'+k+'_':return t
 raise ValueError(k)
gates={4:'morytania',5:'harmony',6:'troll',7:'wilderness',17:'lletya',18:'entrana',25:'etceteria',26:'etceteria',30:'morytania'}
dist=[(0,-1),(0,1),(1,0),(-1,0)]
def ns(a):
 x,y,z=a
 for dx,dy in dist:yield x+dx,y+dy,z
for row in rows:occupied.add(tuple(map(int,row[11:14])))
def is_open(a):return a in geo and geo[a][0]==geo[a][1]==geo[a][2]==0 and a not in occupied
def bfs(chest):
 q=collections.deque();m={}
 def add(a,d):
  if is_open(a) and a not in m:q.append(a);m[a]=d
 for a in ns(chest):add(a,0)
 while q:
  a=q.popleft()
  if m[a]<30:
   for b in ns(a):add(b,m[a]+1)
 return m
used=set();excl=set();plots=[];found={}
for n in ['npc','ground']:
 for e in get('Lab/game/data/configs/'+n+'_spawns.json'):
  for payload in re.findall(r'\{([^{}]+)\}',str(e.get('loc_data',''))):
   parts=payload.split(',')[int(n=='ground'):]
   try:excl.add(tuple(map(int,parts[:3])))
   except ValueError:pass
for row in rows:
 num=int(row[0]);k=row[1];id=int(row[3]);chest=tuple(map(int,row[11:14]))
 if k.endswith('_COMPOST'):continue
 target=[p for p in full[k] if p[1]>=2000 and p[2]<5000]
 reach=bfs(chest);possible=[]
 for i,x,y,z,w,h in target:
  assert id==i and z==0
  for xx in range(x,x+w):
   for yy in range(y,y+h):
    for a in ns((xx,yy,z)):
     if a in used or a not in reach or a in excl:continue
     neighbors=len([j for j in ns(a) if j in reach])
     # A valid, non-corner walk-in from the chest is preferred.
     if neighbors<2:continue
     possible.append((reach[a],-neighbors,a,(x,y,z)))
 assert possible,k
 steps,nb,(tx,ty,tz),(x,y,z)=min(possible)
 used.add((tx,ty,tz));t=kind(k)
 ext=k.split('_')[-1]
 area=areas[num-1]
 label=area+(' '+ext if t=='Allotment' and ext in ['N','S','NW','SE'] else '')
 if t in types[-5:]:label=t+' - '+area
 pl=dict(area=area,type=t,label=label,id=id,x=x,y=y,z=z,tx=tx,ty=ty,tz=tz,gate=gates.get(num),key=k,varbit=int(row[2]),chest=num,cx=chest[0],cy=chest[1],steps=steps)
 plots.append(pl);found[k]=len(possible)
print(collections.Counter(p['type'] for p in plots),len(plots))
print([(p['key'],p['tx'],p['ty']) for p in plots if p['steps']>1])
save('plots.json',plots)
with open('plots.csv','w',newline='') as f:
 wr=csv.DictWriter(f,fieldnames=plots[0]);wr.writeheader();wr.writerows(plots)

