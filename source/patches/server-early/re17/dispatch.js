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

