
const tiles=require('./tiles.json'),defs=require('../forgeMap/defs.json'),shops=require('./points.json')
function at(x,y,z){return z>=0&&z<=3?tiles[(x*16384+y)*4+z]:undefined}
const dirs=[[-1,0],[0,1],[1,0],[0,-1]],codes='0123456789ABCDEFGHIJKLMNPQRSTUVWXYZabcdefghijklmnpqrstuvwxyz'
function info(x,y,z){
 let t=at(x,y,z),u=at(x,y,z+1),b=0,s=0,r=0,f=t?.f??0
 if(!t)return {missing:true}
 let objects=[],walls=[]
 for(let [id,k,rot] of t.objs){
  let d=defs[id]
  if([0,2].includes(k)){
   b|=1<<rot;if(k===2)b|=1<<(rot+1&3)
   walls.push(d?.name||'#')
  }else if(k===9||k===10||k===11||k!==22&&k>=12&&k!==13||k===22&&d?.clip===1){
   if(d?.clip&&k<12||k>=12&&d?.clip===1)s++
   objects.push(d?.name||'_')
  }
 }
 return {x,y,z,b,s,r,f,u:t.u,o:t.o,roof:!!(f&4),up:u?u.o:-1,upf:u?u.f:-1,upo:u?u.objs.length:-1,objects,walls,raw:t}
}
function show(x,y,z,dx=7,dy=6,types='b,s,f,o,u,up,upf,upo'){
 let tg=types.split(',')
 console.log('x',x-dx,'to',x+dx,z,'from y',y+dy,'to',y-dy,'cols',tg.join(' '))
 for(let j=y+dy;j>=y-dy;j--){
  let parts=tg.map(k=>'')
  for(let i=x-dx;i<=x+dx;i++){
   let obj=info(i,j,z)
   tg.forEach((k,n)=>parts[n]+=obj.missing?'?':obj[k]===0?'.':codes[obj[k]]||'+')
  }
  console.log(j,...parts)
 }
}
if(require.main===module){
 let [x,y,z,d,e,m]=process.argv.slice(2)
 if(y===undefined){let q=Object.values(shops).find(a=>a.id===+x);console.log(q);[x,y,z]=[q.x,q.y,q.z]}
 show(+x,+y,+z,+d||7,+e||6,m)
}
module.exports={at,dirs,info,show,shops,tiles,defs}


