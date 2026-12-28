// House challenge doors use the built-in paired swing and collision timer.
// A session only applies to the owner's exact loaded house instance.
;(function(){
 var DA=J('core.game.global.action.DoorActionHandler'),RM=J('core.game.world.map.RegionManager')
 var Sc=J('core.game.node.scenery.Scenery'),Builder=J('core.game.node.scenery.SceneryBuilder')
 var Repo=J('core.game.world.repository.Repository'),Fn=J('kotlin.jvm.functions.Function2')
 function activeOwner(p){
   var region=p.getViewport().getRegion()
   if(!region)return null
   function match(q){
     if(!q||!q.isActive())return false
     var hm=q.getHouseManager()
     return hm&&hm.isLoaded()&&hm.getDungeonRegion()===region&&hm.isInHouse(p)&&hm.isInHouse(q)
   }
   if(match(p))return p
   var it=Repo.getPlayers().iterator()
   while(it.hasNext()){var q=it.next();if(q!==p&&match(q))return q}
   return null
 }
 function matchMode(owner){
   return !!owner.getAttribute('wf15:challenge')&&owner.getAttribute('wf15:challenge-region')===owner.getHouseManager().getHouseRegion()
 }
 function bind(id,op,fn){
   if(IL6.get(id,1,op))return
   var A=Java.extend(Fn,{invoke:function(p,o){
     if(!p||!o||!p.isActive()||!o.isActive()||o.getId()!==id||p.isTeleporting()||p.getLocks().isMovementLocked()||p.getLocks().isInteractionLocked())return true
     var t=o.getLocation(),a=p.getLocation(),v=RM.getObject(t.getZ(),t.getX(),t.getY(),id)
     if(!v||!v.isActive()||v.getId()!==id||t.getZ()!==a.getZ()||Math.abs(t.getX()-a.getX())>2||Math.abs(t.getY()-a.getY())>2)return true
     var owner=activeOwner(p)
     if(!owner)return true
     var hm=owner.getHouseManager()
     if(hm.isBuildingMode()){p.sendMessage('Leave building mode before using the dungeon.');return true}
     return fn(p,o,op,owner,hm)
   }})
   IL6.add(id,1,Java.to([op],'java.lang.String[]'),new A())
 }
 function door(p,o,op,owner,hm){
   var id=o.getId(),k=o.getRotation(),dx=[-1,0,1,0][k],dy=[0,1,0,-1][k]
   var a=o.getLocation(),b=a.transform(dx,dy,0),other=a.transform(dx*2,dy*2,0),u=p.getLocation()
   var cage=id<13344,second=cage?null:DA.getSecondDoor(o,p)
   if(!cage&&(!second||!second.isActive()||second.getId()!==(id^1)||second.getRotation()!==k)){p.sendMessage('Both door leaves must be in place.');return true}
   if(!hm.getRoom(a)||!RM.isTeleportPermitted(b)||(!cage&&(!hm.getRoom(other)||!RM.isTeleportPermitted(other)))){
     p.sendMessage('There is no connected room beyond this door.');return true
   }
   var to=u.equals(a)?b:u.equals(b)?a:null
   if(!to){p.sendMessage('Stand directly beside this door.');return true}
   if(matchMode(owner)){
     if(op==='open'){p.sendMessage('Challenge mode is active. Pick the lock or force the door.');return true}
     var pick=op==='pick-lock',level=p.getSkills().getLevel(pick?17:2),tier=cage?(id-13314)/6:((id-13344)>>1)
     var roll=Math.max(5,Math.min(95,15+level*0.78-12*tier+(pick&&p.getInventory().contains(1523,1)?12:0)))
     if(Math.random()*100>=roll){
       p.lock(3)
       p.sendMessage(pick?'You fail to pick the lock.':'The door holds firm.')
       return true
     }
   }
   if(cage)DA.open(o,null,id+1,-1,true,8,false)
   else DA.open(o,second,id+6,second.getId()+6,true,8,false)
   var closed=RM.getObject(a.getZ(),a.getX(),a.getY(),id)
   if(!closed||closed.getId()!==id||!closed.isActive()){
     var w=p.getWalkingQueue();w.reset();p.lock(2);w.addPath(to.getX(),to.getY(),false)
   }
   return true
 }
 for(var n=13344;n<=13349;n++){bind(n,'open',door);bind(n,'pick-lock',door);bind(n,'force',door)}
 for(n=13314;n<=13326;n+=3){bind(n,'open',door);bind(n,'pick-lock',door);bind(n,'force',door)}
 // A second generic Close must not start another door timer or alter
 // collision flags while the original paired-door timer is pending.
 function closesSoon(p){p.sendMessage('The door will close automatically in a few seconds.');return true}
 for(n=13350;n<=13355;n++)bind(n,'close',closesSoon)
 for(n=13315;n<=13327;n+=3)bind(n,'close',closesSoon)
 function chest(p,o,op,owner,hm){
   if(!matchMode(owner)){p.sendMessage('The treasure chest is locked outside challenge mode.');return true}
   if(op==='search'){p.sendMessage('The chest is empty. No prize is available.');return true}
   if(Builder.replace(o,new Sc(o.getId()+1,o.getLocation(),o.getType(),o.getRotation()),18))p.sendMessage('You open the treasure chest.')
   return true
 }
 for(n=13283;n<=13291;n+=2){bind(n,'open',chest);bind(n+1,'search',chest)}
})()

