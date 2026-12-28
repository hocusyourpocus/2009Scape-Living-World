
const fs=require('fs'),{info,shops,defs,at,dirs}=require('./view')
function roof(x,y,z){let p=at(x,y,z),u=at(x,y,z+1);return !!(p&&((p.f&4)||(u&&u.o!==0&&u.f&4)||u&&u.objs.some(([id,k])=>k>=12&&k<=17)))}
function block(x,y,z){
 let t=at(x,y,z)
 if(!t||t.f<0||t.f&1)return true
 for(let a=x-4;a<=x;a++)for(let b=y-4;b<=y;b++)for(let [id,k,r] of at(a,b,z)?.objs??[]){
  let d=defs[id]
  if(!d)continue
  if(k===22){if(d.clip===1&&a===x&&b===y)return true;continue}
  if(d.clip===0||k<9)continue
  let sx=(r&1)?d.sy:d.sx,sy=(r&1)?d.sx:d.sy
  if(a+sx>x&&b+sy>y)return true
 }
 return false
}
function bounds(x,y,z){
 let t=at(x,y,z)
 if(!t)return 15
 let m=0
 for(let [id,k,r] of t.objs){
  if(k===0||k===2)m|=1<<r
  if(k===2)m|=1<<(r+1&3)
 }
 return m
}
function walk(x,y,z,dir){
 if(bounds(x,y,z)&(1<<dir))return 0
 let [i,j]=dirs[dir]
 return !(bounds(x+i,y+j,z)&(1<<(dir+2&3)))
}
function nearby(r){
 let {x,y,z}=r
 let total=0,sum=0,skips=0,fl=info(x,y,z),ab=roof(x,y,z),found=[],walls=0
 for(let i=x-4;i<=x+4;i++)for(let j=y-4;j<=y+4;j++){
  let mark=roof(i,j,z),d=Math.abs(x-i)+Math.abs(y-j)
  if(mark)sum++
  if(bounds(i,j,z))walls++
  if(mark&&!block(i,j,z))found.push([i,j,d])
 }
 found.sort((a,b)=>a[2]-b[2])
 return [ab?1:0,fl.o,fl.f,sum,walls,block(x,y,z)?'!':'',found[0]?.slice(0,3)??null]
}
module.exports={roof,block,bounds,walk,nearby}
if(require.main===module){
 let r0=[],r1=[]
 for(let [k,r] of Object.entries(shops)){
  let [ab,o,f,sum,w,b,q]=nearby(r)
  let line=k+' '+(ab?'R':'-')+b+' f'+f+' o'+o+' #'+sum+' W'+w+' >'+(q?.join(',')??'')+' '+r.n+' : '+r.t
  if(!ab||b||w<6||sum<9)r0.push(line);else r1.push(line)
 }
 console.log('Review',r0.length,'regular',r1.length)
 fs.writeFileSync('review.txt',r0.join('\n'));fs.writeFileSync('ok.txt',r1.join('\n'))
}

