// Making History. Original dialogue for the V5 singleplayer map.
// The three inquiries are independent. Encode the three progress counters
// in the saved quest stage to preserve order independence and reloads.
;(function(){
 var K='MAKING_HISTORY',I=J('core.game.node.item.Item'),NPC=J('core.game.node.entity.npc.NPC')
 var f2=J('kotlin.jvm.functions.Function2'),f3=J('kotlin.jvm.functions.Function3'),TF=java.lang.Boolean
 var key=6754,book=6755,appeal=6756,sealed=6757,scroll=6758,box=6759,ghost=552,amulet=1694
 var stage=function(p){return stageQuest12(p,K)},inquiry=function(q){return q>=10&&q<70}
 function view(q){var s=q-10;return [s%4,Math.floor(s/4)%4,Math.floor(s/16)]}
 function set(p,i,to){
 var s=stage(p);if(!inquiry(s))return false
 var a=view(s);if(a[i]>=to)return false
 a[i]=to;return advanceQuest12(p,K,10+a[0]+4*a[1]+16*a[2])
 }
 function journal(p,q){
 if(!q)return ['I should talk to Jorral at the outpost north-west','of West Ardougne. He needs a historian.','I must finish Priest in Peril and The Restless Ghost.']
 if(q===100)return ['The outpost is saved. Jorral has set up a small','exhibition of the evidence I gathered.','I can visit him to hear the stories again.']
 if(q===70)return ['Deliver the appeal to King Lathas upstairs in','East Ardougne castle. Jorral can replace it.']
 if(q===80)return ['Take the royal reply back to Jorral at the outpost.','King Lathas can replace the reply.']
 var v=view(q)
 return ['Three accounts will help save the outpost.','',
 ['Ask the silver merchant in East Ardougne.','Feel the key north of Castle Wars. Bring a spade.','Use the enchanted key on the chest.','I recovered a journal for Jorral.'][v[0]],
 ['Find Droalak by the Port Phasmatys shop.','Take a strung sapphire amulet to Melina nearby.','Tell Droalak I brought Melina her gift.','I have the account from Port Phasmatys.'][v[1]],
 ['Find Blanin by the churn in Rellekka.','Speak to Dron near the northern docks.','I learned about two friends from Dron.'][v[2]],
 '',q===57?'Take the journal and scroll to Jorral.':'I can investigate in any order.',
 'Wear a ghostspeak amulet to speak to ghosts.']
 }
 registerQuest12({key:K,qp:3,journal:journal,icon:6755,xp:[[12,1000],[5,1000]],items:[[995,750]],rewards:['1,000 Crafting XP','1,000 Prayer XP','750 coins','Outpost exhibition']})
 function say(p,id,text){API6.sendNPCDialogue$default(p,id,text,null,false,24,null)}
 function note(p,msg){msg6(p,msg)}
 function has(p,id){return p.getInventory().getAmount(id)>0}
 function owned(p,id){return has(p,id)||p.getBank().getAmount(id)>0}
 function give(p,id){
 if(has(p,id))return true
 if(p.getBank().getAmount(id)){note(p,'You left that in your bank.');return false}
 if(!add6(p,id,1)){note(p,'Make a free inventory space first.');return false}
 return true
 }
 function take(p,id){return has(p,id)&&p.getInventory().remove(new I(id,1))}
 function close(p,n){return p.isActive()&&n.isActive()&&n.getLocation().getZ()===p.getLocation().getZ()&&distance(p,n)<=4&&!p.inCombat()&&!p.isTeleporting()}
 function choose(p,n,title,labels,cb){
 var q=stage(p)
 menu9(p,title,labels,function(i){if(stage(p)===q&&close(p,n))cb(i)})
 }
 function finish(p){
 if(stage(p)!==80||!has(p,sealed))return
 if(!canRewardQuest12(p,K)){note(p,'Make room for the reward.');return}
 if(!take(p,sealed))return
 try{if(!advanceQuest12(p,K,100))give(p,sealed)}catch(e){if(stage(p)!==100)give(p,sealed);throw e}
 }
 function jorral(p,n,q){
 if(q===100){
 choose(p,n,'The outpost exhibition',['A merchant at the frontier','The last journey','Two rivals','Leave'],function(i){
 if(i<3)say(p,2932,['A few lines in a trader\'s journal tell us more about life on the road than any royal proclamation.','Droalak never made it home. His account did, thanks to you.','The two friends chose opposing gods. The outpost remembers them together.'][i])
 });return
 }
 if(!q){
 if(!findQuest12(K).hasRequirements(p)){say(p,2932,'My witnesses include a ghost. Finish Priest in Peril and The Restless Ghost before we set out.');return}
 choose(p,n,'The king wants this outpost demolished.',['I will uncover its history.','Why save an old outpost?','Maybe later.'],function(i){
 if(i===0&&advanceQuest12(p,K,10))say(p,2932,'Find the silver merchant in Ardougne, Droalak in Port Phasmatys and Blanin in Rellekka. Their accounts might sway the king.')
 if(i===1)say(p,2932,'A building can be replaced. The people whose stories it holds are another matter.')
 });return
 }
 if(q===80){if(!has(p,sealed))say(p,2932,'I need the reply from King Lathas.');else choose(p,n,'The king has spared the outpost.',['Hand over the royal reply.','Keep it for now.'],function(i){if(i===0)finish(p)});return}
 if(q===70){if(give(p,appeal))say(p,2932,'Take this to King Lathas upstairs at his castle. Ask him to let me turn this place into a museum.');return}
 if(q!==57){say(p,2932,'My notes still have gaps. Your journal lists the people who can fill them.');return}
 if(!has(p,book)||!has(p,scroll)){say(p,2932,'Bring me the merchant\'s journal and the ghost\'s scroll. Their owners can replace lost evidence.');return}
 if(!take(p,book))return
 if(!take(p,scroll)){give(p,book);return}
 if(!give(p,appeal)){give(p,book);give(p,scroll);return}
 advanceQuest12(p,K,70)
 say(p,2932,'A trader, a traveller and two old friends. Together they make a good case. Take my appeal to King Lathas in East Ardougne.')
 }
 var quiz=[
 ['His weapon',['Iron mace','Steel sword','Oak bow'],0],['Breakfast',['Herring','Rats','Bread'],1],
 ['Lunch',['Trout','Cabbage','Kittens'],2],['Tea',['Rabbits','Apples','Chickens'],0],
 ['Drink',['Beer','Red spider blood','Milk'],1],['Age',['36 years and 8 months','36 years and 4 months','37 years'],0],
 ['Eras studied',['First and Second','Second and Third','Fourth and Fifth'],2],['Home',['South-west','North-east','North-west'],1],
 ['His brother',['Blanin','Brundt','Bardur'],0],['His cat',['Lucky','Patch','Fluffy'],2],['Five plus seven',['11','12','13'],1]]
 function ask(p,n,i){
 var row=quiz[i]
 choose(p,n,'Dron - '+row[0],row[1].concat(['Stop.']),function(answer){
 if(answer!==row[2]){say(p,2939,'Wrong. Try asking my brother before you come back.');return}
 if(i+1<quiz.length){ask(p,n,i+1);return}
 if(set(p,2,2))say(p,2939,'Two friends met there as enemies, one for Zamorak and one for Saradomin. Both paid dearly for their loyalty.')
 })
 }
 function handle(p,n,id){
 var q=stage(p),v=view(q),bag=p.getInventory()
 if(id===2932){jorral(p,n,q);return true}
 if(id===364){
 if(q===70&&has(p,appeal)){
 if(!take(p,appeal))return true
 if(!give(p,sealed)){give(p,appeal);return true}
 advanceQuest12(p,K,80);say(p,id,'I had no idea the outpost had seen so much. Jorral can keep it. Take him my written answer.');return true}
 if(q===80&&!owned(p,sealed)){if(give(p,sealed))say(p,id,'Here is a fresh copy of my reply.');return true}
 return false
 }
 if(!inquiry(q))return false
 if(id===569){
 if(v[0]===3){if(!owned(p,book)){if(give(p,book))say(p,id,'A family copy, for your records.');return true}return false}
 if(!v[0]||!owned(p,key)){
 choose(p,n,'An heirloom from the outpost',['May I borrow the enchanted key?','Talk about the shop.','Leave.'],function(i){
 if(i===0&&give(p,key)){set(p,0,1);say(p,id,'My great-grandfather hid his journal across two bridges north of Castle Wars. Feel the key as you go. Dig where it steams.')}
 if(i===1)normal(p,n,id)
 });return true}
 if(v[0]===2&&!owned(p,box)){say(p,id,'Lost the chest? Try digging back where you found it.');return true}
 return false
 }
 if(id===2938||id===2935){
 if(p.getEquipment().getAmount(ghost)<1){note(p,'You hear only a faint moan. Try wearing a ghostspeak amulet.');return true}
 if(id===2938){
 if(v[1]<2){set(p,1,1);say(p,id,'My wife Melina waited for a sailor who never returned. Bring her the sapphire amulet I promised her, and the scroll is yours.')}
 else if(give(p,scroll)){set(p,1,3);say(p,id,'At last she knows I remembered. This scroll records what I saw at the outpost.')}
 }else if(v[1]===1){
 if(!has(p,amulet))say(p,id,'A sapphire on a string, he said. I have waited a very long time.')
 else choose(p,n,'A keepsake for Melina',['Give her the sapphire amulet.','Keep it.'],function(i){
 if(i===0&&p.getEquipment().getAmount(ghost)&&take(p,amulet)){set(p,1,2);say(p,id,'He remembered! Please tell him I understand why he never came back.')}
 })
 }else say(p,id,v[1]<1?'Ask Droalak by the general store.':'Please tell Droalak that I received his gift.')
 return true
 }
 if(id===2940){
 set(p,2,1)
 choose(p,n,'Blanin - What do you need to know?',['Fighting and food','Home and family','Age and studies','Leave.'],function(i){
 if(i<3)say(p,id,['He fights with an iron mace. Rats for breakfast, kittens for lunch and rabbits for tea. He washes it down with red spider blood.','I am his brother. He lives in the north-east with Fluffy, his cat.','Thirty-six years and eight months old. The Fourth and Fifth Ages are his speciality.'][i])
 });return true
 }
 if(id===2939){if(!v[2])say(p,id,'Ask my brother Blanin down by the churn if you want an introduction.');else if(v[2]===1)ask(p,n,0);else say(p,id,'Take the tale of the two friends to Jorral.');return true}
 return false
 }
 var old={},generic=IL6.get('talk-to',2)
 function normal(p,n,id){var f=old[id]||generic;return f?f.invoke(p,n):false}
 ;[2932,569,2938,2935,2939,2940,364].forEach(function(id){
 old[id]=IL6.get(id,2,'talk-to')
 var F=Java.extend(f2,{invoke:function(p,n){
 if(!close(p,n)||!handle(p,n,id))return normal(p,n,id)
 return TF.TRUE
 }})
 if(old[id]){
 var registry=field5(IL6,'listeners').get(IL6.INSTANCE),entries=registry.entrySet().iterator(),k=null
 while(entries.hasNext()){var en=entries.next();if(en.getValue()===old[id]&&String(en.getKey()).indexOf(String(id))>=0&&String(en.getKey()).indexOf('talk-to')>=0){k=en.getKey();break}}
 if(!k)throw Error('Cannot safely extend talk-to '+id)
 registry.put(k,new F())
 }else IL6.add(id,2,Java.to(['talk-to'],'java.lang.String[]'),new F())
 })
 function item(id,opt,cb){IL6.add(id,0,Java.to([opt],'java.lang.String[]'),new (Java.extend(f2,{invoke:function(p,it){if(has(p,id))cb(p);return TF.TRUE}}))())}
 function distanceTo(p){var l=p.getLocation();return l.getZ()===0?Math.max(Math.abs(l.getX()-2435),Math.abs(l.getY()-3138)):9999}
 item(key,'feel',function(p){
 var q=stage(p),d=distanceTo(p)
 if(!inquiry(q)||view(q)[0]===3){note(p,'The key is cold and still.');return}
 if(owned(p,box)){note(p,'The key fits the chest you found.');return}
 note(p,d<=1?'Steam rises from the key. Try digging here.':d<=5?'The key is very hot.':d<=15?'The key feels warm.':d<=45?'The key is slightly warm.':'The key is cold. Try the bridges north of Castle Wars.')
 })
 item(book,'read',function(p){API6.sendDialogue(p,'A faded account describes the first merchants keeping watch above the road into Ardougne.')})
 item(scroll,'read',function(p){API6.sendDialogue(p,'The ghost recorded a battle and the price paid by the families left behind.')})
 var Dig=J('core.game.global.action.DigSpadeHandler'),Act=Java.extend(J('core.game.global.action.DigAction'),{run:function(p){
 var q=stage(p)
 if(!inquiry(q)||!has(p,key)||view(q)[0]<1||view(q)[0]>=3||owned(p,box)||distanceTo(p)>1){note(p,'You find nothing in the soil.');return}
 if(give(p,box)){set(p,0,2);note(p,'You uncover a small locked chest. Try the enchanted key.')}
 }})
 for(var x=2434;x<=2436;x++)for(var y=3137;y<=3139;y++)Dig.register(new L(x,y,0),new Act())
 var Unlock=Java.extend(f3,{invoke:function(p,a,b){
 var q=stage(p)
 if(inquiry(q)&&view(q)[0]===2&&has(p,box)&&has(p,key)&&!owned(p,book)&&take(p,box)){
 if(give(p,book)){set(p,0,3);note(p,'The chest opens. You take out a journal.')}else give(p,box)
 }
 return TF.TRUE
 }})
 IL6.add(key,box,0,new Unlock())
 var spawn=Java.extend(Pulse,{pulse:function(){
 var it=J('core.game.world.repository.Repository').getNpcs().iterator()
 while(it.hasNext()){var a=it.next();if(a&&a.getId()===2938)return true}
 var l=find5(new L(3658,3481,0),3)
 if(l){var n=NPC.create(2938,l,Java.to([],'java.lang.Object[]'));n.setRespawn(false);n.setWalks(false);n.setWalkRadius(0);n.init()}
 return true
 }})
 GW.getPulser().submit(new spawn(2))
})()

