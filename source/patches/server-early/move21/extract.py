import zipfile,sys,pathlib
z=zipfile.ZipFile(sys.argv[1])
for n in z.namelist():
 if n.endswith(".class") and n.startswith("core/"):
  part=n.split("/")[-1]
  if any(p in n for p in ('/map/path/','/bots/','WalkingQueue','Direction.class','MovementPulse','ZoneMonitor','/path/','/Movement','/Entity.class','/Player.class','/RegionManager.class','/Location.class','/Node.class','/Region.class','/GameWorld.class','/MapZone.class')):
   pathlib.Path(part).write_bytes(z.read(n)); print(n)

