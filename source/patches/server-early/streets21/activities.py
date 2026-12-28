imports21('../move21','tele.json')
imports21('.','hurdles.json')
change('acts5.guild=function(v){',script('passages.js')+'''acts5.guild=function(v){
 if(!v.phase&&!hall21(v))return''')
change('acts5.vines=function(v){', '''acts5.vines=function(v){
 if(!field21(v))return
 if(v.stuck>3){v.patch=null;v.stuck=0}''')
change('if(!move5(v,n.getLocation(),2))return','''if(!move5(v,n.getLocation(),2)){
  if(v.stuck>0)wheat21(v,n.getLocation())
  return
 }''')
change('var room=Pl5.getRoom(b),num=room.getRoom()',"""var room=Pl5.getRoom(b),num=room.getRoom()
 if(v.phase===1&&!spears21(v,room))return""")
change("['barrows','plunder','caves','clanwars','pyramid','mta']", "['barrows','plunder','caves','clanwars','mta']")
block('function shift5(v,l){','function stage5(v,phase,delay)',"""// Transfers are confined to Barrows and its own entrances.
function crypt21(v,from,to){
 var b=v.b
 if(v.k!=='barrows'||distanceLoc(b.getLocation(),from)!==0||!walk21.ground(to)||b.isTeleporting()||b.getLocks().isMovementLocked())return false
 b.getWalkingQueue().reset();b.animate(new Anim(830));b.getProperties().setTeleportLocation(to);return true
}""")
block(' var c=Crypt5.getCrypt((v.index+v.i)%6)', ' if(v.phase===2){',""" var c=Crypt5.getCrypt((v.index+v.i)%6),mound=c.getExitLocation()
 if(!move5(v,mound,0)||!crypt21(v,mound,c.getEnterLocation()))return
 v.crypt=c;stage5(v,2,9);return
 }
 if(v.phase===6){
  var entry=v.crypt.getEnterLocation()
  if(!move5(v,entry,0))return
  if(v.index<6){
   if(crypt21(v,entry,v.crypt.getExitLocation()))stage5(v,1,7)
  }else if(Java.from(d.getBarrowBrothers()).every(function(x){return x})){
   var chest=find5(new L(3551,9693,0),4)
   if(chest&&crypt21(v,entry,chest))stage5(v,4,14)
  }
  return
 }""")
block(' if(v.index<6){stage5(v,1,7);return}', ' if(Java.from(d.getBarrowBrothers()).every', ' stage5(v,6,4);return\n }')
assert 'shift5(' not in s

