// Handle the cache's unbound main-window Close actions only. Leave native
// plugins, overlays, dialogue boxes, side tabs and unrelated clicks alone.
var uiTargets11=[[2,29],[101,3],[147,32],[186,1],[249,5],[250,3],[251,6],[252,1],[260,46],[379,8],[484,27],[490,31],[497,73],[522,6],[523,100],[537,39],[681,6],[709,16]]
function uiBindClose11(){
 var il=J('core.game.interaction.InterfaceListeners')
 uiTargets11.forEach(function(pair){
   var i=pair[0],child=pair[1]
   if(il.get(i)||il.get(i,child))return
   var clicked=Java.extend(J('kotlin.jvm.functions.Function6'),{invoke:function(p,c,opcode,button,slot,item){
     var im=p.getInterfaceManager()
     if(Number(opcode)!==155||Number(button)!==child||!c||c.getId()!==i||c.getPlugin()||im.getOpened()!==c)return java.lang.Boolean.FALSE
     im.close()
     return java.lang.Boolean.TRUE
   }})
   il.add(i,child,new clicked())
 })
}
uiBindClose11()

