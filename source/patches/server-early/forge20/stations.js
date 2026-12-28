// Job routes keep their two saved waypoints. Use a real door when a walk
// cannot reach its last waypoint, on the outbound and the return trip.
var metal20=(function(){
 var R=J('core.game.world.map.RegionManager'),doors=J('core.game.global.action.DoorActionHandler')
 var Reader=Java.extend(J('core.game.world.map.path.ClipMaskSupplier'),{getClippingFlag:function(z,x,y){return R.getClippingFlag(z,x,y)}}),clips=new Reader()
 var edge={id:26814,at:[3108,3500,0],work:[3107,3500,0],entry:[3103,3499,0],inside:[3104,3499,0],door:26808}
 var east={id:2783,at:[3248,3404,0],work:[3248,3405,0],entry:[3248,3411,0],inside:[3248,3410,0],door:24381}
 var stations={2:edge,3:edge,24:east}
 function live(a,id){
  var o=R.getObject(a[2],a[0],a[1],id)
  return o&&o.isActive()&&o.isRenderable()&&o.getId()===id&&closeTo(o.getLocation(),a,0)?o:null
 }
 function touch(l,o){
  var t=o.getLocation(),x=l.getX(),y=l.getY(),z=l.getZ(),u=t.getX(),v=t.getY(),w=o.getSizeX(),h=o.getSizeY()
  if(z!==t.getZ()||max(0,u-x,x-u-w+1)+max(0,v-y,y-v-h+1)!==1)return false
  if(!R.isLandscape(l)||(R.getClippingFlag(l)&0x12c0100)!==0)return false
  var f=o.getDefinition().getWalkingFlag(),rot=o.getRotation()
  if(rot)f=((f<<rot)&15)+(f>>(4-rot))
  return PF.canInteract(x,y,1,u,v,w,h,f,z,clips)
 }
 function usable(i,v){
  var s=stations[i],b=v.b,l=b.getLocation()
  if(!s||!closeTo(l,s.work,0)||b.getWalkingQueue().hasPath()||b.isTeleporting()||b.inCombat())return null
  try{
   var o=live(s.at,s.id)
   return o&&touch(l,o)?o:null
  }catch(e){if(!v.warn20){log('Worker station '+i+' unavailable: '+e);v.warn20=true}return null}
 }
 function stop(v,i){
  if(!v.operating20)return
  v.operating20=false
  var animator=v.b.getAnimator(),a=animator.getAnimation()
  if(a&&a.getId()===jobs[i][7])animator.forceAnimation(new Anim(-1))
 }
 function restart(w,v,i,now){
  stop(v,i)
  w.phase='out';w.pos=1;w.until=now+6;w.activity='Waiting for access to the workshop'
 }
 function ready(w,v,i,key,now){
  if(!stations[i]||(key!=='work'&&key!=='out'))return true
  if(key==='out'&&!closeTo(v.b.getLocation(),stations[i].work,0))return true
  if(usable(i,v)&&(key!=='work'||v.operating20))return true
  if(key==='work')restart(w,v,i,now)
  return false
 }
 function animate(w,v,i,now){
  var o=usable(i,v)
  if(!o){restart(w,v,i,now);return}
  v.b.faceLocation(o.getCenterLocation())
  v.b.animate(new Anim(jobs[i][7]));v.operating20=true
 }
 function leg(pos,dest){
  if(closeTo(pos,dest,0))return null
  var way=PF.find(pos,spot(dest)),q=way.getPoints().peekLast()
  return q&&q.getX()===dest[0]&&q.getY()===dest[1]&&pos.getZ()===dest[2]?way:null
 }
 function walk(w,v,i,goal,now){
  var b=v.b,pos=b.getLocation(),s=stations[i],back=w.phase==='home'||w.phase==='bank'
  // The two Edgeville jobs share the single service square. Wait off it
  // while the first worker operates or is already walking onto it.
  if(s===edge&&!back){
   var other=people[i===2?3:2]
   if(activeWorker(other)&&(closeTo(other.b.getLocation(),s.work,0)||(other.arriving20&&other.b.getWalkingQueue().hasPath()))){
    v.delay=now+6;return
   }
  }
  var way=leg(pos,goal),arriving=!!way&&!back
  if(!way){
   var door=live(s.entry,s.door),side=back?s.inside:s.entry
   if(door&&closeTo(pos,side,0)){
    b.faceLocation(door.getLocation());doors.handleDoor(b,door)
    v.delay=now+6;v.tries=0;return
   }
   if(door)way=leg(pos,side)
  }
  if(!way){
   // A temporary blockage must not delete a paid load or relocate the bot.
   v.delay=now+12;w.activity='Waiting for the workshop path';v.arriving20=false;return
  }
  v.arriving20=arriving
  b.getSettings().setRunToggled((i+w.trips)%3===0)
  way.walk(b);walked++;v.delay=now+6;v.tries=0
 }
 function monitor(){
  if(!last||!last.workers)return
  for(var n=0;n<3;n++){
   var i=n===2?24:n+2,v=people[i],w=last.workers[i]
   if(!v||!v.operating20||!w||!activeWorker(v))continue
   if(w.phase!=='work')stop(v,i)
   else if(!usable(i,v))restart(w,v,i,last.seconds)
  }
 }
 return {monitor:monitor,sites:stations,usable:usable,ready:ready,animate:animate,stop:stop,walk:walk}
})()

