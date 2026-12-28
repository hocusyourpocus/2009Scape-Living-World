// These local practice extensions retain the dedicated native handlers elsewhere.
var menuBeforeNav12=interact8
interact8=function(p,id){
 if(id===30224&&at6(p,[1654,5600,0],4)){
 if(!idle6(p)||p.getLocks().isInteractionLocked()||rosters9.containsKey(p)){msg6(p,'Finish your current activity before leaving.');return}
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(tile9(1717,5598));return
 }
 return menuBeforeNav12(p,id)
}
// The northern course includes passages up to y5097 and obstacles through 5109.
var denBeforeNav12=denMM10
denMM10=function(p){
 var l=p.getLocation()
 return denBeforeNav12(p)||l.getZ()===1&&l.getX()>=2950&&l.getX()<=3070&&l.getY()>5055&&l.getY()<=5111
}
var nativeClimbMini12=J('core.game.global.action.ClimbActionHandler')
function miniLadder12(id,op,match,action){
 if(IL6.get(id,1,op)||handlers6.containsKey('1:'+id+':'+op))return
 var K=J('kotlin.jvm.functions.Function2')
 var bound=Java.extend(K,{invoke:function(p,o){
 if(!match(p,o))return nativeClimbMini12.climbLadder(p,o,op)
 if(!p.isActive()||p.inCombat()||p.isTeleporting()||p.getLocks().isInteractionLocked()||p.getLocks().isMovementLocked()||distance(p,o)>2){msg6(p,'Stand beside the ladder and finish other actions first.');return true}
 action(p,o);return true
 }})
 IL6.add(id,1,Java.to([op],'java.lang.String[]'),new bound())
 if(!IL6.getOverride(1,id,op)&&!IL6.getOverride(1,id)){
 var dest=Java.extend(K,{invoke:function(p,o){
 if(!match(p,o))return nativeClimbMini12.getDestination(o)
 if(distance(p,o)<=1)return p.getLocation()
 return find5(o.getLocation(),1)||o.getLocation()
 }})
 IL6.addDestOverrides(1,Java.to([id],'int[]'),Java.to([op],'java.lang.String[]'),new dest())
 }
}
miniLadder12(7221,'climb-down',function(p,n){return denMM10(p)&&!!p.getAttribute('den-practice10')&&n.getLocation().getZ()===1},function(p,n){
 if(!menu9(p,'Leave the practice course?',['Return to the lobby','Stay here'],function(index){
 if(index||!denMM10(p)||!p.getAttribute('den-practice10')||distance(p,n)>2||p.inCombat()||p.isTeleporting()||p.getLocks().isInteractionLocked())return
 p.removeAttribute('den-practice10');delete ctx6(p).den11
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(new L(3053,4979,1))
 }))msg6(p,'Close the other dialogue before leaving.')
})
function deckMini12(p,o){
 var a=o.getLocation()
 return a.getX()===2663&&a.getY()===2675&&a.getZ()===(o.getId()===272?0:1)
}
function crossDeck12(p,o){
 if(p.getExtension(PC.class)||p.getExtension(BH7.class)||rosters9.containsKey(p))return
 var z=o.getId()===272?1:0,l=new L(2663,2675,z)
 var other=RM2.getObject(l)
 if(!other||other.getId()!==(z?287:272)){msg6(p,'The other end of the ladder is unavailable.');return}
 var tiles=[[0,-1],[0,1],[-1,0],[1,0]]
 for(var i=0;i<tiles.length;i++){
 var to=l.transform(tiles[i][0],tiles[i][1],0),flag=RM2.getClippingFlag(to)
 if(flag<0||(flag&0x200100)||RM2.getObject(to))continue
 p.getWalkingQueue().reset();p.animate(new Anim(z?828:827));p.getProperties().setTeleportLocation(to);return
 }
 // The map marks every tile around the lower ladder as water. Offer the
 // existing gangplank's landing instead of dropping anyone into dead space.
 if(!z){
 var dock=new L(2659,2676,0)
 if((RM2.getClippingFlag(dock)&0x200100)===0&&RM2.getObject(new L(2660,2676,0))&&menu9(p,'Lower deck blocked. Return to the dock?',['Use the gangplank','Stay aboard'],function(index){
 if(index||distance(p,o)>2||p.getLocation().getZ()!==1||p.inCombat()||p.isTeleporting()||p.getLocks().isMovementLocked()||p.getLocks().isInteractionLocked()||p.getExtension(PC.class)||p.getExtension(BH7.class)||rosters9.containsKey(p))return
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(dock)
 }))return
 }
 msg6(p,'The other deck is blocked.')
}
miniLadder12(272,'climb-up',deckMini12,crossDeck12)
miniLadder12(287,'climb-down',deckMini12,crossDeck12)

