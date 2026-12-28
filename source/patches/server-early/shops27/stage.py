from pathlib import Path
import runpy
from zipfile import ZipFile
import patch
root=Path('../zip26/Source/V10.7.jar')
with ZipFile(root) as z:
 entries={patch.SHOP+'.class':z.read(patch.SHOP+'.class')}
patch.patch(entries)
runpy.run_path('../pouch27/patch.py')['patch'](entries)
for name,data in entries.items():
 f=Path('Lab/extra')/name
 f.parent.mkdir(exist_ok=True,parents=True)
 f.write_bytes(data)

