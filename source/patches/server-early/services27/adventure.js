trial('Dig Site panning reward',function(){
 var N=java.lang.Class.forName('content.region.misthalin.digsite.quest.thedigsite.TheDigSiteListeners$defineListeners$12'),ctor=N.getDeclaredConstructors()[0]
 ctor.setAccessible(true);var h=ctor.newInstance(Java.to([],'java.lang.Object[]')),meth=N.getDeclaredMethod('invoke',Java.to([pl.class,J('core.game.node.Node').class],'java.lang.Class[]'));meth.setAccessible(true)
 var p=actor(5,0),c=p.getInventory(),wins=0
 for(var j=0;j<500&&wins<2;j++){
  c.clear();add(p,679,1)
  meth.invoke(h,Java.to([p,c.get(0)],'java.lang.Object[]'))
  ok(c.getAmount(677)===1&&c.getAmount(679)===0,'tray returned');ok(!coins(p),'no physical coins');wins=P.balance(p)-5
 }
 print('GP rolls observed',wins);ok(wins===2,'two GP rewards')
})
trial('Star Sprite reward',function(){
 var D=J('content.global.activity.shootingstar.StarSpriteDialogue'),id=J('content.global.activity.shootingstar.ShootingStarPlugin').Companion.getSTAR_DUST(),p=actor(10,3),d=new D(p)
 add(p,id,200);d.setStage(50);d.handle(0,1)
 var gp=P.balance(p)
 print('Star reward',gp-10)
 ok(gp>10&&!p.getInventory().getAmount(id)&&coins(p)===3,'stardust trade')
 d.setStage(50);d.handle(0,1);desc(p,gp,3,'no repeat without stardust')
})
trial('Party Room lever fees',function(){
 var Cls=J('content.region.asgarnia.falador.handlers.partyroom.PartyRoomPlugin'),n=java.lang.Class.forName('content.region.asgarnia.falador.handlers.partyroom.PartyRoomPlugin$2'),ctor=n.getDeclaredConstructors()[0]
 ctor.setAccessible(true)
 var h=ctor.newInstance(Java.to([new Cls()],'java.lang.Object[]')),m=n.getDeclaredMethod('handle',Java.to([pl.class,java.lang.Integer.TYPE],'java.lang.Class[]'))
 m.setAccessible(true)
 function invoke(p,i){m.invoke(h,Java.to([p,new java.lang.Integer(i)],'java.lang.Object[]'))}
 var p=actor(499,0);invoke(p,3);desc(p,499,0,'short by 1');cash(p,2);invoke(p,3);desc(p,0,1,'dance')
 var b=actor(2000,2);invoke(b,3);desc(b,2000,2,'no double charge')
 invoke(b,2);desc(b,1000,2,'balloons');invoke(b,2);desc(b,1000,2,'no double charge')
})
