// The arena numbers pillars in columns of five. Slot 24 is the entry ladder.
var Br5=J(G5+'agility.brimhaven.BrimhavenArena'),disps5=field5(Br5,'DISPENSERS').get(null),brArena5=new Br5()
var brim21=(function(){
 var course=new (J(G5+'agility.brimhaven.BrimhavenCourse'))(),centers=[]
 for(var c=0;c<25;c++)centers.push(new L(2761+11*Math.floor(c/5),9546+11*(c%5),3))
 var ropes=[[2761,9545],[2760,9557],[2760,9568],[2760,9579],[2761,9591],[2772,9545],[2771,9557],[2771,9568],[2771,9579],[2772,9591],[2783,9545],[2783,9556],[2784,9568],[2783,9580],[2783,9591],[2794,9545],[2795,9557],[2795,9568],[2795,9579],[2794,9591],[2805,9545],[2806,9557],[2806,9568],[2806,9579],[2805,9591]]
 var interactions={
  '0-1':[2761,9549,3578],'0-5':[2764,9546,3559],
  '1-2':[2759,9559,3583],'1-0':[2761,9554,3578],'1-6':[2764,9557,3570],
  '2-1':[2759,9566,3583],'2-7':[2766,9569,3566],
  '3-8':[2764,9579,3553],
  '4-9':[2764,9590,3559],
  '5-0':[2769,9546,3561],'5-10':[2774,9545,3564],
  '6-1':[2769,9557,3570],'6-7':[2772,9559,3551],
  '7-2':[2767,9567,3566],'7-8':[2771,9570,3564],'7-6':[2772,9566,3551],
  '8-3':[2769,9579,3557],'8-7':[2771,9577,3564],
  '9-4':[2769,9590,3561],'9-14':[2777,9590,3565],
  '10-5':[2781,9545,3564],'10-15':[2785,9544,3583],
  '11-12':[2783,9562,3565],
  '12-11':[2783,9562,3565],'12-17':[2786,9568,3578],
  '13-14':[2783,9581,3551],
  '14-9':[2777,9590,3565],'14-13':[2783,9588,3551],'14-19':[2785,9592,3583],
  '15-16':[2794,9548,3551],'15-20':[2797,9546,3559],'15-10':[2792,9544,3583],
  '16-17':[2793,9559,3564],'16-15':[2794,9555,3551],
  '17-12':[2791,9568,3578],'17-16':[2793,9566,3564],
  '18-19':[2794,9582,3557],
  '19-18':[2794,9587,3553],'19-24':[2797,9590,3570],'19-14':[2792,9592,3583],
  '20-15':[2802,9546,3561],'20-21':[2805,9549,3557],
  '21-20':[2805,9554,3553],'21-22':[2805,9562,3565],
  '22-21':[2805,9562,3565],'22-23':[2805,9571,3578],
  '23-24':[2804,9584,3566],'23-22':[2805,9576,3578],
  '24-19':[2802,9590,3570],'24-23':[2806,9585,3566]
 }
 var options={3551:'walk-on',3553:'walk-on',3557:'walk-on',3559:'walk-across',3561:'walk-across',3564:'swing-across',3565:'climb-over',3566:'swing-on',3570:'walk-on',3578:'jump-on',3583:'climb-across'}
 // A raised saw can close the route for three ticks. Retry when the bridge opens.
 function walk(v,t){
  var b=v.b,p=b.getLocation()
  if(p.getZ()!==t.getZ())return false
  if(distanceLoc(p,t)===0)return true
  var way=PF.find(p,t),q=way.getPoints().peekLast()
  if(q&&q.getX()===t.getX()&&q.getY()===t.getY())way.walk(b)
  return false
 }
 function cell(p){return Math.round((p.getX()-2761)/11)*5+Math.round((p.getY()-9546)/11)}
 function recover(v,p){
  var nearest=ropes.map(function(r){return new L(r[0],r[1],0)}).sort(function(a,b){return distanceLoc(p,a)-distanceLoc(p,b)})
  for(var j=0;j<nearest.length;j++){
   var at=nearest[j],o=RM2.getObject(at)
   if(!o||o.getId()!==3610)continue
   if(distanceLoc(p,at)>1){
    var q=PF.find(p,at).getPoints().peekLast()
    if(!q||Math.abs(q.getX()-at.getX())+Math.abs(q.getY()-at.getY())>1)continue
    if(!walk(v,new L(q.getX(),q.getY(),0)))return
   }
   brArena5.interact(v.b,o,null);v.next=step5+6;return
  }
 }
 function edge(v,i,j){
  var b=v.b,s=interactions[i+'-'+j],dx=(j-i)/5|0,dy=dx?0:j-i
  // Walkable edges have live trap triggers which run in the native arena zone.
  if(!s){walk(v,centers[j].transform(-dx,-dy,0));return}
  var id=s[2],at=new L(s[0],s[1],3),o=RM2.getObject(at)
  if(id===3570){
   for(var k=-1;k<=1;k++){
    o=RM2.getObject(at.transform(0,k,0))
    if(o&&o.getId()>=3570&&o.getId()<=3572&&o.getCharge()!==500)break
   }
   if(k===2)return
  }else if(!o||o.getId()!==id)return
  var approach=course.getDestination(b,o)
  if(!approach)approach=id===3565?centers[i].transform(dx*4,dy*4,0):o.getLocation().transform(-dx,-dy,0)
  if(walk(v,approach)&&course.handle(b,o,options[id]))v.next=step5+(id===3578?14:8)
 }
 function run(v){
  var b=v.b,p=b.getLocation(),locks=b.getLocks()
  if(locks.isMovementLocked()||locks.isInteractionLocked()||b.getWalkingQueue().hasPath())return
  if(p.getX()<2752||p.getX()>=2816||p.getY()<9536||p.getY()>=9600)return
  if(p.getZ()===0){recover(v,p);return}
  if(p.getZ()!==3)return
  var goal=b.getAttribute('brim-tag')
  if(goal==null||b.getAttribute('brim-tagged',false))return
  var i=cell(p),j=+goal
  if(i<0||i>24||j<0||j>=24)return
  if(i!==j){
   var x=Math.floor(j/5)-Math.floor(i/5),y=j%5-i%5
   edge(v,i,i+(Math.abs(x)>Math.abs(y)?x>0?5:-5:y>0?1:-1));return
  }
  var l=disps5[j],o=RM2.getObject(l)
  if(!o||(o.getId()!==3608&&o.getId()!==3581))return
  if(Math.abs(p.getX()-l.getX())+Math.abs(p.getY()-l.getY())!==1){walk(v,l.transform(1,0,0));return}
  var n=b.getInventory().getAmount(2996)
  brArena5.interact(b,o,null)
  if(b.getInventory().getAmount(2996)>n){record5(v,2);v.w.tickets=n+1}
  stage5(v,0,6)
 }
 return {run:run,edge:edge,cell:cell}
})()
acts5.brim=brim21.run
