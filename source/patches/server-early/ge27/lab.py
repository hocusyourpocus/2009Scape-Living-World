import zipfile,sys,runpy,shutil
from pathlib import Path
from patch import patch
root=Path(__file__).resolve().parent
src=root.parent/'zip26/Source/V10.7.jar' if len(sys.argv)==1 else Path(sys.argv[1])
target=root/'Lab/game/server.jar'
assert target.parent.resolve()==root/'Lab/game' and target.resolve()!=src.resolve()
with zipfile.ZipFile(src) as z: entries={k:z.read(k) for k in z.namelist()}
if 'core/game/system/MoneyPouch.class' not in entries:runpy.run_path(str(root.parent/'pouch27/patch.py'))['patch'](entries)
if b'claim27' not in entries['content/global/handlers/iface/ge/StockMarket$Companion.class']:patch(entries)
with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=1) as z:
    for k,v in entries.items(): z.writestr(k,v)
print('Prepared',target)

