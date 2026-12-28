const {at,dirs,info,shops,defs}=require('./view'),{roof,block,bounds,walk}=require('./classify')
function bfs(a,choice='r',r=14){
let {x,y,z}=a,q=[[x,y]],open=new Set([x+','+y]);function pass(nx,ny){return Math.max(Math.abs(nx-x),Math.abs(ny-y))<=r&&(!choice.includes('r')||roof(nx,ny,z))&&(!choice.includes('o')||at(nx,ny,z)?.o===at(x,y,z).o)&&(!choice.includes('b')||!block(nx,ny,z))}
if(!pass(x,y))return []
for(let [px,py] of q)for(let [i,[dx,dy]] of dirs.entries()){let nx=px+dx,ny=py+dy,id=nx+','+ny;if(!open.has(id)&&pass(nx,ny)&&walk(px,py,z,i)){q.push([nx,ny]);open.add(id)}}
return q
}
function rect(q){
if(!q.length)return []
let pieces=[],sorted=q.sort((a,b)=>a[1]-b[1]||a[0]-b[0])
for(let [x,y] of sorted){let l=pieces.at(-1);if(l&&l[1]==y&&l[2]==x-1)l[2]=x;else pieces.push([x,y,x,y])}
let out=[]
for(let a of pieces){let prev=out.find(p=>p[0]===a[0]&&p[2]===a[2]&&p[3]===a[1]-1);if(prev)prev[3]=a[3];else out.push(a)}
return out
}
function details(a,dx=6,dy=5){
let {x,y,z,n,id}=a;console.log(id,n,x,y,z,'start',x-dx,y+dy)
for(let j=y+dy;j>=y-dy;j--){let s='',p='',t='',os=[]
for(let i=x-dx;i<=x+dx;i++){let h=at(i,j,z);s+=!h?'?':h.objs.some(([id])=>/bank booth/i.test(defs[id]?.name))?'B':block(i,j,z)?(roof(i,j,z)?'#':'*'):roof(i,j,z)?'o':'.';p+=bounds(i,j,z).toString(16).replace('0','.');t+=h?'0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz'[h.o]??'+':'?';for(let [id] of h?.objs??[])if(defs[id]?.name&&defs[id].name!=='null')os.push(defs[id].name)}
console.log(j,s,p,t,[...new Set(os)].join('/').slice(0,72))
}
}
module.exports={bfs,rect,details,shops}
if(require.main===module){
let ids=process.argv.slice(2);if(ids.length)for(let id of ids)details(shops[id],7,6)
else for(let a of shops){
let q=bfs(a,'r'),e=bfs(a,'o')
console.log(a.id,a.n,at(a.x,a.y,a.z).o,block(a.x,a.y,a.z)?'block':'ok',q.length,e.length,rect(q).slice(0,6).map(a=>a.join(',')).join(' '))
}
}
