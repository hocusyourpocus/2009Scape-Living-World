from pathlib import Path
import zipfile,hashlib,sqlite3,json,io,re
from doc19 import file,base
def read(name):return Path(name).read_text(errors='replace')
def audit(name,*parts):
 body=read(name)
 for phrase in parts:assert phrase in body,(name,phrase)
 return body
cohort=audit('cohortD.log','SUMMARY 100 100 100 items 200 each way 45907 33288 packets 745 checked 1400 skipped 11','trades 200')
edge=audit('edgeC.log','FINAL COUNT 181 9','PASS db rejection','PASS native accepted trade','PASS Mira sale of five','PASS coin cap',*['OK_PART '+str(i) for i in range(1,8)])
assert 'ERROR_PART' not in edge and 'Error: ' not in cohort
audit('rolled.log','PASS V9 progressed economy reboot')
audit('walk.log','WALK RESULTS 30 30 0 0')
audit('restart.log','PASS same-tick blocked + post-restart purchase')
h=hashlib.sha256(Path('fixed19.jar').read_bytes()).hexdigest().upper()
assert audit('windowsQA.log','COMPLETE '+h).count('PASS ')==19
def reg(letter):
 f=next(Path('reg').glob('game'+letter+'-*.log'))
 assert h in f.with_suffix('.sha').read_text()
 return f.read_text(errors='replace')
assert 'TRADE_EVENT PASS' in reg('H')
assert all(v in reg('I') for v in ['V10MENU PASS 101 37','DUEL16 PASS 45','PACK17 PASS 9720 100','V10REGFINAL COMPLETE'])
assert 'NAT17 END' in reg('J') and len(re.findall('^NATIVE .* 100 100 0 100',reg('J'),re.MULTILINE))==21
for name,n in [('clean19.db',0),('after200.db',200),('edge9.db',9),('Edge/game/data/eco/grandexchange.db',10)]:
 conn=sqlite3.connect('file:'+name+'?mode=ro&immutable=1',uri=True)
 assert conn.execute('pragma quick_check').fetchall()==[('ok',)]
 s=json.loads(conn.execute('select state from hybrid_world_v2').fetchone()[0]);conn.close()
 assert s['frontier'].get('trades',0)==n and len(s['town'])==500
file('Review/Windows-tests.txt',"""Direct trading V10.1    /    Windows verification    /    20 December 2026

SERVER AND TEST DATA

We ran the installed server code with its bundled Java 11 runtime, local
game data, copied settings and a snapshot of the V9 exchange. The world
target was 500. Test profiles were disposable. The separate restriction
tests ran with cheats turned off. No live character was signed in for QA.

The tests started the world in-process. They sent PlayerAction and
ContinueOption inputs through the server packet processor with simulated
players on the regular player path. They did not drive the graphical
client or use a public server. Locations, ticks, test items and event
timers were controlled where needed.

V10.1 RESULTS

* 100 distinct regular test profiles each bought from and sold back to a
  different town resident. All 200 transactions completed. The test used
  745 inputs and checked 200 item units in each direction across 10 item
  types. Players spent 45,907 gp and received 33,288 gp. Counts, balances
  and stock were checked against the corresponding exchange snapshots.
* In that run 11 additional approaches did not open a trade menu within
  the two-tick observation period. Those attempts were skipped. Their
  precise causes were not recorded. A separate walking test started four
  tiles away on reachable paths. 30 of 30 menus opened in 7 ticks or less.
  Each was cancelled without a sale.
* A separate run passed 181 checks with cheats off. It covered a resident,
  iron miner, three native skilling profiles, Mira Wares, page navigation,
  sales of five, buying ten, stock limits, two players selecting one bot,
  human trade requests and opening the original two-player interface.
* The same run checked moves, timeouts, duplicate inputs, wrong windows,
  cancel, review, full bags, removed funds, missing goods, the coin stack
  limit and all three Ironman modes. Delayed Pay clicks at 0 through 6
  ticks after an external window close left the inventory unchanged.
* An induced SQLite write failure restored the original inventory slots.
  A retry succeeded. A restart preserved stock, cash and trade count.
  A same-tick payment was refused and a new purchase succeeded.
* The pricing calculation passed 1,584 comparisons for 44 item IDs. These
  were arithmetic checks. Only a subset of items was bought in the world.
* During 16 active random events the player could not start trading.
  At 16 open payment screens the event timer deferred the encounter.
* Other tests passed 9,720 event checks, 2,100 native event scenarios
  across 21 types, 100 timer expiries, 45 emote buttons, 45 Duel Arena
  checks and 101 Fist of Guthix / Great Orb Project shop checks.

INSTALL AND RESTORE

19 installer checks passed on the Windows copy. They included normal
profile detection, paths with spaces and an ampersand, open files, an
unsupported archive, damaged setup data, repeat installation, verification
and rollback. The backup matched the original server, synthetic profile
and exchange. Restoring V9 retained subsequent changes to the profile and
market. The V9 world restarted and advanced with the 200 test trades.

LIMITS

These checks do not establish that every client click, route, quest or
minigame works. They do not cover a hard crash between the character
save and market write. Never replace live data with a test database.
The package includes no account files, exchange database or full server.
""")
out=Path('2009Scape-Direct-Trading-V10.1.zip')
allowed=['START-HERE.txt','Install.cmd','Uninstall.cmd','Verify.cmd','Release-notes.txt','Files/Setup.jar','Review/Windows-tests.txt','Review/Build.txt']
assert {p.relative_to(base).as_posix() for p in base.rglob('*') if p.is_file()}==set(allowed)
with zipfile.ZipFile(out,'w') as z:
 for n in allowed:
  p=base/n;b=p.read_bytes()
  if n.endswith('.cmd'):
   assert hashlib.sha256((base/'Files/Setup.jar').read_bytes()).hexdigest().upper().encode() in b
   assert b'\r\n' in b and b'Get-FileHash' not in b
  if not n.endswith('.jar'):
   assert b'USERNAME' not in b and b'new-chat-5' not in b
  z.writestr(zipfile.ZipInfo(p.as_posix(),(2026,12,20,12,0,0)),b,zipfile.ZIP_DEFLATED,compresslevel=9)
with zipfile.ZipFile(out) as z:
 assert z.testzip() is None
 for p in z.namelist():assert z.read(p)==Path(p).read_bytes()
 with zipfile.ZipFile(io.BytesIO(z.read('TradeV10_1/Files/Setup.jar'))) as jar:
  print('Verified payload',jar.namelist());assert jar.testzip() is None
print(out,out.stat().st_size,hashlib.sha256(out.read_bytes()).hexdigest())
