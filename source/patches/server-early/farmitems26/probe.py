import json, re,zipfile
from pathlib import Path
z=zipfile.ZipFile(Path.home()/'2009scape/singleplayer/game/server.jar')
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/game/')):continue
 b=z.read(n)
 if re.search('ExplorersRing|EnchantedJewellery|ToolLeprechaun|Amulet|FarmingPatch',n,re.I):Path(n.split('/')[-1]).write_bytes(b)
 if re.search(rb'amulet[_ ]of[_ ](nature|farm)|cabbage-port|farming[_ ]cape|supercompost|farming[_ ]patch',b,re.I) and re.search(rb'teleport|amulet[_ ]of|cabbage-port',b,re.I):print(n)
d=json.loads(Path('../econ/assets17item.json').read_text(encoding='utf-8-sig'))
for k,v in d.items():
 if re.search('amulet of (farm|nature)|far(m|mer)\w* (cape|ring|amulet|necklace|hat|tele)|nature amulet|explorer.s ring|skills necklace|cabbage-port',v[0]+' '+str(v[3]),re.I) or re.search('allotment|farming patch|herb patch|bind.*patch',str(v[4]),re.I):print(k,v[0],v[3],v[4])
