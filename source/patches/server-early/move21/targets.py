import zipfile,sys,os,pathlib
z=zipfile.ZipFile(sys.argv[1])
for n in z.namelist():
 if n.endswith('.class') and ('/bots/' in n or '/botscript' in n or '/bot/' in n):
  b=z.read(n); k=[x for x in ['setLocation','teleport','teleportToGE','setTeleportLocation','addPoint','addPath','forceMove','setForcedMovement','moveLocation','noclip','isArtificial'] if x.encode() in b]
  if k:
   pathlib.Path(n.split('/')[-1]).write_bytes(b)
   print(n,','.join(k))

