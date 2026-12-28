from pathlib import Path
import csv,json,hashlib,zipfile,sqlite3,io
def sha(b):return hashlib.sha256(b).hexdigest().upper()
def table(p):
 with p.open(encoding='utf-8-sig',newline='') as inp:return list(csv.DictReader(inp))
def save(n,txt):
 (dist/n).write_bytes((txt.strip().replace('\r\n','\n')+'\n').replace('\n','\r\n').encode('utf-8'))
def copy(n,src): save(n,Path(src).read_text(encoding='utf-8-sig'))
meta=json.loads(Path('manifest.json').read_text())
tested=Path('Lab/game/server.jar')
assert sha(Path('untouched.jar').read_bytes())==meta['base']
installed=sha(tested.read_bytes())
assert Path('firstQA.log').read_text().count('PASS ')==20
assert 'WIN_COMPLETE '+installed in Path('firstQA.log').read_text()
with zipfile.ZipFile('untouched.jar') as a,zipfile.ZipFile(tested) as b:
 assert sorted(a.namelist())==sorted(b.namelist())
 delta={k for k in a.namelist() if a.read(k)!=b.read(k)}
 assert len(delta)==6 and delta=={r['path'] for r in meta['files']}
 for row in meta['files']:
  assert sha(b.read(row['path']))==row['patched'] and sha(a.read(row['path']))==row['original']
dist=Path('WorkshopV10_2')
evidence=dist/'Review'; evidence.mkdir(exist_ok=True)
home=Path('../forgeMap')
for k,n in [('Station-locations.csv',120),('Station-approaches.csv',638),('Map-coverage.csv',1229)]:
 assert len(table(home/k))==n
 copy('Review/'+k,home/k)
copy('Review/Map-audit.txt',home/'Map-audit.txt')
click=Path('Lab/forge-interfaces.csv')
rows=table(click);assert len(rows)==103 and sum(r['result']=='opened' for r in rows)==94 and sum(r['result']=='restricted' for r in rows)==9
assert len(set((r['x'],r['y'],r['z']) for r in rows))==78
copy('Review/Player-interactions.csv',click)
qa=Path('integrated.log').read_text()
for k in ['WORK_GOOD','WORK RESULT','bad 0 done true','FORGE SUMMARY 78 103','LAYER 11008 -2 1 11376 [3115, 9322, 1] -1 311 true','LAYER 11008 1 0 11376 [3115, 9322, 1] -1 137 true','LAYER 2783 -1 -1 25761 [2713, 3495, 0] 300 137 true','TRADE_COMPLETE','END_OK']:
 assert k in qa,k
assert 'FORGE FAILURE' not in qa and 'INPUT_ERROR' not in qa and 'Exception' not in qa
assert 'SOLD 137,' in qa and 'PAY 137,' in qa
assert 'SUMMARY true true true' in Path('interrupt.log').read_text()
assert 'PASS complete native production' in Path('../forgeNative/final.log').read_text()
save('START-HERE.txt',r'''2009Scape Singleplayer    /    Workshop fixes V10.2
Windows update for Direct Trading V10.1    /    20 December 2026

INSTALL

1. Log out. Close the client, Singleplayer launcher and server console.
2. Extract the entire ZIP. Open WorkshopV10_2 and double-click Install.cmd.
   Keep the Files folder beside it. Use the account that runs the game.
3. Wait for "Installed and verified Workshop V10.2." Launch normally.

The installer looks beside the extracted folder and in
%USERPROFILE%\2009scape\singleplayer. To select an installation yourself,
drag the singleplayer folder onto Install.cmd. For a different build,
missing files or a locked server, setup stops. It does not download
anything or edit player profiles, configuration or the market database.

Verify.cmd checks the selected server and update files. The included
Java runtime may show a deprecation warning for jjs. Wait for the final
status line. If the server is open, log out and close it before retrying.

QUICK CHECK

South of Varrock East Bank, watch the arrow smith enter the north door
and face the anvil inside. Work depends on the normal supply and demand
cycle. The workshop can be quiet between jobs.

At Edgeville, the smelter and cannonball worker use the west side of the
furnace. They take turns. Existing player diary requirements still apply.
You do not need to type commands.

ROLL BACK

Close the game and its server. Run Uninstall.cmd from this same folder.
It restores the backed-up V10.1 server. It keeps later character progress
and market activity. It does not reverse items or XP already earned.

Keep game\Workshop-backup\V10.2\server-v10.1.jar in place. This is a
server backup only. The installer does not make copies of your saves.
If you later remove V10.1 as well, undo V10.2 first.

See Release-notes.txt for details. Review contains the station list,
map survey, interaction results and verification notes.''')
save('Release-notes.txt',r'''Workshop fixes V10.2    /    20 December 2026

VARROCK AND EDGEVILLE

The old route generator picked a reachable tile near a workshop. It
could select the far side of the wall. Workers then counted arrival as
permission to make items and earn XP. The pathfinder can return a partial
route even when the last point is short of the requested destination.

The arrow smith now walks to (3248, 3405, 0) and faces the anvil at
(3248, 3404, 0). The old work tile was (3248, 3401, 0). At Edgeville the
two furnace jobs now take turns on (3107, 3500, 0) instead of working
at (3110, 3500, 0). The furnace is at (3108, 3500, 0).

Workers use the workshop doors entering and leaving. They check the
station, floor, side, wall and final walking tile. Moving away stops
the animation and interrupts work. The bot keeps its paid materials
and must return to the station before it can complete the batch.

OTHER BOT FIXES

The native Varrock smith checks access before using an anvil and has
the Smithing level needed for steel arrowheads. One steel bar makes
15 arrowheads. The old code returned the bar as the product.
The Falador cannonball bot walks to the furnace opening and checks
its position before smelting bars or producing cannonballs.

PLAYER INTERACTIONS

- At Seers' Village (2714, 3495, 0), a wall decoration obscured an anvil
  in the server lookup. Using a bar on the anvil now selects it.
- The furnace at (3115, 9323, 1) shares its tile with a puzzle pillar.
  Direct Smelt and ore use now resolve the furnace when selected.
  Its availability still depends on the character's current puzzle state.
  Neither fix deletes scenery, moves the pillar or changes the map.
- Rellekka's furnace and three anvils now check The Fremennik Trials
  consistently. Before completion, the area blocks these interactions.
  After completion, both the Smelt option and item use work. Previously
  direct smelting always failed and using ore or a bar skipped the gate.

SCOPE

This update repairs existing worker routes. It does not assign permanent
workers to every workshop. Ordinary player restrictions still apply.
Special, quest and decorative objects retain their own behavior.
Review\Verification.txt lists what was tested and what remains uncertain.''')
save('Review/Verification.txt',r'''Workshop V10.2    /    Windows checks    /    20 December 2026

The tests used isolated copies of the installed V10.1 server with its
bundled Java 11, map cache, settings and a snapshot of the local exchange.
Test actors were disposable. The local world target was 500. No live
character profile or account data was used to play the scenarios.

WORKERS

The original build showed animation 898 at (3248, 3401, 0) and 899 at
(3110, 3500, 0). The combined server completed three round trips with
both doors initially closed. The arrow smith returned 45 arrowheads, the
smelter returned 8 steel bars and the cannonball worker returned 24
cannonballs. No active work animation was observed off the assigned tile.

An interruption test moved the arrow smith back outside and closed the
doors. The bot retained its load of 45 pending arrowheads and stayed at
3,108 XP while interrupted. After returning inside it finished once,
advanced to 3,144 XP and went back to the bank. Both furnace jobs also
finished after their doors were closed.

The native bot tests checked 19 locations and five production runs.
Two smiths made 405 arrowheads apiece from 27 bars each. Three Falador
bots finished with 36 cannonballs each. Tests covered starting on the
wrong side, near the opening and at a bank.

PLAYER ACTIONS

Player-interactions.csv lists 103 packet tests at 78 locations. Each
of the 94 eligible cases opened its expected interface and nine locked
cases stayed blocked. The tests varied Doric's Quest, The Fremennik
Trials and the easy Varrock diary. At the layered furnace, additional
active and inactive tests checked direct Smelt and copper ore use.
A purchase and sale using the ordinary bot trade menus also succeeded.

Station-locations.csv and Station-approaches.csv describe the original
V10.1 map, including the scenery that hid two stations. V10.2 selects the
intended object for the interaction and leaves the original scenery in
place. The map survey and local edge checks are separate from the packet
tests. See Map-audit.txt for the coverage and the map data gaps.

INSTALLER

20 Windows checks covered installation, verification, repeated install,
locked files, damaged or unrelated inputs, backup integrity and exact
rollback with newer save and market fixtures retained. All six changed
class entries were checked. All other archive entries matched the base.

LIMITS

The tests used server inputs and simulated movement. They did not operate
the graphical client. Opening an interface does not test every recipe,
item, unlock sequence or full journey from every bank. State-specific
tests set the required state directly. Objects generated inside live
instances are outside the base-map inventory. No generic handler was
found for Look at furnace 2966 or Stoke at 28433/28434. These may use
special content and their full sequences remain unverified. The broken
furnace at (2168, 5403, 0) has no walkable side and was left unchanged.''')
save('Review/Build.txt','Workshop V10.2    /    SHA-256\n\nV10.1 input\n'+meta['base']+'\n\nTested V10.2 output\n'+installed+'\n\n'+'\n\n'.join(r['path']+'\nBefore  '+r['original']+'\nAfter   '+r['patched'] for r in meta['files']))
allow=['START-HERE.txt','Install.cmd','Verify.cmd','Uninstall.cmd','Release-notes.txt','Files/Apply.js']+['Files/'+r['file'] for r in meta['files']]+['Review/'+s for s in ['Build.txt','Verification.txt','Station-locations.csv','Station-approaches.csv','Map-coverage.csv','Map-audit.txt','Player-interactions.csv']]
assert set(allow)=={p.relative_to(dist).as_posix() for p in dist.rglob('*') if p.is_file()}
release=Path('2009Scape-Workshop-Fixes-V10.2.zip')
with zipfile.ZipFile(release,'w') as z:
 for n in allow:
  f=dist/n;data=f.read_bytes()
  if '.bin' not in n:assert b'USERNAME' not in data and b'new-chat-5' not in data and b'C:\\Users\\' not in data,n
  if n.endswith('.cmd'):assert sha((dist/'Files/Apply.js').read_bytes()).encode() in data
  z.writestr(zipfile.ZipInfo(f.as_posix(),(2026,12,20,13,0,0)),data,zipfile.ZIP_DEFLATED,compresslevel=9)
with zipfile.ZipFile(release) as z:
 assert z.testzip() is None and all(z.read(k)==Path(k).read_bytes() for k in z.namelist())
print('Verified',release,len(allow),release.stat().st_size,sha(release.read_bytes()))

