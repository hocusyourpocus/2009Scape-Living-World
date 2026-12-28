from pathlib import Path
import zipfile,struct
exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
cls='core/game/system/command/sets/LocalEconomy.class'
from transform import transform
with zipfile.ZipFile('../house25/Source/V10.5.jar') as z:
 data=z.read(cls);parts=chunks(data);s=b''.join(p[1] for p in parts).decode()
 assert s.encode()==Path('../zip24/World24.js').read_bytes()
 s=transform(s); width=(len(s)+len(parts)-1)//len(parts);edits=[s[j*width:(j+1)*width].encode() for j in range(len(parts))];out=repl(data,parts,edits)
 with zipfile.ZipFile('Lab/game/server.jar','w',zipfile.ZIP_DEFLATED,compresslevel=1) as dst:
  for e in z.infolist(): dst.writestr(e.filename,out if e.filename==cls else z.read(e))

