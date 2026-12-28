import json, collections, re,csv
from pathlib import Path
root=Path('../econ')
defs={r[1]:r for r in json.loads((root/'nav12Defs.json').read_text()) if r[0]==1}
rows=[]
for line in (root/'nav12Objects.jsonl').open():
 r=json.loads(line)
 if r["category"]!='portal' or not r['option'] or not r['slot']:continue
 d=defs.get(r['id'])
 opt=next((o for o in d[3] if o[0]==r["option"]),[]) if d else []
 h=(opt[1] or opt[2] or opt[4]).rsplit('.',1)[-1] if opt else ''
 rows.append([r['name'],r['option'],r['id'],r['x'],r['y'],r['z'],h])
agg=collections.defaultdict(list)
for name,op,i,x,y,z,h in rows:
 agg[(name,op,h)].append((i,x,y,z))
for k,v in sorted(agg.items(),key=lambda kv: -len(kv[1])):
 print(*k,len(v),v[0])
print(len(rows),len(agg))
with Path('network-objects.csv').open('w',newline='') as f:
 w=csv.writer(f)
 w.writerow(['Object','Action','ID','X','Y','Plane','Previous handler snapshot'])
 w.writerows(rows)

