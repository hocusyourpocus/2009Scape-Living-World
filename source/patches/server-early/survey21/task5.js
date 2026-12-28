var changes={},checks={},failures={}
function safe(a,b){return stand(a)&&stand(b)&&path(a,b)&&path(b,a)}
var candidates=[['falador',[258,259],[2964,3379,0]],['sarim',[297],[3013,3215,0]],['seers',[346,347,348,349,350,351],[2724,3493,0]]]
candidates.forEach(function(row){var key=row[0],ids=row[1],anchor=row[2],hits=changes[key]=[]
 for(var offset=1;offset<=14&&hits.length<4;offset++)
 for(var u=-offset;u<=offset&&hits.length<4;u++)
 for(var v=-offset;v<=offset&&hits.length<4;v++){
 if(Math.abs(u)+Math.abs(v)!==offset)continue
 if(ids.every(function(i){
 var r=input.roads[i],a=[r[1]+u,r[2]+v,0],b=[r[3]+u,r[4]+v,0]
 return !input.roads.some(function(z){return (z[1]===a[0]&&z[2]===a[1])||(z[1]===b[0]&&z[2]===b[1])})&&safe(anchor,a)&&safe(anchor,b)&&safe(a,b)
 }))hits.push([u,v])
 }
})
checks.bow=[safe([3183,3435,0],[3182,3436,0]),safe([3182,3436,0],[3182,3433,0])]
var rim21=[[2954,3209,0],[2955,3214,0],[2952,3210,0],[2954,3216,0],[2957,3214,0]]
checks.rim=rim21.map(function(a){return rim21.every(function(b){return safe(a,b)})})
;[['duels',20,7,[3364,3275,0]],['trawl',16,3,[2670,3172,0]]].forEach(function(row){
 var k=row[0],count=row[1],c=row[2],a=row[3],arr=checks[k]=[]
 for(var i=0;i<count;i++)arr.push(safe(a,[a[0]+i%c,a[1]+Math.floor(i/c),0]))
})
save('result5.json',{changes:changes,checks:checks})

