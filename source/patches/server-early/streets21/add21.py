block('var Br5=J(', 'var Vines5=J(',script('../course21/brim21.js'))
change('spot(a[(i*3)%a.length])',"""k==='brim'?new L(2804+i%3,9589+2*(floor(i/3)%2),3):
 k==='garden'?new L(2908+i%5,5475+floor(i/5)%3,0):
 k==='clues'?spot(maps21[i%maps21.length][1]):spot(a[(i*3)%a.length])""")
block('acts5.garden=function(v){',' if(v.phase===2){\r\n if(!move5(v,l,1))return' if ' if(v.phase===2){\r\n if(!move5(v,l,1))return' in s else ' if(v.phase===2){\n if(!move5(v,l,1))return',"""var gates21=[[2910,5480,0,21687],[2920,5473,0,21753],[2913,5463,0,21731],[2903,5470,0,21709]]
var pickGate21=new (J(M5+'sorceress.SorceressGardenObject'))()
acts5.garden=function(v){
 var b=v.b,season=(v.i+v.w.tasks)%4,l=spot(trees5[season]),g=gates21[season]
 if(!v.phase||v.phase===1){
  if(!move5(v,spot(g),0))return
  var gate=RM2.getObject(0,g[0],g[1],g[3])
  if(!gate||!gate.isActive()||b.getLocks().isInteractionLocked())return
  if(pickGate21.handle(b,gate,'pick-lock'))stage5(v,2,8)
  return
 }
 var h=b.getLocation()
 if(v.phase===2&&h.getX()>=2903&&h.getX()<=2920&&h.getY()>=5463&&h.getY()<=5480){stage5(v,1,8);return}""")
change('acts5.clues=function(v){',"""var maps21=[[2786,[3074,3416,0]],[2788,[3185,3403,0]],[2790,[2958,3380,0]],[2805,[2656,3277,0]]]
acts5.clues=function(v){
 var trip=maps21[v.i%maps21.length]""")
change("if(!clues5.length)return", """if(!clues5.length)return
 if(v.phase===3){if(move5(v,spot(trip[1]),0))stage5(v,0,45);return}""")
change("v.map=choose(clues5);v.trail=new Trail5(b);","v.map=clues5.filter(function(m){return m.getClueId()===trip[0]})[0];if(!v.map)return;v.trail=new Trail5(b);")
change("shift5(v,c.getLocation().transform(3,0,0));stage5(v,2,16);return","stage5(v,2,8);return")
change("if(!move5(v,v.map.getLocation(),1))return","if(!move5(v,v.map.getLocation(),0))return")
change("v.trail.clearTrail();reset5(v,75);return","v.trail.clearTrail();stage5(v,3,12);return")
change("use5(b,2714);v.map=choose(clues5);v.trail.setClue(v.map);","use5(b,2714);v.trail.setClue(v.map);")
change("}else{v.w.failed++;reset5(v,60)}","}else{v.w.failed++;stage5(v,3,16)}")

