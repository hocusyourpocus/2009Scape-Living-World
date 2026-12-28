function getGame(){command('inspect');return bob.getAttribute('testmatch')}
function check(m,side,blue,red){
 var counts=[0,0],spots={},roles=[0,0,0]
 assert((side<0?!m.p:m.p===bob&&m.team===side),'player')
 function unique(l){assert(l.getZ()===1&&!RM.isClipped(l)&&!spots[String(l)],'bad spawn '+l);spots[String(l)]=1}
 if(m.p)unique(m.hero.spawn)
 for(var i=0;i<m.units.length;i++){
  var u=m.units[i];counts[u.side]++;roles[u.role]++
  assert(u.b.isActive()&&AI.get(u.b.getUid())===u.b,'inactive')
  unique(u.spawn)
 }
 print('CHECK',side,counts,roles,m.map.size(),m.t)
 assert(counts[0]===blue&&counts[1]===red&&m.map.size()===blue+red+(m.p?1:0)&&m.bots.length===blue+red,'count')
}
command('castlewars 52');assert(!G.rule,'limit')
command('castlewars 50');advance(3);var m=getGame();check(m,0,24,25);bob.setAttribute('godMode',java.lang.Boolean.TRUE)
advance(98);command('status');command('leave');advance(4);check(m,-1,25,25)
portal(4388,3082);press(0);advance(4);check(m,1,25,24);command('leave');advance(3);check(m,-1,25,25)
portal(4387,3096);press(0);advance(4);check(m,0,24,25);command('leave');advance(3);check(m,-1,25,25)
var t0=Date.now(),start=m.t
for(var zz=0;zz<900&&G.rule;zz++)advance(1)
print('FULL GAME',m.t,m.scores[0],m.scores[1],m.kos,m.fired[0],m.fired[1],'ms/tick',(Date.now()-t0)/(m.t-start))
assert(!G.rule,'no finish');home();clean()
command('auto');advance(3);check(getGame(),-1,25,25)
portal(4388,3082);press(1);press(1);press(3);press(2);press(4);press(4);press(2);advance(4);check(getGame(),1,25,24)
command('stop');advance(5);home();clean();print('PASS')
