from pathlib import Path
import zipfile,re,sys
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for n in z.namelist():
 if n.endswith('.class') and re.search(sys.argv[1],n.rsplit('/',1)[-1],re.I):
  print(n);Path(n.rsplit('/',1)[-1]).write_bytes(z.read(n))
