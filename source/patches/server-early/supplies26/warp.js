// Local farming amulet. A choice is linked to the exact item and menu session.
;(function(){
 var IL=J('core.game.interaction.InteractionListeners'),F=J('kotlin.jvm.functions.Function2'),RM=J('core.game.world.map.RegionManager'),FP=J('content.global.skill.farming.FarmingPatch')
 var W=J('core.game.world.map.zone.impl.WildernessZone'),A=J('core.api.ContentAPIKt'),Q=J('content.data.Quests'),ID=J('core.cache.def.impl.ItemDefinition')
 var root=@@TREE@@,spots=@@ROWS@@,key='travel26:farm'
 function msg(p,s){p.sendMessage(s)}
 function blocked(p){
  var l=p.getLocks()
  return !p.isActive()||p.isTeleporting()||p.getProperties().getTeleportLocation()||p.isTeleBlocked()||l.isMovementLocked()||l.isInteractionLocked()||p.getSkills().getLifepoints()<1||p.inCombat()||p.getAttribute('state:death')||p.getExtension(Duel.class)||p.getExtension(PC.class)||p.getAttribute('ft-session')||p.getAttribute('fight_caves')
 }
 function allowed(p,g){
  if(!g||g==='wilderness')return true
  if(g==='entrana'){
   if(ID.canEnterEntrana(p))return true
   msg(p,'Entrana does not permit your equipment, carried items or familiar.');return false
  }
  if(g==='morytania'){
   if(A.isQuestComplete(p,Q.PRIEST_IN_PERIL))return true
   msg(p,'Complete Priest in Peril to use this destination.');return false
  }
  if(g==='etceteria'){
   if(A.isQuestComplete(p,Q.THE_FREMENNIK_TRIALS))return true
   msg(p,'Complete The Fremennik Trials to use this destination.');return false
  }
  if(g==='lletya')return A.hasRequirement(p,Q.MOURNINGS_END_PART_I)
  if(g==='troll')return A.hasRequirement(p,Q.MY_ARMS_BIG_ADVENTURE)
  if(g==='harmony')return A.hasRequirement(p,Q.THE_GREAT_BRAIN_ROBBERY)
  return false
 }
 function ready(r){
  var p=r.p
  if(p.getAttribute(key)!==r.token)return false
  if(GW.getTicks()>r.end||!p.getLocation().equals(r.start)||r.bag.get(r.slot)!==r.item||r.item.getId()!==r.id){
   p.removeAttribute(key);msg(p,'Use the amulet again to start a new trip.');return false
  }
  if(blocked(p)||!W.checkTeleport(p,20)){
   p.removeAttribute(key);msg(p,'You cannot use the amulet right now.');return false
  }
  return true
 }
 function travel(r,x){
  if(!ready(r))return
  var p=r.p
  p.removeAttribute(key)
  if(!allowed(p,x.gate))return
  var target=new L(x.tx,x.ty,x.tz),sc=RM.getObject(x.z,x.x,x.y,x.id),fp=sc&&sc.isActive()&&FP.forObject(sc)
  if(!fp||String(fp.name())!==x.key||!RM.isLandscape(target)||RM.isClipped(target)||!RM.isTeleportPermitted(target)||RM.getObject(target)||(RM.getClippingFlag(target)&0x12c0100)!==0){
   msg(p,'The landing by this patch is obstructed. Try again later.');return
  }
  if(W.isInZone(target)!==(x.gate==='wilderness')){msg(p,'That route needs a safety check.');return}
  if(!p.getTeleporter().send(target))msg(p,'You cannot teleport from here.')
 }
 function show(r,node,prev){
  if(!ready(r))return
  var options=node[1].map(function(x){return x[0]}),p=r.p
  options.push(prev?'Back':'Cancel')
  var back=function(){show(r,node,prev)}
  if(!menu9(p,node[0],options,function(i){
   if(!ready(r))return
   if(i===node[1].length){if(prev)prev();else p.removeAttribute(key);return}
   var child=node[1][i],to=child[1]
   if(typeof to!=='number'){show(r,child,back);return}
   var x=spots[to]
   if(x.gate==='wilderness'){
    if(!menu9(p,'Wilderness - PvP and item loss',['Back to safety','Teleport into the Wilderness'],function(j){
     if(j===1)travel(r,x);else back()
    }))p.removeAttribute(key)
   }else travel(r,x)
  })){p.removeAttribute(key);msg(p,'Finish your other conversation first.')}
 }
 function open(p,o,id,op){
  if(!o||o.getId()!==id)return
  var bag=op==='operate'?p.getEquipment():p.getInventory(),slot=-1
  for(var i=0;i<bag.capacity();i++)if(bag.get(i)===o){slot=i;break}
  if(slot<0||(op==='operate'&&slot!==2))return
  var r={p:p,item:o,id:id,bag:bag,slot:slot,start:p.getLocation(),end:GW.getTicks()+150,token:new java.lang.Object()}
  p.setAttribute(key,r.token);show(r,root,null)
 }
 function bind(id,op){
  if(IL.get(id,0,op))throw Error('Farming amulet option already exists '+id+' '+op)
  var H=Java.extend(F,{invoke:function(p,o){
   try{open(p,o,id,op)}catch(e){err2('farm-amulet',e);msg(p,'Your amulet could not open its menu.')}
   return true
  }})
  IL.add(id,0,Java.to([op],'java.lang.String[]'),new H())
 }
 var Init=Java.extend(Pulse,{pulse:function(){
  ;[6040,12608,12610,12612,12614,12616,12618,12620,12622].forEach(function(id){bind(id,'rub');bind(id,'operate')})
  bind(6040,'teleport')
  return true
 }})
 GW.getPulser().submit(new Init(1))
})()

