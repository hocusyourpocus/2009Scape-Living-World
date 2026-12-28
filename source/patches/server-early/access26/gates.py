from zipfile import ZipFile
from pathlib import Path
import re
z=ZipFile('../zip25/Source/V10.6.jar')
ALL=[(n,z.read(n)) for n in z.namelist() if n.startswith(('core/','content/')) and n.endswith('.class')]
for term in ['MY_ARMS_BIG_ADVENTURE','THE_GREAT_BRAIN_ROBBERY','HARMONY ISLAND','PRIEST_IN_PERIL','Miscellania','ETCETERIA','THE_FREMENNIK_TRIALS','MOURNINGS_END_PART_I','TROLL_STRONGHOLD_HERB','TROLL_STRONGHOLD','Jade vine','WILDERNESS_FLOWER']:
 found=[]
 for n,b in ALL:
  if term.lower().encode() in b.lower() and '/quest/' not in n and n not in ['content/data/Quests.class','core/game/requirement/QuestRequirements.class']:
   found.append(n.split('/')[-1].replace('.class',''));Path(n.split('/')[-1]).write_bytes(b)
 print(term,len(found),', '.join(found[:33]))
