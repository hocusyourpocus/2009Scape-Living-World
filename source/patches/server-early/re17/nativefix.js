// Surprise Exam. Prevent old door assignments from carrying over to a second test.
// Install this once, after the standard interaction listeners have been registered.
;(function(){
 var T=Java.type, IL=T('core.game.interaction.InteractionListeners')
 var field=IL.class.getDeclaredField('listeners');field.setAccessible(true)
 var listeners=field.get(null),F=T('kotlin.jvm.functions.Function2')
 var SE=T('content.global.ame.events.surpriseexam.SurpriseExamUtils').INSTANCE
 var door=SE.getSE_DOOR_KEY(),score=SE.getSE_KEY_CORRECT()
 function wrap(id){
   var key=String(id)+':1:open', nativeOpen=IL.get(id,1,'open')
   if(!nativeOpen || !nativeOpen.equals(listeners.get(key)))throw Error('Missing native Surprise Exam door '+id)
   var wrapped=Java.extend(F,{invoke:function(player,object){
     var l=player.getLocation(),region=((l.getX()>>6)<<8)+(l.getY()>>6)
     if(region!==7502)return false
     // The original handler explains how to talk to the teacher when there is no assignment.
     if(Number(player.getAttribute(score))<3)player.removeAttribute(door)
     var matched=Number(player.getAttribute(door))===id
     var handled=nativeOpen.invoke(player,object)
     if(matched&&player.getAttribute(score)===null)player.removeAttribute(door)
     return handled
   }})
   listeners.put(key,new wrapped())
 }
 Java.from(SE.getSE_DOORS()).forEach(wrap)
})()

