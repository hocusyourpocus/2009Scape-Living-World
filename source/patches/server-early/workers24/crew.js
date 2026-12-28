// Retain saved job IDs and waypoint indices. Resolve the live station on each shift.
var crew24=(function(){
 var data=ACTIVITY24,dirs=[[1,0],[-1,0],[0,1],[0,-1]],E=J('content.global.travel.EssenceTeleport')
 var kitchen={7:1,9:1,21:1},fish={6:1,8:1,20:1},miners={0:1,1:1,14:1},axes={15:1,16:1,17:1,18:1,19:1}
 var rocks=[[2891,4847],[2893,4812],[2925,4848],[2927,4814]],portals=[[2885,4850],[2889,4813],[2932,4854],[2933,4815]]
 function inside(l){return l.getZ()===0&&l.getX()>=2875&&l.getX()<2950&&l.getY()>=4798&&l.getY()<4865}
 function exact(a,l){return distanceLoc(a,l)===0}
 function xyz(l){return [l.getX(),l.getY(),l.getZ()]}
 function live(x,y,z,id){
  var o=RM2.getObject(z,x,y,id)
  return o&&o.getId()===id&&o.isActive()&&o.isRenderable()&&closeTo(o.getLocation(),[x,y,z],0)?o:null
 }
 function touch(l,o){
  if(!o||!walk21.ground(l))return false
  var q=o.getLocation()
  if(o.getId()===28089||o.getId()===301||o.getId()===2492)return Math.abs(l.getX()-q.getX())+Math.abs(l.getY()-q.getY())===1&&walk21.sight(l,q,1)
  return metal20.touch(l,o)
 }
 function home(i,l){
  var h=data.banks[i],o=live(h[0],h[1],0,h[2])
  return touch(l,o)?o:null
 }
 function idle(b){return !b.isTeleporting()&&!b.inCombat()&&!b.getWalkingQueue().hasPath()&&!b.getLocks().isInteractionLocked()}
 function mobile(i){return i===11||i===10||i===30||i===31||i===35}
 function service(n,i,l){
  if(!n||!n.isActive()||!walk21.ground(l))return false
  var q=n.getLocation(),a=data.npc[i]
  if(!a||a.indexOf(n.getId(),3)<0||distanceLoc(q,new L(a[0],a[1],0))>a[2])return false
  if(i===11&&(!alive2(n)||n.inCombat()||l.getX()<3254||l.getY()<=3256||l.getY()>3279||l.getX()>3263))return false
  if(mobile(i))return distanceLoc(l,q)<=2&&walk21.sight(l,q,2)
  if(Math.abs(q.getX()-l.getX())+Math.abs(q.getY()-l.getY())!==1||l.getZ()!==q.getZ())return false
  return walk21.sight(l,q,1)
 }
 function usable(v,i){
  var l=v.b.getLocation(),s=v.station24
  if(!s||!exact(l,s.at)||!walk21.ground(l))return false
  if(s.n){
   if(service(s.n,i,l))return true
   if(i!==11)return false
   var herd=Java.from(RM2.getLocalNpcs(l,3).toArray()).filter(function(n){return service(n,i,l)})
   if(!herd.length)return false
   s.n=herd[0];face(v,s);return true
  }
  if(s.obj)return !!live(s.x,s.y,l.getZ(),s.id)&&touch(l,s.obj)
  return data.portable.indexOf(i)>=0&&distanceLoc(l,spot(paths[i][0]))<=7&&!!home(i,spot(paths[i][0]))
 }
 function bagOK(w,b,i){
  if(isMerchant(i))return true
  if(!w.load)return false
  var j=jobs[i],bag=b.getInventory()
  if(!Object.keys(j[3]).every(function(k){return bag.getAmount(+k)>=w.load*j[3][k]/factor(j[1])}))return false
  if(miners[i]||axes[i])return !!b.getEquipment().get(3)
  var tool={6:301,8:311,20:303,22:946,25:946,33:229}[i]
  return !tool||bag.getAmount(tool)>=(i===33?w.load:1)
 }
 function stop(v){
  var a=v.b.getAnimator().getAnimation()
  if(v.anim24&&a&&a.getId()===v.anim24)v.b.getAnimator().forceAnimation(new Anim(-1))
  v.anim24=0;v.working24=false
 }
 function clear(v){stop(v);v.station24=null}
 function wait(w,v,now){
  clear(v);w.phase='out';w.pos=paths[v.job24].length-1;w.until=now+6
  w.activity='Waiting for a usable work spot';v.delay=now+6
 }
 function ready(w,v,i,key,now){
  if(i===32)return true
  v.job24=i
  var b=v.b,l=b.getLocation(),path=paths[i],p=w.pos||0
  if(key==='bank'||(key==='home'&&!p)){
   if(key==='home'&&w.cargo>0&&b.getInventory().getAmount(jobs[i][1])<w.cargo)return false
   if(!closeTo(l,path[0],0)||!idle(b)||now<w.until)return false
   var h=home(i,l)
   if(!h){w.activity='Waiting for the handoff point';v.delay=now+12;return false}
   b.faceLocation(h.getLocation());return true
  }
  if(metal20.sites[i]||key==='home'||p<path.length-1)return true
  if(!idle(b))return false
  if(!v.station24)return false
  if(!usable(v,i)||!bagOK(w,b,i)||key==='work'&&!v.working24){
   wait(w,v,now);return false
  }
  if(now<w.until)return false
  if(key==='work'){clear(v);return true}
  return true
 }
 function addObj(out,p,o){
  if(o&&touch(p,o)){var l=o.getLocation();out.push({at:p,obj:o,x:l.getX(),y:l.getY(),id:o.getId()})}
 }
 function mineOptions(a,back){
  var sites=[],locs=(back?portals:rocks).slice().sort(function(u,v){return distanceLoc(a,new L(u[0],u[1],0))-distanceLoc(a,new L(v[0],v[1],0))})
  locs.forEach(function(pt){
   var o=live(pt[0],pt[1],0,back?2492:2491)
   if(!o)return
   var w=o.getSizeX(),h=o.getSizeY()
   for(var x=-1;x<=w;x++)for(var y=-1;y<=h;y++){
    if((x<0||x>=w)!==(y<0||y>=h))addObj(sites,new L(pt[0]+x,pt[1]+y,0),o)
   }
  })
  return sites.sort(function(s,t){return distanceLoc(a,s.at)-distanceLoc(a,t.at)})
 }
 function options(i,a,v){
  if(i===14&&inside(a))return mineOptions(a,false)
  var out=[],d=data.npc[i]
  if(d){
   Java.from(RM2.getLocalNpcs(new L(d[0],d[1],0),d[2]).toArray()).forEach(function(n){
    if(!n||d.indexOf(n.getId(),3)<0)return
    if(mobile(i)&&service(n,i,a)&&!exact(a,spot(paths[i][0]))){out.push({at:a,n:n});return}
    dirs.forEach(function(e){
     var l=n.getLocation().transform(e[0],e[1],0)
     if(service(n,i,l))out.push({at:l,n:n})
    })
   })
  }else if(data.sites[i]){
   data.sites[i].forEach(function(s){addObj(out,spot(s),live(s[3],s[4],s[2],s[5]))})
  }else if(data.portable.indexOf(i)>=0)out.push({at:spot(paths[i][1])})
  if(out.length>1){
   var off=floor(Math.random()*out.length)
   out=out.slice(off).concat(out.slice(0,off))
   if(v.prev24)out.sort(function(a,b){return (+exact(a.at,v.prev24))-(+exact(b.at,v.prev24))})
  }
  if(mobile(i))out.sort(function(s,t){return distanceLoc(a,s.at)-distanceLoc(a,t.at)})
  return out
 }
 function face(v,s){
  var target=s.n||s.obj
  if(target)v.b.faceLocation(target.getLocation())
 }
 function animate(w,v,i){
  if(v.working24||!usable(v,i)||!bagOK(w,v.b,i)||!idle(v.b))return
  var b=v.b,id=jobs[i][7],eq=b.getEquipment().get(3)
  face(v,v.station24)
  if(miners[i]&&eq)id=({1265:625,1267:626,1269:627,1273:629,1271:628,1275:624})[eq.getId()]||id
  if(axes[i]&&eq)id=({1351:879,1349:877,1353:875,1355:871,1357:869,1359:867})[eq.getId()]||id
  if(id)b.animate(new Anim(id))
  if(mobile(i))w.until=S.seconds+6
  v.anim24=id;v.working24=true;v.prev24=v.station24.at
 }
 function move(v,p,now){
  v.b.getSettings().setRunToggled(false);p.walk(v.b);v.delay=now+6;walked++;v.tries=0
 }
 function door(v,a,back,now,i){
  var o=i===35?live(3017,3259,0,40108):live(2816,3438,0,1530),side=i===35?new L(back?3016:3017,3259,0):new L(2816,back?3439:3438,0)
  if(o&&exact(a,side)){
   v.b.faceLocation(o.getLocation());J('core.game.global.action.DoorActionHandler').handleDoor(v.b,o);v.delay=now+6;return true
  }
  var p=o&&walk21.path(a,side)
  if(p){move(v,p,now);return true}
  return false
 }
 function go(w,v,i,key,time){
  if(i===32||metal20.sites[i])return false
  var b=v.b,a=b.getLocation(),path=paths[i],p=w.pos||0,back=key==='home'||key==='bank'
  if(key==='work')return true
  if(!back&&p!==path.length-1)return false
  if(back&&!(i===14&&inside(a))&&!kitchen[i]&&!(i===35&&p===1))return false
  if(!idle(b)||b.getLocks().isMovementLocked()||pathBudget<1||time<v.delay)return true
  if(back&&closeTo(a,path[p],0))return true
  v.job24=i;pathBudget--
  var mineExit=i===14&&back&&inside(a)
  var opts=mineExit?mineOptions(a,true):back?[{at:spot(path[p])}]:options(i,a,v),tries=0
  if(v.station24&&!back)opts=[v.station24]
  if(i===14&&!inside(a)&&!back)opts.sort(function(u,t){return distanceLoc(a,u.at)-distanceLoc(a,t.at)})
  for(var j=0;j<opts.length&&tries<6;j++){
   var s=opts[j],p0=exact(a,s.at)?null:walk21.path(a,s.at)
   tries++
   if(!p0&&!exact(a,s.at))continue
   if(!back&&!(i===14&&!inside(a))){v.station24=s;path[path.length-1]=xyz(s.at)}
   if(p0)move(v,p0,time)
   else if(i===14&&(mineExit||!inside(a))){
    face(v,s)
    if(mineExit)E.home(b,s.obj)
    else E.teleport(s.n,b)
    v.delay=time+12
   }
   
   return true
  }
  if((kitchen[i]||i===35)&&door(v,a,back,time,i))return true
  if(!back)v.station24=null
  v.delay=time+12;w.activity='Waiting for a reachable work spot'
  return true
 }
 return {ready:ready,go:go,animate:animate}
})()

