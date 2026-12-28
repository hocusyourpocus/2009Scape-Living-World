from pathlib import Path
import zipfile,struct,re
z=zipfile.ZipFile('world/game/server.jar');q=[1578,11008,11009,11010,1779,11376,11393,11394,11364,3044,2966,28433,28434,28534,38658,25761]
for k in z.namelist():
 if not k.endswith('.class') or not k.startswith(('content/','core/game/','core/net/')):continue
 b=z.read(k)
 if k.endswith(('/Scenery.class','/PacketProcessor.class','/Region.class','/RegionPlane.class','/RegionChunk.class','/SceneryDefinition.class','/MapscapeParser.class','/SceneryAction.class','/SceneryHandler.class','/SceneryManager.class','/Packet$SceneryAction.class')): Path(k.split('/')[-1]).write_bytes(b)
 nums=[i for i in q if (b'\x11'+struct.pack('>H',i)) in b]
 if nums and (not set(nums)<=set([1779,1578,3044,2966]) or any(s in k.lower() for s in ['tutorial','quest','mourn','smith','enakhra','desert','mta'])): print(k,nums)
