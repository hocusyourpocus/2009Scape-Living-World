from delta import *
m=json.loads(Path('release-meta.json').read_text())
root=Path(m['folder'])
arc=Path('2009Scape-Lumbridge-Farm-V10.4.zip')
def logfile(p):
 raw=Path(p+'.log').read_bytes()
 return raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8-sig').splitlines()
for test in ['probe','walk','cases','restart']:
 log=logfile(test)
 assert 'END_OK' in log and not any(x for x in log if any(k in x for k in ['ERROR','Exception','[Hybrid GE] worker 32','TypeError','ReferenceError']))
probe=[x.split() for x in logfile('probe') if x.startswith('STEP23')]
assert int(probe[-1][6])-int(probe[0][6])==3 and int(probe[-1][7])-int(probe[0][7])==94
assert any('[3239, 3294, 0] 827 0 0 0' in x for x in logfile('probe')) and any('[3243, 3271, 0]' in x for x in logfile('probe'))
assert all(x[-1]=='0' and x[-2]=='0' for x in probe if x[-1]!='-')
res=next(x for x in logfile('walk') if x.startswith('RESULT ')).split()
assert res[1:4]==['3','94','1128'] and len(json.loads(res[4]))==7 and res[5]=='63'
for check in ['NO_FLOCK_OK','INTERRUPTION_OK','HELD_CARGO_OK','RECOVERY_OK']:
 assert any(x.startswith(check) for x in logfile('cases'))
assert any(x.startswith('RECOVERY_OK 100 162 5935 71016') for x in logfile('restart'))
assert logfile('installchecks')[-1]=='INSTALLER_OK' and 'OTHER_BUILD_UNCHANGED' in logfile('other')
assert digest('Trial/game/server.jar')==digest('Checks/game/server.jar')==m['hash']
assert digest('Lab/game/server.jar')==m['sources']['V10.3']
assert digest(root/'Files/Update.gz')==m['payload']
for command in ['Install','Verify','Uninstall']:
 assert digest(root/'Files/Setup.ps1') in (root/(command+'.cmd')).read_text()
lines(root/'Readme.txt',(root/'Readme.txt').read_text())
lines(root/'Review/Test-results.txt',"""Living World V10.4   |   Lumbridge Farm Fix
20 December 2026

Tests used separate Windows Singleplayer folders. All game activity
below took place on local server copies using a server test harness.
The graphical client and the exact on-screen pose were not tested.

Reproduction on V10.3
The saved poultry keeper had the matching coif, studded body and
studded chaps, with empty hands. Its path ran between (3243, 3271)
and (3239, 3294). Work on the road used animation 827. Three trips
delivered 94 feathers. No bones or Prayer XP were observed.

V10.4 with moving chickens
Starting from the same market snapshot, the keeper completed three
trips and delivered 94 feathers. The test advanced the farm's 15
chickens as well as the bots. It recorded seven different positions
in the work phase. All 63 samples with the worker present were inside
the farm area, with no 827 animation, bones, or Prayer XP change.
The amounts reflect this market snapshot. They are not a fixed yield.

Controlled interruptions on V10.4
- Started with an old work phase and no active chickens. No credit.
- Removed the flock after the bot began tending it. No credit.
- Restored the flock and disabled the coop during a delivery.
  The worker held 45 feathers and delivered them once on recovery.
- Restarted from a staged return trip with 17 feathers. The worker
  retained all 17 while waiting and delivered once without extra XP.

Installation checks
The installer changed one program entry out of 17,822. Verification,
repeat installation, rollback and reinstallation passed. The previous
server was restored byte for byte. The market database, configuration
and test save marker stayed unchanged across these installer actions.
An unsupported build was rejected without changing its server.

Server SHA-256 values
V10.3  """+m['sources']['V10.3']+'\nV10.4  '+m['hash'])
files=sorted(p for p in root.rglob('*') if p.is_file())
assert {str(p.relative_to(root).as_posix()) for p in files}=={'Install.cmd','Verify.cmd','Uninstall.cmd','Files/Setup.ps1','Files/Update.gz','Readme.txt','Review/Server-changes.csv','Review/Test-results.txt'}
with zipfile.ZipFile(arc,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as out:
 for p in files:out.write(p,p.as_posix())
with zipfile.ZipFile(arc) as z:
 assert z.testzip() is None and len(z.infolist())==8
 for p in files:assert z.read(p.as_posix())==p.read_bytes()
 print('Verified',len(files),'files',arc.stat().st_size,'bytes',digest(arc))
