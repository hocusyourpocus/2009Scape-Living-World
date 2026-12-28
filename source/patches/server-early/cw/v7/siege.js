command('castlewars 2');advance(5);bob.getProperties().setRetaliating(false)
for(var idx=0;idx<3;idx++){command('catapult');advance(20);print('supply',bob.getLocation())}
use(36574,2423,3075);assert(bag.contains(4043,1),'rocks')
for(var idx=0;idx<2;idx++){command('catapult');advance(22);print('siege',bob.getLocation())}
var victim=AI.get(3);victim.teleport(new L(2400,3104,0));victim.lock(35);advance(3);var hp=victim.getSkills().getLifepoints()
use(4382,2413,3088);print('HP',hp,victim.getSkills().getLifepoints());assert(!bag.contains(4043,1)&&victim.getSkills().getLifepoints()<hp,'catapult')
command('stop');advance(4);home();clean();print('PASS catapult')
