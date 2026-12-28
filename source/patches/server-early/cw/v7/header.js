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

