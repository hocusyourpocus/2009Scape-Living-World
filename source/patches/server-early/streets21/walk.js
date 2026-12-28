// All ordinary movement goes through the server pathfinder and live walking queue.
// Near a target, do not count tiles on the far side of a wall as in reach.
var walk21=(function(){
 function ground(l){return !!l&&RM2.isLandscape(l)&&(RM2.getClippingFlag(l)&0x12c0100)===0}
 function path(a,l){
  if(!a||!l||a.getZ()!==l.getZ()||!ground(l)||distanceLoc(a,l)>63)return null
  var p=PF.find(a,l),q=p&&p.getPoints().peekLast()
  return q&&q.getX()===l.getX()&&q.getY()===l.getY()?p:null
 }
 function edge(a,b){
  var dx=b.getX()-a.getX(),dy=b.getY()-a.getY(),u=dx>0?8:dx<0?128:dy>0?2:32,v=dx>0?128:dx<0?8:dy>0?32:2
  return !(RM2.getClippingFlag(a)&u)&&!(RM2.getClippingFlag(b)&v)
 }
 function sight(a,b,r){
  var n=distanceLoc(a,b)
  if(n>r||!ground(a))return false
  if(!n)return true
  var p=a
  for(var i=1;i<=n;i++){
   var q=a.transform(Math.round((b.getX()-a.getX())*i/n),Math.round((b.getY()-a.getY())*i/n),0)
   if(i<n&&!ground(q))return false
   if(p.getX()!==q.getX()&&p.getY()!==q.getY()){
    var x=new L(p.getX(),q.getY(),p.getZ()),y=new L(q.getX(),p.getY(),p.getZ())
    if(!ground(x)||!ground(y)||!edge(p,x)||!edge(x,q)||!edge(p,y)||!edge(y,q))return false
    var right=q.getX()>p.getX(),up=q.getY()>p.getY()
    if((RM2.getClippingFlag(p)&(right?(up?4:16):(up?1:64)))||(RM2.getClippingFlag(q)&(right?(up?64:1):(up?16:4))))return false
   }else if(!edge(p,q))return false
   p=q
  }
  return true
 }
 function ring(l,r,accept){
  for(var d=0;d<=r;d++)for(var dx=-d;dx<=d;dx++)for(var dy=-d;dy<=d;dy++){
   if(max(Math.abs(dx),Math.abs(dy))!==d)continue
   var q=l.transform(dx,dy,0)
   if(ground(q)&&accept(q))return q
  }
  return null
 }
 function nearby(a,l,r){
  if(!ground(a))return null
  return ring(l,r,function(q){
   if(!distanceLoc(a,q))return true
   if(RM2.getObject(q))return false
   var p=path(a,q)
   return !!p&&p.getPoints().size()<=distanceLoc(a,q)+3
  })
 }
 function go(v,l,r){
  var b=v.b,a=b.getLocation()
  if(!l||a.getZ()!==l.getZ()||b.isTeleporting())return false
  if(sight(a,l,r)){v.stuck=0;return true}
  if(b.getWalkingQueue().hasPath()||b.isLocked())return false
  if(distanceLoc(a,l)>63+r)return false
  var p=null
  ring(l,r,function(q){return sight(q,l,r)&&!!(p=path(a,q))})
  if(p){p.walk(b);v.stuck=0}
  else{v.stuck=(v.stuck||0)+1;if(v.next!==undefined)v.next=max(v.next,step5+min(24,v.stuck*4))}
  return false
 }
 return {ground:ground,path:path,nearby:nearby,go:go,sight:sight}
})()
function travel2(v,l){walk21.go(v,l,0)}
function move5(v,l,range){return walk21.go(v,l,range)}
