(function(){
 var count=0;
 function check(v){if(!v)throw Error("interruption check "+count);count++;}
 age=590;studyTrips16=4;
 var reports=[],cancel=0;
 lw14Enabled=function(){return true};
 lw14Cancel=function(v){v.outing14=null;cancel++};
 qaReport=function(v,k,n){reports.push(k+':'+n)};
 LW14Journey={leg:function(){throw Error("spurious route judgement")},interrupted:function(){throw Error("expected explicit reason")}};
 function create(n){
  return {studyTrip16:{target:'Taverley',deaths16:n},r11:{events:{deaths:n},journey14:{phase:'respawn',before:[1201]}},studyNav17:{a:true},hunterNav126:{},charmTrip14:{},outing14:{}};
 }
 var v=create(2),other=create(3),trip=v.studyTrip16;
 check(deathCount16({})===0);check(deathCount16(v.r11)===2);
 check(!endAfterDeath16(v,trip));check(studyTrips16===4);
 v.r11.events.deaths++;
 check(!endAfterDeath16(v,other.studyTrip16));
 check(endAfterDeath16(v,trip));check(!v.studyTrip16&&!v.hunterNav126&&!v.studyNav17&&!v.outing14&&!v.charmTrip14);
 check(v.studyDenied16.Taverley===1590&&v.charmRetry14===890);
 check(cancel===1&&studyTrips16===3&&v.next===598);
 check(reports.join(',')==='route_interrupted_death:Taverley');
 check(v.r11.journey14.phase==='respawn'&&v.r11.journey14.before[0]===1201&&v.r11.events.deaths===3);
 check(!endAfterDeath16(v,trip)&&!endAfterDeath16(v,null)&&studyTrips16===3);
 check(other.studyTrip16&&!other.studyDenied16);
 other.studyDenied16={Taverley:2600};other.r11.events.deaths+=2;
 check(endAfterDeath16(other,other.studyTrip16)&&other.studyDenied16.Taverley===2600);
 check(studyTrips16===2&&reports.length===2);
 print('PASS '+count+' post-death checks, single release, no route judgement, isolated cooldown, no gear or HP edits');
})();
