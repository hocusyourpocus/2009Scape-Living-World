from pathlib import Path
import re,json
s=Path('../zip28/World28.js').read_text()
targets=set((int(x),int(y)) for x,y in re.findall(r'(31[4-8]\d)\s*,\s*(34[6-9]\d|350\d)',s))
routes=re.findall(r'"Grand Exchange",(\d+),(\d+),(\d+),(\d+)',s)
print(len(routes),max(max(int(r[1]),int(r[3])) for r in routes))
for a,b in json.load(open('sites.json')):
 print((a,b),min((max(abs(x-a),abs(y-b)),x,y) for x,y in targets))
for m in re.finditer('350[1-5]',s):
 t=s[m.start()-26:m.end()+26]
 if '31' in t:print(t)
