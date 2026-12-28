// Isolated server only. Requires simtest.js.
;(function(){
 var J=Java.type,K=java.lang.Integer,AI=J('core.game.bots.AIPlayer'),L=J('core.game.world.map.Location')
 var P=J('core.game.system.MoneyPouch'),I=J('core.game.node.item.Item'),pl=J('core.game.node.entity.player.Player')
 var S=J('core.game.shops.Shops'),D=J('core.cache.def.impl.ItemDefinition'),Sp=J('content.global.skill.summoning.SummoningPouch')
 var PP=J('core.net.packet.PacketProcessor'),IF=J('core.net.packet.in.Packet$IfAction'),NA=J('core.net.packet.in.Packet$NpcAction'),CO=J('core.net.packet.in.Packet$ContinueOption'),OS=J('core.net.packet.in.Packet$SceneryAction')
 var invoke=PP.class.getDeclaredMethod('process',Java.to([J('core.net.packet.in.Packet').class],'java.lang.Class[]'));invoke.setAccessible(true)
 var flag=pl.class.getDeclaredField('artificial');flag.setAccessible(true)
 var nchecks=0
 function ok(v,why){if(!v)throw Error('Summoning: '+why);nchecks++}
 function send(q){invoke.invoke(PP.INSTANCE,Java.to([q],'java.lang.Object[]'))}
 function tick(p,n){while(n--){advance(1);p.tick();p.reset()}}
 function tp(p,x,y){p.getProperties().setTeleportLocation(new L(x,y,0));tick(p,3)}
 function actor(level,complete){
  var p=new AI(new L(3166,3488,0))
  p.setAttribute('tutorial:complete',true);p.setAttribute('tutorial:stage',1000);p.getSkills().setLifepoints(95)
  p.getInventory().clear();p.getEquipment().clear();p.tick();p.reset();flag.setBoolean(p,false)
  if(complete){
   var qr=J('core.game.node.entity.player.link.quest.QuestRepository'),r=p.getQuestRepository(),l=r.getQuestList()
   var it=qr.getQuests().values().iterator()
   while(it.hasNext()){var q=it.next();l.put(K.valueOf(q.getIndex()),K.valueOf(100))}
   r.syncPoints()
  }
  p.getSkills().setStaticLevel(23,level);p.getSkills().setLevel(23,level)
  return p
 }
 advance(8)
 var Sp=J('content.global.skill.summoning.SummoningPouch'), IP=J('core.net.packet.in.Packet$InputPromptResponse')
 var maps=J('core.cache.def.impl.CS2Mapping'),ids=maps.forId(1182).getMap(),ids2=maps.forId(1277).getMap(),details=maps.forId(1186).getMap()
 var plugin=J('content.global.skill.summoning.SummoningCreationPlugin').class
 var mapSlot=plugin.getDeclaredMethod('pouchFromInterface29',Java.to([K.TYPE],'java.lang.Class[]'));mapSlot.setAccessible(true)
 for(var i=0;i<78;i++){
  var id=ids.get(K.valueOf(i+1)),r=mapSlot.invoke(null,Java.to([K.valueOf(i)],'java.lang.Object[]'))
  ok(r&&r.getPouchId()===id&&id===ids2.get(K.valueOf(i+1)),'mapping '+i+' '+id+' '+r)
 }
 var cases=[]
 ;[50,51,52].forEach(function(slot){
  ;[155,196,124,199,234].forEach(function(op){
   var qty=op===155?1:op===196?5:op===124?10:op===199?3:2
   var id=ids.get(K.valueOf(slot+1)),r=Sp.get(id),t=actor(99,true),b=t.getInventory()
   ok(details.get(K.valueOf(id)),'list text '+id)
   for each(var req in r.getItems())ok(b.add(new I(req.getId(),req.getAmount()*qty)),'seed '+id)
   t.getProperties().setTeleportLocation(new L(2208,5344,0))
   cases.push({p:t,slot:slot,id:id,op:op,qty:qty,r:r,b:b,xp:t.getSkills().getExperience(23)})
  })
 })
 function group(n,fn){cases.forEach(fn);while(n--){advance(1);cases.forEach(function(c){c.p.tick();c.p.reset()})}}
 group(4,function(){})
 group(6,function(c){send(new OS(c.p,0,28716,2209,5344))})
 group(1,function(c){
  ok(c.p.getInterfaceManager().getComponent(669),'obelisk '+c.id)
  send(new IF(c.p,166,1,669,15,c.slot,c.id))
 })
 group(1,function(c){
  ok(c.p.getInterfaceManager().getComponent(669)&&!c.b.getAmount(c.id),'list '+c.id)
  send(new IF(c.p,c.op,1,669,15,c.slot,c.id))
 })
 group(12,function(c){if(c.op===234)send(new IP(c.p,K.valueOf(c.qty)))})
 group(0,function(c){
  print('PHOENIX_TEST',c.slot,c.id,c.op,c.qty,c.b.getAmount(c.id),c.p.getSkills().getExperience(23)-c.xp)
 })
 group(0,function(c){
  ok(c.b.getAmount(c.id)===c.qty&&c.p.getSkills().getExperience(23)>c.xp,'result '+c.id+' op '+c.op)
  for each(var req in c.r.getItems())ok(c.b.getAmount(req.getId())===0,'leftover '+req)
 })
 print('PHOENIX_PASS',nchecks,'78 UI mappings, 15 packet cases incl Infuse-X')
})()

