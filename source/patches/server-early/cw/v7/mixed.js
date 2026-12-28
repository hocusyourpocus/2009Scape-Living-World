portal(4388,3082);press(0);press(3);press(2);press(0);press(4);press(4);press(1);press(3);press(4);press(2);advance(5)
var mageBot=AI.get(2);assert(bob.getLocation().getX()<2380,'red')
bob.setAttribute('godMode',java.lang.Boolean.TRUE);bob.getProperties().setRetaliating(false)
go(2400,3104,0);mageBot.teleport(new L(2404,3104,0));advance(2)
for(var z=0;z<6;z++){advance(5);print('casting',mageBot.getLocation(),mageBot.getInventory().getAmount(560),mageBot.getProperties().getAutocastSpell(),mageBot.getProperties().getCombatPulse().isAttacking())}
go(2428,3075,3);use(4902,2429,3074);assert(eq.get(3)&&eq.get(3).getId()===4037,'blue banner');go(2371,3132,3);use(4903,2370,3133);assert(!eq.get(3),'score red');command('stop');advance(6)
portal(4408,3089);press(3);advance(3)
portal(4387,3096);press(2);advance(3);assert(bob.getLocation().getX()>2420,'blue');advance(145);command('status');command('stop');advance(6);clean();print('PASS all')
