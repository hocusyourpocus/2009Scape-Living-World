var borders21=Java.from(tt21.defineAreaBorders()),plane21={},spawn21=tt21.getSpawnLocation()
for(var y=3167;y<=3182;y++){var inside=[];for(var x=2666;x<=2678;x++){var a=[x,y,0];if(borders21.some(function(r){return r.insideBorder(loc(a))}))inside.push(String(x)+(stand(a)?'':'!'))}
if(inside.length)plane21[y]=inside}
var extra21=[[2947,3836,0],[2965,3931,0],[1661,5694,0],[1661,5698,0],[3134,3635,0],[3135,3635,0],[2858,5923,0],[2862,5925,0],[3070,3838,0],[3137,3628,0],[2878,5908,0],[2882,5908,0],[2666,3162,0]]
extra21.forEach(function(a,i){check('extras:'+i,a)})
save('result8.json',{border:borders21.map(String),spawn:String(spawn21),plane:plane21,clipped:clipped})

