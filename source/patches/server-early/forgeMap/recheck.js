(function(){
 var IT=J('core.game.interaction.IntType').SCENERY.ordinal();print('IT',IT)
 function handler2(id,n){var h=IL.get(id,IT,n)||SD.getOptionHandler(id,n)||IL.get(n,IT);return h?String(h.getClass().getName()):''}
 var states={}
 for each(var r in report)for each(var v in r.variants)if(!states[v.id]){
 v.handlers=v.opt.map(function(n){return handler2(v.id,n)})
 states[v.id]=v
 if(v.opt.length)print(v.id,v.opt.join(','),v.handlers.join(','))
 }
 save('linked.json',states)
})()
