var Sc=J('core.game.node.scenery.Scenery'),API=J('core.api.ContentAPIKt'),AI=J('core.game.bots.AIPlayer'),testb=new AI(spot(3115,9322,1))
var shadow=new Sc(11008,spot(3115,9323,1),10,0),cover=RM.getObject(spot(3115,9323,1))
function act(obj){if(!obj)return '-';var out=[];for(var i=0;i<5;i++)try{var option=obj.getInteraction().get(i);if(option)out.push(i+'='+option.getName())}catch(e){}return obj.getId()+':'+out.join(',')}
print('INIT',shadow.isActive(),act(shadow),act(cover),act(shadow.getChild(testb)),act(cover.getChild(testb)))
for(var ix=0;ix<3;ix++){
 API.setVarbit(testb,1578,ix,true)
 var selected=shadow.getChild(testb)
 print('SELECT',ix,act(selected),selected&&selected.isActive(),act(cover.getChild(testb)),API.getVarbit(testb,1578))
}
var br=J('core.game.world.map.BuildRegionChunk')
print('BUILD',Java.from(br.class.getConstructors()).map(String))
details(br,/getObject|setObject|[Ll]ayer|setChunk/)

