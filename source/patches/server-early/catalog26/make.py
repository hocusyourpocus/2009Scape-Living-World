from pathlib import Path
import json,re,csv,collections
def read(p):return json.loads(Path(p).read_text(encoding='utf8'))
cfg={int(c['id']):c for c in read('Lab/game/data/configs/item_configs.json')}
shops=read('Lab/game/data/configs/shops.json')
items={int(k):v for k,v in read('items.json').items()}
def stocked(s):return [int(k) for k,v in re.findall(r'\{(\d+),(\d+)',s['stock'] or '') if int(v)>0]
coin=[s for s in shops if s['currency']=='995']
general=[s for s in coin if s['general_store']=='true']
freq=collections.Counter(i for s in general for i in stocked(s))
assert len(general)==41 and len(freq)==73
groups={
'General store staples':[1931,1935,1735,1925,1923,1887,590,1755,2347,550,9003],
'General supplies':[954,946,970,973,36,596,1823,1831,1937,1921,1929,1941,2309,2142,1061,1059],
'Mining and Smithing':[1265,1267,1269,436,438,440,453,2349,2351],
'Woodcutting and Firemaking':[1351,1349,1353,975,1511,1521],
'Fishing':[303,305,307,309,311,301,313,314,13431],
'Cooking':[2313,1955,1942,1973,1933,1980,2132,2138,1965,1985,1982,1550,1927,1963,1957,317,327],
'Farming':[5376,6032,5418,6036,5350,5354,5341,5329,5343,952,5325,5331],
'Crafting':[1592,1597,1595,1733,1734,5523,9434,11065,1759,1785,434,1761,1737,1739,1741,1779,1781,1783,401,1775],
'Fletching and Ranged':[39,40,52,53,1777,882,884,841],
'Construction':[8794,8790,4819,4820,1539,960,3211,3420],
'Herblore':[229,227,233,221,199,249,1939],
'Hunter':[10006,10008,10010,10012,10150,10029,10031],
'Magic and Runecrafting':[554,555,556,557,558,559,1436],
'Prayer':[526]
}
assert set(i for i,n in freq.items() if n>=28)==set(groups['General store staples'])
assert all(i in freq for i in groups['General supplies'])
rows=[];details=[];ids=set()
for category,bucket in groups.items():
 for i in bucket:
  assert i not in ids
  ids.add(i)
  d=items[i]
  assert d['canonical'] and d['noteT']==d['lendT']==-1 and d['tradable'] and d['guide']>0,(i,d)
  assert cfg[i]['tradeable']=='true'
  sn=d['note']
  if sn!=-1:
   n=items[sn]
   assert n['note']==i and not n['canonical'] and n['noteT']>=0 and n['stack'] and n['name']==d['name'],(i,n)
  else:assert d['stack'],(i,d)
  names=[s['title'].rstrip('.') for s in coin if i in stocked(s)]
  if freq[i]>=2:source=str(freq[i])+' coin-based general stores'
  elif names:source=' / '.join(names[:2])
  else:source='Basic skill material or tool'
  name=d['name']
  if i in [5350,5354]:name+=(' (empty)' if i==5350 else ' (filled with soil)')
  rows.append(dict(id=i,name=name,category=category,source=source))
  details.append([i,name,category,source,freq[i],d['guide'],cfg[i].get('ge_buy_limit',''),sn if sn>0 else '',d['stack']])
assert 995 not in ids and ids.isdisjoint({items[i]['note'] for i in ids})
rows.sort(key=lambda t:t['id'])
Path('stock.json').write_text(json.dumps(rows,indent=2,ensure_ascii=True)+'\n',encoding='ascii')
with open('stock.csv','w',encoding='utf-8-sig',newline='') as f:
 w=csv.writer(f);w.writerow(['Item ID','Item','Group','Selection basis or example shop','General stores','Fresh server guide (gp)','Configured GE buy limit','Note ID','Stackable']);w.writerows(sorted(details))
print('Catalog',len(ids),len(groups),'categories,',len(ids&set(freq)),'general products,',sum(1 for i in ids if items[i]['stack']),'stackables')
for i in sorted(ids): print(i,items[i]['name'],items[i]['guide'],cfg[i].get('ge_buy_limit','-'))

