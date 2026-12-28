import zipfile,re,pathlib
z=zipfile.ZipFile('Lab/game/server.jar')
keys=['FELDIP_TO_KARAMJA','KARAMJA_TO_FELDIP','PORT_SARIM_TO_CRANDOR','CRANDOR_TO_PORT_SARIM','CATHERBY','CRANDOR','MysteriousRuin','RiftPortal','RCGuildPortal','runecrafting guild','FairyRingInterface','FAIRY_HOME','ShipCharter$Destination']
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/')):continue
 b=z.read(n)
 m=[p for p in keys if p.encode() in b]
 if m:
  print(n.split('/')[-1][:-6],','.join(m))
  pathlib.Path('scn/'+n.split('/')[-1]).write_bytes(b)

