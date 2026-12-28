function stationLayer11008(){
 var L=Java.type('core.game.world.map.Location'),R=Java.type('core.game.world.map.RegionManager'),B=Java.type('core.game.world.map.BuildRegionChunk'),C=Java.type('core.game.world.map.RegionChunk'),Sc=Java.type('core.game.node.scenery.Scenery')
 var l=new L(3115,9323,1),r=R.forId((3115>>6)*256+(9323>>6))
 if(!r.isLoaded())return false
 var old=R.getRegionChunk(l),pl=old.getPlane(),cx=(3115%64)>>3,cy=(9323%64)>>3
 if(old instanceof B)return true
 if(!old.getClass().equals(C.class)||pl!==r.getPlanes()[1]||pl.getRegionChunk(cx,cy)!==old)return false
 var top=R.getObject(l)
 if(!top||top.getId()!==11376||top.getType()!==22||!top.isActive())return false
 var next=new B(old.getBase(),old.getRotation(),pl),layer=next.getObjects(0),original=old.getObjects()
 next.setBase(old.getBase());next.setCurrentBase(old.getCurrentBase());next.setItems(old.getItems());next.setRotation(old.getRotation())
 for(var x=0;x<8;x++)layer[x]=original[x]
 next.setObjects(original)
 var field=C.class.getDeclaredField('flags');field.setAccessible(true);field.set(next,field.get(old))
 var furnace=new Sc(11008,l,10,0);furnace.setActive(true);furnace.setRenderable(true)
 next.getObjects(1)[3115%8][9323%8]=furnace
 if(next.getIndex(3115%8,9323%8,11008)!==1||next.getIndex(3115%8,9323%8,-1)!==0)return false
 pl.setRegionChunk(cx,cy,next)
 return true
}
