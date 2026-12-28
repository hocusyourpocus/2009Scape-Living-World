// Friendly point-and-click Duel Arena play. Stock option and rule interfaces.
// The selected opponent is held out of the autonomous pairing queue until
// the selector closes. Ordinary requests to human players still use the game.
;(function(){
 var Arena13=J('content.minigame.duel.DuelArenaActivity'),opt=Arena13.CHALLENGE_OPTION,prior=opt.getHandler()
 var buttons=J('core.game.interaction.InterfaceListeners'),yes=java.lang.Boolean.TRUE,no=java.lang.Boolean.FALSE
 var holds=[],oldOffers=offerNearby,oldGuest=guestTick
 function lobby(p){
  return p&&p.isActive()&&duelFloor(p)&&p.getInteraction().get(opt.getIndex())===opt&&!p.isTeleporting()&&p.getSkills().getLifepoints()>0&&!p.inCombat()
 }
 function ui(p,id){var c=p.getInterfaceManager().getOpened();return !!(c&&c.getId()===id)}
 function pair(p,b){return p!==b&&lobby(p)&&lobby(b)&&distance(p,b)<=15&&!p.getExtension(Duel.class)&&!b.getExtension(Duel.class)}
 function member(b){return members('duels').filter(function(v){return v.b===b})[0]}
 function actor(b){
  var v=member(b)
  if(v)return v
  if(!(b instanceof AI)||AI.get(b.getUid())!==b||boxing.get(b))return null
  return {b:b,w:{wins:0,loss:0,name:nick(b),work:0},kind:'duels',i:0,visiting13:true,origin13:b.getLocation()}
 }
 function pause(v){
  if(!v.visiting13)return
  var it=Native.getPulseRepository().values().iterator()
  while(it.hasNext()){
   var pulse=it.next()
   if(pulse&&pulse.getBotScript().bot===v.b){
    v.job13=pulse;v.delay13=pulse.getRandomDelay();pulse.setRandomDelay(100000);break
   }
  }
 }
 function resume(v,after){
  if(!v.visiting13)return
  if(boxing.get(v.b)===v)boxing.remove(v.b)
  if(v.job13){v.job13.setRandomDelay(v.delay13);v.job13=null}
  if(after&&v.origin13&&activeWorker(v)&&!v.b.getExtension(Duel.class)&&duelFloor(v.b))v.b.teleport(v.origin13)
 }
 function drop(h,keep){
  var ix=holds.indexOf(h)
  if(ix>=0)holds.splice(ix,1)
  if(!keep)resume(h.v,false)
 }
 function stale(h){
  var p=h.p,b=h.v.b
  return !p.isActive()||!activeWorker(h.v)||now2>=h.until||!ui(p,640)||p.getAttribute('duel:partner')!==b||!pair(p,b)
 }
 function prune(){
  holds.slice().forEach(function(h){
   if(!stale(h))return
   drop(h,false)
   if(h.p.isActive()&&!h.p.getExtension(Duel.class)&&h.p.getAttribute('duel:partner')===h.v.b){
    if(ui(h.p,640)){h.p.getInterfaceManager().close();msg6(h.p,'The challenge has expired. Challenge the player again in the lobby.')}
    h.p.removeAttribute('duel:partner');h.p.removeAttribute('duel:staked')
   }
  })
 }
 function releasePair(v){
  var m=v.match
  if(!m||m.player||m.d.getAcceptState()>=7||m.d.getFightState()!==0)return
  if(!activeWorker(m.a)||!activeWorker(m.b)||m.a.b.getExtension(Duel.class)!==m.d||m.b.b.getExtension(Duel.class)!==m.d)return
  // A pre-fight NPC pairing yields to a real invitation. Neither bot has
  // placed a stake or entered a ring. Never interrupt an active duel.
  Duel.decline(v.b)
  ;[m.a,m.b].forEach(function(a){a.match=null;a.delay=now2+10})
  var i=matches.indexOf(m);if(i>=0)matches.splice(i,1)
 }
 function select(p,b,label){
  prune()
  if(!b||!b.isArtificial())return prior.handle(p,b,label)
  if(!lobby(p)||p===b||distance(p,b)>15||p.getExtension(Duel.class)||p.getInterfaceManager().isOpened()){
   msg6(p,'Challenge a nearby opponent from the Duel Arena lobby with your windows closed.');return true
  }
  if(!lobby(b)||holds.some(function(h){return h.v.b===b})){msg6(p,'That opponent is busy. Challenge someone waiting in the lobby.');return true}
  var v=actor(b)
  if(!v){msg6(p,'That player is busy. Try an opponent waiting in the lobby.');return true}
  releasePair(v)
  if(v.match||!pair(p,b)||b.getInterfaceManager().isOpened()){msg6(p,'That opponent is busy. Try again after the duel.');return true}
  if(waitingFor&&waitingFor.p===p)waitingFor=null
  var ok=prior.handle(p,b,label)
  if(ui(p,640)&&p.getAttribute('duel:partner')===b){
   holds.push({p:p,v:v,until:now2+120})
   pause(v);b.getWalkingQueue().reset()
   msg6(p,nick(b)+' will accept a friendly duel with standard rules. No stakes.')
  }
  return ok
 }
 var Handler=Java.extend(J('core.game.interaction.OptionHandler'),{
  isWalk:function(p,n){return n&&n.isArtificial()?false:(p&&n?prior.isWalk(p,n):prior.isWalk())},
  isDelayed:function(p){return prior.isDelayed(p)},
  getDestination:function(p,n){return prior.getDestination(p,n)},
  newInstance:function(){return this},
  handle:function(p,n,o){try{return select(p,n,o)}catch(e){err2('Challenge13',e);msg6(p,'That challenge could not start. Please try again.');return true}}
 })
 var Accept=Java.extend(J('kotlin.jvm.functions.Function6'),{invoke:function(p,c,opcode,button,slot,item){
  var b=p.getAttribute('duel:partner')
  if(!b||!b.isArtificial())return no
  if(!c||c.getId()!==640||p.getInterfaceManager().getOpened()!==c||Number(button)!==20)return yes
  var h=holds.filter(function(a){return a.p===p&&a.v.b===b})[0]
  try{
   var ready=h&&!stale(h)&&!h.v.match&&!b.getInterfaceManager().isOpened()
   var stake=!!p.getAttribute('duel:staked')
   p.getInterfaceManager().close()
   p.removeAttribute('duel:partner');p.removeAttribute('duel:staked')
   if(!ready||stake){
    if(h)drop(h,false)
    msg6(p,stake?'That opponent only accepts friendly duels. Choose Friendly to fight without stakes.':'That challenge has expired. Challenge someone waiting in the lobby.')
    return yes
   }
   drop(h,true);boxing.put(b,h.v)
   offer2(h.v,p)
   return yes
  }catch(e){
   if(h){drop(h,false);if(h.v.match&&h.v.match.player===p)Duel.decline(p)}
   err2('ChallengeAccept13',e);msg6(p,'The duel could not start. Please try again.');return yes
  }
 }})
 if(!prior||buttons.get(640,20)||buttons.get(640))throw Error('Duel selector hook conflict')
 buttons.add(640,20,new Accept())
 opt.setHandler(new Handler())
 guestTick=function(m){
  var v=m.a
  oldGuest(m)
  if(!v.match&&v.visiting13)resume(v,true)
 }
 offerNearby=function(avail){
  prune()
  for(var i=avail.length-1;i>=0;i--){
   var b=avail[i].b
   if(holds.some(function(h){return h.v.b===b}))avail.splice(i,1)
  }
  if(waitingFor){oldOffers(avail);return}
  if(!avail.length)return
  // Keep a nearby opponent available even while other arena pairs fight.
  var pl=null
  if(now2>=inviteAt||allowed2('duels')===2){
   var it=Repo.getPlayers().iterator()
   while(it.hasNext()){
    var p=it.next()
    if(p&&!p.isArtificial()&&p.isActive()&&distance(p,avail[0].b)<=9&&lobby(p)&&!p.getExtension(Duel.class)){pl=p;break}
   }
  }
  if(now2>=inviteAt){
   inviteAt=now2+40
   if(pl&&last.settings.chat===2){
    sendLine(avail[0],choose(['Fancy a friendly? Right-click me and choose Challenge.','Challenge me for a friendly duel. No stakes.','Up for a duel? Right-click and choose Challenge.']));inviteAt=now2+800
   }
  }
  if(allowed2('duels')>=3||pl)avail.shift()
 }
})()
