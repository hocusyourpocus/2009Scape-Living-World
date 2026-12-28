var J=Java.type,G=J('core.game.system.command.sets.LocalGate'),A=J('core.net.packet.in.Packet$PlayerAction'),proc=J('core.net.packet.PacketProcessor')
var act=proc.class.getDeclaredMethod('processPlayerAction',A.class);act.setAccessible(true)
var old=bob.getInteraction().get(0),initSafe=bob.getProperties().isSafeZone()
function click(target){act.invoke(proc.INSTANCE,new A(bob,0,target.getIndex()))}
function clean(){assert(!G.rule,'gate');assert(bob.getProperties().isSafeZone()===initSafe,'safe');assert(bob.getInteraction().get(0)===old,'menu');assert(!bob.getSkullManager().isWilderness(),'wild')}
var h=J('core.game.system.command.CommandMapping').INSTANCE.get('minibots').getHandle()
function command(s){h.invoke(bob,Java.to(('minibots '+s).split(' '),'java.lang.String[]'))}
function assert(ok,x){if(!ok)throw Error(x)}
function advance(n){for(var i=0;i<n;i++){GW.setTicks(GW.getTicks()+1);GW.getPulser().updateAll();for(var j=1;j<60;j++){var b=AI.get(j);if(b){b.tick();b.reset()}}}}
function home(){assert(bob.getLocation().getX()==2442,'not back');for(var j=2;j<60;j++)assert(AI.get(j)==null,'leaked '+j)}
for(var a=0;a<7;a++){bob.getSkills().setStaticLevel(a,99);bob.getSkills().setLevel(a,99)};bob.getSkills().setLifepoints(99)
var S=J('core.net.packet.in.Packet$SceneryAction'),sc=proc.class.getDeclaredMethod('processSceneryAction',S.class);sc.setAccessible(true)
function use(id,x,y){print('click',id,bob.getLocation());sc.invoke(proc.INSTANCE,new S(bob,0,id,x,y));advance(7);print('after',bob.getLocation(),bob.getEquipment().get(3))}
var Item=J('core.game.node.item.Item'),eq=bob.getEquipment(),bag=bob.getInventory()
function go(x,y,z){bob.teleport(new L(x,y,z));advance(3)}
command('castlewars 2');advance(5);bob.getProperties().setRetaliating(false)
go(2414,3087,0);use(4382,2413,3088);bag.add(new Item(4043));var victim=AI.get(3);victim.teleport(new L(2400,3104,0));victim.lock(35);advance(3);var hp=victim.getSkills().getLifepoints()
use(4382,2413,3088);print('HP',hp,victim.getSkills().getLifepoints());assert(!bag.contains(4043,1)&&victim.getSkills().getLifepoints()<hp,'catapult')
command('stop');advance(4);home();clean();print('PASS catapult')
command('castlewars 4');advance(5);bob.getProperties().setRetaliating(false)
use(4469,2426,3080);assert(bob.getLocation().getY()===3082,'north exit')
use(4469,2426,3080);checkBlue()
use(4469,2423,3076);assert(bob.getLocation().getX()===2421,'west exit')
use(4469,2423,3076);checkBlue()
function checkBlue(){var l=bob.getLocation();assert(l.getX()>=2424&&l.getY()<=3079&&l.getZ()===1,'spawn')}
eq.replace(new Item(4151),3);eq.replace(new Item(8850),5)
function gear(){assert(eq.get(3)&&eq.get(3).getId()===4151&&eq.get(5)&&eq.get(5).getId()===8850&&!bag.contains(4039,1)&&!bag.contains(4151,1)&&!bag.contains(8850,1),'gear')}
go(2371,3132,3);gear();use(4903,2370,3133);assert(eq.get(3).getId()===4039,'banner')
go(2428,3075,3);assert(eq.get(3).getId()===4039,'auto score');use(4902,2429,3074);gear();use(4902,2429,3074)
go(2371,3132,3);use(4903,2370,3133);bob.getSkills().setLifepoints(0);bob.startDeath(AI.get(4));advance(9);gear();checkBlue()
go(2371,3132,3);use(4903,2370,3133);command('stop');advance(4);gear();home();clean();print('PASS gear')
command('castlewars 2');advance(5);bob.setAttribute('godMode',java.lang.Boolean.TRUE);bob.getProperties().setRetaliating(false)
for(var trip=0;trip<6;trip++){
 var red=trip%2===0
 for(var move=0;move<14;move++){
 var p=bob.getLocation()
 if(p.getZ()===3&&(p.getX()<2400)===red)break
 command(trip===2?'next tunnel':trip===4?'next side':'next');advance(2);for(var h1=0;h1<80&&bob.getWalkingQueue().hasPath();h1++)advance(1);advance(3)
 }
 assert(move<14,'stuck '+bob.getLocation())
 bob.getProperties().getCombatPulse().stop();if(red)use(4903,2370,3133);else use(4902,2429,3074)
}
advance(4);home();clean();assert(bob.getInventory().getAmount(4067)===2,'payout');print('PASS payout')

