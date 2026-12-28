from pathlib import Path
import zipfile,re
exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
z=zipfile.ZipFile('Lab/game/server.jar')
if __name__=='__main__':
 for k in z.namelist():
  if 'TeleportCommand' in k or 'command/sets/Local' in k:
   b=z.read(k)
   print(k)
   print(', '.join(t.decode('utf8',errors='ignore')[:80] for i,t,a,d in pool(b) if len(t)<100 and b'/' not in t and b'$' not in t and b'(' not in t and b'\x01' not in t))

