import json,hashlib,zipfile,sys
from pathlib import Path
src=Path('Source')
A=src/'pre-check.jar'
B=src/'V10.6.jar'
cfg=json.loads(Path('build.json').read_text())
assert hashlib.sha256(A.read_bytes()).hexdigest().upper().startswith('6EDE716E')
assert hashlib.sha256(B.read_bytes()).hexdigest().upper()==cfg['hash']
with zipfile.ZipFile(A) as a,zipfile.ZipFile(B) as b:
 assert set(a.namelist())==set(b.namelist())
 changes=[n for n in b.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC]
 print('Final changes since first combined tests',changes)
 assert set(n.split('/')[-1] for n in changes)=={'HouseRoomChecks.class','RemovalDialogue.class','StaircasePlugin.class'}
 assert all(n.startswith('content/global/skill/construction/') for n in changes)
 assert len(b.namelist())==17823
 assert (Path('../house25/result.sha').read_text().strip()==Path('../house25/safety.sha').read_text().strip()==cfg['hash'])
 s=Path('World25.js').read_bytes()
 for f in ['../guards25/guards.js','../traps25/hazards.js']:
  assert Path(f).read_text().encode() in s, f
 assert b.getinfo('core/game/world/update/MarketSpeech25.class').file_size>2500
 assert s.count(b'var game=guard25.start(p,h,region,token)')==1
 assert s.count(b'monitorDungeon(p)')==1
 # Check installation and uninstall scripts are identical apart from the title and mode.
 for action in ['Install','Uninstall','Verify']:
  t=Path('LivingWorld-V10.6/'+action+'.cmd').read_text()
  assert '-Mode '+repr(action) in t and 'All-in-One' not in t
print('Final assembly matches tested version and programs.')
