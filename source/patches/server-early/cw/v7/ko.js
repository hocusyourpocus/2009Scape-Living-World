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
command("castlewars 20");advance(1)
function checkRoom(i){var l=AI.get(i).getLocation(),x=l.getX(),y=l.getY();assert(l.getZ()===1&&(i<=11?x>=2423&&x<=2431&&y>=3072&&y<=3080:x>=2368&&x<=2376&&y>=3127&&y<=3135),'room '+i+' '+l)}
for(var z=1;z<=21;z++)checkRoom(z)
print('rooms OK')
assert(!AI.get(12).isAttackable(bob,null,false),'room')
advance(8)
var actors=[bob,AI.get(2),AI.get(12)]
actors.forEach(function(b,i){b.getProperties().getCombatPulse().stop();b.teleport(new L(2400+i,3104,0))})
advance(2)
assert(AI.get(12).isAttackable(bob,null,false),'enemy');assert(!AI.get(2).isAttackable(bob,null,false),'ally')
click(AI.get(12));assert(bob.getProperties().getCombatPulse().getVictim()===AI.get(12),'click')
actors.forEach(function(b){b.getSkills().setLifepoints(0);b.startDeath(b===bob?AI.get(12):bob)})
advance(8);checkRoom(1);checkRoom(2);checkRoom(12);print("respawn PASS");command("stop");advance(4);home();clean()
