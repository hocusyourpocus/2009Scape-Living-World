var cities={},groups={}
input.roads.forEach(function(v,i){var c=cities[v[0]]||(cities[v[0]]={});c[[v[1],v[2],0]]=[v[1],v[2],0];c[[v[3],v[4],0]]=[v[3],v[4],0]})
Object.keys(cities).forEach(function(key){
var c=groups[key]=[];var d=cities[key];Object.keys(d).forEach(function(k){var a=d[k];for(var i=0;i<c.length;i++)if(path(a,c[i][0])&&path(c[i][0],a)){c[i].push(a);return}c.push([a])})
c.sort(function(a,b){return b.length-a.length})
})
var safer={}
;[['trawl',[2670,3172,0]],['duels',[3364,3275,0]],['tears',[3251,9516,2]]].forEach(function(entry){
 var a=entry[1],ok=safer[entry[0]]=[]
 for(var y=a[1]-5;y<=a[1]+6;y++)for(var x=a[0]-6;x<=a[0]+8;x++){var b=[x,y,a[2]];if(stand(b)&&path(a,b)&&path(b,a))ok.push(b)}
})
save('result2.json',{groups:groups,safer:safer})

