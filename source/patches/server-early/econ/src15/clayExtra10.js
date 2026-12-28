// Stealing Creation. An ID is never sufficient to create clay, move a
// player, or alter a barrier. Resolve the exact round object and participant.
var originalFieldClay10=makeField9
var moreNodesClay10=[
 [39551,-6,6,3,14],[39564,6,-6,3,10],[39553,-4,-14,5,14],[39562,4,14,5,10],
 [39575,-7,12,4,21],[39587,7,-12,4,8],[39577,-3,-5,2,21],[39589,3,5,2,8]
]
moreNodesClay10.forEach(function(row){nodes9.push(row)})
function localClay10(p,obj,kind){
 var u=rosters9.get(p)
 if(!u||u.g.key!=='Clay'||u.g.done||step5<u.g.start||!field9||!inside9(u.g,p)||!alive2(p)){
 msg6(p,'Join a Stealing Creation round first.');return null
 }
 if(kind){
 var n=field9.all.filter(function(z){return z.kind===kind&&z.id===obj.getId()&&distanceLoc(z.l,obj.getLocation())===0})[0]
 if(!n||dist9(u,n)>4){tell9(u,'Move beside that object first.');return null}
 return {u:u,n:n}
 }
 return {u:u}
}
function collectClay10(p,obj){
 var v=localClay10(p,obj,'node')
 if(v)clayCmd9(v.u,'gather',['gather'],v.n)
}
nodes9.forEach(function(row){
 if(row[0]===39548)return
 listen9(row[0],1,'collect',collectClay10)
 listen9(row[0]+4,1,'collect',collectClay10)
 // The two cache models for each material share a class and skill.
 // Select a variant when the isolated region is first allocated.
 if(Math.random()<0.5)row[0]+=4
})
makeField9=function(){
 originalFieldClay10()
 var f=field9,m=f.center
 function extra(id,dx,dy,kind,side){
 var l=find5(m.transform(dx,dy,0),2)
 if(!l)return
 SCB9.add(new Object5(id,l));f.all.push({id:id,l:l,kind:kind,side:side})
 }
 extra(39619,-10,2,'wall',0);extra(39620,10,2,'wall',1)
 extra(39602,0,-8,'rift',-1);extra(39602,0,8,'rift',-1)
 f.guides=[]
 for(var j=0;j<5;j++){
 var l=find5(m.transform((j-2)*4,16,0),1)
 if(!l)continue
 var npc=new (J('core.game.node.entity.npc.NPC'))(8234+j,l)
 npc.init();f.guides.push(npc)
 }
}
;[39619,39620].forEach(function(id){listen9(id,1,'repair',function(p,obj){
 var v=localClay10(p,obj,'wall')
 if(!v)return
 var u=v.u
 if(v.n.side!==u.side){tell9(u,'Only your own team can repair that barrier.');return}
 if(u.g.barr[u.side]>=100){tell9(u,'Your barrier is fully repaired.');return}
 if(!equip9(u,'barrier')){tell9(u,'Make a barrier at a kiln or collect one from your team table.');return}
 u.g.barr[u.side]=min(100,u.g.barr[u.side])
 tell9(u,'Barrier strength '+u.g.barr[u.side]+' / 100.')
})})
listen9(39602,1,'jump',function(p,obj){
 var v=localClay10(p,obj,'rift')
 if(!v)return
 var u=v.u,m=v.n.l,l=p.getLocation(),dx=l.getX()-m.getX(),dy=l.getY()-m.getY()
 if(u.jump10>step5||p.isTeleporting())return
 var d=defs6[1].forId(39602),w=d.getSizeX(),h=d.getSizeY()
 var horizontal=dx<0||dx>=w
 var to=horizontal?m.transform(dx<0?w:-1,max(0,min(h-1,dy)),0):m.transform(max(0,min(w-1,dx)),dy<0?h:-1,0)
 if(distanceLoc(to,field9.center)>18||RM2.getObject(to)||RM2.isClipped(to)){tell9(u,'The far side is blocked. Try another angle.');return}
 u.jump10=step5+4;u.source=null;u.target=null
 p.animate(new Anim(3067));put9(u,to)
})
;[8234,8235,8236,8237,8238].forEach(function(id){
 function show(p,o){
 var v=localClay10(p,o,null)
 if(!v||!field9.guides.some(function(q){return q===o})||distance(p,o)>4)return
 var u=v.u,tier=id-8233
 var list=field9.nodes.filter(function(n){return n.left>0&&n.tier===tier})
 var n=near9(u,list.filter(function(n){return can9(u,n)}))
 var held=u.bag.filter(function(it){return it.kind==='clay'&&it.tier===tier}).length
 tell9(u,'Class '+tier+' clay in your bag '+held+'. '+(n?'Nearest usable source '+n.l+'.':list.length?'You need level '+((tier-1)*20)+' in the matching skill.':'The class is depleted.'))
 }
 listen9(id,2,'show-clay',show);listen9(id,2,'talk-to',show)
})

