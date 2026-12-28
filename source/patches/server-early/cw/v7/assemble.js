const fs=require('fs'),read=f=>fs.readFileSync(f,'utf8').replaceAll('\r','')
let s=read('../v5/skirmish.js')
function cut(a,b,x){let i=s.indexOf(a),j=s.indexOf(b,i+1);if(i<0||j<0)throw Error(a);s=s.slice(0,i)+x+'\n'+s.slice(j)}
function r(a,b){if(!s.includes(a))throw Error(a);s=s.replace(a,()=>b)}
cut('function fire(','function pass(',read('world.src')+read('lobby.src')+read('game.src'))
cut('function close(m,msg,award){\n if(!m||current!==m)return\n current=null\n',' function equip(', '')
cut(' function step(m){\n   if(m!==current)',' function start(', '')
cut('   var m={team:team,room:', ' function handle(',`   if(current&&current.p){say(p,'Match already active.');return}
   if(existing&&current!==existing)return
   if(current&&!existing)close(current,'New match.')
   var m=existing||create(team,n,rosters)
   m.entered=m.t;attach(m,p,team)
 }`)
r('function start(p,n,team,rosters)','function start(p,n,team,rosters,existing)')
r("if(current&&current.p!==p)","if(current&&current.p&&current.p!==p)")
r("if(a[0]==='stop'){",`if(a[0]==='leave'){if(current&&current.p===p)depart(current,'You left.',true);return}
   if(a[0]==='auto'){pause=false;restart=0;if(!current)create(0,12,null);say(p,'Automatic matches enabled.');return}
   if(a[0]==='stop'){pause=true;lobby(false);`)
r("if(current&&['catapult'",`if(current&&!current.p&&a[0]!=='castlewars'){say(p,line(current));return}
   if(current&&current.p&&['catapult'`)
r("if(a[0]==='status'||current)","if(a[0]==='status'||(current&&current.p))")
cut(' function status(m)', 'var J=Java.type, Gate', " function status(m){notifyTeam(m,line(m)+' | KOs '+m.kos)}")
cut(' m.units.concat([m.hero]).forEach',' Gate.rule='," m.units.forEach(function(u){m.map.put(u.b,u)})")
r('else m.kos++','else {drop(m,u);m.kos++}')
r("resetBanner(m);m.score++","resetBanner(m);score(m,m.team)")
r("say(p,'Capture '+m.score+'/3! The enemy banner has been returned.')","say(p,'Your equipment has been returned.')")
r('if(m.flag){say(p,','if(holder(m,m.team)){say(p,')
r('||m.score>=3','||Math.max.apply(null,m.scores)>=3')
r("if(current){say(p,'A bot match is already running.');return true}","")
r("p.getDialogueInterpreter().close();menu(p,{team:chooseSide(id),rows:[[4,3,3],[4,3,3]]},-1)","p.getDialogueInterpreter().close();lobbyMenu(p,chooseSide(id))")
r('var registry=field.get(null)','var registry=field.get(null)')
r(' ;[4387,4388,4408]', ' hooks(I,t,registry);service()\n ;[4387,4388,4408]')
cut('function mage(b){','function options(', '')
cut('   equip(b,4,side?', '   b.getInterfaceManager().getTabs()', '   outfit(b,role,index);b.getInventory().removeAll(4043)')
r('m.units.push({b:b,side:side','m.units.push({b:b,role:role,side:side')
r('   if(u.key&&!room(u.key))agents',`   if(u.carrier||u.id===1||u.id===5||m.units.length<4||u.id===3){
     if(cp.isAttacking())stopFight(b)
     if(u.id===3&&!u.carrier)siegeBot(m,u);else runFlag(m,u)
     return
   }
   if(u.key&&!room(u.key))agents`)
r('a.hero&&m.flag?5:0','a.carrier||a.hero&&m.flag?5:0')
r('if(u.id===0&&m.units.filter','if(u.id===0&&m.units.filter')
r('   patrol(m,u)','   if(u.id===0&&m.units.length>=6||u.id===4||u.id===8)patrol(m,u);else runFlag(m,u)')
r('if(m.p&&m.team===side&&m.flag)','if(m.p&&m.team===side&&m.flag)')
r('var p=m.p,eq=p.getEquipment(),bag=p.getInventory(),red=', 'var p=m.p,eq=p.getEquipment(),bag=p.getInventory(),red=')
r('if(u.id===0&&m.units.length>=6||u.id===4||u.id===8)patrol(m,u);else runFlag(m,u)', 'if((u.id===0&&m.units.filter(function(v){return v.side===u.side}).length>=3)||u.id===4||u.id===8)patrol(m,u);else runFlag(m,u)')
r('if(u.down||u.safe>m.t||u.transit>m.t||!b.isActive())return','if(u.down||u.safe>m.t||u.transit>m.t||!b.isActive()||Math.max.apply(null,m.scores)>=3)return')
if(process.argv.includes('test'))r('var a=Java.from(args)',"if(String(args[1])==='inspect'){p.setAttribute('testmatch',current);return}if(String(args[1])==='crowd'){lobby(true);return}var a=Java.from(args)")
fs.writeFileSync('skirmish.js',s)
r("u.carrier||u.id===1||u.id===5||m.units.length<4||u.id===3","u.carrier||u.id===1||u.id===3")
r("ancient=index%2===1","ancient=index%2===1||index===0&&Math.random()<0.5")
r("var b=new AI(l);visitors.push","var b=new AI(l);visitors.push")
r("if(board&&current&&v.n%12===0)v.b.sendChat(line(current))",`if(board&&v.n%12===0){
   var boardObj=RM.getObject(new L(2439,post[1],0))
   if(boardObj&&boardObj.getId()===4484)v.b.sendChat(current?line(current):'Waiting for the next game.')
  }`)

fs.writeFileSync('skirmish.js',s)

