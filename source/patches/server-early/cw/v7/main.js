var Pkt=J('core.net.packet.in.Packet'),C=J('core.net.packet.in.Packet$ContinueOption'),processBtn=proc.class.getDeclaredMethod('process',Pkt.class);processBtn.setAccessible(true)
function press(i){
 var box=bob.getInterfaceManager().getChatbox()
 assert(box&&bob.getDialogueInterpreter().getActions().size()===1,'no menu')
 processBtn.invoke(proc.INSTANCE,new C(bob,box.getId(),i+2,-1,0));advance(3)
}
advance(4)
function portal(id,y){go(2440,y,0);use(id,2438,y)}
portal(4388,3082);press(0);press(3);press(2);press(0);press(4);press(4);press(1);press(3);press(4);press(2);advance(5)
print('team',bob.getLocation(),AI.get(2).getLocation(),AI.get(2).getProperties().getAutocastSpell())
go(2383,3134,0);use(4467,2385,3134);use(4467,2385,3134)
go(2413,3073,0);bob.getSkills().setLevel(17,99);use(4465,2415,3073)
command('stop')
