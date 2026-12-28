
// POH guardians. Challenge state lives only for this loaded pair of regions.
var guard25=(function(){
 var J=Java.type, P=J('core.game.node.entity.player.Player'),N=J('core.game.node.entity.npc.NPC'),RM=J('core.game.world.map.RegionManager')
 var D=J('core.cache.def.impl.NPCDefinition'),Sc=J('core.game.node.scenery.Scenery'),SB=J('core.game.node.scenery.SceneryBuilder')
 var Gold=J('core.game.node.item.Item'),GW=J('core.game.world.GameWorld')
 var games=new java.util.IdentityHashMap()
 var guards=[3581,3582,3583,3588,3585,3584,3586],monsters=[3593,3589,3592,3591,3590]
 var guardModels=[13366,13367,13368,13372,13370,13369,2715],monsterModels=[13378,13374,13377,13376,13375]
 function valid(g){return !!g&&!g.ended&&g.p.isActive()&&g.h.isLoaded()&&!g.h.isBuildingMode()&&g.h.getHouseRegion()===g.r&&g.h.getDungeonRegion()===g.d&&g.h.isInHouse(g.p)&&g.p.getAttribute('wf15:throne-epoch')===g.token&&!!g.p.getAttribute('wf15:challenge')&&g.p.getAttribute('wf15:challenge-region')===g.r}
 function visitor(g,b){return !!b&&b instanceof P&&b.isActive()&&b.getAttribute('poh_entry')===g.h&&g.h.isInHouse(b)&&!b.getSkullManager().isWilderness()}
 function inside(g,b){return visitor(g,b)&&b.getLocation().getRegionId()===g.d.getId()&&b.getViewport().getRegion()===g.d&&b.getLocation().getZ()===0}
 function ready(b){return !b.isTeleporting()&&b.getSkills().getLifepoints()>0&&!b.getAttribute('state:death')}
 function cp(b){return b.getProperties().getCombatPulse()}
 function halt(b){
  cp(b).stop();b.getWalkingQueue().reset();b.face(null)
 }
 function same(g,v,l){return l.getRegionId()===g.d.getId()&&l.getZ()===0&&g.h.getRoom(l)===v.room}
 function target(g,v,b){return valid(g)&&!v.won&&inside(g,b)&&ready(b)&&same(g,v,b.getLocation())&&v.n&&v.n.isActive()&&v.n.getSkills().getLifepoints()>0&&same(g,v,v.n.getLocation())}
 function exact(l,id){
  var view=RM.getObject(l.getZ(),l.getX(),l.getY(),id)
  return view&&view.isActive()&&view.getId()===id&&l.equals(view.getLocation())?view:null
 }
 function restore(g,v){
  if(v.n&&v.n.isActive()){halt(v.n);v.n.clear()}
  if(v.hidden&&g.h.isLoaded()&&g.h.getHouseRegion()===g.r&&g.h.getDungeonRegion()===g.d&&!g.h.isBuildingMode()&&!exact(v.l,v.model)){
   SB.add(new Sc(v.model,v.l,v.type,v.rotation))
   v.hidden=false
  }
 }
 function stop(p,g){
  var active=games.get(p)
  if(!g)g=active
  if(!g||g.ended)return
  if(active===g)games.remove(p)
  g.ended=true
  g.players.forEach(function(a){try{detach(g,a)}catch(e){err2('house-exit',e)}})
  g.list.forEach(function(v){try{restore(g,v)}catch(e){err2('house-restore',e)}})
 }
 function place(g,v){
  var size=D.forId(v.id).getSize(),best=null,min=9999
  for(var x=0;x<=8-size;x++)for(var y=0;y<=8-size;y++){
   var l=v.base.transform(x,y,0),dx=l.getX()-v.l.getX(),dy=l.getY()-v.l.getY(),dist=dx*dx+dy*dy
   if(dist>=min)continue
   var ok=true
   for(var i=0;i<size&&ok;i++)for(var j=0;j<size&&ok;j++)ok=walk21.ground(l.transform(i,j,0))
   for(var m=0;m<g.list.length&&ok;m++){
    var u=g.list[m]
    if(u===v||!u.home||u.room!==v.room)continue
    var s=D.forId(u.id).getSize(),ex=l.getX()-u.home.getX(),ey=l.getY()-u.home.getY()
    if(ex<s&&ex>-size&&ey<s&&ey>-size)ok=false
   }
   if(ok){best=l;min=dist}
  }
  if(!best)throw Error('No safe tile for guardian '+v.id)
  return best
 }
 function spawn(g,v){
  var o=exact(v.l,v.model)
  if(o&&o.isActive()){
   v.rotation=o.getRotation();v.type=o.getType()
   v.hidden=SB.remove(o)
   if(!v.hidden)throw Error('Could not hide guardian model '+v.model)
  }
  var T=Java.extend(N,{
   isAttackable:function(b,style,message){return target(g,v,b)&&Java.super(v.n).isAttackable(b,style,message)},
   canAttack:function(b){return target(g,v,b)},
   continueAttack:function(b,style,message){return target(g,v,b)},
   handleDrops:function(){},
   finalizeDeath:function(k){
    if(!v.won&&valid(g)&&v.n.getSkills().getLifepoints()<=0){v.won=true;if(k instanceof P&&inside(g,k))k.sendMessage(v.boss?'The treasure guardian falls. You can now search the chest.':'You defeat a dungeon guard.')}
    if(v.n.isActive())v.n.clear()
   }
  })
  v.home=place(g,v)
  var n=v.n=new T(v.id,v.home)
  n.setRespawn(false);n.setWalks(false);n.init();n.setRespawn(false);n.setWalks(false);n.setAggressive(false);n.setWalkRadius(0)
  // Several cache definitions have all three melee levels at 1 and 10 HP.
  // Fall back locally to the combat-level scaling used by this server.
  var sk=n.getSkills(),base=Math.max(1,Math.floor(D.forId(v.id).getCombatLevel()/2))
  if(sk.getLevel(0)<=1&&sk.getLevel(2)<=1){
   for(var i=0;i<=3;i++)if(sk.getLevel(i)<=(i===3?10:1)){sk.setStaticLevel(i,base);sk.setLevel(i,base)}
   sk.setLifepoints(sk.getMaximumLifepoints())
  }
  if(!n.isActive())throw Error('Guardian failed to register '+v.id)
 }
 function start(p,h,r,token){
  var g={p:p,h:h,r:r,d:h.getDungeonRegion(),token:token,players:[],list:[],chests:[],ended:false}
  games.put(p,g)
  try{
   var rooms=h.getRooms()[3],root=g.d.getBaseLocation()
   for(var x=0;x<rooms.length;x++)for(var y=0;y<rooms[x].length;y++){
    var room=rooms[x][y]
    if(!room)continue
    var base=root.transform(x*8,y*8,0)
    for each(var hs in room.getHotspots()){
     var i=hs.getDecorationIndex(),k=String(hs.getHotspot()),boss=k==='MONSTER'
     if(i<0)continue
     if(k==='TREASURE_CHEST1'){g.chests.push({room:room,paid:false,gp:0,paying:new java.util.concurrent.atomic.AtomicBoolean(false)});continue}
     if(!boss&&k!=='GUARD'&&k!=='DUNGEON_GUARD'&&k!=='DUNGEON_GUARD2'&&k!=='DUNGEON_GUARD3')continue
     var v={room:room,base:base,id:(boss?monsters:guards)[i],boss:boss,model:(boss?monsterModels:guardModels)[i],l:base.transform(hs.getCurrentX(),hs.getCurrentY(),0)}
     if(!v.id)throw Error('Unknown guardian decoration '+i)
     g.list.push(v);spawn(g,v)
    }
   }
   return g
  }catch(e){
   stop(p,g);p.sendMessage('A guardian could not be placed safely. The challenge did not start.');err2('house-guardian',e);return null
  }
 }
 function watch(g,v){
  var n=v.n
  if(v.won)return true
  if(!n||!n.isActive())return false
  if(n.getSkills().getLifepoints()<=0)return true
  if(!same(g,v,n.getLocation())){halt(n);n.teleport(v.home);return true}
  var old=cp(n).getVictim()
  if(old&&target(g,v,old)&&cp(n).isAttacking())return true
  if(old)halt(n)
  var best=null,min=99
  for(var i=0;i<g.players.length;i++){
   var b=g.players[i].b
   if(!target(g,v,b))continue
   var d=distanceLoc(n.getLocation(),b.getLocation())
   if(d<min&&walk21.sight(n.getLocation(),b.getLocation(),8)){best=b;min=d}
  }
  if(best)n.attack(best)
  return true
 }
 function tick(g){
  if(!valid(g))return false
  sync(g)
  for(var i=0;i<g.list.length;i++)if(!watch(g,g.list[i])){g.p.sendMessage('A guardian left the dungeon. The challenge has ended.');return false}
  return true
 }

 function owned(g,n){
  if(!n)return false
  for(var i=0;i<g.list.length;i++)if(g.list[i].n===n)return true
  return false
 }
 function detach(g,a){
  var b=a.b
  if(owned(g,cp(b).getVictim())){cp(b).stop();b.face(null)}
  var ih=b.getImpactHandler(),q=ih.getImpactQueue(),hits=q.toArray()
  for each(var hit in hits)if(owned(g,hit.getSource()))q.remove(hit)
  if(owned(g,b.getAttribute('combat-attacker'))){b.removeAttribute('combat-attacker');b.removeAttribute('combat-time')}
  g.list.forEach(function(v){if(v.n){ih.getNpcImpactLog().remove(v.n);if(v.n.isActive()&&cp(v.n).getVictim()===b)halt(v.n)}})
 }
 function sync(g){
  for(var i=g.players.length-1;i>=0;i--){
   if(!inside(g,g.players[i].b)){detach(g,g.players[i]);g.players.splice(i,1)}
  }
  for each(var p in g.d.getPlanes()[0].getPlayers().toArray()){
   if(!inside(g,p))continue
   var known=false
   for(var j=0;j<g.players.length;j++)if(g.players[j].b===p){known=true;break}
   if(!known){
    g.players.push({b:p})
    p.sendMessage('The dungeon challenge is active. Defeat the treasure guardian to open its chest.')
   }
  }
 }
 function say(p,text){p.sendMessage(text);return true}
 function eligible(p){return p&&p.isActive()&&p.isPlaying()&&!p.isArtificial()&&!p.getIronmanManager().isIronman()&&ready(p)}
 function live(g,c,p,o){
  if(!valid(g)||!inside(g,p)||!ready(p)||!o.isActive())return false
  var l=o.getLocation()
  return same(g,c,l)&&same(g,c,p.getLocation())&&distanceLoc(l,p.getLocation())<=2&&!!exact(l,o.getId())
 }
 function claim(g,c,b){
  var p=g.p,n=c.gp
  if(c.paid)return say(b,'The prize has already been claimed in this challenge.')
  if(!n)return say(b,'You reach the treasure. The owner has not offered a coin prize.')
  if(p===b||p.getInventory()===b.getInventory()||String(p.getUsername()).toLowerCase()===String(b.getUsername()).toLowerCase())return say(b,'Only a guest can claim your '+n+' coin prize.')
  if(!eligible(p)||!eligible(b))return say(b,'A prize requires two active, non-Ironman players.')
  var src=p.getInventory(),dst=b.getInventory(),from=src.getAmount(995),to=dst.getAmount(995),coin=new Gold(995,n)
  if(from<n)return say(b,'The owner needs to carry the promised coins before you can claim them.')
  if(to<0||to>2147483647-n||dst.getMaximumAdd(coin)<n)return say(b,'Make space for '+n+' coins and search again.')
  if(!c.paying.compareAndSet(false,true))return true
  try{
   if(c.paid||c.gp!==n||!valid(g)||!inside(g,b)||src.getAmount(995)!==from||dst.getAmount(995)!==to)return true
   var ok=false
   try{
    if(src.remove(coin)&&src.getAmount(995)===from-n&&dst.add(new Gold(995,n))&&dst.getAmount(995)===to+n){
     c.paid=true;c.gp=0;ok=true
    }
   }finally{
    if(!ok){
     var inc=dst.getAmount(995)-to
     if(inc>0&&inc<=n)dst.remove(new Gold(995,inc))
     var lost=from-src.getAmount(995)
     if(dst.getAmount(995)===to&&lost>0&&lost<=n)src.add(new Gold(995,lost))
    }
   }
   if(!ok)return say(b,'The prize could not be transferred. Please try again.')
  }finally{c.paying.set(false)}
  say(p,'Your guest claimed '+n+' coins from your inventory.')
  return say(b,'You completed the challenge and received '+n+' coins from the owner.')
 }
 function open(p,o){
  if(SB.replace(o,new Sc(o.getId()+1,o.getLocation(),o.getType(),o.getRotation()),18))say(p,'You open the treasure chest. Search it to finish the challenge.')
  return true
 }
 function chest(p,o,op,owner,hm){
  var g=games.get(owner)
  if(!valid(g)||g.h!==hm)return say(p,'The treasure chest is locked outside challenge mode.')
  var c=null
  for(var i=0;i<g.chests.length;i++)if(live(g,g.chests[i],p,o)){c=g.chests[i];break}
  if(!c)return say(p,'Stand beside the chest in the treasure room.')
  for(var j=0;j<g.list.length;j++){
   var v=g.list[j]
   if(v.boss&&v.room===c.room&&!v.won)return say(p,'Defeat the guardian in this treasure room first.')
  }
  if(op==='search')return claim(g,c,p)
  if(p!==owner||c.paid||!eligible(owner))return open(p,o)
  var hasGuest=false
  for each(var plane in g.r.getPlanes())for each(var q in plane.getPlayers().toArray())if(q!==p&&visitor(g,q)&&eligible(q))hasGuest=true
  for each(var guest in g.d.getPlanes()[0].getPlayers().toArray())if(guest!==p&&visitor(g,guest)&&eligible(guest))hasGuest=true
  if(!hasGuest&&!c.gp)return open(p,o)
  var before=c.gp,options=['Open without changing prize','Offer 1,000 coins','Offer 5,000 coins','Offer 10,000 coins','Withdraw offer']
  if(!menu9(p,'First guest to search gets coins from your inventory',options,function(i){
   if(!live(g,c,p,o)||!eligible(p)||c.paid||before!==c.gp||c.paying.get())return
   if(i===0){open(p,o);return}
   var amount=[0,1000,5000,10000,0][i]
   if(p.getInventory().getAmount(995)<amount){say(p,'Carry the full prize before offering it.');return}
   c.gp=amount
   say(p,amount?'The first eligible guest to search receives '+amount+' coins from you.':'Your offer has been withdrawn. No coins were taken.')
  }))say(p,'Close your dialogue before setting a prize.')
  return true
 }
 return {start:start,stop:stop,tick:tick,chest:chest}
})()

