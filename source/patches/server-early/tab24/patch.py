"""Native V10.3 home-teleport dispatch. Only pinned upstream method bodies are replaced."""
import hashlib,struct
u=lambda n:struct.pack('>H',n)
i4=lambda n:struct.pack('>I',n)
u2=lambda d,n:int.from_bytes(d[n:n+2],'big')
u4=lambda d,n:int.from_bytes(d[n:n+4],'big')
P='core/game/node/entity/player/Player'
H='content/global/skill/construction/HouseManager'
Z='content/global/skill/construction/HouseZone'
A='content/global/handlers/item/HouseTeleTabOptionListener$defineListeners$1'
M='content/global/skill/magic/modern/ModernListeners'
T='core/game/node/entity/player/link/TeleportManager$TeleportType'
R='core/game/world/map/'
D=R+'build/DynamicRegion'
F='core/api/ContentAPIKt'
V='(L'+P+';)V'
SEND='(L'+P+';L'+T+';)Z'
SHA={H:'3D67B3D083C20BD1E8DF23439175AEC858C6BAEA891275DE9BD04034FE43B15A',
 Z:'BECF6C45A02C6004E2709CF41D1DA10866D475AD8377CA631A77881D4E28A895',
 A:'1889662A27AEAFABD15CFA99B65E83EFE3FF8AA3EB8A99FF6A81A92322FA409D',
 M:'40C3C28B9A3F539E39759E999E14D83C2B198129CB2CFCDAE7CDA6443AD74E5C'}

class Mod:
 def __init__(self,raw):
  self.r=raw;self.n=u2(raw,8);j=1;p=10;self.pool={};self.utf8={}
  while j<self.n:
   tag=raw[p];p+=1
   if tag==1:
    l=u2(raw,p);p+=2;self.utf8[j]=raw[p:p+l];p+=l
   else:p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[tag]
   j+=1+int(tag in (5,6))
  self.end=p;self.tail=b'';self.added=[];self.mods=[];self.codes={}
  p+=8+2*u2(raw,p+6)
  for phase in range(2):
   if phase:self.mc=p
   count=u2(raw,p);p+=2
   for _ in range(count):
    method=self.utf8[u2(raw,p+2)].decode();size=u2(raw,p+6);p+=8
    for k in range(size):
     end=p+6+u4(raw,p+2)
     if phase and self.utf8[u2(raw,p)]==b'Code' and method not in self.codes:self.codes[method]=(p,end,raw[p+14:p+14+u4(raw,p+10)])
     p=end
  self.finish=p
 def add(self,v):
  if v in self.pool:return self.pool[v]
  n=self.n;self.n+=1;self.tail+=v;self.pool[v]=n;return n
 def utf(self,s):
  b=s.encode('ascii');return self.add(b'\x01'+u(len(b))+b)
 def string(self,s):return self.add(b'\x08'+u(self.utf(s)))
 def call(self,cl,n,d):
  typ=self.add(b'\x07'+u(self.utf(cl)));desc=self.add(b'\x0c'+u(self.utf(n))+u(self.utf(d)))
  return self.add(b'\x0a'+u(typ)+u(desc))
 def code(self,items,local=3):
  b=bytearray();fix=[];labels={}
  for a in items:
   if isinstance(a,bytes):b+=a
   elif isinstance(a,str):
    if a.endswith(':'):labels[a[:-1]]=len(b)
    else:b+=bytes.fromhex(a)
   elif isinstance(a,int):b+=u(a)
   else:fix.append((len(b),a[1]));b+=bytes([a[0],0,0])
  for pos,n in fix:struct.pack_into('>h',b,pos+1,labels[n]-pos)
  frames=sorted(set(labels.values()));prev=-1;sm=u(len(frames))
  for pos in frames:
   offset=pos-prev-1;sm+=bytes([offset]) if offset<=63 else b'\xfb'+u(offset);prev=pos
  data=u(8)+u(local)+i4(len(b))+b+u(0)+u(1)+u(self.utf('StackMapTable'))+i4(len(sm))+sm
  return u(self.utf('Code'))+i4(len(data))+data
 def replace(self,method,items,local=3):
  a,z,_=self.codes[method];self.mods.append((a,z,self.code(items,local)))
 def method(self,name,sig,items,acc=2,local=3):
  self.added.append(u(acc)+u(self.utf(name))+u(self.utf(sig))+u(1)+self.code(items,local))
 def emit(self):
  raw=self.r
  raw=raw[:self.finish]+b''.join(self.added)+raw[self.finish:]
  for p,q,b in sorted(self.mods,reverse=True):raw=raw[:p]+b+raw[q:]
  return raw[:8]+u(self.n)+raw[10:self.end]+self.tail+raw[self.end:self.mc]+u(u2(raw,self.mc)+len(self.added))+raw[self.mc+2:]
def transform(cl,raw):
 assert hashlib.sha256(raw).hexdigest().upper()==SHA[cl],cl
 c=Mod(raw);call=c.call
 if cl==A:
  old=c.codes['invoke'][2];assert len(old)==146
  # Keep Kotlin null checks, inventory validation, and one-item removal.
  c.replace('invoke',[old[:12],old[58:69],(0x99,'done'),'2bb600212bb20061b6',call(H,'sendHome24',SEND),(0x99,'done'),old[112:132],'done:',old[141:]])
 elif cl==M:
  old=c.codes['attemptHouseTeleport'][2];assert len(old)==121
  # No runes or XP until the teleporter accepts. Clear stale rune plans on denial.
  c.replace('attemptHouseTeleport',['2bb602452bb20226b6',call(H,'sendHome24',SEND),(0x99,'reject'),old[95:],'reject:',old[7:14],'b1'],2)
 elif cl==H:
  send=call(P,'sendMessage','(Ljava/lang/String;)V')
  def deny(msg):return ['2b13',c.string(msg),'b6',send,'03ac']
  c.method('sendHome24',SEND,['2ab6',call(H,'hasHouse','()Z'),(0x9a,'owned'),*deny('You need a house before you can teleport there.'),
   'owned:','2bb6',call(P,'isTeleBlocked','()Z'),(0x99,'available'),*deny('A magical force prevents you from teleporting.'),
   'available:','2bb6',call(P,'isTeleporting','()Z'),(0x99,'idle'),'03ac',
   'idle:','2ab6002e',(0x99,'unloaded'),'2a2b2cb7',call(H,'queueHome24',SEND),'ac',
   'unloaded:','2a03b5002d2ab6002f572a2b2cb7',call(H,'queueHome24',SEND),(0x99,'discard'),'04ac',
   'discard:','2a2ab40035b7',call(H,'discardHome24','(L'+D+';)V'),'2a01b500352ab6',call(H,'hasDungeon','()Z'),(0x99,'failed'),
   '2a2ab40069b7',call(H,'discardHome24','(L'+D+';)V'),'2a01b50069','failed:','03ac'],acc=1)
  pre=c.codes['preEnter'][2]
  assert pre[25:45].hex()=='2b12302ab600312b12322ab40003b60033b60031'
  # Publish poh_entry and the saved return point only after a permit.
  c.method('queueHome24',SEND,['2ab60038',(0xc7,'target'),*deny('Your house needs a garden portal before you can teleport there.'),
   'target:','2b2ab600382cb8',call(F,'teleport','(Lcore/game/node/entity/Entity;Lcore/game/world/map/Location;L'+T+';)Z'),(0x9a,'sent'),'03ac',
   'sent:',pre[25:45],'2a2b2ab4002db6003f04ac'])
  # A rejected fresh reservation was never visited. Do not dispose a loaded house.
  c.method('discardHome24','(L'+D+';)V',['2b',(0xc6,'done'),'2ab400082bb6',call(D,'getId','()I'),'b6',call(Z,'unregisterRegion','(I)V'),
   '2bb6',call(D,'getId','()I'),'b8',call(R+'RegionManager','removeRegion','(I)V'),'2bb6',call(D,'flagInactive','()Z'),'57','done:','b1'],local=2)
 elif cl==Z:
  # Leave existing guest cleanup intact. Remove only this visit's entry,
  # never the next host's context on a direct house-to-house transfer.
  at,_,body=c.codes['leave'];assert body[190:196].hex()=='2d1214b80107' and body[215:221].hex()=='2d1229b8002a'
  entry=c.string('poh_entry');get=call(P,'getAttribute','(Ljava/lang/String;)Ljava/lang/Object;')
  c.method('endVisit24',V,['2b1214b801072b13',entry,'b6',get,'2ab40007',(0xa6,'done'),'2b13',entry,'b8002a','done:','b1'],local=2)
  c.method('endReturn24',V,['2b13',entry,'b6',get,(0xc7,'done'),'2b',body[216:221],'done:','b1'],local=2)
  for off,name in [(190,'endVisit24'),(215,'endReturn24')]:
   p=at+14+off;c.mods.append((p,p+6,b'\x2a\x2d\xb7'+u(call(Z,name,V))+b'\x00'))
 return c.emit()
def patch(entries):
 for cl in SHA:
  path=cl+'.class'
  entries[path]=transform(cl,entries[path])

