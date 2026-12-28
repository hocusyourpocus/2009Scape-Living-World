
const fs=require('fs'),rows=require('./points.json'),root='../forgeMap/',index=require(root+'index.json'),raw=fs.readFileSync(root+'cache.bin'),defs=require(root+'defs.json')
let ptr=0,out={},byRegion={},wanted={},n=0
function take(){const len=raw.readInt32BE(ptr);ptr+=4;let b=raw.subarray(ptr,ptr+len);ptr+=len;return b}
for(let r of Object.values(rows)){
 for(let dx=-18;dx<=18;dx++)for(let dy=-18;dy<=18;dy++)wanted[(r.x+dx)*16384+(r.y+dy)]=true
}
function tile(x,y,z){return out[((x*16384+y)*4)+z]??={f:-1,u:0,o:0,r:0,objs:[]}}
function terrain(b,region){
 let p=0,under=new Uint8Array(16384),flags=new Uint8Array(16384),over=new Uint8Array(16384)
 for(let i=0;i<16384;i++)while(true){
   if(p>=b.length)throw Error('terrain incomplete at '+i);let t=b[p++]
   if(t===0)break
   if(t===1){p++;break}
   if(t<=49)over[i]=b[p++]
   else if(t<=81)flags[i]=t-49
   else under[i]=t-81
 }
 let col=(region>>8)*64,row=(region&255)*64
 for(let i=0;i<16384;i++){
  let x=col+(i>>6&63),y=row+(i&63),z=i>>12
  if(!wanted[x*16384+y])continue
  z-=flags[(i&4095)+4096]&2?1:0
  if(z<0)continue
  let t=tile(x,y,z)
  t.f=flags[i];t.o=over[i];t.u=under[i]
 }
 return flags
}
function objects(b,flags,region){
 let p=0,i=-1
 function smart(){if(p>=b.length)throw Error('scenery truncated');if(b[p]<128)return b[p++];let a=b.readUInt16BE(p);p+=2;return a-32768}
 while(true){
  let v=smart(),inc=v
  while(v===32767){v=smart();inc+=v}
  if(!inc)break
  i+=inc
  let xyz=0
  while(true){
   let d=smart();if(!d)break
   xyz+=d-1;let y=xyz&63,x=(xyz>>6)&63,plane=xyz>>12,z=plane-((flags[4096+(xyz&4095)]&2)?1:0)
   if(p>=b.length)throw Error('scenery missing angle')
   let meta=b[p++],rot=meta&3,type=meta>>2
   x+=(region>>8)*64;y+=(region&255)*64
   if(z<0||z>3||!wanted[x*16384+y])continue
   tile(x,y,z).objs.push([i,type,rot])
  }
 }
}
for(let r of index){
 let a=take(),s=take()
 if(!a.length)continue
 let b;try{b=terrain(a,r.region)}catch(e){console.log(r.region,e.message);continue}
 if(s.length)objects(s,b,r.region)
}
console.log(Object.keys(out).length)
fs.writeFileSync('tiles.json',JSON.stringify(out))



