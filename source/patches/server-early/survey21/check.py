import json
from pathlib import Path
s=Path('../forge20/World20.js').read_bytes().decode('utf-8')
old=s
def change(a,b):
 global s
 assert s.count(a)==1,(a[:91],s.count(a))
 s=s.replace(a,b)
exec(Path('routesFix.py').read_text())
d=json.loads(Path('input.json').read_text())
for k,p in [(k,'var '+k+'=') for k in ['roads','paths']]:
 d[k],_=json.JSONDecoder().raw_decode(s,s.index(p)+len(p))
p='book6.routes.rimmington='
d['routes']['rimmington'],_=json.JSONDecoder().raw_decode(s,s.index(p)+len(p))
assert len(s)>0 and len(d['roads'])==588 and len(d['paths'])==40
assert s.count('3364+v.i%7,3275+floor(v.i/7)')==2
assert s.count('2670+v.i%3,3172+floor(v.i/3)')==1
Path('corrected.json').write_text(json.dumps(d))
print('PASS routesFix.py',len(s)-len(old))
