// Budget for the ground route, including a turn through the resident
// scheduler at each native waypoint. Never renew this estimate on retries.
function allowTrail16(state,plan){
 if(state.limit16===undefined){
  var tiles=plan.length()-1;
  state.limit16=Math.max(450,Math.min(1600,120+2*tiles+24*Math.ceil(tiles/24)));
 }
}
// Server path quotas can defer an actor for an entire round of decisions.
// Exclude only that wait, up to 240 ticks per leg, from the stall detector.
// Quota waits never supply a waypoint or extend the hard deadline.
function quota16(state,now){
 if(state.queuedAt16===undefined)return 0;
 return Math.min(240-(state.queued16||0),Math.max(0,now-state.queuedAt16));
}
function resumeTrail16(state,now){
 var skip=quota16(state,now);
 state.queuedAt16=undefined;
 if(!skip)return;
 state.queued16=(state.queued16||0)+skip;
 state.progress=Math.min(now,state.progress+skip);
 if(state.arrivedAt16!==undefined)state.idle16=(state.idle16||0)+skip;
}
function legExpired16(v,t,now,l,dest){
 var elapsed=now-t.legAt;
 if(elapsed<=450)return false;
 var state=v.studyNav17;
 if(!state||state.key!==String(dest)||!state.limit16||elapsed>state.limit16)return true;
 // A real endpoint is required. Merely spending path budget is not progress.
 return !(state.lastHop&&state.lastHop.equals(l))&&
        !(state.arrivedAt16>=t.legAt&&now-state.arrivedAt16-(state.idle16||0)-quota16(state,now)<=140);
}
