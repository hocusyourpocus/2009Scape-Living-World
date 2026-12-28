import zipfile,pathlib,re,json
z=zipfile.ZipFile('Lab/game/server.jar')
interesting={}
route=[]
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/game/')):continue
 b=z.read(n)
 if re.search(rb'(launchTeleport|teleportTo|TeleportManager|setTeleportLocation|TeleportMethod|\x00\x08teleport[^a-z])',b):
  route.append(n)
 if re.search(r'(EnchantedJewellery|SkullSceptre|PharaohSceptre|TeleportCrystal|Ectophial|TeleportManager|TeleportPulse|TeleportMethod|Glory|SealOf|Explorer.*Ring|Explorer.*Cape|Cabbage|LumbridgeRing|Player\.class$|Amulet|KaramjaGloves|Teleporting)',n,re.I) or (n in route and re.search('item|cape|glove|scept|amulet|bracelet|ring|crystal|charm|scroll|book|necklace|slayer|whistle|pod|broom',n,re.I)):
  f=pathlib.Path('asm',n.split('/')[-1]);f.write_bytes(b);interesting[f.stem]=n
pathlib.Path('catalog.json').write_text(json.dumps(interesting,indent=1))
pathlib.Path('routes.txt').write_text('\n'.join(route))
print(len(route),len(interesting))
print('\n'.join(n for n in route if re.search('item|cape|glove|scept|amulet|bracelet|ring|crystal|charm|scroll|book|necklace|slayer|whistle|pod|broom',n,re.I) and '$' not in n))
