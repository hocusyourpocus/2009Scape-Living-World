import zipfile
from pathlib import Path
z=zipfile.ZipFile('Lab/game/server.jar')
for n in z.namelist():
 if n.endswith('.class') and (n.startswith(('content/global/skill/magic/', 'core/game/node/entity/player/link/Teleport','content/global/handlers/iface/Teleother','core/game/node/entity/combat/spell/','core/game/bots/AIPlayer','core/game/node/entity/player/Player.class','core/game/interaction/','core/game/node/entity/player/link/SpellBook')) or n.endswith(('/SpellBook.class','/SpellManager.class','/Spell.class','/MagicSpell.class','/SpellbookManager.class','/MagicManager.class','/Skills.class','/Entity.class','/SpellListeners.class','/QuestRepository.class','/ServerConfigParser.class'))):
  Path('raw',Path(n).name).write_bytes(z.read(n))
  if b'teleport' in z.read(n).lower() and '$' in n:print(n.split('/')[-1])
