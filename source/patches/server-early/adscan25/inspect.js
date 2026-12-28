const banks=require('./banks.json'),{at,defs,dirs}=require('./view'),{roof,block,bounds,walk}=require('./classify'),assert=require('node:assert').strict
const overlays={'0':['Dorgesh-Kaan','Tree Gnome Stronghold','Sophanem','Mage Arena bank','TzHaar City'],5:['Fishing Guild'],11:['Draynor','Keldagrim'],14:["Mos Le'Harmless"],16:['Shilo Village'],22:['Zanaris','Void Knights Outpost'],26:['Sophanem','Nardah'],42:['Tree Gnome Stronghold'],55:['Grand Exchange'],56:['Yanille',"Seers' Village",'Catherby','Edgeville','Varrock east'],71:['Al Kharid'],80:["Oo'glog"],86:['Warriors Guild','Edgeville'],89:['Etceteria'],90:['Jatizso'],92:['Yanille',"Seers' Village",'Catherby'],98:['Cooks Guild','Varrock west'],103:['Varrock east'],119:['Neitiznot'],122:['Lunar Isle','Lletya','Canifis'],123:['Falador east','Falador west'],124:['Port Phasmatys'],131:['Burgh de Rott'],161:['Grand Tree west','Grand Tree south'],171:['Lumbridge'],172:['Ardougne north','Ardougne south']}
const fits=(x,y,z)=>banks.filter(([x0,y0,x1,y1,p])=>p===z&&x>=x0&&x<=x1&&y>=y0&&y<=y1)
let unblocked=0,checked=0,planes=0,bybank={},spans={}
for(let [x0,y0,X,Y,z,n] of banks)for(let x=x0;x<=X;x++)for(let y=y0;y<=Y;y++){
 let h=at(x,y,z);assert(h&&h.f>=0);assert(overlays[h.o].includes(n));assert.equal(fits(x,y,z).length,1);checked++
 for(let f=0;f<=3;f++)if(f!==z){assert(!fits(x,y,f).length);planes++}
 if(!block(x,y,z)){unblocked++;bybank[n]=(bybank[n]||0)+1;(spans[n]??=new Set()).add([x,y,z].join())}
}
for(let x=3147;x<=3182;x++)for(let y=3472;y<=3507;y++){let t=at(x,y,0);assert.equal(t?.o===55,fits(x,y,0).length>0)}
for(let [a,s] of Object.entries(spans)){let count=[];while(s.size){let q=[s.values().next().value];s.delete(q[0]);for(let i of q){let [x,y,z]=i.split(',').map(Number);for(let [d,[dx,dy]]of dirs.entries()){let k=[x+dx,y+dy,z].join();if(s.has(k)&&walk(x,y,z,d)){q.push(k);s.delete(k)}}};count.push(q.length)}if(count.length>1)console.log(a,count.sort((a,b)=>b-a))}
console.log({checked,unblocked,planes,banks:Object.keys(bybank).length})
