from pathlib import Path
import json,csv,re,sys
d=Path(__file__).resolve().parent
w=d.parent
dest=w/'zip28'
sites=json.loads((w/'sites28/sites.json').read_text('utf-8-sig'))
plots=json.loads((w/'farmspots26/plots.json').read_text('utf-8-sig'))
def tile(f,x,y,z='z'):return (f[x],f[y],f[z])
assert len(sites)==45 and [s['key'] for s in sites]==[p['key'] for p in plots]
coords={tile(s,'nx','ny','nz') for s in sites}
assert len(coords)==45 and not coords.intersection(set(tile(p,'tx','ty','tz') for p in plots)|set(tile(p,'cx','cy') for p in plots)|set(tile(p,'x','y') for p in plots))
equipment=[(5341,'Rake',20,6),(5343,'Seed dibber',20,6),(952,'Spade',20,3),(5331,'Watering can',30,8),(5329,'Secateurs',20,5),(5325,'Gardening trowel',20,12),(1925,'Bucket',100,2),(6032,'Compost',300,20),(6036,'Plant cure',50,40),(5350,'Plant pot',100,1),(5376,'Basket',30,1),(5418,'Empty sack',30,1)]
seed=[(5318,'Potato seed',300,8,1,'Allotment',3),(5096,'Marigold seed',100,84,2,'Flower',1),(5305,'Barley seed',400,38,3,'Hops',4),(5307,'Hammerstone seed',400,52,4,'Hops',4),(5319,'Onion seed',300,10,5,'Allotment',3),(5324,'Cabbage seed',300,25,7,'Allotment',3),(5308,'Asgarnian seed',400,60,8,'Hops',4),(5291,'Guam seed',100,4,9,'Herb',1),(5101,'Redberry seed',100,4,10,'Bush',1)]
goods=[(a,b,c,e,'','','') for a,b,c,e in equipment]+seed
assert len(set(row[0] for row in goods))==21
def export(name,cols,rows):
 with (dest/name).open('w',encoding='utf-8-sig',newline='') as f:
  cw=csv.writer(f);cw.writerow(cols);cw.writerows(rows)
export('Vendor-stock.csv',['Item ID','Name','Stock per supplier','Full stock price (gp)','Farming level to plant','Patch type','Seeds per planting'],goods)
export('Farm-vendors.csv',['Area','Patch type','Plot','Patch ID','NPC','Supplier X','Supplier Y','Plane','Shop ID'],[(p['area'],p['type'],p['label'],p['id'],'Garden supplier',p['nx'],p['ny'],p['nz'],280100+i) for i,p in enumerate(sites)])
def js(o):return json.dumps(o,separators=(',',':'))
rows=[(p['nx'],p['ny'],p['nz'],p['type'],p['id']) for p in sites]
part=(d/'vendors.js').read_text().replace('__SITES__',js(rows)).replace('__GOODS__',js([(r[0],r[2]) for r in goods]))
(d/'econ/vendorlib.js').write_text(part)
(d/'fixtures.json').write_text(js(dict(sites=sites,goods=goods)))
src=(w/'zip27/World27.js').read_bytes()
(dest/'World28.js').write_bytes(src+b'\n'+part.encode('ascii')+b'\n')
(dest/'mods.json').write_text(json.dumps(['../seeds28/patch.py']))
print(len(sites),'stations,',len(goods),'goods')
