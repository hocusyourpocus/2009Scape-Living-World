from pathlib import Path
import zipfile,re,struct,sys
jar=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for n in jar.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/')):continue
 b=jar.read(n)
 if b'\x11\x03\xe3' in b or re.search('/(Container|Inventory|Player|ContainerListener|Item|ContentAPIKt|DialoguePlugin)\.class',n):
  print(n[:-6])
  if 'dump' in sys.argv:Path(n.split('/')[-1]).write_bytes(b)
