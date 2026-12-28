/* Run the unmodified study pulse and walker from the selected archive.
 * Use real cache clipping and native paths, with simulated movement time.
 */
var L=Java.type('core.game.world.map.Location'),RM=Java.type('core.game.world.map.RegionManager');
var nativePF=Java.type('core.game.world.map.path.Pathfinder'), Surface=Java.type('lw4.server.StudyWalk16');
var routesR3=new Surface(),warmR3=true;while(!routesR3.warm()){}
var age=0,events=[],studyMetrics16={legs:0},navMetrics17={paths:0,stalled:0,targetSteps:0},skillKeys12=['train'],cost=0;
function check(v,msg){if(!v)throw Error(msg)}
var skipPaths=0;
function path(){if(skipPaths>0){skipPaths--;return false}return true}
function lw14Enabled(){return true}
function qaReport(v,event,detail){events.push(event)}
var LW14Journey={leg:function(){},beginLeg:function(){},doorway:function(){return false}};
function rGoal16(){}
function studyStop16(v,ok){v.done=true;v.arrived=ok;return ok}
var PF={find:function(l,to){
 var w=nativePF.find(l,to);
 return {getPoints:function(){return w.getPoints()},isSuccessful:function(){return w.isSuccessful()},walk:function(b){
  var it=w.getPoints().iterator(),x=l.getX(),y=l.getY(),steps=0;
  while(it.hasNext()){
   var pt=it.next();
   steps+=Math.max(Math.abs(x-pt.getX()),Math.abs(y-pt.getY()));x=pt.getX();y=pt.getY();
  }
  check(w.isSuccessful()&&steps>0&&x===to.getX()&&y===to.getY(),'inexact step');
  b.at=to;b.moves++;cost=steps;
 }};
}};
function test(x,y,tx,ty,gap,expected){
 var b={at:new L(x,y,0),moves:0,getLocation:function(){return this.at},getWalkingQueue:function(){return {hasPath:function(){return false}}}};
 var t={s:0,route:[{name:"target",x:tx,y:ty}],target:"target",i:0,at:0,legAt:0},v={b:b,studyTrip16:t};
 age=0;events=[];
 for(var k=0;k<200&&!v.done;k++){
  routesR3.warm();cost=0;studyPulse16(v);
  if(!v.done)age+=Math.max(3,gap+cost);
 }
 print((fixed?'fixed':'original')+' '+x+','+y+' to '+tx+','+ty+' ticks='+age+' moves='+b.moves+' arrived='+!!v.arrived+' events='+events);
 check(!!v.arrived===expected&&v.done,'outcome');
 return events;
}
var route=test(2649,3292,2895,3444,5,!!fixed);
check(route.indexOf(fixed?'study_detour':'study_deadline')>=0,'deadline branch missing');
if(fixed){
 test(2649,3292,2895,3444,24,true);
 test(2806,3462,2895,3444,22,true);
 test(2806,3465,2895,3444,24,true);
 skipPaths=8;
 test(2806,3465,2895,3444,22,true);
 skipPaths=99;
 var blocked=test(2806,3465,2895,3444,22,false);
 check(blocked.indexOf('study_stall')>=0,'starvation must stay bounded');
 skipPaths=0;
 test(2844,3439,2895,3444,5,true);
 test(2895,3444,2649,3292,6,true);
 test(2326,3683,2314,3663,3,true);
 test(2326,3683,3222,3222,3,false);
 var l=new L(2844,3439,0),dest=new L(2895,3444,0);
 var state={key:String(dest)},v={studyNav17:state},t={legAt:180};
 var fake=function(n){return {length:function(){return n}}};
 allowTrail16(state,fake(300));
 check(state.limit16===1030,'planned duration');
 check(!legExpired16(v,t,630,l,dest)&&legExpired16(v,t,631,l,dest),'no progress');
 state.arrivedAt16=607;
 check(!legExpired16(v,t,631,l,dest),'recorded remaining leg');
 check(legExpired16(v,t,748,l,dest),'no progress after 140 ticks');
 state.lastHop=l;
 check(!legExpired16(v,t,748,l,dest),'valid reached hop');
 check(legExpired16(v,t,1251,l,dest),'leg ceiling');
 allowTrail16(state,fake(4999));check(state.limit16===1030,'retry reset budget');
 var huge={},shortPlan={};allowTrail16(huge,fake(9999));allowTrail16(shortPlan,fake(65));
 check(huge.limit16===1600&&shortPlan.limit16===450,'upper and lower clamp');
 var slow={key:String(dest),arrivedAt16:590,progress:590,queuedAt16:600,limit16:1100};
 check(!legExpired16({studyNav17:slow},t,820,l,dest),'real wait not credited');
 resumeTrail16(slow,820);
 check(slow.progress===810&&slow.queued16===220&&slow.idle16===220,'wrong scheduler delay');
 slow.queuedAt16=823;resumeTrail16(slow,949);
 check(slow.queued16===240&&legExpired16({studyNav17:slow},t,971,l,dest),'unbounded quota credit');
 var v2={b:{getLocation:function(){return l}},studyTrip16:{at:0,legAt:1500}};
 age=1601;studyPulse16(v2);check(v2.done&&!v2.arrived,'hard trip limit');
 print('PASS progress gate, original threshold, stall age, nonrenewal, deadline clamps and total ceiling');
}
