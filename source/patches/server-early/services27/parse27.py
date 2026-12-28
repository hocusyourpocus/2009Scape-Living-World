from pathlib import Path
import struct,re,sys,zipfile,runpy
d=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))
Mod,u,u2,u4=[d[k] for k in ('Mod','u','u2','u4')]
P='core/game/node/entity/player/Player'
I='core/game/node/item/Item'
C='core/game/container/Container'
L='core/game/container/impl/InventoryListener'
D='core/api/Container'
A='core/api/ContentAPIKt'
M='core/game/system/MoneyPouch'
def cname(t):return 'L'+t+';'
lp,li,lc,ld=map(cname,(P,I,C,D))
def pool(b):
 n=u2(b,8);p=10;j=1;cp={}
 while j<n:
  t=b[p];p+=1
  if t==1:
   k=u2(b,p);p+=2;cp[j]=b[p:p+k].decode('utf8','replace');p+=k
  else:
   if t in (7,8,16):cp[j]=[u2(b,p)]
   if t in (9,10,11,12,17,18):cp[j]=[u2(b,p),u2(b,p+2)]
   if t==3:cp[j]=str(u4(b,p))
   p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
  j+=1+int(t in (5,6))
 def show(k):
  v=cp.get(k,'')
  return ' '.join(map(show,v)) if isinstance(v,list) else v
 return show
def instructions(b):
 i=0
 while i<len(b):
  j=i;o=b[i];i+=1
  if o in (16,18,169,188) or 21<=o<=25 or 54<=o<=58:i+=1
  elif o in (17,19,20,132,187,189,192,193,198,199) or 153<=o<=168 or 178<=o<=184:i+=2
  elif o in (185,186,200,201):i+=4
  elif o in (170,171):
   i=((i+3)&~3)+4
   if o==170:i+=8+4*(struct.unpack_from('>i',b,i+4)[0]-struct.unpack_from('>i',b,i)[0]+1)
   else:i+=4+8*u4(b,i)
  elif o==196:i+=5 if b[i]==132 else 3
  elif o==197:i+=3
  yield j,o
 assert i==len(b)
def methods(c):
 b=c.r;p=c.mc+2
 for _ in range(u2(b,c.mc)):
  method=c.utf8[u2(b,p+2)].decode();size=u2(b,p+6);p+=8
  for k in range(size):
   end=p+6+u4(b,p+2)
   if c.utf8[u2(b,p)]==b'Code':yield method,p+14,b[p+14:p+14+u4(b,p+10)]
   p=end
def inspect(entries):
 for n,b in entries:
  if not n.endswith('.class') or not n.startswith(('content/','core/game/global/')) or b'\x11\x03\xe3' not in b:continue
  c=Mod(b);show=pool(b)
  for method,at,code in methods(c):
   if b'\x11\x03\xe3' not in code:continue
   ops=[]
   for j,o in instructions(code):
    if o==17 and u2(code,j+1)==995:ops.append('#')
    if o in (182,184,183):
     raw=show(u2(code,j+1));a,k,s=raw.split(' ')
     if a in (C,A,'core/game/dialogue/DialoguePlugin') and re.search('add|remove|contains|Item|Amount|nventory|stack|Space|contains',k):ops.append(k+re.sub(r'L(\w+/)*(\w+);',r'\2,',s))
   print(n.split('/')[-1][:-6]+'.'+method,' '.join(ops))
if __name__=='__main__':
 jar=zipfile.ZipFile('../zip26/Source/V10.7.jar')
 inspect((n,jar.read(n)) for n in jar.namelist() if n.endswith('.class'))

