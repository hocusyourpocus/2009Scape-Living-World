"""Pinned V10.9 server hooks. Taverley prices and all-or-nothing infusions."""
from pathlib import Path
import runpy,hashlib,zipfile,struct
ROOT=Path(__file__).resolve().parent
base=runpy.run_path(str(ROOT.parent/'tab24/patch.py'))
Mod=base['Mod']
u=base['u']
C='core/game/container/Container'
CT='core/game/container/ContainerType'
I='core/game/node/item/Item'
P='core/game/node/entity/player/Player'
S='core/game/shops/Shop'
Q='content/global/skill/summoning/SummoningCreator$CreatePulse'
item,bag,pl='L'+I+';','L'+C+';','L'+P+';'
sha={S:'8F2879C48C7567582A87452D905529109ABE21129556F29A04B361903A925CAD',Q:'70512668C2DCB58A6A3BDA69AD43F07D49E006C6B0CDFBD0379DA5C49E8A7AD8'}
# Specific to Pikkupstix. Never change the underlying value, resale or tradeability.
prices={12158:500,12159:700,12160:1000,12163:1500,12161:1200,12162:1800,12164:650,12165:650,12166:650,12167:650,12168:850}
def patch(entries):
 for cls in (S,Q):
  path=cls+'.class';raw=entries[path]
  assert hashlib.sha256(raw).hexdigest().upper()==sha[cls],cls
  m=Mod(raw);call=m.call
  def kind(k):return m.add(b'\x07'+u(m.utf(k)))
  def field(k,n,d):return m.add(b'\x09'+u(kind(k))+u(m.add(b'\x0c'+u(m.utf(n))+u(m.utf(d)))))
  if cls==S:
   old=m.codes['getGPCost'][2]
   assert old.hex()=='2ab403549e00082ab40354ac2a2b1c1db70367ac'
   code=[old[:4],(0x9e,'regular'),old[7:12],'regular:','2ab6',call(S,'getTitle','()Ljava/lang/String;'),'13',m.string("Pikkupstix's Summoning Shop"),'b6',call('java/lang/String','equals','(Ljava/lang/Object;)Z'),(0x99,'fallback')]
   for ident,price in prices.items():
    nxt='next'+str(ident) if ident!=12168 else 'fallback'
    code+=['2bb6',call(I,'getId','()I'),'11',ident,(0xa0,nxt),'11',price,'ac',nxt+':']
   m.replace('getGPCost',code+[old[12:]],4)
  else:
   a,e,old=m.codes['reward']
   assert old[124:144].hex()=='2ab40008b600142ab40002b60013b6002299002b'
   # Feed the simulated inventory and actual inventory into a helper. Verify
   # space after removal so a full inventory also works on the last charge.
   # All branches retain the same locals. The original XP branch is untouched.
   sig='('+pl+bag+'['+item+item+bag+')Z'
   copy=call(C,'copy','('+bag+')V')
   remove=call(C,'remove','(['+item+')Z')
   add=call(C,'add','('+item+')Z')
   msg=call(P,'sendMessage','(Ljava/lang/String;)V')
   m.method('exchange29',sig,[
     '19042bb6',copy,'19042cb6',remove,(0x99,'deny'),
     '19042db6',call(C,'hasSpaceFor','('+item+')Z'),(0x99,'deny'),
     '19042bb6',copy,'2b2cb6',remove,(0x99,'rollback'),
     '2b2db6',call(I,'copy','()'+item),'b6',add,(0x99,'rollback'),'04ac',
     'rollback:','2b1904b6',copy,'2bb6',call(C,'refresh','()V'),
     'deny:','2a13',m.string('You need more inventory space to continue infusing.'),'b6',msg,'03ac'
   ],10,5)
   simple='('+pl+'['+item+item+')Z'
   m.method('infuse29',simple,[
     '2a2ab6',call(P,'getInventory','()'+bag),'2b2cbb',kind(C),'59101cb2',field(CT,'DEFAULT','L'+CT+';'),
     'b7',call(C,'<init>','(IL'+CT+';)V'),'b8',call(Q,'exchange29',sig),'ac'
   ],10,3)
   payload=old[124:128]+old[131:138]+old[144:151]+b'\xb8'+u(call(Q,'infuse29',simple))
   payload+=b'\x99'+u(190-124-len(payload))
   m.mods.append((a+14+124,a+14+164,payload.ljust(40,b'\x00')))
  entries[path]=m.emit()
if __name__=='__main__':
 with zipfile.ZipFile(ROOT.parent/'zip28/Source/V10.9.jar') as z:
  data={k+'.class':z.read(k+'.class') for k in sha}
 patch(data)
 for k,v in data.items():
  out=ROOT/'Lab/extra'/k;out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(v)

