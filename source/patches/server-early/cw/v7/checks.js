var actItem=J('core.net.packet.in.Packet$ItemAction'),actUse=J('core.net.packet.in.Packet$UseWithScenery')
function slot(id){for(var i=0;i<28;i++)if(bag.get(i)&&bag.get(i).getId()===id)return i;return -1}
function itemOn(id,o,x,y){bag.add(new Item(id));processBtn.invoke(proc.INSTANCE,new actUse(bob,id,slot(id),o,x,y));advance(7)}
function obj(x,y){var o=RM.getObject(new L(x,y,0));return o?o.getId():-1}
function inspect(){command('inspect');return bob.getAttribute('testmatch')}
command('crowd');command('crowd');advance(3);command('crowd');command('stop');advance(3);home()
command('castlewars 12');advance(5);var m=inspect()
go(2400,3104,0);bag.add(new Item(4053));processBtn.invoke(proc.INSTANCE,new actItem(bob,0,4053,slot(4053),149,0));advance(3)
var q=m.props[0].obj.getLocation();assert(RM.isClipped(q),'clipping');itemOn(4045,4421,q.getX(),q.getY());print('explosion',m.props.length,RM.isClipped(q))
go(2412,3079,0);var before=RM.getClippingFlag(new L(2413,3079,0));itemOn(4047,4446,2413,3079);print('wall flags',before,RM.getClippingFlag(new L(2413,3079,0)));use(36312,2413,3079);assert(bob.getLocation().getX()===2414,'climb')
go(2387,3129,0);itemOn(4047,4447,2386,3129);use(36312,2386,3129);print('red climb',bob.getLocation())
go(2429,3074,1);use(4406,2430,3072);assert(bob.getLocation().getX()===2442,'exit');assert(G.rule,'no game')
portal(4388,3082);press(0);advance(4);print('joined red',bob.getLocation(),m.t,m.team)
assert(m.team===1&&m.p===bob,'join')
go(2370,3133,1);bag.add(new Item(4053));use(4407,2368,3134);assert(!m.p&&slot(4053)<0,'red exit');print('left red',bob.getLocation())
command('stop');advance(5);clean();home();print('RESTORE',obj(2413,3079),obj(2386,3129),RM.getClippingFlag(new L(2413,3079,0)),before)
command('castlewars 6');advance(5);bag.add(new Item(4053));bob.setActive(false);advance(5);print('logout',slot(4053));assert(slot(4053)<0,'logout');print('PASS')
