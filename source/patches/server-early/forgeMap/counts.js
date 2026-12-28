(function(){
 var rows=read('empty.json'),out=[],p=0
 for each(var row in rows){
 var x=row.region,g=RM.forId(x),obs=0,err=''
 try{RG.load(g)
 if(g.isLoaded())for(var z=0;z<4;z++){
 var o=g.getPlanes()[z].getObjects()
 for(var i=0;i<64;i++)for(var y=0;y<64;y++){if(o[i][y]&&o[i][y].getId()>0)obs++}
 }
 }catch(e){err=String(e)}
 out.push({id:x,state:row.status,objects:g.getObjectCount(),loaded:g.isLoaded(),observed:obs,err:err})
 if(++p%50===0)print('regions',p)
 }
 save('occupancy.json',out)
 print('occupied',out.filter(function(v){return v.observed||v.objects||v.err}).length,out.length)
})()
