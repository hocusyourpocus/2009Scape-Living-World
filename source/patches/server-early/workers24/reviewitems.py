from pathlib import Path
import re
def read(f):return Path(f).read_text(encoding='utf-8-sig',errors='ignore').splitlines()
log=read('final-suite4.log');assert log[-1]=='END_OK' and 'JEWELS 104 0' in log
assert not any(re.search('^ERR_|^NO_DLG|^FAIL |Exception',s) for s in log)
jewel=[s for s in log if s.startswith('PASS ')]
others=[s for s in log if s.startswith('OTHER ')]
assert len(jewel)==104 and len(others)==40
home=(3221,3219,0)
altars={'0_1':('Air',2841,4829,0),'0_2':('Mind',2793,4828,0),'0_3':('Water',3482,4838,0),'0_4':('Earth',2655,4830,0),'1_2':('Fire',2574,4849,0),'1_3':('Body',2521,4834,0),'1_4':('Cosmic',2162,4833,0),'2_2':('Chaos',2281,4837,0),'2_3':('Astral',2151,3864,0),'2_4':('Nature',2400,4835,0),'3_2':('Law',2464,4819,0),'3_3':('Death',2208,4830,0),'3_4':('Blood',2467,4889,1)}
routes={'crystal':('Teleport crystal, Lletya',2329,3172,0),'pod_launch':('Grand seed pod, Launch',2465,3501,3),'pod_squash':('Grand seed pod, Squash',2464,3494,0),'skull':('Skull sceptre',3081,3421,0),'cabbage':("Explorer's ring 3, Cabbage-port",3051,3291,0),'ectophial':('Ectophial',3658,3517,0),'pharaoh1':("Pharaoh's sceptre, Jalsavrah",1968,4420,2),'pharaoh2':("Pharaoh's sceptre, Jaleustrophos",3342,2827,0),'pharaoh3':("Pharaoh's sceptre, Jaldraocht",3233,2902,0)}
seen=set();alarms=set()
for s in others:
 m=re.fullmatch(r'OTHER (\S+) (\d+) (true|false) \[(\d+), (\d+), (\d+)\] true (-?\d+) (\S+) (\S+) (\S+)',s);assert m,s
 label,id_,blocked,x,y,z,right,ch,left,_=m.groups();ident=int(id_);got=int(right)
 expected=home;nextid=ident
 if label in routes and blocked=='false':
  seen.add(label);expected=routes[label][1:]
  if label=='crystal':nextid+=1
  if label.startswith('pod_'):nextid=-1
  if label.startswith('pharaoh'):nextid=9046
 if label=='skull':assert ch==('600' if blocked=='true' else '400')
 if label.startswith('altar_'):
  a=label[6:];alarms.add(a);expected=altars[a][1:];assert left=='2'
 if label=='cape':
  expected=home if blocked=='true' else altars['0_1'][1:];assert left==('3' if blocked=='true' else '2')
 if label=='stale':nextid=-1
 if label=='final_skull':expected=routes['skull'][1:];nextid=-1
 assert (int(x),int(y),int(z))==expected and got==nextid,s
assert seen==set(routes) and alarms==set(altars)
labels={13281:'Ring of slaying',2552:'Ring of dueling',1712:'Amulet of glory',10354:'Amulet of glory (t)',3853:'Games necklace',11194:'Digsite pendant',11118:'Combat bracelet',11105:'Skills necklace',14646:'Ring of wealth'}
rows=[]
for s in read('../items24/testj.log'):
 m=re.fullmatch(r'OBS (\d+) (\d+) (.+?) \[(\d+), (\d+), (\d+)\] \[.*',s)
 if not m:continue
 id_,idx,dest,x,y,z=m.groups();id_=int(id_)
 if id_ not in labels:continue
 for bag in (0,1):
  start=f'PASS j{bag}-{idx} {id_} [{x}, {y}, {z}] true '
  assert any(t.startswith(start) for t in jewel),start
 rows.append((labels[id_]+', '+('Digsite' if dest=='direct' else dest.rstrip('.')),int(x),int(y),int(z)))
assert len(rows)==29
report="""Teleport items and jewellery
Server test results for the Windows single-player build

144 checks passed across 51 item and destination combinations. A separate
server copy ran synthetic characters from Lumbridge with the item fixes
applied. Tests checked server-side actions, arrival coordinates, floor and
tile collision. They did not exercise the graphical client.

Changes

- A blocked grand seed pod keeps the pod and leaves the player in place.
  Both Launch and Squash now use the server's teleport restrictions.
- A blocked skull sceptre no longer triggers an exception. An exhausted
  sceptre cannot teleport. A successful last charge removes the item.
- Cabbage-port requires Explorer's ring 3 from the inventory as well as
  through the equipped action.
- A rejected Lletya teleport costs no crystal charge. Removing the crystal
  while its selection is open prevents the teleport.
- The Runecrafting cape spends a daily warp only after the server accepts
  the destination.
- An invalid Pharaoh's sceptre choice leaves its charge intact.

Coverage

- 58 jewellery checks exercised all 29 active destinations with the item
  in the inventory and equipped. They checked location and charge change.
- 43 further jewellery checks covered blocked actions, cancel choices,
  last charges and exhausted items. Automatic Ring of Life activation
  was outside this manual item test.
- 3 missing-prerequisite checks covered the crystal, Pharaoh's sceptre
  and Ectophial. Eligible characters were given completed quest stages,
  quest points and high skills for the positive server tests.
- 40 additional cases included both seed pod modes, all three Pharaoh's
  destinations, crystal charges, stale and cancelled choices, ring tiers,
  successful and denied Ectophial use, skull charges, a blocked cape warp
  and the 13 altar selections. Cape checks started at the altar dialogue.

These isolated tests cover the listed actions. They do not establish
every combination of combat, death, quest state, item swapping or
time-sensitive interruptions. Coordinates are server map tiles.

Jewellery choice                                       X      Y   Floor"""
def fmt(a):
 label,x,y,z=a;return f'{label:<51}{x:5}  {y:5}   {z:3}'
report+='\n'+'\n'.join(map(fmt,rows))
report+='\n\nOther items                                            X      Y   Floor\n'+'\n'.join(map(fmt,routes.values()))
report+='\n\nRunecrafting cape altar                                X      Y   Floor\n'+'\n'.join(map(fmt,altars.values()))
Path('Item-teleports.txt').write_text(report+'\n',encoding='ascii')
print('Verified 144 checks and 51 item/route combinations')

