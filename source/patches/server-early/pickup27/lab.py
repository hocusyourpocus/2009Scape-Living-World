from pathlib import Path
import runpy,zipfile,io,sys
import patch
root=Path(__file__).resolve().parent.parent
src=root/'zip26'/'Source'/'V10.7.jar'
with zipfile.ZipFile(src) as z:
 entries={n:z.read(n) for n in z.namelist()}
 patch.patch(entries)
 runpy.run_path(str(root/'pouch27'/'patch.py'))['patch'](entries)
 if '--core' in sys.argv:
  build=runpy.run_path(str(root/'zip27'/'assemble.py'))
  raw=(root/'zip26'/'World26.js').read_bytes().decode()
  marker='function menu9(p,title,labels,chooseAction){'
  change=(root/'pouch27'/'core.js').read_text()+'\n'+marker
  assert raw.count(marker)==1
  k=build['TARGET'];entries[k]=build['update_script'](entries[k],raw.replace(marker,change).encode())
 with zipfile.ZipFile('Lab/game/server.jar','w',compression=zipfile.ZIP_DEFLATED,compresslevel=1) as out:
  for name,raw in entries.items():out.writestr(name,raw)
Path('econ/verify.js').write_text('var classes='+str([n.replace('/','.') for n in patch.SHA])+'; for each(var n in classes)print(n,java.lang.Class.forName(n,false,java.lang.Thread.currentThread().getContextClassLoader()).getDeclaredMethods().length);')
