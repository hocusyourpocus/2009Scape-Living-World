(function(){
 var J=Java.type,cmd='core.game.system.command.', mapping=J(cmd+'CommandMapping').INSTANCE;
 var current=null, L=J('core.game.world.map.Location'), GW=J('core.game.world.GameWorld'), Pulse=J('core.game.system.task.Pulse');
 var Item=J('core.game.node.item.Item'), Anim=J('core.game.world.update.flag.context.Animation');
var PF=J('core.game.world.map.path.Pathfinder'),RM=J('core.game.world.map.RegionManager')
function loadMap(){var R=J('core.game.world.map.Region');R.load(RM.forId(9520));R.load(RM.forId(9620))}
var links=[["0B",[2426,3087],"0A",[2426,3090],"main gate","main"],["0C",[2373,3120,0],"0A",[2373,3117,0],"main gate","main"],["0B",[2416,3073],"0A",[2413,3073],"side door","side"],["0C",[2383,3134,0],"0A",[2386,3134,0],"side door","side"],["1A",[2426,3079,1],"1C",[2426,3082,1],"outer barrier","room"],["1B",[2373,3128,1],"1D",[2373,3125,1],"outer barrier","room"],["1A",[2424,3076,1],"1C",[2421,3076,1],"inner barrier","room"],["1B",[2375,3131,1],"1D",[2378,3131,1],"inner barrier","room"],["1A",[2429,3075,1],"2A",[2429,3075,2],"keep ladder","room"],["1B",[2370,3132,1],"2B",[2370,3132,2],"keep ladder","room"],["0B",[2422,3073],"1C",[2421,3074,1],"courtyard ladder",""],["0C",[2377,3134,0],"1D",[2378,3133,1],"courtyard ladder",""],["0B",[2420,3078],"1C",[2421,3080,1],"courtyard steps",""],["0C",[2379,3129,0],"1D",[2378,3127,1],"courtyard steps",""],["1C",[2427,3082,1],"2A",[2430,3079,2],"upper stairs",""],["1D",[2372,3125,1],"2B",[2369,3128,2],"upper stairs",""],["2A",[2428,3075,2],"3A",[2427,3075,3],"roof stairs",""],["2B",[2371,3132,2],"3B",[2372,3132,3],"roof stairs",""],["0B",[2418,3074],"2C",[2417,3075,2],"wall stairs","wall"],["0C",[2381,3133,0],"2D",[2382,3132,2],"wall stairs","wall"],["0B",[2418,3077],"0D",[2416,3077],"wall steps","wall"],["0C",[2381,3130,0],"0E",[2383,3130,0],"wall steps","wall"],["0D",[2424,3088],"2C",[2424,3088,2],"rampart ladder","wall"],["0E",[2375,3119,0],"2D",[2375,3119,2],"rampart ladder","wall"],["0B",[2429,3082],"4B",[2429,9482],"tunnel ladder","tunnel"],["0C",[2370,3125,0],"4C",[2370,9525,0],"tunnel ladder","tunnel"],["0A",[2399,3100],"4A",[2399,9498],"trapdoor","tunnel"],["0A",[2400,3107,0],"4A",[2400,9509,0],"trapdoor","tunnel"],["4B",[2401,9493],"4A",[2401,9496],"rubble crossing","tunnel"],["4C",[2400,9514],"4A",[2400,9511],"rubble crossing","tunnel"],["4B",[2411,9503],"4A",[2408,9503],"rubble crossing","tunnel"],["4C",[2390,9501],"4A",[2393,9501],"rubble crossing","tunnel"],["0A",[2418,3126],"0A",[2420,3122],"east stones","stones"],["0A",[2377,3089],"0A",[2378,3083],"west stones","stones"]]
function pt(a){return new L(a[0],a[1],a[2]||0)}
function dist(a,b){return a.getZ()!=b.getZ()?9999:Math.max(Math.abs(a.getX()-b.getX()),Math.abs(a.getY()-b.getY()))}
function base(i){return i?new L(2371,3132,3):new L(2428,3075,3)}
function standard(i){return i?new L(2370,3133,3):new L(2429,3074,3)}
function arena(l){var y=l.getY();return l.getX()>=2368&&l.getX()<=2431&&((y>=3072&&y<=3135&&l.getZ()<=3)||(y>=9481&&y<=9529&&l.getZ()===0))}
var edges=[],anchors={},cache={},routes={}
function addEdge(a,p,b,q,i){
 var e={a:a,b:b,p:pt(p),q:pt(q),id:i,name:links[i][4],kind:links[i][5]}
 edges.push(e);if(!anchors[a])anchors[a]=e.p
}
links.forEach(function(t,i){addEdge(t[0],t[1],t[2],t[3],i);addEdge(t[2],t[3],t[0],t[1],i)})
anchors["0A"]=pt([2400,3104]);anchors["4A"]=pt([2400,9504]);function accessible(a,b){
 if(a.equals(b))return true
 if(a.getZ()!=b.getZ()||dist(a,b)>63)return false
 var path=PF.find(a,b),q=path.getPoints().peekLast()
 return !!q&&q.getX()===b.getX()&&q.getY()===b.getY()
}
function sector(l){
 if(!arena(l))return ''
 var x=l.getX(),y=l.getY(),z=l.getZ(),f=y>9000?4:z,i=f*10000+(x-2368)*100+y%100
 if(cache[i])return cache[i]
 if(f===0&&((x>=2386&&x<=2412)||(y>=3091&&y<=3116)))return '0A'
 var opts=f===0?(x>=2413?['0B','0D','0A']:['0C','0E','0A']):f===1?(x>2400?['1A','1C']:['1B','1D']):f===2?(x>2400?['2A','2C']:['2B','2D']):f===3?(x>2400?['3A']:['3B']):['4A','4B','4C']
 for(var j=0;j<opts.length;j++)if(accessible(anchors[opts[j]],l))return cache[i]=opts[j]
 return ''
}
function room(s){return s==='1A'||s==='1B'}
function route(from,to,style,team){
 if(!from||!to||from===to)return null
 var code=from+to+style+team
 if(routes[code])return routes[code]
 var cost={},first={},seen={};cost[from]=0
 for(var j=0;j<25;j++){
  var a='',low=9999
  for(var k in cost)if(!seen[k]&&cost[k]<low){a=k;low=cost[k]}
  if(!a)break
  if(a===to)return routes[code]=first[a]
  seen[a]=1
  edges.forEach(function(e){
   if(e.a!==a||seen[e.b]||a===e.b)return
   if(room(e.b)&&e.b!==(team?'1B':'1A'))return
   var w=10
   if(e.kind==='room'&&e.name==='keep ladder')w+=35
   if(e.kind==='tunnel'&&style!=='tunnel')w+=25
   if((e.kind==='main'||e.kind==='side')&&style==='tunnel')w+=50
   if(e.kind==='tunnel'&&e.name==='trapdoor'&&style==='tunnel')w+=30
   if(e.kind==='side'&&style!=='side')w+=4
   if(e.kind==='main'&&style==='side')w+=5
   if(style==='side'&&(e.name==='outer barrier'||e.name==='courtyard ladder'))w+=4
   if(cost[e.b]===undefined||low+w<cost[e.b]){cost[e.b]=low+w;first[e.b]=first[a]||e}
  })
 }
 return null
}
function walk(b,d){
 if(dist(b.getLocation(),d)===0)return true
 var path=PF.find(b.getLocation(),d),q=path.getPoints().peekLast()
 if(!q||q.getX()!==d.getX()||q.getY()!==d.getY())return false
 path.walk(b);return true
}
function cross(m,u,e){
 var b=u.b,l=b.getLocation()
 if(dist(l,e.p)>1||sector(l)!==e.a||u.down||b.getLocks().isMovementLocked())return false
 if(e.kind==="side"&&!unlock(m,u,e))return false
 if(room(e.b)&&(e.b!==(u.side?'1B':'1A')||(u.hero&&m.flag)))return false
 stopFight(b);b.teleport(e.q);u.transit=m.t+2;u.plan=null
 if(u.hero)say(b,e.name+' crossed. '+(m.flag?'Return to your roof.':'Head for the enemy roof.'))
 return true
}
function leg(l,to,style,side){
 var a=sector(l),b=sector(to),stones=style==='stones',e=route(a,b,stones?'side':style,side)
 if(!a||!b||(!e&&a!==b))return null
 var d=e?e.p:to
 if(a==='0A'&&stones&&e&&e.kind==='side'){
   var north=e.b==='0C',name=north?'west stones':'east stones'
   if(north?l.getY()<=3083:l.getY()>=3126){
     var step=edges.filter(function(k){return k.name===name&&(north?k.p.getY()<k.q.getY():k.p.getY()>k.q.getY())})[0]
     if(step&&accessible(l,step.p))return {d:step.p,e:step}
   }
   if(accessible(l,d))return {d:d,e:e}
 }
 if(a==='0A'&&(dist(l,d)>35||!accessible(l,d))){
   var mid=pt([2400,3104])
   if(dist(l,mid)>3)return {d:mid,e:null,mid:true}
 }
 return {d:d,e:e}
}
function navigate(m,u,to,style){
 var b=u.b,l=b.getLocation()
 if(u.transit>m.t||u.down||b.getLocks().isMovementLocked())return
 if(!u.plan||!u.goal||!u.goal.equals(to)||u.plan.area!==sector(l)){
  u.plan=leg(l,to,style,u.side);u.goal=to
  if(!u.plan)return
  u.plan.area=sector(l);u.plan.fresh=true
 }
 var p=u.plan
 if(dist(l,p.d)<=1){
  if(p.e)cross(m,u,p.e)
  else u.plan=null
  return
 }
 if(p.fresh||!b.getWalkingQueue().hasPath()){
  if(!walk(b,p.d))u.plan=null
  p.fresh=false
 }
}




function fullSetup(side){
 var rows=[[9,8,8],[9,8,8]]
 rows[side][0]--
 return {team:side,rows:rows}
}
function bench(m,side){
 var teammates=m.units.filter(function(a){return a.side===side})
 m.reserve=null
 if(teammates.length<(m.sideLimit||25)){
  if(teammates.length===24)m.reserve={side:side,id:24,role:0}
  return 24
 }
 // Keep the flag carrier and catapult operator in the game.
 var u=teammates.filter(function(a){return !a.carrier&&a.id!==3}).sort(function(a,b){return b.id-a.id})[0]
 if(!u)return -1
 var b=u.b
 m.reserve={side:side,id:u.id,role:u.role}
 m.units.forEach(function(a){if(a.b.getProperties().getCombatPulse().getVictim()===b)stopFight(a.b)})
 release(u,m)
 m.map.remove(b)
 m.units.splice(m.units.indexOf(u),1)
 m.bots.splice(m.bots.indexOf(b),1)
 if(m.AI.get(b.getUid())===b)m.AI.deregister(b.getUid())
 return u.id
}
function refill(m){
 var saved=m.reserve
 if(!saved)return
 m.reserve=null
 make(m,saved.side,saved.id,saved.role)
 var u=m.units[m.units.length-1]
 m.map.put(u.b,u)
}
function sizes(m){
 var a=[0,0];party(m).forEach(function(u){a[u.side]++})
 return 'Blue '+a[0]+' vs Red '+a[1]
}

function spawn(team,i){
 var x=2425+i%5,y=3075+Math.floor(i/5)
 return team?new L(4799-x,6207-y,1):new L(x,y,1)
}
function color(i){return i?"red":"blue"}
function carrying(p){var w=p.getEquipment().get(3);return w&&(w.getId()===4039||w.getId()===4037)}
function refresh(p){p.getEquipment().refresh();p.getInventory().refresh();p.getInterfaceManager().getTabs()[0].updateInterface();p.getAppearance().sync()}
function resetBanner(m){
 var p=m.p,eq=p.getEquipment(),bag=p.getInventory()
 if(!m.flag)return
 m.flag=false;m.hero.plan=null
 if(carrying(p))eq.replace(null,3)
 if(bag.contains(m.banner,1))bag.remove(new Item(m.banner))
 var gear=m.gear||[]
 if(!eq.get(3)&&!eq.get(5))gear.forEach(function(g){
   if(bag.get(g.i)===g.item){bag.replace(null,g.i);eq.replace(g.item,g.slot)}
 })
 m.gear=[];refresh(p)
}
function capture(m,id){
 var p=m.p,eq=p.getEquipment(),bag=p.getInventory(),red=id===4903
 if(dist(p.getLocation(),standard(red?1:0))>1)return
 if((red?1:0)===m.team){
   if(!m.flag||!carrying(p)){say(p,'Capture the enemy standard first.');return}
   resetBanner(m);score(m,m.team)
   say(p,'Your equipment has been returned.')
   return
 }
 if(holder(m,m.team)){say(p,'You already have the banner. Capture at your own standard.');return}
 var gear=[],i=0
 ;[3,5].forEach(function(slot){
   var item=eq.get(slot)
   if(item){while(i<28&&bag.get(i))i++;gear.push({i:i++,slot:slot,item:item})}
 })
 if(i>28){say(p,'Make room for your equipped weapon and shield first.');return}
 stopFight(p);m.hero.plan=null;m.gear=gear;m.flag=true
 gear.forEach(function(g){bag.replace(g.item,g.i);g.item=bag.get(g.i);eq.replace(null,g.slot)})
 eq.replace(new Item(m.banner),3);refresh(p)
 say(p,'Banner taken! Click Capture on your own rooftop standard.')
}
var SB=J('core.game.node.scenery.SceneryBuilder'),Obj=J('core.game.node.scenery.Scenery'),Comp=J('core.game.component.Component')
var supplies=[4043,4045,4047,4049,4051,4053,1265,1925,1929],pause=false,visitors=[],restart=0,players=J('core.game.world.repository.Repository')
function snapshot(p){
 var a={}
 supplies.forEach(function(id){a[id]=p.getInventory().getAmount(id)+p.getEquipment().getAmount(id)})
 return a
}
function strip(m){
 var p=m.p,bag=p.getInventory(),eq=p.getEquipment()
 supplies.forEach(function(id){
  var n=bag.getAmount(id)+eq.getAmount(id)-m.original[id]
  for(var i=27;i>=0&&n>0;i--){var item=bag.get(i);if(item&&item.getId()===id){bag.replace(null,i);n--}}
  if(n>0&&id===1265&&eq.get(3)&&eq.get(3).getId()===id)eq.replace(null,3)
 })
 bag.refresh();eq.refresh()
}
function clock(m){
 var n=Math.max(0,Math.ceil((1000-m.t)*0.6))
 return Math.floor(n/60)+':'+('0'+n%60).slice(-2)
}
function line(m){return 'Blue '+m.scores[0]+' - '+m.scores[1]+' Red | '+clock(m)+' left'}
function show(p){
 var m=current
 if(!m){say(p,'No match in progress.');return}
 options(p,line(m),['Refresh','Close'],function(i){if(i===0)show(p)})
}
function hud(m){
 var p=m.p,im=p.getInterfaceManager(),id=m.team?59:58
 if(!im.getOverlay()||im.getOverlay().getId()!==id){
   im.openOverlay(new Comp(id))
   for(var i=2;i<19;i++)p.getPacketDispatch().sendInterfaceConfig(id,i,true)
   m.last=''
 }
 var text=line(m)
 if(text===m.last)return
 m.last=text
 var pd=p.getPacketDispatch()
 pd.sendString('<col=ff7777>Red '+m.scores[1]+'</col>   '+clock(m),id,0)
 pd.sendString('<col=73bfff>Blue '+m.scores[0]+'</col>',id,1)
}
function party(m){return m.p?m.units.concat([m.hero]):m.units}
function clearProp(m,k){
 var a=m.props[k];if(!a)return
 SB.remove(a.obj)
 if(a.wall){a.wall.setActive(true);J('core.game.world.map.build.LandscapeParser').addScenery(a.wall)}
 m.props.splice(k,1);cache={}
}
function placed(m,l){return m.props.some(function(a){return a.obj.getLocation().equals(l)})}
function place(m,id,l,type,rot){
 var wall=id===36312?RM.getObject(l):null,ob=new Obj(id,l,type,rot)
 if(!SB.add(ob))return false
 ob.setActive(true);m.props.push({wall:wall,obj:ob,at:m.t,expires:id===4421?m.t+100:1001});cache={}
 return true
}
function barricade(p,item){
 var m=current
 if(!m||m.p!==p||m.hero.down||!p.getInventory().contains(4053,1))return false
 var l=p.getLocation(),key=sector(l),spot=null
 if(['0A','0B','0C','4A','4B','4C'].indexOf(key)<0){say(p,'Place a barricade on the field, in the courtyard or in a tunnel.');return true}
 if(m.props.filter(function(a){return a.obj.getId()===4421}).length>=10){say(p,'You already have ten barricades.');return true}
 ;[[0,1],[1,0],[0,-1],[-1,0]].some(function(d){
  var q=l.transform(d[0],d[1],0)
  if(!arena(q)||RM.getObject(q)||RM.isClipped(q)||sector(q)!==key||placed(m,q)||edges.some(function(e){return dist(q,e.p)<=1})||party(m).some(function(u){return u.b.getLocation().equals(q)}))return false
  spot=q;return true
 })
 if(!spot||!place(m,4421,spot,10,0)){say(p,'No clear space beside you.');return true}
 if(!p.getInventory().remove(new Item(4053))){clearProp(m,m.props.length-1);return true}
 m.units.forEach(function(u){u.plan=null;u.b.getWalkingQueue().reset()})
 say(p,'Barricade placed for one minute. Use an explosive potion to clear it.')
 return true
}
// Castle Wars local controls. Bind only the options active during this match.
function cwMember10(p){
 var m=current
 return m&&m.p===p&&!m.hero.down&&arena(p.getLocation())&&!(m.hero.transit>m.t)&&!p.getLocks().isMovementLocked()?m:null
}
function cwHeal10(p){
 var m=cwMember10(p)
 if(!m)return false
 var s=p.getSkills(),run=p.getSettings()
 if(s.getLifepoints()>=s.getMaximumLifepoints()&&run.getRunEnergy()>=100){say(p,'You are already rested.');return true}
 if(m.nextHeal>m.t||!p.getInventory().remove(new Item(4049)))return true
 m.nextHeal=m.t+3;s.heal(Math.max(1,Math.floor(s.getMaximumLifepoints()/10)));run.updateRunEnergy(-30)
 p.animate(new Anim(829));say(p,'You apply the bandage.');return true
}
function cwRestore10(m,end){
 if(!m.rock10)return
 for(var i=m.rock10.length-1;i>=0;i--){
 var r=m.rock10[i],l=r.o.getLocation()
 if(!end&&r.until>m.t)continue
 if(!end&&m.units.concat(m.p?[m.hero]:[]).some(function(u){var d=u.b.getLocation();return d.getZ()===0&&d.getX()>=l.getX()&&d.getX()<l.getX()+2&&d.getY()>=l.getY()&&d.getY()<l.getY()+2})){r.until=m.t+4;continue}
 if(!RM.getObject(l)){r.o.setActive(true);SB.add(r.o)}
 m.rock10.splice(i,1);cache={}
 }
}
function cwExtra10(p,o,op){
 var m=cwMember10(p),id=o.getId(),l=o.getLocation()
 if(!m)return false
 if(!arena(l)||dist(l,p.getLocation())>3){say(p,'Move closer first.');return true}
 var side=id===4423||id===4424||id===4471?0:1
 if(id===4471||id===4472){
 if(m.team!==side||m.flag){say(p,'Only defenders without a flag can enter this spawn room.');return true}
 stopFight(p);m.hero.plan=null;m.hero.transit=m.t+2;p.teleport(side?new L(2370,3132,1):new L(2429,3075,1));return true
 }
 if(id===4437||id===4438||id===4448){
 if(!m.rock10)m.rock10=[]
 if(![1265,1267,1269,1271,1273,1275,15259].some(function(k){return p.getInventory().contains(k,1)||p.getEquipment().contains(k,1)})){
 say(p,'Bring a pickaxe from the supply table.');return true}
 if(m.nextDig>m.t)return true
 m.nextDig=m.t+3
 if(id===4437||id===4438){
 var rock=RM.getObject(l)
 if(!rock||rock.getId()!==id||!SB.remove(rock)){say(p,'These rocks have already been cleared.');return true}
 m.rock10.push({o:rock,until:m.t+150});cache={};p.animate(new Anim(625));say(p,'You clear the tunnel.');return true
 }
 var hit=false
 m.rock10.forEach(function(r){if(dist(r.o.getLocation(),l)<=2){hit=true;r.until=m.t}})
 if(hit){p.animate(new Anim(625));cwRestore10(m,false);say(p,'The passage will collapse when clear.')}
 else say(p,'The nearby tunnel is already blocked.')
 return true
 }
 if(!m.breach10){m.breach10=[0,0];m.gateHP10=[100,100]}
 var open=m.breach10[side]>m.t
 if(op==='attack'&&!open){
 if(m.team===side){say(p,'This is your own gate. Choose Open.');return true}
 if(m.nextGate>m.t)return true
 m.nextGate=m.t+4;p.animate(new Anim(422))
 m.gateHP10[side]=Math.max(0,m.gateHP10[side]-10-Math.floor(p.getSkills().getLevel(2)/8))
 if(m.gateHP10[side]>0){say(p,'Gate strength: '+m.gateHP10[side]+'%.');return true}
 m.breach10[side]=m.t+100;m.gateHP10[side]=100;open=true
 say(p,'Gate breached for one minute. Choose Open to cross.');return true
 }
 if(op==='open'&&m.team===side&&(open||m.gateHP10[side]<100)&&p.getInventory().contains(4051,1)){
 m.gateHP10[side]=100;m.breach10[side]=0;p.animate(new Anim(898));say(p,'You restore the gate with the toolkit.')
 }
 if(!open&&m.team!==side){say(p,'Attack the enemy gate before crossing.');return true}
 var y=p.getLocation().getY(),inside=side?y>3119:y<3088
 var goal=side?new L(2373,inside?3117:3120,0):new L(2426,inside?3090:3087,0)
 stopFight(p);m.hero.plan=null;m.hero.transit=m.t+2;p.teleport(goal);return true
}
function spareCW10(p,o,op){
 var m=cwMember10(p),l=o.getLocation(),id=o.getId(),side=l.getX()<2400?1:0
 if(!m||!arena(l)||dist(l,p.getLocation())>3)return false
 if(op==='take-from'){
 // Older caches expose one table per supply. Match the active
 // supply set without ever accepting an item ID from client input.
 var rows=[[4043,'Rock'],[4045,'Explosive potion'],[4047,'Rope'],[4053,'Barricade'],[4049,'Bandages'],[4051,'Toolkit'],[1265,'Bronze pickaxe']]
 function choices(at){
 var group=rows.slice(at,at+4),text=group.map(function(x){return x[1]})
 text.push(at?'Back':'More')
 options(p,'Take a supply',text,function(i){
 if(cwMember10(p)!==m||dist(l,p.getLocation())>3)return
 if(i===group.length){choices(at?0:4);return}
 if(!p.getInventory().add(new Item(group[i][0])))say(p,'Free an inventory slot first.')
 })
 }
 choices(0);return true
 }
 if(side!==m.team){say(p,'Only defenders can secure this entrance.');return true}
 if(op==='repair'&&!p.getInventory().contains(4051,1)){say(p,'Take a toolkit from the courtyard table.');return true}
 var target=op==='lock'?(id===4466?4465:4467):id-8
 var old=RM.getObject(l)
 if(!old||old.getId()!==id)return true
 if(SB.replace(old,new Obj(target,l,old.getType(),old.getRotation()))){
 cache={}
 if(op==='repair'){if(m.breach10){m.breach10[side]=0;m.gateHP10[side]=100}p.animate(new Anim(898))}
 say(p,op==='repair'?'You repair the door.':'You lock the side door.')
 }
 return true
}
function hookCW10(I,t,reg,callback){
 bindMiniCW12(I,t,reg,callback)

 function offer(id,kind,opt,handler){
 var key=id+':'+kind+':'+opt,old=reg.get(key)
 reg.put(key,callback(function(p,o){
 if(!current||current.p!==p){if(old)return old.invoke(p,o);return false}
 return handler(p,o,opt)
 }))
 }
 ;[4423,4424,4427,4428].forEach(function(id){offer(id,t,'attack',cwExtra10);offer(id,t,'open',cwExtra10)})
 ;[4471,4472].forEach(function(id){offer(id,t,'go-down',cwExtra10)})
 offer(4437,t,'mine',cwExtra10);offer(4448,t,'collapse',cwExtra10)
 offer(4049,0,'heal',cwHeal10)
 offer(4438,t,'mine',cwExtra10)
 ;[4466,4468].forEach(function(id){offer(id,t,'lock',spareCW10)})
 ;[4431,4432,4433,4434].forEach(function(id){offer(id,t,'repair',spareCW10)})
 for(var j=4458;j<=4464;j++)offer(j,t,'take-from',spareCW10)
}

// Local Castle Wars ladders and stairs use the same waypoints as the teams.
// A stock game or unrelated use retains the server's climb handler.
function bindMiniCW12(I,t,reg,callback){
 var map={},climb=J('core.game.global.action.ClimbActionHandler')
 var paths=[[6280,2429,3074,1,2429,3075,1,2429,3075,2,"climb-up"],[6281,2370,3133,1,2370,3132,1,2370,3132,2,"climb-up"],[36347,2421,3073,0,2422,3073,0,2421,3074,1,"climb-up"],[36349,2421,3073,1,2421,3074,1,2422,3073,0,"climb-down"],[36363,2378,3134,0,2377,3134,0,2378,3133,1,"climb-up"],[36365,2378,3134,1,2378,3133,1,2377,3134,0,"climb-down"],[36480,2428,3081,1,2427,3082,1,2430,3079,2,"climb-up"],[4415,2430,3081,2,2430,3079,2,2427,3082,1,"climb-down"],[36521,2371,3126,1,2372,3125,1,2369,3128,2,"climb-up"],[4415,2369,3126,2,2369,3128,2,2372,3125,1,"climb-down"],[36495,2419,3078,0,2420,3078,0,2421,3080,1,"climb-up"],[4415,2419,3080,1,2421,3080,1,2420,3078,0,"climb-down"],[36532,2380,3129,0,2379,3129,0,2378,3127,1,"climb-up"],[4415,2380,3127,1,2378,3127,1,2379,3129,0,"climb-down"],[36484,2425,3076,2,2428,3075,2,2427,3075,3,"climb-up"],[4415,2425,3074,3,2427,3075,3,2428,3075,2,"climb-down"],[36523,2374,3131,2,2371,3132,2,2372,3132,3,"climb-up"],[4415,2374,3133,3,2372,3132,3,2371,3132,2,"climb-down"],[36481,2417,3077,0,2418,3077,0,2416,3077,0,"climb-up"],[4415,2417,3075,0,2416,3077,0,2418,3077,0,"climb-down"],[36540,2382,3130,0,2381,3130,0,2383,3130,0,"climb-up"],[4415,2382,3132,0,2383,3130,0,2381,3130,0,"climb-down"],[36691,2399,3099,0,2399,3100,0,2399,9498,0,"climb-down"],[36644,2399,9499,0,2399,9498,0,2399,3100,0,"climb-up"],[36691,2400,3108,0,2400,3107,0,2400,9509,0,"climb-down"],[36644,2400,9508,0,2400,9509,0,2400,3107,0,"climb-up"],[36693,2430,3082,0,2429,3082,0,2429,9482,0,"climb-down"],[36645,2430,9482,0,2429,9482,0,2429,3082,0,"climb-up"],[36694,2369,3125,0,2370,3125,0,2370,9525,0,"climb-down"],[36646,2369,9525,0,2370,9525,0,2370,3125,0,"climb-up"]]
 function key(id,l){return id+'_'+l.getX()+'_'+l.getY()+'_'+l.getZ()}
 function specific(p,o){
 if(!current||current.p!==p)return null
 return map[key(o.getId(),o.getLocation())]
 }
 function register(id,op){
 var name=id+':'+t+':'+op
 if(reg.containsKey(name))return
 var use=callback(function(p,o){
 var route=specific(p,o)
 if(!route)return climb.climbLadder(p,o,op)
 var m=current,u=m.hero
 if(!u||u.down||u.transit>m.t||p.getLocks().isMovementLocked()||p.isTeleporting())return true
 if(!arena(p.getLocation())||dist(p.getLocation(),route.from)>1){say(p,'Approach the foot of these steps.');return true}
 if((id===6280||id===6281)&&m.team!==(id===6280?0:1)){say(p,'Use the outside stairs to reach the opposing tower.');return true}
 var l=route.to
 if(!arena(l)||(RM.getClippingFlag(l)&0x200100)!==0){say(p,'The far end is blocked.');return true}
 stopFight(p);u.plan=null;u.transit=m.t+2;p.getWalkingQueue().reset()
 p.teleport(l);return true
 })
 reg.put(name,use)
 if(!I.getOverride(t,id,op)&&!I.getOverride(t,id)){
 var Dest=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
 var route=specific(p,o)
 if(!route)return climb.getDestination(o)
 return route.from
 }})
 I.addDestOverrides(t,Java.to([id],'int[]'),Java.to([op],'java.lang.String[]'),new Dest())
 }
 }
 paths.forEach(function(a){
 map[key(a[0],new L(a[1],a[2],a[3]))]={from:new L(a[4],a[5],a[6]),to:new L(a[7],a[8],a[9])}
 register(a[0],a[10])
 })
}


function hooks(I,t,reg){
 var H=J('kotlin.jvm.functions.Function2'),K=J('kotlin.jvm.functions.Function3')
 function callback(fn){return new (Java.extend(H,{invoke:function(p,o){try{return fn(p,o)}catch(e){log(e);return true}}}))()}
 hookCW10(I,t,reg,callback)
 function add(id,option,fn){
   var key=id+':'+t+':'+option,old=reg.get(key)
   reg.put(key,callback(function(p,o){if(old&&(!current||current.p!==p))return old.invoke(p,o);return fn(p,o)}))
 }
 add(4484,'view',function(p){show(p);return true})
 ;[4406,4407].forEach(function(id){add(id,'leave',function(p,o){
   if(current&&current.p===p){if(p.getLocation().getZ()!==1||dist(p.getLocation(),o.getLocation())>3)return true;depart(current,'You left Castle Wars.',true)}
   else p.teleport(new L(2442,3090,0))
   return true
 })})
 var item=J('core.game.interaction.IntType').ITEM.ordinal()
 if(!I.get(4053,item,'set-up'))I.add(4053,item,Java.to(['set-up'],'java.lang.String[]'),callback(barricade))
 var field=I.class.getDeclaredField('useWithListeners');field.setAccessible(true)
 var map=field.get(null)
 function use(id,ob,fn){
  var key=id+':'+ob+':'+t,old=map.get(key)
  map.put(key,new (Java.extend(K,{invoke:function(p,a,b){
   try{if(!current||current.p!==p)return old?old.invoke(p,a,b):false
    return fn(current,p,a,b)
   }catch(e){log(e);return true}
  }}))())
 }
 ;[4446,4447].forEach(function(id){use(4047,id,function(m,p,a,b){
   var l=b.getLocation()
   if(placed(m,l)){say(p,'A rope is already attached.');return true}
   if(arena(l)&&p.getInventory().contains(4047,1)&&place(m,36312,l,4,b.asScenery().getRotation())){
    p.getInventory().remove(new Item(4047));say(p,'Rope attached. Click Climb to scale the wall.')
   }
   return true
 })})
 use(4045,4421,function(m,p,a,b){
  for(var i=0;i<m.props.length;i++)if(m.props[i].obj.getId()===4421&&m.props[i].obj.getLocation().equals(b.getLocation())&&p.getInventory().remove(new Item(4045))){clearProp(m,i);say(p,'Barricade cleared.');break}
  return true
 })
}
function pick(list){return list[Math.floor(Math.random()*list.length)]}
function outfit(b,role,index){
 var kit=pick(role===2?[[4091,4093],[4101,4103],[4111,4113]]:role===1?[[2503,2497],[2501,2495],[10370,10372],[10386,10388],[4736,4738]]:[[1127,1079],[1113,1073],[3140,4087],[4720,4722],[4728,4730],[10551,1079]])
 equip(b,4,kit[0]);equip(b,7,kit[1]);equip(b,2,pick([1704,1725,1731,1729]))
 equip(b,9,pick([7458,7459,7460,7461,7462]));equip(b,10,role===2?4097:role===1?2577:pick([3105,4131,11732]))
 if(role===0){equip(b,3,pick([4151,4587,1305,1215,1347]));equip(b,5,pick([8850,1201,1185]))}
 if(role===1){var bow=pick([861,861,859,9185]);equip(b,3,bow);equip(b,13,bow===9185?9144:892,1500)}
 if(role===2){
   var B=J('core.game.node.entity.player.link.SpellBookManager$SpellBook'),ancient=index%2===1||index===0&&Math.random()<0.5,book=ancient?B.ANCIENT:B.MODERN
   equip(b,3,ancient?4675:1387)
   ;[554,555,556,557,560,562,565,566].forEach(function(id){b.getInventory().add(new Item(id,8000))})
   b.getSpellBookManager().setSpellBook(book)
   b.getProperties().setAutocastSpell(book.getSpell(ancient?pick([0,4,12]):pick([38,55])))
 }
}


function lobbyMenu(p,side){
 var m=current
 if(m&&m.p){show(p);return}
 if(!m){menu(p,fullSetup(side),-1);return}
 options(p,line(m),['Join '+color(side),'Configure new match','View scoreboard','Cancel'],function(i){
  if(i===0&&m===current&&!m.p)start(p,0,side,null,m)
  if(i===1)menu(p,fullSetup(side),-1)
  if(i===2)show(p)
 })
}
function service(){
 var ticks=0
 var Loop=Java.extend(Pulse,{pulse:function(){
  if(++ticks%10)return false
  try{
   var it=players.getPlayers().iterator(),near=false,online=false
   while(it.hasNext()){
    var p=it.next()
    if(!p||p.isArtificial()||!p.isActive()||!p.isAdmin())continue
    online=true
    if(dist(p.getLocation(),new L(2442,3090,0))<35)near=true
   }
   if(!pause&&online&&!current&&GW.getTicks()>=restart){
    var a=J('rs09.game.content.activity.castlewars.areas.CastleWarsGameArea').Companion
    if(!a.getSaradominPlayers().size()&&!a.getZamorakPlayers().size())create(0,50,null)
   }
   lobby(near&&!pause)
  }catch(e){log(e);pause=true}
  return false
 }})
 GW.getPulser().submit(new Loop(1))
}
function lobby(on){
 var AI=J('core.game.bots.AIPlayer')
 if(!on){
   visitors.forEach(function(v){if(AI.get(v.b.getUid())===v.b)AI.deregister(v.b.getUid())});visitors=[];return
 }
 if(!visitors.length){
  ;[[2442,3090],[2441,3086],[2441,3094]].forEach(function(x,i){
   var l=new L(x[0],x[1],0)
   if(RM.isClipped(l))return
   var b=new AI(l);visitors.push({b:b,n:i})
   equip(b,4,[1127,2503,4091][i]);equip(b,7,[1079,2497,4093][i]);b.getAppearance().sync()
  })
 }
 visitors.forEach(function(v){
  if(v.b.getWalkingQueue().hasPath())return
  var post=[[2440,3086],[2440,3096],[2440,3093],[2440,3082],[2440,3089],[2442,3090]][v.n%6],l=new L(post[0],post[1],0)
  if(dist(v.b.getLocation(),l)>1&&walk(v.b,l))return
  var board=v.n%6===0||v.n%6===2
  v.b.faceLocation(new L(board?2439:2438,post[1],0))
  if(board&&v.n%12===0){
   var boardObj=RM.getObject(new L(2439,post[1],0))
   if(boardObj&&boardObj.getId()===4484)v.b.sendChat(current?line(current):'Waiting for the next game.')
  }
  v.n++
 })
}
function notifyTeam(m,s){if(m.p)say(m.p,s)}
function release(u,m){
 if(!u||!u.ready)return
 var b=u.b,pr=b.getProperties()
 try{
  b.getImpactHandler().setDisabledTicks(10);stopFight(b);b.getImpactHandler().getPlayerImpactLog().clear()
  if(u.down)b.unlock()
 }finally{
  b.getZoneMonitor().getZones().remove(m.rz);pr.setMultiZone(u.oldMulti);pr.setSafeZone(u.oldSafe);pr.safeRespawn=u.oldLoc;u.ready=false
 }
}
function attach(m,p,side){
 var pos=bench(m,side)
 if(pos<0){say(p,"A flag carrier occupies the last spot. Try again when the flag is returned.");return}
 m.team=side;m.room=side?'1B':'1A';m.banner=side?4037:4039;m.startHP=p.getSkills().getLifepoints()
 m.p=p;m.original=snapshot(p);m.pending=true;m.last='';m.flag=false;m.gear=[]
 m.hero={b:p,side:side,hero:true,spawn:spawn(side,pos),oldOpt:p.getInteraction().get(Option._P_ATTACK.getIndex())}
 m.map.put(p,m.hero)
 p.getInteraction().set(Option._P_ATTACK)
 m.units.forEach(function(u){if(u.side!==side)u.b.getInteraction().set(Option._P_ATTACK);else u.b.getInteraction().remove(Option._P_ATTACK)})
 p.getWalkingQueue().reset();p.teleport(m.hero.spawn)
 say(p,sizes(m)+'. You play '+color(side)+'. Click Capture at the enemy standard, then at yours.')
 say(p,'Use the spawn portal to leave. ::minibots next guides you across obstacles.')
}
function depart(m,msg,lobby,award){
 var p=m.p,u=m.hero
 if(!p)return
 m.map.remove(p)
 try{
  release(u,m);resetBanner(m);strip(m)
  p.getSkills().setLifepoints(m.startHP)
  var eq=p.getEquipment(),cape=eq.get(1)
  if(cape&&(cape.getId()===4041||cape.getId()===4042))eq.remove(cape)
  if(u.oldOpt)p.getInteraction().set(u.oldOpt);else p.getInteraction().remove(Option._P_ATTACK)
  var im=p.getInterfaceManager(),ov=im.getOverlay()
  if(ov&&(ov.getId()===58||ov.getId()===59))im.closeOverlay()
  if(p.isActive()){
   if(lobby){p.getWalkingQueue().reset();p.teleport(new L(2442,3090,0))}
   say(p,msg+' '+line(m))
   if(award)reward(m,award)
  }
 }finally{
  m.p=null;m.hero={};m.pending=false;m.flag=false
  if(current===m){
   refill(m)
   for(var i=0;i<2;i++)if(!m.units.some(function(x){return x.side===i})){
    make(m,i,0,0);m.map.put(m.units[m.units.length-1].b,m.units[m.units.length-1])
   }
  }
 }
}
function close(m,msg,award){
 if(!m||current!==m)return
 cwRestore10(m,true);current=null;restart=GW.getTicks()+40
 try{depart(m,msg,true,award)}catch(e){log(e)}
 Gate.rule=null
 m.units.forEach(function(u){try{release(u,m)}catch(e){log(e)}})
 m.bots.forEach(function(b){try{if(m.AI.get(b.getUid())===b)m.AI.deregister(b.getUid())}catch(e){log(e)}})
 for(var i=m.props.length-1;i>=0;i--)try{clearProp(m,i)}catch(e){log(e)}
}
function holder(m,side){
 if(m.p&&m.team===side&&m.flag)return m.hero
 return m.units.filter(function(u){return u.side===side&&u.carrier})[0]
}
function drop(m,u){
 if(!u.carrier)return
 u.carrier=false;u.plan=null;u.goal=null
 u.b.getEquipment().replace(u.weapon,3);u.b.getEquipment().replace(u.shield,5);refresh(u.b)
}
function score(m,side){
 m.scores[side]++
 notifyTeam(m,color(side)+' captured a flag! '+line(m))
}
function runFlag(m,u){
 var b=u.b,s=u.side,goal=base(u.carrier?s:1-s)
 if(dist(u.loc,standard(u.carrier?s:1-s))<=1){
  if(u.carrier){drop(m,u);score(m,s);return}
  if(!holder(m,s)){
   stopFight(b);u.plan=null;u.carrier=true
   var eq=b.getEquipment();u.weapon=eq.get(3);u.shield=eq.get(5)
   eq.replace(null,5);equip(b,3,s?4037:4039);refresh(b)
   notifyTeam(m,color(s)+' took the enemy flag.');return
  }
 }
 if(!u.carrier&&holder(m,s))goal=holder(m,s).loc||goal
 if(dist(u.loc,goal)<=1&&u.loc.getZ()===3&&(u.carrier||!holder(m,s)))walk(b,goal)
 else navigate(m,u,goal,u.carrier?'main':['main','tunnel','side'][u.id%3])
}
function fire(m,o){
 var u=m.hero
 if(o.getId()!==(u.side?4381:4382)){say(u.b,'Use your own catapult.');return}
 launch(m,u)
}
function exposed(m,u,side){return u.side!==side&&!u.down&&!(u.safe>m.t||u.transit>m.t)&&u.b.isActive()&&sector(u.b.getLocation())==='0A'}
function launch(m,u){
 var p=u.b,s=u.side,bag=p.getInventory(),src=s?new L(2385,3118,0):new L(2414,3089,0)
 function tell(t){if(u.hero)say(p,t)}
 if(dist(p.getLocation(),src)>2){tell('Stand next to your catapult.');return}
 if(m.reload[s]>m.t){tell('The catapult is reloading.');return}
 if(!bag.contains(4043,1)){tell('Take a rock from the courtyard supply table.');return}
 var targets=party(m).filter(function(a){return exposed(m,a,s)&&dist(src,a.b.getLocation())<=40})
 if(!targets.length){tell('No targets in range.');return}
 var best=0,aim
 targets.forEach(function(a){
   var l=a.b.getLocation(),count=targets.filter(function(v){return dist(l,v.b.getLocation())<=2}).length
   if(count>best){best=count;aim=new L(l)}
 })
 if(!bag.remove(new Item(4043)))return
 m.reload[s]=m.t+10;m.shots.push({at:m.t+3,aim:aim,by:u})
 m.fired[s]++;tell('Rock launched!')
 J('core.game.node.entity.impl.Projectile').create(src,aim,304,60,8,0,90,35,0).send()
}
function land(m,shot){
 var n=0
 if(shot.by.hero&&shot.by!==m.hero)return
 party(m).forEach(function(u){
  if(exposed(m,u,shot.by.side)&&dist(shot.aim,u.b.getLocation())<=2){
    u.b.getImpactHandler().manualHit(shot.by.b,12+Math.floor(Math.random()*14),J('core.game.node.entity.combat.ImpactHandler$HitsplatType').NORMAL);n++
  }
 })
 if(shot.by.hero)notifyTeam(m,'Catapult hit '+n+' enemies.')
}
function siegeBot(m,u){
 var b=u.b,s=u.side,bag=b.getInventory(),ammo=bag.contains(4043,1)
 var dest=ammo?(s?new L(2385,3120,0):new L(2414,3087,0)):(s?new L(2375,3131,0):new L(2424,3075,0))
 if(!u.loc.equals(dest)){
  if(dist(u.loc,dest)===1&&sector(dest)===u.key)walk(b,dest)
  else navigate(m,u,dest,'main')
 }else if(!ammo){
  var table=RM.getObject(s?new L(2376,3131,0):new L(2423,3075,0))
  if(table&&table.getId()===(s?36581:36574)){
    for(var k=0;k<3;k++)bag.add(new Item(4043))
    m.trips[s]++;u.plan=null
  }
 }else if(m.reload[s]<=m.t)launch(m,u)
}
function step(m){
 if(current===m)cwRestore10(m,false)
 if(current!==m)return true
 m.t++
 var p=m.p
 if(p){
  var l=p.getLocation()
  if(!p.isActive())depart(m,'Session ended.',false)
  else if(arena(l)){m.pending=false;hud(m)}
  else if(!m.pending||m.t-m.entered>6)depart(m,'You left the field.',false)
 }
 var agents=party(m)
 agents.forEach(function(u){
   var b=u.b
   if(!u.ready&&(!u.hero||!m.pending))join(m,u)
   u.loc=b.getLocation();u.key=sector(u.loc)
   if(u.down&&m.t>=u.down){stopFight(b);b.teleport(u.spawn);u.food=1;u.down=0;u.safe=m.t+3;m.returns++}
 })
 if(m.p){
  if(m.flag&&!carrying(m.p)){resetBanner(m);say(m.p,'Banner returned to base.')}
  steer(m)
 }
 while(m.shots.length&&m.shots[0].at<=m.t)land(m,m.shots.shift())
 for(var k=m.props.length-1;k>=0;k--)if(m.props[k].expires<=m.t)clearProp(m,k)
 if(Math.max.apply(null,m.scores)<3&&m.t<1000)bots(m,agents)
 if(m.scores[0]>=3||m.scores[1]>=3||m.t>=1000){
  var diff=m.scores[m.team]-m.scores[1-m.team]
  close(m,diff===0?'Draw.':diff>0?'Victory!':'Defeat.',diff===0?1:diff>0?2:0)
  return true
 }
 return false
}
function create(team,n,rosters){
 var m={team:team,AI:J('core.game.bots.AIPlayer'),p:null,hero:{},t:0,bots:[],units:[],props:[],scores:[0,0],reload:[0,0],shots:[],fired:[0,0],trips:[0,0],flag:false,kos:0,returns:0,deaths:0,pending:false}
 loadMap();bind();current=m
 try{
  for(var s=0;s<2;s++)for(var j=0;j<(rosters?rosters[s].length:n/2);j++)make(m,s,j,rosters?rosters[s][j]:j%3)
  setup(m)
  var Tick=Java.extend(Pulse,{pulse:function(){try{return step(m)}catch(e){log(e);close(m,'Match interrupted.');return true}}})
  GW.getPulser().submit(new Tick(1))
  return m
 }catch(e){close(m,'Could not start.');throw e}
}


function pass(m,o){
 var b=m.p,l=b.getLocation(),a=sector(l),obj=o.getLocation()
 if(o.getId()!==(m.team?4470:4469)||m.flag){say(b,'You cannot enter this spawn room.');return}
 var name=obj.getX()===(m.team?2373:2426)?'outer barrier':'inner barrier'
 var e=edges.filter(function(k){return k.a===a&&k.name===name&&(k.a===m.room||k.b===m.room)})[0]
 if(!e||dist(l,obj)>2){say(b,'Move beside your barrier.');return}
 stopFight(b);m.hero.plan=null
 b.teleport(e.q);m.hero.transit=m.t+2
}
function scenery(p,o){
 try{
  var m=current
  if(!m||m.p!==p){say(p,'These controls are for a local Castle Wars match.');return true}
  if(m.hero.down||m.hero.transit>m.t||m.hero.safe>m.t||p.getLocks().isMovementLocked()||Math.max.apply(null,m.scores)>=3)return true
  var id=o.getId()
  if(id===4465||id===4467)door(m,o);else if(id===4469||id===4470)pass(m,o)
  else if(id===4902||id===4903)capture(m,id)
  else fire(m,o)
 }catch(e){log(e);if(current&&current.p===p)close(current,'Interaction interrupted.')}
 return true
}
function bind(){
 var I=J('core.game.interaction.InteractionListeners'),t=J('core.game.interaction.IntType').SCENERY.ordinal()
 var H=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:scenery})
 ;[[4465,'unlock'],[4467,'unlock'],[4469,'pass'],[4470,'pass'],[4902,'capture'],[4903,'capture'],[4381,'operate'],[4382,'operate']].forEach(function(a){
   if(!I.get(a[0],t,a[1]))I.add(a[0],t,Java.to([a[1]],'java.lang.String[]'),new H())
 })
}



function pickChance(level){return 5+Math.floor(40*(Math.min(99,Math.max(1,level))-1)/98)}
function unlock(m,u,e){
 var side=e.a==='0A'?(e.b==='0B'?0:1):u.side
 if(side===u.side)return true
 if(u.retry>m.t){if(u.hero){u.plan=null;say(m.p,'Wait a moment before trying again.')}return false}
 var chance=pickChance(u.b.getSkills().getLevel(17)),ok=Math.random()*100<chance
 u.retry=m.t+4
 if(u.hero){
  u.plan=null
  say(u.b,(ok?'Lock picked!':'Lock held. Try again in a moment.')+' Chance '+chance+'%.')
 }
 return ok
}
function door(m,o){
 var l=m.p.getLocation(),key=sector(l),inside=o.getId()===4465?'0B':'0C'
 var e=edges.filter(function(k){return k.kind==='side'&&k.a===key&&(k.a===inside||k.b===inside)})[0]
 if(!e||dist(l,o.getLocation())>2){say(m.p,'Stand next to the side door.');return}
 var u=m.hero
 u.plan=null
 if(dist(l,e.p)<=1)cross(m,u,e)
 else if(walk(m.p,e.p)){u.plan={e:e,d:e.p};u.until=m.t+10}
}
function count(r){return r[0]+r[1]+r[2]}
function teamList(r){
 var out=[]
 for(var j=0;j<25;j++)for(var k=0;k<3;k++)if(j<r[k])out.push(k)
 return out
}
function chooseSide(id){return id===4408?(Math.random()<0.5?0:1):id===4387?0:1}
function menu(p,setup,page){
 var names=['Melee','Archer','Mage'],side=page<0?0:page%2,r=setup.rows[side],limit=side===setup.team?24:25
 function summary(n){var a=setup.rows[n];return (n?'Red':'Blue')+' '+count(a)+(n===setup.team?' + you':' bots')+' ('+a[0]+' melee '+a[1]+' bow '+a[2]+' mage)'}
 if(page<0){
  options(p,'You play '+color(setup.team),[summary(0),summary(1),'Start game','Cancel'],function(i){
   if(i<2)return menu(p,setup,i)
   if(i!==2||(current&&current.p))return
   if(!count(setup.rows[1-setup.team])){say(p,'Choose at least one opponent.');return menu(p,setup,-1)}
   start(p,0,setup.team,setup.rows.map(teamList))
  });return
 }
 if(page<2){
  options(p,color(side)+' team - '+count(r)+'/'+limit+' bots',names.map(function(n,i){return n+' x '+r[i]}).concat(['Total bots','Done']),function(i){
   if(i===3)return menu(p,setup,8+side)
   menu(p,setup,i<3?2+2*i+side:i===3?side:-1)
  });return
 }
 if(page>=8){
  options(p,color(side)+' total '+count(r)+'/'+limit,['Add one','Remove one','Fill team','Clear team','Done'],function(i){
    if(i===0&&count(r)<limit)r[r.indexOf(Math.min.apply(null,r))]++
    if(i===1&&count(r)>0)r[r.indexOf(Math.max.apply(null,r))]--
    if(i===2)while(count(r)<limit)r[r.indexOf(Math.min.apply(null,r))]++
    if(i===3)setup.rows[side]=[0,0,0]
    menu(p,setup,i===4?side:page)
  });return
 }
 var role=Math.floor(page/2)-1
 options(p,color(side)+' '+names[role]+' x '+r[role],['Add one','Remove one','Fill remaining slots','Set to zero','Done'],function(i){
  if(i===0){if(count(r)<limit)r[role]++;else say(p,'Team full. Remove a bot from another role first.')}
  if(i===1&&r[role]>0)r[role]--
  if(i===2)r[role]+=limit-count(r)
  if(i===3)r[role]=0
  menu(p,setup,i===4?side:page)
 })
}

function options(p,title,items,next){
 var di=p.getDialogueInterpreter()
 di.getActions().clear()
 di.sendOptions(title,Java.to(items,'java.lang.String[]'))
 var Act=Java.extend(J('core.game.dialogue.DialogueAction'),{handle:function(actor,child){
   if(actor!==p||child<2||child>=2+items.length||!p.isActive())return
   try{next(child-2)}catch(err){log(err);if(current&&current.p===p)close(current,'Setup interrupted.')}
 }})
 di.addAction(new Act())
 if(p.isArtificial())say(p,title+' '+items.join('|'))
}
function portals(){
 var I=J('core.game.interaction.InteractionListeners'),t=J('core.game.interaction.IntType').SCENERY.ordinal()
 var field=I.class.getDeclaredField('listeners');field.setAccessible(true)
 var registry=field.get(null)
 if(!I.get(4387,t,'enter')||!I.get(4388,t,'enter')||!I.get(4408,t,'enter'))return false
 hooks(I,t,registry);service()
 ;[4387,4388,4408].forEach(function(id){
  var old=I.get(id,t,'enter')
  var H=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
   if(!p.isAdmin()&&!p.isArtificial())return old.invoke(p,o)
   
   try{p.getDialogueInterpreter().close();lobbyMenu(p,chooseSide(id))}catch(err){log(err)}
   return true
  }})
  registry.put(String(id+':'+t+':enter'),new H())
 })
 return true
}
var attempts=0,Init=Java.extend(Pulse,{pulse:function(){
 try{return portals()||++attempts>100}catch(err){log(err);return true}
}})
GW.getPulser().submit(new Init(1))

function objective(m){return base(m.flag?m.team:1-m.team)}
function guide(m,action,style){
 var u=m.hero,b=u.b,l=b.getLocation(),key=sector(l)
 if(!key||u.down||u.transit>m.t||b.getLocks().isMovementLocked()){say(b,'Wait for movement to finish.');return}
 var siege=action==='catapult',ammo=b.getInventory().contains(4043,1)
 if(siege&&m.flag){say(b,'Return the banner first.');return}
 var dest=siege?(ammo?(m.team?new L(2385,3120,0):new L(2414,3087,0)):(m.team?new L(2375,3131,0):new L(2424,3075,0))):objective(m)
 var leg1=leg(l,dest,style||'main',m.team)
 if(siege&&leg1&&!leg1.e&&!leg1.mid){
   stopFight(b);u.plan=null
   if(!walk(b,dest)){say(b,'Approach from your courtyard.');return}
   say(b,ammo?'Click Operate on the catapult.':'Click Take-from on the rock table beside you, then use ::minibots catapult.')
   return
 }
 if(action==='use'||action==='up'||action==='down'){
    var pick=null,near=4
    edges.forEach(function(e){
      if(e.a!==key||(room(e.b)&&(e.b!==m.room||m.flag)))return
      var diff=(e.q.getY()>9000?-1:e.q.getZ())-(l.getY()>9000?-1:l.getZ())
      if((action==='up'&&diff<=0)||(action==='down'&&diff>=0))return
      var d=dist(l,e.p)
      if(d<near){near=d;pick=e}
    })
    if(!pick){say(b,'Move closer to a crossing or try ::minibots next.');return}
    leg1={e:pick,d:pick.p}
 }
 if(!leg1){say(b,'No connected route here. Use ::minibots stop to exit.');return}
 if(!leg1.e&&!leg1.mid){say(b,'Click Capture on the '+(color(m.flag?m.team:1-m.team))+' standard to '+(m.flag?'score.':'take the flag.'));return}
 var target=leg1.d,name=leg1.mid?'bridge':leg1.e.name
 if(action==='hint'){say(b,'Next: '+name+' at '+target.getX()+', '+target.getY()+'.');return}
 stopFight(b);u.plan=null
 if(leg1.e&&dist(l,target)<=1){cross(m,u,leg1.e);return}
 if(!walk(b,target)){say(b,'Path blocked. Try a different approach.');return}
 u.plan=leg1;u.until=m.t+85
 say(b,'Walking to '+name+'.')
}
function steer(m){
 var u=m.hero,g=u.plan
 if(!g)return
 if(u.down||m.t>u.until){u.plan=null;return}
 if(dist(u.loc,g.d)<=1){
   if(g.e){if(!cross(m,u,g.e))return}
   else say(u.b,'At the bridge. Use ::minibots next to continue.')
   u.plan=null
 }else if(!u.b.getWalkingQueue().hasPath()){u.plan=null;say(u.b,'Movement interrupted. Use ::minibots next to resume.')}
}
function patrol(m,u){
 var enemy=1-u.side,goal=base(enemy),s=u.side
 var style=['main','main','tunnel','side','main','tunnel','stones','main','tunnel','stones'][u.id]
 if(u.id===0&&m.units.filter(function(v){return v.side===s}).length>=3)goal=base(s)
 else if(u.id===4||u.id===8){
   var posts=[anchors[s?'2D':'2C'],anchors[s?'0E':'0D'],anchors[s?'0C':'0B'],anchors[s?'1D':'1C'],base(s)]
   if(u.id===8)posts.reverse()
   if(u.post===undefined)u.post=0
   goal=posts[u.post]
   if(dist(u.loc,goal)<=1){if(!u.wait)u.wait=m.t+10;if(u.wait<=m.t){u.post=(u.post+1)%posts.length;u.wait=0}return}
 }else if(m.flag&&u.id%3!==2&&!room(m.hero.key)&&!m.hero.down){
   goal=m.hero.loc
 }else if(dist(u.loc,goal)<=1){
   u.turn=m.t+25
 }
 if(u.turn&&u.turn>m.t&&!m.flag)goal=anchors[s?'1C':'1D']
 navigate(m,u,goal,style)
}
function bots(m,agents){
 var teams=[[],[]];agents.forEach(function(u){teams[u.side].push(u)})
 m.units.forEach(function(u){
   var b=u.b
   if(u.down||u.safe>m.t||u.transit>m.t||!b.isActive()||Math.max.apply(null,m.scores)>=3)return
   var cp=b.getProperties().getCombatPulse(),best=999,v=null
   if(u.food&&b.getSkills().getLifepoints()<u.max/3){u.food--;b.getSkills().heal(15);b.sendChat('Bandage!')}
   if(u.carrier||u.id===1||u.id===3){
     if(cp.isAttacking())stopFight(b)
     if(u.id===3&&!u.carrier)siegeBot(m,u);else runFlag(m,u)
     return
   }
   if(u.key&&!room(u.key))teams[1-u.side].forEach(function(a){
     if(a.side===u.side||a.down||a.safe>m.t||a.transit>m.t||a.key!==u.key)return
     var gap=dist(u.loc,a.loc),w=gap-(a.carrier||a.hero&&m.flag?5:0)
     if(gap<=(u.id===0?9:7)&&w<best){v=a;best=w}
   })
   if(v){
     if(cp.isAttacking()&&cp.getVictim()===v.b)return
     if((m.t+u.id)%3!==0)return
     if(cp.isAttacking())stopFight(b)
     u.plan=null;b.attack(v.b);return
   }
   if(cp.isAttacking())stopFight(b)
   if((u.id===0&&m.units.filter(function(v){return v.side===u.side}).length>=3)||u.id===4||u.id===8)patrol(m,u);else runFlag(m,u)
 })
}

 function say(p,s){if(p.isArtificial())java.lang.System.out.println('TEST: '+s);p.getPacketDispatch().sendMessage('[CW] '+s)}
 function log(e){java.lang.System.err.println('CW practice: '+e+' '+e.stack);if(e.printStackTrace)e.printStackTrace()}
 function status(m){notifyTeam(m,sizes(m)+' | '+line(m)+' | KOs '+m.kos)}
var J=Java.type, Gate=J('core.game.system.command.sets.LocalGate'),Option=J('core.game.interaction.Option')
var D='core.game.world.map.zone.',MapZone=J(D+'MapZone'),RZ=J(D+'RegionZone'),Borders=J(D+'ZoneBorders')
function stopFight(b){
 var cp=b.getProperties().getCombatPulse()
 if(cp.isAttacking())cp.stop()
 cp.setVictim(null);b.getWalkingQueue().reset();b.face(null)
 b.removeAttribute('combat-time');b.removeAttribute('combat-attacker')
}
function setup(m){
 var Z=Java.extend(MapZone,{
   startDeath:function(b,k){
     var u=m.map.get(b)
     if(!u||m!==current)return true
     try{
       b.getSkills().setLifepoints(b.getSkills().getMaximumLifepoints())
       b.getImpactHandler().setDisabledTicks(10)
       u.down=m.t+7;u.plan=null;u.transit=0;u.goal=null
       if(u.hero){resetBanner(m);m.deaths++;say(b,'Knocked out! Flag reset. Respawning at base.')}
       else {drop(m,u);m.kos++}
       stopFight(b);b.animate(new Anim(836));b.lock(6)
     }catch(e){log(e);b.getSkills().setLifepoints(1);b.teleport(u.spawn)}
     return false
   },
   death:function(){return true}
 })
 m.zone=new Z('CWLocalMatch',true,Java.to([],D+'ZoneRestriction[]'))
 m.zone.setZoneType(J(D+'ZoneType').SAFE.getId())
 m.rz=new RZ(m.zone,new Borders(2368,3072,2431,9535))
 m.map=new java.util.IdentityHashMap()
 m.units.forEach(function(u){m.map.put(u.b,u)})
 Gate.rule=function(a,b){
   var x=m.map.get(a),z=m.map.get(b)
   if(!x&&!z)return 0
   if(!x||!z||x.marker||z.marker||x.side===z.side||x.down||z.down||!x.ready||!z.ready||current!==m)return 1
   if(!a.isActive()||!b.isActive()||!arena(a.getLocation())||!arena(b.getLocation()))return 1
   var sa=sector(a.getLocation()),sb=sector(b.getLocation())
   if(!sa||sa!==sb||room(sa)||x.transit>m.t||z.transit>m.t||x.safe>m.t||z.safe>m.t)return 1
   if(!a.getZoneMonitor().getZones().contains(m.rz)||!b.getZoneMonitor().getZones().contains(m.rz))return 1
   return 2
 }
}
function join(m,u){
 var b=u.b,pr=b.getProperties()
 u.oldSafe=pr.isSafeZone();u.oldMulti=pr.isMultiZone();u.oldLoc=pr.safeRespawn
 pr.safeRespawn=u.spawn;pr.setSafeZone(true);pr.setMultiZone(true)
 b.getZoneMonitor().getZones().add(0,m.rz);u.ready=true
}
function reward(m,count){
 var p=m.p
 if(!p.isActive()||!count||m.paid)return
 m.paid=true
 var inv=p.getInventory(),where='inventory'
 if(!inv.add(new Item(4067,count))){
   if(!p.getBank().add(new Item(4067,count))){say(p,'No room for tickets in inventory or bank.');return}
   where='bank'
 }
 say(p,'Awarded '+count+' Castle Wars ticket(s) to your '+where+'.')
}

 function equip(b,slot,id,qty){b.getEquipment().replace(new Item(id,qty||1),slot)}
 function make(m,side,index,role){
   var range=role===1,guard=index%4===0,spot=spawn(side,index)
   var b=new m.AI(spot);m.bots.push(b)
   b.getSkills().setStaticLevel(17,60);b.getSkills().setLevel(17,60);var level=75+Math.floor(Math.random()*25),sk=b.getSkills()
   for(var k=0;k<7;k++){sk.setStaticLevel(k,level);sk.setLevel(k,level)}
   sk.setLifepoints(level);sk.updateCombatLevel()
   b.getEquipment().clear()
   equip(b,1,side?4042:4041)
   outfit(b,role,index);b.getInventory().removeAll(4043)
   b.getInterfaceManager().getTabs()[0].updateInterface();b.getAppearance().sync()
   
   m.units.push({b:b,role:role,side:side,spawn:spot,hp:level,max:level,range:range?6:1,guard:guard,cd:index%4,down:0,food:1,id:index})
 }

 function start(p,n,team,rosters,existing){
   team=team||0
   var l=p.getLocation()
   if(l.getZ()!==0||l.getX()<2436||l.getX()>2450||l.getY()<3080||l.getY()>3100){say(p,'Stand beside the Castle Wars lobby bank first.');return}
   if(p.getSkills().getLifepoints()<=0||p.inCombat()||p.isTeleporting()||p.getLocks().isMovementLocked()||p.getFamiliarManager().hasFamiliar()){say(p,'Finish combat or movement and dismiss your familiar first.');return}
   if(p.getEquipment().get(0)||p.getEquipment().get(1)){say(p,'Remove your helmet and cape first.');return}
   for(var i=0;i<4;i++)if(p.getInventory().contains([4037,4039,4041,4042][i],1)){say(p,'Bank any Castle Wars flags and team capes first.');return}
   var area=J('rs09.game.content.activity.castlewars.areas.CastleWarsGameArea').Companion
   if(area.getSaradominPlayers().size()||area.getZamorakPlayers().size()){say(p,'A regular match is running.');return}
   if(p.getEquipment().contains(4037,1)||p.getEquipment().contains(4039,1)){say(p,'Bank the flag first.');return}
   if(current&&current.p){say(p,'Match already active.');return}
   if(existing&&current!==existing)return
   if(current&&!existing)close(current,'New match.')
   var m=existing||create(team,n,rosters)
   // A numeric match size includes the joining player. Custom portal rosters already reserve their player seat.
   if(!existing&&!rosters&&n>0)m.sideLimit=n/2
   m.entered=m.t;attach(m,p,team)
 }
 function handle(p,args){
   var a=Java.from(args).map(function(x){return String(x).toLowerCase()})
   if(a[0]==='minibots'||a[0]==='::minibots')a.shift()
   if(current&&current.p&&current.p!==p){say(p,'Another player is practicing.');return}
   if(a[0]==='leave'){if(current&&current.p===p)depart(current,'You left.',true);return}
   if(a[0]==='auto'){pause=false;restart=0;if(!current)create(0,50,null);say(p,'Automatic matches enabled.');return}
   if(a[0]==='stop'){pause=true;lobby(false);if(current)close(current,'Match ended.');else say(p,'No match.');return}
   if(current&&!current.p&&a[0]!=='castlewars'){say(p,sizes(current)+' | '+line(current));return}
   if(current&&current.p&&['catapult','next','hint','use','up','down'].indexOf(a[0])!==-1){guide(current,a[0],a[1]);return}
   if(a[0]==='status'||(current&&current.p)){if(current)status(current);else say(p,'No match.');return}
   var n=a.length===1?50:Number(a[1]);if(n===49)n=50
   if(a[0]!=='castlewars'||a.length>2||!(n>=2&&n<=50&&n%2===0)){say(p,'::minibots castlewars 50 (25 vs 25, including you), status or stop');return}
   if(n===50)start(p,0,0,fullSetup(0).rows.map(teamList));else start(p,n)
 }
 var Fn=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,args){
   try{handle(p,args)}catch(e){log(e);if(current&&current.p===p)close(current,'Practice stopped.');else say(p,'Could not start practice. Check server console.')}
   return J('kotlin.Unit').INSTANCE
 }})
 var Command=J(cmd+'Command')
 mapping.register(new Command('minibots',J(cmd+'Privilege').ADMIN,'::minibots castlewars 50','Castle Wars practice, status or stop',new Fn()))
})()
