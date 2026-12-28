from delta import *
m=json.loads(Path('release-meta.json').read_text())
root=Path(m['folder'])
arc=Path('2009Scape-Patch-01-V10.3.zip')
checks=Path('checks.log').read_text().splitlines()
assert checks[-1]=='FINISHED 87' and len([line for line in checks if line.startswith('PASS ')])==87
assert 'PASS ALL 9' in Path('../boot22/Ref.log').read_text(errors='ignore')
assert sha((root/'Files/Update.gz').read_bytes())==m['payload']
for command in ['Install','Verify','Uninstall']:
 assert digest(root/'Files/Setup.ps1') in (root/(command+'.cmd')).read_text()
lines(root/'Review/Patch-01-tests.txt',"""Living World Patch 01   /   Windows installer checks
20 December 2026

All six supported starting versions produced the same V10.3 server.
The check used the original files from each release and compared the
installed server against the previously tested V10.3 SHA-256. No older
installer needs to be run. None of these tests changed the live game.

The Windows tests below used separate copies. Account and market
preservation checks used test data, including changes after installation.
A separate 300-tick server simulation started with no player or exchange
files and with Cheats disabled. It created its own database and passed
nine startup checks. The reference run reached 500 bots. The tests do
not cover the graphical client or every Windows configuration.

"""+'\n'.join(checks))
files=sorted(p for p in root.rglob('*') if p.is_file())
assert len(files)==50
assert {p.name for p in files if p.suffix in {'.cmd','.ps1','.gz'}}=={'Install.cmd','Verify.cmd','Uninstall.cmd','Setup.ps1','Update.gz'}
assert all(p.suffix in {'.html','.csv','.txt','.cmd','.ps1','.gz'} and not p.is_symlink() for p in files)
with zipfile.ZipFile(arc,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as out:
 for p in files:out.write(p,p.as_posix())
with zipfile.ZipFile(arc) as z:
 assert z.testzip() is None
 for p in files:assert z.read(p.as_posix())==p.read_bytes()
 print('Verified',len(files),'files',arc.stat().st_size,'bytes',digest(arc))
