// Spectators keep their original location. The camera releases on movement,
// combat, joining a bout, logout or a short timeout, whichever comes first.
var arenaViews10=new java.util.IdentityHashMap()
function stopPreview10(p){
 if(!arenaViews10.remove(p))return
 if(p.isActive()&&!p.isArtificial())new (J('core.api.utils.PlayerCamera'))(p).reset()
}
function previewAllowed10(p,orb){
 return p.isActive()&&!p.isTeleporting()&&!p.inCombat()&&!p.getExtension(Duel.class)&&!warF.get(null).contains(p)&&
 (orb?at6(p,[2399,5172,0],3):duelFloor(p))
}
function previewCamera10(p,orb,x,y,dx,dy,height){
 if(!previewAllowed10(p,orb)){msg6(p,'Stand by the viewing point outside combat.');return}
 var loc=p.getLocation(),ticks=0
 // Both camera tiles must remain inside the current scene.
 if(distanceLoc(loc,new L(x,y,0))>41||distanceLoc(loc,new L(x+dx,y+dy,0))>41){msg6(p,'That view is too far away.');return}
 stopPreview10(p)
 var token=new java.lang.Object()
 var release=Java.extend(Pulse,{pulse:function(){
   if(arenaViews10.get(p)!==token)return true
   if(++ticks<16&&distanceLoc(loc,p.getLocation())===0&&previewAllowed10(p,orb))return false
   stopPreview10(p)
   return true
 }})
 arenaViews10.put(p,token)
 try{
   GW.getPulser().submit(new release(1))
   var Context=J('core.net.packet.context.CameraContext'),Type=J('core.net.packet.context.CameraContext$CameraType')
   var from=new Context(p,Type.POSITION,x+dx,y+dy,height,1,100),to=new Context(p,Type.ROTATION,x,y,100,1,100)
   if(!p.isArtificial()){
     var packet=J('core.net.packet.out.CameraViewPacket').class,sender=J('core.net.packet.PacketRepository')
     sender.send(packet,from);sender.send(packet,to)
   }
   msg6(p,(orb?'Viewing the Fight Pits.':'You lean over the wall to watch the duel.')+' Move to return.')
 }catch(e){stopPreview10(p);throw e}
}
function installArenaMenus10(){
 var area=J('content.minigame.duel.DuelArea')
 var entries=[3111,3112,3113,3114]
 // Use the standard yes/no dialogue, no-forfeit rule and session settlement.
 // Never call DuelArea.getSession outside a duel as it ejects bystanders.
 entries.forEach(function(id){
   listen9(id,1,'forfeit',function(p,node){
     var d=p.getExtension(Duel.class)
     if(!duelFloor(p)||!d||!d.getOpposite(p)||d.getOpposite(p).getExtension(Duel.class)!==d){msg6(p,'You are not taking part in a duel.');return}
     if(p.getDialogueInterpreter().getActions().size())return
     area.handleForfeit(p)
   })
 })
 // Like the native trapdoor, an entrance can be used with No Movement.
 var here=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,node){return p.getLocation()}})
 IL6.addDestOverrides(1,Java.to(entries,'int[]'),Java.to(['forfeit'],'java.lang.String[]'),new here())
 ;[3077,3079,3082,3083,19418,19422].forEach(function(id){
   listen9(id,1,'lean against',function(p,node){
     var l=node.getLocation()
     if(!duelFloor(p)||distanceLoc(p.getLocation(),l)>3)return
     var x=l.getX()<3361?3345:3376,y=l.getY()<3223?3213:l.getY()<3242?3232:3251
     var dx=l.getX()-x,dy=l.getY()-y
     previewCamera10(p,false,x,y,Math.round(dx*.6),Math.round(dy*.6),1250)
   })
 })
 listen9(9391,1,'look-into',function(p,node){
   if(!previewAllowed10(p,true)){msg6(p,'Use this orb from the Fight Pits waiting room.');return}
   var line=warF.get(null),n=line.size()
   msg6(p,n>1?'In the arena: '+n+' fighters.':n===1?'Last fighter standing: '+nick(line.get(0))+'.':'Waiting for the next round.')
   var views=[[2395,5145],[2386,5156],[2407,5156],[2386,5137],[2407,5137]]
   menu9(p,'View the Fight Pits',['Centre','North-west','North-east','South-west','South-east'],function(i){
     var v=views[i]
     previewCamera10(p,true,v[0],v[1],0,7,1700)
   })
 })
}
try{installArenaMenus10()}catch(e){err2('arenaMenus10',e)}
