from runpy import run_path
from zipfile import ZipFile, ZIP_DEFLATED
with ZipFile('Lab/game/server.jar') as src:
 entries={k:src.read(k) for k in src.namelist()}
for path in ['../options25/patch.py','navigation25.py']:
 run_path(path)['patch'](entries)
with ZipFile('Lab/game/mix.jar','w',ZIP_DEFLATED,compresslevel=1) as out:
 for k,v in entries.items():out.writestr(k,v)
