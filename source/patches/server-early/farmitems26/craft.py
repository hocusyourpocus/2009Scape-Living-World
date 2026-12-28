import re,struct,json,zipfile,runpy
from pathlib import Path
z=zipfile.ZipFile(Path.home()/'2009scape/singleplayer/game/server.jar')
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/','shared/')):continue
 b=z.read(n)
 for i in [6040,6041]:
  if b'\x11'+struct.pack('>H',i) in b or b'\x03'+struct.pack('>I',i) in b or str(i).encode() in b:
   print(i,n)
 if re.search('Enchant|Stringing|Jewellery|EquipmentPlugin|EquipmentHandler|EquipmentListener|Worn|WearItem|ItemAction|ItemOption',n,re.I):
  Path(n.split('/')[-1]).write_bytes(b)
  if '$' not in n:print(n)
