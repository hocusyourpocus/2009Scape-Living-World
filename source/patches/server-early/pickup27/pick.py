import re,zipfile,sys
from pathlib import Path
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for name in z.namelist():
 if name.endswith('.class') and re.search(sys.argv[1],name,re.I):
  print(name[:-6])
  Path(name.rsplit('/',1)[-1]).write_bytes(z.read(name))
