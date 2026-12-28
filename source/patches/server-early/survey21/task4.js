var narrow=[
['job23',[3180,3434,0],[3183,3435,0]],
['Falador',[2948,3366,0],[2964,3379,0]],
['PortSarim',[3013,3246,0],[3013,3215,0]],
['Seers',[2714,3477,0],[2724,3493,0]],
['Rimmington',[2929,3286,0],[2954,3209,0]],
['Bank',[3090,3955,0],[3101,3930,0]],
['West',[3022,3624,0],[3034,3624,0]],
['Fishing',[2589,3418,0],[2604,3414,0]]
],details={}
narrow.forEach(function(row){
 var k=row[0],a=row[1],b=row[2],items={},safe=[],inside=[],others=[]
 for(var d=0;d<=9;d++)
 for(var x=a[0]-d;x<=a[0]+d;x++)
 for(var y=a[1]-d;y<=a[1]+d;y++){
 if(Math.max(Math.abs(x-a[0]),Math.abs(y-a[1]))!==d)continue
 loadPlace(x,y);var c=[x,y,0],l=loc(c),o=RM.getObject(l)
 if(o){var name=String(o.getName());if(!items[name])items[name]=[x,y,o.getId()]}
 if(!stand(c))continue
 if(path(a,c)&&path(c,a))inside.push(c)
 else if(path(b,c)&&path(c,b))safe.push(c)
 else others.push(c)
 }
 details[k]={items:items,inside:inside.slice(0,26),safe:safe.slice(0,20),others:others.slice(0,8)}
})
save('result4.json',details)

