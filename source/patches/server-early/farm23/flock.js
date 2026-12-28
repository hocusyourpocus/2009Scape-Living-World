// Worker 33 retains its two saved waypoints, load, and market ledger.
// The coop is a simulated farm delivery point. No bank API or player loot.
var farm23=(function(){
 var home=[3229,3300,0],dirs=[[1,0],[0,1],[-1,0],[0,-1]]
 function pen(x,y){return x<=3236&&y<=3300&&((x>=3226&&y>=3296)||(x>=3232&&y>=3288))}
 function inside(l){return l.getZ()===0&&pen(l.getX(),l.getY())}
 function coop(){
  var o=RM2.getObject(0,3229,3301,36951)
  return o&&o.isActive()&&o.isRenderable()&&metal20.touch(spot(home),o)?o:null
 }
 function flock(b){
  return spotNPC5(b).filter(function(n){
   return n&&(n.getId()===41||n.getId()===1017)&&alive2(n)&&!n.inCombat()&&inside(n.getLocation())
  })
 }
 function nearby(b){
  var l=b.getLocation(),ns=flock(b),near=null,d=3
  if(!inside(l)||!walk21.ground(l))return null
  for(var k=0;k<ns.length;k++){
   var t=ns[k].getLocation(),r=distanceLoc(l,t)
   if(r>0&&r<d&&walk21.sight(l,t,2)){near=t;d=r}
  }
  return near
 }
 function route(a,l){
  if(!inside(a)||!inside(l))return null
  var p=walk21.path(a,l)
  if(!p)return null
  var it=p.getPoints().iterator()
  while(it.hasNext()){var q=it.next();if(!pen(q.getX(),q.getY()))return null}
  return p
 }
 function choose(v){
  var b=v.b,a=b.getLocation(),ns=flock(b),start=floor(Math.random()*ns.length),offset=floor(Math.random()*4),attempts=0
  for(var i=0;i<ns.length;i++){
   var t=ns[(i+start)%ns.length].getLocation()
   for(var k=0;k<4;k++){
    var d=dirs[(k+offset)%4],l=t.transform(d[0],d[1],0)
    if(!inside(l)||distanceLoc(l,a)<3||distanceLoc(l,spot(home))<3||RM2.getObject(l)||!walk21.sight(l,t,1))continue
    if(v.lastSite23&&distanceLoc(l,v.lastSite23)<2)continue
    if(++attempts>4)return null
    var p=route(a,l)
    if(!p||!route(l,spot(home)))continue
    paths[32][1]=[l.getX(),l.getY(),0];v.site23=l
    return p
   }
  }
  return null
 }
 function retry(w,v,now){
  v.site23=null;v.tending23=false
  v.misses23=(v.misses23||0)+1
  if(v.misses23>=3){
   // This job has no inputs. Cancel only an unearned, zero-cost plan.
   w.phase='bank';w.pos=0;w.load=0;w.until=now+36;w.activity='Resting at the coop'
   v.misses23=0;v.stops23=0;v.lastSite23=null
  }else{
   w.phase='out';w.pos=1;w.until=now+12;w.activity='Looking for the flock'
  }
  v.delay=now+12
 }
 function ready(w,v,key,now){
  var b=v.b,a=b.getLocation()
  if(b.isTeleporting()||b.inCombat()||b.getWalkingQueue().hasPath()||b.getLocks().isInteractionLocked())return false
  if(key==='bank'||key==='home'){
   if(!closeTo(a,home,0)||now<w.until)return false
   var o=coop()
   if(!o){v.delay=now+24;return false}
   b.faceLocation(o.getLocation())
   return true
  }
  if(!v.site23||!closeTo(a,paths[32][1],0)||now<w.until)return false
  var t=nearby(b)
  if(!t||!coop()||w.load<=0){retry(w,v,now);return false}
  b.faceLocation(t)
  if(key==='out'){
   v.tending23=true;w.phase='work';w.activity='Tending the chickens';w.until=now+6
   return false
  }
  if(key!=='work'||!v.tending23){retry(w,v,now);return false}
  v.lastSite23=v.site23;v.site23=null;v.tending23=false;v.misses23=0
  b.animate(new Anim(535))
  v.stops23=(v.stops23||0)+1
  if(w.load>15&&v.stops23<2){
   w.phase='out';w.pos=1;w.until=now+6;v.delay=now+6;w.activity='Checking another part of the pen'
   return false
  }
  v.stops23=0;v.delay=now+6
  return true
 }
 function walk(w,v,key,now){
  var b=v.b,a=b.getLocation()
  if(b.getWalkingQueue().hasPath()||b.getLocks().isMovementLocked()||b.isTeleporting()||b.inCombat()||now<v.delay)return
  var back=key==='home'||key==='bank',target=back?spot(home):v.site23
  if(target&&distanceLoc(a,target)===0)return
  if(pathBudget<1)return
  pathBudget--
  var p=target?route(a,target):choose(v)
  if(!p){
   if(back){v.delay=now+18;return}
   retry(w,v,now);return
  }
  b.getSettings().setRunToggled(false)
  p.walk(b);walked++;v.delay=now+6
 }
 return {ready:ready,walk:walk}
})()

