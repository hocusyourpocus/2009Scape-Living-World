clipped={};unconnected={};tripcounts={};locations={}
var worldanchors={},notPermitted={}, siteChanges ={}
input.paths.forEach(function(v,i){chain('jobs:'+i,v)})
input.roads.forEach(function(v,i){chain('roads:'+i+':'+v[0],[[v[1],v[2],0],[v[3],v[4],0]])})
;['points5','routes'].forEach(function(k){Object.keys(input[k]).forEach(function(n){chain(k+':'+n,input[k][n])})})
;['sites7','outposts8'].forEach(function(key){Object.keys(input[key]).forEach(function(k){var v=input[key][k];check(key+':'+k+':'+v[0],[v[1],v[2],0])})})
for(var idx=0;idx<20;idx++){
var duel=[3364+idx%7,3275+Math.floor(idx/7),0]
check('duels:'+idx,duel);leg('duels:'+idx,[3364,3275,0],duel)
if(idx<16){var trawl=[2670+idx%3,3172+Math.floor(idx/3),0]
check('trawl:'+idx,trawl);leg('trawl:'+idx,[2670,3172,0],trawl)}
}
check('pits',[2399,5177,0]);check('vets',[2638,2653,0])
extra21[0]=[2946,3835,0];extra21[1]=[2964,3930,0]
extra21.forEach(function(a,i){check('extras:'+i,a)})
var countTest21=Object.keys(locations).length
Object.keys(locations).forEach(function(k){if(!RM.isTeleportPermitted(locations[k]))notPermitted[k]=1})
var randomSites={}
input.sites7.forEach(function(v,i){
if(v[3]>=3&&v[3]!==4)return
var a=[v[1],v[2],0],bad=[],ok=0
for(var x=a[0]-3;x<=a[0]+3;x++)for(var y=a[1]-3;y<=a[1]+3;y++){
var b=[x,y,0];if(stand(b)&&W21.isInZone(loc(b))){if(!safe(a,b))bad.push(b);else ok++}
}
randomSites[i+':'+v[0]]={unsafe:bad,ok:ok}
})
save('result10.json',{tiles:countTest21,tripcounts:tripcounts,clipped:clipped,unconnected:unconnected,notPermitted:notPermitted,randomSites:randomSites})

