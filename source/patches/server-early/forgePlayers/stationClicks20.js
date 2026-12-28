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
 var sites=[[2782,2950,3451,0,[[2951,3451]],"A"],[2782,2950,3452,0,[[2951,3452]],"A"],[2783,1646,5364,0,[[1647,5364]],"A"],[2783,1648,5364,0,[[1648,5365]],"A"],[2783,1864,5539,0,[[1864,5540]],"A"],[2783,1864,5542,0,[[1864,5541]],"A"],[2783,1864,5544,0,[[1864,5543]],"A"],[2783,1904,5552,0,[[1904,5553]],"A"],[2783,1904,5554,0,[[1904,5553]],"A"],[2783,1938,4971,0,[[1938,4972]],"A"],[2783,1940,4971,0,[[1940,4972]],"A"],[2783,1942,4971,0,[[1942,4972]],"A"],[2783,1958,5341,0,[[1958,5340]],"A"],[2783,2394,3796,0,[[2394,3795]],"A"],[2783,2397,3805,0,[[2397,3804]],"A"],[2783,2551,3898,0,[[2551,3897]],"A"],[2783,2613,3078,0,[[2613,3079]],"A"],[2783,2613,3081,0,[[2613,3080]],"A"],[2783,2616,3081,0,[[2615,3081]],"A"],[2783,2635,3416,0,[[2636,3416]],"A"],[2783,2637,3418,0,[[2637,3417]],"A"],[2783,2639,3420,0,[[2639,3419]],"A"],[2783,2650,2658,0,[[2650,2659]],"A"],[2783,2650,3163,0,[[2650,3162]],"A"],[2783,2652,2658,0,[[2652,2659]],"A"],[2783,2652,3163,0,[[2652,3162]],"A"],[2783,2652,3165,0,[[2652,3164]],"A"],[2783,2671,4388,0,[[2671,4387]],"A"],[2783,2712,3495,0,[[2712,3494]],"A"],[2783,2713,3492,0,[[2713,3493]],"A"],[2783,2714,3495,0,[[2713,3495]],"A"],[2783,2790,3101,0,[[2790,3100]],"A"],[2783,2918,3573,0,[[2918,3574]],"A"],[2783,2991,3688,0,[[2991,3687]],"A"],[2783,2999,3144,0,[[2999,3145]],"A"],[2783,3012,9811,0,[[3012,9812]],"A"],[2783,3012,9814,0,[[3012,9813]],"A"],[2783,3062,3952,0,[[3062,3951]],"A"],[2783,3075,9497,0,[[3075,9496]],"A"],[2783,3075,9499,0,[[3075,9498]],"A"],[2783,3083,9497,0,[[3083,9498]],"A"],[2783,3083,9499,0,[[3083,9498]],"A"],[2783,3112,9689,0,[[3112,9688]],"A"],[2783,3188,3421,0,[[3188,3422]],"A"],[2783,3188,3424,0,[[3188,3423]],"A"],[2783,3188,3426,0,[[3188,3425]],"A"],[2783,3228,3434,0,[[3228,3435]],"A"],[2783,3228,3436,0,[[3228,3435]],"A"],[2783,3246,3404,0,[[3247,3404]],"A"],[2783,3248,3404,0,[[3248,3405]],"A"],[2783,3409,2921,0,[[3408,2921]],"A"],[4304,2616,3666,0,[[2618,3666]],"F"],[4306,2620,3661,0,[[2620,3660]],"A"],[4306,2620,3663,0,[[2620,3662]],"A"],[4306,2620,3665,0,[[2620,3664]],"A"],[6150,2828,10201,0,[[2828,10200]],"A"],[6150,2869,10202,0,[[2869,10201]],"A"],[6189,2873,10211,0,[[2873,10210]],"F"],[11666,2376,5681,0,[[2378,5683]],"F"],[11666,2601,3309,0,[[2603,3310]],"F"],[11666,2834,3351,0,[[2833,3352]],"F"],[11666,2856,2967,0,[[2857,2966]],"F"],[11666,2921,4289,0,[[2923,4289]],"F"],[11666,2976,3368,0,[[2975,3369]],"F"],[11666,3208,3739,0,[[3210,3739]],"F"],[11666,3272,3185,0,[[3274,3186]],"F"],[11666,3688,3478,0,[[3687,3479]],"F"],[12100,2399,4472,0,[[2401,4473]],"F"],[14921,2342,3678,0,[[2342,3677]],"F"],[22725,2710,5273,0,[[2710,5272]],"A"],[26814,3108,3500,0,[[3107,3500]],"F"],[26822,2498,3332,0,[[2499,3332]],"A"],[26822,2501,3330,0,[[2500,3330]],"A"],[36956,3226,3256,0,[[3227,3255]],"F"],[37622,3180,4946,0,[[3180,4945]],"A"],[37622,3180,4948,0,[[3180,4947]],"A"],[37622,3180,4950,0,[[3180,4949]],"A"],[37651,2330,5752,0,[[2331,5751]],"F"]]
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
