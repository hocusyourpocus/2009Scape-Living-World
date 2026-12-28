// Living World V10.9. Isolate each plot's counter and the original Garden Centre.
;(function(){
 var J=Java.type,G=J('core.game.world.GameWorld'),P=J('core.game.system.task.Pulse')
 var IL=J('core.game.interaction.InteractionListeners'),F=J('kotlin.jvm.functions.Function2')
 var N=J('core.game.node.entity.npc.NPC'),L=J('core.game.world.map.Location'),R=J('core.game.world.repository.Repository')
 var Shops=J('core.game.shops.Shops'),Shop=J('core.game.shops.Shop'),Row=J('core.game.shops.ShopItem')
 var Api=J('core.api.ContentAPIKt'),Act=J('core.game.dialogue.DialogueAction'),K=java.lang.Integer
 var sites=__SITES__
 var goods=__GOODS__
 var id=4251,first=280100,registered=new java.util.IdentityHashMap(),empty=Java.to([],'java.lang.Object[]')
 var advice={
  Allotment:['Plant 3 seeds per allotment with a seed dibber.','Potatoes need level 1, onions 5 and cabbages 7.'],
  Flower:['Plant 1 marigold seed with a seed dibber at level 2.'],
  Herb:['Plant 1 guam seed with a seed dibber at level 9.'],
  Hops:['Plant 4 seeds per hops patch with a seed dibber.','Barley needs level 3, hammerstone 4 and asgarnian 8.'],
  Bush:['Plant 1 redberry seed with a seed dibber at level 10.']
 }
 function closeEnough(p,n,s){
  if(!p||!n||!n.isActive()||!p.isActive()||!s.home.equals(n.getLocation())||p.isArtificial()||
    p.isTeleporting()||p.getProperties().getTeleportLocation()||p.getSkills().getLifepoints()<1||
    p.getLocks().isInteractionLocked()||p.inCombat())return false
  var a=p.getLocation()
  return a.getZ()===s.home.getZ()&&Math.max(Math.abs(a.getX()-s.home.getX()),Math.abs(a.getY()-s.home.getY()))<=1
 }
 function trade(p,n,s){
  if(!closeEnough(p,n,s)){p.sendMessage('Stand beside the garden supplier and finish fighting first.');return}
  if(s.patch===37988)p.sendMessage('In the Wilderness, pay with loose coins. Your money pouch stays locked.')
  s.shop.openFor(p)
 }
 function talk(p,n,s){
  var di=p.getDialogueInterpreter()
  if(!closeEnough(p,n,s)||di.getDialogue()||di.getActions().size())return
  var until=G.getTicks()+100,used=false
  var A=Java.extend(Act,{handle:function(player,b){
   if(used||p!==player||b<2||b>4)return
   used=true
   if(b===4||G.getTicks()>until||!closeEnough(p,n,s))return
   if(b===2){trade(p,n,s);return}
   if(s.patch===18816)p.sendMessage("You also need My Arm's Big Adventure to use this herb patch.")
   var lines=advice[s.type]||['I sell tools here, but none of my starter seeds suit this patch.']
   for(var i=0;i<lines.length;i++)p.sendMessage(lines[i])
  }})
  Api.sendDialogueOptions(p,'Garden supplier - '+s.type.toLowerCase()+' patch',Java.to(['Show me your farming supplies.','Which of your seeds grow here?','Goodbye.'],'java.lang.String[]'))
  di.addAction(new A())
 }
 function bind(action,prior,run){
  var Handler=Java.extend(F,{invoke:function(p,n){
   var s=registered.get(n)
   if(!s)return prior.invoke(p,n)
   try{run(p,n,s)}catch(e){print('[Farm vendors] '+action+' failed '+e);p.sendMessage('Please try the supplier again.')}
   return java.lang.Boolean.TRUE
  }})
  IL.add(id,2,Java.to([action],'java.lang.String[]'),new Handler())
 }
 function install(){
  var index=Shops.getShopsById(),trade0=IL.get('trade',2),talk0=IL.get('talk-to',2)
  if(!index.get(K.valueOf(213))||!trade0||!talk0||R.getNpcs().size()<1000)return false
  if(index.containsKey(K.valueOf(first))&&String(index.get(K.valueOf(first)).getTitle())==='Farming Supplies')return true
  if(IL.get(id,2,'trade')||IL.get(id,2,'talk-to'))throw Error('Garden supplier interaction conflict')
  if(sites.length!==45)throw Error('Incomplete farm list')
  var shops=sites.map(function(a,i){
   if(index.containsKey(K.valueOf(first+i)))throw Error('Shop ID in use')
   var rows=goods.map(function(row){return new Row(row[0],row[1],100)})
   return new Shop('Farming Supplies',Java.to(rows,'core.game.shops.ShopItem[]'),false,995,false,false)
  })
  bind('trade',trade0,trade)
  bind('talk-to',talk0,talk)
  sites.forEach(function(a,i){
   var home=new L(a[0],a[1],a[2]),n=N.create(id,home,empty)
   n.setNeverWalks(true);n.setWalks(false);n.setWalkRadius(0);n.setRespawn(false);n.init()
   n.setWalks(false);n.setNeverWalks(true);n.setWalkRadius(0)
   registered.put(n,{home:home,type:a[3],patch:a[4],shop:shops[i]})
   index.put(K.valueOf(first+i),shops[i])
  })
  print('[Farm vendors] '+registered.size()+' suppliers, '+goods.length+' stock lines each')
  return true
 }
 var remaining=90
 var Boot=Java.extend(P,{pulse:function(){
  try{if(install())return true;if(--remaining>0)return false;print('[Farm vendors] Startup timed out')}
  catch(e){print('[Farm vendors] Startup failed '+e+' '+e.stack)}
  return true
 }})
 G.getPulser().submit(new Boot(1))
})()
