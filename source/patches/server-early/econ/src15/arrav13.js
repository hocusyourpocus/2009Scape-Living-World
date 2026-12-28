// Charlie introduces a local counterpart only once a gang has assigned
// the player a job. Keep the native chests, curator and king in charge.
;(function(){
 var Gang=J('content.region.misthalin.varrock.quest.shieldofarrav.ShieldofArrav'),N=641,K=J('content.data.Quests').SHIELD_OF_ARRAV,I=J('core.game.node.item.Item')
 var old=IL6.get(N,2,'talk-to'),generic=IL6.get('talk-to',2)
 function callOld(p,n){
  var f=old||generic
  if(f)return f.invoke(p,n)
  p.getDialogueInterpreter().open(N,Java.to([n],'java.lang.Object[]'))
  return true
 }
 function here(p,n){return p&&n&&n.getId()===N&&p.isActive()&&n.isActive()&&!p.inCombat()&&!p.isTeleporting()&&distance(p,n)<=4}
 function owned(p,id){return p.getInventory().getAmount(id)>0||p.getBank().getAmount(id)>0}
 function say(p,s){msg6(p,'Charlie: '+s)}
 function action(p,n){
  var q=p.getQuestRepository().getQuest(K),stage=q.getStage(p),inv=p.getInventory()
  var key=stage===60&&Gang.isBlackArmMission(p)&&!Gang.isPhoenixMission(p)
  if(!here(p,n)||(!key&&(stage!==70||Gang.isBlackArm(p)===Gang.isPhoenix(p))))return callOld(p,n)
  var line=key?'Borrow a Phoenix weapon store key.':'Trade a spare half-certificate.'
  if(!menu9(p,'Shield of Arrav - local partner',[line,'How does this work?','Talk to Charlie as usual.','Leave.'],function(i){
   if(!here(p,n)||q.getStage(p)!==stage)return
   if(i===2){callOld(p,n);return}
   if(i===1){say(p,key?'A contact can lend a key. Raid the Phoenix store east of here for two crossbows and take them to Katrine.':'Take your shield half to the museum curator. Bring me both copies of your half-certificate. I can trade your spare for the other half.');return}
   if(i!==0)return
   if(key){
    if(!Gang.isBlackArmMission(p)||Gang.isPhoenixMission(p))return
    if(owned(p,759)){say(p,'Check your bag or bank for the key.');return}
    if(inv.getAmount(767)>=2){say(p,'You already have two crossbows. Take them to Katrine.');return}
    if(!inv.add(new I(759,1),false)){say(p,'Make room for the key.');return}
    say(p,'Take this key to the Phoenix store to the east. Bring the two crossbows to Katrine.')
    return
   }
   if(Gang.isBlackArm(p)===Gang.isPhoenix(p))return
   var give=Gang.isBlackArm(p)?11174:11173,receive=give===11174?11173:11174
   if(owned(p,769)||owned(p,receive)||p.getAttribute('arrav13-exchanged',java.lang.Boolean.FALSE)){
    say(p,'You already have a partner exchange. Join the two different halves and take the certificate to King Roald.');return}
   if(inv.getAmount(give)<2){say(p,'Bring both matching half-certificates from the curator. I can swap the spare for the other half.');return}
   if(!inv.remove(new I(give,1)))return
   if(!inv.add(new I(receive,1),false)){inv.add(new I(give,1),false);say(p,'Make space in your bag first.');return}
   p.setAttribute('/save:arrav13-exchanged',java.lang.Boolean.TRUE)
   say(p,'All yours! Use the two halves on each other. Show the certificate to King Roald.')
  }))return callOld(p,n)
  return true
 }
 var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){try{return action(p,n)}catch(e){err2('Arrav partner',e);return true}}})
 if(old){
  var registry=field5(IL6,'listeners').get(IL6.INSTANCE),k='641:2:talk-to'
  if(registry.get(k)===old)registry.put(k,new F())
 }else IL6.add(N,2,Java.to(['talk-to'],'java.lang.String[]'),new F())
})()
