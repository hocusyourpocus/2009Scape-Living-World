command('castlewars 4');advance(5);bob.getProperties().setRetaliating(false)
use(4469,2426,3080);assert(bob.getLocation().getY()===3082,'north exit')
use(4469,2426,3080);checkBlue()
use(4469,2423,3076);assert(bob.getLocation().getX()===2421,'west exit')
use(4469,2423,3076);checkBlue()
function checkBlue(){var l=bob.getLocation();assert(l.getX()>=2424&&l.getY()<=3079&&l.getZ()===1,'spawn')}
eq.replace(new Item(4151),3);eq.replace(new Item(8850),5)
function gear(){assert(eq.get(3)&&eq.get(3).getId()===4151&&eq.get(5)&&eq.get(5).getId()===8850&&!bag.contains(4039,1)&&!bag.contains(4151,1)&&!bag.contains(8850,1),'gear')}
go(2371,3132,3);gear();for(var ii=0;ii<27;ii++)bag.replace(new Item(385),ii);use(4903,2370,3133);gear();bag.removeAll(385);use(4903,2370,3133);assert(eq.get(3).getId()===4039,'banner')
go(2428,3075,3);assert(eq.get(3).getId()===4039,'auto score');use(4902,2429,3074);gear();use(4902,2429,3074)
go(2371,3132,3);use(4903,2370,3133);bob.getSkills().setLifepoints(0);bob.startDeath(AI.get(4));advance(9);gear();checkBlue()
go(2371,3132,3);use(4903,2370,3133);command('stop');advance(4);gear();home();clean();print('PASS gear')

