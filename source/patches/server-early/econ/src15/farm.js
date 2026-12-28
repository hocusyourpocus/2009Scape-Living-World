// One object definition, private coordinate whitelist. All other bank chests
// retain their original native handler, distance, and routing.
var timerField10=field5(J("core.game.node.entity.Entity"),"timers")
var farmIndex10={},farmReady10=false,farmCount10=0,farmCheck10=[],farmGE10=null
function farmKey10(l){return l.getX()+'_'+l.getY()+'_'+l.getZ()}
function farmOk10(p,o,quiet){
 var l=o.getLocation(),valid=RM2.getObject(l)
 if(o.getId()!==4483||!farmIndex10[farmKey10(l)]||!valid||valid.getId()!==4483||distanceLoc(p.getLocation(),l)>1||!alive2(p)||p.isTeleporting())return false
 if(p.inCombat()||p.getProperties().getCombatPulse().isAttacking()||timerField10.get(p).getTimer("teleblock")||p.getLocks().isInteractionLocked()||p.getExtension(BH7.class)||rosters9.containsKey(p)||p.getExtension(Duel.class)){
 if(!quiet)msg6(p,'Finish combat or your current activity before using this chest.')
 return false
 }
 return true
}
function farmOpen10(p,o){
 if(!farmOk10(p,o,false))return
 var entrana=o.getLocation().getX()===2807
 if(entrana)msg6(p,'Entrana rule: withdrawing prohibited gear sends you back to Port Sarim.')
 if(!menu9(p,'Farm chest',['Bank','Grand Exchange','Collect offers','Exchange history','Cancel'],function(i){
 if(i===4||!farmOk10(p,o,false))return
 if(i===0)API6.openBankAccount(p)
 else if(i===2&&!p.getAttribute('ge-records'))farmGE10.handle(p,o,'exchange')
 else farmGE10.handle(p,o,['','exchange','collect','history'][i])
 if(entrana&&farmCheck10.indexOf(p)<0)farmCheck10.push(p)
 }))msg6(p,'Close your current dialogue, then use the chest again.')
}
function setupFarm10(){
 var key='1:4483:use',old=handlers6.get(key)
 if(!old)return
 farmGE10=new (J('content.region.misthalin.varrock.handlers.GrandExchangePlugin'))()
 var F=Java.extend(J('kotlin.jvm.functions.Function3'),{invoke:function(p,o,d){
 if(!farmIndex10[farmKey10(o.getLocation())])return old.getHandler().invoke(p,o,d)
 try{farmOpen10(p,o)}catch(e){err2('farm menu',e);msg6(p,'The chest is temporarily unavailable.')}
 return true
 }})
 handlers6.put(key,old.copy(new F(),old.getDistance(),old.getPersist()))
 farmReady10=true
 farmSites10.forEach(function(site,i){
 var l=spot(site),k=farmKey10(l)
 try{
 var r=RM2.forId((site[0]>>6)*256+(site[1]>>6));Region8.load(r)
 if(RM2.getObject(l)||RM2.isClipped(l)){err2('occupied farm '+i,k);return}
 SCB9.add(new Object5(4483,l))
 var added=RM2.getObject(l)
 if(added&&added.getId()===4483){farmIndex10[k]=i+1;farmCount10++}
 else err2('farm placement '+i,k)
 }catch(e){err2('farm '+i,e)}
 })
 print('[Farm] '+farmCount10+'/'+farmSites10.length+' chests')
}
function farmPulse10(){
 if(!farmReady10&&step5%10===0)setupFarm10()
 for(var i=farmCheck10.length-1;i>=0;i--){
 var p=farmCheck10[i]
 if(!p.isActive()||distanceLoc(p.getLocation(),new L(2807,3335,0))>15){farmCheck10.splice(i,1);continue}
 if(!defs6[0].canEnterEntrana(p)){
 p.getInterfaceManager().close()
 p.getProperties().setTeleportLocation(new L(3048,3234,0))
 msg6(p,'The monks have returned you to Port Sarim with your belongings.')
 farmCheck10.splice(i,1)
 }else if(!p.getInterfaceManager().isOpened())farmCheck10.splice(i,1)
 }
}
cmd6('farmchest',function(p,k,a,say){
 var list=farmSites10.filter(function(s){return !!farmIndex10[farmKey10(spot(s))]})
 function d(s){return Math.pow(s[0]-p.getLocation().getX(),2)+Math.pow(s[1]-p.getLocation().getY(),2)}
 list.sort(function(x,y){return d(x)-d(y)})
 say(farmCount10+'/'+farmSites10.length+' farm chests. Closest: '+list.slice(0,3).map(function(s){return s[0]+','+s[1]}).join(' | '))
})
