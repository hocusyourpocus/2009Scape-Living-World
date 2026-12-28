// Rune Mysteries unlocked service for Brimstail, including the return route.
// The stock wizard table has only four cells and maps all unknown NPCs to
// Aubury. Keep all four existing routes and all other portal ids untouched.
var essenceTravel12=J('content.global.travel.EssenceTeleport'),runesTravel12=J('content.data.Quests').RUNE_MYSTERIES
function inMineTravel12(p){
 var t=p.getLocation()
 return t.getZ()===0&&t.getX()>=2880&&t.getX()<=2943&&t.getY()>=4800&&t.getY()<=4863
}
function readyTravel12(p,n){
 if(!p.isActive()||p.isTeleporting()||p.inCombat()||p.getLocks().isInteractionLocked()||p.isTeleBlocked()||distance(p,n)>5)return false
 if(!p.getQuestRepository().isComplete(runesTravel12)){msg6(p,'Complete Rune Mysteries before using the mine teleport.');return false}
 return true
}
function orbTravel12(p,token,g){
 // Native charge is 1000 plus the number of different wizards visited.
 // One charge beyond the four native flags means Brimstail already counted.
 var inv=p.getInventory(),slot=token.getSlot(),v=token.getCharge()
 if(slot<0||inv.get(slot)!==token||token.getId()!==5519||v<1000||v>1002||essenceTravel12.INSTANCE.getStage(p)!==2)return
 if(v===1000)g.resetAbyss()
 var used=Java.from(g.getAbyssData()).filter(function(x){return !!x}).length
 if(v-1000!==used)return
 if(v===1002){inv.replace(new Item(5518),slot);inv.refresh();msg6(p,'The scrying orb has absorbed enough teleport information.')}
 else token.setCharge(v+1)
}
function enterTravel12(p,n){
 if(!n.isActive()||!at6(p,[2409,9817,0],12)||!readyTravel12(p,n))return
 var token=essenceTravel12.INSTANCE.getStage(p)===2&&Java.from(p.getInventory().toArray()).filter(function(v){return v&&v.getId()===5519})[0]
 if(!token){essenceTravel12.teleport(n,p);return}
 // Use an independent landing callback for the fifth scrying wizard, so
 // Brimstail never consumes the Aubury flag or awards a failed teleport.
 var l=essenceTravel12.INSTANCE.getLocation(),tries=0
 if(!p.getTeleporter().send(l,J('core.game.node.entity.player.link.TeleportManager$TeleportType').TELE_OTHER))return
 n.animate(new Anim(437))
 var Landing=Java.extend(Pulse,{pulse:function(){
 try{
 if(!p.isActive()||++tries>18)return true
 if(!inMineTravel12(p))return false
 var g=p.getSavedData().getGlobalData();g.setEssenceTeleporter(171)
 orbTravel12(p,token,g)
 }catch(e){err2('essence landing',e)}
 return true
 }})
 GW.getPulser().submit(new Landing(1))
}
function serviceTravel12(){
 var old=defs6[1].getOptionHandler(2492,'use')
 if(!old||IL6.get(2492,1,'use')||handlers6.containsKey('1:2492:use')||IL6.get(171,2,'teleport')||defs6[2].getOptionHandler(171,'teleport')||handlers6.containsKey('2:171:teleport'))return
 listen9(2492,1,'use',function(p,n){
 if(p.getSavedData().getGlobalData().getEssenceTeleporter()!==171||!inMineTravel12(p)){old.handle(p,n,'use');return}
 if(!readyTravel12(p,n))return
 p.getTeleporter().send(new L(2409,9816,0),J('core.game.node.entity.player.link.TeleportManager$TeleportType').TELE_OTHER)
 })
 listen9(171,2,'teleport',enterTravel12)
}
try{serviceTravel12()}catch(e){err2('travel12',e)}

