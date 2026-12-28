from patch import *
from collections import defaultdict
edits=defaultdict(set)
for line in Path('edits.tsv').read_text().splitlines():
 n,m,pos,k=line.split('\t')
 edits[n,m].add(k)
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for (n,m),vals in edits.items():
 b=z.read(n)
 c=Mod(b)
 show=pool(b)
 refs=[]
 for meth,at,code in methods(c):
  if meth!=m or gp in code:continue
  for pos,op in instructions(code):
   if op in(178,180,182,184):
    k=show(u2(code,pos+1))
    if re.search('coin|COST|FEE|PRICE',k,re.I):
     refs.append(k.split(' ')[1])
  print(n.split('/')[-1][:-6]+'.'+m,' '.join(set(refs)),','.join(sorted(vals)))
