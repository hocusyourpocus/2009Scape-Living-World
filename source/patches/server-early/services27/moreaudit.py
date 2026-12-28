from parse27 import *
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
names=[line.split('.')[0] for line in Path('../pouch27/audit.log').read_text().splitlines() if not line.startswith(('Decoration','StockMarket','MTA','Doubling','Drop','BankInterface','TableListener','Harold','Rogues','Green','Bork','Muddy','Pickpockets'))]
for n in z.namelist():
 if n.split('/')[-1][:-6] not in names or not n.endswith('.class'):continue
 b=z.read(n); c=Mod(b);show=pool(b)
 for method,at,code in methods(c):
  actions=[]
  for pos,o in instructions(code):
   if o in (178,179,180,181,182,184,185):
    val=show(u2(code,pos+1))
    if not val:continue
    cl,m,s=val.split(' ')
    if cl in (C,A) and re.search('Inventory|addItem|removeItem|add$|remove$|contains|Amount',m):actions.append(m)
    elif 'COIN' in m or 'COST' in m or 'PRICE' in m:actions.append(m)
   if o==17 and u2(code,pos+1)==995:actions.append('#')
  if actions:print(n.split('/')[-1][:-6]+'.'+method,' '.join(actions)[:300])
