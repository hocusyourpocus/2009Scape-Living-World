
// Canoe map. Mirror the native menu's visibility rules at dispatch time.
;(function(){
 var J=Java.type,UI=J('core.game.interaction.InterfaceListeners'),Canoe=J('content.global.travel.canoe.CanoeListener')
 var C=J('content.global.travel.canoe.CanoeListener$Companion$Canoes'),Station=J('content.global.travel.canoe.CanoeListener$Companion$CanoeStationLocations')
 var boats=Java.from(C.values()),sites=Java.from(Station.values()),buttons=Java.from(Canoe.Companion.getCANOE_DESTINATION_BUTTONS()).map(function(n){return Number(n)})
 var B=J('java.lang.Boolean'),I=J('java.lang.Integer'),prior
 function install(){
  prior=UI.get(53)
  if(!prior)return false
  var Handler=Java.extend(J('kotlin.jvm.functions.Function6'),{invoke:function(p,comp,op,btn,slot,item){
   var l=p.getLocation(),src=-1,dst=buttons.indexOf(Number(btn)),selected=p.getAttribute('canoeSelected')
   if(dst<0||selected==null||l.getZ()!==0||p.isTeleporting())return B.TRUE
   for(var i=0;i<sites.length-1;i++){
    var pt=sites[i].getPlayerFloatLocation()
    if(l.getRegionId()===sites[i].getStationRegion()&&Math.max(Math.abs(l.getX()-pt.getX()),Math.abs(l.getY()-pt.getY()))<=4){src=i;break}
   }
   var boat=boats[Number(selected)]
   if(src<0||src===dst||!boat||Math.abs(dst-src)>boat.getMaxDistance())return B.TRUE
   if(dst===Station.WILDERNESS.ordinal()&&boat.ordinal()!==C.WAKA.ordinal())return B.TRUE
   return prior.invoke(p,comp,I.valueOf(op),I.valueOf(btn),I.valueOf(slot),I.valueOf(item))
  }})
  UI.add(53,new Handler())
  return true
 }
 if(!install()){
  var Pulse=J('core.game.system.task.Pulse'),Start=Java.extend(Pulse,{pulse:function(){return install()}})
  J('core.game.world.GameWorld').getPulser().submit(new Start(1))
 }
})()

