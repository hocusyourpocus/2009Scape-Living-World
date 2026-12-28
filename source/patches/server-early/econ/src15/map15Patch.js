// Native per-player wall morphs and overlapping scenery in seven fixed chunks.
// Never remove clipping, change quest progress, or substitute a global object.
;(function(){
 var R=J('core.game.world.map.RegionManager'),B=J('core.game.world.map.BuildRegionChunk'),Sc=J('core.game.node.scenery.Scenery')
 var Def=J('core.cache.def.impl.SceneryDefinition'),F=J('kotlin.jvm.functions.Function2'),api=J('core.api.ContentAPIKt')
 var layers=[]
 function layer(at,primary,extra,type,rotation){
   var x=at.getX(),y=at.getY(),z=at.getZ(),reg=R.forId((x>>6)*256+(y>>6))
   var base=R.getObject(at)
   if(!base||base.getId()!==primary||!base.isActive())return false
   var obj=R.getObject(z,x,y,extra)
   if(obj&&obj.getId()===extra&&obj.isActive())return true
   var old=R.getRegionChunk(at),plane=reg.getPlanes()[z],cx=(x%64)>>3,cy=(y%64)>>3
   if(plane.getRegionChunk(cx,cy)!==old)return false
   // RegionChunk has one object slot per tile. Use the server's layered
   // implementation to keep the wall plus its floor, or both tunnel actions.
   var chunk=old
   if(!(old instanceof B)){
    // A static chunk keeps its scenery on unload and only clears update
    // flags. Dynamic chunks instead discard the entire scenery array.
    // Preserve static behavior for these fixed map tiles.
    var Fixed=Java.extend(B,{clear:function(){chunk.resetFlags()}})
    chunk=new Fixed(old.getBase(),old.getRotation(),plane)
    chunk.setCurrentBase(old.getCurrentBase())
    for(var n=0;n<8;n++)chunk.getObjects(0)[n]=old.getObjects()[n]
    chunk.setObjects(old.getObjects());chunk.setItems(old.getItems())
   }
   var overlay=new Sc(extra,at,type,rotation)
   chunk.store(overlay)
   if(chunk!==old)plane.setRegionChunk(cx,cy,chunk)
   if(R.getObject(at)!==base||R.getObject(z,x,y,extra)!==overlay){
    if(chunk!==old)plane.setRegionChunk(cx,cy,old)
    return false
   }
   return true
 }
 function bind(ids,op,fn,dest){
   var ops=Java.to([op],'java.lang.String[]')
   ids.forEach(function(id){
    if(IL6.get(id,1,op)||Def.getOptionHandler(id,op))return
    var listener=Java.extend(F,{invoke:fn})
    IL6.add(id,1,ops,new listener())
    if(dest&&!IL6.getOverride(1,id,op)){
      var target=Java.extend(F,{invoke:dest})
      IL6.addDestOverrides(1,Java.to([id],'int[]'),ops,new target())
    }
   })
 }
 function ready(p){
   return p.isActive()&&!p.isTeleporting()&&!p.inCombat()&&!p.getLocks().isMovementLocked()&&!p.getLocks().isInteractionLocked()
 }
 function free(t){return R.isLandscape(t)&&R.isTeleportPermitted(t)&&!(R.getClippingFlag(t)&0x200100)}
 function bridge(row){
   var x=row[0],y=row[1],dx=row[2],dy=row[3],bit=row[4],wall=row[5],floor=row[6],outer=row[7]
   var a=new L(x,y,1),b=a.transform(dx,dy,0),front=a.transform(-dx,-dy,0),back=b.transform(dx,dy,0)
   function ensure(){return layer(a,wall,floor,22,dy)}
   layers.push(ensure)
   function side(p){
     var u=p.getLocation()
     return (u.getX()-x)*dx+(u.getY()-y)*dy>0?back:front
   }
   bind([row[8]],'push',function(p,o){
     if(!o.getLocation().equals(a))return false
     if(!ready(p)||!p.getLocation().equals(front)||api.getVarbit(p,bit)!==0)return true
     if(!ensure()||!free(back)){msg6(p,'The other side is obstructed.');return true}
     p.getWalkingQueue().reset();p.lock(2);api.setVarbit(p,bit,1,true)
     var Fall=Java.extend(Pulse,{pulse:function(){
       if(p.isActive()&&api.getVarbit(p,bit)===1){
         api.setVarbit(p,bit,2,true)
         msg6(p,'The wall falls into place. You can now walk across the floor.')
       }
       return true
     }})
     GW.getPulser().submit(new Fall(1))
     return true
   },function(){return front})
   bind([row[9],row[10]],'walk-across',function(p,o){
     var t=o.getLocation()
     if(!t.equals(a)&&!t.equals(b))return false
     if(!ready(p)||api.getVarbit(p,bit)!==2)return true
     var from=p.getLocation(),to=from.equals(front)?back:from.equals(back)?front:null
     if(!to||!free(to)){msg6(p,'Stand at the end of the fallen wall first.');return true}
     var v=R.getObject(1,x,y,floor),w=R.getObject(b)
     if(!v||!w||v.getId()!==floor||w.getId()!==outer||v.getChild(p).getId()!==row[9]||w.getChild(p).getId()!==row[10])return true
     // Exactly three straight steps. A direct movement queue is required
     // because the two fallen tiles have intentionally blocked ground.
     var walk=p.getWalkingQueue();walk.reset();p.lock(4)
     walk.addPath(to.getX(),to.getY(),false)
     return true
   },function(p){return side(p)})
 }
 if(typeof questNative12==='undefined'||!questNative12.find('DARKNESS_OF_HALLOWVALE')){
   bridge([3605,3204,0,1,2599,18128,18129,18130,18074,18076,18077])
   bridge([3602,3214,1,0,2600,18131,18133,18132,18079,18082,18081])
   bridge([3623,3208,0,1,2601,18134,18135,18136,18101,18103,18104])
 }
 if(typeof questNative12==='undefined'||!questNative12.find('TOKTZ_KET_DILL')){
   var targets=[[31238,2095,5661,0,1],[31239,2075,5682,1,0],[31276,2509,5181,0,0],[31278,2521,5199,0,1]]
   targets.forEach(function(r){
     var tile=new L(r[1],r[2],r[3])
     layers.push(function(){return layer(tile,31221,r[0],10,r[4])})
   })
   var blocked=function(p,o){
     var a=o.getLocation(),x=a.getX(),y=a.getY(),z=a.getZ()
     var hit=targets.some(function(r){
       var dx=x-r[1],dy=y-r[2]
       return z===r[3]&&(r[4]===1?dx===0&&dy>=0&&dy<=2:dy===0&&dx>=0&&dx<=2)
     })
     if(!hit)return false
     msg6(p,'The tunnel is blocked. TokTz-Ket-Dill is not available in this world yet.')
     return true
   }
   bind([31221],'go-through-wall',blocked)
   bind([31238,31239,31258],'mine-through',blocked)
 }
 var Start=Java.extend(Pulse,{pulse:function(){
   layers.forEach(function(f){try{if(!f())print('[V8] Scenery layer unavailable')}catch(e){err2('map15',e)}})
   return true
 }})
 GW.getPulser().submit(new Start(2))
})()


