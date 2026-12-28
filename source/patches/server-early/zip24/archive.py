from delta import *
import re,shutil
root=Path('LivingWorld-V10.5')
review=root/'Review'
m=json.loads(Path('release-meta.json').read_text())
w=Path('../workers24')
def log(n):
 p=w/(n+'.log')
 text=p.read_text(encoding='utf-8-sig')
 assert text.rstrip().endswith('END_OK'),n
 assert not re.search(r'(?m)^(ERROR|Error|FAIL |TESTERR|.*Exception:|\[Hybrid GE\] worker [0-9]+ .+Error)',text),n
 return text
r=m['hash']
assert r=='F327F023B2745449FB9F792A954BF1DB8B94DB72B1C721F52C61ACF7BB52D75D' and digest('Source/V10.5.jar')==r and digest(w/'Trial/game/server.jar')==r and digest(w/'Checks/game/server.jar')==r
assert digest(root/'Files/Update.gz')==m['payload']
assert digest('../portals24/Lab/game/release.jar')==r
assert digest('Source/V10.3.jar')==m['sources']['V10.3'] and digest('Source/V10.4.jar')==m['sources']['V10.4']
assert all(digest(root/'Files/Setup.ps1') in (root/(f+'.cmd')).read_text() for f in ['Install','Verify','Uninstall'])
older='D630B94332E34505BC667ABB0E0A040618A6E728CD6AE9DCDD018A2FC27DF89C'
assert digest(w/'Lab/game/server.jar')==older
with zipfile.ZipFile(w/'Lab/game/server.jar') as a,zipfile.ZipFile('Source/V10.5.jar') as b:
 assert [n for n in b.namelist() if a.read(n)!=b.read(n)]==['core/game/system/command/sets/LocalEconomy.class']
 exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0],d:={})
 extract=lambda z:b''.join(p[1] for p in d['chunks'](z.read('core/game/system/command/sets/LocalEconomy.class'))).decode()
 assert extract(b)==extract(a)+'\n'+(w/'canoeGuard.js').read_text()
 assert extract(b).encode()==Path('World24.js').read_bytes()
assert 'SNAPSHOT_OK 40 34 53 8 0 500' in log('snapshot')
assert 'NO_UNEARNED 22 22' in log('restored')
assert 'SUITE24 12 19 6 0' in log('v105-house') and 'EXTRA24 0' in log('final-extra')
assert 'TOTAL 73 298 0' in log('final-final24') and 'ENGINE_TOTAL 14 35 0' in log('final-final24')
assert 'JEWELS 104 0' in log('final-suite4') and digest(w/'Item-teleports.txt')==digest('../items24/Item-teleports.txt')
assert 'CANOE_TOTAL 96 44 52 0' in log('canoeall')
assert 'CT_TESTS 128 128' in Path('../portals24/release.log').read_text(encoding='utf-8-sig')
installer=Path('install-checks.log').read_text(encoding='utf-8-sig')
assert r in installer and installer.strip().endswith('FINISHED 44') and installer.count('PASS ')==44
def txt(file,data):
 Path(file).write_bytes(('\r\n'.join(data.strip().splitlines())+'\r\n').encode('utf-8-sig'))
txt(root/'Readme.txt',Path('Readme.txt').read_text())
txt(review/'Installer-checks.txt',installer)
sources={'tab24':['Tests.txt'],'items24':['Item-teleports.txt'],'spells24':['Spell-review.txt','Spell-cases.csv'],'routes24':['Travel-reviewed.txt','Travel-destinations.csv'],'portals24':['Map-travel-notes.txt','Map-travel-tests.csv','Map-travel-options.csv']}
for k,names in sources.items():
 for name in names:
  p=Path('..',k,name);q=review/('Home-and-tablets.txt' if name=='Tests.txt' else name)
  if name.endswith('.txt'):
   v=p.read_text(encoding='utf-8-sig')
   if name=='Map-travel-notes.txt':
    assert older in v
    v=v.replace(older,r).replace('Canoe destinations and essence mine landing points were\nchecked against the map only.', 'The network suite checked canoe and essence mine landing tiles.\nSeparate worker and canoe tests exercised those forms of travel.')
   txt(q,v)
  else:q.write_bytes(p.read_bytes())
for n,expected in [('Spell-cases',73),('Travel-destinations',214),('Map-travel-tests',380),('Map-travel-options',936)]:
 with (review/(n+'.csv')).open(encoding='utf-8-sig',newline='') as fp:
  rows=list(csv.reader(fp));assert len(rows)==expected+1,(n,len(rows))
  assert all(len(row)==len(rows[0]) for row in rows)
def report(name,data):
 with (review/name).open('w',encoding='utf-8-sig',newline='') as h:csv.writer(h).writerows(data)
canoes=[['Origin','Boat','Selection','Expected','Observed tile','Result']]
for mat in re.findall(r'^CANOE (\S+) (\S+) (\S+) (\S+) (\[[^\]]+\]) (Pass|Fail)',log('canoeall'),re.M):
 assert mat[-1]=='Pass'
 canoes.append(mat)
assert len(canoes)==97
report('Canoe-travel.csv',canoes)
jobs=re.findall(r"\['([^']+)',\d+,\d+,\{",Path('World24.js').read_text().split('function isMerchant(')[0])
roles=json.loads(Path('roles.json').read_text())
assert len(jobs)==len(roles)==40
def trips(n):
 s=log(n); assert re.search(r'FINISH \d+ 40 40 0 true',s) and 'BAD []' in s
 t={int(i):(int(cnt),pos) for i,cnt,pos in re.findall(r'^RESULT (\d+) (\d+) \d+ \d+ (\[[^\]]+\]) ',s,re.M)}
 assert len(t)==40 and all(val[0]>0 for val in t.values()),(n,len(t))
 return t
a=trips('v105');b=trips('restored')
withheld={0,1,4,5,6,7,8,9,10,11,15,16,17,18,19,20,21,30,31,33,35,36}
rows=[['Worker','Role','Work check','Example work tile','Completed trips in normal test','Target withheld','Completed trips in recovery run']]
for i,n in enumerate(jobs):
 rows.append([i+1,n,roles[i],a[i][1],a[i][0],'No credit while unavailable' if i in withheld else 'Not withheld',b[i][0]])
report('Economy-workers.csv',rows)
txt(review/'Coverage.txt',"""Living World V10.5   |   Server validation
20 December 2026

The tests used dedicated copies, controlled market levels, simulated
characters and the native server's event loop. No customer save, account,
market data or game installation is in this archive.

Workers
The normal test recorded at least one complete trip for all 40 roles,
including travel to the work site and a return with the job accounted
for. The four merchants can finish a price check without a sale.
The test watched for animation 827 and for cooking outside the range
work tiles. Neither occurred. The essence miner travelled to the mine,
worked alongside a Rune Essence rock, exited and returned with stock.
The CSV shows sampled work locations. These can change between runs.

In a separate run, targets for 22 roles were inactive for 420 game
ticks. No worker under that restriction received cargo or job XP.
The targets returned, including moving farm animals and traders, and
all 40 workers completed a trip. In an earlier trial the hide trader
kept following moving cattle. The final approach checks for a nearby
eligible member of the herd with clear sight before crediting work.

A copy of an existing economy with its 500-bot target preserved was
advanced 380 ticks. All 40 worker identities and economy settings were
retained. Thirty-four workers completed 53 trips between them. The
eight returning loads were credited. The checks treat the four market
merchants' holdings separately from workers' production inventories.

Travel
See individual reports for cases, blocked attempts and test limits.
The canoe test exercised the server's travel menu with all four boats
at all four launch stations, selecting each destination and an unknown
button. All 44 permitted trips and 52 refusals behaved as expected.
The test staged the boat selection. It did not build canoes by hand.

The released server includes the canoe selection fix. Network, canoe,
home tablet and normal worker checks were repeated on that build.
The alternate worker tests, portal chamber, blocked-house checks, item
and spell suites used the preceding combined build. A byte comparison
confirmed the sole addition between those builds was the canoe menu
handler. Command and map inventory checks also used isolated builds.
Counts in the individual reports overlap. A registered handler or a
walkable coordinate alone does not prove every player journey works.

The Windows installer passed 44 checks, including upgrades from both
supported versions, rollback, a second install, active-file protection,
corrupt payloads and unsupported versions.

Release server SHA-256
"""+r+'\n\nPrevious test server SHA-256\n'+older)
allowed={'Install.cmd','Verify.cmd','Uninstall.cmd','Files/Setup.ps1','Files/Update.gz','Readme.txt','Review/Server-changes.csv','Review/Installer-checks.txt','Review/Coverage.txt','Review/Economy-workers.csv','Review/Canoe-travel.csv','Review/Home-and-tablets.txt'}|{'Review/'+n for names in sources.values() for n in names if n!='Tests.txt'}
files=sorted(p for p in root.rglob('*') if p.is_file())
assert {p.relative_to(root).as_posix() for p in files}==allowed
arc=Path('2009Scape-Living-World-V10.5.zip')
with zipfile.ZipFile(arc,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for p in files:
  assert not p.is_symlink()
  if p.suffix!='.gz':assert b'C:\\Users\\' not in p.read_bytes(),p
  z.write(p,p.as_posix())
with zipfile.ZipFile(arc) as z:
 assert z.testzip() is None
 for p in files:assert z.read(p.as_posix())==p.read_bytes()
 print('Archive verified',arc,len(z.infolist()),arc.stat().st_size,digest(arc))
