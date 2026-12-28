// Only the combat-room railing has this geometry. On each side the
// perimeter tile is outside the ropes, with a 4 x 4 fighting area inside.
;(function(){
var J=Java.type,IL=J('core.game.interaction.InteractionListeners'),K=J('kotlin.jvm.functions.Function2'),RM=J('core.game.world.map.RegionManager')
var RP=J('content.global.skill.construction.RoomProperties')
function inner(l){
 var x=l.getX()&7,y=l.getY()&7
 return l.transform(x===1?1:x===6?-1:0,y===1?1:y===6?-1:0,0)
}
function inside(a,l){
 return (a.getX()>>3)===(l.getX()>>3)&&(a.getY()>>3)===(l.getY()>>3)&&(a.getX()&7)>=2&&(a.getX()&7)<=5&&(a.getY()&7)>=2&&(a.getY()&7)<=5
}
;[13129,13133,13137].forEach(function(id){
 var op='climb-over',ops=Java.to([op],'java.lang.String[]')
 if(IL.get(id,1,op))return
 var dest=Java.extend(K,{invoke:function(p,o){var l=o.getLocation();return inside(p.getLocation(),l)?inner(l):l}})
 var act=Java.extend(K,{invoke:function(p,o){
  var l=o.getLocation(),a=p.getLocation(),h=p.getAttribute('poh_entry'),s=RM.getObject(l)
  if(!h||!h.isLoaded()||!h.isInHouse(p)||!s||s.getId()!==id||!s.isActive()||!p.isActive()||a.getZ()!==l.getZ())return true
  var room=h.getRoom(l),b=inner(l)
  if(!room||room.getProperties()!==RP.COMBAT_ROOM||b.equals(l)||(!a.equals(l)&&!a.equals(b)))return true
  if(h.isBuildingMode()){p.sendMessage('Leave building mode to use the ring.');return true}
  if(p.isTeleporting()||p.inCombat()||p.getLocks().isMovementLocked()||p.getLocks().isTeleportLocked())return true
  var to=a.equals(b)?l:b
  if((RM.getClippingFlag(to)&0x200100)||!RM.isTeleportPermitted(to)){p.sendMessage('There is no room to climb over here.');return true}
  p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(to)
  return true
 }})
 IL.add(id,1,ops,new act())
 if(!IL.getOverride(1,id,op)&&!IL.getOverride(1,id))IL.addDestOverrides(1,Java.to([id],'int[]'),ops,new dest())
})
})()
