var B21=J('content.minigame.allfiredup.AFUBeacon'),W21=J('core.game.world.map.zone.impl.WildernessZone'),fires={}
;['TEMPLE','PLATEAU'].forEach(function(k){
 var l=B21[k].getLocation(),d=fires[k]={l:String(l),options:[],objs:{}}
 for(var x=l.getX()-2;x<=l.getX()+2;x++)for(var y=l.getY()-2;y<=l.getY()+2;y++){
 var a=[x,y,0],g=loc(a),o=RM.getObject(g)
 if(o)d.objs[a]=[String(o.getName()),o.getId()]
 if(!stand(a)||!W21.isInZone(g)||Math.max(Math.abs(x-l.getX()),Math.abs(y-l.getY()))>1)continue
 d.options.push([a,flood(a,16),RM.getClippingFlag(g)])
 }
})
save('result9.json',fires)

