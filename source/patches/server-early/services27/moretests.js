trial('stronghold gloves, GP room, no double credit',function(){
 var N=java.lang.Class.forName('content.region.misthalin.barbvillage.stronghold.playersafety.StrongHoldOfPlayerSafetyListener$defineListeners$25'),ctor=N.getDeclaredConstructors()[0]
 ctor.setAccessible(true);var h=ctor.newInstance(Java.to([],'java.lang.Object[]')),meth=N.getDeclaredMethod('invoke',Java.to([pl.class,J('core.game.node.Node').class],'java.lang.Class[]'));meth.setAccessible(true)
 function call(p){meth.invoke(h,Java.to([p,new Coin(995,1)],'java.lang.Object[]'))}
 function run(start,loose,auto,slots,pass,expected,held){
  var p=actor(start,loose),g=p.getGlobalData(),b=p.getInventory()
  g.setTestStage(3);if(!auto)ok(P.toggle(p),'manual')
  while(b.freeSlots()>slots)add(p,2347,1)
  call(p);desc(p,expected,held,'stronghold money')
  ok(g.getTestStage()===(pass?4:3),'stage '+g.getTestStage())
  ok(b.getAmount(12629)===(pass?1:0),'gloves')
  if(pass){call(p);desc(p,expected,held,'no second purse payout')}
 }
 run(0,0,true,1,true,10000,0)
 run(500,0,false,1,false,500,0)
 run(cap-9999,0,true,1,false,cap-9999,0)
 run(cap-10000,0,true,1,true,cap,0)
 run(cap,0,true,2,true,cap,10000)
 run(0,1,false,1,true,0,10001)
 run(0,0,true,0,false,0,0)
})
trial('skillcape purchase and denied attempt',function(){
 var S=J('core.game.global.Skillcape'),p=actor(98999);p.getSkills().setStaticLevel(0,99)
 ok(!S.purchase(p,0),'short by one');desc(p,98999,0,'insufficient');cash(p,1)
 ok(S.purchase(p,0),'buy cape');desc(p,0,0,'cape cost');ok(p.getInventory().freeSlots()===26,'two items')
})
trial('appearance services',function(){
 var p=actor(3499,2),t=new (J('content.global.handlers.iface.ThessaliaInterface'))(),hair=new (J('content.global.handlers.iface.HairDresserInterface'))(),r=new (J('content.region.misc.keldagrim.handlers.ReinaldSmithingEmporiumInterface'))()
 t.pay(p);desc(p,2499,2,'clothes');ok(p.getAttribute('thes-paid'),'clothing access')
 hair.pay(p);desc(p,499,2,'hair');ok(p.getAttribute('hairdresser-paid'),'hair access')
 r.confirm(p);desc(p,0,1,'bracelet');ok(p.getAttribute('bracelet-paid'),'bracelet access')
})
trial('all sawmill plank types',function(){
 var F=J('content.global.handlers.iface.SawmillPlankInterface'),Plank=J('content.global.handlers.iface.SawmillPlankInterface$Plank'),f=new F(),n=0
 for each(var e in Plank.values()){
  var p=actor(e.getPrice()*3-1),id=e.getLog().getId(),dst=e.getPlank().getId()
  add(p,id,3);f.create(p,e,10);desc(p,e.getPrice()*3-1,0,'cannot afford')
  ok(p.getInventory().getAmount(id)===3,'logs retained');cash(p,2);f.create(p,e,10)
  desc(p,0,1,'split fee');ok(!p.getInventory().getAmount(id)&&p.getInventory().getAmount(dst)===3,'three planks');n++
 }
 print('sawmill',n);ok(n>0,'types')
})
trial('tannery and quest purchase',function(){
 var T=J('content.global.skill.crafting.TanningProduct'),p=actor(1000,0),e=T.SOFT_LEATHER
 add(p,e.getItem(),2);T.tan(p,2,e);desc(p,998,0,'tanning')
 ok(p.getInventory().getAmount(e.getProduct())===2,'leather')
 var D=J('content.region.misthalin.varrock.quest.dragonslayer.NedDialogue'),d=new D(p)
 d.setStage(102);d.handle(0,1)
 desc(p,983,0,'rope');ok(p.getInventory().getAmount(954)===1,'rope item')
})
trial('skiller task novice reward',function(){
 var S=J('core.game.node.entity.player.link.skillertasks.SkillTasks'),p=actor(3,4),q=p.getSkillTasks(),n=0
 for each(var e in S.values())if(String(e.getDifficulty())==='NOVICE'){
  q.setCurrentTask(e);q.setTaskAmount(1);q.decreaseTask(p,e)
  desc(p,10003,4,'task reward');q.decreaseTask(p,e);desc(p,10003,4,'no second reward');n++;break
 }
 ok(n===1,'novice task')
})

