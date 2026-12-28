const read=require('../read'),fs=require('fs'),r=read("scn/ChaosTunnelZone"),b=r.methods.find(m=>m.name==="configure").code,a=[],pairs=[]
for(let i=0;i<b.length;i++){
 if(b[i]===0x11){a.push(b.readUInt16BE(i+1));i+=2}
 if(b[i]===0xb6&&r.show(b.readUInt16BE(i+1))?.includes(' addLink '))pairs.push([a.slice(-4,-2).join(','),a.slice(-2).join(',')])
}
let src=fs.readFileSync('network-objects.csv','utf8').split(/\r?\n/).filter(x=>x.includes(',28779,')).map(x=>x.split(',').slice(3,5).join(','))
let coords=pairs.flat()
console.log(src.length,pairs.length,'missing',src.filter(s=>!coords.includes(s)),'extra',coords.filter(s=>!src.includes(s)),'duplicates',coords.filter((s,i)=>coords.indexOf(s)!==i))
fs.writeFileSync('pairs.json',JSON.stringify(pairs))

