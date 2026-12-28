// Use V8's standard command gate and persistent per-character emote list.
;(function() {
 var T=Java.type, K='core.game.system.command.', registry=T(K+'CommandMapping').INSTANCE
 var Command=T(K+'Command'), admin=T(K+'Privilege').ADMIN, unit=T('kotlin.Unit').INSTANCE
 var Emotes=T('core.game.node.entity.player.link.emote.Emotes')
 var Unlock=Java.extend(T('kotlin.jvm.functions.Function2'),{invoke:function(player,args) {
  if(args && args.length>1){player.sendMessage('Usage: ::allemotes');return unit}
  var manager=player.getEmoteManager(), all=Emotes.values(), count=0
  for(var i=0;i<all.length;i++){
   if(!manager.isUnlocked(all[i]) && manager.unlock(all[i])) count++
  }
  manager.refresh()
  player.sendMessage(count ? 'Unlocked '+count+' emotes. All '+all.length+' are available.' : 'All '+all.length+' emotes are already unlocked.')
  player.sendMessage('Wear a skillcape to use the Skillcape emote.')
  return unit
 }})
 ;['allemotes','unlockemotes'].forEach(function(key) {
  registry.register(new Command(key,admin,'::'+key,'Unlock all emotes on this character.',new Unlock()))
 })
})()

;
// Early 2009 additions. Isolated state per participant, no global scene mutations.
var R17=(function(){
var T=Java.type,A=T('core.api.ContentAPIKt'),GW=T('core.game.world.GameWorld'),L=T('core.game.world.map.Location'),I=T('core.game.node.item.Item'),N=T('core.game.node.entity.npc.NPC'),Pulse=T('core.game.system.task.Pulse')
var D=T('core.game.dialogue.DialogueAction'),E=T('core.game.node.entity.player.link.emote.Emotes'),F1=T('kotlin.jvm.functions.Function1')
var list={},live=[],save='/save:re17-return',active='re17:active',lkey='re17:logout',empty=Java.to([],'java.lang.Object[]')
var rewards={mime:['GLASS_BOX','CLIMB_ROPE','LEAN','GLASS_WALL'],grave:['ZOMBIE_WALK','ZOMBIE_DANCE','ZOMBIE_HAND']}
function add(key,spec){if(list[key]||!spec.title||!spec.start||!spec.menu)throw Error('Bad definition '+key);list[key]=spec}
function get(p){for(var i=0;i<live.length;i++)if(live[i].p===p)return live[i];return null}
function now(){return Number(GW.getTicks())}
function say(p,t){p.sendMessage(String(t))}
function err(e){print('[Encounters] '+String(e)+' '+(e.stack||''))}
function close(p,s){
 var d=p.getDialogueInterpreter(),a=s.action;s.action=null;s.answer=null
 if(!a)return
 if(d.getActions().contains(a))d.getActions().remove(a)
 if(s.box&&s.box===p.getInterfaceManager().getChatbox())p.getInterfaceManager().closeChatbox()
 s.box=null
}
function ask(p,s,title,labels,fn){
 if(get(p)!==s||s.ended)return false
 if(labels.length<2||labels.length>5)throw Error('Choose two to five options')
 close(p,s)
 var d=p.getDialogueInterpreter(),im=p.getInterfaceManager()
 if(d.getDialogue()||d.getActions().size()){s.refresh=now()+3;return false}
 var token=++s.serial,until=s.until
 function answer(who,b){
   if(who!==p||get(p)!==s||s.ended||s.serial!==token||now()>=until)return false
   if(!p.isActive()||b<2||b>labels.length+1||b!==Math.floor(b))return false
   if(p.getProperties().getTeleportLocation()||p.isTeleporting()||p.inCombat())return false
   if(s.scene&&!near(p,s.scene,64)){leave(p,s);return false}
   if(!s.accepted&&!near(p,s.home,8)){leave(p,s);return false}
   ++s.serial;close(p,s);s.refresh=now()+5
   try{fn(b-2)}catch(e){err(e);leave(p,s);throw e}
   return true
 }
 var C=Java.extend(D,{handle:function(who,b){answer(who,Number(b))}})
 A.sendDialogueOptions(p,String(title),Java.to(labels,'java.lang.String[]'))
 s.box=im.getChatbox();s.answer=answer;s.count=labels.length;s.action=new C();d.addAction(s.action);s.refresh=now()+5
 return true
}
function near(p,l,n){var a=p.getLocation();return a.getZ()===l.getZ()&&Math.max(Math.abs(a.getX()-l.getX()),Math.abs(a.getY()-l.getY()))<=n}
function go(p,s,x,y,z){
 if(get(p)!==s||!s.accepted)return false
 var l=new L(x,y,z||0)
 if(!s.scene)p.setAttribute(save,new java.lang.String([s.home.getX(),s.home.getY(),s.home.getZ()].join(',')))
 s.scene=l;p.getWalkingQueue().reset();p.teleport(l);return true
}
function actor(p,s,id,x,y,z){
 if(get(p)!==s)return null
 var n=new N(id,new L(x,y,z||0))
 n.setRespawn(false);n.setWalks(false);n.setWalkRadius(0);n.setAttribute('re17:owner',p);s.actors.push(n);n.init();return n
}
function reward(p,s,id,n){
 var names=rewards[s.key],m=p.getEmoteManager(),i
 if(names&&!id){
   for(i=0;i<names.length;i++){
    var key=names[(i+s.seed)%names.length]
    if(E[key]&&!m.isUnlocked(E[key])){m.unlock(E[key]);say(p,'Emote unlocked. '+key.toLowerCase().replace(/_/g,' '));s.reward=key;return}
   }
   var outfits=s.key==='mime'?[3057,3058,3059,3060,3061]:[7592,7593,7594,7595,7596]
   for(i=0;i<outfits.length;i++){
    var k=outfits[(i+s.seed)%outfits.length]
    if(!p.getInventory().getAmount(k)&&!p.getEquipment().getAmount(k)&&!p.getBank().getAmount(k)){id=k;break}
   }
 }
 if(id===-1){s.reward='event';return}
 id=id||2528;n=n||1
 var item=new I(id,n),inv=p.getInventory()
 if(!inv.add(item,true)){if(!p.getBank().add(new I(id,n),true)){A.addItemOrDrop(p,id,n);say(p,'Both containers are full. Check the ground.')}else say(p,'Your reward was sent to your bank.')}
 s.reward=id;s.qty=n
}
function finish(p,s,success,id,count,logout){
 if(!s||get(p)!==s||s.ended||success&&!s.accepted)return false
 s.ended=true;s.won=success;s.serial++;live.splice(live.indexOf(s),1)
 p.removeAttribute(active)
 try{close(p,s)}catch(e){err(e)}
 try{if(list[s.key].cleanup)list[s.key].cleanup(p,s)}catch(e){err(e)}
 s.actors.forEach(function(n){try{if(n.isActive())n.clear()}catch(e){err(e)}})
 if(!logout)try{A.clearLogoutListener(p,lkey)}catch(e){err(e)}
 if(s.scene){
  var pending=p.getProperties().getTeleportLocation()
  if(near(p,s.scene,64)||(pending&&pending.equals(s.scene))){
   p.getWalkingQueue().reset()
   if(logout||!p.isActive()){p.getProperties().setTeleportLocation(null);p.setLocation(s.home)}else p.teleport(s.home)
  }
  p.removeAttribute('re17-return')
 }
 if(success){reward(p,s,id,count);say(p,'You completed '+list[s.key].title+'.')}
 return true
}
function win(p,s,id,n){return finish(p,s,true,id,n,false)}
function leave(p,s){return finish(p,s,false,0,0,false)}
function accept(p,s){
 if(s.ended||s.accepted||get(p)!==s)return false
 s.accepted=true;s.until=now()+900
 p.getWalkingQueue().reset()
 try{list[s.key].start(p,s)}catch(e){err(e);leave(p,s);throw e}
 return true
}
function invite(p,s){
 ask(p,s,list[s.key].title,['Help out','No thanks'],function(i){if(i===0)accept(p,s);else leave(p,s)})
}
function watch(p,s){
 if(s.ended)return true
 try{
  if(!p.isActive()){finish(p,s,false,0,0,true);return true}
  var queued=p.getProperties().getTeleportLocation()
  if(queued&&s.scene&&queued.equals(s.scene)&&now()<s.until)return false
  if(now()>=s.until||p.inCombat()||(!s.scene&&!near(p,s.home,s.accepted?15:8))||(s.scene&&!near(p,s.scene,64))){
   leave(p,s);say(p,'The random event has ended.');return true
  }
  if(s.accepted&&list[s.key].tick)list[s.key].tick(p,s)
  if(s.ended)return true
  var box=p.getInterfaceManager().getChatbox()
  if(!s.manual&&s.refresh<=now()&&(!box||box.getId()===137)&&!p.getInterfaceManager().getOpened()&&!p.getDialogueInterpreter().getDialogue()){
    close(p,s)
    if(s.accepted)list[s.key].menu(p,s);else invite(p,s)
    s.refresh=now()+6
  }
 }catch(e){err(e);leave(p,s);return true}
 return false
}
function start(p,key,seed,offer){
 if(!list[key]||get(p)||!p.isActive()||p.getAttribute('re-npc')||p.inCombat())return false
 var l=p.getLocation(),s={p:p,key:key,accepted:false,seed:(seed==null?Math.floor(Math.random()*1073741824):Number(seed))&1073741823,home:new L(l.getX(),l.getY(),l.getZ()),actors:[],serial:0,refresh:now()+6,until:now()+60}
 live.push(s);p.setAttribute(active,java.lang.Boolean.TRUE)
 try{
  var Logout=Java.extend(F1,{invoke:function(who){if(who===p)finish(p,s,false,0,0,true);return T('kotlin.Unit').INSTANCE}})
  A.registerLogoutListener(p,lkey,new Logout())
  if(offer){say(p,'Random event! '+list[key].title);invite(p,s)}else accept(p,s)
  if(!p.isArtificial()||offer){var Watch=Java.extend(Pulse,{pulse:function(){return watch(p,s)}});GW.getPulser().submit(new Watch(2))}
  return true
 }catch(e){leave(p,s);throw e}
}
function recover(p){
 if(get(p))return false
 var a=p.getAttribute(save);if(!a)return false
 var parts=String(a).split(',').map(Number)
 if(parts.length===3&&parts[0]>0&&parts[0]<16384&&parts[1]>0&&parts[1]<16384&&parts[2]>=0&&parts[2]<4){p.teleport(new L(parts[0],parts[1],parts[2]));p.removeAttribute('re17-return');return true}
 return false
}
function choose(p,i){var s=get(p);return !!(s&&s.answer&&s.answer(p,i+2))}
return {get:get,add:add,go:go,actor:actor,win:win,leave:leave,ask:ask,start:start,choose:choose,watch:watch,near:near,defs:list,recover:recover}
})()


;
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


;
// Native chest panel and player-specific appendage scenery. No global object changes.
;(function(R){
 var T=Java.type,L=T('core.game.world.map.Location'),A=T('core.api.ContentAPIKt'),RM=T('core.game.world.map.RegionManager')
 var IL=T('core.game.interaction.InteractionListeners'),UI=T('core.game.interaction.InterfaceListeners')
 var F2=T('kotlin.jvm.functions.Function2'),F6=T('kotlin.jvm.functions.Function6'),GW=T('core.game.world.GameWorld')
 function active(p,k){var s=R.get(p);return (s&&s.accepted&&s.key===k&&!s.ended&&p.isActive()&&!p.inCombat()&&GW.getTicks()<s.until)?s:null}
 function register(id,t,verb,fn){
  if(IL.get(id,t,verb))return
  var H=Java.extend(F2,{invoke:fn})
  IL.add(id,t,Java.to([verb],'java.lang.String[]'),new H())
 }
 var symbols=['NECKLACE','GOLD BAR','COINS','RING'],prizes=[[1635,1],[1654,1],[995,125],[995,640]]
 function paint(p,s,col){
  var d=p.getPacketDispatch()
  for(var row=0;row<3;row++)d.sendModelOnInterface(7750+((s.wheel[col]+row+3)%4),185,6+3*row+col,420)
 }
 function hints(p,s){
  p.getPacketDispatch().sendString('Match each middle picture to the word below it.<br>Use the arrows, then UNLOCK.<br>Attempts left: '+s.tries,185,25)
 }
 function open(p,s){
  var im=p.getInterfaceManager()
  if(im.getOpened()||!R.near(p,s.home,8))return
  s.chest=im.openComponent(185)
  if(!s.chest||s.chest.getId()!==185){s.chest=null;return}
  for(var j=0;j<3;j++){paint(p,s,j);p.getPacketDispatch().sendString(symbols[s.words[j]],185,15+j)}
  hints(p,s)
 }
 function arnavMenu(p,s){
  if(!R.near(p,s.home,8)){R.leave(p,s);return}
  R.ask(p,s,"Cap'n Arnav's treasure",['Open the lock','How does it work?','Leave the chest'],function(i){
   if(i===0)open(p,s)
   else if(i===1){p.sendMessage('Use the arrows to match each middle picture to the word below it.');p.sendMessage('Only unlocking a different combination uses another try.');arnavMenu(p,s)}
   else R.leave(p,s)
  })
 }
 function arnavBegin(p,s){
  var deck=[0,1,2,3],u=s.seed,i
  s.words=[];s.wheel=[];s.tries=2;s.lastGuess=null
  for(i=0;i<3;i++){s.words.push(deck.splice(u%deck.length,1)[0]);u=Math.floor(u/(4-i))}
  for(i=0;i<3;i++){s.wheel.push(u%4);u=Math.floor(u/4)}
  if(s.words.join('')===s.wheel.join(''))s.wheel[0]=(s.wheel[0]+1)%4
  s.prize=prizes[(s.seed+Math.floor(s.seed/11))%prizes.length]
  var around=[[1,0],[0,1],[-1,0],[0,-1],[1,1],[-1,-1],[-1,1],[1,-1]],dest=s.home
  for(i=0;i<8;i++){
   var v=around[(s.seed+i)%8],l=s.home.transform(v[0],v[1],0)
   if(!(RM.getClippingFlag(l)&0x200100)){dest=l;break}
  }
  s.captain=R.actor(p,s,2308,dest.getX(),dest.getY(),dest.getZ())
  p.sendMessage("Cap'n Arnav needs help opening a buried chest. You have two tries.")
  arnavMenu(p,s)
 }
 function pressed(p,component,opcode,button,slot,item){
  var s=active(p,'arnav')
  if(!s||!s.chest||component!==s.chest||p.getInterfaceManager().getOpened()!==s.chest||!R.near(p,s.home,8))return false
  var b=Number(button)
  if(Number(opcode)!==155||b<18||b>24)return false
  if(b!==18){var col=(b-19)%3;s.wheel[col]=(s.wheel[col]+(b<22?1:3))%4;paint(p,s,col);return true}
  var guess=s.wheel.join('')
  if(guess===s.words.join('')){R.win(p,s,s.prize[0],s.prize[1]);return true}
  if(s.lastGuess===guess){p.sendMessage('You already tried this combination. Turn a wheel.');return true}
  s.lastGuess=guess;s.tries--
  if(!s.tries){R.leave(p,s);p.sendMessage("The lock jams. Cap'n Arnav takes the chest and leaves.")}
  else{p.sendMessage('That combination did not work. You have one attempt left.');hints(p,s)}
  return true
 }
 R.add('arnav',{title:"Cap'n Arnav's Chest",start:arnavBegin,menu:arnavMenu,
  tick:function(p,s){if(!R.near(p,s.home,8))R.leave(p,s)},
  cleanup:function(p,s){
   var im=p.getInterfaceManager()
   if(s.chest&&im.getOpened()===s.chest)im.close()
   s.chest=null
  }})
 var H=Java.extend(F6,{invoke:pressed})
 if(!UI.get(185))UI.add(185,new H())
 register(2308,2,'talk-to',function(p,n){
  var s=active(p,'arnav')
  if(!s||s.captain!==n||!n.isActive()||!R.near(p,n.getLocation(),4))return true
  if(!p.getInterfaceManager().getOpened()){
   if(s.answer)R.choose(p,0);else open(p,s)
  }
  return true
 })
 var center=new L(2338,4747,0),places=[[2339,4747],[2338,4748],[2336,4747],[2338,4745]]
 function abyssMenu(p,s){
  R.ask(p,s,'Pull the odd appendage',['East','North','West','South','Leave without a reward'],function(n){
   if(n===4){R.leave(p,s);return}
   if(!R.near(p,center,0)){R.leave(p,s);return}
   if(n===s.odd){if((s.seed>>>6)%2)R.win(p,s,563,2);else R.win(p,s,556,6)}
   else{s.wrong++;p.sendMessage('That one matches two of its neighbours. Try the odd one.');abyssMenu(p,s)}
  })
 }
 function abyssBegin(p,s){
  var plain=(s.seed>>>2)%8,other=plain^([1,2,4][(s.seed>>>5)%3])
  s.odd=s.seed%4;s.bits=[];s.shapes=[];s.wrong=0
  for(var n=0;n<4;n++){
   s.bits[n]=A.getVarbit(p,874+n)
   s.shapes[n]=n===s.odd?other:plain
   A.setVarbit(p,874+n,s.shapes[n],false)
  }
  R.go(p,s,2338,4747,0)
  p.sendMessage('A teleportation fault! Operate the appendage that looks different.')
  abyssMenu(p,s)
 }
 R.add('abyss',{title:'Lost and Found',start:abyssBegin,menu:abyssMenu,
  cleanup:function(p,s){if(s.bits)for(var i=0;i<s.bits.length;i++)A.setVarbit(p,874+i,s.bits[i],false)}})
 function pull(p,obj){
  var s=active(p,'abyss')
  if(!s||!R.near(p,center,0))return true
  var l=obj.getLocation(),real=RM.getObject(l)
  if(!real||l.getZ()!==0||!real.isActive())return true
  var n=real.getId()-8994
  if(n<0||n>3||l.getX()!==places[n][0]||l.getY()!==places[n][1])return true
  var child=real.getChild(p)
  if(!child||child.getId()!==8998+s.shapes[n]||(obj.getId()!==child.getId()&&obj.getId()!==real.getId()))return true
  if(!s.answer)abyssMenu(p,s)
  R.choose(p,n)
  return true
 }
 var Aim=Java.extend(F2,{invoke:function(p,o){return active(p,'abyss')&&R.near(p,center,0)?center:o.getLocation()}})
 for(var i=8994;i<=9005;i++){
  register(i,1,'operate',pull)
  if(!IL.getOverride(1,i,'operate')&&!IL.getOverride(1,i))IL.addDestOverrides(1,Java.to([i],'int[]'),Java.to(['operate'],'java.lang.String[]'),new Aim())
 }
})(R17)

;
// 2009-era rescue events. All puzzle state and visual markers belong to the participant.
;(function(R){
var T=Java.type,A=T('core.api.ContentAPIKt'),L=T('core.game.world.map.Location'),RM=T('core.game.world.map.RegionManager')
var IL=T('core.game.interaction.InteractionListeners'),UI=T('core.game.interaction.InterfaceListeners'),F2=T('kotlin.jvm.functions.Function2'),F6=T('kotlin.jvm.functions.Function6')
var H=T('core.game.node.entity.player.link.HintIconManager'),Sc=T('core.game.node.scenery.Scenery')
function say(p,m){p.sendMessage(m)}
function rand(s,n){s.rng=(s.rng*1664525+1013904223)>>>0;return Math.floor(s.rng/4294967296*n)}
function shuffled(s,n){
 var a=[],i,j,t
 for(i=0;i<n;i++)a.push(i)
 for(i=n-1;i>0;i--){j=rand(s,i+1);t=a[i];a[i]=a[j];a[j]=t}
 return a
}
function opened(p,id){var c=p.getInterfaceManager().getOpened();return !!(c&&c.getId()===id)}
function shut(p,id){if(opened(p,id))p.getInterfaceManager().close()}
function actor(p,s,id,x,y,z){
 var a=R.actor(p,s,id,x,y,z)
 if(a){a.setWalks(false);a.setWalkRadius(0);a.setNeverWalks(true)}
 return a
}
function ready(p,s,key){
 return !!(s&&s.key===key&&s.accepted&&!s.ended&&p.isActive()&&!p.inCombat()&&R.near(p,s.scene||s.home,s.scene?14:8))
}
function hook(key,id,type,act,fn){
 if(IL.get(id,type,act))return
 var C=Java.extend(F2,{invoke:function(p,o){
  var s=R.get(p)
  if(!ready(p,s,key)||!o||o.getId()!==id||!o.isActive())return false
  if(type===2&&s.actors.indexOf(o)<0)return false
  if(!R.near(p,o.getLocation(),type===1?4:10))return false
  fn(p,s,o);return true
 }})
 IL.add(id,type,Java.to([act],'java.lang.String[]'),new C())
}
function exit(p,s,back){R.ask(p,s,'Leave without a reward?',['Keep helping','Leave'],function(i){if(i)R.leave(p,s);else back(p,s)})}

// Pete's original prison region has no usable scenery. Run the lock puzzle at the encounter site.
// Only event-local keys are used, keeping player-owned keys and full backpacks intact.
var shapes=['A','B','C','D']
function pshow(p,s,kind,caption){
 var im=p.getInterfaceManager(),c=im.getOpened()
 if(c&&c.getId()!==273)return
 if(!c)A.openInterface(p,273)
 p.getPacketDispatch().sendModelOnInterface(10734+kind,273,3,196)
 p.getPacketDispatch().sendString(caption,273,1)
}
function lever(p,s){
 if(s.prPhase!==0)return
 s.prPhase=1;s.prOrder=shuffled(s,4);s.prCode=shuffled(s,4);s.prTarget=rand(s,4)
 s.prSample=shapes[s.prCode[s.prTarget]]
 say(p,'Pete needs a key from balloon shape '+s.prSample+'.')
 pMenu(p,s)
}
function pop(p,s,kind){
 if(s.prPhase!==1){say(p,'Pete wants you to check the locks first.');pMenu(p,s);return}
 shut(p,273)
 if(kind!==s.prTarget){s.prLocks=Math.min(3,s.prLocks+1);s.prPhase=0;s.prMistakes++;say(p,'That balloon had the wrong key. The lock clicked shut.')}
 else{s.prPhase=2;say(p,'A key fell out. Give it to Pete.')}
 pMenu(p,s)
}
function hand(p,s){
 if(s.prPhase!==2)return
 s.prLocks--;s.prPhase=s.prLocks?0:3
 say(p,s.prLocks?'Pete opened one lock.':'All three locks are open.')
 pMenu(p,s)
}
function pMenu(p,s){
 if(s.prPhase===0)R.ask(p,s,'Prison Pete - '+s.prLocks+' locks left',['Pull the lever','Ask Pete for help','Leave'],function(i){
  if(i===0)lever(p,s)
  else if(i===1){say(p,'Match the sample to a balloon, then give me its key. A mistake can add a lock.');pMenu(p,s)}
  else exit(p,s,pMenu)
 })
 else if(s.prPhase===1){
  pshow(p,s,s.prTarget,'Match this balloon. Shape '+s.prSample)
  R.ask(p,s,'Pop shape '+s.prSample,s.prOrder.map(function(k){return 'Pop balloon '+shapes[s.prCode[k]]}).concat(['Check the sample']),function(i){
   if(i===4)pMenu(p,s);else pop(p,s,s.prOrder[i])
  })
 }else if(s.prPhase===2)R.ask(p,s,'One key found',['Give Pete the key','Check locks','Leave'],function(i){
  if(i===0)hand(p,s);else if(i===1){say(p,s.prLocks+' locks remain. Give Pete your key.');pMenu(p,s)}else exit(p,s,pMenu)
 })
 else R.ask(p,s,'The gate is open',['Escape with Pete','Check the locks'],function(i){if(!i)R.win(p,s);else pMenu(p,s)})
}
function pStart(p,s){
 s.rng=s.seed;s.prLocks=3;s.prMistakes=0;s.prPhase=0
 var x=s.home.getX(),y=s.home.getY(),z=s.home.getZ(),ids=[3118,3119,3120,3121,3122]
 var around=[[0,1],[1,0],[0,-1],[-1,0],[1,1],[1,-1],[-1,-1],[-1,1]]
 s.prActors=[]
 for(var k=0;k<around.length&&ids.length;k++){
  var a=x+around[k][0],b=y+around[k][1]
  if((RM.getClippingFlag(new L(a,b,z))&0x200100)!==0)continue
  s.prActors.push(actor(p,s,ids.shift(),a,b,z))
 }
 say(p,'Help Pete open the three locks. Each matching balloon holds a key.')
 pMenu(p,s)
}
hook('prison',3118,2,'talk-to',function(p,s){if(s.prPhase===2)hand(p,s);else pMenu(p,s)})
for(var ix=0;ix<4;ix++)hook('prison',3119+ix,2,'pop',function(p,s,o){pop(p,s,o.getId()-3119)})
R.add('prison',{title:'Prison Pete',menu:pMenu,start:pStart,cleanup:function(p){shut(p,273)},tick:function(p,s){if(!R.near(p,s.home,8))R.leave(p,s)}})

// Leo. The five coffins stay in Leo's care while you inspect and assign them.
var symbols=['Chef hat','Plant pot','Watering can','Pickaxe','Axe']
var contents=['Cake and kebab','Bowl and pot','Dibber and secateurs','Ore and apron','Logs and a bird nest']
function gReport(p,s){
 if(s.grDone===5){R.win(p,s);return}
 say(p,'Leo still needs help with '+(5-s.grDone)+' graves.')
 gMenu(p,s)
}
function gPick(p,s,i){
 if(s.grLocked[i]){say(p,'That coffin is already at rest.');gMenu(p,s);return}
 s.grPick=i;say(p,'Coffin '+(i+1)+' contains '+contents[s.grCoffins[i]].toLowerCase()+'.')
 gMenu(p,s)
}
function gPlace(p,s,i){
 if(s.grPick<0){say(p,'The stone shows a '+symbols[s.grMarks[i]].toLowerCase()+'.');gMenu(p,s);return}
 if(s.grFilled[i]){say(p,'That grave already has the correct coffin.');gMenu(p,s);return}
 if(s.grCoffins[s.grPick]!==s.grMarks[i]){s.grMiss++;say(p,'The belongings do not match that stone. Try another.');gMenu(p,s);return}
 s.grLocked[s.grPick]=true;s.grFilled[i]=true;s.grDone++;s.grPick=-1
 say(p,'Leo sets the coffin in place. '+s.grDone+' of 5 matched.')
 gMenu(p,s)
}
function gMenu(p,s){
 if(s.grDone===5){R.ask(p,s,'All five graves match',['Report to Leo','Review headstones'],function(i){if(!i)gReport(p,s);else{say(p,s.grMarks.map(function(k){return symbols[k]}).join(', '));gMenu(p,s)}});return}
 if(s.grPick<0)R.ask(p,s,'Check a coffin - west to east',s.grCoffins.map(function(k,i){return 'Coffin '+(i+1)+(s.grLocked[i]?' - matched':'')}),function(i){gPick(p,s,i)})
 else R.ask(p,s,contents[s.grCoffins[s.grPick]],s.grMarks.map(function(k,i){return (i+1)+'. '+symbols[k]+(s.grFilled[i]?' (full)':'')}),function(i){gPlace(p,s,i)})
}
function gStart(p,s){
 s.rng=s.seed;s.grLocked=[];s.grFilled=[];s.grCoffins=shuffled(s,5);s.grMarks=shuffled(s,5);s.grDone=0;s.grMiss=0;s.grPick=-1
 R.go(p,s,1928,5002,0);actor(p,s,3508,1929,5002,0)
 say(p,'Leo holds your coffins. Check each one, then choose its matching headstone.')
 say(p,'Use the graves or the menu. Talk to Leo to leave.')
 gMenu(p,s)
}
for(var gi=0;gi<5;gi++){
 hook('grave',12721+gi,1,'take-coffin',function(p,s,o){gPick(p,s,o.getId()-12721)})
 hook('grave',12716+gi,1,'read',function(p,s,o){var i=o.getId()-12716;say(p,'Carved on the stone: '+symbols[s.grMarks[i]]+'.')
  if(s.grPick>=0)R.ask(p,s,'Place here? '+symbols[s.grMarks[i]],['Place coffin','Keep looking'],function(j){if(!j)gPlace(p,s,i);else gMenu(p,s)})
  else gMenu(p,s)
 })
}
hook('grave',12731,1,'deposit',function(p,s){A.openDepositBox(p)})
hook('grave',3508,2,'talk-to',function(p,s){
 if(s.grDone===5)gReport(p,s)
 else R.ask(p,s,'Leo the gravedigger',['Check progress','Put coffin down','Leave'],function(i){
   if(i===0)gReport(p,s);else if(i===1){s.grPick=-1;gMenu(p,s)}else exit(p,s,gMenu)
 })
})
R.add('grave',{title:'Gravedigger',start:gStart,menu:gMenu})

// Molly. Native scene, matching model pairs, method 240 controls and a private tile marker.
function unmark(p,s){if(s.mHint>=0){var n=s.mHint;s.mHint=-1;H.removeHintIcon(p,n)}}
function mark(p,s){
 unmark(p,s)
 var node=new Sc(14976,new L(1868+s.mx,5128+s.my,0),10,0)
 s.mHint=H.registerHintIcon(p,node)
}
function cell(s){return s.my*5+s.mx}
function mMenu(p,s){
 if(s.mCaught){R.ask(p,s,'The twin is in custody',['Report to Molly','Check the pen'],function(i){if(!i)R.win(p,s);else mMenu(p,s)});return}
 if(!s.mOn){
  R.ask(p,s,'Molly - find my twin',['Use claw controls','Repeat the clue','Leave'],function(i){
   if(!i)engage(p,s)
   else if(i===1){clue(p,s);mMenu(p,s)}
   else exit(p,s,mMenu)
  })
  return
 }
 var k=s.mCells.indexOf(cell(s)),txt=String.fromCharCode(65+s.mx)+(5-s.my)+' - '+(k<0?'Empty':'Look '+(s.mLooks[k]+1))+' / Need '+(s.mLook+1)
 if(opened(p,240))p.getPacketDispatch().sendString('Tries = '+s.mTries,240,27)
 R.ask(p,s,txt,['Grab','Up','Down','Left','Right'],function(i){move(p,s,i)})
}
function clue(p,s){say(p,'Find the suspect dressed like Molly (look '+(s.mLook+1)+'). You have two grabs.')}
function engage(p,s){
 if(s.mCaught){mMenu(p,s);return}
 if(!p.getInterfaceManager().getOpened())A.openInterface(p,240)
 s.mOn=true;mark(p,s);mMenu(p,s)
}
function move(p,s,i){
 if(!s.mOn||s.mCaught||s.mTries<=0)return
 if(i===5){s.mOn=false;unmark(p,s);shut(p,240);mMenu(p,s);return}
 if(i===0){
  var k=s.mCells.indexOf(cell(s))
  if(k===s.mTarget){s.mCaught=true;s.mOn=false;unmark(p,s);shut(p,240);say(p,'The claw caught the matching suspect.');mMenu(p,s);return}
  s.mTries--;say(p,k<0?'The claw closed on empty space.':'That was the wrong suspect.')
  if(!s.mTries){say(p,'The twin got away.');R.leave(p,s);return}
 }else{
  var x=s.mx+[0,0,0,-1,1][i],y=s.my+[0,1,-1,0,0][i]
  if(x<0||x>4||y<0||y>4)say(p,'The claw cannot go farther that way.')
  else{s.mx=x;s.my=y;mark(p,s)}
 }
 mMenu(p,s)
}
function mStart(p,s){
 s.rng=s.seed;s.mLooks=shuffled(s,19).slice(0,5);s.mTarget=rand(s,5);s.mLook=s.mLooks[s.mTarget]
 s.mCells=shuffled(s,25).slice(0,5);s.mTries=2;s.mx=2;s.my=4;s.mHint=-1;s.mOn=false;s.mCaught=false
 R.go(p,s,1870,5136,0);actor(p,s,3892+s.mLook,1869,5136,0)
 s.mCells.forEach(function(v,i){actor(p,s,3852+s.mLooks[i],1868+v%5,5128+Math.floor(v/5),0)})
 clue(p,s);mMenu(p,s)
}
hook('molly',14978,1,'use',function(p,s){engage(p,s)})
for(var mi=0;mi<19;mi++){
 hook('molly',3892+mi,2,'talk-to',function(p,s){if(s.mCaught){R.win(p,s);return}clue(p,s);mMenu(p,s)})
 hook('molly',3852+mi,2,'grab',function(p,s,o){
  var i=s.mLooks.indexOf(o.getId()-3852)
  if(i>=0){if(!s.mOn)engage(p,s);if(s.mCells[i]===cell(s))move(p,s,0);else say(p,'Move the claw above that suspect first.')}
 })
}
function bind(button){
 if(UI.get(240,button))return
 var C=Java.extend(F6,{invoke:function(p,c,op,b,slot,item){
  var s=R.get(p)
  if(!ready(p,s,'molly')||!s.mOn||!opened(p,240)||!c||c.getId()!==240||Number(b)!==button)return java.lang.Boolean.FALSE
  move(p,s,button-28);return java.lang.Boolean.TRUE
 }})
 UI.add(240,button,new C())
}
for(var mb=28;mb<=33;mb++)bind(mb)
R.add('molly',{title:'Evil Twin',start:mStart,menu:mMenu,cleanup:function(p,s){unmark(p,s);shut(p,240)}})
})(R17)


;
// Visitors that can turn up while working outdoors. Their answers are private to each player.
;(function(R){
var T=Java.type,IL=T('core.game.interaction.InteractionListeners'),F3=T('kotlin.jvm.functions.Function3'),F2=T('kotlin.jvm.functions.Function2')
var N=T('core.cache.def.impl.NPCDefinition'),I=T('core.game.node.item.Item'),ID=T('core.cache.def.impl.ItemDefinition'),L=T('core.game.world.map.Location'),RM=T('core.game.world.map.RegionManager')
var A=T('core.api.ContentAPIKt'),Anim=T('core.game.world.update.flag.context.Animation')
function say(p,t){p.sendMessage(t)}
function label(i){return String(ID.forId(i).getName())}
function spawn(p,s,id,j){
 var a=s.home,steps=[[0,1],[1,0],[0,-1],[-1,0],[1,1],[1,-1],[-1,-1],[-1,1]]
 for(var i=0;i<8;i++){
  var d=steps[(i+j)%8],l=a.transform(d[0],d[1],0)
  if((RM.getClippingFlag(l)&0x200100)!==0||s.actors.some(function(n){return n.getLocation().equals(l)}))continue
  var n=R.actor(p,s,id,l.getX(),l.getY(),l.getZ());n.faceLocation(a);return n
 }
 return null
}
function refresh(p,s){R.defs[s.key].menu(p,s)}
function abort(p,s){say(p,'You decide to get back to work.');R.leave(p,s)}
function pay(p,s,id,n){say(p,'You receive '+(n>1?n+' x ':'')+label(id)+'.');R.win(p,s,id,n||1)}
function choice(p,s,t,labels,fn){R.ask(p,s,t,labels,function(i){if(!R.near(p,s.home,8)){R.leave(p,s);return}fn(i)})}
function visitor(key,title,id,intro,menu){
 R.add(key,{title:title,start:function(p,s){
  if(id)s.visitor=spawn(p,s,id,0)
  s.stage=0;intro(p,s);menu(p,s)
 },menu:menu})
}
function gem(p,s){
 var k=[1623,1621,1619,1617,995,995,995,995][s.seed%8]
 pay(p,s,k,k===995?50+(s.seed%301):1)
}
visitor('hand',"Cap'n Hand",2539,function(p,s){
 say(p,'The captain studies your face. He seems to have mistaken you for a rival sailor.')
},function(p,s){
 if(s.stage===1){choice(p,s,'An apology from the captain',['Accept his apology','Walk away'],function(i){if(i===0)gem(p,s);else abort(p,s)});return}
 choice(p,s,'Have we met at sea?',["You have the wrong person.",'What ship?','Leave'],function(i){
  if(i===2){abort(p,s);return}
  if(i===1){say(p,'He describes a vessel you have never seen.');refresh(p,s);return}
  s.stage=1;say(p,'The captain lowers his weapon and offers compensation.');refresh(p,s)
 })
})
visitor('gift','A mysterious visitor',410,function(p,s){say(p,'An old traveller holds out a little parcel.')},function(p,s){
 choice(p,s,'A gift from a stranger',['Accept the gift','Ask what is inside','Decline'],function(i){
  if(i===1){say(p,'The traveller offers you some spare gems or coins.');refresh(p,s);return}
  if(i===2)abort(p,s);else gem(p,s)
 })
})
var questions=[
 ['Who needs your bank PIN?',['A stranger','Nobody else','A clan recruiter'],1],
 ['A stranger offers to double your coins.',['Keep the coins','Trade your coins','Give a rare item'],0],
 ['A player asks for your password.',['Whisper it','Send half of it','Refuse'],2],
 ['Where should you keep valuables?',['On the ground','In the bank','With a stranger'],1]
]
visitor('guard','Security Guard',4375,function(p,s){
 s.quiz=questions[s.seed%questions.length];say(p,'The guard has one quick question about keeping your belongings safe.')
},function(p,s){
 var q=s.quiz
 choice(p,s,q[0],q[1].concat(['End conversation']),function(i){
  if(i===3){abort(p,s);return}
  if(i!==q[2]){say(p,'That would put your belongings at risk. Try again.');refresh(p,s);return}
  if(p.getInventory().getAmount(9003)||p.getBank().getAmount(9003))pay(p,s,995,100)
  else pay(p,s,9003,1)
 })
})
var mixes=[[269,189],[267,169],[2481,2454],[265,163],[3000,3026],[263,157],[261,3018],[259,145],[257,139],[2998,6687],[255,3010],[253,115],[251,175],[249,121]]
visitor('jekyll','Dr Jekyll and Mr Hyde',2540,function(p,s){
 s.mix=[249,121]
 for(var i=0;i<mixes.length;i++)if(p.getInventory().getAmount(mixes[i][0])>0){s.mix=mixes[i];break}
 say(p,'The doctor needs a herb for his next potion.')
},function(p,s){
 if(s.stage===1){
  choice(p,s,'Mr Hyde is getting agitated.',['Calm him down','Back away'],function(i){
   if(i===1){abort(p,s);return}
   if(s.hyde&&s.hyde.isActive())s.hyde.clear()
   s.visitor=spawn(p,s,2540,0);s.stage=0;refresh(p,s)
  });return
 }
 choice(p,s,'Dr Jekyll needs '+label(s.mix[0]).toLowerCase(),['Give one herb','I have no herbs','Ask about the potion','Keep him waiting','Leave'],function(i){
  if(i===4){abort(p,s);return}
  if(i===3){
   if(s.visitor&&s.visitor.isActive())s.visitor.clear()
   s.hyde=spawn(p,s,2541+Math.min(5,Math.floor(p.getProperties().getCurrentCombatLevel()/23)),0)
   s.stage=1;refresh(p,s);return
  }
  if(i===2){say(p,'Trade one '+label(s.mix[0])+' for '+label(s.mix[1])+'.');refresh(p,s);return}
  if(i===1){pay(p,s,117,1);return}
  var inv=p.getInventory(),h=s.mix[0]
  if(!inv.getAmount(h)||!inv.remove(new I(h,1),true)){say(p,'You do not have that clean herb.');refresh(p,s);return}
  pay(p,s,s.mix[1],1)
 })
})
var compass=['North','East','South','West']
function frogs(p,s){
 if(s.stage===0){
  var opts=compass.map(function(d,i){return d+(s.crown===i?' - a tiny gold crown':' - a green frog')})
  choice(p,s,'Find the enchanted royal',opts.concat(['Leave']),function(i){
   if(i===4){abort(p,s);return}
   if(i!==s.crown){
    ++s.misses;say(p,'The frog croaks and hops away from you.')
    if(s.misses%3===0){s.stage=2;say(p,'The enchantment makes you croak. Apologise to try again.')}
    frogs(p,s);return
   }
   s.stage=1;frogs(p,s)
  });return
 }
 if(s.stage===2){choice(p,s,'A chorus of croaks!',['Apologise','Leave'],function(i){if(i)abort(p,s);else{s.stage=0;frogs(p,s)}});return}
 choice(p,s,'Break the royal enchantment?',['Kiss the frog','Check the crown again','Decline'],function(i){
  if(i===2){abort(p,s);return}
  if(i===1){s.stage=0;frogs(p,s);return}
  s.actors.forEach(function(n){if(n.isActive())n.clear()})
  spawn(p,s,2474+(s.seed%2),s.crown);s.stage=3
  say(p,'The curse lifts! Use your frog token on Thessalia in Varrock for a costume or a mask.')
  pay(p,s,6183,1)
 })
}
visitor('frog','The royal frogs',0,function(p,s){
 s.misses=0;s.crown=(s.seed>>>4)%4
 for(var j=0;j<4;j++)spawn(p,s,j===s.crown?2471:2469,j)
 say(p,'One of these frogs is wearing a tiny crown. Can you break the spell?')
},frogs)
function exchange(p,npc){
 var d=p.getDialogueInterpreter(),im=p.getInterfaceManager(),inv=p.getInventory()
 if(d.getDialogue()||d.getActions().size()||R.get(p)||!inv.getAmount(6183)||!npc.isActive()||npc.getId()!==548||!R.near(p,npc.getLocation(),3))return true
 var spent=false,options=[[6188],[6184,6185],[6186,6187]],at=Number(A.getWorldTicks())
 var H=Java.extend(T('core.game.dialogue.DialogueAction'),{handle:function(q,b){
   if(q!==p||spent||b<2||b>5)return
   spent=true
   if(b===5||!npc.isActive()||!R.near(p,npc.getLocation(),3)||!inv.getAmount(6183)||Number(A.getWorldTicks())-at>80)return
   var ids=options[b-2]
   if(inv.freeSlots()+(inv.getAmount(6183)===1?1:0)<ids.length){say(p,'Make room for your outfit first.');return}
   if(!inv.remove(new I(6183),true))return
   var got=[]
   for(var j=0;j<ids.length;j++){
    if(!inv.add(new I(ids[j]),true)){got.forEach(function(k){inv.remove(new I(k),true)});inv.add(new I(6183),true);return}
    got.push(ids[j])
   }
   say(p,'Thessalia exchanges your frog token.')
 }})
 A.sendDialogueOptions(p,'Spend one frog token',Java.to(['Frog mask','Prince outfit','Princess outfit','Cancel'],'java.lang.String[]'));d.addAction(new H());return true
}
if(!IL.get(6183,548,2)){
 var Exchange=Java.extend(F3,{invoke:function(p,a,b){return exchange(p,a.getId()===548?a:b)}})
 IL.add(6183,548,2,new Exchange())
}
;[2469,2470,2471,2472,2539,2540,410,4375].forEach(function(id){
 if(IL.get(id,2,'talk-to')||N.getOptionHandler(id,'talk-to')||id===4375||id===410)return
 var H=Java.extend(F2,{invoke:function(p,n){
  var s=R.get(p)
  if(!s||s.actors.indexOf(n)<0||!n.isActive()||!R.near(p,n.getLocation(),4))return false
  if(s.key==='frog'&&s.stage===0){var j=s.actors.indexOf(n);if(j<4)R.choose(p,j)}
  else refresh(p,s)
  return true
 }})
 IL.add(id,2,Java.to(['talk-to'],'java.lang.String[]'),new H())
})
})(R17)


;
// Strange box. Keep copies on the event rather than introducing hard-to-remove inventory items.
;(function(r){
var J=Java.type,A=J('core.api.ContentAPIKt'),G=J('core.game.world.GameWorld'),UI=J('core.game.interaction.InterfaceListeners'),RM=J('core.game.world.map.RegionManager')
var F=J('kotlin.jvm.functions.Function6'),B=J('java.lang.Boolean'),names=['Circle','Square','Pentagon','Star','Triangle'],cap=3
function alive(p,s){
 return s&&s.key==='box'&&s.accepted&&!s.ended&&r.get(p)===s&&p.isActive()&&!p.inCombat()&&G.getTicks()<s.until&&r.near(p,s.home,8)
}
function draw(s,n){
 s.randomBox=48271*s.randomBox%2147483647
 return Math.floor(n*s.randomBox/2147483647)
}
function shuffle(s,a){
 for(var k=a.length-1;k>0;k--){var j=draw(s,k+1),v=a[k];a[k]=a[j];a[j]=v}
 return a
}
function roll(s){
 var shapes=shuffle(s,[0,1,2,3,4]).slice(0,3),numbers=shuffle(s,[1,2,3,4,5,6,7,8,9]).slice(0,3)
 var query=draw(s,3),askShape=draw(s,2)===0,faces=[],answers=[],models=[],clues=[]
 for(var j=0;j<3;j++){
  var a=names[shapes[j]],n=String(numbers[j])
  faces.push([a,n]);clues.push(a+' '+n);answers.push(askShape?a:n)
  // Each opposing pair of cube faces has its own orientation in the supplied cache.
  models[j]=11058+shapes[j]*3+j;models[j+3]=11028+numbers[j]*3+j
 }
 var title=askShape?'Which shape contains '+numbers[query]+'?':'Which number is in the '+names[shapes[query]].toLowerCase()+'?'
 s.puzzle={faces:faces,models:models,clue:clues.join(' / '),title:title,query:query,shape:askShape,options:shuffle(s,answers)}
}
function closed(p,s){
 var m=p.getInterfaceManager(),c=s.panel;s.panel=null
 if(c&&m.getOpened()===c)m.close()
}
function duplicate(p,s){
 if(s.boxes<cap){s.boxes++;p.sendMessage('The box multiplied. You now have '+s.boxes+' to solve.')}
 else p.sendMessage('The boxes are rattling. Solve the three you have.')
 s.multiplyAt=Number(G.getTicks())+60
}
function solve(p,s,old,index){
 if(!alive(p,s)||s.puzzle!==old||index<0||index>2)return false
 s.puzzle=null
 closed(p,s)
 var correct=old.options[index]===old.faces[old.query][old.shape?0:1]
 if(!correct)duplicate(p,s)
 else if(--s.boxes===0){r.win(p,s,995,50+draw(s,151));return true}
 else{p.sendMessage('Correct. One box disappears.');s.multiplyAt=Number(G.getTicks())+60}
 roll(s);menu(p,s);return true
}
function menu(p,s){
 if(!alive(p,s)){r.leave(p,s);return}
 var t=s.puzzle
 r.ask(p,s,'Strange box - '+s.boxes+' remaining',['Open the box','Read the faces in chat','Leave without a reward'],function(k){
  if(k===2||!alive(p,s)){r.leave(p,s);return}
  var pd=p.getPacketDispatch()
  if(k===1){
   p.sendMessage(t.clue)
   r.ask(p,s,t.title,t.options.concat(['Back']),function(choice){
    if(choice===3)menu(p,s);else solve(p,s,t,choice)
   })
   return
  }
  A.openInterface(p,190)
  var c=p.getInterfaceManager().getOpened()
  if(!c||c.getId()!==190){p.sendMessage('Choose the chat option to read the faces.');return}
  s.panel=c
  for(var j=0;j<6;j++)pd.sendModelOnInterface(t.models[j],190,1+j,390)
  pd.sendString(t.title,190,7)
  for(var n=0;n<3;n++)pd.sendString(t.options[n],190,11+n)
  p.sendMessage(t.clue)
 })
}
;[8,9,10,14].forEach(function(button){
 if(UI.get(190,button))throw Error('Strange box control already claimed '+button)
 var Listener=Java.extend(F,{invoke:function(p,c,op,b,slot,id){
  var s=r.get(p)
  if(!alive(p,s)||!c||c!==s.panel||c!==p.getInterfaceManager().getOpened()||c.getId()!==190||button!==Number(b))return B.FALSE
  if(button===14){closed(p,s);menu(p,s);return B.TRUE}
  return solve(p,s,s.puzzle,button-8)?B.TRUE:B.FALSE
 }})
 UI.add(190,button,new Listener())
})
r.add('box',{title:'Strange box',start:function(p,s){
 var l=s.home,spots=[[0,1],[1,0],[0,-1],[-1,0],[1,1],[-1,-1],[1,-1],[-1,1]]
 for(var i=0;i<spots.length;i++){
  var offset=spots[(s.seed+i)%spots.length],v=l.transform(offset[0],offset[1],0)
  if((RM.getClippingFlag(v)&0x200100)!==0||RM.getObject(v))continue
  r.actor(p,s,410,v.getX(),v.getY(),v.getZ()).faceLocation(l)
  break
 }
 s.boxes=1;s.randomBox=1+s.seed;s.multiplyAt=Number(G.getTicks())+60
 p.sendMessage('The Mysterious Old Man offers a strange box. Wrong answers and long waits can create up to three boxes.')
 roll(s);menu(p,s)
},menu:menu,tick:function(p,s){
 if(!r.near(p,s.home,8)){r.leave(p,s);return}
 if(Number(G.getTicks())>=s.multiplyAt&&s.boxes<cap)duplicate(p,s)
},cleanup:closed})
})(R17)

;
// Skill incidents. All broken tools and loose parts stay inside the event.
// Real inventory and equipment are never swapped, deleted or placed on the floor.
;(function(R){
var T=Java.type,A=T('core.api.ContentAPIKt'),M=T('core.game.world.map.RegionManager'),G=T('core.game.world.update.flag.context.Graphics')
var Item=T('core.game.node.item.Item'),Obj=T('core.game.node.scenery.Scenery'),Packet=T('core.net.packet.PacketRepository')
var Ctx=T('core.net.packet.context.BuildSceneryContext'),Add=T('core.net.packet.out.ConstructScenery'),Del=T('core.net.packet.out.ClearScenery')
var GW=T('core.game.world.GameWorld')
var picks=[1265,1267,1269,1273,1271,1275],axes=[1351,1349,1353,1361,1355,1357,1359,6739],tackle=[303,307,309,301,311,305]
var dirs=['north','east','south','west'],dx=[0,1,0,-1],dy=[1,0,-1,0]
function say(p,t){p.sendMessage(t)}
function tool(p,list){for(var i=list.length-1;i>=0;i--)if(p.getEquipment().getAmount(list[i])||p.getInventory().getAmount(list[i]))return i;return 0}
function closePreview(p,h){
 if(h.preview&&h.preview===p.getInterfaceManager().getChatbox())p.getInterfaceManager().closeChatbox()
 h.preview=null
}
function scene(p,s){
 var h=s.hazard,t=s.home,v=h.place
 for(var i=0;i<4;i++){
  var j=(v+i)%4,l=t.transform(dx[j],dy[j],0)
  if(M.getObject(l))continue
  h.spot=l
  if(s.key==='rock')p.getPacketDispatch().sendPositionedGraphics(new G(86),l)
  if(s.key==='ent'||s.key==='bigfish')R.actor(p,s,s.key==='ent'?7084:390,l.getX(),l.getY(),l.getZ())
  if(s.key==='whirlpool'){
   h.scenery=new Obj(2118,l,10,0)
   Packet.send(Add.class,new Ctx(p,h.scenery))
  }
  break
 }
}
function cleanup(p,s){
 var h=s.hazard;if(!h)return
 closePreview(p,h)
 if(h.scenery&&p.isActive()&&R.near(p,h.spot,32)){
  var here=M.getObject(h.spot)
  if(here)Packet.send(Add.class,new Ctx(p,here))
  else Packet.send(Del.class,new Ctx(p,h.scenery))
 }
 h.scenery=null
}
function done(p,s){
 say(p,s.hazard.finish)
 R.win(p,s,-1)
}
function preview(p,s){
 var h=s.hazard
 A.sendDoubleItemDialogue(p,new Item(h.pic[0]),new Item(h.pic[1]),h.note)
 h.preview=p.getInterfaceManager().getChatbox()
 s.refresh=Number(GW.getTicks())+1
}
function menu(p,s){
 var h=s.hazard,key=s.key
 if(!R.near(p,s.home,8)){R.leave(p,s);return}
 closePreview(p,h)
 var options=[],title='',phase=h.phase
 if(phase===0){
  title=h.warning
  options=[h.safe,h.risk,'Inspect the equipment']
 }else if(phase===1){
  title=h.kind+' landed '+dirs[h.place]+'!'
  options=['Look north','Look east','Look south','Look west']
 }else if(phase===2){
  title='Match the '+h.kind.toLowerCase()
  options=[h.join,h.fake,'Inspect both parts']
 }else if(phase===3){
  title='Who fixes this tool?'
  options=[key==='ent'?'Bob':'Nurmof',key==='ent'?'Nurmof':'Bob','Inspect the damage']
 }else if(phase===4){
  title=h.after
  options=['Wait for the all-clear',h.risk,'Inspect the equipment']
 }
 // Rotate click positions, keeping the safe exit last.
 var shift=(s.seed+phase*5+Math.floor(s.seed/7))%options.length
 var labels=options.slice(shift).concat(options.slice(0,shift))
 labels.push('Leave with my gear')
 h.labels=labels
 R.ask(p,s,title,labels,function(i){
  if(!R.near(p,s.home,8)||i===options.length){R.leave(p,s);return}
  var k=(i+shift)%options.length
  if(phase!==1&&k===2){preview(p,s);return}
  if(phase===0||phase===4){
   if(k===0){
    if(phase===4)return done(p,s)
    h.phase=4;say(p,'The danger has not passed. Give it another moment.')
   }else{
    h.errors++
    if(key==='whirlpool'){h.phase=1;say(p,'The current has pulled your tackle loose! Look '+dirs[h.place]+'.')}
    else{
     h.phase=3
     if(key==='rock'&&h.spot)p.getPacketDispatch().sendPositionedGraphics(new G(86),h.spot)
     say(p,key==='ent'?'The branches twist the axe head. Bob knows how to fix it.':'The rock bursts! Nurmof can repair a damaged pickaxe.')
    }
   }
  }else if(phase===1){
   if(k!==h.place){h.errors++;say(p,'Nothing there. Try looking '+dirs[h.place]+'.')}
   else{h.phase=2;say(p,'You recover the '+h.kind.toLowerCase()+'. '+h.hint)}
  }else{
   if(k===0)return done(p,s)
   h.errors++;say(p,phase===3?(key==='ent'?'Try the axe shop in Lumbridge.':'Try the pickaxe expert in the Dwarven Mine.'):h.hint)
  }
  menu(p,s)
 })
}
function start(p,s){
 var key=s.key,idx=tool(p,picks),ax=tool(p,axes),fish=tool(p,tackle)
 var h=s.hazard={phase:0,place:(s.seed+Math.floor(s.seed/11))%4,errors:0,finish:'You can get back to work safely.'}
 if(key==='ent'){
  h.warning='The tree starts to twist!';h.safe='Stop chopping';h.risk='Keep chopping';h.after='The branches still move'
  h.pic=[axes[ax],ax===7?6741:494+ax*2];h.note='Keep the axe clear of twisting wood. Bob repairs broken axes.'
 }else if(key==='rock'){
  h.warning='Smoke rises from the rock!';h.safe='Stop mining';h.risk='Strike the rock';h.after='The rock is still hissing'
  h.pic=[picks[idx],468+idx*2];h.note='Let the rock cool down. Nurmof can repair damaged pickaxes.'
 }else if(key==='whirlpool'||key==='bigfish'){
  h.warning='A whirlpool forms!';h.safe='Pull the line back';h.risk='Keep fishing';h.after='The water still swirls'
  h.kind='Tackle';h.join='Check the tackle';h.fake='Cast before checking';h.hint='Check your fishing tackle before casting.'
  h.pic=[tackle[fish],317];h.note='Inspect your equipment and wait for the water to settle.'
  if(key==='bigfish'){h.phase=1;say(p,'A big fish flings your tackle '+dirs[h.place]+'!')}
 }else{
  h.phase=1
  if(key==='rake'){h.kind='Rake head';h.pic=[5348,5347];h.join='Use the rake handle';h.fake='Use the spade handle'}
  if(key==='spade'){h.kind='Spade head';h.pic=[5328,5327];h.join='Use the spade handle';h.fake='Use the rake handle'}
  if(key==='pickhead'){h.kind='Pick head';h.pic=[480+idx*2,466];h.join='Use the pickaxe handle';h.fake='Use the rake handle'}
  h.hint='Fit it to its matching handle.';h.note=h.hint
  say(p,'The '+h.kind.toLowerCase()+' flies off to the '+dirs[h.place]+'!');h.finish='You fit the head back onto its handle.'
 }
 say(p,'Your own tools are protected during this event.')
 scene(p,s);menu(p,s)
}
var names={ent:'Ent',rock:'Exploding rock',bigfish:'Big fish',whirlpool:'Whirlpool',pickhead:'Flying pickaxe head',spade:'Flying spade head',rake:'Flying rake head'}
Object.keys(names).forEach(function(k){
 R.add(k,{title:names[k],start:start,menu:menu,cleanup:cleanup,tick:function(p,s){
   if(!R.near(p,s.home,8))R.leave(p,s)
 }})
})
})(R17)


;
;(function(R){
 var T=Java.type,AM=T('core.game.system.timer.impl.AntiMacro'),G=T('core.game.world.GameWorld'),A=T('core.api.ContentAPIKt'),Repo=T('core.game.world.repository.Repository')
 var Pulse=T('core.game.system.task.Pulse'),Z=T('core.game.world.map.zone.ZoneRestriction'),M=T('core.game.world.map.RegionManager')
 var groups={5:['grave'],6:['abyss'],8:['ent'],10:['bigfish','whirlpool'],14:['rock'],17:['gas'],19:['arnav','spade','rake']}
 var normal=['mime','pinball','prison','molly','frog','guard','jekyll','hand','gift','beekeeper']
 var old={5:3,6:1,8:2,10:2,14:1,17:1},commands=T('core.game.system.command.CommandMapping').INSTANCE,Command=T('core.game.system.command.Command'),admin=T('core.game.system.command.Privilege').ADMIN
 var Unit=T('kotlin.Unit').INSTANCE
 function gasMenu(p,s){
  var d=['north','east','south','west']
  var opts=d.map(function(t,i){return t+(i===s.gap?' - clear air':' - green fumes')})
  R.ask(p,s,'Get clear of the fumes',opts.concat(['Wait at a safe distance']),function(i){
   if(i===4||i===s.gap){p.sendMessage('The fumes disperse.');R.win(p,s,-1);return}
   p.sendMessage('You step back from the fumes. Look for clear air.');s.gap=(s.gap+1)%4;gasMenu(p,s)
  })
 }
 R.add('gas',{title:'Poison gas',start:function(p,s){s.gap=s.seed%4;p.sendMessage('Green gas escapes from a trapped chest.');gasMenu(p,s)},menu:gasMenu})
 function nearChest(p){
  var l=p.getLocation()
  for(var x=-3;x<=3;x++)for(var y=-3;y<=3;y++){
    var o=M.getObject(l.transform(x,y,0));if(o&&/chest/i.test(String(o.getName())))return true
  }
  return false
 }
 function safe(p){
  if(!p.isActive()||p.inCombat()||p.getSkills().getLifepoints()<1||p.getZoneMonitor().isRestricted(Z.RANDOM_EVENTS)||p.getAttribute('re-npc')||R.get(p))return false
  if(p.isTeleBlocked()||p.isTeleporting()||p.getProperties().getTeleportLocation()||p.getSkullManager().isWilderness())return false
  var d=p.getDialogueInterpreter(),m=p.getInterfaceManager(),c=m.getChatbox(),l=p.getLocks()
  return !d.getDialogue()&&!d.getActions().size()&&(!c||c.getId()===137)&&!m.getOpened()&&!l.isTeleportLocked()&&!l.isInteractionLocked()&&!l.isMovementLocked()&&!p.getAttribute('poh_owner')&&!p.getAttribute('poh_entry')
 }
 function select(p,candidate,roll){
  var sk=p.getSkills(),k=Number(sk.lastTrainedSkill),ids=candidate.getSkillIds(),pool=normal,other=12
  if(Number(A.getWorldTicks())-Number(sk.lastXpGain)<250&&groups[k]){
   if(ids.length||(k===19&&roll()<0.35)){
    pool=groups[k];other=old[k]||0
    if(k===17&&!nearChest(p))return null
   }
  }
  if(ids.length&&pool===normal)return null
  var j=Math.floor(roll()*(pool.length+other))
  return j<pool.length?pool[j]:null
 }
 function dispatch(p,candidate){
  if(!safe(p))return true
  var key=select(p,candidate,Math.random)
  return !!(key&&R.defs[key]&&R.start(p,key,null,true))
 }
 var Hook=Java.extend(T('java.util.function.BiPredicate'),{test:function(p,candidate){
  try{return dispatch(p,candidate)}catch(e){print('[Encounters] Dispatch '+e+' '+e.stack);return !!R.get(p)}
 }})
 AM.eventExtension=new Hook()
 R.select=select;R.safe=safe
 function cmd(p,args){
  var key=args.length>1?String(args[1]).toLowerCase():'help',s=R.get(p)
  if(key==='leave'){if(s)R.leave(p,s);else p.sendMessage('No active local encounter.');return}
  if(key==='resume'){
   if(s&&s.accepted)R.defs[s.key].menu(p,s)
   else p.sendMessage('No accepted encounter.');return
  }
  if(!Object.prototype.hasOwnProperty.call(R.defs,key)||args.length!==2){
   p.sendMessage('Use ::randomevent followed by one name, resume or leave.')
   var keys=Object.keys(R.defs).sort()
   for(var j=0;j<keys.length;j+=6)p.sendMessage(keys.slice(j,j+6).join(', '))
   return
  }
  if(!safe(p)){p.sendMessage('Finish your current activity and move to a safe area first.');return}
  R.start(p,key,null,true)
 }
 var H=Java.extend(T('kotlin.jvm.functions.Function2'),{invoke:function(p,args){cmd(p,args);return Unit}})
 commands.register(new Command('randomevent',admin,'::randomevent','Start or leave an added local random event.',new H()))
 var Init=Java.extend(Pulse,{pulse:function(){
   var it=Repo.getPlayers().iterator()
   while(it.hasNext()){var p=it.next();if(p&&p.isActive()&&!p.isArtificial()&&p.getAttribute('re17-return')&&!R.get(p))R.recover(p)}
   return false
 }})
 G.getPulser().submit(new Init(12))
 print('[Encounters] Registered '+Object.keys(R.defs).length+' local events and emote commands')
})(R17)


;
// Surprise Exam. Prevent old door assignments from carrying over to a second test.
// Install this once, after the standard interaction listeners have been registered.
;(function(){
 var T=Java.type, IL=T('core.game.interaction.InteractionListeners')
 var field=IL.class.getDeclaredField('listeners');field.setAccessible(true)
 var listeners=field.get(null),F=T('kotlin.jvm.functions.Function2')
 var SE=T('content.global.ame.events.surpriseexam.SurpriseExamUtils').INSTANCE
 var door=SE.getSE_DOOR_KEY(),score=SE.getSE_KEY_CORRECT()
 function wrap(id){
   var key=String(id)+':1:open', nativeOpen=IL.get(id,1,'open')
   if(!nativeOpen || !nativeOpen.equals(listeners.get(key)))throw Error('Missing native Surprise Exam door '+id)
   var wrapped=Java.extend(F,{invoke:function(player,object){
     var l=player.getLocation(),region=((l.getX()>>6)<<8)+(l.getY()>>6)
     if(region!==7502)return false
     // The original handler explains how to talk to the teacher when there is no assignment.
     if(Number(player.getAttribute(score))<3)player.removeAttribute(door)
     var matched=Number(player.getAttribute(door))===id
     var handled=nativeOpen.invoke(player,object)
     if(matched&&player.getAttribute(score)===null)player.removeAttribute(door)
     return handled
   }})
   listeners.put(key,new wrapped())
 }
 Java.from(SE.getSE_DOORS()).forEach(wrap)
})()

