from parse27 import *
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith('content/'):continue
 b=z.read(n)
 if not re.search(b'GnomeTipper|CrystalChestPlugin|MazeInterface|CasketListener|ReinaldSmithingEmporiumInterface|Skillcape',b):continue
 c=Mod(b);show=pool(b)
 for meth,at,code in methods(c):
  actions=[]
  for pos,o in instructions(code):
   if o not in(178,180,182,184):continue
   raw=show(u2(code,pos+1))
   if not raw:continue
   a,k,s=raw.split(' ')
   if a in (C,A) and re.search('Inventory|add|remove|contains|Amount',k):actions.append(k)
   if re.search('Tip|Reward|COINS|purchase',k):actions.append(k)
  if (any(re.search('Tip|Reward|COINS',a) for a in actions) or len(actions)>=1 and re.search('GnomeTipper|CrystalChestPlugin|MazeInterface|CasketListener|ReinaldSmithingEmporiumInterface',n)):
   print(n.split('/')[-1][:-6]+'.'+meth,' '.join(actions)[:150])
   Path(n.split('/')[-1]).write_bytes(b)
