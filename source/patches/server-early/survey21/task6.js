input=read('corrected.json');clipped={};unconnected={};tripcounts={};locations={}
input.paths.forEach(function(v,i){chain('jobs:'+i,v)})
input.roads.forEach(function(v,i){chain('roads:'+i+':'+v[0],[[v[1],v[2],0],[v[3],v[4],0]])})
Object.keys(input.routes).forEach(function(k){chain('routes:'+k,input.routes[k])})
for(var idx=0;idx<20;idx++){
var duel=[3364+idx%7,3275+Math.floor(idx/7),0]
check('duels:'+idx,duel);leg('duels:'+idx,[3364,3275,0],duel)
if(idx<16){var trawl=[2670+idx%3,3172+Math.floor(idx/3),0]
check('trawl:'+idx,trawl);leg('trawl:'+idx,[2670,3172,0],trawl)}
}
check('pits',[2399,5177,0]);check('vets',[2638,2653,0])
var testedTowns={}
;['Fishing Guild','Canifis','Shilo Village','Lletya'].forEach(function(k){var list=[];input.roads.forEach(function(r,i){if(r[0]===k)list.push(i)});testedTowns[k]=list})
var anchorTests={}
;[[[3093,3490,0],[3103,3499,0]],[[3094,3493,0],[3103,3499,0]],[[3104,3499,0],[3107,3500,0]],[[3254,3420,0],[3248,3411,0]],[[3248,3410,0],[3248,3405,0]]].forEach(function(v){anchorTests[v]=safe(v[0],v[1])})
save('result6.json',{tiles:Object.keys(locations).length,tripcounts:tripcounts,clipped:clipped,unconnected:unconnected,towns:testedTowns,anchors:anchorTests})

