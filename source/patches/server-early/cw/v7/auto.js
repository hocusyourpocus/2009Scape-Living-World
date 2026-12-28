var functionItem=J('core.net.packet.in.Packet$ItemAction'),actUse=J('core.net.packet.in.Packet$UseWithScenery')
function slot(id){for(var i=0;i<28;i++)if(bag.get(i)&&bag.get(i).getId()===id)return i;return -1}
function itemOn(id,o,x,y){bag.add(new Item(id));processBtn.invoke(proc.INSTANCE,new actUse(bob,id,slot(id),o,x,y));advance(7)}
function inspect(){command('inspect');return bob.getAttribute('testmatch')}
function gearCheck(){
 var m=inspect()
 for(var j=0;j<m.units.length;j++){
  var u=m.units[j],b=u.b,eq=b.getEquipment()
  print('gear',j,eq.get(4).getName(),eq.get(3).getName(),b.getProperties().getAutocastSpell())
 }
}
command('castlewars 12');advance(5);gearCheck();var m=inspect()
bob.setAttribute('godMode',java.lang.Boolean.TRUE);bob.getProperties().setRetaliating(false)
var ancient=m.units[11].b
go(2400,3104,0);ancient.teleport(new L(2404,3104,0));advance(20);print('ancient casts',ancient.getInventory().getAmount(560),ancient.getProperties().getAutocastSpell())
command('stop');advance(5);clean();home()
command('auto');advance(5);var m=inspect()
for(var k=0;k<65&&G.rule;k++){advance(15);if(k%6===0)print('auto',m.t,m.fired[0],m.fired[1],m.trips[0],m.trips[1],m.scores[0],m.scores[1])}
print('final',m.t,m.fired[0],m.fired[1],m.trips[0],m.trips[1],m.scores[0],m.scores[1]);command('stop');advance(4);home();clean()

