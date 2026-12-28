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
