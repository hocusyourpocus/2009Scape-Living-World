from pathlib import Path
import csv,re
def read(name):
 a=Path(name+'.log').read_text().splitlines()
 if name=='check':a=[l for l in a if l.startswith(('TRIP ','TRIPERR','END_OK','ERROR'))] # the native constant probe was corrected and rerun in nat
 assert 'END_OK' in a and not any(l.startswith(('ERROR','NATERR','TRIPERR','CMDERR','COORDERR','MISSING','NOPOINT')) for l in a)
 return a
nat,go,extra=read('nat'),read('check'),read('cluster')
def pick(lines,key):return [l.split()[1:] for l in lines if l.startswith(key+' ')]
calls=pick(nat,'TRIP')
assert len(calls)==153
assert len(pick(go,'TRIP'))==27
assert len(pick(nat,'NAT'))==59
assert sum(int(x[3]) for x in pick(nat,'GAME'))==538 and not pick(nat,'SUBBAD')
rows=[['Check','Name or input','Configured tile','Observed tile','Result']]
def norm(t):return ''.join(k.lower() for k in t if k.isalnum())
aliases={norm(e[0]):e[1] for e in pick(go,'TRIP')+calls[60:]}
def pos(s):return tuple(int(k) for k in s.split('/'))
for i,e in enumerate(calls):
 a,x,y,r=e
 assert r.startswith('1/1/1')
 note='Arrived'
 if x!=y:
  assert aliases[norm(a)]==y
  note='Living World alias'
 rows.append(['::to native name' if i<59 else '::home' if i==59 else '::to alias or label',a.replace('_',' '),x,y,note])
for a,x,y,*rest in pick(go,'TRIP'):
 assert x==y
 rows.append(['::to minigame',a,x,y,'Arrived'])
for e in pick(extra,'CMD'):
 if not e[0].startswith(('quest-','route-')):continue
 k,name=e[0].split('-',1)
 x,y,r=e[1:]
 assert r.startswith('1/1/1') and pos(x)[2]==pos(y)[2] and max(abs(a-b) for a,b in zip(pos(x),pos(y)))<=1
 rows.append(['::queststart' if k=='quest' else '::routes',name,x,y,'Arrived' if x==y else 'Adjacent open square'])
assert len(rows)==215
assert len([r for r in rows if r[-1]=='Living World alias'])==6
assert len(pick(extra,'PATH'))==211 and len(pick(extra,'SOURCE'))==179
assert 'CLAY null [3222, 3218, 0]' in extra
assert any(l.startswith('NEAR 3271/3690/0 1/1/1/0 4|') for l in extra)
for a in pick(extra,'SOURCE'):
 assert a[-1].split('|')[0]!='0',a
with open('Travel-destinations.csv','w',newline='',encoding='utf-8-sig') as f:
 out=csv.writer(f)
 out.writerows(rows)
print('214 command runs recorded')

final=read('uly')
assert 'STALE 3 3271/3690/0 false 0 null null' in final and 'STALE 4 3222/3218/0 false 0 null null' in final
assert all(r[2:5]==['true','1','null'] for r in pick(final,'STALE')[:3])
assert 'WALK_FROM_UPPER 3416 2805' in final and len(pick(final,'CLICK'))==3

