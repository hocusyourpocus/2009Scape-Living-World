"""Read the isolated server test output and prepare user-facing checks."""
from pathlib import Path
import csv
def read(name):return Path(name).read_text(errors='ignore').splitlines()
before=read('probe2.log')
assert any(x.startswith('CHECK lunar 33 3102,3435,0 - 100 2111,3916,0 2111,3916,0') for x in before)
assert 'NullPointerException' in ' '.join(read('null.before.log'))
assert 'ALLOWED false' in read('null.after.log')
data=read('final24.log')
assert 'END_OK' in data and 'TOTAL 73 298 0' in data and 'ENGINE_TOTAL 14 35 0' in data
assert not any('FAIL' in x or 'ERROR' in x for x in data)
names={
'modern':{0:'Home (Lumbridge)',15:'Varrock',18:'Lumbridge',21:'Falador',26:'Camelot',32:'Ardougne',37:'Watchtower',44:'Trollheim',47:'Ape Atoll',54:'Tele Other Lumbridge',59:'Tele Other Falador',62:'Tele Other Camelot'},
'ancient':{28:'Home (Edgeville)',20:'Paddewwa',21:'Senntisten',22:'Kharyrll',23:'Lassar',24:'Dareeyak',25:'Carrallangar',26:'Annakarl',27:'Ghorrock'},
'lunar':{16:'Home (Lunar Isle)',20:'Moonclan',31:'Ourania',24:'Waterbirth',0:'Barbarian Outpost',18:'Port Khazard',17:'Fishing Guild',21:'Catherby',28:'Ice Plateau'}}
for i,k in enumerate((20,24,0,18,17,21,28)):names['lunar'][33+i]='Group '+names['lunar'][k]
meaning={'normal':'Eligible','unlocked':'Requirements met','varrock':'Grand Exchange setting','seers':'Seers headband and diary','midlock':'Blocked during home cast','blocked':'Caster blocked before cast','empty':'No runes','optout':'Accept Aid off','recipient':'Recipient teleport locked','decline':'Declined and retried','revoke':'Accept Aid disabled after invitation','afterlock':'Recipient blocked after invitation','far':'Beyond group radius','busy':'Existing offer open','tutorial':'Tutorial incomplete','early':'Magic level too low','locked':'Missing prerequisites'}
rows=[]
for x in data:
 if not x.startswith('ROUTE '):continue
 _,book,id_,kind,action,caster,recipient,laws=x.split()
 rows.append((book.title(),id_,names[book][int(id_)],meaning[action],caster,recipient,laws,'Pass'))
assert len(rows)==73 and len(set((r[0],r[1]) for r in rows))==37
with open('Spell-cases.csv','w',encoding='utf-8-sig',newline='') as out:
 w=csv.writer(out)
 w.writerow(('Spellbook','Button','Spell','Scenario','Caster final tile (x,y,plane)','Recipient final tile (x,y,plane)','Law runes used','Result'))
 w.writerows(rows)
modes=', '.join(x.split()[1] for x in data if x.startswith('ENGINE '))
doc="""Spellbook teleports and shared transport checks

Tested on an isolated server with temporary characters. The tests used
the server's spell handlers, the invitation response listener and game
ticks. They did not exercise the graphical client. House entry and
tablets are covered separately.

The spell tests covered 37 entries and two alternate destinations.
These include the three home spells, standard city and quest-gated
teleports, Ancient spells, Lunar spells, seven Lunar group spells and
three Tele Other spells. The two variants were Varrock to the Grand
Exchange and Camelot to Seers' Village. The suite includes all three
possible landing offsets for each of the eight non-home Ancient spells.

All 298 checks passed across 73 scenarios. The CSV lists final server
tiles and law runes used. When a cast is denied or a player declines,
the recorded position is the original tile of that test character.
Quest-gated spells used staged skills, quest points and prerequisite
states. These tests do not establish that every quest is playable.

What changed

- All three home spells now recheck teleport permission at the end of
  their long cast. A new teleport lock interrupted each test cast.
- Lunar group spells now issue invitations only if the caster starts
  the teleport successfully. An existing interface stays intact.
- Accepting an invitation requires an active choice and current aid
  permission. Answering clears the pending destination. Decline, a
  second click, a new teleport lock and revoked consent were tested.
- A missing or invalid item can no longer crash the Wilderness jewelry
  eligibility check. A charged glory passed at level 25 and was denied
  at level 31. Unrelated or missing items did not receive an exception.

Shared transport checks

All 14 native movement types completed a test transfer to a controlled
location. The test sent the same destination to every type to isolate
the transport engine. This does not verify every object, item, quest
path or starting area that can request a transfer. The transfer and
Wilderness checks passed 35 assertions in addition to the spell tests.

"""+modes+'\n'
Path('Spell-review.txt').write_bytes(doc.replace('\n','\r\n').encode('ascii'))
print('Reports generated',len(rows),modes)
