const fs=require('fs'),assert=require('assert/strict'),path=require('path'),sum=require('crypto')
const e='../econ/',r='Encounters/Review/'
const get=f=>fs.readFileSync(e+f,'utf8').trim(),rows=n=>get(n+'.jsonl').split(/\r?\n/).map(JSON.parse)
const save=(name,data)=>fs.writeFileSync(r+name,data.map(line=>line.map(k=>'"'+String(k).replaceAll('"','""')+'"').join(',')).join('\r\n')+'\r\n')
const extra=rows('joint17extra'),native=fs.readdirSync(e+'joint17rows').filter(n=>n.endsWith('.jsonl')).flatMap(n=>rows('joint17rows/'+n.slice(0,-6)))
assert.equal(extra.length,2200);assert.equal(native.length,2100)
const uid={},cases={},seen={},summary={},styles={}
const combined=[['Profile','Combat focus','Actor','Type','Event','Outcome']]
for(let x of [...extra,...native]){
 let added=x.ok!==undefined,who=added?x.id:x.i+1,key=added?x.key:x.test
 assert(added?x.ok:x.pass)
 assert(who>=1&&who<=100&&x.actor>0)
 if(uid[who])assert.equal(uid[who],x.actor)
 else {uid[who]=x.actor;styles[x.style]=(styles[x.style]||0)+1}
 let set=cases[who]||=new Set();assert(!set.has(key));set.add(key)
 seen[key]=(seen[key]||0)+1
 combined.push(['Trial'+String(who).padStart(3,'0'),x.style,x.actor,added?'Added':'Existing',key,'Pass'])
}
assert.equal(new Set(Object.values(uid)).size,100)
assert.equal(Object.keys(seen).length,43)
assert(Object.values(seen).every(n=>n===100))
assert(Object.values(cases).every(s=>s.size===43))
save('Complete-run.csv',[combined[0],...combined.slice(1).sort((a,b)=>a[0].localeCompare(b[0]))])
save('Choices.csv',[['Profile','Event','Seed','Steps logged','Wrong or invalid selections','Other checks recorded','Reward or outcome','Input trace'],...extra.map(x=>['Trial'+String(x.id).padStart(3,'0'),x.key,x.seed,x.actions,x.wrong,x.extra,x.reward,x.path])])
let route=[['Event','Pass','Different input sequences','Steps logged','Wrong or invalid selections']]
let tot=0,negative=0
for(let key of new Set(extra.map(r=>r.key))){
 let t=extra.filter(x=>x.key===key),distinct=new Set(t.map(x=>x.path)).size,actions=t.reduce((s,v)=>s+v.actions,0),bad=t.reduce((s,v)=>s+v.wrong,0)
 tot+=actions;negative+=bad;summary[key]=distinct
 route.push([key,t.length,distinct,actions,bad])
}
save('Variation.csv',route)
for(let f of ['EmotesNotes.txt','NativeTests.csv','NativeTests.txt','PuzzleNotes.txt','RescueNotes.txt','TravelNotes.txt','BoxNotes.txt','assets.csv','assetNotes.txt','dispatch.txt','Dispatch-tests.txt','Hazard-tests.csv'])fs.copyFileSync(f,r+f)
for(let f of ['emote17Results.csv','trav17Results.csv'])fs.copyFileSync(e+f,r+f)
const digest=f=>sum.createHash('sha256').update(fs.readFileSync(f)).digest('hex').toUpperCase()
assert(fs.readFileSync('NativeTests.txt','utf8').includes(digest('build2.jar')))
const modules=require('./build2.json')
for(let [k,h] of Object.entries(modules))assert.equal(digest(k+'.js').toLowerCase(),h)
console.log('Verified roster',styles,extra.length,native.length,tot,negative,summary)

