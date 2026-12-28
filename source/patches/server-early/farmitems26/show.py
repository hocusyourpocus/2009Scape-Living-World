from pathlib import Path
exec(Path('../catalog26/verify.py').read_text().split('rows=json.loads')[0])
data=json.loads(Path('cache19.json').read_text())
for k,v in data.items():
 b=base64.b64decode(v)
 try:
  d=parse(b)
  print(k,{p:d[p] for p in sorted(d) if p in [2,30,31,32,33,34,35,36,37,38,39,249]})
 except Exception as e:print(k,e,b.hex())
