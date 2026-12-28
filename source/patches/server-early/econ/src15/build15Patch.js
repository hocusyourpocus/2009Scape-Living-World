// Player-owned Workshop upgrades. Higher tiers keep their native save indices.
;(function(){
 var C='content.global.skill.construction.',D=J(C+'Decoration'),SB=J('core.game.node.scenery.SceneryBuilder'),RM=J('core.game.world.map.RegionManager')
 var IL=J('core.game.interaction.InteractionListeners'),F=J('kotlin.jvm.functions.Function2'),I=J('core.game.node.item.Item')
 var lines=D.RUNE_CASE1.getReqsText();lines[2]='Fire + air: 1 each';lines[3]='Earth + water: 1 each'
 lines=D.RUNE_CASE2.getReqsText();lines[2]='Body + cosmic: 1 each';lines[3]='Chaos + nature: 1 each'
 function tell(p,s){p.getPacketDispatch().sendMessage(s);return true}
 function install(id){
  if(IL.get(id,1,'upgrade'))return
  var fn=Java.extend(F,{invoke:function(p,o){
   var h=p.getHouseManager(),l=o.getLocation(),pl=p.getLocation()
   if(!h.isLoaded()||!h.isInHouse(p)||!h.isBuildingMode()||h.getHouseRegion().getId()!==l.getRegionId())return tell(p,'Use building mode in your own house to upgrade this.')
   if(!o.isActive()||o.getId()!==id||p.isTeleporting()||p.getLocks().isMovementLocked()||pl.getZ()!==l.getZ()||Math.abs(pl.getX()-l.getX())>3||Math.abs(pl.getY()-l.getY())>3)return true
   var room=h.getRoom(l)
   if(!room||String(room.getProperties().name())!=='WORKSHOP')return true
   var match=null,next=null,idx=0,hot=room.getHotspots(),style=h.getStyle()
   for(var i=0;i<hot.length;i++){
    var hs=hot[i],at=hs.getDecorationIndex()
    if(at<0||l.getChunkOffsetX()!==hs.getCurrentX()||l.getChunkOffsetY()!==hs.getCurrentY())continue
    var group=hs.getHotspot().getDecorations()
    if(at+1<group.length&&group[at].getObjectId(style)===id&&group[at+1].getObjectId(style)===id+1){match=hs;next=group[at+1];idx=at+1;break}
   }
   if(!match||RM.getObject(l.getZ(),l.getX(),l.getY(),id)!==o)return true
   if(p.getSkills().getLevel(22)<next.getLevel())return tell(p,'You need level '+next.getLevel()+' Construction to do that.')
   var inv=p.getInventory()
   if(!inv.contains(2347,1)||!inv.contains(8794,1))return tell(p,'You need a hammer and a saw.')
   var bench=id===13706||id===13707
   var mats=bench?Java.to([new I(8778,2),new I(2353,1)],'core.game.node.item.Item[]'):next.getItems()
   if(!inv.containsItems(mats)){
    var need=[]
    for(var j=0;j<mats.length;j++)need.push(mats[j].getAmount()+' x '+String(mats[j].getName()).toLowerCase())
    return tell(p,'This upgrade needs '+need.join(' and ')+'.')
   }
   var replacement=o.transform(id+1)
   if(!inv.remove(mats))return true
   var success=false
   try{success=SB.replace(o,replacement)}finally{
    if(!success)for(var j=0;j<mats.length;j++)inv.add(new I(mats[j].getId(),mats[j].getAmount()),false)
   }
   if(!success)return tell(p,'The furniture could not be upgraded here.')
   match.setDecorationIndex(idx)
   p.animate(match.getHotspot().getBuildingAnimation())
   p.getSkills().addExperience(22,bench?140:next.getExperience(),true)
   return tell(p,'You upgrade the '+String(o.getName()).toLowerCase()+'.')
  }})
  IL.add(id,1,Java.to(['upgrade'],'java.lang.String[]'),new fn())
 }
 ;[13699,13700,13701,13702,13706,13707,13709,13710,13711].forEach(install)
})()
