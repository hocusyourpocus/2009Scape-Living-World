; (function(){
 // Biohazard. The map supplies Elena (NPC 335, a Plague City morph), the
 // Rimmington crew, nurse's box, main gates, HQ and level 13 Mourners.
 var K='BIOHAZARD',door=J('core.game.global.action.DoorActionHandler'),Spawn=J('core.game.system.config.GroundSpawnLoader$GroundSpawn')
 var vial=['ethenea','liquid honey','sulphuric broline'],names=['Da Vinci','Chancy','Hops'],int=J('java.lang.Integer')
 var hints={
  0:'After Plague City I can visit Elena across the river west of the north bank in East Ardougne.',
  10:'Elena needs her distillator. I should ask Jerico, south of the northern bank, how to cross the wall.',
  12:'Jerico keeps bird feed in his cupboard and a cage out back. Omart waits at the south end of the dividing wall.',
  14:'I need to distract the watch. I could put feed from Jerico\'s cupboard on the watchtower fence by the main gate.',
  16:'I should open a pigeon cage by the fence. There are cages behind Jerico\'s house.',
  18:'The watch is occupied. I should hurry south to Omart.',
  20:'I need to get inside the Mourners\' headquarters in the north-east. The gap beside the cookpot might help. What if they needed a doctor?',
  24:'The stew is spoiled. I should try the front door of the headquarters.',
  26:'A doctor can get in. Nurse Sarah keeps a box in her house in south-west West Ardougne.',
  30:'I need to defeat a Mourner upstairs at headquarters to get a key.',
  32:'The key opens the upstairs store. I should search the crates there.',
  34:'I should cross back with Kilron at the southern wall and bring Elena her distillator.',
  36:'I should take the distillator back to Elena.',
  40:'I must take the sample to the Rimmington chemist for touch paper. I should keep quiet about the plague.',
  50:'The gate guard searches visitors. The chemist\'s three helpers can carry one vial each. A painter needs pigments, a gambler needs coin, and a drinker fears poison.',
  60:'I should meet the three couriers at the Dancing Donkey Inn in south-east Varrock.',
  70:'Guidor lives east of the inn. To visit I must dress as a priest and bring all three vials, touch paper and the sample.',
  80:'There was no trace of plague. I should take the results to Elena.',
  90:'I need an explanation from King Lathas upstairs in Ardougne Castle.',
  100:'The quarantine was a ruse. King Lathas has granted me passage through the main gate and access to his training camp.'
 }
 function state(p){return stageQuest12(p,K)}
 function step(p,s){return advanceQuest12(p,K,s)}
 function say(p,m){msg6(p,m)}
 function hint(p){say(p,hints[state(p)])}
 function bag(p,i){return p.getInventory().getAmount(i)>0}
 function worn(p,i){return p.getEquipment().getAmount(i)>0}
 function own(p,i){return bag(p,i)||worn(p,i)||p.getBank().getAmount(i)>0}
 function take(p,i){return bag(p,i)&&p.getInventory().remove(new Item(i,1))}
 function issue(p,i){if(bag(p,i))return true;if(own(p,i)){say(p,'Check your bank for the missing item.');return false}
  if(!p.getInventory().freeSlots()||!p.getInventory().add(new Item(i,1))){say(p,'You need a free inventory space.');return false}
  return true
 }
 function mail(p,i,v){
  var k='/save:biohazard:courier'+i
  if(v!==undefined){if(v===0)p.removeAttribute(k);else p.setAttribute(k,int.valueOf(v))}
  return Number(p.getAttribute(k,int.valueOf(0)))
 }
 function report(p,s){
  var a=[hints[s]]
  if(s>=40&&s<80){
   a.push('I must avoid combat and teleporting with the fragile cargo. Elena can replace broken samples.')
   if(s>=50)for(var j=0;j<3;j++)a.push(names[j]+' - '+(mail(p,j)===1?'in transit':mail(p,j)===2&&own(p,415+j)?'collected':'waiting in Rimmington'))
  }
  if(s===100)a.push('Quest complete!')
  return a
 }
 registerQuest12({key:K,qp:3,xp:[[17,1250]],icon:420,rewards:['1,250 Thieving XP','West Ardougne gate access','Combat Training Camp access'],journal:report})
 function menu(p,n,t,a,fn){
  var was=state(p)
  menu9(p,t,a,function(i){if(p.isActive()&&n.isActive()&&state(p)===was&&distance(p,n)<=4&&!p.isTeleporting())fn(i)})
 }
 function wrap(id,t,op,fn){
  var old=IL6.get(id,t,op),fallback=old||IL6.get(op,t),builtin=defs6[t].getOptionHandler(id,op)
  function act(p,n){
   var s=state(p)
   if(t!==0&&distance(p,n)>4)return
   if(s>0&&s<80)watch(p)
   if(fn(p,n,s)!==false)return
   if(fallback)fallback.invoke(p,n)
   else if(builtin)builtin.handle(p,n,op)
   else say(p,'Nothing happens.')
  }
  if(!old){listen9(id,t,op,act);return}
  var f=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){try{act(p,n)}catch(e){err2('Biohazard option',e)}return true}})
  var m=field5(IL6,'listeners').get(IL6.INSTANCE)
  var key=Java.from(m.keySet().toArray()).filter(function(k){return m.get(k)===old&&String(k).indexOf(String(id))!==-1&&String(k).indexOf(op)!==-1})[0]
  if(!key)throw Error('Cannot locate Biohazard listener '+id)
  m.put(key,new f())
 }
 function talk(i,fn){wrap(i,2,'talk-to',fn)}
 function use(i,id,t,fn){
  var f=Java.extend(J('kotlin.jvm.functions.Function3'),{invoke:function(p,a,n){
   try{if(a.getId()===i&&n.getId()===id&&bag(p,i)&&distance(p,n)<=4)fn(p,n,state(p))}catch(e){err2('Biohazard use',e)}
   return true
  }})
  if(!IL6.get(i,id,t))IL6.add(i,id,t,new f())
 }
 
 function breakCargo(p){
  var lost=false
  for(var i=415;i<=418;i++)if(take(p,i)){lost=true;if(i<418&&mail(p,i-415)===2)mail(p,i-415,0)}
  if(lost)say(p,'The glass shatters! Ask Elena to replace your lost samples.')
 }
 // Native tabs and some jewellery use TeleportManager without emitting
 // TeleportEvent. Follow only a real managed teleport, not a door walk,
 // and wait for the landing so a failed or cancelled cast loses nothing.
 function protect(p){
  if(p.getAttribute('bio12-cargo',false))return
  p.setAttribute('bio12-cargo',true)
  var from=null,grace=0
  var Track=Java.extend(Pulse,{pulse:function(){
   try{
    if(!p.isActive())return true
    var s=state(p)
    if(s<40||s>=80){p.removeAttribute('bio12-cargo');return true}
    var tele=p.getTeleporter().getCurrentTeleport(),here=p.getLocation()
    if(tele&&tele.isRunning()){if(!from)from=here;grace=2}
    if(p.inCombat()||from&&distanceLoc(here,from)>3){breakCargo(p);from=null}
    else if(grace>0&&--grace===0)from=null
    return false
   }catch(e){p.removeAttribute('bio12-cargo');err2('Biohazard cargo',e);return true}
  }})
  GW.getPulser().submit(new Track(1))
 }
 function watch(p){
  var stage=state(p)
  if(stage>=40&&stage<80)protect(p)
  if(p.getAttribute('bio12-watching',false))return
  var h=Java.extend(J(EV6+'EventHook'),{process:function(actor,e){
   try{
    var s=state(actor),k=String(e.getClass().getSimpleName())
    if(s===30&&k==='NPCKillEvent'&&e.getNpc().getId()===370&&at6(actor,[2549,3325,1],9)&&at6(e.getNpc(),[2549,3325,1],9)){
     if(issue(actor,423)){step(actor,32);say(actor,'You find the storeroom key in the Mourner\'s pocket.')}
    }
    if(s>=40&&s<80&&(k==='TeleportEvent'||k==='NPCKillEvent'))breakCargo(actor)
   }catch(e){err2('Biohazard event',e)}
  }})
  var hook=new h()
  p.hook(J(EV6+'NPCKillEvent').class,hook);p.hook(J(EV6+'TeleportEvent').class,hook)
  p.setAttribute('bio12-watching',true)
 }
 function stock(p){
  protect(p)
  for(var j=0;j<3;j++)if(!own(p,415+j)&&mail(p,j)!==1){mail(p,j,0);if(!issue(p,415+j))return}
  if(!own(p,418)&&!issue(p,418))return
  say(p,'Elena hands over any missing samples. Keep them safe. The glass will break in combat or during a teleport.')
 }
 function elena(p,n,s){
  if(!at6(n,[2592,3336,0],7))return false
  if(!s){
   if(stageQuest12(p,'PLAGUE_CITY')!==100){say(p,'Finish Plague City before helping Elena.');return}
   say(p,'Elena: The Mourners have my distillator. Without it I cannot test my sample. Can you get it back?')
   menu(p,n,'Help Elena investigate the plague?',['Yes, I will help.','Maybe another day.'],function(i){
    if(!i&&step(p,10)){watch(p);say(p,'Elena: Jerico lives south of the north bank. Ask him how to slip into West Ardougne.')}
   });return
  }
  if(s===36){
   if(!bag(p,420)){say(p,'Elena: Please fetch my distillator from the upstairs crate.');return}
   if(p.getInventory().freeSlots()<3){say(p,'Make three free spaces for the samples.');return}
   if(take(p,420)){
    step(p,40);stock(p);say(p,'Elena: Get touch paper from the chemist west of Rimmington. Do not mention the plague. Guidor in Varrock will test the sample.')
   }
  }else if(s>=40&&s<80)stock(p)
  else if(s===80){step(p,90);say(p,'Elena: No infection? Then why keep people behind that wall? Ask King Lathas what he is hiding.')}
  else if(s===100)say(p,'Elena: Thank you for helping me uncover the truth.')
  else hint(p)
 }
 talk(335,elena);talk(3209,elena)
 talk(366,function(p,n,s){
  if(s===10){step(p,12);say(p,'Jerico: Find Omart beside the southern end of the wall. Take some feed from my cupboard and a pigeon cage from out back.')}
  else if(s>=12&&s<18)say(p,'Jerico: The feed is in my cupboard. The cages are on the ground behind the house.')
  else return false
 })
 wrap(2057,1,'search',function(p,n,s){
  if(s<10||s>=18)return false
  if(issue(p,422))say(p,'You find bird feed in the cupboard.')
 })
 function cross(p,n,s,west){
  if(!(s>=18&&s<=36))return false
  if((p.getLocation().getX()<2558)===west)return
  menu(p,n,'Climb over the wall?',['Yes, help me across.','Stay here.'],function(i){
   if(i||p.inCombat()||(p.getLocation().getX()<2558)===west)return
   if(west&&s===18)step(p,20)
   if(!west&&s===34&&bag(p,420))step(p,36)
   p.teleport(new L(west?2556:2559,3265,0));say(p,'A rope tightens over the wall. You climb across.')
  })
 }
 talk(350,function(p,n,s){
  if(s===12){step(p,14);say(p,'Omart: The tower guards are watching. Stand against the watchtower fence. Scatter bird feed there and let the pigeons loose.')}
  else if(s>=14&&s<18)hint(p)
  else return cross(p,n,s,true)
 })
 talk(349,function(p,n,s){return cross(p,n,s,false)})
 // The short southern wall can reject a use-with action from the road.
 // Investigate on the fence also offers the same feed action.
 // Let the player scatter feed while standing alongside the fence.
 // The default scenery route stops a square too early for item use here.
 ;['use','investigate'].forEach(function(op){
  if(IL6.getOverride(1,2067,op)||IL6.getOverride(1,2067))return
  var Aim=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){var a=p.getLocation(),b=n.getLocation();return a.getZ()===b.getZ()&&a.getDistance(b)<1.5?a:b}})
  IL6.addDestOverrides(1,Java.to([2067],'int[]'),Java.to([op],'java.lang.String[]'),new Aim())
 })
 function feed(p,n,s){
  if(s===14&&distance(p,n)<=1&&take(p,422)){step(p,16);say(p,'You scatter the feed. Open the pigeon cage here.')}
  else hint(p)
 }
 wrap(2067,1,'investigate',function(p,n,s){
  if(s===14&&bag(p,422)){
   menu(p,n,'Distract the guards?',['Scatter the bird feed.','Leave the fence alone.'],function(i){if(!i)feed(p,n,state(p))})
  }else say(p,s===16?'Bird feed lies along the fence.':'The Mourners can see the whole wall from here. A flock of birds might spoil the view.')
 })
 use(422,2067,1,feed)
 wrap(424,0,'open',function(p,n,s){
  if(s!==16||!at6(p,[2561,3303,0],5)){say(p,'You should open this beside the watchtower after laying out the feed.');return}
  if(take(p,424)){p.getInventory().add(new Item(425,1));step(p,18);say(p,'The pigeons swarm around the guards. Return to Omart.')}
 })
 wrap(2068,1,'squeeze-through',function(p,n,s){
  if(s<20&&p.getLocation().getX()<2542){say(p,'The gap is too narrow.');return}
  door.handleAutowalkDoor(p,n)
 })
 use(1984,2043,1,function(p,n,s){
  if(s===20&&p.getLocation().getX()>=2542&&take(p,1984)){step(p,24);say(p,'The rotten apple disappears into the stew. You hear a chorus of groans.')}
  else hint(p)
 })
 wrap(2036,1,'open',function(p,n,s){
  if(s===0||s===100)return false
  var y=p.getLocation().getY(),front=n.getLocation().getY()===3320
  if(front?y>3320:y<=3328){door.handleAutowalkDoor(p,n);return}
  if(s<24){say(p,'Mourner: No visitors. We are about to eat.');return}
  if(s===24){step(p,26);s=26;say(p,'Mourner: Everyone is sick! Find us a doctor. Try Nurse Sarah in the south-west.')}
  if(!worn(p,430)){say(p,'I need a doctor\'s gown to get inside.');return}
  if(s===26)step(p,30)
  door.handleAutowalkDoor(p,n)
 })
 function store(p,n,s){
  if(p.getLocation().getX()>=2552||s>=32&&(bag(p,423)||s>=34)){door.handleAutowalkDoor(p,n);return}
  if(s===32&&!own(p,423)&&issue(p,423))say(p,'You recover the lost key. Try the gate again.')
  else say(p,'The store is locked. One of the upstairs Mourners has the key.')
 }
 ;[2058,2060].forEach(function(i){wrap(i,1,'open',store);use(423,i,1,store)})
 wrap(2064,1,'search',function(p,n,s){
  if(s<32||s>36||p.getLocation().getX()<2552){say(p,'You find nothing of interest.');return}
  if(issue(p,420)){if(s===32){take(p,423);step(p,34)}say(p,'You find Elena\'s distillator. Kilron can get you back over the wall.')}
 })
 function removeVials(p,all){
  for(var i=0;i<3;i++)if(take(p,415+i)&&mail(p,i)===2)mail(p,i,0)
  if(all)take(p,418)
 }
 talk(367,function(p,n,s){
  if(s<40||s>=80)return false
  menu(p,n,'Ask the chemist',['I need touch paper for Guidor.','I have a sample of the plague.','Discuss something else.'],function(i){
   if(i===2){IL6.get('talk-to',2).invoke(p,n);return}
   if(i===1){removeVials(p,true);say(p,'Chemist: Plague? I am confiscating these samples!');return}
   if(!bag(p,418)){say(p,'Chemist: I need to see the sample first.');return}
   if(!issue(p,419))return
   if(s===40)step(p,50)
   say(p,'Chemist: My three helpers can get the vials past the Varrock guard. Offer each something useless to him. Carry the paper and sample yourself.')
  })
 })
 function hand(p,j,i){
  if(!bag(p,418)||!bag(p,419)){say(p,'Bring the sample and touch paper first.');return}
  if(mail(p,j)===1){say(p,'That courier already has a vial.');return}
  if(mail(p,i)===2&&i===j){say(p,'You have collected that vial already.');return}
  if(!take(p,415+i)){say(p,'You do not have that vial.');return}
  if(i!==j){if(mail(p,i)===2)mail(p,i,0);say(p,names[j]+' pockets the '+vial[i]+' and refuses to return it. Ask Elena for another.');return}
  mail(p,j,1);say(p,names[j]+': Meet me in the Dancing Donkey Inn in south-east Varrock.')
  if([0,1,2].every(function(i){return mail(p,i)>0}))step(p,60)
 }
 ;[336,338,340].forEach(function(id,j){
  talk(id,function(p,n,s){
   if(s<50||s>=80)return false
   menu(p,n,'Give '+names[j]+' a vial?',['Ethenea','Liquid honey','Sulphuric broline','Keep them.'],function(i){if(i<3)hand(p,j,i)})
  })
  ;[415,416,417].forEach(function(v,i){use(v,id,2,function(p,n,s){if(s>=50&&s<80)hand(p,j,i);else say(p,'Speak to the chemist first.')})})
  talk(id+1,function(p,n,s){
   if(s<50||s>=80||mail(p,j)!==1){say(p,names[j]+': I have nothing to deliver.');return}
   if(own(p,415+j)||!issue(p,415+j))return
   mail(p,j,2);say(p,names[j]+' returns the '+vial[j]+'.')
   if([0,1,2].every(function(i){return mail(p,i)===2})){step(p,70);say(p,'Guidor lives just east of here. His wife is expecting a priest.')}
  })
 })
 ;[2050,2051].forEach(function(id){
  wrap(id,1,'open',function(p,n,s){
   if(s<40||s>=80)return false
   if(p.getLocation().getX()<3264&&[415,416,417].some(function(i){return bag(p,i)})){
    removeVials(p,false);say(p,'The guard confiscates the suspicious chemicals. Elena can replace them.')
   }
   door.handleAutowalkDoor(p,n)
  })
 })
 function priest(p){return worn(p,426)&&worn(p,428)}
 talk(342,function(p,n,s){if(s<40||s>=80)return false;say(p,priest(p)?'Please go in, Father.':'My husband is ill. I am only admitting a priest.')})
 wrap(2032,1,'open',function(p,n,s){
  if(s<40||s>=80&&p.getLocation().getX()<3283)return false
  if(p.getLocation().getX()>=3283||priest(p))door.handleAutowalkDoor(p,n)
  else say(p,'Guidor\'s wife: I can only let a priest in.')
 })
 talk(343,function(p,n,s){
  if(s<40||s>=80)return false
  if(!priest(p)||p.getLocation().getX()<3283){say(p,'I need to dress as a priest and enter Guidor\'s bedroom.');return}
  var ids=[415,416,417,418,419]
  if(s!==70||![0,1,2].every(function(i){return mail(p,i)===2})||!ids.every(function(i){return bag(p,i)})){say(p,'Guidor: I need all three deliveries, the sample and touch paper.');return}
  ids.forEach(function(i){take(p,i)});[0,1,2].forEach(function(i){mail(p,i,0)})
  step(p,80);say(p,'Guidor: The controls reacted perfectly, but your sample is clean. There is no plague. Tell Elena!')
 })
 talk(364,function(p,n,s){
  if(s!==90)return false
  if(step(p,100))say(p,'Lathas: The quarantine kept a threat from the west at bay. You have earned passage through the gate and permission to train at my camp.')
 })
 ;[2039,2041].forEach(function(i){
  wrap(i,1,'open',function(p,n,s){
   if(p.getLocation().getY()>3356||s===100)door.handleAutowalkDoor(p,n)
   else say(p,'The guard asks for permission from King Lathas. Complete Biohazard first.')
  })
 })
 var ready=false
 function initialise(){
  ;[[424,2613,3328],[1984,2540,3331]].forEach(function(a){new Spawn(15,new Item(a[0],1),new L(a[1],a[2],0)).init()})
  ;[[337,3269,3388],[339,3270,3389],[341,3272,3388]].forEach(function(a){
   var loc=new L(a[1],a[2],0)
   if(Java.from(RM2.getLocalNpcs(loc,10).toArray()).some(function(n){return n.getId()===a[0]}))return
   var b=npcOrb10.create(a[0],loc,Java.to([],'java.lang.Object[]'))
   b.setRespawn(false);b.setWalks(false);b.setWalkRadius(0);b.init()
  })
 }
 var monitor=Java.extend(Pulse,{pulse:function(){
  try{
   if(!ready){ready=true;initialise()}
   var it=Repo.getPlayers().iterator()
   while(it.hasNext()){
    var p=it.next()
    if(!p||p.isArtificial()||!p.isActive()||!p.getQuestRepository())continue
    if(at6(p,[2592,3336,0],24)&&stageQuest12(p,'PLAGUE_CITY')===100&&API6.getVarbit(p,1784)!==1)API6.setVarbit(p,1784,1,true)
    var s=state(p)
    if(s>0&&s<80){watch(p)}
   }
  }catch(e){err2('Biohazard tick',e)}
  return false
 }})
 GW.getPulser().submit(new monitor(3))
})()

