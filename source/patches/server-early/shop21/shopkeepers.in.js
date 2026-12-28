
// Local indoor sellers, indexed by the exact original NPC ID and world spawn.
// Each short route stays in one mapped room. The first tile is also the respawn point.
;(function(){
 'use strict'
 var T=Java.type,G=T('core.game.world.GameWorld'),R=T('core.game.world.repository.Repository'),
 L=T('core.game.world.map.Location'),Pulse=T('core.game.system.task.Pulse')
 var plan=/*INSERT*/,remaining=60
 function place(n,home,route){
  var z=home.getZ(),start=new L(route[0][0],route[0][1],z),path=[]
  for(var i=1;i<route.length;i++)path.push(new L(route[i][0],route[i][1],z))
  path.push(start)
  var nativePath=Java.to(path,'core.game.world.map.Location[]')
  var queue=n.getWalkingQueue()
  queue.reset()
  if(!home.equals(start))n.getProperties().setSpawnLocation(start)
  if(!n.getLocation().equals(start)){
   n.teleport(start)
   queue.updateTeleport()
  }
  n.configureMovementPath(nativePath)
  if(route.length===1)n.setWalks(false)
 }
 function bind(){
  var all=R.getNpcs(),iter=all.iterator(),total=0,changed=0,corrected=0
  while(iter.hasNext()){
   var n=iter.next()
   if(!n||!n.isActive())continue
   total++
   var h=n.getProperties().getSpawnLocation()
   if(!h)continue
   var k=[n.getId(),h.getX(),h.getY(),h.getZ()].join(','),route=plan[k]
   if(!route||n.isPathBoundMovement()||!n.isWalks()||n.isNeverWalks())continue
   try{
    place(n,h,route)
    changed++
    if(h.getX()!==route[0][0]||h.getY()!==route[0][1])corrected++
   }catch(e){print('[Shopkeepers] Could not assign '+k+' '+e)}
  }
  if(total<1000&&--remaining>0)return false
  print('[Shopkeepers] '+changed+' indoor routes, '+corrected+' corrected spawns')
  plan=null
  return true
 }
 var Start=Java.extend(Pulse,{pulse:function(){
  try{return bind()}catch(e){print('[Shopkeepers] Startup failed '+e);return true}
 }})
 G.getPulser().submit(new Start(1))
})()

