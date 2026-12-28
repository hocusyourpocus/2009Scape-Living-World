// Clan Wars. The two FFA portals are physically separate. Native combat
// owns hits, accuracy, retaliation and dangerous deaths. No global zone edits.
;(function(){
 var D='core.game.world.map.zone.',Z=J(D+'MapZone'),RZ=J(D+'RegionZone'),field=null,game=null
 var atk=J('core.game.interaction.Option')._P_ATTACK,actors=new java.util.IdentityHashMap()
 var origPermit=permit2,origPortal=interact8,origTick=riskTick8,origRiskBot=riskBot8,origDanger=danger8
 var originalExit=end8,originalPlay=play8,originalStand=stand8
 var base=new L(2816,5888,0),back=new L(3270,3690,0),saveKey='/save:clanwars13'
 function real(g,l){return g.base.transform(l[0]-2816,l[1]-5888,0)}
 function here(g,p){
  var l=p.getLocation(),x=l.getX()-g.base.getX(),y=l.getY()-g.base.getY()
  return l.getZ()===0&&x>=0&&x<128&&y>=0&&y<64
 }
 function message(p,s){msg6(p,s)}
 function ready(p,portal){
  if(!p||!alive2(p)||!last||!last.lw5||!portalReady11(p)||p.getLocks().isInteractionLocked()||p.getExtension(BH7.class)||cp7(p).isAttacking())return false
  if(guest8||riskPlayer8||game||rosters9.containsKey(p)||battle5&&battle5.guest&&battle5.guest.p===p)return false
  if(field5(J('core.game.node.entity.Entity'),'timers').get(p).getTimer('teleblock'))return false
  return distanceLoc(p.getLocation(),spot(portal))<=4
 }
 function stop(b){
  var c=cp7(b)
  if(c.isAttacking())c.stop()
  c.setVictim(null);b.getWalkingQueue().reset();b.face(null)
 }
 function clearSafe(b){
  stop(b);b.removeAttribute('combat-time');b.removeAttribute('combat-attacker')
  b.getImpactHandler().setDisabledTicks(8);b.getImpactHandler().getPlayerImpactLog().clear()
 }
 function pair(a,b){
  return a!==b&&a.g===b.g&&a.g===game&&a.live&&b.live&&!a.down&&!b.down&&alive2(a.b)&&alive2(b.b)&&here(game,a.b)&&here(game,b.b)
 }
 permit2=function(a,b){
  var u=actors.get(a),v=actors.get(b)
  if((u||v)&&a instanceof Player5&&b instanceof Player5)return u&&v&&pair(u,v)?2:1
  var m=battle5
  if(m&&a instanceof Player5&&b instanceof Player5&&(m.map.containsKey(a)||m.map.containsKey(b))&&nearWar5(a,m)&&nearWar5(b,m))return pvp5(a,b)?2:1
  return origPermit(a,b)
 }
 function safeZone(g){
  var S=Java.extend(Z,{startDeath:function(b,k){
   var u=actors.get(b)
   if(!u||u.g!==g||!here(g,b))return true
   b.getSkills().setLifepoints(b.getSkills().getMaximumLifepoints())
   if(!u.down){
    u.down=step5+6
    clearSafe(b);b.animate(new Anim(836));b.lock(5)
    var killer=actors.get(k)
    if(killer&&killer!==u)killer.score++
    g.list.forEach(function(a){if(a.live&&cp7(a.b).getVictim()===b)stop(a.b)})
    if(!u.v)message(b,'Knocked out in safe free-for-all. Your items are protected. Returning to the hall.')
   }
   return false
  },death:function(){return true}})
  var zone=new S('Clan Wars safe free-for-all',true,Java.to([],D+'ZoneRestriction[]'))
  zone.setZoneType(J(D+'ZoneType').SAFE.getId())
  var x=g.base.getX(),y=g.base.getY()
  g.rz=new RZ(zone,new Bounds8(x,y,x+127,y+63))
 }
 function attach(u){
  var b=u.b,p=b.getProperties(),g=u.g
  if(!u.live){
   u.old=b.getInteraction().get(atk.getIndex())
   u.multi=p.isMultiZone();u.safe=p.isSafeZone();u.loc=p.safeRespawn
   u.live=true
  }
  if(!g.risk){
   var zones=b.getZoneMonitor().getZones()
   if(!zones.contains(g.rz))zones.add(0,g.rz)
   p.setSafeZone(true);p.safeRespawn=back
  }
  if(!p.isMultiZone())p.setMultiZone(true)
  if(b.getInteraction().get(atk.getIndex())!==atk)b.getInteraction().set(atk)
 }
 function remove(u){
  var b=u.b,g=u.g
  actors.remove(b)
  if(!b.isActive())return
  if(u.live){
   var p=b.getProperties()
   if(!g.risk){
    b.getZoneMonitor().getZones().remove(g.rz)
    p.setSafeZone(u.safe);p.safeRespawn=u.loc
    if(here(g,b))clearSafe(b)
   }else if(here(g,b)&&alive2(b))stop(b)
   if(here(g,b)||!b.getSkullManager().isWilderness()&&!b.getZoneMonitor().isInZone('Multicombat')&&!(RM2.forId(b.getLocation().getRegionId()) instanceof DR8)){
    p.setMultiZone(u.multi)
    if(b.getInteraction().get(atk.getIndex())===atk){
     b.getInteraction().remove(atk);if(u.old)b.getInteraction().set(u.old)
    }
   }
   u.live=false
  }
  if(u.filler&&activeWorker(u.v)){AI.deregister(b.getUid());return}
  if(u.v&&!g.risk)u.b.getProperties().setTeleportLocation(u.v.home)
  if(u.v&&g.risk&&alive2(b)&&!area8(b,pit8,9))u.v.retire=true
 }
 function leave(g,reason,returning){
  if(g!==game)return
  var p=g.guest
  game=null
  if(g===guest8)guest8=null
  if(g===riskPlayer8)riskPlayer8=null
  if(!g.risk)next8.Spar=step5+12
  g.list.forEach(function(a){try{remove(a)}catch(e){err2('clan13-remove',e)}})
  if(!p.isActive())return
  p.removeAttribute(saveKey)
  if(reason)message(p,reason)
  if(returning&&alive2(p)&&here(g,p))p.getProperties().setTeleportLocation(back)
 }
 function add(g,b,v,filler){
  var a={g:g,b:b,v:v,filler:!!filler,score:0,born:step5}
  g.list.push(a);actors.put(b,a);return a
 }
 function foe(g,i){
  var l=find5(g.landing.transform(i%2?-4:4,i<2?1:4,0),2)
  if(!l)return
  var b=new AI(l),v={b:b,type:0,role:0,born:step5},s=b.getSkills(),level=min(92,max(15,g.guest.getSkills().getStaticLevel(3)+i*3-3))
  add(g,b,v,true)
  b.getInventory().clear();b.getEquipment().clear()
  for(var j=0;j<7;j++){s.setStaticLevel(j,level);s.setLevel(j,level)}
  s.setLifepoints(level);s.updateCombatLevel()
  if(!g.risk){equip2(b,3,level>=60?1303:1333);equip2(b,4,level>=40?1127:1113);equip2(b,7,level>=40?1079:1073)}
  b.getEquipment().refresh();b.getAppearance().sync()
 }
 function instance(){
  if(field)return field
  var regs=DR8.create(new Bounds8(2816,5888,2944,5952))
  if(regs.length!==2)throw Error('FFA field requires two map regions')
  var l=regs[0].getBaseLocation(),bounds=[l.transform(35,18,0),l.transform(66,10,0)]
  for(var i=0;i<regs.length;i++){regs[i].setPermanent(true);regs[i].setMulticombat(true)}
  if(!RM2.getObject(bounds[0])||!RM2.getObject(bounds[1]))throw Error('FFA field has no escape portals')
  field=l
  // Persistent practice stays on the safe copy even when the player enters red.
  var h=l.transform(44,36,0)
  rules8.Spar.home=[h.getX(),h.getY(),0];rules8.Spar.entry=rules8.Spar.home
  ;[38,39].forEach(function(i){
   var dest=h.transform(i===38?-2:2,i===38?-1:1,0),site=outposts8[i]
   site[1]=dest.getX();site[2]=dest.getY()
   var v=pack7[i]
   if(v&&v.site[0]==='Spar'&&activeWorker(v)){v.home=dest;v.b.getProperties().setTeleportLocation(dest)}
  })
  return l
 }
 var red=[3273,3693,0],white=[3267,3693,0],purple=[3270,3673,0]
 function enter(p,risk){
  if(!ready(p,risk?red:white)){message(p,'Finish your other activity, then approach the portal again.');return}
  if(risk&&!GW.getSettings().getWild_pvp_enabled()){message(p,'Dangerous PvP is disabled on this world.');return}
  if(!field)instance()
  var g={guest:p,p:p,key:risk?'Risk':'Spar',risk:risk,start:step5,list:[],base:risk?base:instance()}
  g.landing=real(g,risk?[2880,5908]:[2860,5924])
  if(!RM2.isTeleportPermitted(g.landing)){message(p,'The arena landing is obstructed.');return}
  if(!risk){
   if(matches8.Spar)originalExit(matches8.Spar,'Preparing for free-for-all.')
   next8.Spar=step5+24
   safeZone(g);guest8=g
  }else riskPlayer8=g
  game=g
  try{
   add(g,p,null,false)
   var team=risk?pack7.filter(function(v){return v&&v.role===10&&activeWorker(v)&&alive2(v.b)&&!v.dead&&!v.retire&&here(g,v.b)}):squad8('Spar')
   team.forEach(function(v,i){
    add(g,v.b,v,false)
    if(!risk){
     v.b.getWalkingQueue().reset()
     v.b.getProperties().setTeleportLocation(g.landing.transform(i?2:-2,i?-1:1,0))
    }
   })
   while(g.list.length<4){
    var before=g.list.length
    foe(g,before-1)
    if(before===g.list.length)break
   }
   p.setAttribute(saveKey,new java.lang.String(g.key))
   p.getProperties().setTeleportLocation(g.landing)
   message(p,risk?'Dangerous multi-combat. Death can cost items! Use an escape portal to withdraw.':'Safe multi-combat. Attack any opponent. Use a portal to leave. Knockouts return you to the hall.')
  }catch(e){leave(g,'Could not open the arena.',false);throw e}
 }
 function withdraw(g){
  var p=g.guest
  if(!g.risk){leave(g,'You leave safe free-for-all.',true);return}
  if(p.isTeleBlocked()||!alive2(p)){message(p,'You cannot leave while teleblocked.');return}
  if(!p.inCombat()&&!cp7(p).isAttacking()){leave(g,'You escape to the Clan Wars hall.',true);return}
  var l=p.getLocation()
  if(distanceLoc(l,real(g,[2882,5898]))>4&&distanceLoc(l,real(g,[2882,5942]))>4){message(p,'Reach an escape portal first.');return}
  if(g.escape)return
  g.escape=step5+17;g.escapeLoc=l
  message(p,'Hold your ground for 10 seconds to escape. You can still be hit. Moving cancels the escape.')
 }
 function tick(g){
  var p=g.guest
  if(!p.isActive()){leave(g,null,false);return}
  if(!g.risk)next8.Spar=step5+24
  if(!here(g,p)){if(step5>g.start+7||g.list[0].live)leave(g,null,false);return}
  if(g.risk&&!alive2(p)){leave(g,null,false);return}
  if(g.risk){
   pack7.forEach(function(v){
    if(v&&v.role===10&&!actors.containsKey(v.b)&&activeWorker(v)&&alive2(v.b)&&!v.retire&&!v.dead&&here(g,v.b))add(g,v.b,v,false)
   })
  }
  if(g.escape){
   if(!p.getLocation().equals(g.escapeLoc)||p.isTeleBlocked()){g.escape=0;message(p,'Escape cancelled. Click the portal to try again.')}
   else if(step5>=g.escape){leave(g,'You escape to safety.',true);return}
  }
  for(var i=g.list.length-1;i>=0;i--){
   var u=g.list[i],b=u.b
   if(!b.isActive()||u.v&&(!activeWorker(u.v)||u.v.dead||u.v.retire||!alive2(b))){
    if(i){remove(u);g.list.splice(i,1)}
    continue
   }
   if(!here(g,b))continue
   attach(u)
   if(u.down&&step5>=u.down){
    if(!u.v){leave(g,null,true);return}
    u.down=0;u.born=step5;b.getProperties().setTeleportLocation(g.landing.transform(i,-3,0))
   }
  }
  if(step5%4!==0)return
  if(g.list.length<3&&step5>g.start+12&&(!g.fill||step5>=g.fill)){g.fill=step5+25;foe(g,g.list.length-1)}
  g.list.forEach(function(u){
   if(!u.v||u.down||!u.live||!alive2(u.b)||!here(g,u.b)||step5-u.born<12)return
   var c=cp7(u.b),v=c.getVictim()
   if(c.isAttacking()&&actors.containsKey(v)&&pair(u,actors.get(v)))return
   var foes=g.list.filter(function(a){return pair(u,a)})
   if(!foes.length)return
   foes.sort(function(a,b){return distance(a.b,u.b)-distance(b.b,u.b)})
   var t=foes[0]
   if(distance(u.b,t.b)>10){travel2(u.v,t.b.getLocation());return}
   attack5(u.v,t.b)
  })
 }
 // The pack manager owns the persistent arena bots. An active round takes
 // temporary control. Other wilderness encounters keep their original rules.
 riskBot8=function(v){if(!actors.containsKey(v.b))origRiskBot(v)}
 riskTick8=function(){if(!game)origTick()}
 play8=function(key,p){
  if(key==='Spar'&&p){enter(p,false);return}
  if(key==='Spar'&&game&&!game.risk)return
  return originalPlay(key,p)
 }
 stand8=function(k){if(k==='Spar'&&game&&!game.risk)return 'Safe free-for-all. '+game.list.length+' participants.';return originalStand(k)}
 end8=function(g,s){if(g===game&&g){withdraw(g);return}return originalExit(g,s)}
 danger8=function(p,op){
  if(op==='leave'&&game&&game.guest===p){withdraw(game);return}
  if(op==='risk'){
   var c=ctx6(p)
   if(c.confirm8>step5){c.confirm8=0;enter(p,true)}
   else message(p,'Click the dangerous portal and confirm entry there.')
   return
  }
  return origDanger(p,op)
 }
 function warning(p){
  if(!ready(p,red)){message(p,'Finish your other activity and stand beside the dangerous portal.');return}
  var c=ctx6(p),until=step5+50
  if(!menu9(p,'Danger! Death can cost you your items.',['Stay in the hall.','Enter dangerous multi-combat.'],function(i){
   if(c.confirm8!==until)return
   c.confirm8=0
   if(i!==1){message(p,'You stay in the hall.');return}
   if(step5>=until){message(p,'The warning expired. Click the portal again.');return}
   enter(p,true)
  })){message(p,'Close your other dialogue first.');return}
  c.confirm8=until
 }
 interact8=function(p,id){
  if(id===38699){warning(p);return}
  if(id===38698){enter(p,false);return}
  if(id===38696||id===38697){
   if(game&&game.guest===p&&here(game,p)){withdraw(game);return}
   if(exitTeam(p))return
  }
  return origPortal(p,id)
 }
 // The purple portal keeps the engine's own clan-versus-clan action
 // whenever either clan already has a war. Local matches use the existing
 // temporary guest slot and the native preparation wall.
 function exitTeam(p){
  var m=battle5
  if(!m||!m.guest||m.guest.p!==p||!nearWar5(p,m))return false
  arena6(p,'warleave',[],function(t){message(p,t)},ctx6(p));return true
 }
 function teamPortal(p){
  var m=battle5
  if(!ready(p,purple)){message(p,'Finish your current activity first.');return}
  if(p.getCommunication().getClan()){message(p,'Leave your current clan chat to join the local teams.');return}
  if(!m){
   // A player can request the next fixture before the ambient timer starts.
   // Reserve enough team members for multi combat without changing bot settings.
   for(var i=0;i<8;i++){
    var key='clanwars_'+i
    if(!visitors5.some(function(v){return v.key===key}))add5('clanwars',i)
   }
   warOpen5(crew5('clanwars'));m=battle5
  }
  if(!m||m.closed||m.guest||step5-m.started>180||!wall5.get(m.act).isRunning()){
   message(p,'Join when the next teams are preparing. '+battleLine5())
   return
  }
  menu9(p,'Join this Clan Wars match?',['Fight for '+names5[m.ids[0]],'Fight for '+names5[m.ids[1]],'Stay in the hall.'],function(side){
   if(side>1)return
   if(!ready(p,purple)||p.getCommunication().getClan()||m!==battle5||m.closed||m.guest||step5-m.started>180||!wall5.get(m.act).isRunning()){message(p,'Entry closed. Try the next match.');return}
   try{
    m.guest={p:p,side:side,at:step5};m.map.put(p,{side:side})
    p.getCommunication().setClan(m.clans[side]);m.act.join(p)
    if(!m.lists[side].contains(p))throw Error('Clan Wars join failed')
    message(p,'Joined '+names5[m.ids[side]]+' for one round. Wait for the wall to drop. The portal leads back to the hall.')
   }catch(e){m.lists[side].remove(p);detach6(m);throw e}
  })
 }
 var Lobby=Java.extend(Z,{interact:function(p,n,o){
  if(n&&n.getId&&n.getId()===28213&&distance(p,n)<=4&&String(o.getName()).toLowerCase()==='enter'){
   var c=p.getCommunication().getClan()
   if(c&&c.getClanWar())return false
   teamPortal(p);return true
  }
  return false
 }})
 var lobby=new RZ(new Lobby('Local Clan Wars entry',true,Java.to([],D+'ZoneRestriction[]')),new Bounds8(3264,3672,3279,3695))
 function visit(p){
  if(!p||!p.isActive())return
  var loc=p.getLocation(),zones=p.getZoneMonitor().getZones()
  if(loc.getZ()===0&&loc.getX()>=3264&&loc.getX()<=3279&&loc.getY()>=3672&&loc.getY()<=3695){
   if(!zones.contains(lobby))zones.add(0,lobby)
  }else if(zones.contains(lobby))zones.remove(lobby)
  if(!p.isArtificial()&&p.getAttribute(saveKey)&&!actors.containsKey(p)&&alive2(p)&&!p.inCombat()&&!p.isTeleporting()){
   if(here({base:base},p)||loc.getX()<2048&&loc.getY()<3000)p.getProperties().setTeleportLocation(back)
   p.removeAttribute(saveKey)
  }
 }
 var every=Java.extend(Pulse,{pulse:function(){
  try{
   if(game)tick(game)
   if(step5%2===0){
    var at=RM2.getLocalPlayers(new L(3270,3675,0),8).iterator()
    while(at.hasNext())visit(at.next())
    if(step5%12===0){
     var it=Repo.getPlayers().iterator()
     while(it.hasNext()){var p=it.next();if(p&&p.isActive()&&!p.isArtificial())visit(p)}
    }
    var m=battle5
    if(m&&!m.closed)for(var i=0;i<2;i++)Java.from(m.lists[i].toArray()).forEach(function(a){
     if(!a.isActive()||!nearWar5(a,m))return
     a.getProperties().setMultiZone(true)
     // The stock movement pulse can chase a target through the wall
     // before the first swing. Cancel that chase while teams prepare.
     if(!m.live&&cp7(a).isAttacking()&&cp7(a).getVictim() instanceof Player5)stop(a)
    })
   }
  }catch(e){err2('clanwars13',e)}
  return false
 }})
 GW.getPulser().submit(new every(1))
})()

