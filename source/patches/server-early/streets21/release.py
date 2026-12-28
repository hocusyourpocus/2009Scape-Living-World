from pathlib import Path
import hashlib,zipfile,json
from notes import txt,pkg,review,prev,manifest,h
def require(log,*terms):
 raw=Path(log+'.log').read_text(encoding='utf-8-sig',errors='replace')
 assert not any(c in raw for c in ['\nERROR ','\nFAIL ','[Hybrid GE] V2 ','ReferenceError','TypeError:','Exception:','INPUT_ERROR','CHECK FAILURE']),log
 for t in terms:assert t in raw,(log,t)
 return raw
require('combined','PILOT 810 n 500','"vines":21','"plunder":4','"pyramid":4','"brim":35','"garden":35','[Shopkeepers] 181 indoor routes, 2 corrected spawns','END_OK')
require('play_mobility','27744 steps 13645 open 14099 blocked 13872 diagonal 0 differences','FULL_PASS 40','END_OK')
a=require('play_clothing','SWORDS 24375','SWORDS 24376','TRADES 551 4 4','TRADES 552 3 3','OTHER_UNCHANGED 242','PAGE 1 11','PAGE 2 35','ALL_ROUTES_PASS','escaped 0 stuck 0 missed 0','SELLERS_PASSED','END_OK')
assert a.count('\nVERIFIED ')==46
require('play_integrated','bad 0 done true','FORGE SUMMARY 78 103 {"restricted":9,"opened":94}','SOLD 137','TRADE_COMPLETE','END_OK')
require('navigation2','RETRIES 100 28 NO_FALLBACK LEGAL_WALK 100','SUMMARY true true true','END_OK')
assert Path('firstQA.log').read_text(errors='replace').count('\nPASS ')==20
tested=Path('Lab/game/server.jar')
assert h==hashlib.sha256(Path('Trial/game/server.jar').read_bytes()).hexdigest().upper()
with zipfile.ZipFile('untouched.jar') as z,zipfile.ZipFile(tested) as t:
 assert set(z.namelist())==set(t.namelist()) and len(z.namelist())==len(t.namelist())
 changes={e['path']:e for e in manifest['files']}
 for k in z.namelist():
  if k in changes:
   assert t.read(k)==(pkg/'Files'/changes[k]['file']).read_bytes()!=z.read(k)
  else:assert t.read(k)==z.read(k)
 assert len(changes)==15
 print('Compared',len(z.namelist()),'entries with V10.1 and checked all',len(changes),'changed entries.')
txt(review/'Test-results.txt',"""V10.3 local server tests    /    20 December 2026

The included installer ran against a disposable V10.1 copy. The game
tests used the same installed server bytes in both test folders.
No live profile was used. Tests simulated player clicks, NPC movement
and server ticks. They did not operate the graphical client.

VARROCK AND INDOOR MERCHANTS

* Both sword sellers stayed in their room for 1,200 ticks with the door
  open and another 1,200 with it closed. Trade opened from all seven
  patrol positions. The sword seller and Karamja assistant returned to
  their corrected homes on simulated respawn.
* All 181 assigned sellers were tested for 1,200 NPC ticks each. There
  were no off-route tiles. All 180 moving merchants visited all their
  assigned tiles. Wydin stayed in place.

THESSALIA

* Both Trade and the buy-clothes dialogue opened the selection menu.
  46 separate paid purchases passed, including checking the price,
  equipping the item and confirming that no rare could be sold back.
* Cancel, insufficient cash, full inventory, out-of-range selection,
  buying up the stock, empty stock and two restocks passed. The original
  12 stock lines, a normal sale and purchase, and Change-clothes passed.
  The check found no rare price or menu overrides on 242 other stores.

TRAVEL

* 40 movement checks passed. Across 12 test sites the live tile masks
  matched the native movement rule for 27,744 directions, of which
  13,872 were diagonal. 13,645 were open and 14,099 were blocked.
* Tests covered both steps of a run, a long jump, changing floors,
  closed and opened doors, ordinary player movement, blocked and
  allowed teleports, all four garden gates and two course obstacles.
  The Seers worker used the door and ladder in both directions.
* 100 test bots retried invalid floor, distance or solid destinations
  28 times each. None jumped. All 100 then walked to a legal tile.
* Static review checked 1,344 distinct configured tiles across bot jobs,
  towns, merchants, sports and activities. It found no remaining solid
  tile in this sample after the coordinate fixes. All 588 town route
  pairs and 44 merchant legs connected in both directions. Doors, ladders
  and the Tears of Guthix gate require separate interaction handling.

WORLD SIMULATION

The 810-tick run ended with 500 active artificial players. Population
varies during events and transitions. Activity counters increased by
35 in Brimhaven, 35 in Sorceress's Garden, 24 in Puro-Puro, 21 in
Vinesweeper, 20 in Mage Training Arena, 16 in Treasure Trails, 10 in
Blast Furnace, 4 in Pyramid Plunder and 4 in Agility Pyramid.

Bots reached the Warriors' Guild animator and visited Barrows crypts.
The run did not establish full round completion at the Warriors' Guild,
Barrows or Clan Wars. The eastern garden remains a map limitation.
These results do not cover every player state or instance.

EARLIER FEATURES AND INSTALLER

* All three workshop jobs completed trips without an off-site work
  animation. A forced interruption stopped work, retained materials
  and resumed correctly. The 103 workshop interface inputs produced
  94 expected openings and 9 expected restrictions. A bot trade opened
  from the normal player action, completed a purchase and a resale.
* 20 installer checks covered folder detection, locked and incorrect
  files, damaged packages, backup, verification, repeat installation,
  restoration and preservation of later account and exchange changes.
  A file comparison checked the 15 changed server entries against the
  update and every other entry against the V10.1 original.""")
expected={'START-HERE.txt','Thessalia.txt','Release-notes.txt','Install.cmd','Uninstall.cmd','Verify.cmd','Files/Apply.js','Review/Build.txt','Review/Shop-routes.csv','Review/Test-results.txt'}
expected.update('Files/'+row['file'] for row in manifest['files'])
expected.update('Review/V10.2/'+n for n in ['Map-audit.txt','Map-coverage.csv','Player-interactions.csv','Station-approaches.csv','Station-locations.csv','Verification.txt','Workshop-notes.txt'])
actual={f.relative_to(pkg).as_posix() for f in pkg.rglob('*') if f.is_file()}
assert actual==expected,actual^expected
arc=Path('2009Scape-Living-World-V10.3.zip')
with zipfile.ZipFile(arc,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for item in sorted(expected):
  f=pkg/item
  data=f.read_bytes()
  assert b'USERNAME' not in data.lower() and b'\\users\\' not in data.lower(),item
  z.write(f,f.as_posix())
with zipfile.ZipFile(arc) as z:
 assert z.testzip()==None
 for i in z.namelist():assert z.read(i)==Path(i).read_bytes()
 print('Release',len(z.namelist()),'files',arc.stat().st_size,hashlib.sha256(arc.read_bytes()).hexdigest())

