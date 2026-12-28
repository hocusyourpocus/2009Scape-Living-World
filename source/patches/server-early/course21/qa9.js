load('../../brim21.js')
testEdges()
function testRopes(){
 var vs=[]
 for(var i=0;i<25;i++)vs.push(bot(i,0,centers[i].transform(2,0,-3)))
 for(var k=0;k<45;k++){
 eachAdvance(vs)
 vs.forEach(function(v){if(!v.done&&v.next<=step5){if(v.b.getLocation().getZ()===3){v.done=true;return}v.next=step5+4;brim21.run(v)}})
 }
 print('ROPE RESULTS',vs.filter(function(v){return !!v.done}).length,vs.length)
 vs.forEach(function(v){if(!v.done)print('ROPE FAILED',v.i,loc(v.b.getLocation()));AI.deregister(v.b.getUid())})
}
testRopes();testBrim(900)
