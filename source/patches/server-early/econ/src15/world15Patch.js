// World object repairs. Always resolve the current child and live tile again at arrival.
;(function(){
var T=Java.type,R=T('core.game.world.map.RegionManager'),D=T('core.cache.def.impl.SceneryDefinition'),L=T('core.game.world.map.Location'),I=T('core.game.node.item.Item'),A=T('core.api.ContentAPIKt')
var IL=T('core.game.interaction.InteractionListeners'),F=T('kotlin.jvm.functions.Function2'),F3=T('kotlin.jvm.functions.Function3')
function location(a){return new L(a[0],a[1],a[2])}
function key(l){return l.getX()+','+l.getY()+','+l.getZ()}
function eq(l,x,y,z){return l.getX()===x&&l.getY()===y&&l.getZ()===z}
function say(p,m){p.sendMessage(m)}
function bit(p,k){return Number(A.getVarbit(p,k))}
function put(p,k,n){A.setVarbit(p,k,n,true)}
function ready(p,l,range){
 var a=p.getLocation()
 return p.isActive()&&a.getZ()===l.getZ()&&Math.max(Math.abs(a.getX()-l.getX()),Math.abs(a.getY()-l.getY()))<=range&&!p.isTeleporting()&&!p.getLocks().isMovementLocked()&&!p.inCombat()
}
function clear(l){return !(R.getClippingFlag(l)&0x200100)&&R.isTeleportPermitted(l)}
function jump(p,l){
 if(p.getLocks().isTeleportLocked()||p.isTeleBlocked()||!clear(l)){say(p,'You cannot reach the other side right now.');return false}
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(l);return true
}
function listen(id,action,fn,aim,scope,replace){
 if(IL.get(id,1,action))return
 var native=D.getOptionHandler(id,action)
 if(native&&!replace)return
 var b=Java.extend(F,{invoke:function(p,o){
  var l=o.getLocation()
  if(scope&&!scope(l))return native?!!native.handle(p,o,action):false
  var real=R.getObject(l)
  if(!real||!real.isActive()||real.getChild(p).getId()!==id)return true
  if(!ready(p,l,aim?5:3))return true
  fn(p,l,real)
  return true
 }})
 IL.add(id,1,Java.to([action],'java.lang.String[]'),new b())
 if(aim&&!IL.getOverride(1,id,action)&&!IL.getOverride(1,id)){
  var dest=Java.extend(F,{invoke:function(p,o){return aim(p,o.getLocation(),o)}})
  IL.addDestOverrides(1,Java.to([id],'int[]'),Java.to([action],'java.lang.String[]'),new dest())
 }
}
function withItem(id,targets,fn){
 targets.forEach(function(sc){
  if(IL.get(id,sc,1))return
  var b=Java.extend(F3,{invoke:function(p,a,b){
    var o=a.getId()===id?b:a,l=o.getLocation(),root=R.getObject(l)
    if(root&&root.isActive()&&ready(p,l,3)&&p.getInventory().getAmount(id)>0)fn(p,l,root)
    return true
  }})
  IL.add(id,sc,1,new b())
 })
}
function stand(p){return p.getLocation()}
function consume(p,need){
 var inv=p.getInventory(),took=[]
 for(var i=0;i<need.length;i++)if(inv.getAmount(need[i][0])<need[i][1])return false
 for(var j=0;j<need.length;j++)for(var k=0;k<need[j][1];k++){
  var v=new I(need[j][0],1)
  if(!inv.remove(v)){took.forEach(function(a){inv.add(a,false)});return false}
  took.push(v)
 }
 return true
}
// Only form 9775 offers Pass-through. Keep all coloured, locked forms intact.
var doors={"1863,4613,0":[9779,1153,3],"1912,4613,0":[9781,1155,3],"1912,4613,1":[9785,1162,1],"1860,4616,0":[9778,1152,2],"1915,4616,0":[9780,1154,2],"1915,4616,1":[9784,1161,2],"1865,4638,0":[9788,1158,1],"1885,4639,0":[9787,1157,1],"1865,4639,0":[9788,1158,1],"1865,4640,0":[9788,1158,1],"1860,4662,0":[9776,1149,0],"1915,4662,1":[9783,1160,2],"1863,4665,0":[9777,1150,1],"1912,4665,1":[9782,1159,3]}
function axis(l){var d=doors[key(l)];return d&&d[2]%2===1?[1,0]:[0,1]}
function doorStand(p,l){
 var a=p.getLocation(),dir=axis(l),side=dir[0]?(a.getX()-l.getX()):(a.getY()-l.getY())
 if(!side)return a
 return l.transform(dir[0]*(side<0?-1:1),dir[1]*(side<0?-1:1),0)
}
listen(9775,'pass-through',function(p,l,base){
 var info=doors[key(l)],a=p.getLocation()
 if(!info||base.getId()!==info[0]||bit(p,info[1])!==1||base.getChild(p).getId()!==9775)return
 if(!doorStand(p,l).equals(a)||l.equals(a)){say(p,'Stand directly in front of the opening.');return}
 jump(p,l.transform(l.getX()-a.getX(),l.getY()-a.getY(),0))
},doorStand)
// Three leaks on the lower deck. Fittings from the locker stay on the ship.
// Use carried materials first unless repair supplies are being drawn from the locker.
var hull={'1816,4830,0':[11223,1758],'1816,4832,0':[11222,1757],'1816,4834,0':[11221,1751]},kit='wf8:borrowed-ship-tools'
function locker(p){
 if([1751,1757,1758].every(function(v){return bit(p,v)>=2})){say(p,'All three leaks are sealed.');return}
 p.setAttribute(kit,java.lang.Boolean.TRUE)
 say(p,'You set out the locker supplies beside the leaks. Fill each hole, then waterproof it.')
}
function lockerSpot(l){return eq(l,1814,4832,0)}
listen(11246,'open',locker,null,lockerSpot,true)
listen(11247,'search',locker,null,lockerSpot,true)
function patch(p,l,root,step){
 var part=hull[key(l)]
 if(!part||root.getId()!==part[0]||bit(p,part[1])!==step||root.getChild(p).getId()!==11317+step)return
 var inv=p.getInventory(),borrowed=!!p.getAttribute(kit)
 if(!borrowed&&step===0){
  if(inv.getAmount(2347)<1||!consume(p,[[7148,2],[7150,10]])){say(p,'You need a hammer, two repair planks and ten tacks. Check the repair locker.');return}
 }
 if(!borrowed&&step===1&&!consume(p,[[1941,1]])){say(p,'You need swamp paste. Check the repair locker.');return}
 put(p,part[1],step+1)
 var done=[1751,1757,1758].every(function(v){return bit(p,v)>=2})
 if(done)p.removeAttribute(kit)
 say(p,done?'All three leaks are sealed.':step===0?'You nail the boards in place. Seal the gaps with swamp paste.':'You seal the gaps with swamp paste.')
}
function fill(p,l,b){patch(p,l,b,0)}
function seal(p,l,b){patch(p,l,b,1)}
listen(11317,'fill',fill)
listen(11318,'waterproof',seal)
withItem(7148,[11221,11222,11223,11317],fill)
withItem(1941,[11221,11222,11223,11318],seal)
// The local statue step must not start or finish the rest of King's Ransom.
function free(p,l,root){
 var stage=bit(p,3888),inv=p.getInventory()
 if(!eq(l,1867,4233,0)||root.getId()!==25943||[70,75].indexOf(stage)<0||root.getChild(p).getId()!==25942)return
 if(inv.getAmount(19)<1||inv.getAmount(4428)<1||![6979,6981,6983].some(function(id){return inv.getAmount(id)>0})){
  say(p,'The spell needs the animate rock scroll, the Holy Grail and a piece of granite.');return
 }
 put(p,3888,80)
 say(p,'Your spell breaks the stone prison and frees the king.')
}
listen(25942,'free',free)
withItem(4428,[25942,25943],free)
// Ice cave interactions. Clearing and reading are distinct. Repeat reading never awards XP.
var walls={'2011,5696,0':[5737,12,30,2000],'2015,5723,1':[5738,8,80,20000]}
function clearWall(p,l){
 var v=walls[key(l)]
 if(!v||bit(p,v[0])!==0)return
 if(p.getSkills().getLevel(v[1])<v[2]){say(p,'You need level '+v[2]+(v[1]===8?' Woodcutting':' Crafting')+' to clear this wall.');return}
 put(p,v[0],1)
 var flag='/save:wf8:cleared-'+v[0]
 if(!p.getAttribute(flag)){p.setAttribute(flag,java.lang.Boolean.TRUE);p.getSkills().addExperience(v[1],v[3])}
 say(p,'The writing is clear enough to study now.')
}
function study(p,l){
 if(eq(l,2011,5696,0)||eq(l,2042,5696,0)){say(p,'The markings show a skater sliding until a wall stops them. Plan each turn from a solid edge.');return}
 if(eq(l,2015,5723,1)){say(p,'A narrow passage runs above the ice. A drawing points to the far side of the crevice.');return}
 if(!eq(l,2016,5723,0)&&!eq(l,2032,5723,0))return
 if(bit(p,5733)===20)put(p,5733,21)
 say(p,'The pipe magnifies sound. A loud shout should scare the yeti away.')
}
function shout(p,l){
 if((!eq(l,2019,5723,0)&&!eq(l,2035,5723,0))||bit(p,5733)!==21)return
 put(p,5733,22)
 if(typeof p.sendChat==='function')p.sendChat('Aaaah!')
 say(p,'Your shout echoes below. The yeti falls quiet.')
}
;[41673,41676].forEach(function(id){listen(id,'clear',clearWall)})
;[41672,41674,41675,41677].forEach(function(id){listen(id,'study',study)})
listen(41679,'shout-in',shout)
var squeeze={41667:[1999,5726,0,2001,5726,1],41668:[2000,5726,1,1998,5726,0],41669:[2016,5726,0,2014,5726,1],41670:[2015,5726,1,2017,5726,0]}
Object.keys(squeeze).forEach(function(k){var s=squeeze[k];listen(+k,'squeeze-through',function(p,l){if(eq(l,s[0],s[1],s[2]))jump(p,new L(s[3],s[4],s[5]))})})

// The player starts on an edge. A stable personal route winds across the eight rows.
// Only adjacent, cardinal pad jumps are allowed. A fall returns the jumper to safety.
function grid(p){
 var name=String(p.getUsername()).toLowerCase(),v=7,tiles=[]
 for(var i=0;i<name.length;i++)v=(v*31+name.charCodeAt(i))%65521
 var x=1731+3*(v%4)
 for(var j=0;j<8;j++){
  var y=5085+j*3
  tiles.push(x+','+y+',2')
  v=(v*97+53)%65521
  if(v%3===0||j===7)continue
  var dir=(x===1731?1:x===1740?-1:v%2===0?1:-1)
  x+=dir*3;tiles.push(x+','+y+',2')
 }
 return tiles
}
function pad(l){return l.getZ()===2&&l.getX()>=1731&&l.getX()<=1740&&l.getX()%3===0&&l.getY()>=5085&&l.getY()<=5106&&l.getY()%3===0}
function border(l){return l.getZ()===2&&l.getX()>=1730&&l.getX()<=1741&&(l.getY()===5083||l.getY()===5108)}
function aimPad(p,l){
 var a=p.getLocation()
 if(pad(a)||border(a))return a
 if(a.getZ()===2&&a.getX()>=1730&&a.getX()<=1741&&((a.getY()<=5083&&l.getY()===5085)||(a.getY()>=5108&&l.getY()===5106)))return new L(l.getX(),l.getY()===5085?5083:5108,2)
 return a
}
function puff(p,l){
 var a=p.getLocation(),route=grid(p),here=route.indexOf(key(a)),next=route.indexOf(key(l)),dx=Math.abs(a.getX()-l.getX()),dy=Math.abs(a.getY()-l.getY())
 if(border(a)){
  if(dy!==2||dx>1){say(p,'Start with a puff directly beside the platform.');return}
  p.setAttribute('wf8:dream-origin',String(a.getY()))
  if((a.getY()===5083&&next===0)||(a.getY()===5108&&next===route.length-1)){jump(p,l);return}
 }else if(pad(a)){
  if(dx+dy!==3||dx&&dy){say(p,'Jump to a neighbouring puff in a straight line.');return}
  if(here>=0&&next>=0&&Math.abs(next-here)===1){jump(p,l);return}
 }else return
 var back=String(p.getAttribute('wf8:dream-origin'))==='5108'?5108:5083
 if(jump(p,new L(1734,back,2)))say(p,'The puff gives way. Try a different path from the platform.')
}
listen(16638,'jump-to',puff,aimPad,pad)
listen(16858,'jump-to',function(p,l){
 var a=p.getLocation()
 if(!pad(a)||a.getX()!==l.getX()||Math.abs(a.getY()-l.getY())!==2){say(p,'Jump from the nearest row to the edge directly ahead.');return}
 if(jump(p,l))p.removeAttribute('wf8:dream-origin')
},stand,border)
// The return portal remains usable even when a quest flag is absent on a saved character.
listen(11356,'enter',function(p,l){
 if(eq(l,2678,5214,2)&&ready(p,l,2))jump(p,new L(3110,3361,2))
},null,function(l){return eq(l,2678,5214,2)})

})()
