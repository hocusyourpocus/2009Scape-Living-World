 // Sample only a live dungeon's occupants. A trigger is one crossing, not a tick
 // spent standing on the same pair of floor tiles or inside the same cage.
 function monitorDungeon(owner){
  var h=owner.getHouseManager(),top=h.getHouseRegion(),below=h.getDungeonRegion(),epoch=owner.getAttribute(counter)
  if(!below||!epoch||!owner.getAttribute(active)||owner.getAttribute(where)!==top)return
  var last=[],dirs=J('core.game.world.map.Direction').values()
  function stone(l){
   if(!l||l.getZ()!==0||l.getRegionId()!==below.getId())return null
   var room=h.getRoom(l)
   if(!room)return null
   var x=l.getX()&7,y=l.getY()&7
   if(room.getProperties()===RP.OUBILETTE){
    if(x<2||x>5||y<2||y>5)return null
    var floor=room.getHotspot(BH.OUBLIETTE_FLOOR),kind=floor?floor.getDecorationIndex():-1
    if(kind>=0&&kind<=3)return {key:room,kind:5+kind}
    return null
   }
   if(!room.isBuilt(BH.DUNGEON_TRAP)&&!room.isBuilt(BH.DUNGEON_TRAP2))return null
   var c=RM.getRegionChunk(l),items=c&&c.getObjects(x,y)
   if(items)for each(var o in items){
    if(!o||!o.isActive())continue
    var n=o.getId()-13356
    if(n>=0&&n<10)return {key:[l.getChunkX(),l.getChunkY(),o.getRotation(),n%5].join(':'),kind:n%5}
   }
   return null
  }
  function trigger(q,t){
   var s=q.getSkills(),w=q.getWalkingQueue(),hp=s.getLifepoints(),n=t.kind
   var damage=[2,1,0,0,0,3,1,3,4][n],hold=[0,3,5,2,0,0,2,0,0][n]
   if(n===4){
    var dest=h.getEnterLocation()
    if(!dest||dest.getRegionId()!==top.getId()||!RM.isTeleportPermitted(dest)||(RM.getClippingFlag(dest)&0x12c0100)!==0){
     msg(q,'The teleport trap fizzles. There is no safe house entrance.')
     return
    }
    w.reset()
    q.getProperties().setTeleportLocation(dest)
   }
   // No delayed combat impacts: a challenge ending or a player leaving this
   // instanced house cannot take damage into a different area.
   if(damage&&hp>1)s.setLifepoints(Math.max(1,hp-damage))
   if(hold){w.reset();if(!q.getLocks().isMovementLocked())q.getLocks().lockMovement(hold)}
   msg(q,['Spikes shoot up underfoot!','A man trap snaps shut on your ankle!','Tangled vines hold you in place.',
    'You slip on a handful of marbles!','The trap sends you back to the house entrance.',
    'You land on the spikes!','A tentacle grabs at your feet!','The flames scorch your feet!',
    'The rocnar lunges up from the pit!'][n])
  }
  function check(q,now){
   if(!q||q===owner||!q.isActive()||q.isTeleporting()||q.getSkills().getLifepoints()<1||!h.isInHouse(q))return
   var l=q.getLocation()
   if(l.getZ()!==0||l.getRegionId()!==below.getId())return
   var prior=null
   for(var i=0;i<last.length;i++)if(last[i].player===q){prior=last[i];break}
   var here=stone(l),mid=null,r=q.getWalkingQueue().getRunDir()
   if(prior&&r>=0&&r<dirs.length&&!l.equals(prior.at)){
    // Derive the real intermediate tile using the final step, even on a turn.
    var m=l.transform(-dirs[r].getStepX(),-dirs[r].getStepY(),0)
    if(Math.max(Math.abs(m.getX()-prior.at.getX()),Math.abs(m.getY()-prior.at.getY()))===1)mid=stone(m)
   }
   var prev=prior&&prior.key,hit=mid&&mid.key!==prev?mid:here&&here.key!==prev?here:null
   now.push({player:q,at:l,key:here&&here.key})
   if(hit)trigger(q,hit)
  }
  var Monitor=Java.extend(Pulse,{pulse:function(){
   if(owner.getAttribute(counter)!==epoch||!owner.getAttribute(active)||owner.getAttribute(where)!==top||
      !present(owner,h,top)||h.getDungeonRegion()!==below)return true
   var now=[],guests=below.getPlanes()[0].getPlayers().toArray()
   for each(var g in guests)check(g,now)
   last=now
   return false
  }})
  GW.getPulser().submit(new Monitor(1))
 }

