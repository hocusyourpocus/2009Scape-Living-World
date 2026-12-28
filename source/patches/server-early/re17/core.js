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

