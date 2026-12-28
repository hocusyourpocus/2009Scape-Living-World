from pathlib import Path
import hashlib,zipfile,json,sqlite3
base=Path('TradeV10_1')
def file(n,text):
 (base/n).write_bytes((text.strip().replace('\r\n','\n')+'\n').replace('\n','\r\n').encode('ascii'))
(base/'Review').mkdir(exist_ok=True)
s=Path('TradeV10/START-HERE.txt').read_text()
s=s.split('TEST SCOPE')[0].replace('V10    /','V10.1  /').replace('Open TradeV10 and','Open TradeV10_1 and').replace('verified V10.', 'verified V10.1.').replace('   the exact V9 server. Earlier releases must be updated to V9 first.',"""   the exact V9 server. You can install V10.1 directly over Encounters V9.
   Skip the original V10 ZIP. If you installed that build, restore V9 with
   its matching uninstaller before applying this version.""")
s=s.replace('TEST SCOPE','').replace('Try an iron miner near the Varrock east bank with coins and a piece','Try an iron miner near the Varrock east bank with coins and a piece')
file('START-HERE.txt',s+'''
TROUBLESHOOTING

* Close the server console as well as the client before using Install or
  Uninstall. If the installer detects an open game file it stops safely.
* A brand new world can take a few minutes to build stock. A trader can
  also be busy, away from the counter, in an activity or out of cash.
  Try again when the character is idle. If you have the right item, you
  can sell to a trader with space and funds even when their stock is zero.
* A cancelled offer or a closed window never requires a text command.
  Select Trade with again and check the price before confirming.
* Review\\Windows-tests.txt explains the checks and limits of this build.
''')
s=Path('TradeV10/Release-notes.txt').read_text().split('LIMITS')[0]
s=s.split('TRADE WITH\n',1)[1]
file('Release-notes.txt','''2009Scape Singleplayer   /   Direct trading V10.1   /   20 December 2026

CHANGES SINCE V10

* All three Windows launchers use the built-in .NET SHA-256 calculation.
  They can validate Setup.jar when Get-FileHash is unavailable.
* A delayed payment for a closed or replaced dialogue is ignored before
  the server processes the click. The check uses the exact trade window.
* Fixed one-coin overcharges on raw lobster, raw shark, vial of water,
  oak logs, yew logs and grimy guam at their reference prices. The bot
  menu and the optional shortcuts now use consistent prices and range.
* The server checks active local encounters and pending event returns
  before a player can start or complete a supply trade.

INCLUDED FROM V10

'''+s+'''
LIMITS

V10.1 is a patch for Encounters V9. Only eligible bots offer supplies.
The update does not add arbitrary gifts or free-form haggling with bots.
If you or the trader move, select Trade with again. Some random events
will wait until a dialogue is finished.

The server saves the exchange and the character separately. Keep the
backups. A power failure between the two saves was not simulated.
The client supplies no unique identifier for a click. Identical clicks
sent again while a new matching order is open cannot always be told
apart. The server checks the open window, timing and order details.

See Review\\Windows-tests.txt for the scope of the tests.
''')
c=json.loads(Path('compare.json').read_text())
assert len(c['changed'])==2
with zipfile.ZipFile(base/'Files/Setup.jar') as f:
 assert f.read('Packet.bin')==Path('Packet19.class').read_bytes()
 assert f.read('World.js')==Path('adjusted19.js').read_bytes()
 lines=['Direct trading V10.1    /    SHA-256','', 'Supported Encounters V9 server.jar', Path('source-fingerprints.txt').read_text().splitlines()[0].lower(),'','Files/Setup.jar',hashlib.sha256((base/'Files/Setup.jar').read_bytes()).hexdigest(),'','World.js inside Setup.jar',hashlib.sha256(f.read('World.js')).hexdigest(),'','Only two of the 16,825 file entries changed.']
 for n,hashes in c['changed'].items():
  assert hashlib.sha256(f.read('Packet.bin' if 'Packet' in n else 'Update.bin')).hexdigest()==hashes[1]
  lines.extend(['',n,'V9     '+hashes[0],'V10.1  '+hashes[1]])
file('Review/Build.txt','\n'.join(lines))
print('Documentation and binary checks complete')
