var J=Java.type,G=J('core.game.system.command.sets.LocalGate'),A=J('core.net.packet.in.Packet$PlayerAction'),proc=J('core.net.packet.PacketProcessor')
var act=proc.class.getDeclaredMethod('processPlayerAction',A.class);act.setAccessible(true)
var old=bob.getInteraction().get(0),initSafe=bob.getProperties().isSafeZone()
function click(target){act.invoke(proc.INSTANCE,new A(bob,0,target.getIndex()))}
function clean(){assert(!G.rule,'gate');assert(bob.getProperties().isSafeZone()===initSafe,'safe');assert(bob.getInteraction().get(0)===old,'menu');assert(!bob.getSkullManager().isWilderness(),'wild')}
var h=J('core.game.system.command.CommandMapping').INSTANCE.get('minibots').getHandle()
function command(s){h.invoke(bob,Java.to(('minibots '+s).split(' '),'java.lang.String[]'))}
function assert(ok,x){if(!ok)throw Error(x)}
function advance(n){for(var i=0;i<n;i++){GW.setTicks(GW.getTicks()+1);GW.getPulser().updateAll();for(var j=1;j<180;j++){var b=AI.get(j);if(b){b.tick();b.reset()}}}}
function home(){assert(bob.getLocation().getX()==2442,'not back');for(var j=2;j<180;j++)assert(AI.get(j)==null,'leaked '+j)}
for(var a=0;a<7;a++){bob.getSkills().setStaticLevel(a,99);bob.getSkills().setLevel(a,99)};bob.getSkills().setLifepoints(99)
var S=J('core.net.packet.in.Packet$SceneryAction'),sc=proc.class.getDeclaredMethod('processSceneryAction',S.class);sc.setAccessible(true)
function use(id,x,y){print('click',id,bob.getLocation());sc.invoke(proc.INSTANCE,new S(bob,0,id,x,y));advance(7);print('after',bob.getLocation(),bob.getEquipment().get(3))}
var Item=J('core.game.node.item.Item'),eq=bob.getEquipment(),bag=bob.getInventory()
function go(x,y,z){bob.teleport(new L(x,y,z));advance(3)}

var Pkt=J('core.net.packet.in.Packet'),C=J('core.net.packet.in.Packet$ContinueOption'),processBtn=proc.class.getDeclaredMethod('process',Pkt.class);processBtn.setAccessible(true)
function press(i){
 var box=bob.getInterfaceManager().getChatbox()
 assert(box&&bob.getDialogueInterpreter().getActions().size()===1,'no menu')
 processBtn.invoke(proc.INSTANCE,new C(bob,box.getId(),i+2,-1,0));advance(3)
}
advance(4)
function portal(id,y){go(2440,y,0);use(id,2438,y)}
function active(n){var count=0;for(var j=2;j<180;j++)if(AI.get(j))count++;print('active bots',count);assert(count===n,'expected '+n)}
command('auto');advance(5);active(50)
portal(4387,3096);press(0);advance(3);active(49);assert(bob.getLocation().getX()>2422,'blue')
go(2429,3074,1);use(4406,2430,3072);active(50);homeLoc()
function homeLoc(){assert(bob.getLocation().getX()===2442,'lobby')}
portal(4388,3082);press(0);advance(4);active(49);assert(bob.getLocation().getX()<2377,'red')
go(2370,3133,1);use(4407,2368,3134);active(50);homeLoc()
portal(4408,3089);press(1);press(2);advance(3);active(49);command('status');command('stop');advance(5);home();clean()
command('castlewars 50');advance(7);active(49);command('status');command('stop');advance(5);home();clean()
command('castlewars 6');advance(7);active(6);command('stop');advance(5);home();clean();print('PASS RELEASE')
