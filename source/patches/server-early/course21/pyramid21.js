// Every entry gives the scenery x, y, plane, expected ID and the approach tile x, y.
// The stairs switch maps on floor three. The final doorway returns to the base.
var Ap5=J(G5+'agility.pyramid.AgilityPyramidCourse'),course5=new Ap5()
acts5.pyramid=(function(){
 var stages=[
  [3349,2828,0,16536,3348,2828],
  [3354,2831,0,10857,3354,2830],
  [3354,2849,1,10865,3355,2848],
  [3364,2851,1,10860,3363,2851],
  [3375,2845,1,10868,3375,2845],
  [3372,2832,1,10863,3372,2832],
  [3362,2831,1,10886,3364,2832],
  [3356,2833,1,10857,3356,2832],
  [3357,2836,2,10863,3357,2836],
  [3356,2847,2,10859,3356,2846],
  [3359,2849,2,10863,3359,2849],
  [3372,2839,2,10860,3372,2841],
  [3370,2833,2,10865,3371,2834],
  [3364,2833,2,10859,3366,2834],
  [3358,2835,2,10857,3358,2834],
  [3358,2839,3,10865,3359,2838],
  [3358,2843,3,10888,3359,2842],
  [3370,2841,3,10859,3370,2843],
  [3370,2835,3,10868,3370,2835],
  [3360,2837,3,10857,3360,2836],
  [3040,4697,2,10859,3040,4696],
  [3042,4701,2,10865,3041,4702],
  [3048,4695,2,10859,3048,4697],
  [3047,4693,2,10865,3048,4694],
  [3042,4695,2,10857,3042,4694],
  [3046,4697,3,10859,3046,4699],
  [3043,4697,3,10851,3044,4696],
  [3044,4696,3,10856,3044,4695]
 ]
 var options={16536:'climb',10857:'climb-up',10865:'climb-over',10860:'cross',10868:'cross',10863:'cross',10886:'cross',10888:'cross',10859:'jump',10851:'climb',10856:'enter'}
 function launch(s){return new L(s[4],s[5],s[2])}
 function reachable(p,t){
  if(p.getZ()!==t.getZ()||distanceLoc(p,t)>32)return null
  if(distanceLoc(p,t)===0)return true
  var path=PF.find(p,t),q=path.getPoints().peekLast()
  return q&&q.getX()===t.getX()&&q.getY()===t.getY()?path:null
 }
 function recover(v,p){
  // After a fall, resume at the next obstacle reachable on the landing platform.
  for(var i=stages.length-3;i>=0;i--){
   var t=launch(stages[i])
   if(reachable(p,t)){stage5(v,i,4);return}
  }
  v.next=step5+12
 }
 return function(v){
  var b=v.b,p=b.getLocation(),locks=b.getLocks()
  if(locks.isMovementLocked()||locks.isInteractionLocked()||b.getWalkingQueue().hasPath())return
  var data=b.getSavedData().getActivityData()
  if(v.phase===stages.length){
   if(p.getZ()===0&&distanceLoc(p,new L(3364,2830,0))<2){
    if(use5(b,6970)){record5(v,6);v.w.cash+=1000}else v.w.failed++
    b.getInterfaceManager().close();stage5(v,1,50)
   }else recover(v,p)
   return
  }
  var s=stages[v.phase],t=launch(s),path=reachable(p,t)
  if(!path){recover(v,p);return}
  if(path!==true){path.walk(b);return}
  var o=RM2.getObject(new L(s[0],s[1],s[2]))
  if(!o||o.getId()!==s[3])return
  var d=course5.getDestination(b,o)
  if(d&&distanceLoc(p,d)!==0)return
  if(s[3]===10851&&data.isTopGrabbed()){stage5(v,v.phase+1,4);return}
  if(course5.handle(b,o,options[s[3]]))stage5(v,v.phase+1,8)
 }
})()
