// Supplement a player's match only. Do not change the configured Wilderness population.
;(function(){
 var nativeStart=start9,nativeClose=close9
 function drop(v){
  if(!v||!v.local13||v.released13)return
  v.released13=true
  if(AI.get(v.b.getUid())===v.b)AI.deregister(v.b.getUid())
 }
 function fill(k,p,team,extras){
  var need=k==='Fog'?1:9
  while(team.length<need){
   var n=team.length,l=p.getLocation(),b=new AI(l)
   var v={b:b,type:n%3,home:l,role:9,site:[k,l.getX(),l.getY(),9,85],local13:true}
   extras.push(v)
   if(!activeWorker(v))throw Error('Guest opponent unavailable')
   b.setAttribute('tutorial:complete',java.lang.Boolean.TRUE)
   b.getInventory().clear();b.getEquipment().clear()
   var s=b.getSkills()
   for(var i=0;i<7;i++){var lv=76+(n*7+i*5)%21;s.setStaticLevel(i,lv);s.setLevel(i,lv)}
   s.setLifepoints(s.getStaticLevel(3));s.updateCombatLevel()
   if(k==='Fog'){
    v.type=floor(Math.random()*3)
    equip2(b,4,[1127,2501,577][v.type]);equip2(b,7,[1079,2495,1011][v.type])
    equip2(b,10,1061)
   }
   b.getEquipment().refresh();b.getAppearance().sync()
   team.push(v)
  }
 }
 close9=function(g,why){
  try{return nativeClose(g,why)}
  finally{if(g&&g.extra13)g.extra13.forEach(drop)}
 }
 start9=function(k,p){
  if(!p||(k!=='Fog'&&k!=='Clay'))return nativeStart(k,p)
  var fog=k==='Fog',target=fog?1:9
  if(guest8||riskPlayer8||!idle6(p)||!nearLobby9(k,p)||p.getLocks().isInteractionLocked()||p.getExtension(BH7.class)){
   msg6(p,'Finish other activities and stand by the entrance.');return
  }
  if(!fog&&(p.getInventory().freeSlots()!==28||Java.from(p.getEquipment().toArray()).some(Boolean)||p.getFamiliarManager().hasFamiliar())){
   msg6(p,'Bank inventory and equipment and dismiss followers before joining Stealing Creation.');return
  }
  var extra=[],g=null
  try{
   if(!fog&&!field9)makeField9()
   if(matches8[k])close9(matches8[k],'New match requested.')
   var bots=squad8(k).filter(function(v){return !v.b.inCombat()&&!rosters9.containsKey(v.b)}).slice(0,target)
   fill(k,p,bots,extra)
   g={nine:true,key:k,guest:p,list:[],start:step5+8,done:false,round:0,extra13:extra}
   matches8[k]=g;watch6(p);guest8=g;member9(g,null,p);p.setAttribute('/save:wild-match9',new java.lang.String(k))
   bots.forEach(function(v){member9(g,v)})
   if(fog)round9(g);else beginClay9(g)
  }catch(e){
   try{if(g)close9(g,'The round could not start.');else msg6(p,'No match is available yet. Please try the entrance again.')}
   finally{extra.forEach(drop)}
   err2('guest match',e)
  }
 }
})()

