from pathlib import Path
import json,re,collections
def get(path):return json.loads(Path(path).read_text(encoding='utf-8-sig'))
def save(path,data):Path(path).write_text(json.dumps(data,indent=2)+'\n')
plots=get('plots.json')
cells={tuple(map(int,k.split(','))):v for k,v in get('cells.json').items()}
seen=set()
def rect(x,y,w,h):return {(i,j) for i in range(x,x+w) for j in range(y,y+h)}
for (x,y),(ok,flag,id,w,h,name) in cells.items():
 if id:seen|=rect(x,y,w,h)
edges={};hard=set()
for key,obs in get('../econ/farmFull10.json').items():
 edges[key]=set()
 for id,x,y,z,w,h in obs:
  if z==0:edges[key]|=rect(x,y,w,h)
 hard|=edges[key]
seen|=hard
static=set();ground=set()
for n,sites in (('npc',static),('ground',ground)):
 for v in get('Lab/game/data/configs/'+n+'_spawns.json'):
  for payload in re.findall(r'\{([^{}]+)\}',str(v.get('loc_data',''))):
   parts=payload.split(',')[int(n=='ground'):]
   try:x,y,z=map(int,parts[:3])
   except ValueError:continue
   if z==0:sites.add((x,y))
for i,name,w,home,loc in get('spawns.json'):
 for l in (home,loc):
  if l and l[2]==0:static|=rect(*l[:2],w,w)
openxy={xy for xy,v in cells.items() if v[0]==1 and v[1]==0 and xy not in seen}
dirs=[(1,0),(0,1),(-1,0),(0,-1)]
def ns(s):return [(s[0]+i,s[1]+j) for i,j in dirs]
def m(a,b):return abs(a[0]-b[0])+abs(a[1]-b[1])
def path(orig,excl=set(),limit=30):
 d={k:0 for k in orig if k in openxy and k not in excl}
 q=collections.deque(d)
 while q:
  x=q.popleft()
  if d[x]>=limit:continue
  for y in ns(x):
   if y in openxy and y not in d and y not in excl:d[y]=d[x]+1;q.append(y)
 return d
def ch(p):return p['cx'],p['cy']
def t(p):return p['tx'],p['ty']
def dist(s,x):return min([m(s,k) for k in x],default=100)
def nearest(s,x):return min([max(abs(k[0]-s[0]),abs(k[1]-s[1])) for k in x],default=100)
lands=set(map(t,plots));chests=set(map(ch,plots));used=set();results=[]
assert lands<=openxy,lands-openxy
exclude=lands|chests|ground|static
for p in plots:
 ts=t(p);c=ch(p)
 group=[a for a in plots if ch(a)==c]
 cluster=set().union(*(edges[g['key']] for g in group if g!=p))
 candidates=[]
 for s,d in path([ts],used,9).items():
  if s in exclude or dist(s,used)<4:continue
  if nearest(s,chests)<2:continue
  if static & rect(s[0]-1,s[1]-1,3,3):continue
  if any(re.search('gate|ladder|stair|portal|door',str(cells.get(x,[None])[-1]),re.I) for x in rect(s[0]-1,s[1]-1,3,3)):continue
  e=dist(s,edges[p['key']])
  if e>(4 if p["key"]=="DRAYNOR_BELLADONNA" else 3) or dist(s,cluster)<e:continue
  if not all(t(g) in path(ns(c),used|{s},g['steps']) for g in group):continue
  ways=[j for j in ns(s) if j in openxy and j not in used]
  if len(ways)<3:continue
  if not all(j in path(ways[:1],used|{s},5) for j in ways):continue
  blanks=len((rect(s[0]-1,s[1]-1,3,3)&openxy)-used)
  if blanks<6:continue
  score=2*d+1.5*abs(e-2)+abs(d-2)*1.4+1.2*(9-blanks)+8*max(0,2-nearest(s,lands))+8*max(0,3-dist(s,cluster)) + 6*max(0,6-dist(s,used))
  candidates.append((score,s,e,d,len(ways),blanks))
 if p['key']=='ARDOUGNE_ALLOTMENT_N':candidates=[j for j in candidates if j[1]==(2670,3377)]
 if not candidates:
  print('NONE',p['key'],ts);continue
 score,s,e,d,ways,blanks=min(candidates)
 print(p['key'],s,'dist',e,d,'ways',ways,'empty',blanks,'options',len(candidates))
 used.add(s);results.append(dict(**p,nx=s[0],ny=s[1],nz=0,edge=e,path=d,approach=ways))
save('sites.json',results)
print('SITES',len(results))




