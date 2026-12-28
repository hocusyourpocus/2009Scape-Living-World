from delta import *
import re,html,shutil
from guides import docs
meta=json.loads(Path('release-meta.json').read_text())
root=Path(meta['folder'])
def put(p,data):
 dest=root/p;dest.parent.mkdir(parents=True,exist_ok=True)
 dest.write_bytes(data)
def copy(p,src):put(p,Path(src).read_bytes())
lines(root/'START-HERE.txt',r"""2009Scape Singleplayer for Windows
Living World   /   Patch 01   /   V10.3
20 December 2026

ONE ZIP FOR EACH PC

1. Have a compatible copy of 2009Scape Singleplayer on the computer.
   A fresh copy can be patched before you create a character.
2. Close the game, launcher and local server. Extract the entire ZIP.
3. Open LivingWorld-Patch-01. Double-click Install.cmd.
   Wait for "Installed and verified Living World V10.3." Then start
   Singleplayer normally. No older patches or in-game commands needed.

The same ZIP works with the original supported Windows release, the
V8 All-in-One, V9, V10, V10.1 and V10.2. It recognizes V10.3 as current.
This package supplies changes only. You need the original game on each PC.
It works offline with Windows PowerShell 5.1. No separate tools or
administrator access are required for a writable game folder.

CHOOSING THE GAME

The installer looks first beside the extracted patch, then checks
%USERPROFILE%\2009scape\singleplayer for the current Windows user.
If neither is found, select the singleplayer folder containing launch.bat.

With more than one game copy, drag the exact singleplayer folder onto
Install.cmd. The same works for Verify.cmd and Uninstall.cmd.
Use a local writable folder. Leave the Files subfolder in place.

CHECK OR RESTORE

Verify.cmd reports the recognized version without changing the game.
"Already installed" means that PC has the exact V10.3 server.
An unknown build is left alone. Keep its SHA-256 message so the build
can be identified. Do not substitute a server from another computer.

Uninstall.cmd restores the exact server this patch replaced on that PC.
Close the game and server first. If V8 was installed, rollback returns
to V8. On a fresh copy it returns to the original server. If a different
installer already put V10.3 on the PC, use that installer for rollback.

Keep game\LivingWorld-Patches\V10.3 on each computer. Each installation
has its own dated server backup. Saves, market activity and game settings
stay on that PC. Installing and rolling back leave them in place.
If you want to rewind gameplay as well, keep a separate full backup.
Finish active events and trades before rolling back.

NEXT MILESTONE

Keep this ZIP as your V10.3 checkpoint. To bring another computer up to
date, copy just this ZIP. Do not copy a played game folder or its backups.
For later patches check the supported versions, then run Install.cmd once
on each computer. Verify.cmd checks which release that PC is running.

See CHANGES.txt for highlights and limitations. Offline guides are in
Guides. Review lists the exact build fingerprints and changed entries.""")
lines(root/'CHANGES.txt',"""Living World Patch 01   /   V10.3
Changes since the V8 All-in-One

What's in the patch

V9    Random events and emotes

* Added 20 events that can occur during play and two optional challenges.
  Existing event and activity restrictions still apply.
* Added ::allemotes and ::unlockemotes for accounts with the required
  permissions. Both unlock the 45 emotes available in this build.
  The skillcape animation still requires the appropriate cape.

V10 and V10.1    Trading and economy

* Use Trade with on an eligible bot to buy or sell supplies without
  typing a command. Prices, cash, inventory space and stock all matter.
* Corrected price rounding, outdated dialogue clicks, market calculations
  and interrupted trades. Improved several minigame store and event checks.
* A new world needs time to build stock. Some bots are busy or unable
  to trade. Try again when you and the trader are idle and nearby.

V10.2    Smithing and smelting

* Corrected workshop paths in Varrock and Edgeville, including doors,
  station access, facing, interrupted tasks and use of shared workspaces.

V10.3    Shopkeepers, bot travel and Varrock clothing

* Corrected the Varrock sword shopkeeper's outdoor starting point and a
  misplaced Karamja assistant. Assigned 181 indoor seller routes.
* Checked ordinary bot movement against walls, closed doors and diagonal
  corners. Improved stairs, minigame obstacles and restricted spawns.
* Trade with Thessalia in Varrock square. Her original clothing remains.
  Classic rares cost 100,000 coins each. Seasonal items cost 10,000 each.
  See Guides\\Thessalia.txt for the full 46-item list.

ON A FRESH INSTALL

The result includes the earlier V8 features, including Castle Wars,
Living World bots, hybrid trading, Wilderness and minigame work, house
and quest journal fixes. Some quests are still marked Coming soon.
Verify.cmd checks the release. The patch preserves local preferences.
The tested values in game\\worldprops\\default.conf are

  enable_bots = true
  autostock_ge = false
  bots_influence_ge_price = false
  wild_pvp_enabled = true

Cheats are optional for normal play. Administrative commands require
the relevant permissions. Allow a few minutes for the world to populate.

LIMITS

* This is a cumulative package of the tested V10.3 gameplay. The earlier
  map and activity limits remain, including the isolated eastern garden
  tree. Dynamic and quest-only merchants are outside the static route list.
* The original game, client cache, accounts, settings and economy database
  are not included. Each machine maintains its own offline world.
* Historical guides include results for individual releases. Always use
  START-HERE.txt and the three command files in this folder for setup.""")
# Carry forward only the offline player guides and supporting files they reference.
for src in docs:
 prefix='Guides/Events/' if src.name=='Encounters.html' else 'Guides/All-in-One/'
 t=src.read_text(encoding='utf-8-sig')
 t=t.replace('href="README.txt"','href="../../START-HERE.txt"')
 for word in re.findall(r'href="([^"#]+)',t):
  if word.startswith('..') or word.endswith('.html'):continue
  assert word.startswith('Review/') or word=='Release-notes.txt',word
  copy(prefix+word,src.parent/word)
 put(prefix+src.name,t.encode('utf-8'))
copy('Guides/Thessalia.txt','../streets21/WorkshopV10_3/Thessalia.txt')
copy('Review/Shop-routes.csv','../streets21/WorkshopV10_3/Review/Shop-routes.csv')
copy('Review/V10.3-gameplay-tests.txt','../streets21/WorkshopV10_3/Review/Test-results.txt')
copy('Review/V10.2-workshops.txt','../forge20/WorkshopV10_2/Release-notes.txt')
copy('Review/V10.1-trading.txt','../trade19/TradeV10_1/Release-notes.txt')
lines(root/'Guides/INDEX.txt',r"""Living World offline player guides

All-in-One\Play.html           Activities, quest finder and shortcuts
All-in-One\Construction.html   Rooms, furniture, servants and house games
Events\Encounters.html         Random events, emotes and rewards
Thessalia.txt                  Clothing shop prices and item IDs

Each guide describes the version in which the features were introduced.
See CHANGES.txt in the main folder for later improvements.""")
text=['Living World Patch 01   /   Supported Windows game servers','SHA-256 of game\\server.jar','']
for n,code in meta['sources'].items():
 text.extend([n+'   /   '+str(meta['changes'][n])+' changed or added entries',code,''])
text.extend(['Result on every supported input   /   '+meta['current'],meta['hash'],'','Verify.cmd checks the exact server contents automatically.'])
lines(root/'Review/Versions.txt','\n'.join(text))
for f in root.rglob('*'):
 if not f.is_file():continue
 if f.suffix=='.html':
  t=f.read_text(encoding='utf-8')
  for n in re.findall(r'(?:href|src)="([^"#]+)',t):
   q=(f.parent/html.unescape(n)).resolve()
   assert q.is_relative_to(root.resolve()) and q.is_file(),(f,n)
 if f.suffix!='.gz':
  data=f.read_bytes().lower()
  assert all(b not in data for b in [b'USERNAME',b'\\users\\',b'new-chat-5',b'c:/users/']),f
print('Guide links checked')
