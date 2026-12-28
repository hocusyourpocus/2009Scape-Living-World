from pathlib import Path
import collections,csv,json
def read(name):
 return json.loads(Path(name+'.json').read_text(encoding='utf-8-sig'))
def export(name,rows):
 with Path(name).open('w',encoding='utf-8-sig',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(rows[0]))
  w.writeheader();w.writerows(rows)
def txt(s):return str(s)
def yes(b):return 'Yes' if b else 'No'
def xyz(x,y,z):return '{} {} {}'.format(x,y,z)
def link(v):
 tags=[]
 for n,h in zip(v['opt'],v['handlers']):
  name=h.split('.')[-1].split('$')[0] if h else 'no generic option handler'
  tags.append(n+' ('+name+')')
 if any(t[1] for t in v['links']):tags.append('iron bar on anvil')
 if any(t[2] for t in v['links']):tags.append('iron ore on furnace')
 return str(v['id'])+' '+(', '.join(tags) if tags else 'no standard iron action')
records=read('report');linked=read('linked')
details=[];stations=[]
labels={2672:'Bedabin quest anvil. Use is handled by the quest.',2782:"Doric requires his quest to be complete.",2966:'Special Look and Search scenery. Search has a generic handler.',3044:'Tutorial Island. Use is routed through the tutorial.',3490:'The Smelt option depends on the current state.',9390:'Lava forge with a Smelt option.',11008:'The pillar occupies this tile in V10.1. Smelt requires child 11010 and varbit 1578 set to 1.',12805:'The repaired Smelt state is 12809.',21303:'Clay forge with a Smelt-ore option.',25349:'Special Barbarian anvil.',26814:'Requires the easy Varrock diary. The entry door is closed on the base map.',28534:'Stoke scenery. No generic handler was found for Stoke.',30018:'Broken furnace. All eight surrounding cardinal edge tiles have blocked terrain.',38658:'Magic target with Cast options. Excluded from station counts.',39207:'Special Sacred Forge.',39458:'Special map anvil without the standard iron-bar handler.',40200:'Special map anvil without the standard iron-bar handler.',41230:'Broken furnace.'}
for r in records:
 a=r['a'];i=a['base'];x,y,z=a['x'],a['y'],a['z']
 kind='Spell target' if i==38658 else 'Anvil' if 'anvil' in a['name'].lower() else 'Forge' if 'forge' in a['name'].lower() else 'Furnace'
 working=[]
 condition=labels.get(i,'')
 if (x,y,z)==(2714,3495,0):condition='The wall tools occupy this tile in V10.1. The anvil is a separate scenery layer.'
 if i==2783 and x in (3246,3248) and y==3404:condition='East Varrock. The closed north door blocks a direct walk from the bank. The tile at 3247 3404 0 serves both anvils.'
 if i==11666 and (x,y)==(2976,3368):condition='Falador. The west middle tile is the sole verified approach.'
 if i==2783 and y==4971:condition='Blast Furnace area. Minigame rules apply.'
 for t in r['tiles']:
  xa,ya=t['x'],t['y'];edge='West' if xa<x else 'East' if xa>=x+r['w'] else 'South' if ya<y else 'North'
  pos=xyz(xa,ya,z)
  if not t['land']:status='No landscape'
  elif not t['stand']:status='Blocked terrain or scenery'
  elif not t['clear']:status='Wall across shared edge'
  elif not t['interaction']:status='Approach direction excluded'
  elif not t['inbound']:status='No exact two-way step from an adjacent cardinal tile'
  else:
   status='Local approach verified'
   working.append(pos)
  details.append({'Base ID':i,'Scenery':a['name'],'Object X Y Z':xyz(x,y,z),'Edge':edge,'Test tile X Y Z':pos,'Result':status,'Tested from X Y Z':xyz(*t['inbound'],z) if t['inbound'] else '','Standing mask':hex(t['mask']),'Target mask':hex(t['targetMask']),'Rotated approach flag':r['walking'],'Shared edge clear':yes(t['clear']),'Interaction geometry accepted':yes(t['interaction']),'V10.1 default object ID':r['primary']})
 states=[linked[str(k)] for k in a['variants']]
 hasIronBar=any(t[1] for v in states for t in v['links'])
 smelt=any(h and op in ('smelt','smelt-ore') for v in states for op,h in zip(v['opt'],v['handlers']))
 action='Iron bar on anvil' if hasIronBar else 'Smelt option' if smelt else 'Special or decorative'
 stations.append({'Category':kind,'Scenery':a['name'],'Base ID':i,'X':x,'Y':y,'Z':z,'Region':(x//64)*256+y//64,'Source plane':a['plane'],'Rotation':a['rotation'],'Size X':r['w'],'Size Y':r['h'],'V10.1 default object ID':r['primary'],'Station present in V10.1 lookup':yes(r['active']),'Handler category':action,'Candidate tiles':len(r['tiles']),'Verified local tiles':len(working),'Approach tiles X Y Z':' / '.join(working),'Definition and handler checks':' | '.join(map(link,states)),'Notes':condition})
stations.sort(key=lambda x:(x['Category'],x['X'],x['Y'],x['Z']))
export('Station-locations.csv',stations)
export('Station-approaches.csv',details)
with open('regions.csv',encoding='utf-8-sig',newline='') as f:
 caches=list(csv.DictReader(f))
empty=read('occupancy')
lookup={r['id']:r for r in empty}
regionRows=[]
for row in caches:
 idx=int(row['region']);info=lookup.get(idx);pos=[q for q in stations if q['Region']==idx]
 regionRows.append({'Region':idx,'Southwest X':(idx>>8)*64,'Southwest Y':(idx&255)*64,'Map data':row['status'],'Recognized station candidates':len(pos),'Additional runtime check for empty or unavailable map':('Loaded' if info['loaded'] else 'Terrain unavailable') if info else '','Runtime scenery count':info['objects'] if info else '','Objects observed on four planes':info['observed'] if info else ''})
export('Map-coverage.csv',regionRows)
assert len(stations)==120 and len(details)==638 and len(empty)==250 and len(caches)==1229
assert sum(x['Verified local tiles'] for x in stations)==310
assert sum(int(v['scenes']) for v in caches)==2619992
assert all(not v['objects'] and not v['observed'] for v in empty)
assert len([v for v in empty if not v['loaded']])==1 and not lookup[15259]['loaded']
assert sum(len([q for q in stations if q['Category']==c]) for c in ('Anvil','Furnace','Forge'))==119
print(collections.Counter(q['Category'] for q in stations))
print(collections.Counter(q['Handler category'] for q in stations))
print(collections.Counter(q['Result'] for q in details))
print(collections.Counter(q['Map data'] for q in regionRows))
