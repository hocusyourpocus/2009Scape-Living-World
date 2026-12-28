from zipfile import ZipFile
from pathlib import Path
import re
z=ZipFile('../zip25/Source/V10.6.jar')
pat='(entran|lletya|morytania|etceteria|harmony|troll|Wilderness|Roving|cabinf|roving|elfcrys|elftele|teleportcrystal|fremennik|braint|Herrings|JadeVine|Phasmat|RingOfSlay|PriestInPeril|QuestRepository|QuestManager|QuestAPI|Quests|Entrana|QuestRecord|QuestState|Islands|ArdougneTeleport|TeleportManager|QuestConfig|QuestListener|LocationCheck|contentapi)'
a=[]
for n in z.namelist():
 if not n.endswith('.class'):continue
 if not n.startswith(('core/','content/')):continue
 b=z.read(n)
 if re.search(pat,n.split('/')[-1],re.I) or re.search(b'entrana|Lletya|Morytania|Etceteria|HARMONY_ISLAND|MY_ARM|My Arm|Roving Elves|Priest in Peril|Brain Trouble|FREMENNIK_TRIALS|Jade Vine|Phasmatys|HARMONY_ISLAND_ALLOTMENT|TROLL_STRONGHOLD_HERB|WILDERNESS_FLOWER|Cabin Fever|elf crystal',b,re.I):
  a.append(n)
  Path(n.split('/')[-1]).write_bytes(b)
Path('ls.txt').write_text('\n'.join(a))
