command('castlewars 2');advance(5);bob.getProperties().setRetaliating(false)
go(2414,3087,0);use(4382,2413,3088);bag.add(new Item(4043));var victim=AI.get(3);victim.teleport(new L(2400,3104,0));victim.lock(35);advance(3);var hp=victim.getSkills().getLifepoints()
use(4382,2413,3088);print('HP',hp,victim.getSkills().getLifepoints());assert(!bag.contains(4043,1)&&victim.getSkills().getLifepoints()<hp,'catapult')
command('stop');advance(4);home();clean();print('PASS catapult')
