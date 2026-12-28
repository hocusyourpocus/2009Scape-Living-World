// Use the same scenery option as a player. Let its listener decide eligibility
// and timing. Being near the next room is never evidence of crossing.
function option21(v,x,y,id,index,delay){
 var b=v.b,pos=b.getLocation(),lock=b.getLocks()
 if(pos.getZ()!==0||b.getWalkingQueue().hasPath()||lock.isInteractionLocked()||lock.isMovementLocked()||b.isTeleporting())return false
 var o=RM2.getObject(0,x,y,id)
 if(!o||!o.isActive()||!o.isRenderable())return false
 var a=o.getInteraction(),opt=a.get(index)
 if(!opt)return false
 a.handle(b,opt);v.next=step5+delay;return true
}
function hall21(v){
 var b=v.b,p=b.getLocation(),x=p.getX(),y=p.getY()
 if(p.getZ()!==0)return false
 if(x>=2877){
  if(move5(v,new L(2877,3546,0),0))option21(v,2877,3546,15653,0,10)
  return false
 }
 if(y>=3546){
  var a=new L(2855,3546,0)
  if(move5(v,a,0)){
   if(walk21.path(a,new L(2855,3545,0)))move5(v,new L(2855,3545,0),0)
   else option21(v,2855,3546,15644,0,10)
  }
  return false
 }
 return true
}
function field21(v){
 var p=v.b.getLocation()
 if(p.getX()<1622||p.getX()>1641||p.getY()<4697||p.getY()>4710)return true
 option21(v,1641,4704,29460,0,24)
 return false
}
function wheat21(v,target){
 var b=v.b,a=b.getLocation()
 if(b.getWalkingQueue().hasPath()||a.getZ()!==0)return
 // Push a single live section toward the target. Pick another impling
 // if the maze changes or the adjacent wheat cannot be crossed.
 var dx=target.getX()-a.getX(),dy=target.getY()-a.getY()
 for(var k=0;k<2;k++){
  var side=(Math.abs(dx)>Math.abs(dy))!==(k===1),d=side?dx:dy
  if(Math.abs(d)<2)continue
  var u=side?(dx>0?1:-1):0,w=side?0:(dy>0?1:-1)
  for(var h=1;h<Math.abs(d)&&h<=16;h++){
   var l=a.transform(h*u,h*w,0),o=RM2.getObject(l)
   if(!o||String(o.getName())!=='Magical wheat')continue
   if(!o.getDefinition().getOptions()[4]||!walk21.ground(l.transform(u,w,0)))continue
   var pre=l.transform(-u,-w,0)
   if(distanceLoc(a,pre)&&!walk21.path(a,pre))continue
   if(move5(v,pre,0))option21(v,l.getX(),l.getY(),o.getId(),4,20)
   return
  }
 }
 v.imp=null;v.next=step5+16
}
function spears21(v,room){
 var p=v.b.getLocation(),r=room.getRoom()
 var traps=[[1926,4472],[1953,4473],[1975,4465],[1931,4451],[1961,4443],[1925,4428],[1943,4425],[1973,4424]],t=traps[r-1]
 if(!t||p.getZ()!==0)return false
 if(r<=3?p.getY()<t[1]:r===4?p.getX()>t[0]:r===5?p.getX()<t[0]:p.getY()>t[1])return true
 option21(v,t[0],t[1],16517,0,22);return false
}
