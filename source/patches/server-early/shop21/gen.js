
'use strict'
const b=require('./bounds/bounds.json'),m=require('./masks.json'),s=require('./sellers.json'),fs=require('node:fs')
const kv=Object.entries(b).filter(([k,r])=>r.inside)
const original=Object.fromEntries(s.map(v=>[[v.id,...v.loc],v]))
const busy=new Set(),taken=new Set(),plan={},report={},area={}
for(const [k,r] of kv)busy.add([ ...r.spawn, +k.split(',')[3]].join(','))
function verify(v,k){if(!v)throw Error(k)}
function allowed(a,b,z){
 const x=b[0]-a[0],y=b[1]-a[1],A=m[[...a,z]][0],B=m[[...b,z]][0]
 const dir=x===1?[8,128]:x===-1?[128,8]:y===1?[2,32]:[32,2]
 return Math.abs(x)+Math.abs(y)===1 && !(A&dir[0])&&!(B&dir[1])
}
for(const [k,r] of kv.sort((a,b)=>a[1].t.length-b[1].t.length)){
 const o=original[k],[id,x,y,z]=k.split(',').map(Number),[ax,ay]=r.spawn
 verify(o&&o.active&&!o.path,k)
 if(!o.walk||o.never){verify(ax===x&&ay===y,k);continue}
 let best=null
 const possible=new Set(r.t.filter(t=>{const v=m[[...t,z]];return v&&!(v[0]&0x12c0100)&&v[1]}).map(String))
 for(const [l,d] of r.t)for(const [h,u] of r.t){
  if(l>ax||d>ay||h<ax||u<ay||h-l>3||u-d>3)continue
  let cells=[],valid=true,pts=0
  for(let i=l;i<=h;i++)for(let j=d;j<=u;j++){
   if(!possible.has([i,j].join(','))){valid=false;continue}
   if(i>l&&possible.has([i-1,j].join(','))&&!allowed([i-1,j],[i,j],z))valid=false
   if(j>d&&possible.has([i,j-1].join(','))&&!allowed([i,j-1],[i,j],z))valid=false
   if(i===l||j===d||i===h||j===u){
    cells.push([i,j])
    let tile=[i,j,z].join(',')
    if(i!==ax||j!==ay)pts+=busy.has(tile)?-4:taken.has(tile)?-1:1
   }
  }
  if(!valid||!cells.some(v=>v[0]===ax&&v[1]===ay))continue
  pts+=cells.length>1?50:0
  if(d!==u&&l!==h)pts+=.25
  if(!best||best.pts<pts)best={pts,cells,l,d,h,u}
 }
 verify(best,k+' missing home')
 let {l,d,h,u}=best,lane=[]
 for(let i=l;i<=h;i++)lane.push([i,d])
 for(let j=d+1;j<=u;j++)lane.push([h,j])
 if(d!==u&&h!==l){
  for(let i=h-1;i>=l;i--)lane.push([i,u])
  for(let j=u-1;j>d;j--)lane.push([l,j])
 }else lane.push(...lane.slice(1,-1).reverse())
 const off=lane.findIndex(v=>v[0]===ax&&v[1]===ay)
 lane=lane.slice(off).concat(lane.slice(0,off))
 lane.forEach((a,i)=>{
  const n=lane[(i+1)%lane.length]
  verify(lane.length===1||allowed(a,n,z),k)
  taken.add([...a,z].join(','))
 })
 plan[k]=lane
 report[k]={name:o.name,room:[l,d,h,u],start:r.spawn,route:lane}
 area[best.cells.length]=(area[best.cells.length]||0)+1
}
console.log('Indoor',kv.length,'moving',Object.keys(plan).length,'patrol sizes',area)
fs.writeFileSync('routes.json',JSON.stringify(report,null,2)+'\n')
fs.writeFileSync('shopkeepers21.js',fs.readFileSync('shopkeepers.in.js','utf8').replace('/*INSERT*/',JSON.stringify(plan).replace(/]],"/g,']],\n"')))

