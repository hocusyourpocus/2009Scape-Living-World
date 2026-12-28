from pathlib import Path
import csv,json,io,shutil,hashlib
pkg=Path('WorkshopV10_3')
review=pkg/'Review';review.mkdir(exist_ok=True)
old=Path('../forge20/WorkshopV10_2')
prev=review/'V10.2';prev.mkdir(exist_ok=True)
for f in ['Map-audit.txt','Map-coverage.csv','Player-interactions.csv','Station-approaches.csv','Station-locations.csv','Verification.txt']:
 shutil.copyfile(old/'Review'/f,prev/f)
shutil.copyfile(old/'Release-notes.txt',prev/'Workshop-notes.txt')
def txt(p,s):p.write_bytes(('\r\n'.join(s.strip().splitlines())+'\r\n').encode('ascii'))
txt(pkg/'Thessalia.txt',Path('../rares21/Thessalia.txt').read_text())
intro="""2009Scape Singleplayer   /   Living World V10.3   /   Windows
20 December 2026

Use this package on Direct Trading V10.1. It includes all V10.2 workshop
fixes. Skip the separate V10.2 installer. If you installed V10.2 already,
run its Uninstall.cmd first to restore V10.1. Keep the matching backup.
"""
guide=(old/'START-HERE.txt').read_text().split('INSTALL\n',1)[1].replace('V10_2','V10_3').replace('V10.2','V10.3')
guide=guide.replace('QUICK CHECK\n',"""QUICK CHECK

Walk into the Varrock sword shop. Try Trade on both sellers, then open
the door. Each seller should keep to a small area inside the room.

At the clothing store in Varrock square, right-click Thessalia and
choose Trade. Select Fine clothes, Classic rares or Seasonal rares.
See Thessalia.txt for every item, its equipment slot and the prices.
""")
guide=guide.split('See Release-notes.txt')[0]+"""See Release-notes.txt and Review for details and test results.
Review\\V10.2 contains the earlier workshop reports for reference."""
txt(pkg/'START-HERE.txt',intro+'\nINSTALL\n'+guide)
txt(pkg/'Release-notes.txt',"""Living World V10.3   /   20 December 2026

SHOPKEEPERS

The sword seller in Varrock spawned east of the shop at (3210, 3400).
His home is now (3208, 3401). He and his assistant use short indoor
routes even when the door is open. The Karamja general store assistant
starts beside the shelving instead of on it.

The server applies 181 routes to mapped indoor sellers at startup.
180 can move around their counters. Wydin has one safe tile. Another
27 indoor sellers were stationary already. Outdoor stalls and traveling
traders keep their jobs. Review\\Shop-routes.csv lists the changed
spawns and every patrol tile. Quest-only or dynamic spawns and three
alternate TzHaar placements without map data remain outside this check.

BOT TRAVEL

Ordinary steps, including both steps of a run, use live tile and corner
clipping. Existing zone checks still run. Failed routes no longer cause
a jump to the destination in the common activity and follower routines.
A closed route can make a bot wait, choose another target or retry.
Native doors, obstacles, minigame transfers, real teleports and respawns
are still possible. Bot travel through the script API also checks the
destination and native teleport restrictions.

Town residents no longer start in quest-locked Canifis, Shilo Village
or Lletya. The Fishing Guild needs a qualified fishing profile. Several
routes in banks and homes moved onto public tiles. Mira's Rimmington
stop moved out of the Crafting Guild. Corrected blocked starting tiles
at the Trawler, Duel Arena and two Wilderness beacons.

The Seers' Village spinner uses the actual door and ladder. Bots now
use local clue routes, Barrows mound approaches, the Warriors' Guild
entrance, maze gates, wheat, stiles and course obstacles. The eastern
Sorceress's Garden tree has no connected harvest tile in this map.
Bots choose a reachable garden when that happens. This update leaves
the player map unchanged.

THESSALIA

Trade or use her clothing dialogue to find 11 classic rares at 100,000
coins each and 35 seasonal items at 10,000 coins each. Her original
12-item inventory and makeover option remain available. These two
new pages do not buy items back. They do not change exchange prices,
item stats, tradeability or the prices at other shops.

The selection covers wearable holiday cosmetics and novelty props
supported by this client. It excludes consumables, display duplicates,
quest props and combat gear such as the stat-bearing Scythe. The
Easter ring does not equip in this client. See Thessalia.txt.

WORKSHOPS

Includes V10.2. The Varrock East Bank smith works inside the workshop
and the two Edgeville furnace jobs take turns. Workers check that the
station is accessible before taking credit. See Review\\V10.2.

COVERAGE

Tests used disposable local servers and simulated game actions. They
do not establish that every possible quest state, instanced map,
temporary terrain change or third-party script follows these rules.
The installer edits server.jar and writes a rollback copy. It does
not distribute or replace your saves, settings or exchange database.""")
with (review/'Shop-routes.csv').open('w',newline='',encoding='utf-8-sig') as f:
 out=csv.writer(f)
 out.writerow(['NPC ID','Name','Plane','Old X','Old Y','Home X','Home Y','Patrol tiles (X Y)'])
 for k,v in sorted(json.load(open('routes.json')).items(), key=lambda r:int(r[0].split(',')[0])):
  num,x,y,z=k.split(',')
  out.writerow([num,v['name'],z,x,y,*v['start'],' / '.join('%d %d'%tuple(p) for p in v['route'])])
manifest=json.load(open('manifest.json'))
h=hashlib.sha256(Path('Lab/game/server.jar').read_bytes()).hexdigest().upper()
txt(review/'Build.txt','Living World V10.3    /    SHA-256\n\nV10.1 input\n'+manifest['base']+'\n\nTested output\n'+h+'\n\n'+'\n\n'.join(e['path']+'\nBefore  '+e['original']+'\nAfter   '+e['patched'] for e in manifest['files']))

