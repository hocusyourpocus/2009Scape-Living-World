const fs=require('fs'),z=require('zlib'),assert=require('node:assert/strict'),crypto=require('crypto')
const sha=b=>crypto.createHash('sha256').update(b).digest('hex').toUpperCase()
function readzip(f){
 const buf=fs.readFileSync(f),u16=n=>buf.readUInt16LE(n),u32=n=>buf.readUInt32LE(n)
 const e=buf.lastIndexOf(Buffer.from([0x50,0x4b,5,6])),n=u16(e+10),end=u32(e+16)
 assert(e>=0&&u16(e+8)==n&&e+22+u16(e+20)==buf.length&&n!==65535)
 let p=end,names=new Map(),ar=[]
 for(let i=0;i<n;i++){
  assert.equal(u32(p),0x02014b50)
  let o=u32(p+42),comp=u16(p+10),size=u32(p+20),ls=u32(p+24),name=buf.toString('utf8',p+46,p+46+u16(p+28))
  let fe=p+46+u16(p+28)+u16(p+30)+u16(p+32)
  assert.equal(u32(o),0x04034b50);assert.equal(buf.toString('utf8',o+30,o+30+u16(o+26)),name)
  let start=o+30+u16(o+26)+u16(o+28),data=buf.subarray(start,start+size)
  let raw=comp===0?data:z.inflateRawSync(data)
  assert.equal(raw.length,ls);assert([0,8].includes(comp))
  let row={name,o,p,hash:sha(raw),length:ls,ls,start,size,crc:u32(p+16)}
  assert(!names.has(name),'duplicate '+name);names.set(name,row);ar.push(row)
  p=fe
 }
 assert.equal(p,e);ar.sort((a,b)=>a.o-b.o)
 for(let i=0;i<n;i++){let v=ar[i];v.end=ar[i+1]?.o||end;v.block=buf.subarray(v.o,v.end);v.packed=buf.subarray(v.start,v.start+v.size)}
 return {buf,names,ar,n,end}
}
const a=readzip('clean.jar'),b=readzip('installed.jar')
assert.equal(sha(a.buf),'DB550017851C6B0C610F451C8CBCD7777B15E93033E3892F7C477A958D2428EB')
assert.equal(sha(b.buf),'BA1EC23D1CB7EC8A78E6A2E70BAC0960AA1E393FBDE69E06CA6892D66E8332D2')
const dif=b.ar.filter(v=>a.names.get(v.name)?.hash!==v.hash)
const path=require('path')
let p=path.join(process.env.USERPROFILE,'2009scape','singleplayer')
let stages=[]
for(let f of fs.readdirSync(p).filter(x=>x.endsWith('-backup'))){
 let d=path.join(p,f)
 for(let t of fs.readdirSync(d)){
  let jar=path.join(d,t,'server.jar'); if(fs.existsSync(jar))stages.push({f:f.replace(/-backup$/,''),t,jar})
 }
}
stages.sort((a,b)=>a.t.localeCompare(b.t))
const rows=[],seen=new Set()
for(let st of stages.concat([{f:'Installed V8',jar:'installed.jar'}])){
 let z16=readzip(st.jar),changed=z16.ar.filter(x=>a.names.get(x.name)?.hash!==x.hash),missing=a.ar.filter(t=>!z16.names.has(t.name))
 changed.forEach(t=>seen.add(t.name))
 rows.push([st.f,z16.n,changed.length,missing.length,sha(z16.buf)])
}
console.log('STAGES',rows.map(v=>v[0]+' '+v[2]).join(', '))
let omitted=[...seen].filter(x=>!dif.some(v=>v.name===x))
console.log('UNION',seen.size,omitted.length,omitted.slice(0,8))
fs.writeFileSync('stages16.json',JSON.stringify({rows,omitted}))
