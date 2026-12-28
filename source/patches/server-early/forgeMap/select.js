const fs=require('fs'),g=require('./byid.json'),defs=require('./defs.json')
let regex=/\banvil\b|\bfurnace\b|\bforge\b|\bsmelt\b|\bsmith\b/i
let station=d=>d&&regex.test(d.name+' '+d.options.join(' ')),rows=[],unknown=[],unplaced=[]
for(let [id,spots] of Object.entries(g)){
 let def=defs[id]
 if(!def){unknown.push([+id,spots.length]);continue}
 let variants=[+id,...def.children.filter(a=>a>=0)].filter((a,i,v)=>v.indexOf(a)===i&&station(defs[a]))
 if(!variants.length)continue
 let best=defs[variants[0]]
 for(let spot of spots){let [x,y,z,plane,rotation,type]=spot;rows.push({base:+id,name:best.name,variants,x,y,z,plane,rotation,type})}
}
for(let [id,d] of Object.entries(defs)){if(station(d)&&!rows.some(r=>r.variants.includes(+id)))unplaced.push([id,d.name])}
rows.sort((a,b)=>a.base-b.base||a.x-b.x||a.y-b.y||a.z-b.z)
fs.writeFileSync('stations.json',JSON.stringify(rows))
console.log(rows.length,unknown,unplaced)
console.log('ID 2783',rows.filter(r=>r.base===2783).map(r=>[r.x,r.y,r.z].join(',')).join(' '))
