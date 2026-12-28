from pathlib import Path
import zipfile,runpy
from patch import patch,cls
j=Path('../zip27/Source/V10.8.jar')
entry=cls+'.class'
with zipfile.ZipFile(j) as inp:
 data={n:inp.read(n) for n in inp.namelist()}
patch(data)
rebuild=runpy.run_path('../zip27/assemble.py')['rebuild']
out=Path('Lab/game/server.jar')
out.write_bytes(rebuild(j.read_bytes(),data,{entry}))
with zipfile.ZipFile(out) as inp:
 assert inp.read(entry)==data[entry]
 print('Verified Wilderness patch')
