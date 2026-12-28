// Load after GW.prompt(false) in the normal Harness. Requires an advance(n) helper that ticks artificial players.
;(function(){
 var J=Java.type,AI=J('core.game.bots.AIPlayer'),L=J('core.game.world.map.Location')
 var RM=J('core.game.world.map.RegionManager'),PP=J('core.net.packet.PacketProcessor'),SW=J('core.net.packet.in.Packet$UseWithScenery'),SA=J('core.net.packet.in.Packet$SceneryAction'),I=J('core.game.node.item.Item')
 var M=PP.class.getDeclaredMethod('process',Java.to([J('core.net.packet.in.Packet').class],'java.lang.Class[]'));M.setAccessible(true)
 var af=J('core.game.node.entity.player.Player').class.getDeclaredField('artificial');af.setAccessible(true)
 var Diary=J('core.game.node.entity.player.link.diary.DiaryType'),qs=J('content.data.Quests')
 function packet(q){M.invoke(PP.INSTANCE,Java.to([q],'java.lang.Object[]'))}
 function actor(x,y,z){
  var p=new AI(new L(x,y,z||0));p.setAttribute('tutorial:complete',true);p.setAttribute('tutorial:stage',1000);p.getSkills().setLifepoints(95);p.getSkills().setStaticLevel(13,99);p.getSkills().setLevel(13,99);p.getInventory().clear()
  var bag=p.getInventory();bag.add(new I(2353,1));bag.add(new I(2347,1));bag.add(new I(436,1));bag.add(new I(438,1));p.tick();p.reset();af.setBoolean(p,false);return p
 }
 function ui(p){var u=p.getInterfaceManager().getOpened();return u?u.getId():-1}
 function box(p){var c=p.getInterfaceManager().getChatbox();return c?c.getId():-1}
 var sites=PLACEHOLDER
 var out=new java.io.PrintWriter('../forge-interfaces.csv','UTF-8')
 out.println('id,x,y,z,action,eligibility,approach_x,approach_y,final_x,final_y,interface,chatbox,result')
 var totals={},seen=0,wrong=[]
 function test(r,mode,access){
  var id=r[0],ox=r[1],oy=r[2],z=r[3],allowed=access==='allowed',locked=access==='locked',label=mode===-1?'steel bar':mode===-2?'copper ore':'smelt'
  var coord=r[4][0],p=actor(coord[0],coord[1],z),result='FAILED'
  try{
   if(id===4304||id===4306||id===2782){
    var q=id===2782?qs.DORICS_QUEST:qs.THE_FREMENNIK_TRIALS
    var qr=p.getQuestRepository();qr.setStage(qr.getQuest(q),allowed?100:0)
    if(qr.isComplete(q)!==allowed)throw Error('cannot prepare quest '+q)
   }
   if(id===26814){
    var diary=p.getAchievementDiaryManager().getDiary(Diary.VARROCK),tasks=diary.getTaskCompleted()[0]
    for(var j=0;j<tasks.length;j++)tasks[j]=allowed
    if(diary.isComplete(0)!==allowed)throw Error('cannot prepare diary')
   }
   packet(mode<0?new SW(p,mode===-1?2353:436,mode===-1?0:2,id,ox,oy):new SA(p,mode,id,ox,oy))
   for(var i=0;i<16;i++){
    advance(1);p.tick();p.reset()
    if(ui(p)>0||box(p)!==137||i>2&&!p.getWalkingQueue().hasPath())break
   }
   var b=box(p),u=ui(p),l=p.getLocation()
   if(locked){
    if((id===2782?b===210:b===137)&&u===-1&&p.getInventory().getAmount(2353)===1&&p.getInventory().getAmount(436)===1)result='restricted'
   } else if(mode===-1?u===300:b===311)result='opened'
   var row=[id,ox,oy,z,label,access,coord[0],coord[1],l.getX(),l.getY(),u,b,result].join(',')
   out.println(row);out.flush();seen++;totals[result]=(totals[result]||0)+1
   if(result==='FAILED'){wrong.push(row);print('FORGE FAILURE',row)}
   if(access!=='normal')print('FORGE GATE',row)
  }finally{af.setBoolean(p,true);AI.deregister(p.getUid())}
 }
 try{
  for each(var r in sites){
   var id=r[0],gate=id===2782||id===4304||id===4306||id===26814
   var modes=r[5]==='A'?[-1]:[1,-2]
   for each(var mode in modes){
    if(gate)test(r,mode,'locked')
    test(r,mode,gate?'allowed':'normal')
   }
  }
  print('FORGE SUMMARY',sites.length,seen,JSON.stringify(totals))
 }finally{out.close()}
})()
