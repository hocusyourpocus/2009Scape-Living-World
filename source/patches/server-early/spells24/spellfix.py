"""Surgical native spell fixes for the user's Windows V10.3 build."""
from pathlib import Path
from struct import pack,unpack_from
import hashlib
def us(v):return pack('>H',v)
def ui(v):return pack('>I',v)
def at(b,p):return unpack_from('>H',b,p)[0]
def i4(b,p):return unpack_from('>I',b,p)[0]
def call(i):return b'\xb8'+us(i)
def virt(i):return b'\xb6'+us(i)
def static(i):return b'\xb2'+us(i)
def jump(op,dst):return bytes([op])+pack('>h',dst)
class Native:
 def __init__(self,raw,expected):
  if hashlib.sha256(raw).hexdigest()!=expected:raise ValueError('Unexpected native spell class')
  b=self.b=bytearray(raw)
  self.extra=b'';self.added=[]
  count=at(b,8);self.total=count;self.utfmap={}
  i=1;p=10
  while i<count:
   tag=b[p];p+=1
   if tag==1:
    n=at(b,p);self.utfmap[i]=bytes(b[p+2:p+2+n]).decode('utf8','replace');p+=n+2
   else:p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[tag]
   i+=1+(tag in (5,6))
  self.cp=p;self.own=at(b,p+2);p+=8+2*at(b,p+6);self.methods={}
  for group in range(2):
   count=at(b,p)
   if group:self.mc=p;self.count=count
   p+=2
   for _ in range(count):
    name=self.utfmap[at(b,p+2)];attrs=at(b,p+6);p+=8
    for _ in range(attrs):
     if group and self.utfmap[at(b,p)]=='Code':
      self.methods.setdefault(name,[]).append((p+14,i4(b,p+10)))
     p+=6+i4(b,p+2)
  self.end=p
 def code(self,name,index=0):
  p,n=self.methods[name][index]
  return memoryview(self.b)[p:p+n]
 def entry(self,v):
  n=self.total;self.extra+=v;self.total+=1;return n
 def utf(self,s):
  for i,v in self.utfmap.items():
   if v==s:return i
  i=self.entry(b'\x01'+us(len(s))+s.encode('ascii'));self.utfmap[i]=s;return i
 def cls(self,n):return self.entry(b'\x07'+us(self.utf(n)))
 def m(self,owner,name,descriptor):
  cl=self.own if owner is None else self.cls(owner)
  nd=self.entry(b'\x0c'+us(self.utf(name))+us(self.utf(descriptor)))
  return self.entry(b'\x0a'+us(cl)+us(nd))
 def add(self,name,descriptor,stack,locals_,code,labels=()):
  cp=us(self.utf(name))+us(self.utf(descriptor));prev=-1;frames=b''
  for pos in labels:
   offset=pos-prev-1;prev=pos
   frames+=bytes([offset]) if offset<=63 else b'\xfb'+us(offset)
  sm=us(self.utf('StackMapTable'))+ui(2+len(frames))+us(len(labels))+frames
  body=us(stack)+us(locals_)+ui(len(code))+code+us(0)+us(1)+sm
  self.added.append(us(0x100a)+cp+us(1)+us(self.utf('Code'))+ui(len(body))+body)
  return self.m(None,name,descriptor)
 def tobytes(self):
  b=self.b
  return bytes(b[:8])+us(self.total)+bytes(b[10:self.cp])+self.extra+bytes(b[self.cp:self.mc])+us(self.count+len(self.added))+bytes(b[self.mc+2:self.end])+b''.join(self.added)+bytes(b[self.end:])

PLAYER='core/game/node/entity/player/Player'
PL='L'+PLAYER+';'
INTERF='core/game/node/entity/player/link/InterfaceManager'
LOC='core/game/world/map/Location'
LUNAR='content/global/skill/magic/lunar/LunarListeners'
CHOICE='content/global/handlers/iface/TeleotherInterface$defineInterfaceListeners$1'
HOME='content/global/skill/magic/HomeTeleportHelperKt$homeTeleport$1'
def lunar_fix(raw):
 a=Native(raw,'b0b20c93d77acb807fff36154e3f021798f44210eb0b6d6bde18866be014ad76')
 # Start the caster teleport before making the recipient list. Keep the native
 # send path, XP and rune cost. Only success reaches getLocalPlayers.
 single=a.code('sendTeleport')
 assert len(single)==39 and single[12]==0x99 and single[38]==0xb1
 group=a.code('sendGroupTeleport')
 assert bytes(group[:8])==bytes.fromhex('2bc0017c04b80274') and len(group)==168
 cast=bytes(single[:12])+jump(0x99,32)+bytes(single[15:38])
 cast+=b'\x2b\x04'+call(628)+b'\xb0'
 assert len(cast)==44
 cast+=call(a.m('java/util/Collections','emptyList','()Ljava/util/List;'))+b'\xb0'
 method=a.add('sendGroupIfAllowed','(L'+LUNAR+';'+PL+'DL'+LOC+';)Ljava/util/List;',8,5,cast,[44])
 group[:8]=b'\x2a\x2b\x28\x19\x05'+call(method)
 group[159:167]=bytes(8)
 # Keep an existing dialog or invitation intact and never replace a pending choice.
 body=b'\x2a'+virt(a.m(PLAYER,'getInterfaceManager','()L'+INTERF+';'))+virt(a.m(INTERF,'isOpened','()Z'))+jump(0x9a,11)+b'\x2a'+bytes(group[81:87])+b'\xac\x03\xac'
 assert len(body)==20
 allow=a.add('canReceiveGroup','('+PL+')Z',1,1,body,[18])
 group[81:87]=call(allow)+bytes(3)
 return a.tobytes()
def home_fix(raw):
 a=Native(raw,'71aaaae53eb45d1386d1a681d24bd6a0279b6082a3533f1844f860e78fad60ac')
 # The eighteen-tick home animation can outlive a combat or zone change.
 # Keep the normal event only when the destination is actually applied.
 main=a.code('invoke')
 assert bytes(main[:6])==bytes.fromhex('1b1012a0003e')
 zone='core/game/world/map/zone/ZoneMonitor'
 guard=bytes(main[6:10])+virt(a.m(PLAYER,'getZoneMonitor','()L'+zone+';'))+b'\x03\x01'+virt(a.m(zone,'teleport','(ILcore/game/node/Node;)Z'))
 body=guard+jump(0x99,48)+bytes(main[6:51])+b'\xb1'
 complete=a.add('finishHomeIfAllowed','(L'+HOME+';)V',12,1,body,[len(body)-1])
 main[6:51]=b'\x2a'+call(complete)+bytes(41)
 return a.tobytes()
def choice_fix(raw):
 a=Native(raw,'9553c5a2e9ef06fd019f08daf1c15938675e58c9b10d1b8c4153f32a546ff07b')
 # A choice is valid only for a live prompt, an opted-in player, and a
 # real pending location. Clear the pending location on both responses.
 settings='core/game/node/entity/player/link/Settings'
 prompt=a.m(INTERF,'hasMainComponent','(I)Z')
 getsettings=a.m(PLAYER,'getSettings','()L'+settings+';')
 aid=a.m(settings,'isAcceptAid','()Z')
 clear=a.m(PLAYER,'removeAttribute','(Ljava/lang/String;)V')
 res=bytearray();branches=[]
 def check(b,op=0x99):
  res.extend(b);branches.append(len(res));res.extend(bytes([op,0,0]))
 check(b'\x2a'+virt(79)+b'\x11\x01\x46'+virt(prompt))
 check(b'\x1b\x08',0xa0)
 check(b'\x2a'+virt(getsettings)+virt(aid))
 value=b'\x2a\x12\x26\x01'+virt(46)
 check(value+b'\xc1'+us(48))
 res.extend(b'\x2a'+virt(36)+value+b'\xc0'+us(48)+static(54)+virt(60)+b'\xac')
 no=len(res)
 for q in branches:res[q+1:q+3]=us(no-q)
 res.extend(b'\x03\xac')
 safe=a.add('resolveInvitation','('+PL+'I)Z',4,2,res,[no])
 main=a.code('invoke')
 assert len(main)==77 and main[46]==0x99
 core=b'\x2b\x15\x04'+call(safe)+b'\x2b\x12\x26'+virt(clear)
 main[12:46]=core+bytes(34-len(core))
 return a.tobytes()
ZONE='core/game/world/map/zone/ZoneMonitor'
def zone_fix(raw):
 a=Native(raw,'cca6a3da05659494ea4918e6a32ed35c39dd785ff59075f03e9940cb89af3543')
 # Only an actual, whitelisted item can claim the mid-Wilderness exception.
 # The location-only manager overload passes a null node. Fail closed.
 old=a.code('canTeleportByJewellery')
 assert bytes(old[8:15])==bytes.fromhex('2cb60028b60029')
 item=a.cls('core/game/node/item/Item')
 body=b'\x2a\xc1'+us(item)+jump(0x99,11)+b'\x2a\xc0'+us(item)+virt(41)+b'\xac\x02\xac'
 get_id=a.add('suppliedItemId','(Lcore/game/node/Node;)I',1,1,body,[15])
 old[8:15]=b'\x2c'+call(get_id)+bytes(3)
 return a.tobytes()
def patch(entries):
 for klass,func in ((LUNAR,lunar_fix),(HOME,home_fix),(CHOICE,choice_fix),(ZONE,zone_fix)):
  path=klass+'.class'
  entries[path]=func(entries[path])
if __name__=='__main__':
 import zipfile,shutil
 dest=Path('Lab/game/server.jar')
 orig=Path('original.jar')
 if not orig.exists():
  assert hashlib.sha256(dest.read_bytes()).hexdigest()=='3253d6934048ba5bea1952f9f17918163b719cf1ebe3a8c7179801ff6fbb3147'
  shutil.copyfile(dest,orig)
 with zipfile.ZipFile(orig) as src:
  entries={k+'.class':src.read(k+'.class') for k in (LUNAR,HOME,CHOICE,ZONE)}
  patch(entries)
  with zipfile.ZipFile(dest,'w') as out:
   for name in src.namelist():
    out.writestr(name,entries[name] if name in entries else src.read(name),compress_type=zipfile.ZIP_STORED)
  for k,data in entries.items():print(k,hashlib.sha256(data).hexdigest())

