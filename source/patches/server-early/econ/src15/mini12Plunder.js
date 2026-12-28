// The stock door listener assumes PlunderUtils.getRoom is non-null.
// A reconnect, a finished round, or a visit without a round must not invoke it.
;(function(){
 var original=IL6.get(16475,1,'pick-lock')
 if(!original)return
 var U=J('content.minigame.pyramidplunder.PlunderUtils').INSTANCE
 var f=IL6.class.getDeclaredField('listeners');f.setAccessible(true)
 var registry=f.get(null),name='16475:1:pick-lock'
 if(!registry.containsKey(name))return
 var Listener=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
 if(!U.getRoom(p)){
 msg6(p,'You have no active room. Leave the tomb and talk to the Guardian Mummy to start a round.')
 return true
 }
 return original.invoke(p,o)
 }})
 registry.put(name,new Listener())
 // Only a failed choice reveals this child object. The correct choice
 // triggers loadNextRoom and resets the room door varbits immediately.
 if(!IL6.get(16476,1,'enter')&&!handlers6.containsKey('1:16476:enter')){
 var Tried=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
 msg6(p,U.getRoom(p)?'This door leads to a dead end. Try a different door.':'Leave the tomb to start another round.')
 return true
 }})
 IL6.add(16476,1,Java.to(['enter'],'java.lang.String[]'),new Tried())
 }
})()
