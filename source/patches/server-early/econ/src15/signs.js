// Fill only empty scenery registrations. Existing handlers take precedence.
var sign6={11631:'Falador / Grand square',15522:'Western road / Falador',30036:'South road / Varrock',31300:'Ardougne / market road',4642:'Community noticeboard'}
function signs6(){
 var Func=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,node){
 var id=node.getId(),town=Object.keys(book6.routes).sort(function(a,b){return distanceLoc(node.getLocation(),spot(book6.routes[a][0]))-distanceLoc(node.getLocation(),spot(book6.routes[b][0]))})[0]
 if(distance(p,node)<=5)read6(p,id);msg6(p,sign6[id]+'. '+(id===4642?'See ::events for current standings.':'Travel stop: '+town+' '+book6.routes[town][0].join(', ')))
 if(last&&last.frontier)msg6(p,status6(last.frontier))
 return true
 }})
 Object.keys(sign6).forEach(function(k){
 var id=+k
 if(IL6.get(id,1,'read')||IL6.get('read',1)||handlers6.containsKey('1:'+id+':read')||defs6[1].getOptionHandler(id,'read'))return
 IL6.add(id,1,Java.to(['read'],'java.lang.String[]'),new Func())
 })
}
try{signs6()}catch(e){log('Wayfinding: '+e)}

