// Host-only, instance-scoped dungeon switch and throne room lever.
;(function(){
 var J=Java.type,IL=J('core.game.interaction.InteractionListeners'),K=J('kotlin.jvm.functions.Function2'),RM=J('core.game.world.map.RegionManager')
 var C='content.global.skill.construction.',Mgr=J(C+'HouseManager'),RP=J(C+'RoomProperties'),BH=J(C+'BuildHotspot'),DB=J('core.game.world.repository.Repository')
 var Pulse=J('core.game.system.task.Pulse'),GW=J('core.game.world.GameWorld')
 var active='wf15:challenge',where=active+'-region',cool='wf15:throne-cooldown',counter='wf15:throne-epoch'
 function off(p){p.removeAttribute(active);p.removeAttribute(where);p.removeAttribute(counter)}
 function msg(p,v){p.sendMessage(v)}
 function present(p,h,r){return p.isActive()&&h.isLoaded()&&h.getHouseRegion()===r&&h.isInHouse(p)&&!h.isBuildingMode()}
 function host(p,o){
  var h=p.getHouseManager(),l=o.getLocation(),a=p.getLocation(),current=RM.getObject(l)
  if(!current||current.getId()!==o.getId()||!current.isActive()||!p.isActive()||p.isTeleporting()||a.getZ()!==0||l.getZ()!==0||Math.abs(a.getX()-l.getX())>2||Math.abs(a.getY()-l.getY())>2)return null
  if(p.getAttribute('poh_owner')||!h.isLoaded()||!h.isInHouse(p)){msg(p,'Only the owner may use this lever.');return null}
  if(h.isBuildingMode()){msg(p,'Leave building mode before operating the lever.');return null}
  var room=h.getRoom(l)
  if(!room||room.getProperties()!==RP.THRONE_ROOM||!room.isBuilt(BH.LEVER))return null
  return h
 }
 function challenge(p,o){
  var h=host(p,o);if(!h)return
  var region=h.getHouseRegion()
  if(p.getAttribute(active)&&p.getAttribute(where)===region){off(p);msg(p,'The dungeon challenge has ended.');return}
  off(p)
  if(!h.hasDungeon()||!h.getDungeonRegion()){msg(p,'Build a connected dungeon before starting a challenge.');return}
  var token=new java.lang.Object()
  p.setAttribute(active,java.lang.Boolean.TRUE);p.setAttribute(where,region);p.setAttribute(counter,token)
  var End=Java.extend(Pulse,{pulse:function(){
   if(p.getAttribute(counter)!==token)return true
   if(!present(p,h,region)||!h.getDungeonRegion()){off(p);return true}
   return false
  }})
  GW.getPulser().submit(new End(1))
  msg(p,'Dungeon challenge started. Use Challenge-mode again to finish.')
 }
 function pull(p,o){
  var h=host(p,o);if(!h)return
  var l=o.getLocation(),room=h.getRoom(l),ix=-1
  for each(var s in room.getHotspots())if(s.getHotspot()===BH.FLOOR&&s.getDecorationIndex()>=0){ix=s.getDecorationIndex();break}
  if(ix<=0){msg(p,'Fit a working trap in the centre of the throne room first.');return}
  if(Number(p.getAttribute(cool)||0)>GW.getTicks()){msg(p,'The trap is resetting.');return}
  var cx=l.getLocalX()>>3,cy=l.getLocalY()>>3
  if(ix===2){
   var lower=h.getRooms()[3][cx][cy]
   if(!h.getDungeonRegion()||!lower||lower.getProperties()!==RP.OUBILETTE||!lower.isBuilt(BH.LADDER)){msg(p,'Build an oubliette with a return ladder directly below the trap.');return}
   if(lower.isBuilt(BH.PRISON)&&!lower.isBuilt(BH.PRISON_DOOR)){msg(p,'Fit the prison door before using the trap.');return}
  }
  var inside=[],it=DB.getPlayers().iterator()
  while(it.hasNext()){
   var guest=it.next()
   if(!guest||guest===p||!guest.isActive()||guest.isTeleporting()||!h.isInHouse(guest)||Mgr.isInDungeon(guest)||guest.getLocks().isMovementLocked()||guest.inCombat())continue
   var a=guest.getLocation()
   if(a.getZ()!==0||a.getRegionId()!==l.getRegionId()||(a.getLocalX()>>3)!==cx||(a.getLocalY()>>3)!==cy)continue
   if((a.getX()&7)<3||(a.getX()&7)>4||(a.getY()&7)<3||(a.getY()&7)>4)continue
   inside.push(guest)
  }
  if(!inside.length){msg(p,'There is nobody on the centre of the trap.');return}
  p.setAttribute(cool,Number(GW.getTicks())+8)
  inside.forEach(function(guest){
   guest.getWalkingQueue().reset()
   if(ix===2){h.enterDungeon(guest);msg(guest,'The floor opens beneath you. Use the ladder to return.')}
   else if(ix===4){Mgr.leave(guest);msg(guest,'The magic trap sent you outside the house.')}
   else{guest.getLocks().lockMovement(ix===1?4:6);msg(guest,ix===1?'A steel cage briefly holds you in place.':'Magic rings briefly hold you in place.')}
  })
  msg(p,'You spring the trap under '+inside.length+(inside.length===1?' visitor.':' visitors.'))
 }
 ;[13672,13673,13674].forEach(function(id){
  ;[['pull',pull],['challenge-mode',challenge]].forEach(function(x){
   if(IL.get(id,1,x[0]))return
   var A=Java.extend(K,{invoke:function(p,o){x[1](p,o);return true}})
   IL.add(id,1,Java.to([x[0]],'java.lang.String[]'),new A())
  })
 })
})()
