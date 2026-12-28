import re,struct,json,zipfile,runpy
from pathlib import Path
z=zipfile.ZipFile(Path.home()/'2009scape/singleplayer/game/server.jar')
ids=[6040,6041,12606]+list(range(12608,12624))
d=json.loads(Path('../econ/assets17item.json').read_text(encoding='utf-8-sig'))
for k in ids:print(k,d.get(str(k)))
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/','shared/')):continue
 b=z.read(n);matches=[i for i in ids if b'\x11'+struct.pack('>H',i) in b]
 if 6040 in matches or len(matches)>1 or 12622 in matches or re.search(rb'Nature[_ ]Amulet|amulet[_ ]of[_ ](nature|farm)|contact-farmer',b,re.I):
  print(n,matches,re.findall(rb'\w*amulet[_ ]of[_ ](?:nature|farm)\w*|contact-farmer',b,re.I)[:10])
  Path(n.split('/')[-1]).write_bytes(b)
