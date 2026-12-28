// Local POH chart readings, chapel performances and practice equipment.
;(function(){
 var IL=J('core.game.interaction.InteractionListeners'),api=J('core.api.ContentAPIKt'),F=J('kotlin.jvm.functions.Function2'),RM=J('core.game.world.map.RegionManager')
 var It=J('core.game.node.item.Item'),Task=J('core.game.system.task.Pulse'),Eq=J('core.game.container.impl.EquipmentContainer')
 var loan='decor15:kit',music='decor15:music',song=J('core.game.node.entity.player.link.music.MusicEntry')
 function near(p,o){
  if(!p||!o||!p.isActive()||p.isTeleporting()||!o.isActive())return false
  var h=p.getAttribute('poh_entry'),a=p.getLocation(),l=o.getLocation()
  return !!(h&&h.isInHouse(p)&&!h.isBuildingMode()&&a.getZ()===l.getZ()&&a.getDistance(l)<=4&&RM.getObject(l.getZ(),l.getX(),l.getY(),o.getId()))
 }
 function bind(id,op,action){
  if(IL.get(id,1,op))return
  var K=Java.extend(F,{invoke:function(p,o){if(o&&o.getId()===id&&near(p,o))action(p,o);return true}})
  IL.add(id,1,Java.to([op],'java.lang.String[]'),new K())
 }
 var readings=[
  ['The chart compares two ways to turn objects into coins.','Low alchemy uses three fire runes and a nature rune.','High alchemy uses five fire runes and a nature rune.'],
  ['The chart traces the paths of shooting stars.','Use a telescope to look for the next landing.','Bring a pickaxe to mine the fallen star.'],
  ['The chart shows a demon inside a circle of wards.','A band of silver runs around the circle.','The notes recommend Silverlight against demons.']
 ]
 ;[13662,13663,13664].forEach(function(id,k){
  bind(id,'study',function(p,o){api.sendDialogueLines(p,Java.to(readings[k],'java.lang.String[]'))})
 })
 ;[13214,13215,13216].forEach(function(id,k){
  bind(id,'play',function(p,o){
   var now=GW.getTicks()
   if(Number(p.getAttribute(music,0))>now)return
   if(k===2&&song.forId(76))p.getMusicPlayer().play(song.forId(76))
   else api.playAudio(p,[2225,2193,3137][k])
   p.setAttribute(music,now+4)
   p.sendMessage(['You set the windchimes ringing.','You ring the chapel bells.','You play Harmony on the organ.'][k])
  })
 })
 function release(p){
  var key=p.getAttribute(loan)
  if(!key)return
  var pack=p.getInventory(),eq=p.getEquipment(),changed=false
  String(key).split(',').forEach(function(num){
   var id=Number(num)
   if(pack.getAmount(id))pack.remove(new It(id),true)
   else if(eq.getAmount(id)&&eq.remove(new It(id),true))changed=true
  })
  p.removeAttribute(loan)
  if(changed)Eq.update(p)
 }
 function lend(p,h,ids){
  var inv=p.getInventory()
  if(inv.freeSlots()<ids.length){p.sendMessage('You need more inventory space.');return}
  if(p.getAttribute(loan)||ids.some(function(id){return inv.getAmount(id)||p.getEquipment().getAmount(id)})){p.sendMessage('You already have practice equipment.');return}
  var given=[]
  for(var n=0;n<ids.length;n++){
   if(!inv.add(new It(ids[n]),true)){given.forEach(function(i){inv.remove(new It(i),true)});return}
   given.push(ids[n])
  }
  var token=new java.lang.String(ids.join(','))
  p.setAttribute(loan,token)
  var Logout=Java.extend(J('kotlin.jvm.functions.Function1'),{invoke:function(player){release(player);return J('kotlin.Unit').INSTANCE}})
  api.registerLogoutListener(p,loan,new Logout())
  var Watch=Java.extend(Task,{pulse:function(){
   if(!p.getAttribute(loan)||String(p.getAttribute(loan))!==String(token))return true
   if(!p.isActive()||p.getAttribute('poh_entry')!==h||!h.isInHouse(p)||h.isBuildingMode()){release(p);return true}
   return false
  }})
  GW.getPulser().submit(new Watch(1))
  p.sendMessage('Drop the practice equipment to return it, or leave the house.')
 }
 var drop=IL.get('drop',0)
 if(drop)[7671,7673,7675,7676].forEach(function(id){
  if(IL.get(id,0,'drop'))return
  var Return=Java.extend(F,{invoke:function(p,item){
   var ids=p.getAttribute(loan)
   if(!ids||String(ids).split(',').indexOf(String(item.getId()))<0)return drop.invoke(p,item)
   release(p);p.sendMessage('You return your practice equipment.');return true
  }})
  IL.add(id,0,Java.to(['drop'],'java.lang.String[]'),new Return())
 })
 ;[13381,13382,13383].forEach(function(id,k){
  bind(id,'search',function(p,o){
   if(p.getAttribute(loan)){release(p);p.sendMessage('You return your practice equipment.');return}
   var labels=['Boxing gloves (first pair)','Boxing gloves (second pair)'],kits=[[7671],[7673]]
   if(k>0){labels.push('Wooden sword and shield');kits.push([7675,7676])}
   if(k>1){labels.push('Wooden sword only','Wooden shield only');kits.push([7675],[7676])}
   var d=p.getDialogueInterpreter(),house=p.getAttribute('poh_entry'),end=GW.getTicks()+100,used=false
   if(d.getDialogue()||d.getActions().size())return
   var A=Java.extend(J('core.game.dialogue.DialogueAction'),{handle:function(actor,b){
    if(used||actor!==p||b<2||b>kits.length+1||GW.getTicks()>end||!near(p,o)||p.getAttribute('poh_entry')!==house)return
    used=true;lend(p,house,kits[b-2])
   }})
   api.sendDialogueOptions(p,'Borrow practice equipment',Java.to(labels,'java.lang.String[]'))
   d.addAction(new A())
  })
 })
})()
