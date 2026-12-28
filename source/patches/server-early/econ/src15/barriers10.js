// Load after clayExtra10. Only round-owned scenery can change the shared
// base shield. NPC and player hits already subtract from the same meter.
var fieldBeforeWalls10=makeField9,equipBeforeWalls10=equip9
equip9=function(u,kind){
 if(kind==='barrier'&&u.g.barr[u.side]>=100)return false
 var ok=equipBeforeWalls10(u,kind)
 if(ok&&kind==='barrier')u.g.barr[u.side]=min(100,u.g.barr[u.side])
 return ok
}
makeField9=function(){
 fieldBeforeWalls10()
 var f=field9
 function place(id,x,y,kind,team){
 var l=find5(f.center.transform(x,y,0),1)
 if(!l)return
 SCB9.add(new Object5(id,l))
 f.all.push({id:id,l:l,kind:kind,side:team})
 }
 ;[-1,1].forEach(function(s,side){
 place(39615+side,10*s,-3,'foundation',side)
 place(39639+side,10*s,0,'gate',side)
 place(39669+side,9*s,4,'outerwall',side)
 place(39689+side,9*s,-2,'outergate',side)
 place(39611+side,4*s,10*s,'climb',side)
 })
}
function passClayWall10(u,n,climb){
 var p=u.b,l=p.getLocation(),m=n.l,dx=l.getX()-m.getX(),dy=l.getY()-m.getY()
 if(u.jump10>step5||p.isTeleporting())return
 var horizontal=Math.abs(dx)>=Math.abs(dy)
 var to=horizontal?m.transform(dx>0?-1:1,0,0):m.transform(0,dy>0?-1:1,0)
 if(distanceLoc(to,field9.center)>18||RM2.getObject(to)||RM2.isClipped(to)){tell9(u,'The far side is blocked. Approach from another side.');return}
 u.jump10=step5+4;u.source=null;u.target=null
 if(climb)p.animate(new Anim(828))
 put9(u,to)
}
function wallActionClay10(p,obj,op){
 var id=obj.getId(),kind=id<39615?'climb':id<39619?'foundation':id<39639?'wall':id<39669||id>=39719?'gate':id<39689?'outerwall':'outergate'
 var v=localClay10(p,obj,kind)
 if(!v)return
 var u=v.u,n=v.n,g=u.g,side=n.side,own=u.side===side,amount=g.barr[side]
 if(dist9(u,n)>2){tell9(u,'Move next to the barrier.');return}
 if(op==='climb'){passClayWall10(u,n,true);return}
 if(op==='go-through'){
 if(own||!amount)passClayWall10(u,n,false)
 else tell9(u,'Their gate is protected. Attack the outer barrier first.')
 return
 }
 if(op==='attack'){
 if(own){tell9(u,'That barrier protects your own team.');return}
 if(!amount){
 if(kind==='outergate')passClayWall10(u,n,false)
 else tell9(u,'That barrier has fallen. You can pass through the gate.')
 return
 }
 if(u.next>step5||u.safe>step5){tell9(u,'Wait before striking again.');return}
 u.next=step5+4;u.target=null;u.source=null
 p.animate(new Anim(u.style==='staff'?711:u.style==='bow'?426:422))
 g.barr[side]=max(0,amount-5-3*u.wep-(u.boost>step5?4:0))
 tell9(u,g.barr[side]?'Enemy barrier strength '+g.barr[side]+' / 100.':'Barrier breached. You may enter the gate.')
 return
 }
 if(!own){tell9(u,'Only the defending team can do that.');return}
 if(amount>=100){tell9(u,'Your barrier is at full strength.');return}
 if(!equip9(u,'barrier')){tell9(u,'Make a barrier at the kiln or withdraw one from your team table.');return}
 tell9(u,'Barrier strength '+g.barr[side]+' / 100.')
}
for(var wallID10=39611;wallID10<=39720;wallID10++){
 if(wallID10===39618)continue
 var doorClay10=wallID10>=39639&&wallID10<39669||wallID10>=39719
 if(doorClay10)listen9(wallID10,1,'go-through',wallActionClay10)
 listen9(wallID10,1,wallID10<39615?'climb':wallID10<39619?'build':wallID10<39639||doorClay10?'repair':'attack',wallActionClay10)
}

