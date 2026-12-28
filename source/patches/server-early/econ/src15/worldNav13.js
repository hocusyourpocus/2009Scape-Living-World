// Bind only verified unhandled actions at the original map positions.
;(function(){
 var rm=J('core.game.world.map.RegionManager'),Def=J('core.cache.def.impl.SceneryDefinition'),I=J('core.game.node.item.Item'),F=J('kotlin.jvm.functions.Function2')
 function ready(p,o){
  return p.isActive()&&o.isActive()&&distance(p,o)<=4&&!p.isTeleporting()&&!p.inCombat()&&!p.getLocks().isMovementLocked()
 }
 function bind(id,x,y,action,handle){
  var tile=new L(x,y,0),prev=IL6.get(id,1,action),plugin=Def.getOptionHandler(id,action)
  if(prev||plugin&&String(plugin.getClass().getSimpleName())!=='DoorManagingPlugin')return
  var fn=Java.extend(F,{invoke:function(p,o){
    if(!o.getLocation().equals(tile)){
     if(plugin)return !!plugin.handle(p,o,action)
     return false
    }
    if(ready(p,o))handle(p,o)
    return true
  }})
  IL6.add(id,1,Java.to([action],'java.lang.String[]'),new fn())
 }
 function clear(l){return rm.isTeleportPermitted(l)&&!(rm.getClippingFlag(l)&0x200100)}
 function move(p,l){p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(l)}
 function cave(p,target){if(clear(target))move(p,target);else msg6(p,'The tunnel is blocked.')}
 bind(17209,2403,3418,'enter',function(p){cave(p,new L(2409,9812,0))})
 function outside(p){cave(p,new L(2402,3419,0))}
 bind(17222,2408,9811,'exit',outside)
 bind(17223,2409,9811,'exit',outside)
 // Both doors have their hinge on the west side. The grove is east.
 function through(p,o,quick){
  var y=o.getLocation().getY(),inside=p.getLocation().getX()>=2817
  function cross(){
   if(!ready(p,o)||distance(p,o)>2||inside!==(p.getLocation().getX()>=2817))return
   var landing=new L(inside?2816:2818,y,0)
   if(!clear(landing)){msg6(p,'The gate is blocked.');return}
   if(!inside){
    var inv=p.getInventory()
    if(inv.getAmount(6306)<100||!inv.remove(new I(6306,100))){msg6(p,'You need 100 trading sticks to enter the hardwood grove.');return}
   }
   move(p,landing)
  }
  if(inside||quick)cross()
  else menu9(p,'Enter the hardwood grove?',['Pay 100 trading sticks.','Stay outside.'],function(i){if(i===0)cross()})
 }
 ;[9038,9039].forEach(function(id,i){
  bind(id,2817,3083+i,'quick-pay(100)',function(p,o){through(p,o,true)})
  bind(id,2817,3083+i,'open',function(p,o){through(p,o,false)})
 })
})()
