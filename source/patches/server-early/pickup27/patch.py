from pathlib import Path
import hashlib,runpy
mod=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))
Mod=mod['Mod'];u=mod['u']
P='core/game/node/entity/player/Player'
I='core/game/node/item/Item'
G='core/game/node/item/GroundItem'
C='core/game/container/Container'
M='core/game/system/MoneyPouch'
H='core/game/global/action/PickupHandler'
T='content/minigame/mta/TelekineticGrabSpell'
A='content/global/skill/magic/modern/ModernListeners'
R='content/global/skill/thieving/ThievingListeners$defineListeners$1'
B='content/global/skill/thieving/ThievableChestPlugin$Chest'
S='content/global/handlers/scenery/ThievingGuidePlugin'
D='content/minigame/barrows/RewardChest'
W='core/api/utils/WeightBasedTable'
E='core/api/utils/WeightedItem'
sig=lambda t: 'L'+t+';'
p,i,g,c,w,e=map(sig,(P,I,G,C,W,E))
PI='('+p+i+')Z'
PII='('+p+i+i+')Z'
ROOM='('+p+')I'
GIVE='('+p+'ILjava/lang/String;)Z'
TABLE='('+w+p+')Z'
TELE='('+p+g+g+')Z'
SHA={
 H:'2B29FB662AF6E7EA0118B5D63E0966C8D8213A689E766241B5A40F9D22578118',
 R:'6BD587675CD978E5D60322DBE5A18FD5317A4FEB4EC513DE69B5AB6EBA63BE51',
 S:'F3AED216D6364C255C1FA86F1316DD0BCAD9A64142578D09F62F5D1721B54D46',
 D:'28E39D0F2367131A96BD2979BA74A026C8ED743A52A452E608C24D7F80AED703',
 B+'$1':'3617995143CB0D3DC67436E3E132648733668EE025BE75BC67120DE8797E797E',
 B:'D57345C1E7B96C8B0336DCA5F84E2E623A568F516B5C67154D68C502F56EA9CD',
 T+'$1':'2C8F13E99F2FB2EC691CD6FFB472D24C24B9ADC65E1B0AC33379A5FFA3C9DD80',
 T:'2DB9300EEB4B1F7E64897EF859865630304AAC2FB9581C9FDB4C8E2A063D3169',
 A:'151B8CA8EF047D4752F528304EB1C479E5D0D1011A1A1A865F3D8AA2635AF15B'
}
def fixed(d,name,lo,hi,*ops):
 a,_,old=d.codes[name];data=b''.join(bytes.fromhex(b) if isinstance(b,str) else u(b) if isinstance(b,int) else b for b in ops)
 assert 0<=lo<hi<=len(old) and len(data)<=hi-lo
 d.mods.append((a+14+lo,a+14+hi,data.ljust(hi-lo,b'\0')))
def update(k,v):
 assert hashlib.sha256(v).hexdigest().upper()==SHA[k],k
 d=Mod(v);call=d.call
 # In-place static call sites leave all original verification frames and catches intact.
 if k==H:
  iid=call(I,'getId','()I');amt=call(I,'getAmount','()I');inv=call(P,'getInventory','()'+c)
  room=call(M,'room',ROOM);give=call(M,'give',GIVE);get=call(C,'getAmount','(I)I')
  add=call(C,'add','('+i+')Z');addOrDrop=call(C,'add','('+i+p+')Z')
  test=['2bb6',iid,'1103e3',(0xa0,'native')]
  d.method('room27',PI,[*test,'2bb6',amt,(0x9e,'no'),'2ab8',room,'2bb6',amt,(0xa1,'no'),
    '04ac','no:','03ac','native:','2ab6',inv,'2bb6',call(C,'hasSpaceFor','('+i+')Z'),'ac'],9,2)
  d.method('loot27',PI,[*test,'2a2bb6',amt,'13',d.string('Pickup'),'b8',give,'ac',
    'native:','2ab6',inv,'2bb6',add,'ac'],9,2)
  fixed(d,'take',140,148,'2a2cb8',call(H,'room27',PI))
  fixed(d,'take',184,192,'2a2cb8',call(H,'loot27',PI))
  # TELEGRAB. Keep the native route, permission, projectile, spell checks and statue behavior.
  # A replacement coin stack on the same tile is not the one authorized at cast time.
  d.method('teleLoot27',TELE,[*test,'2b2c',(0xa6,'no'),'2a2bb6',amt,'13',d.string('Telegrab'),'b8',give,(0x99,'no'),'04ac',
    'no:','2a13',d.string('You could not collect those coins. They remain on the ground.'),'b6',call(P,'sendMessage','(Ljava/lang/String;)V'),'03ac',
    'native:','2ab6',inv,'bb',d.add(b'\x07'+u(d.utf(I))),'592bb6',iid,'2bb6',amt,'2bb6',call(I,'getCharge','()I'),
    'b7',call(I,'<init>','(III)V'),'b6',add,'ac'],9,3)
  # THIEVING. Only bypass a full-pack rejection for a strictly GP-only guaranteed reward.
  # Mixed tables and non-GP loot continue using their original checks.
  guaranteed=call(W,'getGuaranteedItems','()Ljava/util/ArrayList;')
  first=['2ab6',guaranteed,'03b6',call('java/util/ArrayList','get','(I)Ljava/lang/Object;'),'c0',d.add(b'\x07'+u(d.utf(E)))]
  d.method('canSteal27',TABLE,['2ab6',call(W,'size','()I'),(0x9a,'native'),
    '2ab6',guaranteed,'b6',call('java/util/ArrayList','size','()I'),'04',(0xa0,'native'),
    *first,'b6',call(E,'getId','()I'),'1103e3',(0xa0,'native'),
    '2bb8',room,*first,'b6',call(E,'getMaxAmt','()I'),(0xa1,'no'),'04ac','no:','03ac',
    'native:','2a2bb6',call(W,'canRoll','('+p+')Z'),'ac'],9,2)
  for name,ordinary in [('chest27',['2ab6',inv,'2b2ab6',addOrDrop]),('pickpocket27',['2ab6',inv,'2bb6',add])]:
   d.method(name,PI,[*test,'2a2bb6',amt,'13',d.string('Thieving'),'b8',give,(0x9a,'ok'),
    '2b2ab8',call(G+'Manager','create','('+i+p+')'+g),'57','2a13',d.string('You have no space. Your coins fall to the ground.'),'b6',call(P,'sendMessage','(Ljava/lang/String;)V'),'03ac',
    'ok:','04ac','native:',*ordinary,'ac'],9,2)
  # ALCHEMY. Allow for the spell freeing a slot if there is not yet a coin stack.
  # Reject a stale target or insufficient total capacity before awarding XP or charging runes.
  d.method('canAlch27',PII,['2ab6',inv,'2bb6',iid,'b6',get,(0x9e,'no'),
    '2cb6',amt,(0x9e,'yes'),'2ab8',room,'2cb6',amt,(0xa2,'yes'),
    '2bb6',amt,'04',(0xa0,'no'),'2ab6',inv,'1103e3b6',get,(0x9a,'no'),
    'yes:','04ac','no:','03ac'],9,3)
  d.method('payAlch27',PII,['2ab6',inv,'2bb6',call(C,'remove','('+i+')Z'),(0x99,'no'),
    '2cb6',amt,(0x9e,'yes'),'2a2cb6',amt,'13',d.string('Alchemy'),'b8',give,(0x9a,'yes'),
    '2ab6',inv,'2b2ab6',addOrDrop,'57','no:','03ac','yes:','04ac'],9,3)
 if k==T:
  # The spell's usual method uses ContentAPI for non-coins, whose check is retained.
  d.method('spellRoom27',PI,['2bb6',call(I,'getId','()I'),'1103e3',(0xa0,'native'),
    '2a2bb8',call(H,'room27',PI),'ac','native:','2a2bb8',call('core/api/ContentAPIKt','hasSpaceFor',PI),'ac'],9,2)
  fixed(d,'canCast',53,56,'b8',call(T,'spellRoom27',PI))
 if k==T+'$1':
  raw=d.codes['pulse'][2]
  fixed(d,'pulse',174,204,'2b2c',raw[22:26],'b8',call(H,'teleLoot27',TELE),'99',249-183,b'\x00'*15,'a7',223-201)
 if k==B:
  # One GP-only reward can fit even with no physical slots.
  rewards=call(B,'getRewards','()['+i)
  d.method('chestRoom27','('+p+')Z',['2ab6',rewards,'be04',(0xa0,'native'),
    '2ab6',rewards,'0332b6',call(I,'getId','()I'),'1103e3',(0xa0,'native'),
    '2b2ab6',rewards,'0332b8',call(H,'room27',PI),'ac',
    'native:','2bb6',call(P,'getInventory','()'+c),'b6',call(C,'freeSlots','()I'),(0x9e,'full'),'04ac','full:','03ac'],2,2)
  fixed(d,'searchTraps',69,76,'2a2bb7',call(B,'chestRoom27','('+p+')Z'))
 if k==B+'$1':fixed(d,'pulse',124,136,'1904b8',call(H,'chest27',PI))
 if k==S:fixed(d,'addItem',167,175,'1905b8',call(H,'pickpocket27',PI))
 if k==D:
  # Leave the loot preview, chest counter, non-GP contents and native drop-on-overflow intact.
  d.method('barrows27',PI,['2bb6',call(I,'getId','()I'),'1103e3',(0xa0,'native'),
    '2a2bb6',call(I,'getAmount','()I'),'13',d.string('Barrows'),'b8',call(M,'give',GIVE),'ac',
    'native:','2ab6',call(P,'getInventory','()'+c),'2bb6',call(C,'add','('+i+')Z'),'ac'],10,2)
  fixed(d,'reward',394,402,'1905b8',call(D,'barrows27',PI))
 if k==R:
  fixed(d,'invoke',90,93,'b8',call(H,'canSteal27',TABLE))
  fixed(d,'invoke',342,350,'190ab8',call(H,'pickpocket27',PI))
 if k==A:
  raw=d.codes['alchemize'][2]
  fixed(d,'alchemize',123,148,'2b2c1905b8',call(H,'canAlch27',PII))
  # Keep the native creation of exactly one input item, and fail safely on an unexpected transfer failure.
  fixed(d,'alchemize',349,389,'2b',raw[353:365],'1905b8',call(H,'payAlch27',PII),'9a',389-367,b'\x00'*17,'03ac')
 return d.emit()
def patch(entries):
 for key in SHA:entries[key+'.class']=update(key,entries[key+'.class'])
if __name__=='__main__':
 from zipfile import ZipFile
 with ZipFile('../zip26/Source/V10.7.jar') as jar:
  entries={k+'.class':jar.read(k+'.class') for k in SHA}
  patch(entries)
  for k,v in entries.items():Path('mod'+k.split('/')[-1]).write_bytes(v)

