"""Native V10.7 NPC/service payment call sites. Leave generic inventory, bank and trade code alone."""
from pathlib import Path
import runpy
globals().update({k:v for k,v in runpy.run_path(str(Path(__file__).with_name('parse27.py'))).items() if not k.startswith('_')})
OBJ='Ljava/lang/Object;'
LIST='java/util/List'
G='core/game/node/item/GroundItemManager'
gp=bytes.fromhex('1103e3')
categories={
'Construction':'''EstateAgentDialogue HouseServantDialogue HouseRoomChecks BuildRoomDialogue
BuildingUtils BuildingUtils$1 ConstructionInterface SawmillPlankInterface LunarListeners''',
'Repairs':'''BobDialogue ArmourStand$RepairDialogue''',
'Travel':'''SeamanDialoguePlugin TraderCrewmemberDialogue CaptainBarnabyDialogue CaptainBarnabyListener$defineListeners$2
CartConductorDialogue DwarvenFerrymanBackDialogue DwarvenFerrymanForthDialogue CartQuickPay CartTravelDialogue
RugMerchantDialogue TollGateOptionPlugin BorderGuardDialogue CaptainShanksDialogue CustomsOfficerDialogue
ShantayDialogue ShantayOptionPlugin JarvaldDialogue''',
'Activity':'''PartyRoomPlugin$2 CapnIzzyDialogue RangingGuildPlugin$CompetitionJudge BlastFurnaceDoorDialogue
ReggieDialogue CaptainCainDialogue ElnockInquisitorDialogue PestControlActivityPlugin Vinesweeper
SanibochDialogue BarcrawlDialogue SimonTempleton''',
'Quest':'''TheDigSiteListeners$defineListeners$12 LalliDialogue AskeladdenDialogue PoisonSalesman MurderMystery BonzoDialogue grandpaJack NulodionDialogue
RantzDialogue ZogreFleshEatersListeners$defineListeners$27$1 ClockTower CerilCarnilleanDialogue HazeelCult
KhazardBarmanDialogue FightArena SheepHerder OrbonDialogue TheLadyOfTheLake NSListeners$defineListeners$16
RoavarDialogueFile SheepShearer GypsyArisDialogue SirPyrsinDialogue SwapGauntletsHelper$Companion AllFiredUp
OziachDialogue NedDialogue WormbrainDialogue KingRoaldArravDialogue CharlieTheTrampDialogue AvaDialogue
ErnestTheChicken MercenaryDialogue MinecartDriverDialogue BartenderDialogueFile$create$2$2$2$1$1
EblisMirrorsDialogueFile$create$5$1$2$1 EblisMirrorsDialogueFile$create$5$1$1 BartenderDialogueFile$create$2$2$1
PrinceAliRescue PiratesTreasurePlugin SirTiffyCashienDialogueFile$create$4 DoricsQuest SirAmikVarzeDialogue ElunedDialogue IslwynDialogue''',
'Service':'''Skillcape MasterCrafterDialogue MiningSkillCapeDwarfDialogue PikkupstixDialogue ThuroDialogue MartinThwaitDialogue
ThessaliaInterface ReinaldSmithingEmporiumInterface HairDresserInterface GravePurchaseInterface$defineInterfaceListeners$2
WiseOldManDialogue DraynorBankGuard LucyPartyRoomDialoguePlugin ThakkradYakDialogue MawnisBurowgarDialogue JossikDialogue LeonDialogue MathiasFlaconryDialogue
GnomeBarmanDialogueStart$addConversation$2 GnomeBarmanDialogueStart$addConversation$3 GnomeBarmanDialogueStart$addConversation$4
HuntingExpert SilkTradeDialogue SilkMerchantPlugin SeerBartenderDialogue HarryDialogue ArheinDialogue RoavarDialogue
TaxidermistInteraction$TaxidermistTradeDialogue WoodsmanTutorDialogue CandleSellerDialogue DurgokDialogue BarlakDialogue
BaraekDialogue ShilopDialogue RomilyWeaklaxDialogue GertrudeDialogue VarrockCookDialogue BennyDialogue
VarrockEastBartenderDialogue WiloughDialogue VarrockBartenderDialogue ApothecaryDialogue ZaffPlugin$ZaffStaveDialogue$handle$1$1
LeelaDialogue AggieDialogue BrotherJeredDialogue BrotherBordissDialogue WizardTowerPlugin$WizardDialogue KjutDialogue
OrdanDialogueFile BlandebirDialogueFile$addConversation$9$1 BlandebirDialogueFile$addConversation$6$1 BarmaidDialogue
DagaDialogue FlowerGirlDialogue FritzGlassBlowerDialogue JiminuaDialogue$JiminuaUnnoteHandler LuthasDialogue
BrimhavenBartenderDialogue SeravelDialogue AliTheKebabSeller AliTheCarter KarimDialogue PetshopOwnerTaverly
PortSarimBartenderDialogue KlarenseDialogue TenzingDialogue AnjaDialogue WysonTheGardenerDialogue SirReniteeDialogue
MakeOverMageDialogue RisingSunInnBartenderDialogue FarmerPayOptionDialogue TanningProduct GardenerDialoguePlugin
FurClothingInterface MakeOverInterface MysticStaffEnchantInterface$defineInterfaceListeners$1''',
'Reward':'''SkillerTasks StrongHoldOfPlayerSafetyListener$defineListeners$25 StarSpriteDialogue
CrystalChestPlugin CasketListener$defineListeners$1 GCCompletionDialogue MazeInterface$Companion GiftOfPeaceDialogue GrainOfPlentyDialogue BoxOfHealthDialogue FreakUtils DrillDemonUtils$reward$1
QuizMasterDialogueFile$addConversation$4$1 LarryHandler JobManager'''
}
core={'core/game/global/Skillcape.class',
      'core/game/node/entity/combat/graves/GravePurchaseInterface$defineInterfaceListeners$2.class',
      'core/game/node/entity/player/link/skillertasks/SkillerTasks.class'}
strong='StrongHoldOfPlayerSafetyListener$defineListeners$25'
byname={a:k for k,s in categories.items() for a in s.split()}
def patch(entries):
 c=Mod(entries[L+'.class'])
 assert c.codes['<init>'][2].hex()=='2ab700012a2bb50002b1'
 def static(owner,name,desc):return ['b8',c.call(owner,name,desc)]
 def virt(owner,name,desc):return ['b6',c.call(owner,name,desc)]
 def cls(n):return c.add(b'\x07'+u(c.utf(n)))
 def field(a,n,s):return c.add(b'\x09'+u(cls(a))+u(c.add(b'\x0c'+u(c.utf(n))+u(c.utf(s)))))
 def itf(a,n,s,size):
  return ['b9',c.add(b'\x0b'+u(cls(a))+u(c.add(b'\x0c'+u(c.utf(n))+u(c.utf(s))))),bytes([size,0])]
 sigs={};callmap={}
 def method(name,sig,ins,loc=3):
  assert name not in sigs
  sigs[name]=sig;c.method('svc27'+name,sig,ins,9,loc)
 def ref(name):return static(L,'svc27'+name,sigs[name])
 def link(a,k,s,n):
  assert sigs[n]==('('+lc+s[1:] if a==C else s), (a,k,s,n,sigs[n])
  callmap[a,k,s]=n
 # Read the inventory's existing listener. An empty/different list, or a listener attached to
 # any other container, must always fall through to normal physical item handling.
 first=['2a',*virt(C,'getListeners','()Ljava/util/List;'),'03',*itf(LIST,'get','(I)Ljava/lang/Object;',2)]
 owner=first+['c0',cls(L),'b40002']
 inv=virt(P,'getInventory','()'+lc)
 method('Owner','('+lc+')'+lp,['2a',*virt(C,'getListeners','()Ljava/util/List;'),*itf(LIST,'isEmpty','()Z',1),(0x9a,'no'),
   *first,'c1',cls(L),(0x99,'no'),*owner,(0xc6,'no'),*owner,*inv,'2a',(0xa6,'no'),*owner,'b0','no:','01b0'])
 actor=['2a',*ref('Owner')]
 itemid=virt(I,'getId','()I');itemqty=virt(I,'getAmount','()I')
 valid=[*actor,(0xc6,'raw')]
 method('Amount','('+lc+'I)I',['1b',gp,(0xa0,'raw'),*valid,*actor,*static(M,'available','('+lp+')I'),'ac',
         'raw:','2a1b',*virt(C,'getAmount','(I)I'),'ac'])
 link(C,'getAmount','(I)I','Amount')
 method('AmountItem','('+lc+li+')I',['2b',(0xc6,'raw'),'2a2b',*itemid,*ref('Amount'),'ac','raw:','2a2b',*virt(C,'getAmount','('+li+')I'),'ac'])
 link(C,'getAmount','('+li+')I','AmountItem')
 method('Contains','('+lc+'II)Z',['1b',gp,(0xa0,'raw'),'1c',(0x9e,'raw'),'2a1b',*ref('Amount'),'1c',(0xa1,'no'),'04ac',
         'no:','03ac','raw:','2a1b1c',*virt(C,'contains','(II)Z'),'ac'])
 link(C,'contains','(II)Z','Contains')
 method('ContainsItem','('+lc+li+')Z',['2a2b',*itemid,'2b',*itemqty,*ref('Contains'),'ac'])
 link(C,'containsItem','('+li+')Z','ContainsItem')
 method('Count','('+lp+'I)I',['2a',*inv,'1b',*ref('Amount'),'ac'])
 link(A,'amountInInventory','('+lp+'I)I','Count')
 method('Has','('+lp+'II)Z',['2a',*inv,'1b1c',*ref('Contains'),'ac'])
 link(A,'inInventory','('+lp+'II)Z','Has')
 method('HasDef','('+lp+'III'+OBJ+')Z',['1d077e',(0x99,'amount'),'043d','amount:','2a1b1c',*ref('Has'),'ac'],5)
 link(A,'inInventory$default','('+lp+'III'+OBJ+')Z','HasDef')
 # For the safety gloves reward the last free slot must remain available for the gloves.
 # Native code only asks whether coins can already stack. A pouch can count instead
 # only when it can accept the *entire* 10,000 without requiring a new stack.
 max_before=c.add(b'\x03'+struct.pack('>I',2147483647-10000))
 method('GloveRoom',sigs['HasDef'],['2a',*static(M,'auto','('+lp+')Z'),(0x99,'loose'),
  '2a',*static(M,'balance','('+lp+')I'),'13',max_before,(0xa4,'yes'),'loose:','2a',*inv,'1b',*virt(C,'getAmount','(I)I'),
  (0x9e,'no'),'2a',*inv,'1b',*virt(C,'getAmount','(I)I'),'13',max_before,(0xa3,'no'),'yes:','04ac','no:','03ac'],5)
 def prepare(tag):
  def fn(name):return name+tag
  def use(name):return ref(fn(name))
  def local(name,sig,ins,loc=3):method(fn(name),sig,ins,loc)
  def payment(kind):return ['13',c.string(tag),*static(M,kind,'('+lp+'ILjava/lang/String;)Z')]
  local('Remove','('+lc+li+')Z',['2b',*itemid,gp,(0xa0,'raw'),*valid,*actor,'2b',*itemqty,*payment('take'),'ac',
      'raw:','2a2b',*virt(C,'remove','('+li+')Z'),'ac'])
  local('Add','('+lc+li+')Z',['2b',*itemid,gp,(0xa0,'raw'),*valid,*actor,'2b',*itemqty,*payment('give'),'ac',
      'raw:','2a2b',*virt(C,'add','('+li+')Z'),'ac'])
  drop=static(G,'create','('+li+lp+')L'+G+';')
  # Some native services ignore the return from add(). Preserve the GP reward on the floor
  # if the pouch and inventory cannot fit it. Other callers already handle a false return.
  local('AddFallback','('+lc+li+')Z',['2b',*itemid,gp,(0xa0,'raw'),*valid,'2a2b',*use('Add'),(0x9a,'ok'),
      '2b',*actor,*drop,'5703ac','ok:','04ac','raw:','2a2b',*virt(C,'add','('+li+')Z'),'ac'])
  local('AddPlayer','('+lc+li+lp+')Z',['2b',*itemid,gp,(0xa0,'raw'),*actor,'2c',(0xa6,'raw'),'2a2b',*use('AddFallback'),'ac',
      'raw:','2a2b2c',*virt(C,'add','('+li+lp+')Z'),'ac'])
  gs=['b2',field(D,'INVENTORY',ld)]
  rt='('+lp+OBJ+ld+')Z';rd='('+lp+OBJ+ld+'I'+OBJ+')Z'
  local('ApiRemove',rt,['2c',*gs,(0xa6,'raw'),'2bc1',cls(I),(0x99,'raw'),'2a',*inv,'2bc0',cls(I),*use('Remove'),'ac',
      'raw:','2a2b2c',*static(A,'removeItem',rt),'ac'])
  local('ApiRemoveDef',rd,['1d077e',(0x99,'normal'),*gs,'4d','normal:','2a2b2c',*use('ApiRemove'),'ac'],5)
  ai='('+lp+'II'+ld+')Z';ad='('+lp+'II'+ld+'I'+OBJ+')Z'
  for postfix in ('','Fallback'):
   local('ApiAdd'+postfix,ai,['1b',gp,(0xa0,'raw'),'2d',*gs,(0xa6,'raw'),'2a',*inv,'bb',cls(I),'591b1cb7',c.call(I,'<init>','(II)V'),*use('Add'+postfix),'ac',
       'raw:','2a1b1c2d',*static(A,'addItem',ai),'ac'],4)
   local('ApiAddDef'+postfix,ad,['1504077e',(0x99,'amount'),'043d','amount:','150410087e',(0x99,'container'),*gs,'4e','container:','2a1b1c2d',*use('ApiAdd'+postfix),'ac'],6)
  local('ApiDrop','('+lp+'II)V',['1b',gp,(0xa0,'raw'),'2a1b1c',*gs,*use('ApiAddFallback'),'57b1','raw:','2a1b1c',*static(A,'addItemOrDrop','('+lp+'II)V'),'b1'])
  local('ApiDropDef','('+lp+'III'+OBJ+')V',['1d077e',(0x99,'amount'),'043d','amount:','2a1b1c',*use('ApiDrop'),'b1'],5)
  out={(C,'remove','('+li+')Z'):'Remove',(C,'add','('+li+')Z'):'Add',(C,'add','('+li+lp+')Z'):'AddPlayer',
       (A,'removeItem',rt):'ApiRemove',(A,'removeItem$default',rd):'ApiRemoveDef',
       (A,'addItem',ai):'ApiAdd',(A,'addItem$default',ad):'ApiAddDef',
       (A,'addItemOrDrop','('+lp+'II)V'):'ApiDrop',(A,'addItemOrDrop$default','('+lp+'III'+OBJ+')V'):'ApiDropDef'}
  if tag in ('Construction','Repairs'):
   # The only GP recipes in this server and paid armour-stand repairs are [coins]
   # or [one material, coins]. Validate both before touching either stack.
   first=['2b0332'];last=['2b0432']
   for action,normal in [('RemoveArray','remove'),('CheckArray','containsItems')]:
    seq=['2bbe04',(0xa0,'two'),*first,*itemid,gp,(0xa0,'raw'),'2a',*first,*(use('Remove') if normal=='remove' else ref('ContainsItem')),'ac',
       'two:','2bbe05',(0xa0,'raw'),*last,*itemid,gp,(0xa0,'raw'),*first,*itemid,gp,(0x9f,'raw'),
       '2a',*first,*ref('ContainsItem'),(0x99,'deny'),'2a',*last,*ref('ContainsItem'),(0x99,'deny')]
    if normal=='remove':
     seq+=['2a',*first,*virt(C,'remove','('+li+')Z'),(0x99,'deny'),'2a',*last,*use('Remove'),(0x9a,'ok'),
           '2a',*first,*virt(C,'add','('+li+')Z'),'57',(0xa7,'deny'),'ok:']
    seq+=['04ac','deny:','03ac','raw:','2a2b',*virt(C,normal,'(['+li+')Z'),'ac']
    local(action,'('+lc+'['+li+')Z',seq)
    out[C,normal,'(['+li+')Z']=action
  for (cl,n,s),v in out.items():assert sigs[fn(v)]==('('+lc+s[1:] if cl==C else s)
  return out
 tagmap={t:prepare(t) for t in categories}
 edits=[];seen=set()
 for n,b in sorted(entries.items()):
  if (not n.startswith('content/') and n not in core) or not n.endswith('.class'):continue
  base=n.split('/')[-1][:-6]
  tag=byname.get(base)
  if tag is None or n.endswith('/murdermystery/BobDialogue.class') or (base=='Skillcape' and n not in core):continue
  assert base not in seen,base
  seen.add(base)
  v=Mod(b);show=pool(b)
  for meth,at,code in methods(v):
   if meth in ('<init>','<clinit>'):continue
   # Constrain the changes further to methods that actually refer to GP,
   # explicitly identified material arrays or static coin prices.
   special={'BuildingUtils':('openBuildInterface','eligible15'),'BuildingUtils$1':('pulse',),
            'ConstructionInterface':('handle',),'PiratesTreasurePlugin':('handle',),
            'ReinaldSmithingEmporiumInterface':('confirm',),'ThessaliaInterface':('pay',),'HairDresserInterface':('pay',),
            'StarSpriteDialogue':('rollForRingBonus',),'CrystalChestPlugin':('unlock',),'CasketListener$defineListeners$1':('invoke',),
            'GCCompletionDialogue':('handle',),'MazeInterface$Companion':('calculateLoot',),'BarcrawlDialogue':('handle',),'PrinceAliRescue':('hasItem',)}
   if gp not in code and meth not in special.get(base,()):
    if not any(o==178 and 'COINS ' in show(u2(code,i+1)) for i,o in instructions(code)):continue
   for pos,op in instructions(code):
    if op not in (182,184):continue
    lookup=tuple(show(u2(code,pos+1)).split(' '))
    if len(lookup)!=3:continue
    if base==strong and lookup[1]=='inInventory$default':
     assert pos==55 and code[49:55].hex()=='1103e3030701'
     name='GloveRoom'
    elif (tag=='Reward' or base=='TheDigSiteListeners$defineListeners$12') and not lookup[1].startswith('add'):continue
    elif lookup in callmap:name=callmap[lookup]
    elif lookup in tagmap[tag]:
     name=tagmap[tag][lookup]
     if name in ('ApiAdd','ApiAddDef','Add') and code[pos+3:pos+4]==b'\x57':name+='Fallback'
     name+=tag
    else:continue
    assert (op==182)==(lookup[0]==C)
    v.mods.append((at+pos,at+pos+3,b'\xb8'+u(v.call(L,'svc27'+name,sigs[name]))))
    edits.append((n,meth,pos,name))
  if v.mods:entries[n]=v.emit()
 assert set(byname)==seen,set(byname)-seen
 entries[L+'.class']=c.emit()
 return edits
if __name__=='__main__':
 jar=zipfile.ZipFile('../zip26/Source/V10.7.jar')
 entries={n:jar.read(n) for n in jar.namelist()}
 edits=patch(entries)
 Path('edits.tsv').write_text('\n'.join('\t'.join(map(str,row)) for row in edits))
 targets=sorted({e[0][:-6].replace('/','.') for e in edits})
 Path('econ/targets.js').write_text('var targets='+str(targets))
 print(len(edits),'sites',len(targets),'classes')


