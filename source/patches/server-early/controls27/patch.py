"""V10.7 UI integration. Preserve bank, PIN, assistance and kept-item calculations."""
from pathlib import Path
from hashlib import sha256
from runpy import run_path
m=run_path(str(Path(__file__).resolve().parents[1]/'tab24/patch.py'))
Mod,u=m['Mod'],m['u']
H='content/global/dialogue/BankHelpDialogue'
E='content/global/handlers/iface/tabs/EquipmentTabInterface$defineInterfaceListeners$2'
B='content/global/handlers/npc/BankerNPC$BankerDialogueLabellerFile'
P='core/game/node/entity/player/Player'
D='core/game/dialogue/DialogueLabeller'
F='core/game/dialogue/FacialExpression'
A='core/api/ContentAPIKt'
V='(L'+P+';)V'
S='Ljava/lang/String;'
M='core/game/system/MoneyPouch'
IM='core/game/node/entity/player/link/InterfaceManager'
sha={H:'7C721021D67FB6BC05A421E22EE7789339CF1E12F9199D260FF6086D32165773',
     E:'11A25F673B03531D4D3604E331B4F23C2B3B9838DB5CCF635ECD8577C401D929',
     B:'F422F4EB836908B8512CDCFA3A3F18B4BDEF3E3C2D58287DDC5A80CD49226B00'}
def edit(c,method,n,raw,new):
 a,_,old=c.codes[method]
 assert old[n:n+len(raw)]==raw and len(raw)==len(new)
 c.mods.append((a+14+n,a+14+n+len(new),new))
def patch(entries):
 for k,v in sha.items():
  key=k+'.class'
  b=entries[key]
  assert sha256(b).hexdigest().upper()==v,k
  c=Mod(b);call=c.call
  if k==H:
   # Leave native handling of bank actions intact. Only replace the initial choices.
   a,_,_=c.codes['handle']
   assert b[a-8:a]==bytes.fromhex('0001000b000c0001')
   c.mods.append((a-6,a-4,u(c.utf('bankAction27'))))
   def show(names,stage,title):
    ops=['2a',bytes([3+len(names)]),'bd0012']
    for i,n in enumerate(names):ops+=['59',bytes([3+i]),'13',c.string(n),'53']
    return ops+['13',c.string(title),'b6',call(H,'options','([Ljava/lang/String;Ljava/lang/String;)V'),'2a10',bytes([stage]),'b60026b1']
   def eq(stage,branch):return ['2ab6001010',bytes([stage]),(0x9f,branch)]
   c.method('handle','(II)V',[
    *eq(0,'bank'),*eq(1,'bankaction'),*eq(80,'equip'),*eq(81,'equipaction'),'b1',
    'bank:',*show(['Check Bank Value','Banking Assistance','Money pouch','Close'],1,'Bank help'),
    'bankaction:','1c06',(0x9f,'bankpouch'),'1c07',(0x9f,'cancel'),
    '2a1b1cb6',call(H,'bankAction27','(II)V'),'b1',
    'bankpouch:','2ab6002d2ab6002ab60033b6',call('core/game/container/impl/BankContainer','isOpen','()Z'),(0x99,'done'),
    '2ab6002ab6',call(P,'getInterfaceManager','()L'+IM+';'),'b6',call(IM,'close','()Z'),(0x99,'done'),(0xa7,'open'),
    'equip:',*show(['Items kept on death','Money pouch','Close'],81,'Worn equipment'),
    'equipaction:','1c04',(0x9f,'kept'),'1c05',(0xa0,'cancel'),'2ab6002d',
    'open:','2ab6002ab8',call(M,'open',V),'b1',
    'kept:','2ab6002d2ab6002a1066b8005fb1',
    'cancel:','2ab6002d','done:','b1'],acc=1)
   # Use a separate file instance per click. Never assign session flags to the player.
   ob=c.add(b'\x07'+u(c.utf('java/lang/Object')))
   c.method('showEquipment27',V,['2abb000259b7',call(H,'<init>','()V'),'591050b6002603bd',ob,
       'b8',call(A,'openDialogue','(L'+P+';Ljava/lang/Object;[Ljava/lang/Object;)V'),'b1'],acc=9,local=1)
  elif k==E:
   # Component 387 button 52 previously opened interface 102. Do not change 28 or 55.
   old=c.codes['invoke'][2][85:91]
   assert old[:4]==bytes.fromhex('2b1066b8')
   edit(c,'invoke',85,old,b'\x2b\xb8'+u(call(H,'showEquipment27',V))+b'\0\0')
  else:
   # The Talk-to menu already has eleven potential choices, of which up to five
   # are shown at a time. Preserve all native entries, including special bankers.
   # Count the visible choices only at the active menu, using its own read-only
   # NPC/secondary-bank predicates, and append one choice only if there is space.
   sig='(L'+D+';[Lcore/game/dialogue/DialogueOption;Ljava/lang/String;ZILjava/lang/Object;)V'
   edit(c,'addConversation',680,bytes.fromhex('b800c1'),b'\xb8'+u(call(B,'main27',sig)))
   opt='core/game/dialogue/DialogueOption'; arr='[L'+opt+';'
   def cls(x):return c.add(b'\x07'+u(c.utf(x)))
   def member(tag,owner,name,desc):
    t=c.add(b'\x0c'+u(c.utf(name))+u(c.utf(desc)))
    return c.add(bytes([tag])+u(cls(owner))+u(t))
   face=member(9,F,'NEUTRAL','L'+F+';')
   fn='kotlin/jvm/functions/Function2'
   invoke=member(11,fn,'invoke','(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;')
   at=member(11,'java/util/List','get','(I)Ljava/lang/Object;')
   size=member(11,'java/util/List','size','()I')
   ctor=call(opt,'<init>','('+S*3+'L'+F+';ZLkotlin/jvm/functions/Function2;)V')
   pred=call(opt,'getOptionIf','()L'+fn+';')
   room='(L'+D+';'+arr+'II)Z'
   count=call(B,'room27',room)
   c.method('room27',room,['1d',(0x9e,'full'),'1c2bbe',(0xa2,'space'),
       '2b1c32b6',pred,(0xc6,'visible'),'2b1c32b6',pred,'2ab6',call(D,'getPlayer','()L'+P+';'),
       '2ab6',call(D,'getNpc','()Lcore/game/node/entity/npc/NPC;'),'b9',invoke,'0300c0',cls('java/lang/Boolean'),
       'b6',call('java/lang/Boolean','booleanValue','()Z'),(0x99,'next'),
       'visible:','8403ff','next:','2a2b1c04601db8',count,'ac','full:','03ac','space:','04ac'],acc=10,local=4)
   label='Open my money pouch.'
   c.method('main27',sig,[
       '2ab6',call(D,'getStage','()I'),'2ab6',call(D,'getDialogueCounter','()I'),(0xa0,'original'),
       '2ab6',call(D,'getJumpTo','()Ljava/lang/Integer;'),(0xc7,'original'),
       '2a2b0308b8',count,(0x99,'original'),
       '2b2bbe0460b8',call('java/util/Arrays','copyOf','([Ljava/lang/Object;I)[Ljava/lang/Object;'),
       'c0',cls(arr),'4cbb00665913',c.string('nowhere'),'13',c.string(label),'59b2',face,'0401b7',ctor,
       '3a062b2bbe0464190653','original:','2a2b2c1d15041905b800c1b1'],acc=10,local=7)
   # Confirm this is our own selection in the current main menu, not an
   # identically numbered choice on a quest-specific follow-up page.
   filtered=call(D,'getFilteredOptions','()Ljava/util/List;')
   c.method('handle','(II)V',['1c',(0x9e,'std'),
     '2ab6',call(D,'getStage','()I'),'b8',call('java/lang/Integer','valueOf','(I)Ljava/lang/Integer;'),
     '2ab6',call(D,'getLabelStageMap','()Ljava/util/HashMap;'),'13',c.string('main options'),
     'b6',call('java/util/HashMap','get','(Ljava/lang/Object;)Ljava/lang/Object;'),
     'b6',call('java/lang/Integer','equals','(Ljava/lang/Object;)Z'),(0x99,'std'),
     '2ab6',filtered,'b9',size,'01001c',(0xa0,'std'),
     '2ab6',filtered,'1c0464b9',at,'0200c00066b6',call(opt,'getOption','()'+S),
     '13',c.string(label),'b6',call('java/lang/String','equals','(Ljava/lang/Object;)Z'),(0x99,'std'),
     '2ab6',call(D,'getPlayer','()L'+P+';'),'2ab6',call(D,'end','()V'),'b8',call(M,'open',V),'b1',
     'std:','2a1b1cb7',call(D,'handle','(II)V'),'b1'],acc=1)
  entries[key]=c.emit()
 _packet(entries)

def _packet(entries):
 # Bind the transient menu callback to the exact chatbox instance and the
 # packet's interface. Checking before the original close is essential. Closing
 # the chatbox otherwise loses the distinction between a live and stale page.
 cls='core/net/packet/PacketProcessor'
 key=cls+'.class'
 b=entries[key]
 assert sha256(b).hexdigest().upper()=='400629244D1F48A96FCAD6F0FD9B76FD632C2C6DC2CD203F81159B8B1D4AF8DF'
 c=Mod(b)
 pkt='core/net/packet/in/Packet'
 reply=pkt+'$ContinueOption'
 obj='Ljava/lang/Object;'
 start='(L'+pkt+';)Z'
 chk='(L'+P+';L'+reply+';'+obj+obj+')Z'
 # process() has already selected Packet$ContinueOption and excluded native
 # Dialogues. Keep its return flag, branches, exception table and stack maps.
 edit(c,'process',2465,bytes.fromhex('2db8084c'),b'\x2b\xb8'+u(c.call(cls,'closeForReply27',start)))
 def ref(x):return c.add(b'\x07'+u(c.utf(x)))
 def listmethod(name,sig):
  desc=c.add(b'\x0c'+u(c.utf(name))+u(c.utf(sig)))
  return c.add(b'\x0b'+u(ref('java/util/List'))+u(desc))
 a=c.string('pouch27:action');w=c.string('pouch27:window')
 c.method('closeForReply27',start,['2ac0',911,'b6',912,'4c',
    '2b2ac0',911,'2b13',a,'b6',1564,'2b13',w,'b6',1564,'b8',c.call(cls,'currentReply27',chk),'ac'],acc=10,local=2)
 actions=['2ab6',942,'b6',952]
 clear=['2a13',a,'b6',472,'2a13',w,'b6',472]
 remove=[*actions,'2cb9',listmethod('remove','('+obj+')Z'),'020057']
 c.method('currentReply27',chk,[
   '2c',(0xc6,'ordinary'),
   *actions,'b9',listmethod('isEmpty','()Z'),'0100',(0x9a,'unrelated'),
   *actions,'03b9',listmethod('get','(I)'+obj),'02002c',(0xa6,'unrelated'),
   '2d',(0xc6,'closed'),'2ab6',653,'b6',1504,'2d',(0xa6,'closed'),
   # Main pouch and transfer screens use 224 + 2*choiceCount and children 2..count+1.
   '2bb6',920,'2dc0',ref('core/game/component/Component'),'b6',1632,(0xa0,'ignore'),
   '2bb6',927,'05',(0xa1,'ignore'),
   '2bb6',927,'2bb6',920,'1100e064056c0460',(0xa3,'ignore'),(0xa7,'ordinary'),
   'closed:',*remove,*clear,'ignore:','03ac',
   # Another queued action has priority. Remove only a stale pouch callback
   # and continue through the unchanged trade/ordinary reply handler.
   'unrelated:',*remove,*clear,
   'ordinary:','2ab8',2124,'ac'],acc=10,local=4)
 entries[key]=c.emit()

