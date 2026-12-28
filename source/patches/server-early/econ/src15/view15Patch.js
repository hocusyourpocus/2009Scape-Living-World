// Offline scrying gives a read-only activity report for a portal in this
// room. It never moves the character or charges runes.
;(function(){
 var R=J('core.game.world.map.RegionManager'),repo=J('core.game.world.repository.Repository')
 var T=J('kotlin.jvm.functions.Function2')
 var names=['Varrock','Lumbridge','Falador','Camelot','Ardougne','Yanille','Kharyrll']
 var C=J('java.lang.Class').forName('content.global.skill.construction.decoration.portalchamber.PortalChamberPlugin$Locations')
 var destinations=C.getEnumConstants(),where=C.getDeclaredField('location');where.setAccessible(true)
 function present(p,pool){
  if(!p.isActive()||!pool.isActive()||p.isTeleporting()||p.inCombat())return false
  var a=pool.getLocation(),l=p.getLocation(),o=R.getObject(a.getZ(),a.getX(),a.getY(),pool.getId())
  return o&&o.getId()===pool.getId()&&a.getZ()===l.getZ()&&Math.max(Math.abs(a.getX()-l.getX()),Math.abs(a.getY()-l.getY()))<=4
 }
 function options(pool){
  var a=pool.getLocation(),x0=a.getX()&~7,y0=a.getY()&~7,result=[]
  for(var x=x0;x<x0+8;x++)for(var y=y0;y<y0+8;y++){
   var l=new L(x,y,a.getZ()),o=R.getObject(l)
   if(!o||!o.isActive())continue
   var id=o.getId()
   if(id>=13615&&id<=13635&&result.indexOf((id-13615)%7)<0)result.push((id-13615)%7)
  }
  return result.sort()
 }
 function count(items,l){
  var n=0,it=items.iterator()
  while(it.hasNext()){var a=it.next();if(a&&a.isActive()&&a.getLocation()&&!a.isInvisible()){
   var b=a.getLocation()
   if(l.getZ()===b.getZ()&&Math.max(Math.abs(l.getX()-b.getX()),Math.abs(l.getY()-b.getY()))<=10)n++
  }}
  return n
 }
 // Keep the native rune and quest checks. Suppress a repeat purchase if
 // the chosen frame already points at the requested destination.
 var direct=J('content.global.skill.construction.decoration.portalchamber.PortalChamberPlugin')
 function own(p,pool){
  if(!present(p,pool))return null
  var h=p.getHouseManager()
  if(!h.isBuildingMode()||!h.isInHouse(p))return null
  var room=h.getRoom(pool.getLocation())
  return room&&room===h.getRoom(p.getLocation())&&String(room.getProperties())==='PORTAL_CHAMBER'?room:null
 }
 function frame(p,pool,num){
  var r=own(p,pool)
  if(!r)return -1
  for each(var a in r.getHotspots())if(String(a.getHotspot())==='PORTAL'+num)return a.getDecorationIndex()
  return -1
 }
 function choose(p,pool,num,dest){
  var ix=frame(p,pool,num)
  if(ix<0)return
  if(ix>=3&&Math.floor((ix-3)/3)===dest){msg6(p,'This portal already leads to '+names[dest]+'. Your runes are unchanged.');return}
  p.setAttribute('con:dp-id',java.lang.Integer.valueOf(String(num)))
  try{direct.direct(p,String(destinations[dest].name()))}
  finally{p.removeAttribute('con:dp-id')}
 }
 ;[13639,13640,13641].forEach(function(id){
  if(IL6.get(id,1,'direct-portal'))return
  var h=Java.extend(T,{invoke:function(p,pool){
   if(!own(p,pool)){msg6(p,'To direct a portal, enter your own house in building mode.');return true}
   var list=[1,2,3].map(function(n){
    var ix=frame(p,pool,n)
    return 'Portal '+n+' ('+(ix<0?'missing frame':ix<3?'unfocused':names[Math.floor((ix-3)/3)])+')'
   })
   menu9(p,'Which portal?',list,function(n){
    if(!own(p,pool))return
    if(frame(p,pool,n+1)<0){msg6(p,'Build a portal frame first.');return}
    menu9(p,'Direct portal '+(n+1),names.slice(0,3).concat(['More destinations']),function(i){
     if(i<3)choose(p,pool,n+1,i)
     else if(own(p,pool))menu9(p,'Direct portal '+(n+1),names.slice(3),function(j){choose(p,pool,n+1,j+3)})
    })
   })
   return true
  }})
  IL6.add(id,1,Java.to(['direct-portal'],'java.lang.String[]'),new h())
 })
 if(!IL6.get(13639,1,'scry')){
  var act=Java.extend(T,{invoke:function(p,pool){
   if(!present(p,pool))return true
   var choices=options(pool)
   if(!choices.length){msg6(p,'Direct a portal in this room before using the pool.');return true}
   menu9(p,'Scry which destination?',choices.map(function(i){return names[i]}).concat(['Cancel']),function(n){
    if(n<0||n>=choices.length||!present(p,pool))return
    var i=choices[n]
    if(options(pool).indexOf(i)<0)return
    var target=where.get(destinations[i]),players=count(repo.getPlayers(),target),npcs=count(repo.getNpcs(),target)
    msg6(p,'The pool shows '+names[i]+' at '+target.getX()+', '+target.getY()+'.')
    msg6(p,'Within 10 tiles you see '+players+' player'+(players===1?'':'s')+' and '+npcs+' NPC'+(npcs===1?'':'s')+'.')
   })
   return true
  }})
  IL6.add(13639,1,Java.to(['scry'],'java.lang.String[]'),new act())
 }
})()
