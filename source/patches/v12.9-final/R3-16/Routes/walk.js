/* Surface index and native waypoint checks for 1.6. Runtime state only. */
var routesR3=null, warmR3=false, routingFaultR3=false;
// Keep the normal native local work, trading and exploration branches available
// between retries. A new area, a pending order or a social commitment overrides
// the cooldown. This short-lived record never enters the resident save.
function noWalkR3(v,from){
 if(!warmR3||!cognitiveEnabled13()||v.site14)return;
 var ar=routesR3.area(from.x,from.y),recent=v.walkMissR3;
 if(!ar)return;
 var count=recent&&ar===recent.area&&age-recent.at<=180?Math.min(4,recent.count+1):1;
 v.walkMissR3={at:age,area:ar,count:count,until:age+(count===1?0:15*count+Math.abs(hash(v.r11.name)%11))};
 if(count>1)qaReport(v,'study_local');
}
function localWorkR3(v){
 var q=v.walkMissR3,r=v.r11,b=v.b;
 if(!q||age>=q.until||!warmR3||r.want12||r.curriculum12||v.pending12||v.outing14||v.charmTrip14||lw14Committed(v))return false;
 var l=b.getLocation();
 return l.getZ()===0&&routesR3.area(l.getX(),l.getY())===q.area;
}
function prepareR3(){
 if(routingFaultR3||!groups)return;
 try{
  if(!routesR3){var Surface=J('lw4.server.StudyWalk16');routesR3=new Surface()}
  warmR3=routesR3.warm()
 }catch(e){routingFaultR3=true;log('R3 survey error '+e);routesR3=null;warmR3=false}
}
function studyWalk17(v,dest){
 var b=v.b,l=b.getLocation(),distance=dist(l,dest),key=String(dest),state=v.studyNav17;
 if(lw14Enabled())LW14Journey.beginLeg(v,l);
 if(!state||state.key!==key){
  state=v.studyNav17={key:key,best:distance,progress:age,from:'',cursor:0,tiles:[],attempts14:0,retry:0,plan:null,lastHop:null};
 }
 if(b.getWalkingQueue().hasPath())return true;
 if(!warmR3)return originalStudyWalk17(v,dest);
 if(state.lastHop){
  if(state.lastHop.equals(l)){state.progress=age;state.retry=0}
  else{state.plan=null;state.retry=0}
  state.lastHop=null;
 }
 if(distance<state.best){state.best=distance;state.progress=age}
 if(lw14Enabled()&&LW14Journey.doorway(v,dest,state)){state.plan=null;state.retry=0;return true}
 if(age-state.progress>140){qaReport(v,'study_stall',key);navMetrics17.stalled++;return studyStop16(v,false)}
 if(!state.plan){
  if(!routesR3.canPlan()){state.wait14=true;state.progress=Math.min(age,state.progress+3);v.next=age+3;return true}
  state.plan=routesR3.plan(l.getX(),l.getY(),dest.getX(),dest.getY());
  if(!state.plan){qaReport(v,'study_changed',key);return studyStop16(v,false)}
 }
 var to=state.plan.ahead(l.getX(),l.getY(),state.retry);
 if(!to){state.plan=null;state.retry=0;v.next=age+2;return true}
 if(!path()){state.wait14=true;state.progress=Math.min(age,state.progress+4);v.next=age+4;return true}
 state.wait14=false;state.attempts14++;navMetrics17.paths++;
 if(ground(to)){
  var way=PF.find(l,to),end=way&&way.getPoints().peekLast();
  if(way&&way.isSuccessful()&&end&&end.getX()===to.getX()&&end.getY()===to.getY()){
   state.lastHop=to;way.walk(b);v.next=age+3;navMetrics17.targetSteps++;return true
  }
 }
 if(++state.retry>5){state.plan=null;state.retry=0;qaReport(v,'study_replan',key)}
 v.next=age+3;return true
}
