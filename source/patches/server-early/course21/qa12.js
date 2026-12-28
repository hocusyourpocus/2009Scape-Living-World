var Item=J('core.game.node.item.Item')
function use5(b,id,n){return b.getInventory().remove(new Item(id,n||1))}
load('../../pyramid21.js')
function pyrTest(ticks){
 var vs=[]
 for(var i=0;i<4;i++){
 var v=bot(i,0,new L(3345+i%2,2827+i%3,0));v.phase=0;v.w.cash=0;v.w.failed=0;v.logs={};vs.push(v)
 }
 for(var k=0;k<ticks;k++){
  eachAdvance(vs)
  vs.forEach(function(v){
   if((v.i%2)!==(step5%2)||v.next>step5)return
   var b=v.b,p=b.getLocation(),prior=v.phase
   v.next=step5+4;acts5.pyramid(v)
   if(v.phase!==prior){
    if(v.i===0&&v.w.tasks===0||v.phase!==prior+1)print('OBST',step5,v.i,prior,'->',v.phase,loc(p),v.w.tasks)
    v.logs[prior]=(v.logs[prior]||0)+1
   }
  })
 }
 vs.forEach(function(v){print('PYRAMID RESULTS',v.i,v.w.tasks,v.w.cash,v.w.failed,v.phase,loc(v.b.getLocation()),v.b.getInventory().getAmount(6970),Object.keys(v.logs).length);AI.deregister(v.b.getUid())})
}
pyrTest(1100)
