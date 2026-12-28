from parse27 import *
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/game/global/')):continue
 b=z.read(n)
 if b'COINS' not in b and not 'GnomeTip' in n:continue
 c=Mod(b);show=pool(b)
 for meth,at,code in methods(c):
  actions=[]
  for pos,o in instructions(code):
   if o not in(178,180,182,184):continue
   raw=show(u2(code,pos+1))
   if not raw:continue
   a,k,s=raw.split(' ')
   if 'COINS' in k: actions.append(k)
   elif a in (C,A) and re.search('Inventory|add|remove|contains|Amount',k):actions.append(k)
  if (any('COINS' in a for a in actions) and len(actions)>=2) or ('GnomeTip' in n and actions): 
   print(n.split('/')[-1][:-6]+'.'+meth,' '.join(actions)[:150])
   Path(n.split('/')[-1]).write_bytes(b)
