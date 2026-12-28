function testBrim(ticks){
 var vs=[]
 for(var i=0;i<6;i++)vs.push(bot(i,24,new L(2804+i%3,9589+2*Math.floor(i/3),3)))
 for(var k=0;k<ticks;k++){
  eachAdvance(vs)
  vs.forEach(function(v){
   if((v.i%2)!==(step5%2)||v.next>step5)return
   v.next=step5+4
   var b=v.b,p=b.getLocation()
   if(p.getZ()===0)v.falls=(v.falls||0)+1
   brim21.run(v)
  })
  if(k%100===0)print('ROUND',step5,vs.map(function(v){var b=v.b;return [v.w.tasks,brim21.cell(b.getLocation()),b.getAttribute('brim-tag'),b.getAttribute('brim-tagged')].join('/')}).join(' '))
 }
 vs.forEach(function(v){print('TICKETS',v.i,v.w.tasks,v.b.getInventory().getAmount(2996),loc(v.b.getLocation()),v.falls||0);AI.deregister(v.b.getUid())})
}
testBrim(850)
