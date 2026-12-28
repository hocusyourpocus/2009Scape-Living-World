"""Offline V10.3 native item teleport fixes. Inputs pinned by original entry hashes."""
from pathlib import Path
import hashlib,struct,zipfile
H=lambda i:struct.pack('>H',i)
L=lambda i:struct.pack('>I',i)
U=lambda b,p:int.from_bytes(b[p:p+2],'big')
D=lambda b,p:int.from_bytes(b[p:p+4],'big')
hexbytes=bytes.fromhex
class Edit:
 def __init__(self,b):
  self.b=b;p=10;i=1;self.n=U(b,8);self.pool=bytearray();self.text={}
  while i<self.n:
   t=b[p];p+=1
   if t==1:
    l=U(b,p);p+=2;self.text[i]=b[p:p+l].decode('utf-8','replace');p+=l
   else:p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
   i+=1+(t in (5,6))
  self.start=p;self.this=U(b,p+2)
  p+=8+2*U(b,p+6)
  self.methods={}
  for table in range(2):
   count=U(b,p)
   if table:self.count_at=p
   p+=2
   for _ in range(count):
    name=self.text[U(b,p+2)];desc=self.text[U(b,p+4)];attrs=U(b,p+6);p+=8
    for _ in range(attrs):
     n=self.text.get(U(b,p));size=D(b,p+2)
     if table and n=='Code':
      c=p+14;length=D(b,p+10);self.methods.setdefault(name,[]).append((desc,p,c,c+length,p+6+size))
     p+=6+size
  self.end=p;self.added=[]
 def add(self,data):
  n=self.n;self.pool.extend(data);self.n+=1;return n
 def utf(self,s):
  for n,t in self.text.items():
   if t==s:return n
  b=s.encode('ascii');n=self.add(b'\1'+H(len(b))+b);self.text[n]=s;return n
 def cls(self,s):return self.add(b'\7'+H(self.utf(s)))
 def method(self,cl,name,desc):
  n=self.add(b'\x0c'+H(self.utf(name))+H(self.utf(desc)))
  return H(self.add(b'\x0a'+H(cl)+H(n)))
 def helper(self,name,desc,code,max_stack=3):
  body=H(max_stack)+H(1)+L(len(code))+code+H(0)+H(0)
  self.added.append(H(0x1002)+H(self.utf(name))+H(self.utf(desc))+H(1)+H(self.utf('Code'))+L(len(body))+body)
  return self.method(self.this,name,desc)
 def finish(self):
  return self.b[:8]+H(self.n)+self.b[10:self.start]+bytes(self.pool)+self.b[self.start:self.count_at]+H(U(self.b,self.count_at)+len(self.added))+self.b[self.count_at+2:self.end]+b''.join(self.added)+self.b[self.end:]
 def read(self,name): _,p,c,d,z=self.methods[name][0];return self.b[c:d]
 def write(self,name,code):
  _,p,c,d,z=self.methods[name][0];assert len(code)==d-c;self.b=self.b[:c]+code+self.b[d:]
 def add_frame(self,name,frame):
  b=self.b;_,p,c,d,z=self.methods[name][0];j=d+2+8*U(b,d);n=U(b,j);j+=2
  for i in range(n):
   size=D(b,j+2)
   if self.text[U(b,j)]=='StackMapTable':
    k=j+6+size;f=len(frame)
    self.b=b[:p+2]+L(D(b,p+2)+f)+b[p+6:j+2]+L(size+f)+H(U(b,j+6)+1)+b[j+8:k]+frame+b[k:]
    self.end+=f;return
   j+=size+6
  raise ValueError('no StackMapTable')
def crystal(e):
 # Validate the selected crystal before use. Retain the original local/stack map shape.
 b=e.read('handle')
 assert b[95:99]==hexbytes('b6001657') and len(b)==129
 contains=e.method(e.cls('core/game/container/Container'),'contains','(II)Z')
 valid=e.helper('hasSelectedCrystal','()Z',hexbytes('2ab40011b6001c2ab40006b6000704b6')+contains+hexbytes('ac'))
 head=hexbytes('014e013a040000000000002ab7')+valid+b'\x99'+H(123-15)
 # send() rejects an invalid destination or teleport lock. Only accepted casts cost a charge.
 e.write('handle',head.ljust(23,b'\0')+b[23:98]+b'\x99'+H(123-98)+b[99:120]+b'\0'+b[123:])
def pod(e):
 b=e.read('invoke');assert b[12:17]==hexbytes('2bb800214e') and len(b)==173
 zone=e.cls('core/game/world/map/zone/ZoneMonitor')
 get=e.method(97,'getZoneMonitor','()Lcore/game/world/map/zone/ZoneMonitor;')
 check=e.method(zone,'teleport','(ILcore/game/node/Node;)Z')
 # Interaction dispatch supplies the player and item. Apply native zone restrictions before removal.
 e.write('invoke',b[12:17]+b'\x2b\xb6'+get+b'\x03\x2c\xb6'+check+b'\x99'+H(168-14)+b[17:])
def skull(e):
 b=e.read('handle');assert b[12:18]==hexbytes('1905b60003ab')
 # Dispatch divine directly. Invoke requires one full charge (200 units).
 new=hexbytes('19051206b600059a')+H(60-19)+hexbytes('1904b6000e1100c8a1')+H(183-30)
 e.write('handle',b[:12]+new.ljust(32,b'\0')+b[44:117]+b'\x03'+b[118:])
def explorer(e):
 b=e.read('defineListeners')
 # Reuse the level-3 ring check used by the equipped option for the inventory option too.
 assert b[85:93]==hexbytes('bb0044592ab70045')
 e.write('defineListeners',b[:85]+b[123:131]+b[93:])
def pharaoh(e):
 b=e.read('handle')
 # No charge for an out-of-range dialogue button, just like the explicit cancel button.
 assert b[124:132]==hexbytes('aa0000000000006e')
 e.write('handle',b[:128]+L(233-124)+b[132:])
def cape(e):
 b=e.read('sendAltar');assert len(b)==204 and b[164]==192
 # Check TeleportManager before charging either the daily counter or player allowance.
 e.write('sendAltar',b[:162]+b[184:195]+b'\x99'+H(203-173)+b[162:164]+b[167:184]+b'\0'+b[196:])
 e.add_frame('sendAltar',b'\xfb'+H(203-130-1))
hooks={'content/global/handlers/item/TeleportCrystalPlugin$TeleportCrystalDialogue.class':crystal,
 'content/global/handlers/item/GrandSeedPodHandler$defineListeners$1.class':pod,
 'content/global/handlers/item/SkullSceptreOption.class':skull,
 'content/global/handlers/item/ExplorersRingPlugin.class':explorer,
 'content/minigame/pyramidplunder/PharaohSceptre$SceptreDialog.class':pharaoh,
 'content/global/skill/skillcapeperks/SkillcapePerks$RCCapeDialogue.class':cape}
expected={
 'crystal':'c76d2b258dcf92782e734605a980bdc21f3c6ccffbd59a867ef0ff52513cd005',
 'pod':'1137fa528c1bdef27a7678bdbdeda56ce1a050f63bb5a02364d03de3e1e1a9dd',
 'skull':'2b40b22de6bf86f05c1eaf9fb712f23a3e51b6e08d666ca474f707723079a0ce',
 'explorer':'60123139b1542bd45d964c1423ccec4e597cced28d35733a8508bf5d19ffc8ab',
 'pharaoh':'9739fc9e5f8d85844cc97b5b1b95a4eef2655a88c6d7dce6b29d8a596bb07a09',
 'cape':'9decf12797750f2230038fc9906826c5a727e04f7998db9421194baab0466084'}
def patch(entries):
 for path,h in hooks.items():
  b=entries[path]
  if hashlib.sha256(b).hexdigest()!=expected[h.__name__]:raise ValueError('Unexpected input version for '+path)
  e=Edit(b);h(e);entries[path]=e.finish()
if __name__=='__main__':
 z=zipfile.ZipFile('Lab/game/server.jar')
 parts={p:z.read(p) for p in hooks}
 for path,h in hooks.items():
  b=parts[path];e=Edit(b);print(h.__name__,hashlib.sha256(b).hexdigest(),e.methods.get('sendAltar',''))
  if h==cape:
   _,p,c,d,z=e.methods['sendAltar'][0];print('frames',b[d:z].hex())
 patch(parts)
 for path,b in parts.items():
  d=Path('test-code')/path;d.parent.mkdir(parents=True,exist_ok=True);d.write_bytes(b)

