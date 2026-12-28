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

