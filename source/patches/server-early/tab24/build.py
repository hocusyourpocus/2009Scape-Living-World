import sys,zipfile,shutil
from pathlib import Path
import patch
sys.path.insert(0,'../routes24')
from transform import transform
exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
j=Path('Lab/game/server.jar')
backup=Path('base.jar')
if not backup.exists():shutil.copyfile(j,backup)
with zipfile.ZipFile(backup) as z, zipfile.ZipFile(j,'w',compression=zipfile.ZIP_STORED) as o:
 changes={cl+'.class':z.read(cl+'.class') for cl in patch.SHA}
 patch.patch(changes)
 for name in z.namelist():
  if name in changes:d=changes[name]
  else:d=z.read(name)
  if name.endswith('/LocalEconomy.class'):
   ps=chunks(d);s=transform(b''.join(p[1] for p in ps).decode())
   w=(len(s)+len(ps)-1)//len(ps)
   d=repl(d,ps,[s[j*w:(j+1)*w].encode() for j in range(len(ps))])
  o.writestr(name,d)
print('built')
