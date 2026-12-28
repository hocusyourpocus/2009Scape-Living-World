// Missing model pairs for ordinary doors in the local V5 build.
// Preserve native handlers, clipping, joint leaves, timers and access checks.
function installDoorPairs12(){
 var loader=J('core.game.system.config.DoorConfigLoader').Companion,Door=J('core.game.system.config.DoorConfigLoader$Door')
 var defs=J('core.cache.def.impl.SceneryDefinition'),reg=loader.getDOORS()
 var freshNorth=!loader.forId(4250)&&!loader.forId(4251)
 var pairs=[[4250,4251],[11620,11624],[11621,11625],[11717,11718],[11719,11720],[39975,39976],[39978,39979],[40108,40109],[41522,41523],[41524,41526]]
 function add(id,partner){
   var d=new Door(id);d.setReplaceId(partner)
   reg.put(java.lang.Integer.valueOf(id),d)
 }
 pairs.forEach(function(pair){
   var closed=pair[0],open=pair[1]
   if(loader.forId(closed)||loader.forId(open))return
   var a=defs.forId(closed),b=defs.forId(open)
   if(!a||!b||String(a.getName())!==String(b.getName()))return
   if(String(a.getOptions()[0]).toLowerCase()!=='open'||String(b.getOptions()[0]).toLowerCase()!=='close')return
   add(closed,open);add(open,closed)
 })
 // Rellekka's two neighbouring doors face opposite ways. Using the
 // double-door routine here loses one leaf when the first is closed.
 if(freshNorth&&loader.forId(4250)&&loader.forId(4251)){
   var il=J('core.game.interaction.InteractionListeners'),nativeDoor=J('core.game.global.action.DoorActionHandler')
   if(!il.get(4250,1,'open')){
     var solo=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
       var l=o.getLocation(),y=l.getY()
       if(l.getX()===2683&&l.getZ()===0&&((y===3679&&o.getRotation()===3)||(y===3680&&o.getRotation()===1))){
         nativeDoor.open(o,null,4251,-1,true,500,false)
       }else nativeDoor.handleDoor(p,o)
       return java.lang.Boolean.TRUE
     }})
     il.add(4250,1,Java.to(['open'],'java.lang.String[]'),new solo())
   }
 }
}
try{installDoorPairs12()}catch(e){print('[Doors] Configuration unavailable',e)}

