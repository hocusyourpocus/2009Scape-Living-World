var actItem=J('core.net.packet.in.Packet$ItemAction'),actUse=J('core.net.packet.in.Packet$UseWithScenery')
function slot(id){for(var i=0;i<28;i++)if(bag.get(i)&&bag.get(i).getId()===id)return i;return -1}
function report(){
 print('match',m.t,m.trips[0],m.trips[1],m.fired[0],m.fired[1],m.scores[0],m.scores[1])
 for(var j=0;j<m.units.length;j++){var u=m.units[j];print(u.side,u.id,u.b.getLocation(),u.key,u.carrier,u.b.getWalkingQueue().hasPath(),u.b.getInventory().getAmount(4043),u.plan&&u.plan.d)}
}
bag.add(new Item(4043));bag.add(new Item(1265))
command('castlewars 12');advance(5);command('inspect');var m=bob.getAttribute('testmatch')
go(2400,3104,0);bag.add(new Item(4053));processBtn.invoke(proc.INSTANCE,new actItem(bob,0,4053,slot(4053),149,0));advance(4);print('barricade',slot(4053),m.props.length)
if(m.props.length){var q=m.props[0].obj.getLocation();print('clip',q,RM.isClipped(q),RM.getObject(q))}
go(2412,3079,0);bag.add(new Item(4047));processBtn.invoke(proc.INSTANCE,new actUse(bob,4047,slot(4047),4446,2413,3079));advance(8);print('rope',slot(4047),m.props.length,RM.getObject(0,2413,3079,4446))
use(36312,2413,3079)
bag.add(new Item(4043));bag.add(new Item(1265));go(2429,3074,1);use(4406,2430,3072);print('left',bob.getLocation(),bag.getAmount(4043),bag.getAmount(1265));use(4484,2439,3086)
advance(90);report();advance(160);report();command('stop');advance(5);clean()

