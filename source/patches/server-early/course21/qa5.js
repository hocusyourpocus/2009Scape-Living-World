function move5(v,l,r){
 var b=v.b,p=b.getLocation()
 if(distanceLoc(p,l)<=r)return true
 if(b.getWalkingQueue().hasPath())return false
 var way=PF.find(p,l),q=way.getPoints().peekLast()
 if(q&&q.getX()===l.getX()&&q.getY()===l.getY()&&p.getZ()===l.getZ())way.walk(b)
 else if(!v.miss){print('MISSING',v.i,v.j,loc(p),loc(l),tile(l));v.miss=1}
 return false
}
function bot(i,j,start){
 var b=new AI(start)
 var sk=b.getSkills()
 for(var h=0;h<24;h++){var lv=h<7?92:76+(i*5+h)%21;sk.setStaticLevel(h,lv);sk.setLevel(h,lv)}
 sk.setLifepoints(sk.getMaximumLifepoints());sk.updateCombatLevel()
 return {b:b,i:i,j:j,next:0,w:{tasks:0}}
}
function eachAdvance(vs){
 GW.setTicks(GW.getTicks()+1);GW.getPulser().updateAll()
 for(var n=0;n<vs.length;n++){var b=vs[n].b;if(b.isActive()){b.tick();b.reset()}}
 step5++
}
function testEdges(){
 var vs=[]
 for(var i=0;i<25;i++)for each(var dir in [-1,1,-5,5]){
  var j=i+dir;if(j<0||j>24||Math.abs(dir)===1&&Math.abs(i%5-j%5)!==1)continue
  vs.push(bot(i,j,start(i)))
 }
 for(var k=0;k<75;k++){
  eachAdvance(vs)
  vs.forEach(function(v){
   var b=v.b,p=b.getLocation()
   if(v.done||v.next>step5||b.getLocks().isMovementLocked()||b.getLocks().isInteractionLocked()||b.getWalkingQueue().hasPath())return
   if(brim21.cell(p)===v.j&&p.getZ()===3&&distanceLoc(p,centers[v.j])<5){v.done=true;return}
   v.next=step5+4
   if(p.getZ()===0)brim21.run(v)
   else if(brim21.cell(p)===v.i)brim21.edge(v,v.i,v.j)
  })
 }
 print('EDGE RESULTS',vs.filter(function(v){return v.done}).length,vs.length)
 vs.forEach(function(v){if(!v.done)print('FAILED',v.i,v.j,loc(v.b.getLocation()),v.b.getLocks().isMovementLocked(),v.b.getWalkingQueue().hasPath());AI.deregister(v.b.getUid())})
}
load('../../brim21.js')
testEdges()
