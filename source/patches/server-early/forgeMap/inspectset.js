(function(){
 var AI=J('core.game.bots.AIPlayer'),testman=new AI(spot(3222,3218)),api=J('core.api.ContentAPIKt')
 var object=J('core.game.node.scenery.Scenery')
 print('AI fresh')
 details(object,/getChild|getTrans|newInstance/)
 for each(var id in [11008,11009,11010,11376,11364,11394,11393,25761,2783,26817,42027,3044,21303,2966,9390]){
 var d=SD.forId(id),opts=Java.from(d.getOptions()||[]).filter(function(v){return !!v}).map(function(v){return String(v).toLowerCase()})
 print('DEF',id,String(d.getName()),d.getVarbitID(),d.getClipType(),d.hasActions(),JSON.stringify(use(id)),opts.map(function(k){return k+' '+handler(id,k)}).join(';'))
 }
 for each(var s in [[3115,9323,1],[2714,3495,0],[3078,9495,0]]) {
 var obj=RM.getObject(spot(s[0],s[1],s[2]))
 var ch=obj?obj.getChild(testman):null
 print('REFER',s,get(obj),get(ch),ch?ch.getName():'')
 }
})()
