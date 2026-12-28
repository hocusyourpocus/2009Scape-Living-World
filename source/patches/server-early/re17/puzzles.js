// Three optional scene challenges using the supplied map, NPCs and controls.
// Positions, arrows and progress are local to a contestant. No world object is replaced.
;(function(r){
var J=Java.type,L=J('core.game.world.map.Location'),W=J('core.game.world.GameWorld'),A=J('core.api.ContentAPIKt')
var U=J('core.game.interaction.InterfaceListeners'),F6=J('kotlin.jvm.functions.Function6')
var IL=J('core.game.interaction.InteractionListeners'),F2=J('kotlin.jvm.functions.Function2')
var E=J('core.game.node.entity.player.link.emote.Emotes'),B=java.lang.Boolean
function loc(x,y){return new L(x,y,0)}
function say(p,m){p.sendMessage(String(m))}
function at(w,id){return w&&w.getId()===id}
function check(p,key){
 var s=r.get(p)
 if(!s||s.key!==key||!s.accepted||s.ended||!s.scene||!p.isActive()||p.inCombat()||W.getTicks()>=s.until||!r.near(p,s.scene,24))return null
 return s
}
function random(s,n){
 s.rand=(48271*(s.rand||1+s.seed%2147483646))%2147483647
 return Math.floor(n*s.rand/2147483647)
}
function bindUI(id,b,key,action){
 if(U.get(id,b))throw Error('Interface '+id+'/'+b+' is occupied')
 var call=Java.extend(F6,{invoke:function(p,c,op,button,slot,item){
  var s=check(p,key)
  if(!s||!c||c.getId()!==id||b!==Number(button)||!s.playing)return B.FALSE
  var m=p.getInterfaceManager(),view=id===188?m.getChatbox():m.getOpened()
  if(c!==view||!at(view,id))return B.FALSE
  action(p,s,b);return B.TRUE
 }})
 U.add(id,b,new call())
}
// The eight buttons on interface 188 have a different order from the emote tab.
var poses=['THINK','CRY','LAUGH','DANCE','CLIMB_ROPE','LEAN','GLASS_BOX','GLASS_WALL']
function nextMime(s){
 var v=random(s,8)
 if(s.pose===v)v=(v+1+random(s,7))%8
 s.pose=v
}
function actMime(p,s){
 var n=s.mime
 if(n&&n.isActive()){n.faceLocation(p.getLocation());n.animate(E[poses[s.pose]].getAnimation())}
 s.again=Number(W.getTicks())+12
}
function mimeMenu(p,s){
 s.playing=false
 r.ask(p,s,'Mime - '+s.score+' of 4 copied',['Watch the mime','Leave without a reward'],function(i){
  if(i!==0){r.leave(p,s);return}
  p.faceLocation(s.mime.getLocation())
  p.getInterfaceManager().openChatbox(188)
  s.playing=true
  actMime(p,s)
 })
}
function mimePlay(p,s,b){
 var answer=b-2
 p.animate(E[poses[answer]].getAnimation())
 s.playing=false
 p.getInterfaceManager().closeChatbox()
 if(answer===s.pose){
  s.score++;say(p,'A match! You have copied '+s.score+' out of 4.')
  if(s.score>=4){r.win(p,s);return}
  nextMime(s)
 }else say(p,'That was a different action. Watch the same move again.')
 mimeMenu(p,s)
}
for(var q=2;q<=9;q++)bindUI(188,q,'mime',mimePlay)
r.add('mime',{title:'Mime',start:function(p,s){
 s.score=0;nextMime(s)
 r.go(p,s,2007,4761,0)
 s.mime=r.actor(p,s,1056,2010,4761,0)
 for(var i=0;i<3;i++)r.actor(p,s,1057+i,2008+i,4759,0).faceLocation(loc(2009,4761))
 say(p,'Watch the mime and select the same action. The mime will repeat it if you wait.')
 mimeMenu(p,s)
},menu:mimeMenu,tick:function(p,s){
 if(s.playing&&W.getTicks()>=s.again&&at(p.getInterfaceManager().getChatbox(),188))actMime(p,s)
},cleanup:function(p,s){
 var m=p.getInterfaceManager()
 if(s.playing&&at(m.getChatbox(),188))m.closeChatbox()
}})
// The client shows each player's marker above a real map post.
// This deliberately avoids changing a post for every player on the server.
var posts=[[1967,5046],[1969,5049],[1972,5050],[1975,5049],[1977,5046],[1971,5036]]
var side=['west','north-west','north','north-east','east','south exit']
var Hints=J('core.game.node.entity.player.link.HintIconManager')
function clearMark(p,s){
 if(s.marker&&p.getHintIconManager().getIcon(s.markerSlot)===s.marker)Hints.removeHintIcon(p,s.markerSlot)
 s.marker=null
}
function pinMark(p,s){
 var a=posts[s.post]
 clearMark(p,s)
 var h=p.getHintIconManager(),slot=h.freeSlot()
 if(slot>=0){
  Hints.registerHintIcon(p,loc(a[0],a[1]),1,-1,slot,65,3)
  s.markerSlot=slot;s.marker=h.getIcon(slot)
 }
 p.getPacketDispatch().sendString('Score '+s.score+'/10',263,1)
 say(p,s.score>=10?'Ten points! Use the cave exit to the south.':'Tag the marked post to the '+side[s.post]+'.')
}
function changePost(s){
 var choices=[]
 for(var i=0;i<5;i++)if(i!==s.post&&i!==s.last)choices.push(i)
 s.post=choices[random(s,choices.length)]
}
function pinMenu(p,s){
 s.playing=false;s.manual=false
 r.ask(p,s,'Tag 10 marked posts, then exit south',[s.begun?'Continue playing':'Start Pinball','Leave without a reward'],function(i){
  if(i!==0){r.leave(p,s);return}
  s.begun=true;s.playing=true;s.manual=true
  A.openOverlay(p,263)
  pinMark(p,s)
 })
}
function pinClick(p,s,index){
 if(index===5){
  if(s.score>=10)return r.win(p,s)
  s.score=0;s.last=-1;changePost(s);say(p,'Too soon! Your score has been reset.')
  clearMark(p,s)
  p.getPacketDispatch().sendString('Score 0/10',263,1)
  pinMenu(p,s);return
 }
 if(s.score>=10){say(p,'Use the exit to the south to finish.');return}
 var now=Number(W.getTicks())
 if(s.last===index&&now-s.lastTick<3)return
 s.last=index;s.lastTick=now
 if(s.post===index){s.score++;say(p,'Tagged! '+s.score+' out of 10.')}
 else{s.score=0;say(p,'Wrong post! Your score has been reset.')}
 if(s.score===10)s.post=5;else changePost(s)
 pinMark(p,s)
}
function bindPost(id,index){
 var option=index===5?'exit':'tag',a=posts[index]
 if(IL.get(id,1,option))throw Error('Pinball control '+id+' is occupied')
 var fn=Java.extend(F2,{invoke:function(p,o){
  var s=check(p,'pinball')
  if(!s||!s.playing||!o||o.getId()!==id||!o.isActive())return B.FALSE
  var l=o.getLocation()
  if(l.getZ()!==0||l.getX()!==a[0]||l.getY()!==a[1]||!r.near(p,l,index===5?3:1))return B.FALSE
  pinClick(p,s,index);return B.TRUE
 }})
 IL.add(id,1,Java.to([option],'java.lang.String[]'),new fn())
}
for(var j=0;j<11;j++)bindPost(15000+j,Math.floor(j/2))
r.add('pinball',{title:'Pinball',start:function(p,s){
 s.score=0;s.last=-1;changePost(s)
 r.go(p,s,1972,5043,0)
 r.actor(p,s,3912,1970,5039,0).faceLocation(loc(1972,5043))
 r.actor(p,s,3913,1974,5039,0).faceLocation(loc(1972,5043))
 say(p,'Tag the post under the arrow. A miss or an early exit resets your score.')
 pinMenu(p,s)
},menu:pinMenu,cleanup:function(p,s){
 clearMark(p,s)
 var m=p.getInterfaceManager()
 if(at(m.getOverlay(),263))m.closeOverlay()
}})
// Interface 420 contains the hive models, example, four movement controls,
// individual piece buttons, a Build button and Close. Reorder pieces with
// the arrows. Chat mode is available independently for accessible play.
var parts=['Rounded roof','Plain box','Entrance hole','Legs']
function hiveStatus(p,s){
 say(p,'Top first: '+s.order.map(function(k,j){return (j===s.sel?'['+parts[k]+']':parts[k])}).join(', ')+'.')
}
function hivePaint(p,s){
 var d=p.getPacketDispatch()
 for(var i=0;i<4;i++){
  var part=s.order[i],x=s.sel===i?244:218,y=[33,77,118,159][i]
  d.sendRepositionOnInterface(420,10+part,x,y)
 }
 hiveStatus(p,s)
}
function hiveBuild(p,s){
 if(s.order.join('')==='0123'){s.playing=false;if(at(p.getInterfaceManager().getOpened(),420))p.getInterfaceManager().close();r.win(p,s);return true}
 say(p,'The hive does not fit. Put the roof above the plain box, the entrance below it and the legs last.')
 return false
}
function hiveSelect(p,s){
 var options=parts.map(function(k,i){return k+' ('+(s.order.indexOf(i)+1)+')'})
 options.push('Back')
 r.ask(p,s,'Choose a piece for row '+(s.sel+1),options,function(i){
  if(i<4){
   var old=s.order.indexOf(i);s.order[old]=s.order[s.sel];s.order[s.sel]=i
   hiveStatus(p,s)
  }
  hiveChat(p,s)
 })
}
function hiveChat(p,s){
 r.ask(p,s,'Hive - choose a row from the top',['1. '+parts[s.order[0]],'2. '+parts[s.order[1]],'3. '+parts[s.order[2]],'4. '+parts[s.order[3]],'Build or return'],function(i){
  if(i<4){s.sel=i;hiveSelect(p,s);return}
  r.ask(p,s,'Ready to build?',['Build','Rearrange','Return to the bee keeper'],function(k){
   if(k===2){hiveMenu(p,s);return}
   if(k===0&&hiveBuild(p,s))return
   hiveChat(p,s)
  })
 })
}
function hiveButton(p,s,button){
 var swap
 if(button===25){p.getInterfaceManager().close();hiveMenu(p,s);return}
 if(button===3){hiveBuild(p,s);return}
 if(button>=10)s.sel=s.order.indexOf(button-10)
 else if(button===4||button===5)s.sel=(4+s.sel+(button===4?-1:1))%4
 else{
  var next=s.sel+(button===1?-1:1)
  if(next<0||next>3){say(p,'That piece is at the edge already.');return}
  swap=s.order[next];s.order[next]=s.order[s.sel];s.order[s.sel]=swap;s.sel=next
 }
 hivePaint(p,s)
}
function hiveMenu(p,s){
 s.playing=false
 r.ask(p,s,'Rebuild the hive from the top',['Use the beehive controls','Arrange in chat','Leave without a reward'],function(i){
  if(i===2){r.leave(p,s);return}
  if(i===1){hiveChat(p,s);return}
  s.playing=true
  A.openInterface(p,420)
  say(p,'Select a piece or use left/right. Move it up/down, then press Build. Close for chat controls.')
  hivePaint(p,s)
 })
}
;[1,2,3,4,5,10,11,12,13,25].forEach(function(b){bindUI(420,b,'beekeeper',hiveButton)})
r.add('beekeeper',{title:'Bee Keeper',start:function(p,s){
 s.order=[0,1,2,3];s.sel=0
 for(var i=3;i>0;i--){var j=random(s,i+1),t=s.order[i];s.order[i]=s.order[j];s.order[j]=t}
 if(s.order.join('')==='0123')s.order.push(s.order.shift())
 r.go(p,s,1924,5041,0)
 r.actor(p,s,4416,1925,5041,0).faceLocation(loc(1924,5041))
 say(p,'Build a hive with its roof on top, then a plain box, the entrance and the legs.')
 hiveMenu(p,s)
},menu:hiveMenu,cleanup:function(p,s){
 if(s.playing&&at(p.getInterfaceManager().getOpened(),420))p.getInterfaceManager().close()
}})
})(R17)

