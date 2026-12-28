const {fs,read,hex,cat,u,sha,check,edit}=require('./helper')
const E='core/game/node/entity/Entity',P='core/game/node/entity/player/Player',L='core/game/world/map/Location',RM='core/game/world/map/RegionManager',S='core/game/bots/ScriptAPI',Z='core/game/world/map/zone/ZoneMonitor'
function scriptGuard(){
 const {r,ref,int,type,output,body}=edit('ScriptAPI','A0E1888F979BBECDDEF03FC4BBD9DCD7138697EC226F16216E75D5788D866781')
 const a=body()
 // Keep existing teleblocks and apply player spell source restrictions plus
 // valid destination checks only to artificial players using the bot travel API.
 a.emit('2ab40015b6030f');a.branch('9a','deny')
 a.emit('2ab40015b6',ref(P,'isArtificial','()Z'));a.branch('99','ok')
 a.emit('2bb8',ref(RM,'isTeleportPermitted','(L'+L+';)Z'));a.branch('99','deny')
 a.emit('2ab40015b6',ref(P,'getZoneMonitor','()L'+Z+';'),'0301b6',ref(Z,'teleport','(ILcore/game/node/Node;)Z'));a.branch('99','deny')
 a.mark('ok');a.emit('03ac');a.mark('deny');a.emit('04ac')
 const block=a.finish('botTravelBlocked21','(L'+S+';L'+L+';)Z',4,2)
 const ma=r.methods.find(m=>m.name==='teleport'),mg=r.methods.find(m=>m.name==='teleportToGE')
 const b=body()
 b.emit('2a',mg.code.subarray(46,59),'b8',block,'ac')
 const ge=b.finish('geTravelBlocked21','(L'+S+';)Z',5,1)
 for(const [m,offset,call] of [[ma,7,cat(hex('2a2bb8'),block,hex('0000'))],[mg,0,cat(hex('2ab8'),ge,hex('000000'))]]){
  check(m.code.subarray(offset,offset+7).equals(hex('2ab40015b6030f')),'unexpected travel gate')
  call.copy(m.code,offset)
 }
 return output()
}
const records=[scriptGuard()]
fs.writeFileSync('tele.json',JSON.stringify(records,null,2));console.log(records)

