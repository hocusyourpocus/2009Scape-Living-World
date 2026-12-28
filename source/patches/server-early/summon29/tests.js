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
 var shops=S.getShopsById(),s=shops.get(K.valueOf(141)),rows=s.getStock(),npc
 var it=repo.getNpcs().iterator()
 while(it.hasNext()){var n=it.next();if(n&&n.getId()===6971){npc=n;break}}
 ok(npc&&rows.length===40&&S.getShopsByNpc().get(K.valueOf(6971))===s,'native bindings')
 ok(shops.get(K.valueOf(142)).getStock().length===9,'Bogrog unchanged')
 function cont(p,op){var b=p.getInterfaceManager().getChatbox();ok(b,'missing chatbox');send(new CO(p,b.getId(),op,-1,0));tick(p,1)}
 function talk(p){tp(p,2925,3443);send(new NA(p,0,npc.getIndex()));tick(p,5)}
 function open(p){
  talk(p);cont(p,5);cont(p,p.getSkills().getStaticLevel(23)===99?4:3);cont(p,5);cont(p,5)
  ok(p.getAttribute('shop')===s&&p.getInterfaceManager().getComponent(620),'native dialogue '+p.getSkills().getStaticLevel(23))
 }
 function stop(p){p.getInterfaceManager().close();tick(p,1)}
 var early=actor(1,false);talk(early)
 ok(early.getDialogueInterpreter().getDialogue()&&!early.getAttribute('shop'),'early quest dialogue')
 var low=actor(41,true);open(low);stop(low)
 var p=actor(99,true),inv=p.getInventory();open(p)
 var byId={},prices={12158:500,12159:700,12160:1000,12163:1500,12161:1200,12162:1800,12164:650,12165:650,12166:650,12167:650,12168:850}
 var container=s.getContainer(p)
 for(var a=0;a<40;a++){
  var id=rows[a].getItemId()
  ok(!byId[id]&&container.get(a).getId()===id,'unique stock '+id)
  byId[id]=a
 }
 ok(byId[12527]===undefined&&byId[4605]===undefined,'exclusions')
 function buy(id,op){send(new IF(p,op||196,1,620,23,byId[id],id))}
 var check=container.getAmount(12158)
 buy(12158)
 ok(!inv.getAmount(12158)&&container.getAmount(12158)===check,'insufficient funds')
 ok(P.give(p,50000000,'Test'),'pouch funding')
 for(var a=0;a<40;a++){
  var id=rows[a].getItemId(),before=P.balance(p),qty=container.getAmount(id),price=s.getBuyPrice(p,a).getAmount()
  ok(price===(prices[id]||D.forId(id).getValue()),'price '+id+' '+price)
  buy(id)
  ok(inv.getAmount(id)===1&&container.getAmount(id)===qty-1&&P.balance(p)===before-price,'purchase '+id)
  if(prices[id]){
   ok(!D.forId(id).isTradeable()&&D.forId(id).isStackable(),'charm flags '+id)
   send(new IF(p,196,1,621,0,inv.getSlot(new I(id)),id))
   ok(inv.getAmount(id)===1&&container.getAmount(id)===qty-1&&P.balance(p)===before-price,'resale '+id)
   ok(inv.add(new I(id,999997)),'cap seed')
   buy(id,124)
   ok(inv.getAmount(id)===1000000&&container.getAmount(id)===qty-3&&P.balance(p)===before-price*3,'partial buy '+id+' '+inv.getAmount(id)+' '+P.balance(p))
   buy(id)
   ok(inv.getAmount(id)===1000000&&container.getAmount(id)===qty-3&&P.balance(p)===before-price*3,'full stack denied '+id)
  }
  inv.clear()
 }
 print('SUMMON_SHOP 40 purchases, 11 cap, partial fill and resale checks',nchecks)
 var ctr=container.getAmount(12158)
 advance(10-J('core.game.world.GameWorld').getTicks()%10);s.restock()
 ok(container.getAmount(12158)>ctr,'restock')
 var eligible=[]
 for each(var recipe in Sp.values()){
  if(recipe.getSlot()<0)continue
  var all=true
  for each(var req in recipe.getItems())if(byId[req.getId()]===undefined)all=false
  ok(all||recipe.getLevelRequired()>42,'missing starter ingredient '+recipe)
  if(all)eligible.push(recipe)
 }
 function activate(p,r,op){
  tp(p,2208,5344);send(new OS(p,0,28716,2209,5344));tick(p,6)
  ok(p.getInterfaceManager().getComponent(669),'obelisk interaction '+r)
  var slot=r.getSlot()
  send(new IF(p,op||155,1,669,15,slot>50?slot+1:slot,r.getPouchId()));tick(p,11)
 }
 var done=0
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
 var stacked=Sp.valueOf('VOID_RAVAGER_POUCH'),key=stacked.getPouchId()
 function setup(n,free){
  inv.clear()
  for each(var req in stacked.getItems())ok(inv.add(new I(req.getId(),req.getAmount()*n)),'stack setup')
  while(inv.freeSlots()>free)ok(inv.add(new I(2347,1)),'full setup')
 }
 setup(10,0);var xp=p.getSkills().getExperience(23)
 activate(p,stacked,196)
 ok(!inv.getAmount(key)&&p.getSkills().getExperience(23)===xp,'full inventory award')
 for each(var req in stacked.getItems())ok(inv.getAmount(req.getId())===req.getAmount()*10,'ingredient loss '+req)
 setup(10,2);activate(p,stacked,196)
 ok(inv.getAmount(key)===2,'partial batch')
 for each(var req in stacked.getItems())ok(inv.getAmount(req.getId())===req.getAmount()*8,'partial batch loss '+req)
 setup(1,0);activate(p,stacked)
 ok(inv.getAmount(key)===1,'last stack makes space')
 setup(10,10);activate(p,stacked,196)
 ok(inv.getAmount(key)===5,'five infusion batch')
 for each(var req in stacked.getItems())ok(inv.getAmount(req.getId())===req.getAmount()*5,'batch consumption '+req)
 print('SUMMON_PASS',nchecks,'checks,',done,'recipes, full capacity and batch infusion')
})()
