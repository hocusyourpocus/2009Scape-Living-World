var input=read('input.json'), loaded={}, locations={},walkable={},clipped={},unconnected={},tripcounts={}
function loc(a){return locations[a]||(locations[a]=new L(a[0],a[1],a[2]||0))}
function stand(a){var l=loc(a);return RM.isLandscape(l)&&!(RM.getClippingFlag(l)&0x12c0100)}
function path(a,b){if((a[2]||0)!==(b[2]||0))return false;if(a[0]===b[0]&&a[1]===b[1])return true;var way=PF.find(loc(a),loc(b)),q=way.getPoints().peekLast();return !!q&&q.getX()===b[0]&&q.getY()===b[1]}
function check(k,a){
var l=loc(a),id=(a[0]>>6)*256+(a[1]>>6);if(!loaded[id]){var r=RM.forId(id);if(!r.isLoaded())RG.load(r);loaded[id]=true}
if(!stand(a)){var o=RM.getObject(l);clipped[k]=[a,(+RM.getClippingFlag(l)).toString(16),o?o.getName()+' ('+o.getId()+')':null]}}
function leg(k,a,b){var kind=k.split(':')[0];tripcounts[kind]=(tripcounts[kind]||0)+1;if(!path(a,b)||!path(b,a)){unconnected[k]=[a,b]}}
function chain(k,v){v.forEach(function(a,i){check(k+':'+i,a);if(i)leg(k+':'+i,v[i-1],a)})}
input.paths.forEach(function(v,i){chain('jobs:'+i,v)})
input.roads.forEach(function(v,i){chain('roads:'+i+':'+v[0],[[v[1],v[2],0],[v[3],v[4],0]])})
;['points5','routes'].forEach(function(key){Object.keys(input[key]).forEach(function(k){chain(key+':'+k,input[key][k])})})
;['sites7','outposts8'].forEach(function(key){Object.keys(input[key]).forEach(function(k){var v=input[key][k];check(key+':'+k+':'+v[0],[v[1],v[2],0])})})
for(var idx=0;idx<20;idx++){check('duels:'+idx,[3364+idx%5,3275+Math.floor(idx/5),0]);check('trawl:'+idx,[2670+idx%5,3172+Math.floor(idx/5),0])}
check('pits',[2399,5177,0]);check('vets',[2638,2653,0])
save('result.json',{tiles:Object.keys(locations).length,tripcounts:tripcounts,clipped:clipped,unconnected:unconnected})

