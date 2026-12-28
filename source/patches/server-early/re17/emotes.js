// Use V8's standard command gate and persistent per-character emote list.
;(function() {
 var T=Java.type, K='core.game.system.command.', registry=T(K+'CommandMapping').INSTANCE
 var Command=T(K+'Command'), admin=T(K+'Privilege').ADMIN, unit=T('kotlin.Unit').INSTANCE
 var Emotes=T('core.game.node.entity.player.link.emote.Emotes')
 var Unlock=Java.extend(T('kotlin.jvm.functions.Function2'),{invoke:function(player,args) {
  if(args && args.length>1){player.sendMessage('Usage: ::allemotes');return unit}
  var manager=player.getEmoteManager(), all=Emotes.values(), count=0
  for(var i=0;i<all.length;i++){
   if(!manager.isUnlocked(all[i]) && manager.unlock(all[i])) count++
  }
  manager.refresh()
  player.sendMessage(count ? 'Unlocked '+count+' emotes. All '+all.length+' are available.' : 'All '+all.length+' emotes are already unlocked.')
  player.sendMessage('Wear a skillcape to use the Skillcape emote.')
  return unit
 }})
 ;['allemotes','unlockemotes'].forEach(function(key) {
  registry.register(new Command(key,admin,'::'+key,'Unlock all emotes on this character.',new Unlock()))
 })
})()
