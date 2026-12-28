var fogCost9={12856:75,12857:100,12858:200,12859:200,12860:200,12861:200,12862:200,12863:75,12864:75,12865:75,12866:250,12873:1500,12880:1000,12887:100,12894:300,12901:200,12908:50,12915:100,12922:200,12929:300,12936:150,12943:200,12950:300,12957:500,12964:50,12971:150,12978:100,12985:15,12988:30,12991:50,12994:75,12997:100,13000:150,13003:200,13006:300}
var clayCost9={14094:30,14095:28,14096:24,14097:26,14098:20,14106:20,14114:30,14115:28,14116:24,14117:26,14118:30,14119:28,14120:24,14121:26}
var tools9=['pickaxe','hatchet','harpoon','net','knife','hammer','needle'],skill9=[14,8,10,21,9,13,12],groups9=[[14094,14114,14118],[14095,14115,14119],[14096,14116,14120],[14097,14117,14121]]
function purse9(p){var z=profile6(p);if(!z.stories)z.stories={};if(!z.games9)z.games9={sc:0,fog:0,rating:max(0,p.getSavedData().getActivityData().getFogRating()),wins:0,plays:0};return z}
function claim9(p){
 var z=purse9(p),n=z.games9.fog
 if(n&&add6(p,12852,n)){z.games9.fog=0;keep6(p,z);msg6(p,'Received '+n+' Fist of Guthix tokens.')}
 else if(n)msg6(p,'Free a slot and trade with Reggie to collect '+n+' tokens.')
}
function payFog9(g){
 var p=g.guest,z=purse9(p),w=z.games9,d=g.list[0].score-g.list[1].score
 var n=g.list[0].score===0?0:d>0?min(40,4+floor(g.list[0].score/100)+floor(d/250)):1
 w.plays++;if(d>0)w.wins++
 w.rating=max(0,w.rating+(d>0?10:d===0?0:-5));w.fog+=n;p.getSavedData().getActivityData().setFogRating(w.rating);keep6(p,z);claim9(p)
 msg6(p,'Final charges '+g.list[0].score+' vs '+g.list[1].score+'. Earned '+n+(n===1?' token. Rating ':' tokens. Rating ')+w.rating+'.')
}
function points9(n){return n<20000?floor(n/1000):n<22000?20:n<26000?21:n<34000?22:n<50000?23:n<82000?24:n<146000?25:26}
function payClay9(g){
 var p=g.guest,z=purse9(p),s=score9(g),n=g.list[0].score,earned=points9(s[0]>s[1]?floor(n*11/10):n)
 z.games9.sc+=earned;keep6(p,z)
 msg6(p,'Red '+s[0]+' / blue '+s[1]+'. Personal '+n+(s[0]>s[1]?' plus 10% win bonus':'')+'. Earned '+earned+' points. Balance '+z.games9.sc+'.')
}
function inv9(p,id,item){var a=p.getInventory();for(var i=0;i<28;i++){var it=a.get(i);if(it&&it.getId()===id&&(!item||it===item))return [i,it]}return null}
function replace9(p,q,id,charge){p.getInventory().replace(new Item(id,1,charge),q[0]);p.getInventory().refresh()}
function fits9(id,skill){
 if(id>=14099&&id<=14105)return skill9[id-14099]===skill
 if(id>=14107&&id<=14113)return skill9[id-14107]===skill
 return !!clayCost9[id]&&id!==14098&&id!==14106&&[0,1,2,4,6].indexOf(skill)>=0
}
var xpField9=field5(J('core.game.node.entity.skill.Skills'),'experienceMultiplier')
function gain9(p,e){
 var c=ctx6(p)
 if(c.extra9||rosters9.containsKey(p)||e.getAmount()<=0)return
 var skill=e.getSkillId(),bag=p.getInventory(),eq=p.getEquipment(),item=null
 for(var i=0;i<28&&!item;i++){
 var it=i<14?eq.get(i):null
 if(it&&fits9(it.getId(),skill)&&it.getCharge()>0)item=it
 }
 if(!item)for(var j=0;j<28;j++){var a=bag.get(j);if(a&&a.getId()>=14099&&a.getId()<=14113&&fits9(a.getId(),skill)&&a.getCharge()>0){item=a;break}}
 if(!item)return
 var id=item.getId(),factor=id>=14099&&id<=14105?1.2:1,xp=min(item.getCharge(),Math.round(e.getAmount()*factor)),s=p.getSkills()
 if(xp<=0)return
 c.extra9=true
 try{var before=s.getExperience(skill),rate=Number(xpField9.get(s))||1
 s.addExperience(skill,xp/rate)
 var spent=max(0,Math.round(s.getExperience(skill)-before))
 item.setCharge(max(0,item.getCharge()-spent))
 if(!item.getCharge())msg6(p,'Sacred clay bonus exhausted. Visit the Rewards mystic.')
 }finally{c.extra9=false}
}
function morph9(p,id,to,item){
 var q=inv9(p,id,item);if(rosters9.containsKey(p)||p.inCombat()){msg6(p,'Finish the match or combat before transforming your equipment.');return}if(!q){msg6(p,'Put that clay item in your inventory first.');return}
 var dest=0,n=q[1].getCharge(),idx=tools9.indexOf(to)
 if(id===14106&&idx>=0)dest=14107+idx
 if(id===14098)dest=14099+floor(Math.random()*7)
 if(id>=14107&&id<=14113&&to==='revert')dest=14106
 if(id>=14099&&id<=14105&&to==='revert'){dest=14098;n=max(0,n-2934)}
 groups9.forEach(function(row){var j=['melee','mage','range'].indexOf(to);if(row.indexOf(id)>=0&&j>=0)dest=row[j]})
 if(!dest){msg6(p,'::sc transform '+id+' '+(id===14106?tools9.join('/'):id===14098?'random':'melee/mage/range'));return}
 replace9(p,q,dest,n);msg6(p,'Changed to '+new Item(dest).getName()+'. Bonus remaining '+n+'.')
}
function shop9(k,p,a,say){
 var fog=k==='Fog',op=a[0],id=Number(a[1]),z=purse9(p),w=z.games9,costs=fog?fogCost9:clayCost9,bag=p.getInventory(),cmd=fog?'::fog':'::sc'
 if(op==='balance'){say('Tokens in bag '+bag.getAmount(12852)+' / unclaimed '+w.fog+' / rating '+w.rating+' / clay points '+w.sc);return}
 if(rosters9.containsKey(p)||p.inCombat())return
 if(op==='claim'){claim9(p);return}
 if(!fog&&(op==='transform'||op==='revert')){morph9(p,id,op==='revert'?'revert':a[2]);return}
 if(op==='charges'){var q=inv9(p,id);say(q?'Remaining charge '+q[1].getCharge():'Put the item in your inventory.');return}
 if(op==='shop'){
 var page=max(1,floor(id||1)),keys=Object.keys(costs)
 say(cmd+' shop 1-'+Math.ceil(keys.length/5)+' | '+cmd+' buy ID | '+cmd+' repair ID')
 keys.slice((page-1)*5,page*5).forEach(function(j){say(j+' '+new Item(+j).getName()+' - '+costs[j])});return
 }
 if(!isFinite(id)||id!==floor(id)||id<1||id>15000)return
 if(!at6(p,fog?[1697,5605,0]:[3142,3635,0],8)){say(fog?'Visit Reggie at 1697,5605.':'Visit the Rewards mystic at 3142,3635.');return}
 if(op==='buy'){
 var price=costs[id]
 if(!price||!bag.freeSlots()){say('Check item ID and free one slot.');return}
 if(fog){
 if(bag.getAmount(12852)<price||!use5(p,12852,price)){say('You need '+price+' tokens.');return}
 if(!add6(p,id,1)){add6(p,12852,price);return}
 }else{
 if(w.sc<price){say('You need '+price+' points.');return}
 if(!bag.add(new Item(id,1,id===14098?29340:24450),false))return
 w.sc-=price;keep6(p,z)
 }
 say('Purchased '+new Item(id).getName()+' for '+price+'.');return
 }
 if(op==='repair'){
 var q=inv9(p,id)
 if(!q){say('Put that item in your inventory.');return}
 if(fog){
 var fixed=0
 Object.keys(costs).forEach(function(key){var m=+key;if(m>=12866&&id>m&&id<=m+(m<12985?5:1))fixed=m})
 if(!fixed){say('That is not depleted gear.');return}
 var fee=Math.ceil(costs[fixed]/(fixed>=12985?6:10))
 if(bag.getAmount(12852)<fee){say('Repair costs '+fee+' tokens.');return}
 replace9(p,q,fixed,1000)
 if(!use5(p,12852,fee)){replace9(p,q,id,q[1].getCharge());return}
 say('Repaired for '+fee+' tokens.')
 }else{
 if(!clayCost9[id]||id===14106||id===14098||w.sc<20||q[1].getCharge()>0){say('Bring exhausted clay armour or weapon and 20 points.');return}
 replace9(p,q,id,24450);w.sc-=20;keep6(p,z);say('Recharged for 20 points.')
 }
 }
}
;[[7601,'trade','Fog'],[8228,'exchange','Clay']].forEach(function(a){listen9(a[0],2,a[1],function(p){shopMenu9(p,a[2],0)})})
for(var p9id=14094;p9id<=14121;p9id++)(function(id){
 listen9(id,0,'count-charges',function(p,item){var q=inv9(p,id,item);msg6(p,q?'Remaining charge '+q[1].getCharge():'Select that item in your inventory.')})
 listen9(id,0,'revert',function(p,item){morph9(p,id,'revert',item)})
 listen9(id,0,'transform',function(p,item){toolMenu9(p,id,item)})
})(p9id)

function menu9(p,title,labels,chooseAction){
 var di=p.getDialogueInterpreter()
 if(di.getDialogue()||di.getActions().size())return false
 var once=false,expires=step5+150
 var A=Java.extend(J('core.game.dialogue.DialogueAction'),{handle:function(actor,button){
 if(once||actor!==p||step5>expires||button<2||button>labels.length+1)return
 once=true
 try{chooseAction(button-2)}catch(e){err2('menu9',e)}
 }})
 API6.sendDialogueOptions(p,title,Java.to(labels,'java.lang.String[]'));di.addAction(new A());return true
}
function shopMenu9(p,k,offset){
 if(k==='Fog'&&offset===0&&purse9(p).games9.fog>0)claim9(p)
 var fog=k==='Fog',cost=fog?fogCost9:clayCost9,keys=Object.keys(cost),rows=keys.slice(offset,offset+4)
 var names=rows.map(function(id){return String(new Item(+id).getName()).replace(/ 100$/,'')+' ('+cost[id]+')'})
 names.push(offset+4>=keys.length?'Back to first page':'Next page')
 var funds=fog?p.getInventory().getAmount(12852):purse9(p).games9.sc
 if(!menu9(p,(fog?'Tokens ':'Points ')+funds+' - select item',names,function(i){
 if(i===rows.length){shopMenu9(p,k,offset+4>=keys.length?0:offset+4);return}
 var id=rows[i]
 menu9(p,'Buy '+new Item(+id).getName()+' for '+cost[id]+'?',['Buy','Back'],function(j){if(!j)shop9(k,p,['buy',id],function(s){msg6(p,s)});else shopMenu9(p,k,offset)})
 }))shop9(k,p,['shop'],function(s){msg6(p,s)})
}
function kilnMenu9(u){
 function page(second){
 var opts=second?['bow','staff','barrier','potion','More']:['tool','weapon','armour','food','More']
 menu9(u.b,'Choose a clay product',opts,function(i){
 if(rosters9.get(u.b)!==u)return
 if(i===4){if(!second)page(true);else menu9(u.b,'More products',['pouch','Back'],function(z){if(rosters9.get(u.b)!==u)return;if(z)page(false);else clayCmd9(u,'make',['make','pouch'])})}
 else clayCmd9(u,'make',['make',opts[i]])
 })
 }
 page(false)
}
function toolMenu9(p,id,item){
 if(id===14098){morph9(p,id,'random',item);return}
 if(id!==14106){var forms=['melee','mage','range'];menu9(p,'Choose a form',forms,function(i){morph9(p,id,forms[i],item)});return}
 function page(second){var list=second?['knife','hammer','needle','Back']:['pickaxe','hatchet','harpoon','net','More']
 menu9(p,'Choose a tool',list,function(i){if(i===list.length-1)page(!second);else morph9(p,id,list[i],item)})
 }
 page(false)
}


// Camp services use local menus only for NPCs without a dedicated dialogue.
function mysticReturn10(p){
 if(!at6(p,[3122,3626,0],7)||!idle6(p)||p.getLocks().isInteractionLocked()||rosters9.containsKey(p)||p.getExtension(BH7.class)){msg6(p,'Finish any activity or combat and stand by the mystic.');return}
 var l=p.getProperties().getSpawnLocation()
 if(!l){msg6(p,'Your respawn point is unavailable.');return}
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(l)
 msg6(p,'The mystic returns you to your respawn point.')
}
listen9(8545,2,'teleport',mysticReturn10)
function guide10(p,k,id){
 var fog=k==='Fog',list=[fog?'Learn the rules':'Learn to play','Current match','Rewards and balance','How to join']
 if(id===8545)list.push('Teleport to respawn point')
 if(id===8228)list.push('Exchange points')
 if(!menu9(p,fog?'Fist of Guthix':'Stealing Creation',list,function(i){
 if(rosters9.containsKey(p))return
 if(i===0){
 msg6(p,fog?'Take a stone from a dispenser. The closer you stand to the centre, the faster it charges. Use a barrier to hide.':'Collect clay and use a creation kiln to make gear. Deposit supplies at your own base or use your team tables for equipment.')
 msg6(p,fog?'Roles swap each round. Right-click your rival and choose Supplies to change combat style.':'Right-click opponents to attack or pickpocket them. Choose Supplies and then Match options to find resources.');return
 }
 if(i===1){var g=matches8[k];msg6(p,g?(fog?board8(g):'Red / blue '+score9(g).join(' / '))+' | '+max(0,Math.ceil((g.stop-step5)*0.6))+'s remaining.':stand8(k));return}
 if(i===2){if(fog&&purse9(p).games9.fog>0)claim9(p);shop9(k,p,['balance'],function(s){msg6(p,s)});msg6(p,fog?'Visit Reggie to trade tokens.':'Exchange points with the Rewards mystic.');return}
 if(i===3){msg6(p,fog?'Use the passage at 1719,5598. Carry your own equipment.':'Bank everything and dismiss followers. Enter the portal at 3133,3635.');return}
 if(id===8545)mysticReturn10(p)
 if(id===8228)shopMenu9(p,k,0)
 }))msg6(p,'Close your other dialogue before asking for help.')
}
;[7600,7602,7603,7604,8227,8228,8229,8231,8233,8545].forEach(function(id){listen9(id,2,'talk-to',function(p){guide10(p,id<8000?'Fog':'Clay',id)})})

