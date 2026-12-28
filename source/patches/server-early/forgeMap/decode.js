// Mirrors server MapscapeParser and LandscapeParser on buffers returned by the V5 cache API.
const fs=require('fs'),root='',index=require('./'+root+'index.json'),raw=fs.readFileSync(root+'cache.bin'),defs=require('./defs.json')
let groups={},ptr=0,count=0,drop=0,bridges=0,missing=0
function take(){const len=raw.readInt32BE(ptr);ptr+=4;let b=raw.subarray(ptr,ptr+len);ptr+=len;return b}
function readTerrain(b,flags){
 let p=0
 for(let i=0;i<16384;i++){
  while(true){if(p>=b.length)throw Error('terrain incomplete at '+i);let t=b[p++]
  if(t===0)break
  if(t===1){p++;break}
  if(t<=49)p++
  else if(t<=81&&i>=4096&&i<8192)flags[i-4096]=t-49
  }
 }
 if(p>b.length)throw Error('terrain truncated')
 return p
}
function readObjects(b,flags,region,valid){
 let p=0,i=-1,list=[]
 function smart(){if(p>=b.length)throw Error('scenery truncated');if(b[p]<128)return b[p++];let a=b.readUInt16BE(p);p+=2;return a-32768}
 while(true){
  let v=smart(),inc=v
  while(v===32767){v=smart();inc+=v}
  if(!inc)break
  i+=inc
  let xyz=0
  while(true){
   let d=smart();if(!d)break
   xyz+=d-1;let y=xyz&63,x=(xyz>>6)&63,plane=xyz>>12,z=plane-((flags[xyz&4095]&2)?1:0)
   if(p>=b.length)throw Error('scenery missing angle')
   let meta=b[p++]
   if(z<0||z>3){drop++;continue}
   if(z!==plane)bridges++
   list.push([i,(region>>8)*64+x,(region&255)*64+y,z,plane,meta&3,meta>>2])
  }
 }
 if(b.length>p&&b.subarray(p).some(x=>x!==0))throw Error('trailing scenery bytes')
 if(valid)for(let a of list){
  let i=a[0];if(!defs[i])missing++;(groups[i]??=[]).push(a.slice(1));count++
 }
 return list.length
}
for(let r of index){
 let terrain=take(),scene=take(),flags=new Uint8Array(4096)
 r.scenes=0;r.terrainState=r.m<0?'missing archive':r.terrain?'readable':'read failed'
 if(r.terrain)try{readTerrain(terrain,flags)}catch(e){r.terrainState=e.message}
 r.sceneState=r.l<0?'missing archive':!r.scenery?(r.listed?'unreadable, key registered':'unreadable, no registered key'):'readable'
 if(r.scenery)try{r.scenes=readObjects(scene,flags,r.region,r.terrainState==='readable')}catch(e){r.sceneState=e.message}
 r.status=r.terrainState!=='readable'?'terrain unavailable':r.sceneState!=='readable'?'scenery unavailable':r.scenes?'mapped':'empty'
}
if(ptr!==raw.length)throw Error('bad archive offsets')
const fields=['region','m','l','listed','terrain','scenery','terrainState','sceneState','scenes','status']
fs.writeFileSync('regions.csv',fields.join(',')+'\r\n'+index.map(r=>fields.map(k=>JSON.stringify(r[k])).join(',')).join('\r\n')+'\r\n')
fs.writeFileSync(root+'byid.json',JSON.stringify(groups))
let view={};for(let r of index){let k=r.status+' / '+r.sceneState;view[k]=(view[k]||0)+1}
console.log(view,{regions:index.length,count,distinct:Object.keys(groups).length,drop,bridges,missing})

