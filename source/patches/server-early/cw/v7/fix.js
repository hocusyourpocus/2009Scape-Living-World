const fs=require('fs')
function patch(file,list){let s=fs.readFileSync(file,'utf8').replaceAll('\r','');for(let [a,b] of list){if(!s.includes(a))throw Error(a);s=s.replace(a,()=>b)}fs.writeFileSync(file,s)}
patch('world.src',[
 ['SB.remove(a.obj);m.props.splice(k,1);cache={}',`SB.remove(a.obj)
 if(a.wall){a.wall.setActive(true);J('core.game.world.map.build.LandscapeParser').addScenery(a.wall)}
 m.props.splice(k,1);cache={}`],
 ['var ob=new Obj(id,l,type,rot)',"var wall=id===36312?RM.getObject(l):null,ob=new Obj(id,l,type,rot)"],
 ['m.props.push({obj:ob','m.props.push({wall:wall,obj:ob'],
 ["say(p,'Barricade placed",`m.units.forEach(function(u){u.plan=null;u.b.getWalkingQueue().reset()})
 say(p,'Barricade placed`],
 ["var p=m.p,im=p.getInterfaceManager(),id=m.team?59:58","var p=m.p,im=p.getInterfaceManager(),id=m.team?59:58"],
 ["if(current&&current.p===p)depart(current,'You left Castle Wars.',true)","if(current&&current.p===p){if(p.getLocation().getZ()!==1||dist(p.getLocation(),arguments[1].getLocation())>3)return true;depart(current,'You left Castle Wars.',true)}"],
 ["id,'leave',function(p){","id,'leave',function(p,o){"],
 ["arguments[1].getLocation()","o.getLocation()"]
])
patch('game.src',[
 ["if(m.p){\n  if(m.flag","if(m.p){\n  if(m.flag"],
 ["if(u.carrier){drop(m,u);score(m,s);return}","if(u.carrier){drop(m,u);score(m,s);return}"],
 ["if(!m||current!==m)return\n current=null","if(!m||current!==m)return\n current=null"],
 ["if(!m.pending", "if(!m.pending"]
])
patch('assemble.js',[
 ['if(process.argv.includes',`r('if(u.id===0&&m.units.length>=6||u.id===4||u.id===8)patrol(m,u);else runFlag(m,u)', 'if((u.id===0&&m.units.filter(function(v){return v.side===u.side}).length>=3)||u.id===4||u.id===8)patrol(m,u);else runFlag(m,u)')
r('if(u.down||u.safe>m.t||u.transit>m.t||!b.isActive())return','if(u.down||u.safe>m.t||u.transit>m.t||!b.isActive()||Math.max.apply(null,m.scores)>=3)return')
if(process.argv.includes`]
])
