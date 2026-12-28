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
console.log(a.n,b.n,a.end,b.end,dif.length,b.ar.filter(v=>!a.names.get(v.name)?.block.equals(v.block)).length,b.ar.filter(v=>!a.names.get(v.name)?.packed.equals(v.packed)).length)
console.log(dif.map(v=>(a.names.has(v.name)?'edit ':'add ')+v.name+' '+v.length).join('\n'))
assert.equal(dif.length,31);assert.equal(b.n-a.n,5)
assert([...a.names.keys()].every(k=>b.names.has(k)))
assert(dif.every(v=>v.name.endsWith('.class')))
const out='AllInOne/Files/'
let all=[],last=0,src=0,bytes=0
const i32=n=>{let t=Buffer.alloc(4);t.writeInt32LE(n);return t}
function fresh(end){if(end>last){all.push(i32(last-end),b.buf.subarray(last,end));last=end}}
for(let v of b.ar){
 let orig=a.names.get(v.name)
 if(!orig||orig.hash!==v.hash||!orig.size)continue
 assert(orig.packed.equals(v.packed))
 fresh(v.start);all.push(i32(v.size),i32(orig.start));src++;bytes+=v.size;last+=v.size
}
fresh(b.buf.length)
let patch=z.gzipSync(Buffer.concat(all),{level:9})
fs.writeFileSync(out+'Update.gz',patch)
const index=dif.map(v=>[a.names.has(v.name)?'Replace':'Add',v.name,a.names.get(v.name)?.hash||'Absent',v.hash].join(','))
fs.writeFileSync('AllInOne/Review/ChangedClasses.csv','Action,JAR entry,Clean SHA-256,Installed SHA-256\r\n'+index.join('\r\n')+'\r\n')
fs.writeFileSync('delta.json',JSON.stringify({clean:sha(a.buf),v8:sha(b.buf),length:b.buf.length,input:a.buf.length,patch:sha(patch),size:patch.length,entries:a.n,result:b.n,slices:src,bytes}))
console.log(fs.readFileSync('delta.json','utf8'))
