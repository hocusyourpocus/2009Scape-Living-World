"""Player inventory charm caps for the installed Living World V10.9 build."""
from pathlib import Path
import runpy, hashlib
base=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))
Mod,u,i4,u2,u4=(base[k] for k in ('Mod','u','i4','u2','u4'))
D='core/cache/def/impl/ItemDefinition'
C='core/game/container/Container'
R='core/game/container/impl/InventoryListener'
P='core/game/node/entity/player/Player'
I='core/game/node/item/Item'
item='L'+I+';'
cont='L'+C+';'
player='L'+P+';'
sha={D:'3EFF68AA9627D1562CB44A9EA29C64AA58F93A072709B84AD63822BD38F4436B',
     C:'699AD6DB40F5B3AD0AF8D4BDBE5726A23A8AE47767A7F142697EA0303519C021'}
def patch(entries):
 for cls in (D,C):
  source=entries[cls+'.class']
  assert hashlib.sha256(source).hexdigest().upper()==sha[cls],cls
  c=Mod(source)
  if cls==D:
   # Keep the original stack flag + noted-item behavior. The non-recipe quest
   # gold charm (12527) and snake charm (4605) are intentionally outside.
   c.method('pouchCharm29','(I)Z',['1a11',12158,(0xa1,'no'),'1a11',12168,(0xa3,'no'),'04ac','no:','03ac'],9,1)
   c.replace('isStackable',['2ab40038',(0x9a,'yes'),'2ab4000b',(0x99,'yes'),'2ab40029b8',c.call(D,'pouchCharm29','(I)Z'),'ac','yes:','04ac'],1)
   entries[cls+'.class']=c.emit()
   continue
  # Locate overloads so native non-charm behavior and bank, shop, and
  # trade-container capacity remain unchanged.
  table={};p=c.mc+2
  for j in range(u2(source,c.mc)):
   key=tuple(c.utf8[u2(source,p+k)].decode() for k in (2,4))
   start=p;length=u2(source,p+6);p+=8
   for x in range(length):
    if c.utf8[u2(source,p)]==b'Code': table[key]=(start,p+14)
    p+=6+u4(source,p+2)
  def wrap(name,desc):
   off,_=table[name,desc]
   renamed='native'+name[0].upper()+name[1:]+'29'
   c.mods.append((off,off+4,u(2)+u(c.utf(renamed))))
   return c.call(C,renamed,desc)
  cap=c.add(b'\x03'+i4(1000000))
  charm=c.call(D,'pouchCharm29','(I)Z')
  owner=c.call(R,'svc27Owner','('+cont+')'+player)
  amount=c.call(I,'getAmount','()I')
  ident=c.call(I,'getId','()I')
  sig='('+item+')I'
  native=wrap('getMaximumAdd',sig)
  c.method('getMaximumAdd',sig,[
    '2bb6',ident,'b8',charm,(0x99,'original'),'2ab8',owner,(0xc6,'original'),
    '2a2bb7',native,'13',cap,'2a2bb6005e64b8',c.call('java/lang/Math','min','(II)I'),'03b8',c.call('java/lang/Math','max','(II)I'),'ac',
    'original:','2a2bb7',native,'ac'],1,2)
  # Native direct add silently truncated the amount yet returned true.
  # Buy and withdraw already query room and explicitly resize their amounts.
  # Reject oversized unprepared adds as a whole so their caller can recover.
  sig='('+cont+item+')I'
  c.method('checkedRoom29',sig,[
    '2bb6',ident,'b8',charm,(0x99,'original'),'2ab8',owner,(0xc6,'original'),
    '2bb6',amount,(0x9e,'no'),'2bb6',amount,'2a2bb60023',(0xa3,'no'),
    'original:','2a2bb60023ac','no:','03ac'],10,2)
  _,off=table['add','('+item+'ZI)Z'];off+=7
  assert source[off:off+3]==bytes.fromhex('b60023')
  c.mods.append((off,off+3,b'\xb8'+u(c.call(C,'checkedRoom29',sig))))
  # Aggregate duplicate charms in a batch before the first item moves.
  # Otherwise an exchange or reward with multiple entries can pass the
  # temporary, listener-free container's precheck and then partially transfer.
  # Subtract from remaining room, rather than summing potentially huge amounts.
  group='(['+item+'III)Z'
  c.method('fitsGroup29',group,[
    'loop:','1d2abe',(0xa2,'ok'),'2a1d32',(0xc6,'next'),
    '2a1d32b6',ident,'1b',(0xa0,'next'),
    '2a1d32b6',amount,(0x9e,'no'),'2a1d32b6',amount,'1c',(0xa3,'no'),
    '1c2a1d32b6',amount,'643d','next:','840301',(0xa7,'loop'),
    'ok:','04ac','no:','03ac'],10,4)
  batch='('+cont+'['+item+'I)Z'
  c.method('fitsCharms29',batch,[
    'loop:','1c2bbe',(0xa2,'ok'),'2b1c32',(0xc6,'next'),
    '2b1c32b6',ident,'b8',charm,(0x99,'next'),'2ab8',owner,(0xc6,'ok'),
    '2b2b1c32b6',ident,'2a2b1c32b6002303b8',c.call(C,'fitsGroup29',group),(0x99,'no'),
    'next:','840201',(0xa7,'loop'),'ok:','04ac','no:','03ac'],10,3)
  for name,desc,acc in [('add','(['+item+')Z',129),('hasSpaceFor','(['+item+')Z',129),
                        ('hasSpaceFor','('+cont+')Z',1)]:
   c.method(name,desc,['2b',(0xc6,'native'),'2a2b','b4000e' if desc[1]!='[' else '',
      '03b8',c.call(C,'fitsCharms29',batch),(0x9a,'native'),'03ac',
      'native:','2a2bb7',wrap(name,desc),'ac'],acc,2)
  # V10.9 serialized the seven secondary charms in individual bag slots.
  # Coalesce them into the earliest occupied slot after native save parsing.
  # Preserve all legacy balances (including a prior above-cap single stack).
  merge='('+cont+'I'+item+item+')V'
  c.method('mergeCharm29',merge,[
    '2c2d',(0xa5,'done'),'2db6',amount,'125d2cb6',amount,'64',(0xa3,'done'),
    '2d2db6',amount,'2cb6',amount,'60b60025','2ab4000e1b0153','done:','b1'],10,4)
  scan='('+cont+'I)V'
  c.method('mergeSlots29',scan,[
    'loop:','1b2ab4000ebe',(0xa2,'done'),'2ab4000e1b32',(0xc6,'next'),
    '2ab4000e1b32b6',ident,'b8',charm,(0x99,'next'),
    '2a1b2ab4000e1b322a2ab4000e1b32b6',c.call(C,'get','('+item+')'+item),'b8',c.call(C,'mergeCharm29',merge),
    'next:','840101',(0xa7,'loop'),'done:','b1'],10,2)
  sig='(Lorg/json/simple/JSONArray;)V'
  c.method('parse',sig,['2a2bb7',wrap('parse',sig),'2ab8',owner,(0xc6,'done'),'2a03b8',c.call(C,'mergeSlots29',scan),'done:','b1'],1,2)
  entries[cls+'.class']=c.emit()
if __name__=='__main__':
 import zipfile
 root=Path(__file__).resolve().parent
 with zipfile.ZipFile(root.parent/'zip28/Source/V10.9.jar') as jar:
  data={k+'.class':jar.read(k+'.class') for k in sha}
 patch(data)
 for name,out in data.items():
  file=root/'classes'/name;file.parent.mkdir(parents=True,exist_ok=True);file.write_bytes(out)
  print(name,len(out),hashlib.sha256(out).hexdigest())
