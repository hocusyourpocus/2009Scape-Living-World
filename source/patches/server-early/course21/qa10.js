var steps=[[3349,2828,0,16536,3348,2828],[3354,2831,0,10857,3354,2830],[3354,2849,1,10865,3355,2848],[3364,2851,1,10860,3363,2851],[3375,2845,1,10868,3375,2845],[3372,2832,1,10863,3372,2832],[3362,2831,1,10886,3364,2832],[3356,2833,1,10857,3356,2832],[3357,2836,2,10863,3357,2836],[3356,2847,2,10859,3356,2846],[3359,2849,2,10863,3359,2849],[3372,2839,2,10860,3372,2841],[3370,2833,2,10865,3371,2834],[3364,2833,2,10859,3366,2834],[3358,2835,2,10857,3358,2834],[3358,2839,3,10865,3359,2838],[3358,2843,3,10888,3359,2842],[3370,2841,3,10859,3370,2843],[3370,2835,3,10868,3370,2835],[3360,2837,3,10857,3360,2836],[3040,4697,2,10859,3040,4696],[3042,4701,2,10865,3041,4702],[3048,4695,2,10859,3048,4697],[3047,4693,2,10865,3048,4694],[3042,4695,2,10857,3042,4694],[3046,4697,3,10859,3046,4699],[3043,4697,3,10851,3043,4696],[3044,4696,3,10856,3044,4695]]
function launch(s){return new L(s[4],s[5],s[2])}
function obj(s){return RM.getObject(spot(s))}
function probeStage(){
 var vs=[]
 steps.forEach(function(s,i){
 var l=launch(s),o=obj(s),v=bot(i,0,l),b=v.b
 vs.push(v)
 var d=course5.getDestination(b,o)
 print('PATHSTART',i,loc(l),o.getId(),tile(l),d?loc(d):'-')
 })
 for(var k=0;k<14;k++){
 eachAdvance(vs)
 if(k===1)vs.forEach(function(v){var s=steps[v.i];try{if(v.i===27)v.b.getSavedData().getActivityData().setTopGrabbed(true);course5.handle(v.b,obj(s),String(obj(s).getDefinition().getOptions()[0]))}catch(e){print('PERR',v.i,String(e))}})
 }
 vs.forEach(function(v){var s=steps[v.i],p=v.b.getLocation(),t=launch(steps[v.i===27?1:v.i+1]);print('PATHEND',v.i,loc(p),loc(t),p.getZ()===t.getZ()?leg(p,t):-2,v.b.getInventory().getAmount(6970));AI.deregister(v.b.getUid())})
}
probeStage()
