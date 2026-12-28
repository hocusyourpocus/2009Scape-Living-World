function loadPlace(x,y){var id=(x>>6)*256+(y>>6);if(!loaded[id]){var r=RM.forId(id);if(!r.isLoaded())RG.load(r);loaded[id]=true}}
function flood(a,limit){
var q=[a],n={},i=0,cs=[[1,0,128,8],[-1,0,8,128],[0,1,32,2],[0,-1,2,32]],around=[],g=loc(a);
n[a]=1
for(;i<q.length;i++){
var c=q[i],f=RM.getClippingFlag(loc(c))
for(var j=0;j<cs.length;j++){
var m=cs[j],d=[c[0]+m[0],c[1]+m[1],c[2]]
if(n[d])continue
if(Math.abs(a[0]-d[0])>limit||Math.abs(a[1]-d[1])>limit){if(q.length>850)return 0;continue}
loadPlace(d[0],d[1]);var l=loc(d)
if(!RM.isLandscape(l)||f&m[3]||RM.getClippingFlag(l)&(0x12c0100|m[2]))continue
q.push(d);n[d]=1
}}
return q.length
}
var small=[]
function probe(k,a){var total=flood(a,25);if(total&&total<850)small.push([k,a,total])}
Object.keys(groups).forEach(function(k){groups[k].forEach(function(g,i){probe('road:'+k+':'+i,g[0])})})
input.paths.forEach(function(p,i){probe('job:'+i,p[0])})
Object.keys(input.routes).forEach(function(k){probe('routes:'+k,input.routes[k][0])})
Object.keys(input.points5).forEach(function(k){probe('points5:'+k,input.points5[k][0])})
;['sites7','outposts8'].forEach(function(key){Object.keys(input[key]).forEach(function(k){var v=input[key][k];probe(key+':'+k+':'+v[0],[v[1],v[2],0])})})
save('result3.json',small)

