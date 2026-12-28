from pathlib import Path
p=Path('tests-serial.js')
v=p.read_text()
part=""" var done=0
 var swap=J('content.region.kandarin.feldip.gutanoth.handlers.BogrogPouchSwapper')
 var value=swap.class.getDeclaredMethod('getValue',Java.to([K.TYPE],'java.lang.Class[]'));value.setAccessible(true)
 function contNoTick(t,op){var b=t.getInterfaceManager().getChatbox();ok(b,'missing chatbox');send(new CO(t,b.getId(),op,-1,0))}
 var batch=eligible.map(function(r){return {r:r,p:actor(99,true)}})
 function sync(period,fn){
  batch.forEach(function(c){fn(c.p,c.r,c)})
  while(period-->0){advance(1);batch.forEach(function(c){c.p.tick();c.p.reset()})}
 }
 sync(3,function(t){t.getProperties().setTeleportLocation(new L(2925,3443,0))})
 sync(5,function(t){send(new NA(t,0,npc.getIndex()))})
 ;[5,4,5,5].forEach(function(op){sync(1,function(t){contNoTick(t,op)})})
 sync(1,function(t,r,c){
  ok(t.getAttribute('shop')===s&&t.getInterfaceManager().getComponent(620),'shop for '+r)
  var bag=t.getInventory()
  ok(P.give(t,100000,'Test'),'pouch funding')
  var before=P.balance(t)
  c.xp=t.getSkills().getExperience(23)
  for each(var req in r.getItems()){
   var id=req.getId(),qty=req.getAmount()
   if(qty===1)send(new IF(t,196,1,620,23,byId[id],id));else s.buy(t,byId[id],qty)
   ok(bag.getAmount(id)===qty,'ingredients '+r+' '+id+' '+qty+' '+bag.getAmount(id))
  }
  c.cost=before-P.balance(t)
  ok(c.cost>D.forId(r.getPouchId()).getAlchemyValue(true),'alchemy '+r+' '+c.cost)
  var shards=Number(value.invoke(swap.INSTANCE,Java.to([K.valueOf(r.getPouchId())],'java.lang.Object[]')))
  ok(shards>0&&c.cost>shards*25,'swap profit '+r+' '+shards)
  t.getInterfaceManager().close()
 })
 sync(3,function(t){t.getProperties().setTeleportLocation(new L(2208,5344,0))})
 sync(6,function(t){send(new OS(t,0,28716,2209,5344))})
 sync(11,function(t,r){
  ok(t.getInterfaceManager().getComponent(669),'obelisk interaction '+r)
  var slot=r.getSlot()
  send(new IF(t,155,1,669,15,slot>50?slot+1:slot,r.getPouchId()))
 })
 sync(0,function(t,r,c){
  var bag=t.getInventory()
  ok(bag.getAmount(r.getPouchId())===1&&t.getSkills().getExperience(23)>c.xp,'infusion '+r+' got '+bag.getAmount(r.getPouchId())+' xp '+(t.getSkills().getExperience(23)-c.xp))
  for each(var req in r.getItems())ok(!bag.getAmount(req.getId()),'did not use '+req)
  print('SUMMON_CRAFT',r,r.getLevelRequired(),c.cost)
  done++
 })
 stop(p)
 ok(done===31,'recipe count '+done)
"""
v=v[:v.index(' var done=0')]+part+v[v.index(' var stacked='):]
Path('tests.js').write_text(v)
Path('econ/tests2.js').write_text(v)
