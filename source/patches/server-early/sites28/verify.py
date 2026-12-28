exec(open('sites.py').read().split('for p in plots:')[0])
import csv
rows=get('sites.json')
assert [v['key'] for v in rows]==[v['key'] for v in plots]
used={(e['nx'],e['ny']) for e in rows}
assert len(used)==45 and not used&exclude
for p in rows:
 tile=p['nx'],p['ny']
 assert tile in openxy and not tile in hard and tile not in static and tile not in ground
 assert not static & rect(tile[0]-1,tile[1]-1,3,3)
 assert t(p) in path(ns(ch(p)),used,p['steps'])
 ways=[j for j in ns(tile) if j in openxy and j not in used]
 assert len(ways)>=3 and all(w in path(ways[:1],used,5) for w in ways)
 assert all(w in path([t(p)],used,15) for w in ways)
 assert nearest(tile,chests)>=2 and nearest(tile,lands)>=1
 assert p['edge']==dist(tile,edges[p['key']])
 for g in rows:
  other=g['nx'],g['ny']
  if tile!=other:assert m(tile,other)>=4
print('PASS all-vendors-as-walls',len(used),'chests',len(chests),'plot-tiles',len(hard),'open',len(openxy),'checked',len(cells))
with open('Farming-vendors.csv','w',newline='',encoding='utf-8-sig') as out:
 w=csv.writer(out)
 w.writerow(['Area','Patch type','Plot','Vendor X','Vendor Y','Plane','Amulet X','Amulet Y','Chest X','Chest Y'])
 for p in rows:w.writerow([p[k] for k in ('area','type','label','nx','ny','nz','tx','ty','cx','cy')])

