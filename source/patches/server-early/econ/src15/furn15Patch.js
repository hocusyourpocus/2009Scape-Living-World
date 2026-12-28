// Use the stock appearance panels for intermediate bedroom tiers. Resolve
// lighting on the exact house objects before the generic beacon listener.
;(function(){
 var Def=J('core.cache.def.impl.SceneryDefinition'),F=J('kotlin.jvm.functions.Function2')
 var S=J('core.game.node.scenery.Scenery'),Builder=J('core.game.node.scenery.SceneryBuilder'),RM=J('core.game.world.map.RegionManager')
 var field=IL6.class.getDeclaredField('listeners');field.setAccessible(true)
 var table=field.get(null)
 function attach(id,op,body,replaceBurner){
  var current=IL6.get(id,1,op)
  if(current&&(!replaceBurner||String(current.getClass().getName())!=='content.global.skill.construction.decoration.chapel.BurnerListener$defineListeners$1'))return
  var key=id+':1:'+op,fn=Java.extend(F,{invoke:function(p,o){
   if(!p||!o||!p.isActive()||!o.isActive()||o.getId()!==id||p.isTeleporting()||p.getLocation().getZ()!==o.getLocation().getZ())return true
   var l=o.getLocation(),now=RM.getObject(l.getZ(),l.getX(),l.getY(),id)
   if(!now||now.getId()!==id||Math.abs(l.getX()-p.getLocation().getX())>4||Math.abs(l.getY()-p.getLocation().getY())>4)return true
   return body(p,o)
  }})
  if(current)table.put(key,new fn())
  else IL6.add(id,1,Java.to([op],'java.lang.String[]'),new fn())
 }
 function alias(ids,b,op){
  var h=Def.getOptionHandler(b,op)
  if(!h)return
  ids.forEach(function(i){if(!Def.getOptionHandler(i,op))attach(i,op,function(p,n){return !!h.handle(p,n,op)})})
 }
 // Some open treasure chests and high-tier storage boxes fall back to the generic
 // door plugin for Close. Use the same animation and state change as other boxes.
 var Box=J('content.global.skill.construction.decoration.pohstorage.StorageOptionPlugin')
 var closeBox=Box.class.getDeclaredMethod('closeBox',Java.to([J('core.game.node.entity.player.Player').class,S.class],'java.lang.Class[]'))
 closeBox.setAccessible(true)
 ;[18783,18797,18805,18807,18809].forEach(function(id){
  var use=Def.getOptionHandler(id,'search'),fallback=Def.getOptionHandler(id,'close')
  if(!use||String(use.getClass().getSimpleName())!=='StorageOptionPlugin'||fallback&&String(fallback.getClass().getSimpleName())!=='DoorManagingPlugin')return
  attach(id,'close',function(p,o){
   closeBox.invoke(use,Java.to([p,o],'java.lang.Object[]'))
   return true
  })
 })
 alias([13157,13158,13159,13160],13155,'change-clothes')
 alias([13164,13165,13166,13167],13162,'preen')
 ;[13609,13611,13613].forEach(function(id){
  var h=Def.getOptionHandler(id,'light')
  if(h&&String(h.getClass().getSimpleName())==='FireplacePlugin')attach(id,'light',function(p,o){return !!h.handle(p,o,'light')})
 })
 ;[13200,13202,13204,13206].forEach(function(id){
  attach(id,'light',function(p,o){
   if(!p.getInventory().contains(590,1)){p.sendMessage('You need a tinderbox to light this.');return true}
   var lit=new S(id+1,o.getLocation(),o.getType(),o.getRotation())
   if(Builder.replace(o,lit,150))p.sendMessage(id<13204?'You light the torch.':'You light the candles.')
   return true
  },true)
 })
})()
