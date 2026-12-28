// A native death ends one outing. Keeping the old destination after respawn
// would train the route memory on the wrong origin and restart the same risk.
function deathCount16(r){
 return r&&r.events?Number(r.events.deaths)||0:0;
}
function endAfterDeath16(v,t){
 if(!t||t!==v.studyTrip16||t.deaths16===undefined||deathCount16(v.r11)<=t.deaths16)return false;
 // This is intentionally per actor. Keep other residents' routes independent.
 v.studyDenied16=v.studyDenied16||{};
 v.studyDenied16[t.target]=Math.max(v.studyDenied16[t.target]||0,age+1000);
 if(v.charmTrip14){v.charmTrip14=null;v.charmRetry14=Math.max(v.charmRetry14||0,age+300)}
 if(v.outing14)lw14Cancel(v);
 qaReport(v,'route_interrupted_death',t.target);
 return studyStop16(v,false,true);
}
