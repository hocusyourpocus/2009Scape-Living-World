from pathlib import Path
import re,json,sys,csv
d=Path(__file__).resolve().parent
out=d.parent/'release29'
def get(name):
 log=d/name
 s=log.read_text(encoding='utf-8-sig')
 assert s.strip().endswith('END_OK'),(name,s.splitlines()[-1])
 for tag in ('ERR-SUITE','Shop unchanged','Startup failed','FAILTRADE','INFUSE_FAIL','ERROR ','Exception:','[SEVERE]'):
  assert tag not in s,tag
 return s
coverage=get('Checks-coverage.log')
vendors=get('Lab-verification.log')
for s,labels in [(coverage,['NATIVE_INFUSE 78 78','SUMMON_PASS 949','CHARM INCLUDING BATCH TESTS PASSED 346','DESKS 8 8','GE_PASS 139']),
 (vendors,['SLAYER_PURCHASES 22','MAX_REWARDS true','REWARDS_UNLOCKED core.game.component.Component','TURAEL TASK','GE29_PASS 255 purchases 49','VERIFIED_ROUTES 5 435 0','SALES 945','TALKED 45','EXCLUDED 52','ALL28 2537','PHOENIX_PASS 258'])]:
 for x in labels+['[Exchange] 5 skill merchants','[Summoning] Pikkupstix now stocks 40 items','[Farm vendors] 45 suppliers']:
  assert x in s,x
 for line in s.splitlines():
  if line.startswith(('PASS-SUITE','GE_PASS','NATIVE_INFUSE','PHOENIX_PASS','SUMMON_PASS','GE29_PASS','CHARM INCLUDING','SLAYER_PURCHASES')):print(line)
def rows(f):
 with (out/f).open(encoding='utf-8-sig') as h:return list(csv.reader(h))[1:]
r=rows('Pouch-recipes.csv')
p=[l.split() for l in coverage.splitlines() if l.startswith('SUMMON_CRAFT ')]
assert len(r)==len(p)==31
assert len(rows('Summoning-stock.csv'))==40
assert len(rows('Exchange-merchants.csv'))==71
full=get('Trial-restocked.log')
assert 'SUMMON_PASS 989' in full
reprices={int(k):(int(cost),int(stock)) for k,cost,stock in re.findall(r'^REPRICE (\d+) (\d+) (\d+)',full,re.M)}
assert len(reprices)==40 and reprices=={int(x[0]):(int(x[3]),int(x[4])) for x in rows('Summoning-stock.csv')}
restored=[l.split() for l in full.splitlines() if l.startswith('SUMMON_CRAFT ')]
assert len(restored)==len(p)
assert sorted((int(x[0]),int(x[-1])) for x in r)==sorted((int(x[2]),int(x[3])) for x in restored)
assert all(a[1:3]==b[1:3] and int(a[3])>=int(b[3]) for a,b in zip(p,restored))
print('Restocked items, full recipe costs and price changes verified')
print('Validated stock counts and recipe costs')


