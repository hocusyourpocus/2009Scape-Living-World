// Keep the native speartrap when a player has a registered room.
// An expired or absent activity has no room level to read.
;(function(){
 var U=J('content.minigame.pyramidplunder.PlunderUtils').INSTANCE
 var f=IL6.class.getDeclaredField('listeners');f.setAccessible(true)
 var registry=f.get(null),name='16517:1:pass',base=registry.get(name)
 if(!base||String(base.getClass().getName())!=='content.minigame.pyramidplunder.PyramidPlunderMinigame$defineListeners$1')return
 var Wrap=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
  if(!U.getRoom(p)){
   msg6(p,'You have no active room. Use Leave tomb and ask the Guardian Mummy to begin another round.')
   return true
  }
  return base.invoke(p,o)
 }})
 registry.put(name,new Wrap())
})()

