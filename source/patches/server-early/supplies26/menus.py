import json,csv
from pathlib import Path
def transform(s):
 rows=json.loads(Path('../farmspots26/plots.json').read_text(encoding='utf-8-sig'))
 assert len(rows)==len(set(x['key'] for x in rows))==len(set((x['tx'],x['ty'],x['tz']) for x in rows))==45
 sites=['South Falador','Catherby','North Ardougne','Port Phasmatys']
 def by_type(t):return sorted([v for v in rows if v['type']==t],key=lambda v:v['area'])
 def leaf(name,row):return [name, rows.index(row)]
 def page(title,node):
  if len(node)>4:return [title,node[:3]+[page('More '+title.lower(),node[3:])]]
  return [title,node]
 def crops(t,name):return page(name,[leaf(r['area'],r) for r in by_type(t)])
 hubs=[]
 for a in sites:
  ps=[v for v in rows if v['area']==a and v['type'] in ('Allotment','Herb','Flower')]
  assert len(ps)==4
  tags={'N':'North','S':'South','NW':'North-west','SE':'South-east'}
  def label(r):
   if r['type']=='Allotment':return tags[r['label'].split()[-1]]+' allotment'
   return r['type']+' patch'
  hubs.append(page(a,[leaf(label(r),r) for r in ps]))
 rare=[leaf(r['type']+' - '+r['area'],r) for r in rows if r['type'] in ['Belladonna','Evil turnip','Mushroom','Cactus']]
 unique=[leaf(r['area']+' '+r['type'].lower()+(' (PvP)' if r['gate']=='wilderness' else ''),r) for r in rows if r['gate'] in ('harmony','troll','wilderness')]
 tree=page('Farming teleports',[
  page('Allotment farms',[*hubs]),
  page('Trees',[crops('Tree','Wood trees'),crops('Fruit tree','Fruit trees'),crops('Spirit tree','Spirit trees'),leaf('Calquat - Tai Bwo Wannai',by_type('Calquat tree')[0])]),
  page('Hops and bushes',[crops('Hops','Hops'),crops('Bush','Bushes')]),
  page('Special patches',unique+[page('Other special patches',rare)])])
 used=set()
 def visit(node,clicks,labels):
  name,action=node
  assert 0<len(name)<=33,name
  if isinstance(action,int):
   assert action not in used
   used.add(action)
   r=rows[action]
   r['path']=clicks+([1] if r['gate']=='wilderness' else [])
   r['menu']=' > '.join(labels+[name]+(['Confirm PvP'] if r['gate']=='wilderness' else []))
   return
  assert 1<=len(action)<=4 and len({c[0] for c in action})==len(action)
  for i,a in enumerate(action):visit(a,clicks+[i],labels+([name] if clicks else []))
 visit(tree,[],[])
 assert len(used)==len(rows)
 Path('routes.json').write_text(json.dumps(rows,indent=1))
 with Path('Destinations.csv').open('w',encoding='utf-8-sig',newline='') as f:
  w=csv.writer(f);w.writerow(['Area','Farming patch','Menu choices','Arrival X','Arrival Y','Plane','Access check','Patch definition','Object ID'])
  gates={None:'Standard teleport rules','wilderness':'PvP warning and confirmation','entrana':'Entrana equipment and familiar check','harmony':'The Great Brain Robbery requirements','lletya':"Mourning's End Part I requirements",'morytania':'Priest in Peril complete','troll':"My Arm's Big Adventure requirements",'etceteria':'The Fremennik Trials complete'}
  for r in sorted(rows,key=lambda x:x['path']):w.writerow([r['area'],r['type'],r['menu'],r['tx'],r['ty'],r['tz'],gates[r['gate']],r['key'],r['id']])
 compact=[{k:r[k] for k in ['key','gate','id','x','y','z','tx','ty','tz']} for r in rows]
 go=Path('warp.js').read_text().replace('@@TREE@@',json.dumps(tree)).replace('@@ROWS@@',json.dumps(compact,separators=(',',':')))
 marker='function shopMenu9(p,k,offset){'
 assert s.count(marker)==1
 return s.replace(marker,go+'\n'+marker)

