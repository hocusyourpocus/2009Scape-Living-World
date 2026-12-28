from pathlib import Path
import collections, csv, re, json
def logs(n):return Path(n+'.log').read_text(encoding='utf-8-sig').splitlines()
def write(name,rows):
 with Path(name).open('w',encoding='utf-8-sig',newline='') as fp:
  csv.writer(fp).writerows(rows)
import hashlib
assert hashlib.sha256(Path('Lab/game/V105test.jar').read_bytes()).hexdigest().upper()=='D630B94332E34505BC667ABB0E0A040618A6E728CD6AE9DCDD018A2FC27DF89C'
s=logs('combined')
assert s[-1]=='END_OK' and not any('Exception' in l or 'FAIL' in l or 'ERROR' in l for l in s)
def part(n):return s[s.index('BEGIN '+n)+1:s.index('DONE '+n)]+['END_OK']
eligible=part('eligible');blocked=part('restricted');base=logs('chaos'); tunnels=part('tunnels')
for g in [eligible,blocked]:
 assert sum(l.startswith('ROUTE ') and ' OK ' in l for l in g)==191
 assert sum(l.startswith('OBELISK ') and ' OK ' in l for l in g)==6

for lines in (eligible,blocked,base,tunnels):
 assert lines[-1]=='END_OK' and not any(l.startswith(('TESTERR','ERROR')) for l in lines)
assert 'CENSUS 130 126 2 0 2' in base
assert 'CENSUS 130 128 0 0 2' in tunnels
assert 'CT_TESTS 128 128' in tunnels
assert 'CHAOS_EXIT [3059, 3589, 0] true 5' in tunnels
assert any(l.startswith('ROUTE Altar-CHAOS OK [3059, 3590, 0]') and l.endswith(' 131328') for l in logs('network'))
assert any(l.startswith('ROUTE Altar-CHAOS OK [3059, 3589, 0]') and l.endswith(' 0') for l in eligible)
counts=collections.Counter()
data=[['Travel option','Case','Check','Expected landing or condition','Observed landing','Result']]
types={'Ring':'Fairy ring dial','Back':'Fairy ring return','Altar':'Altar exit','Rift':'Abyss rift','Ships':'Scheduled ship','Tiara':'Tiara entry','Charter':'Charter ship','Tree':'Spirit tree','Lever':'Wilderness lever','Glider':'Gnome glider','Tower':'Wizard portal','Guild':'Runecrafting Guild','Block':'Access check','Reject':'Access check'}
loc=r'(\[\d+, \d+, \d+\])'
def route(l,condition=False):
 k,ok,got,want,steps,flag=re.fullmatch(r'ROUTE (\S+) (\S+) '+loc+r' (\[[\d, ]+\]|null) (\d+) (\d+)',l).groups()
 kind,name=k.split('-',1)
 assert ok=='OK'
 if not condition: assert int(steps)>0
 if condition:
  typ={'Back':'Fairy ring return','NoTiara':'Tiara entry','Block':'Abyss rift'}[kind]
  title='Requirements unmet';want='Remain on original tile '+want
 else:
  typ=types[kind];title='Travel'
  if kind in ('Reject','Block'):title='Request refused'
  if want=='null':
   if kind=='Ring':title='No configured destination'
   want='Stay in Zanaris within six tiles of the hub'
  elif kind=='Block':
   want='Remain on original tile '+want
  if kind=='Tree':name=['Tree Gnome Village','Tree Gnome Stronghold','Battlefield of Khazard','Grand Exchange','Port Sarim','Etceteria','Brimhaven'][int(name)]
  if kind=='Tower':name={'2156':'Wizards Tower','2157':'Dark Wizards Tower','2158':'Sorcerers Tower'}[name]
  if kind=='Guild':name={'0':'Enter','1':'Return'}[name]
  if kind=='Back' and name.startswith(('12003','12094')):title='Special exit'
  if kind=='Lever':name=name.replace('ARDY','Ardougne').replace('MAGE_BANK','Mage Bank').replace('ARENA','Mage Arena')
 data.append([typ,name.replace('_',' '),title,want,got,'Pass']);counts[typ]+=1
for l in eligible:
 if l.startswith('ROUTE '):route(l)
 if l.startswith('OBELISK '):
  idx,src,dst,near=re.fullmatch(r'OBELISK (\d+) OK '+loc+' '+loc+' '+loc,l).groups()
  data.append(['Wilderness obelisk',src,'Activation','Another obelisk. Nearby control stays in place',dst,'Pass'])
assert len(data)==198
for l in blocked:
 if l.startswith(('ROUTE NoTiara-','ROUTE Block-Rift','ROUTE Back-')) and not l.startswith(('ROUTE Back-12003','ROUTE Back-12094')):route(l,True)
assert len(data)==253
for l in tunnels:
 if not l.startswith('PORTAL_USE '):continue
 src,dst=re.fullmatch(r'PORTAL_USE '+loc+' '+loc+' true',l).groups()
 kind='Inferred new pair' if src in ('[3250, 5448, 0]','[3254, 5451, 0]') else 'Existing link'
 data.append(['Chaos Tunnels',src,kind,'Paired portal and valid reverse link',dst,'Pass'])
assert len(data)==381
write('Map-travel-tests.csv',data)
bind={}
for l in eligible:
 if l.startswith('BINDING '):
  _,n,a,h=l.split(' ',3);bind[n,a]=h
assert len(bind)==318
objects=[['Object','Action','ID','X','Y','Plane','Direct or generic server handler']]
with open('network-objects.csv',newline='') as f:
 for row in list(csv.reader(f))[1:]:
  h=bind[tuple([row[2],row[1]])]
  objects.append(row[:-1]+[h if h!='-' else 'No direct match. Check zone or activity logic.'])
assert len(objects)==937
write('Map-travel-options.csv',objects)
print('PASS',len(data)-1,'cases',len(objects)-1,'options',len(bind),'object/action combinations')

