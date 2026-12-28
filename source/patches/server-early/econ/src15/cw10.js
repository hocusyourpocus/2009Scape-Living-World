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

