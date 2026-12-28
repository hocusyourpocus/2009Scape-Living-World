function clearTeam(i){press(i);press(3);press(3);press(4)}
function emptyStart(id,y){portal(id,y);clearTeam(0);press(4);clearTeam(1);press(4);press(2);assert(!G.rule,'empty game started')}
emptyStart(4388,3082);press(0);press(2);press(0);press(4);press(4);press(2)
var mageBot=AI.get(2);assert(bob.getLocation().getX()<2380&&mageBot&&!AI.get(3),'red roster')
bob.setAttribute('godMode',java.lang.Boolean.TRUE);bob.getProperties().setRetaliating(false)
go(2400,3104,0);mageBot.teleport(new L(2404,3104,0));advance(23);assert(mageBot.getInventory().getAmount(560)<3000,'no casts');print('PASS mage')
function doors(red){
 bob.getSkills().setStaticLevel(17,99);bob.getSkills().setLevel(17,99)
 go(red?2383:2416,red?3134:3073,0)
 function clickDoor(r){if(r)use(4467,2385,3134);else use(4465,2415,3073)}
 clickDoor(red);assert(bob.getLocation().getX()===(red?2386:2413),'exit')
 clickDoor(red);assert(bob.getLocation().getX()===(red?2383:2416),'own entry')
 go(red?2413:2386,red?3073:3134,0)
 for(var k=0;k<25;k++){clickDoor(!red);if(bob.getLocation().getX()===(red?2416:2383))break}
 assert(k<25,'enemy entry');clickDoor(!red);assert(bob.getLocation().getX()===(red?2413:2386),'escape')
 print('PASS doors',red)
}
doors(true)
go(2428,3075,3);use(4902,2429,3074);assert(eq.get(3)&&eq.get(3).getId()===4037,'blue banner');go(2371,3132,3);use(4903,2370,3133);assert(!eq.get(3),'score red');command('stop');advance(6)
for(var r=0;r<6;r++){portal(4408,3089);press(3);advance(3)}
portal(4387,3096);press(0);press(3);press(1);press(4);press(4);press(2);advance(3);assert(bob.getLocation().getX()>2420,'blue')
var types={},total=0
for(var i=2;i<60;i++){if(!AI.get(i))continue;total++;var w=AI.get(i).getEquipment().get(3).getId();types[w]=(types[w]||0)+1}
print('roster',JSON.stringify(types));assert(total===19&&types[1387]===6&&types[861]===6,'roster')
doors(false);advance(100);command('status');command('stop');advance(6);clean();print('PASS all')

