import os,re,zipfile,json,collections
from pathlib import Path
d=Path('scn');d.mkdir(exist_ok=True)
z=zipfile.ZipFile('Lab/game/server.jar')
all={}
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/')):continue
 b=z.read(n)
 m=[p for p in ['setTeleportLocation','getTeleportManager','teleportTo','teleport','TeleportMethod','TeleportLocation','TeleportManager','teleportWith','teleportEntity','TeleportEvent','teleTo','telePlayer'] if p.encode() in b]
 topic=re.search('fairyring|spirittree|obelisk|wildernesslever|/travel/|portal|teleport|/transport/|/canoe|/chaostunnel|dorgesh|/abyss|/runecraft|wizardguild|/balloon|/magiccarpet',n,re.I)
 if not (topic or m):continue
 dp=d/(n.rsplit('/',1)[1])
 if dp.exists() and dp.read_bytes()!=b: dp=d/(n.replace('/','_'))
 dp.write_bytes(b)
 all[dp.stem]=[n[:-6],m]
Path('inv.json').write_text(json.dumps(all,indent=1))
print('total',len(all))
for n in all:
 if '$' in n:continue
 if any(p in all[n][0] for p in ['/magic/','item','/equipment/','/spell','/construction/','/quest/','/boss/','/bots/']):continue
 print(n,end=' ')
