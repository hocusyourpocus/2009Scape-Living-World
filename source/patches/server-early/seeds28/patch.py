"""Include the placed Wilderness flower object when the native listener table is built."""
import hashlib,runpy
from pathlib import Path
base=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))
Mod,u,i4=base['Mod'],base['u'],base['i4']
cls='content/global/skill/farming/FarmingPatch'
def patch(entries):
    key=cls+'.class'
    source=entries[key]
    assert hashlib.sha256(source).hexdigest()=='17a47fe37f33b33032806678b39220d576675833311faa94d763c4d23e0a4a00'
    c=Mod(source)
    off,_,init=c.codes['<clinit>']
    assert init[1411:1428].hex()=='b2015a1170f7b801cab601f257b2015ab6'
    # Before the iterator builds nodeMap, add 37988 alongside 7853. Keep the
    # original list and all zone, level, patch type and item validation intact.
    desc='()Ljava/util/ArrayList;'
    name='withWildernessFlowers28'
    c.method(name,desc,[init[1424:1427],'5913',c.add(b'\x03'+i4(37988)),init[1417:1424],'b0'],10,0)
    off+=14+1424
    c.mods.append((off,off+3,b'\xb8'+u(c.call(cls,name,desc))))
    entries[key]=c.emit()

