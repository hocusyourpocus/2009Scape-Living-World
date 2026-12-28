// A local investigation on the V5 map. All handlers defer to the previous action outside the case.
;(function(){
 'use strict'
 var K='THE_HAND_IN_THE_SAND', IL=J('core.game.interaction.InteractionListeners'), API=J('core.api.ContentAPIKt'),R=J('core.game.world.map.RegionManager')
 var F2=J('kotlin.jvm.functions.Function2'), F3=J('kotlin.jvm.functions.Function3'), Until='hand12:until', Day='/save:hand12-day'
 var home=[2549,3100],inn=[2551,3079],guild=[2588,3088],bell=[2598,3085],office=[2789,3175],shop=[3011,3257],isle=[2815,3344]
 function stage(p){return stageQuest12(p,K)}
 function next(p,n){return advanceQuest12(p,K,n)}
 function say(p,s){msg6(p,s)}
 function loc(n,a,r){var l=n.getLocation();return l.getZ()===0&&Math.abs(l.getX()-a[0])<=r&&Math.abs(l.getY()-a[1])<=r}
 function near(p,n,r){var l=n.getLocation();return loc(p,[l.getX(),l.getY()],r)&&!p.isTeleporting()}
 function bag(p,id,n){return p.getInventory().getAmount(id)>=(n||1)}
 function bank(p,id){return p.getBank().getAmount(id)>0}
 function missing(p,id){return !bag(p,id)&&!bank(p,id)}
 function notice(p,id){say(p,bank(p,id)?'That is in your bank. Bring it with you.':'Bring '+new Item(id,1).getName()+' with you.')}
 function swap(p,remove,give){
  var inv=p.getInventory(),taken=[],added=[]
  for(var i=0;i<remove.length;i++){
   var a=remove[i]
   if(!bag(p,a[0],a[1])){notice(p,a[0]);return false}
  }
  function undo(){
   added.reverse().forEach(function(a){inv.remove(new Item(a[0],a[1]))})
   taken.forEach(function(a){inv.add(new Item(a[0],a[1]),false)})
   say(p,'There is no room. Please clear some space and try again.');return false
  }
  for(var j=0;j<remove.length;j++){
   var b=remove[j]
   if(!inv.remove(new Item(b[0],b[1])))return undo()
   taken.push(b)
  }
  for(var k=0;k<give.length;k++){
   var id=give[k],old=inv.getAmount(id),ok=inv.add(new Item(id,1),false),d=inv.getAmount(id)-old
   if(d>0)added.push([id,d])
   if(!ok||d!==1)return undo()
  }
  return true
 }
 function trade(p,take,give,n,line){
  if(n<=stage(p)||!swap(p,take,give))return
  if(!next(p,n))throw Error('Hand in the Sand stage '+n)
  say(p,line)
 }
 function replace(p,id){if(!missing(p,id)){notice(p,id);return}
  if(swap(p,[],[id]))say(p,'Recovered: '+new Item(id,1).getName()+'. Keep it safe.')}
 function field(name){var f=IL.class.getDeclaredField(name);f.setAccessible(true);return f.get(null)}
 var actions=field('listeners'),pairs=field('useWithListeners')
 function action(id,t,o,fn){
  var key=id+':'+t+':'+o,old=actions.get(key)
  actions.put(key,new (Java.extend(F2,{invoke:function(p,n){
   var fallback=function(){var f=old||IL.get(o,t);return f?f.invoke(p,n):false}
   try{if(fn(p,n,fallback)===true)return true}catch(e){err2('hand12.'+id,e);return true}
   return fallback()
  }}))())
 }
 function use(a,b,t,fn){
  var key=a+':'+b+':'+t,old=pairs.get(key)
  pairs.put(key,new (Java.extend(F3,{invoke:function(p,u,v){
   try{if(bag(p,a)&&(t!==0||bag(p,b))&&fn(p,u,v))return true}catch(e){err2('hand12.use',e);return true}
   return old?old.invoke(p,u,v):false
  }}))())
 }
 function eligible(p){var sk=p.getSkills();return sk.getStaticLevel(12)>=49&&sk.getStaticLevel(17)>=17}
 var hint={0:'Find Bert in north-west Yanille. I need 49 Crafting and 17 Thieving.',
  10:'Show the hand to the Guard Captain in the Dragon Inn. Bring a beer.',
  15:'Ring the bell outside Yanille Wizards Guild and show the hand to Zavistic.',
  20:'Ask Bert who pays him to fill the sandpit.',
  25:'Visit Sandy in his office in Brimhaven, south of the restaurant.',
  30:'Search the desk in Sandy\'s office. His pocket might also hold a clue.',
  35:'Use one rota on the other or read them with both copies in my pack.',
  40:'Show both schedules to Bert in Yanille.',
  45:'Ask Zavistic about the magic scroll at the guild bell.',
  50:'Take an empty vial to Betty in Port Sarim. I will need berries and a lantern lens.',
  51:'Use redberries on the bottled water.',
  52:'Use white berries on the redberry juice.',
  53:'Use the pink dye on an unnoted lantern lens.',
  54:'Ask Betty how the rose-tinted lens works.',
  55:'Open the shop door. Stand just inside and use the lens on Betty\'s counter.',
  60:'Give Betty some loose sand pickpocketed from Sandy, not a bucket of sand.',
  65:'Distract Sandy, then quickly use the truth serum on his coffee mug.',
  70:'Activate the magical orb near Sandy while he is under the serum\'s influence.',
  75:'Use the active orb to interview Sandy about the shifts.',
  80:'Ask Sandy what happened to Clarence. Keep the active orb with me.',
  85:'Give Zavistic the recorded confession at the guild bell.',
  88:'Bring Zavistic five earth runes and one bucket of sand.',
  90:'Find Mazion by the Entrana sandpit. Leave weapons and armour behind.',
  95:'Return to Zavistic with the remains from Entrana.',
  100:'The case is closed. Bert can deliver 84 buckets of sand to my bank each day.'}
 function distracted(p){return Number(p.getAttribute(Until)||0)>GW.getTicks()}
 function sync(p,s){
  API.setVarbit(p,1535,s===100?2:s===65&&distracted(p)?1:0,true)
  API.setVarbit(p,1536,s>=70?1:0,true)
  if(s>=54&&s<=60)API.setVarbit(p,1537,s===55?1:0,true)
 }
 registerQuest12({key:K,qp:1,config:[635,1527,0,1,160],eligible:eligible,icon:6945,xp:[[17,1000],[12,9000]],
  rewards:['1,000 Thieving XP','9,000 Crafting XP','Daily sand deliveries from Bert'],
  updateVarps:sync,journal:function(p,s){
   var lines=[hint[s]||'Check my last lead in Yanille.']
   if(s>=15)lines.push('The Guard Captain inspected the hand.')
   if(s>=35&&s<60)lines.push('Loose sand from Sandy will help Betty with her work.')
   if(s>=45)lines.push('Someone altered Bert\'s shifts and tampered with his memory.')
   if(s>=85)lines.push('Sandy admitted his part in Clarence\'s death.')
   if(s>=50&&s<86)lines.push('Zavistic can replace a lost orb. Betty can replace lost mixtures.')
   return lines
  }})
 function daily(p){
  var day=String(Math.floor(java.lang.System.currentTimeMillis()/86400000))
  if(String(p.getAttribute(Day)||'')===day){say(p,'Bert: Your order is already on today\'s ledger. Try again after midnight UTC.');return}
  var b=p.getBank(),old=b.getAmount(1783)
  if(old>2147483647-84){say(p,'Bert: Your bank cannot hold another delivery.');return}
  var ok=b.add(new Item(1783,84),false),d=b.getAmount(1783)-old
  if(!ok||d!==84){
   if(d>0)b.remove(new Item(1783,d))
   say(p,'Bert: No room at the bank. I will keep the shipment here for you.');return
  }
  p.setAttribute(Day,new java.lang.String(day));say(p,'Bert: All 84 buckets are in your bank. No spillage this time!')
 }
 function options(id,t,op,site,radius,build){
  action(id,t,op,function(p,n,old){
   var s=stage(p),rows=build(p,s)
   if(!rows||!rows.length||!loc(n,site,radius))return false
   if(!near(p,n,4))return true
   var labels=rows.map(function(a){return a[0]});labels.push(op==='ring'?'Ring about something else':'Something else')
   if(!menu9(p,'The Hand in the Sand',labels,function(i){
    if(!near(p,n,4)||!loc(n,site,radius)||stage(p)!==s)return
    if(i===rows.length){old();return}
    if(rows[i])rows[i][1]()
   }))say(p,'Finish your current dialogue first.')
   return true
  })
 }
 function npc(id,site,build){options(id,2,'talk-to',site,9,build)}
 function one(label,fn){return [[label,fn]]}
 npc(3108,home,function(p,s){
  if(s===0)return one('Investigate the hand Bert found',function(){
   if(!eligible(p)){say(p,hint[0]);return}
   trade(p,[],[6945],10,'Bert: I found this in the sand. Please take it to the Captain at the Dragon Inn before I get the blame.')
  })
  if(s===10&&missing(p,6945))return one('Recover the hand',function(){replace(p,6945)})
  if(s===20)return one('Ask about the sand deliveries',function(){trade(p,[],[6947],25,'Bert: Sandy runs the firm from Brimhaven. Take my copy of the shifts. He keeps the originals.')})
  if(s>=25&&s<=40&&missing(p,6947))return one('Ask for another rota',function(){replace(p,6947)})
  if(s===40)return one('Compare the two shifts with Bert',function(){trade(p,[[6947,1],[6948,1]],[6949],45,'Bert: Extra hours? I remember nothing about that! This odd scroll came with my last pay. Ask the wizards.')})
  if(s===45&&missing(p,6949))return one('Recover the scroll',function(){replace(p,6949)})
  if(s===100)return one('Request today\'s 84 buckets of sand',function(){daily(p)})
 })
 npc(3109,inn,function(p,s){
  if(s===10)return one('Report the hand and offer a beer',function(){
   if(!bag(p,1917)){say(p,'Captain: I need a beer before I can face this. Try the bartender.');return}
   trade(p,[[6945,1],[1917,1]],[6946],15,'Captain: Whoops. That was my beer! There is a wizard\'s mark under the sand. Ring the guild bell.')
  })
  if(s===15&&missing(p,6946))return one('Recover the evidence',function(){replace(p,6946)})
 })
 function wizard(p,s){
  if(s===15)return one('Ask Zavistic to identify the hand',function(){trade(p,[[6946,1]],[],20,'Zavistic: This is my apprentice Clarence\'s hand. He has vanished. Find out who employs Bert.')})
  if(s===45)return one('Show the scroll to Zavistic',function(){trade(p,[[6949,1]],[6950],50,'Zavistic: A memory charm! Record Sandy using this orb. Betty in Port Sarim can brew a truth serum. I can send you there for a spare vial.')})
  if(s>=50&&s<=85){
   var rows=[]
   if(missing(p,6950)&&missing(p,6951))rows.push(['Replace the recording orb',function(){replace(p,s>=75?6951:6950)}])
   if(s===50)rows.push(['Travel to Betty for one spare vial',function(){
    if(!bag(p,229,2)){say(p,'Zavistic: Keep one vial for Betty and give me the spare.');return}
    if(!p.inCombat()&&swap(p,[[229,1]],[]))p.teleport(new L(3018,3259,0))
   }])
   if(s===85)rows.push(['Hand over the recorded confession',function(){trade(p,[[6951,1]],[],88,'Zavistic: Enough to arrest Sandy. Bring me five earth runes and a bucket of sand. I have a plan for Bert.') }])
   return rows
  }
  if(s===88)return one('Supply the runes and sand',function(){
   trade(p,[[557,5],[1783,1]],[],90,'Zavistic: The pit now refills by magic. Our searchers have a lead on Entrana. Find Mazion near the sandpit.')
  })
  if(s===95)return one('Return the remains to Zavistic',function(){
   trade(p,[[6957,1]],[],100,'Zavistic: It is Clarence. His family can finally lay him to rest. Sandy will answer for this. Bert has a standing delivery for you.')
  })
 }
 npc(2059,guild,wizard);options(6847,1,'ring',bell,0,wizard)
 function distract(p){
  var now=GW.getTicks(),limit=now+20
  if(distracted(p)){say(p,'Hurry! Use the serum on the coffee while Sandy is looking away.');return}
  if(Math.random()<0.30){say(p,'Sandy: I am staying right here. Try a different story.');return}
  p.setAttribute(Until,java.lang.Integer.valueOf(limit));sync(p,65)
  say(p,'Sandy turns away. Quickly use the serum on his coffee mug!')
  var Reset=Java.extend(Pulse,{pulse:function(){
   if(p.isActive()&&Number(p.getAttribute(Until)||0)===limit){
    p.removeAttribute(Until);sync(p,stage(p))
   }
   return true
  }})
  GW.getPulser().submit(new Reset(20))
 }
 function sandy(p,s){
  if(s===25)return one('Ask about Bert\'s hours',function(){trade(p,[],[],30,'Sandy: My staff are paid exactly what I owe them. Those records in my desk are private!')})
  if(s===65){
   if(!bag(p,6952))return one('Look for the serum',function(){say(p,'Return to Betty in Port Sarim for the serum, or check your bank.')})
   return [['A ship is unloading sand for free!',function(){distract(p)}],['There is a tax inspector outside!',function(){distract(p)}],['Is that a wizard at the window?',function(){distract(p)}]]
  }
  if(s===70)return one('Prepare to question Sandy',function(){say(p,hint[70])})
  if(s===75||s===80)return one(s===75?'Why did Bert work longer shifts?':'What happened to Clarence?',function(){
   if(!bag(p,6951)){notice(p,6951);return}
   trade(p,[],[],s===75?80:85,s===75?'Sandy: I paid a wizard to erase his memory. No overtime pay, no questions. Then Clarence caught me.':'Sandy: Clarence threatened to report me. I killed him and hid him in the shipments. Wait, is that orb recording?')
  })
 }
 ;[3110,3111,3112,3113].forEach(function(id){
  npc(id,office,sandy)
  action(id,2,'pickpocket',function(p,n){
   var s=stage(p)
   if(s<30||s>65||!loc(n,office,4))return false
   if(!near(p,n,2))return true
   if(p.getSkills().getStaticLevel(17)<17){say(p,'You need 17 Thieving.');return true}
   if(!missing(p,6958)||!missing(p,6952)){say(p,'You already have Sandy\'s sample or the serum.');return true}
   if(swap(p,[],[6958]))say(p,'A little sand clings to the lining of Sandy\'s pocket. You save it for later.')
   return true
  })
 })
 action(10805,1,'search',function(p,n){
  var s=stage(p)
  if(s<25||s>40||!loc(n,[2788,3174],0))return false
  if(!near(p,n,3))return true
  if(s===25)say(p,'Ask Sandy about the shifts first.')
  else if(s===30)trade(p,[],[6948],35,'A rota is tucked under the blotter. Compare it with Bert\'s copy.')
  else if(missing(p,6948))replace(p,6948)
  else say(p,'You already found the rota. Check your bank if it is missing.')
  return true
 })
 function compare(p){
  if(stage(p)!==35)return false
  if(!bag(p,6947)||!bag(p,6948)){say(p,'You need both rotas in your inventory.');return true}
  trade(p,[],[],40,'The wages match, but Sandy added hours to the shifts last week. Show the discrepancy to Bert.');return true
 }
 ;[6947,6948].forEach(function(id){
  action(id,0,'read',function(p){
   if(!bag(p,id)||stage(p)<25||stage(p)>40)return false
   say(p,id===6947?'Bert\'s copy shows the ordinary shifts.':'Sandy\'s copy shows lengthened shifts at the old rate.')
   if(stage(p)===35)compare(p)
   return true
  })
 })
 use(6947,6948,0,compare);use(6948,6947,0,compare)
 function emptyLab(p){return [6953,6954,6955,6956].every(function(id){return missing(p,id)})}
 npc(583,shop,function(p,s){
  if(s===50)return one('Ask Betty to make a truth serum',function(){
   trade(p,[[229,1]],[6953],51,'Betty: We need rose light. Stir redberries into this water, add white berries, then stain a lantern lens with the dye.')
  })
  if(s>=51&&s<=55){
   if(emptyLab(p))return one('Restart the mixture with a new vial',function(){
    if(emptyLab(p)&&swap(p,[[229,1]],[6953]))say(p,'Betty: Redberries first, then white berries. Use the dye on a lantern lens.')
   })
   if(s===54&&bag(p,6956))return one('Show Betty the tinted lens',function(){trade(p,[],[],55,'Betty: Open my shop door. Stand just inside it and shine the lens at the counter. Keep that beam on the bottle.')})
   return one('Ask about the mixture',function(){say(p,hint[s])})
  }
  if(s===60||s===65&&missing(p,6952))return one('Give Betty a sample from Sandy',function(){
   if(!bag(p,6958)){say(p,hint[60]);return}
   if(!missing(p,6952))return
   if(swap(p,[[6958,1]],[6952])){
    if(s===60)next(p,65)
    say(p,'Betty: The sand binds this batch to Sandy. Distract him and slip it into his coffee.')
   }
  })
 })
 function combine(a,b,id,min,line){
  function mix(p){
   var s=stage(p)
   if(s<min||s>55)return false
   if(!missing(p,id)){say(p,'You have already made that. Check your bank.');return true}
   if(swap(p,[[a,1],[b,1]],[id])){
    if(s===min)next(p,min+1)
    say(p,line)
   }
   return true
  }
  use(a,b,0,mix);use(b,a,0,mix)
 }
 combine(6953,1951,6954,51,'The berries tint the water red. Add white berries next.')
 combine(6954,239,6955,52,'A cloudy pink dye settles. Use it on a lantern lens.')
 combine(6955,4542,6956,53,'The stained lens turns the sunlight pink. Show it to Betty.')
 var counter=[3013,3258],door=[3017,3259]
 if(!IL.getOverride(1,6956))IL.addDestOverride(1,6956,new (Java.extend(F2,{invoke:function(p,target){
  if(stage(p)===55&&target&&loc(target,counter,0)&&loc(p,shop,9))return new L(3017,3259,0)
  return p.getLocation()
 }}))())
 ;[10812,10813,9516,41354,41355].forEach(function(id){
  use(6956,id,1,function(p,a,o){
   if(!loc(o,counter,0)||stage(p)!==55)return false
   var d=R.getObject(0,door[0],door[1],0)
   if(!loc(p,door,0)||d&&d.getId()===40108){say(p,hint[55]);return true}
   trade(p,[[6956,1]],[],60,'Pink light fills Betty\'s vial. The hot lens fractures. Betty needs a personal sample from Sandy.');return true
  })
 })
 ;[10806,10807].forEach(function(id){
  use(6952,id,1,function(p,a,o){
   if(stage(p)!==65||!loc(o,[2789,3176],0))return false
   if(!near(p,o,2)||!distracted(p)){say(p,'Sandy is watching the mug. Distract him first.');return true}
   p.removeAttribute(Until)
   trade(p,[[6952,1]],[],70,'Sandy returns to his desk and drinks the coffee. Activate the orb now.');return true
  })
 })
 action(6950,0,'activate',function(p){
  if(!bag(p,6950)||stage(p)<50||stage(p)>70)return false
  if(!loc(p,office,4)||stage(p)!==70){say(p,'Wait until Sandy has drunk the serum and stay near his desk.');return true}
  trade(p,[[6950,1]],[6951],75,'The orb pulses softly. Ask Sandy about Bert\'s shifts, then about Clarence.');return true
 })
 npc(3114,isle,function(p,s){
  if(s===90)return one('Ask about the Entrana sandpit',function(){trade(p,[],[6957],95,'Mazion: These remains were buried in the last load from Brimhaven. Please take them back to the guild.')})
  if(s===95&&missing(p,6957))return one('Recover the remains',function(){replace(p,6957)})
 })
})()

