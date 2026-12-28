import zipfile,pathlib,shutil,hashlib
file='content/region/fremennik/rellekka/handlers/RellekkaZone.class'
with zipfile.ZipFile('base.jar') as src, zipfile.ZipFile('Trial/game/server.jar','w') as out:
 for entry in src.infolist():
  d=src.read(entry)
  if entry.filename==file:
   assert d==pathlib.Path('api/RellekkaZone.class').read_bytes()
   d=pathlib.Path('RellekkaZone.class').read_bytes()
  out.writestr(entry,d,compresslevel=1)
