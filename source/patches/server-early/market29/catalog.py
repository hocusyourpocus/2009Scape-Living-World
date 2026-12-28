from pathlib import Path
import csv, json, re, shutil, sys
d=Path(__file__).resolve().parent
w=d.parent
out=w/'release29'
def write(name,headers,rows):
 with (out/name).open('w',encoding='utf-8-sig',newline='') as f:
  t=csv.writer(f)
  t.writerow(headers)
  t.writerows(rows)
def lines(name):
 raw=Path(name).read_bytes()
 return raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8-sig').splitlines()
main=lines(d/(sys.argv[1] if len(sys.argv)>1 else 'Lab-together.log'))
stock=json.loads(next(l[8:] for l in main if l.startswith('STOCK29 ')))
assert len(stock)==49 and len({(s[1],s[4]) for s in stock})==49
slayer=next(l.split('Slayer Equipment ',1)[1] for l in lines(d/'Lab-check.log') if l.startswith('SHOP 159 '))
slayerrows=[x.rsplit(' ',3) for x in slayer.split(', ')]
assert len(slayerrows)==22
if any(l.startswith('SLAYER_PRICES ') for l in main):
 prices=json.loads(next(l[14:] for l in main if l.startswith('SLAYER_PRICES ')))
 for title,id,count,discard in slayerrows:
  assert int(prices[id])>0
  stock.append(['Slayer','Turael',3164,3503,id,title,count,prices[id]])
stock.sort(key=lambda r:r[2])
write('Exchange-merchants.csv',['Skill','Merchant','X','Y','Item ID','Item','Stock','Full stock price (gp)'],stock)
shutil.copyfile(w/'summon29/Summoning-stock.csv',out/'Summoning-stock.csv')
with (out/'Summoning-stock.csv').open(encoding='utf-8-sig') as f:
 price={int(row['Item ID']):int(row['Full stock price (gp)']) for row in csv.DictReader(f)}
assert len(price)==40
matrix=[]
for line in lines(w/'summon29/probe.log'):
 if not line.startswith('RECIPE '):continue
 _,name,pid,level,slot,items=line.split(' ',5)
 if int(slot)<0:continue
 offers={int(v[1]):(v[0],int(v[2])) for v in [row.split('/') for row in items.split(',')]}
 if not set(offers).issubset(price):
  assert int(level)>42
  continue
 title=name.removesuffix('_POUCH').replace('_',' ').lower().replace('lukrer','lurker').replace('tz kih','Tz-Kih').capitalize().replace('tz-kih','Tz-Kih')
 maincharms=[k for k in offers if k in (12158,12159,12160,12163)]
 assert len(maincharms)==1
 c=maincharms[0];extra=[k for k in offers if k not in (12155,12183,c)]
 assert len(extra)==1
 assert offers[12155][1]==offers[c][1]==offers[extra[0]][1]==1
 cost=sum(price[i]*q for i,(_,q) in offers.items())
 matrix.append([int(level),title,pid,offers[c][0],offers[extra[0]][0],offers[12183][1],1,cost])
assert len(matrix)==31
write('Pouch-recipes.csv',['Summoning level','Familiar','Pouch ID','Charm','Additional ingredient','Spirit shards','Empty pouch','Full stock cost (gp)'],sorted(matrix))
print(len(stock),'Exchange items and',len(matrix),'Pikkupstix recipes. Starter range',sum(m[0]<=42 for m in matrix))

