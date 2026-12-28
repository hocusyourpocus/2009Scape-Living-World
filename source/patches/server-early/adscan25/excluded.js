const assert=require('node:assert').strict,fs=require('fs'),zones=require('./banks.json'),objects=require('../forgeMap/byid.json'),defs=require('../forgeMap/defs.json')
assert.deepEqual(zones,require('../house25/markets.json'))
function match(x,y,z){return zones.find(([a,b,c,d,p,n])=>x>=a&&x<=c&&y>=b&&y<=d&&z===p)}
let nc=0,nd=0,ng=0
for(let [id,locs] of Object.entries(objects)){
 let d=defs[id];if(!d)continue
 if(/^bank chest$/i.test(d.name))for(let [x,y,z]of locs){assert(!match(x,y,z));nc++}
 if(/^bank deposit box$/i.test(d.name))for(let [x,y,z]of locs){let r=match(x,y,z);if(!r)nd++;else ng++}
}
let excluded=[[2445,3083,0],[3381,3269,0],[3382,3270,0],[3216,5093,0],[3233,5108,0],[3249,5085,0],[2737,3466,0],[3045,4971,1],[3189,3690,0],[1705,5599,0],[2418,5203,0],[4644,5149,0],[3120,3123,0],[1858,5554,0],[2132,4906,0],[2134,5405,0],[2312,5716,2],[2320,5400,1],[2610,5514,0],[2766,5140,0],[2618,3896,0],[3254,3425,0],[2900,3329,0],[3208,3220,0],[3208,3220,1],[3208,3220,3],[3165,3472,0],[3165,3507,0],[3182,3490,0],[3147,3490,0]]
for(let pt of excluded)assert(!match(...pt),pt)
for(let [a,b,c,d,p,n]of zones)assert(match(a,b,p)&&match(c,d,p))
console.log('All zone signatures match. Bank chest tiles excluded',nc,'deposit-box tiles outside',nd,'inside banks',ng,'negative examples',excluded.length,'corner assertions',2*zones.length)
