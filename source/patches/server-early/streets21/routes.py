exec(script('../survey21/routesFix.py'))
change('var volunteers={},links={}', '''var volunteers={},links={}
function allowedRoad21(road,w){
 var name=road[0]
 if(name==='Fishing Guild')return !!w&&w.skill===10&&level(w,w.job)>=68
 return name!=='Canifis'&&name!=='Shilo Village'&&name!=='Lletya'
}
var openRoads21=roads.filter(function(r){return allowedRoad21(r,null)})''')
change('road=roads[(i*137)%roads.length],b=new AI(new L(road[1],road[2],0))','''road=roads[(i*137)%roads.length]
 if(!allowedRoad21(road,w))road=openRoads21[(i*137)%openRoads21.length]
 var b=new AI(new L(road[1],road[2],0))''')
change('continuation&&continuation[0]===r[0]','continuation&&allowedRoad21(continuation,w)&&continuation[0]===r[0]')
block('function move5(v,l,range){','function shift5(v,l)', '')
block('function travel2(v,l){','function distanceLoc(',script('walk.js').replace('b.isLocked()', 'b.getLocks().isMovementLocked()'))
change('var l=find5(home.transform(i===0?1:-1,0,0),2)','var l=walk21.nearby(home,home.transform(i===0?1:-1,0,0),2)')
change('role>=3&&role!==4?home:find5(home.transform','role>=3&&role!==4?home:walk21.nearby(home,home.transform')
change('var l=find5(g.landing.transform(i%2?-4:4,i<2?1:4,0),2)','var l=walk21.nearby(g.landing,g.landing.transform(i%2?-4:4,i<2?1:4,0),2)')
change('if(!l||role<8&&role!==5&&!wilderness6.isInZone(l))return','if(!walk21.ground(l)||role<8&&role!==5&&!wilderness6.isInZone(l))return')
change('trader6={b:b,stuck:0}', 'trader6={b:b,stuck:0,site:a.event.town}')
change('if(trader6.site!==a.event.town){trader6.site=a.event.town;trader6.b.teleport(spot(hub[0]))}', '''if(trader6.site!==a.event.town){
  if(step5%12===0&&walk21.ground(spot(hub[0]))&&jump6(trader6.b,hub[0]))trader6.site=a.event.town
  return
 }''')
change('b.getProperties().getCombatPulse().stop();b.getWalkingQueue().reset();b.teleport(dest);return','b.getProperties().getCombatPulse().stop();b.getWalkingQueue().reset();move5(v,dest,1);return')
change('b.teleport(spot(a[(v.i+v.w.tasks)%a.length]));v.target=null;',"""if(!v.retry21&&['barrows','plunder','caves','clanwars','pyramid','mta'].indexOf(v.k)>=0){
  var entry=spot(a[(v.i+v.w.tasks)%a.length])
  if(walk21.ground(entry))b.teleport(entry)
 }
 v.retry21=false;v.target=null;""")
change(' reset5(v,30);return\n }\n v.next=step5+4'.replace('\n','\r\n') if ' reset5(v,30);return\r\n }\r\n v.next=step5+4' in s else ' reset5(v,30);return\n }\n v.next=step5+4',' v.retry21=true;reset5(v,30);return\n }\n v.next=step5+4')
