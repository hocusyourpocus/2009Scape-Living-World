const {fs,read,hex,cat,u,sha,check,edit}=require('./helper')
const E='core/game/node/entity/Entity',P='core/game/node/entity/player/Player',L='core/game/world/map/Location',RM='core/game/world/map/RegionManager'
function queueGuard(){
 const {r,ref,int,type,output,body}=edit('WalkingQueue','7253206DC2E8814E56E7FDD8CD2287FE7AEC858EDEB3B69304752624570F2060')
 const x=ref(L,'getX','()I'),y=ref(L,'getY','()I'),z=ref(L,'getZ','()I'),clip=ref(RM,'getClippingFlag','(III)I')
 // Match the eight Direction.canMoveFrom traversal rules, including both adjacent
 // cardinal tiles for a diagonal. Resolve clipping against the live map per step.
 let t=body()
 t.emit('2ab6',z,'2bb6',z);t.branch('a0','fail')
 function diff(get,delta,next){t.emit('2bb6',get,'2ab6',get,'64',delta===1?'04':delta===-1?'02':'03');t.branch('a0',next)}
 function flag(xx,yy,mask){t.emit('2ab6',z,xx?'2bb6':'2ab6',x,yy?'2bb6':'2ab6',y,'b8',clip,'13',int(mask),'7e');t.branch('9a','fail')}
 let d=0
 for(let [dx,dy,mask] of [[-1,0,0x12c0108],[1,0,0x12c0180],[0,-1,0x12c0102],[0,1,0x12c0120],[-1,1,0x12c0138],[1,1,0x12c01e0],[-1,-1,0x12c010e],[1,-1,0x12c0183]]){
  let next='dir'+(++d)
  diff(x,dx,next);diff(y,dy,next)
  if(dx&&dy){flag(true,false,dx<0?0x12c0108:0x12c0180);flag(false,true,dy<0?0x12c0102:0x12c0120)}
  flag(true,true,mask);t.emit('04ac');t.mark(next)
 }
 t.mark('fail');t.emit('03ac')
 let stepIndex=t.finish('walkableStep21','(L'+L+';L'+L+';)Z',4,2)
 let a=body()
 a.emit('2ac1',type(P));a.branch('99','delegate');a.emit('2ac0',type(P),'b6',ref(P,'isArtificial','()Z'));a.branch('99','delegate')
 a.emit('2b2cb8',stepIndex);a.branch('99','fail')
 a.mark('delegate');a.emit('2ab6002d2b2cb6002eac');a.mark('fail');a.emit('03ac')
 let index=a.finish('moveIfAllowed21','(L'+E+';L'+L+';L'+L+';)Z',3,3)
 // Preserve the original ZoneMonitor.move on every valid movement and reuse
 // the queue's original rejection behavior for first and second run steps.
 const m=r.methods.find(m=>m.name==='update')
 for(let [get,move] of [[443,455],[492,499]]){
  check(m.code.subarray(get,get+3).equals(hex('b6002d'))&&m.code.subarray(move,move+3).equals(hex('b6002e')),'queue hook')
  m.code.fill(0,get,get+3);cat(hex('b8'),index).copy(m.code,move)
 }
 return output()
}
const records=[queueGuard()]
fs.writeFileSync('movement.json',JSON.stringify(records,null,2));console.log(records)

