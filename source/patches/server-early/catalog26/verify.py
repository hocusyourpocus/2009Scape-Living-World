import json,base64
from pathlib import Path
def parse(b):
 i=0;ops={}
 while i<len(b):
  o=b[i];i+=1;k=i
  if not o:break
  if o in (10,11,16,65):pass
  elif o in (1,4,5,6,7,8,23,24,25,26,78,79,90,91,92,93,95,97,98,110,111,112,121,122):i+=2
  elif o in (2,3) or 30<=o<=39:i=b.index(0,i)+1
  elif o==12 or 100<=o<=109:i+=4
  elif o in (40,41):i+=1+4*b[i]
  elif o==42:i+=1+b[i]
  elif o in (96,113,114,115):i+=1
  elif 125<=o<=130:i+=3
  elif o==249:
   n=b[i];i+=1
   for _ in range(n):
    isStr=b[i];i+=4;i=b.index(0,i)+1 if isStr else i+4
  else:raise ValueError((i,o))
  ops[o]=b[k:i]
 assert i==len(b)
 return ops
rows=json.loads(Path('stock.json').read_text())
data=json.loads(Path('cache19.json').read_text())
good=bad=exception=0
for r in rows:
 i=str(r['id']);b=base64.b64decode(data[i])
 try:
  ops=parse(b);assert r['name'].startswith(ops[2][:-1].decode('cp1252'))
  if 65 not in ops:print('NO65',i,r['name']);bad+=1
  else:good+=1
 except Exception as e:print('ERR',i,r['name'],e,b.hex()[:105]);exception+=1
print('Total',good,bad,exception)
