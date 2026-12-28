// Only watch arenas allocated for Living World bot attempts.
// Never take a map from a player or an ongoing run. The native disposal
// sometimes leaves an inactive arena with the first monster still present.
var watchCave15=(function(){
 var J=Java.type,GW=J('core.game.world.GameWorld'),RM=J('core.game.world.map.RegionManager')
 var Pulse=J('core.game.system.task.Pulse'),DR=J('core.game.world.map.build.DynamicRegion')
 var arena=J('core.game.activity.ActivityPlugin').class.getDeclaredField('region')
 arena.setAccessible(true)
 function unoccupied(reg){
  if(reg.isViewed()||reg.isPermanent()||reg.isActive()||!reg.isInactive(false))return false
  var planes=reg.getPlanes()
  for(var i=0;i<planes.length;i++)if(!planes[i].getPlayers().isEmpty())return false
  return true
 }
 return function(v,attempt){
  if(!v.b||!v.b.isArtificial())return
  var reg=arena.get(attempt),wait=0,retries=0
  if(!(reg instanceof DR)||reg.getRegionId()!==9551)return
  var id=reg.getId()
  var Check=Java.extend(Pulse,{pulse:function(){
   if(v.cave===attempt&&v.b.isActive())return false
   if(++wait<3)return false
   if(RM.forId(id)!==reg||arena.get(attempt)!==reg)return true
   if(!unoccupied(reg))return ++retries>=30
   if(v.b.isActive()&&v.b.getLocation().getRegionId()===id)return ++retries>=30
   RM.removeRegion(id)
   return true
  }})
  GW.getPulser().submit(new Check(5))
 }
})()

