load('../../layer11008.js')
;(function(){
 pl110.setRegionChunk((3115%64)>>3,(9323%64)>>3,rc110)
 var qp=J('core.net.packet.PacketProcessor'),send=qp.class.getDeclaredMethod('processSceneryAction',Java.to([sa110.class],'java.lang.Class[]'));send.setAccessible(true)
 var af=J('core.game.node.entity.player.Player').class.getDeclaredField('artificial');af.setAccessible(true)
 function enter(){var p=new AI(spot(3115,9322,1));p.setAttribute('tutorial:complete',true);p.setAttribute('tutorial:stage',1000);p.tick();p.reset();af.setBoolean(p,false);return p}
 function step(p,n){for(var h=0;h<n;h++){GW.setTicks(GW.getTicks()+1);GW.getPulser().updateAll();p.tick();p.reset()}}
 function sid(o){return o?o.getId():-1}
 function test(p,st,id,button){
  p.getInterfaceManager().close();p.getDialogueInterpreter().close();p.getInterfaceManager().closeChatbox();step(p,2)
  API.setVarbit(p,1578,st,true)
  var old=RM.getObject(1,3115,9323,id)
  print('SUBJECT',id,'varbit',st,'base',get(old),'child',get(old.getChild(p)),act(old.getChild(p)),p.getLocation(),p.isActive())
  try{send.invoke(qp.INSTANCE,Java.to([new sa110(p,button,id,3115,9323)],'java.lang.Object[]'))}catch(e){print('DISPATCH ERROR',String(e),String(e.getCause()))}
  step(p,4)
  var ui=p.getInterfaceManager()
  print('BOX',st,id,button,sid(ui.getChatbox()),sid(ui.getOpened()),p.getDialogueInterpreter().getActions().size(),p.getLocation())
 }
 function sig(){
  var os=[]
  for(var x=3112;x<3120;x++)for(var y=9320;y<9328;y++){
   var l=spot(x,y,1),o=RM.getObject(l)
   os.push([get(o),flags(l),o?java.lang.System.identityHashCode(o):0])
  }
  return JSON.stringify(os)
 }
 var p=enter(),old=sig(),bx=RM.getRegionChunk(lc110)
 test(p,1,11008,1)
 print('LAYER install',stationLayer11008(),stationLayer11008())
 print('PRIMARY CACHED',old===sig(),get(RM.getObject(lc110)),get(RM.getObject(1,3115,9323,11008)),get(RM.getObject(1,3115,9323,11376)),bx.getItems()===RM.getRegionChunk(lc110).getItems())
 test(p,0,11008,1);test(p,1,11008,1);test(p,1,11376,0)
 var q=enter();test(q,0,11008,1);test(p,1,11008,1);test(p,1,11010,1)
 print('PRIMARY AFTER',old===sig())
 af.setBoolean(p,true);af.setBoolean(q,true)
})()
