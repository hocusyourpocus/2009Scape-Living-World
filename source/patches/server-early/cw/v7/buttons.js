var Pkt=J('core.net.packet.in.Packet'),C=J('core.net.packet.in.Packet$ContinueOption'),processBtn=proc.class.getDeclaredMethod('process',Pkt.class);processBtn.setAccessible(true)
function press(i){
 var box=bob.getInterfaceManager().getChatbox()
 assert(box&&bob.getDialogueInterpreter().getActions().size()===1,'no menu')
 processBtn.invoke(proc.INSTANCE,new C(bob,box.getId(),i+2,-1,0));advance(3)
}
advance(4)
function portal(id,y){go(2440,y,0);use(id,2438,y)}
