import zipfile,re,pathlib,json
from pathlib import Path
z=zipfile.ZipFile('Lab/game/server.jar')
r={}
for path in z.namelist():
 n=path.split('/')[-1].split('.')[0]
 if path.endswith('.class') and (re.search(r'/(construction|poh|house)/|/House|/Dungeon|/Oubliette|/TreasureRoom',path,re.I) or n.split('$')[0] in ('RegionManager','BuildHotspot','Decoration','SceneryBuilder','Settings','Region','Scenery','Skills','InventoryContainer','Container','IronmanManager','Impact','NPC','Player','NPCDefinition','CombatPulse','Pulse','DeathTask','DeathPlugin','DeathEvent','DeathState','ImpactHandler','NPCDeathEvent','Entity','Repository','DropTable','NPCDropTables','ZoneMonitor','ZoneRestriction','GroundItemManager','Item','GroundItem','InteractionListeners','Teleporter','NPCKillEvent','Character','GameWorld','GameWorldBuilder','MovingEntity','MapZone','Locks')):
  r[n]=path;Path(n+'.class').write_bytes(z.read(path))
print(' '.join(k for k in r if '$' not in k and ('construction' in r[k] or 'House' in k or 'Dungeon' in k)))
Path('map.json').write_text(json.dumps(r,indent=2))



