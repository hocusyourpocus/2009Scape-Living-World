import zipfile,pathlib
z=zipfile.ZipFile(pathlib.Path.home()/'2009scape/singleplayer/game/server.jar')
for n in z.namelist():
 if not n.endswith(".class") or not n.startswith(('core/','content/')):continue
 b=z.read(n)
 if any(p in n for p in ('/DoorActionHandler','/AgilityPyramid','/Brimhaven','/SorceressGardenObject','/WalkingQueue','/AgilityHandler','/ForceMovement','/AgilityCourse','/ContentAPIKt','/Point.class','/Entity.class','/Player.class','/Path.class')):
  print(n);pathlib.Path(n.split('/')[-1]).write_bytes(b)
 if 'WalkingQueue' in n or b'WalkingQueue' in b and (b'addPoint' in b or b'addPath' in b):
  if any(p.lower() in n.lower() for p in ('agility','pyramid','brim','door')):print('ACTION',n);pathlib.Path(n.split('/')[-1]).write_bytes(b)

