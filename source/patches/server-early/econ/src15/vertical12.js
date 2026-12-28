// Native special-ladder destinations for fixed, always-present public stair
// and ladder pairs. The generic scan otherwise picks the first nearby ladder
// or cannot resolve the two-plane span. Pair IDs and source coordinates are
// checked against the live scene. Existing routes and plugins take priority.
function installRoutesV12(){
 var routes=J('core.game.global.action.SpecialLadders'),climb=J('core.game.global.action.ClimbActionHandler')
 var defs=J('core.cache.def.impl.SceneryDefinition'),regions=J('core.game.world.map.RegionManager')
 function endpoint(row,i,option){
 var id=row[i],loc=new L(row[i+1],row[i+2],row[i+3]),ob=regions.getObject(loc)
 if(!ob||ob.getId()!==id||ob.getRotation()!==row[i+4]||routes.getDestination(loc)||IL6.get(id,1,option))return null
 var handler=defs.getOptionHandler(id,option)
 if(!handler||String(handler.getClass().getSimpleName())!=='LadderManagingPlugin')return null
 var stand=climb.getDestination(ob)
 if(!stand||stand.getZ()!==loc.getZ())return null
 return {location:loc,stand:stand}
 }
 // Each endpoint is ID, x, y, plane, rotation. Last field is 1 for up, 2 for down, 3 for both.
 var fixed=[
 [1742,2461,3416,0,2,1744,2461,3417,1,2,1],
 [1742,2488,3407,0,3,1744,2489,3408,1,3,1],
 [1738,2517,3429,0,3,1740,2518,3430,1,3,1],
 [4756,2799,2794,0,0,4755,2799,2795,1,0,3],
 [22937,2713,5278,0,3,22938,2713,5279,1,3,3],
 [22937,2738,5278,0,3,22938,2738,5279,1,3,3],
 [22937,2731,5306,0,0,22938,2732,5306,1,0,3],
 [34040,2865,10222,0,0,34041,2865,10223,1,0,1],
 [22250,3798,2873,1,3,22252,3797,2873,2,3,3],
 [22248,3798,2874,1,1,22254,3797,2874,2,1,3],
 [4774,2729,2766,0,0,4776,2729,2766,2,0,3],
 [4775,2713,2766,0,2,4777,2713,2766,2,2,3],
 [4743,2803,2734,0,3,4744,2803,2734,2,3,3],
 [20356,3308,2803,0,1,20357,3308,2803,2,1,3],
 [20356,3279,2771,1,0,20357,3279,2771,3,0,3],
 [20356,3283,2771,1,0,20357,3283,2771,3,0,3],
 [20284,3267,9221,0,0,20285,3267,9221,2,0,3],
 [20284,3268,9229,0,0,20287,3268,9229,2,0,3],
 [20284,3271,9235,0,3,20285,3271,9235,2,3,3],
 [20284,3271,9274,0,1,20285,3271,9274,2,1,3],
 [20284,3280,9255,0,2,20285,3280,9255,2,2,3],
 [20284,3286,9274,0,2,20285,3286,9274,2,2,3],
 [20284,3317,9224,0,2,20285,3317,9224,2,2,3],
 [20284,3317,9250,0,0,20285,3317,9250,2,0,3],
 [20284,3323,9241,0,2,20285,3323,9241,2,2,3],
 [41435,2732,3377,0,0,41436,2732,3378,1,0,1]
 ]
 fixed.forEach(function(r){
 try{
 var low=endpoint(r,0,'climb-up'),high=endpoint(r,5,'climb-down')
 if(!low||!high)return
 if(r[10]&1)routes.add(low.location,high.stand)
 if(r[10]&2)routes.add(high.location,low.stand)
 }catch(e){err2('stairs12',e)}
 })
 // The XML loader also places the Shilo Village ladder 1,000 tiles east.
 // Remove only the orphaned game object, never an existing wall or route.
 var stray=new L(3821,2996,0),dup=regions.getObject(stray)
 if(dup&&dup.getId()===20987&&dup.getType()===10&&dup.getRotation()===1&&
    dup.getLocation().equals(stray)&&!routes.getDestination(stray)){
 J('core.game.node.scenery.SceneryBuilder').remove(dup)
 }
}
var FirstRoutesV12=Java.extend(Pulse,{pulse:function(){installRoutesV12();return true}})
GW.getPulser().submit(new FirstRoutesV12(1))

