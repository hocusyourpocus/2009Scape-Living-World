const fs=require('fs'),rows=require('../forgeMap/report.json')
const sites=[],seen=new Set()
for(let line of fs.readFileSync('interactions2.csv','utf8').split(/\r?\n/).slice(1)){
 if(!line)continue
 let [id,name,x,y,z,op,ax,ay,ex,ey,ui,box,outcome]=line.split(',')
 const k=[id,x,y,z].join('/')
 if(seen.has(k))continue
 seen.add(k)
 let row=rows.find(r=>r.a.base==id&&r.a.x==x&&r.a.y==y&&r.a.z==z)
 let a=row.tiles.filter(r=>r.stand&&r.clear&&r.interaction).map(r=>[r.x,r.y])
 let chosen=ex&&[+ex,+ey]
 if(id==4304)chosen=[2618,3666]
 if(id==2783&&x==2714&&y==3495)chosen=[2713,3495]
 if(chosen)a.unshift(chosen)
 if(!a.length)throw Error(k)
 sites.push([+id,+x,+y,+z,a.slice(0,1),op==='steel bar'?'A':'F'])
}
if(sites.length!==78)throw Error(sites.length)
let s=fs.readFileSync('verify.js','utf8').replace('PLACEHOLDER',JSON.stringify(sites))
fs.writeFileSync('stationClicks20.js',s)
fs.writeFileSync('econ/qa20.js',s)
