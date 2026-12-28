import zipfile, io, runpy
from pathlib import Path
import patch
src=Path('../zip27/Source/V10.8.jar').read_bytes()
with zipfile.ZipFile(io.BytesIO(src)) as f:
 e={n:f.read(n) for n in f.namelist()}
name=patch.SHOP+'.class'
if e[name]==Path('Shop.class').read_bytes():patch.patch(e)
else:
 check={name:Path('Shop.class').read_bytes()};patch.patch(check)
 assert check[name]==e[name]
result=runpy.run_path('../zip27/assemble.py')['rebuild'](src,e,{name})
Path('staged.jar').write_bytes(result)

