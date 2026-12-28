// V8: servant contracts, errands and dining-room bells.
// Leave save/load to HouseManager. Its servant.item is the sole ownership
// record while an order is in transit or awaiting inventory space.
;(function(){
 var pk='content.global.skill.construction.',Types=J(pk+'ServantType'),Serv=J(pk+'Servant'),Rooms=J(pk+'RoomProperties'),Spot=J(pk+'BuildHotspot')
 var Iron=J('core.game.node.entity.player.link.IronmanMode'),PulseType=J('core.game.node.entity.impl.PulseType')
 var DL=J(pk+'npc.HouseServantDialogue'),Plank=J('content.global.handlers.iface.SawmillPlankInterface$Plank')
 var followMethod=DL.class.getDeclaredMethod('follow',Java.to([J('core.game.node.entity.player.Player').class,J('core.game.node.entity.npc.NPC').class],'java.lang.Class[]'))
 followMethod.setAccessible(true)
 var stock=[960,8778,8780,8782,1761,3420,2353,8790,8784,8786,8788],mill=Java.from(Plank.values()),busy='sv15:travel',last='sv15:last',holding='sv15:follow'
 function tell(p,s){msg6(p,s)}
 function home(p){var h=p.getHouseManager();return h.hasHouse()&&h.isInHouse(p)}
 function beds(h){
  var rooms=h.getRooms(),count=0
  for(var z=0;z<rooms.length;z++)for(var x=0;x<rooms[z].length;x++)for(var y=0;y<rooms[z][x].length;y++){
   var r=rooms[z][x][y]
   if(r&&r.getProperties()===Rooms.BEDROOM&&r.isBuilt(Spot.BED)&&++count===2)return true
  }
  return false
 }
 function pending(s){return s.getItem()&&s.getItem().getAmount()>0}
 function close(p,n){return p&&n&&p.isActive()&&n.isActive()&&!p.isTeleporting()&&!p.inCombat()&&distance(p,n)<=4}
 function mine(p,s){return home(p)&&p.getHouseManager().getServant()===s}
 function onJob(s){return !!s.getAttribute(busy)}
 function valid(p,n){
  if(!close(p,n))return false
  if(p.getIronmanManager().checkRestriction(Iron.ULTIMATE)){tell(p,'Ultimate Ironmen cannot use servants.');return false}
  if(n instanceof Serv){
   if(!mine(p,n)){tell(p,'Only the owner can instruct this servant.');return false}
   if(onJob(n)){tell(p,'Your servant is on an errand.');return false}
  }else if(home(p))return false
  return true
 }
 function ask(p,n,title,rows,fn){
  if(!menu9(p,title,rows,function(i){if(valid(p,n))fn(i)}))tell(p,'Close your current dialogue first.')
 }
 function guild(p,n){
  var h=p.getHouseManager(),t=Types.forId(n.getId()),cost=t.getCost()
  if(h.hasServant()){tell(p,'You already employ a servant. Dismiss your current servant at home before hiring another.');return}
  ask(p,n,String(n.getName())+' - '+cost+' coins',["What can you do?","Tell me about your experience.","Hire for "+cost+" coins.","Leave."],function(i){
   if(i===0){tell(p,'I carry up to '+t.getCapacity()+' items. Each trip takes about '+t.getTimer()+' seconds. I charge '+cost+' coins per eight jobs.');return}
   if(i===1){tell(p,'I fetch building materials'+(t.getLevel()>=30?' and take logs to the mill':'')+'. '+(t.getFood().length?'I can also serve '+Java.from(t.getFood()).map(function(it){return String(it.getName())}).join(' or ')+'.':'I do not prepare meals.'));return}
   if(i!==2||h.hasServant())return
   if(!h.hasHouse()){tell(p,'You need a house before hiring a servant.');return}
   if(p.getSkills().getLevel(22)<t.getLevel()){tell(p,'You need level '+t.getLevel()+' Construction to hire this servant.');return}
   if(!beds(h)){tell(p,'You need two bedrooms with a bed in each to hire a servant.');return}
   var s=new Serv(t)
   if(!p.getInventory().remove(new Item(995,cost))){tell(p,'Bring '+cost+' coins to hire this servant.');return}
   h.setServant(s);tell(p,'Your servant is heading to your house.')
  })
 }
 function collect(p,s){
  var item=s.getItem(),count=Math.min(p.getInventory().freeSlots(),item.getAmount())
  if(count<1||!add6(p,item.getId(),count)){tell(p,'Make space in your inventory. Your servant will hold the items.');return}
  item.setAmount(item.getAmount()-count)
  tell(p,'Received '+count+' x '+item.getName()+'.'+(item.getAmount()?' Your servant is holding '+item.getAmount()+' more.':''))
 }
 function setFollow(p,s,on){
  s.getPulseManager().clear(PulseType.STANDARD);s.setWalks(false)
  s.removeAttribute(holding)
  if(on){followMethod.invoke(new DL(p),Java.to([p,s],'java.lang.Object[]'));s.setAttribute(holding,java.lang.Boolean.TRUE)}
 }
 function working(p,s){
  if(pending(s)){tell(p,'Collect your previous order first.');return false}
  if(s.getUses()>=8){tell(p,'Wages are due. Talk to your servant to pay for another eight jobs.');return false}
  return true
 }
 function pay(p,s){
  var fee=s.getType().getCost()
  if(!s.getUses()){tell(p,'No wages are due.');return}
  ask(p,s,'Wages - '+s.getUses()+' of 8 jobs used',['Pay '+fee+' coins and reset to 0.','Cancel.'],function(i){
   if(i!==0||!s.getUses())return
   if(!p.getInventory().remove(new Item(995,fee))){tell(p,'You need '+fee+' coins.');return}
   s.setUses(0);tell(p,'Wages paid. Eight jobs are available.')
  })
 }
 function dispatch(p,s,id,amt,key){
  s.setItem(new Item(id,amt));s.setUses(s.getUses()+1)
  s.setAttribute(last,String(key));s.setAttribute(busy,java.lang.Boolean.TRUE)
  setFollow(p,s,false);s.setInvisible(true)
  var timer=Math.max(1,Math.ceil(s.getType().getTimer()/0.6))
  var Trip=Java.extend(Pulse,{pulse:function(){
   try{
    s.setInvisible(false);s.removeAttribute(busy)
    if(p.isActive()&&mine(p,s)&&s.isActive()){
     if(!p.inCombat()&&!p.isTeleporting()&&p.getLocation().getZ()===s.getLocation().getZ())s.teleport(p.getLocation())
     if(pending(s))tell(p,'Your servant has returned. Talk to collect your order.')
    }
   }catch(e){err2('servant return',e)}
   return true
  }})
  GW.getPulser().submit(new Trip(timer))
  tell(p,'Your servant will return in about '+s.getType().getTimer()+' seconds.')
 }
 function fetch(p,s,id){
  if(!working(p,s))return
  var bank=p.getBank(),amt=Math.min(s.getType().getCapacity(),bank.getAmount(id))
  if(!amt||!bank.remove(new Item(id,amt))){tell(p,'There are none of those in your bank.');return}
  dispatch(p,s,id,amt,'bank'+id)
 }
 function supply(p,s,offset){
  var ids=stock.slice(offset,offset+4),choices=ids.map(function(id){return String(new Item(id).getName())+' ('+p.getBank().getAmount(id)+')'})
  choices.push(offset+4>=stock.length?'First page':'More supplies')
  ask(p,s,'Fetch from bank - up to '+s.getType().getCapacity(),choices,function(i){
   if(i===ids.length)supply(p,s,offset+4>=stock.length?0:offset+4)
   else fetch(p,s,ids[i])
  })
 }
 function convert(p,s,recipe){
  if(!working(p,s))return
  if(s.getType().getLevel()<30){tell(p,'A cook or butler is needed for sawmill trips.');return}
  var id=recipe.getLog().getId(),inv=p.getInventory(),n=Math.min(inv.getAmount(id),s.getType().getCapacity()),fee=n*recipe.getPrice()
  if(!n){tell(p,'Bring those logs in your inventory.');return}
  ask(p,s,'Sawmill - '+n+' x '+recipe.getLog().getName(),['Pay '+fee+' coins for '+n+' planks.','Cancel.'],function(i){
   if(i!==0||!working(p,s))return
   if(inv.getAmount(995)<fee||inv.getAmount(id)<n){tell(p,'Bring the logs and '+fee+' coins.');return}
   if(!inv.remove(new Item(id,n)))return
   if(!inv.remove(new Item(995,fee))){inv.add(new Item(id,n),false);return}
   dispatch(p,s,recipe.getPlank().getId(),n,'mill'+id)
  })
 }
 function meals(p,s){
  var food=Java.from(s.getType().getFood())
  if(!food.length){tell(p,'This servant cannot prepare meals.');return}
  ask(p,s,'Choose a meal',food.map(function(a){return String(a.getName())}).concat(['Cancel.']),function(i){
   if(!food[i]||!working(p,s))return
   if(!p.getInventory().freeSlots()||!add6(p,food[i].getId(),1)){tell(p,'Make room for the food first.');return}
   s.setUses(s.getUses()+1)
  })
 }
 function more(p,s){
  var following=!!s.getAttribute(holding)
  ask(p,s,'Household duties',['Serve food.',s.isGreet()?'Stop greeting guests.':'Greet guests.',following?'Stop following me.':'Follow me.','Dismiss servant.','Back.'],function(i){
   if(i===0)meals(p,s)
   if(i===1){s.setGreet(!s.isGreet());tell(p,s.isGreet()?'Guest greetings enabled.':'Guest greetings disabled.')}
   if(i===2){setFollow(p,s,!following);tell(p,following?'Your servant will wait here.':'Your servant will follow you.')}
   if(i===3)ask(p,s,'End the contract?',['Dismiss my servant.','Keep my servant.'],function(j){
    if(j||pending(s))return
    setFollow(p,s,false);p.getHouseManager().setServant(null);s.clear();tell(p,'Your servant has returned to the guild.')
   })
   if(i===4)talk(p,s)
  })
 }
 function talk(p,s){
  if(!valid(p,s))return
  if(!(s instanceof Serv)){guild(p,s);return}
  if(pending(s)){collect(p,s);return}
  ask(p,s,String(s.getName())+' - '+s.getUses()+'/8 jobs',['Fetch building supplies.','Go to the sawmill.','Repeat last trip.',s.getUses()>=8?'Pay wages - due now.':'Pay wages.','Household duties and dismissal.'],function(i){
   if(i===3){pay(p,s);return}
   if(i===4){more(p,s);return}
   if(!working(p,s))return
   if(i===0)supply(p,s,0)
   if(i===1)ask(p,s,'Logs in your inventory',mill.map(function(r){return String(r.getLog().getName())+' ('+r.getPrice()+' coins each)'}).concat(['Cancel.']),function(j){if(mill[j])convert(p,s,mill[j])})
   if(i===2){
    var key=String(s.getAttribute(last)||'')
    if(!key){tell(p,'There is no previous trip to repeat yet.');return}
    if(key.indexOf('bank')===0){var id=+key.slice(4);if(stock.indexOf(id)>=0)fetch(p,s,id)}
    else mill.forEach(function(r){if(key==='mill'+r.getLog().getId())convert(p,s,r)})
   }
  })
 }
 function bell(p,n){
  if(!close(p,n))return
  if(!home(p)){tell(p,'Only the homeowner can summon a servant.');return}
  var h=p.getHouseManager(),s=h.getServant()
  if(!s){tell(p,'You can hire a servant in East Ardougne.');return}
  if(onJob(s)){tell(p,'Your servant is on an errand.');return}
  if(!s.isActive()){tell(p,'Re-enter your house to summon your servant.');return}
  setFollow(p,s,false);s.setInvisible(false);s.teleport(p.getLocation());tell(p,'Your servant answers the bell.')
 }
 function register(id,type,op,fn){
  if(IL6.get(id,type,op))return
  var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){try{fn(p,n)}catch(e){err2('servant '+op,e)}return true}})
  IL6.add(id,type,Java.to([op],'java.lang.String[]'),new F())
 }
 ;[13307,13308,13309].forEach(function(id){register(id,1,'ring',bell)})
 ;[4235,4237,4239,4241,4243].forEach(function(id){
  register(id,2,'talk-to',talk)
  mill.forEach(function(recipe){
   var log=recipe.getLog().getId()
   if(IL6.get(log,id,2))return
   var F=Java.extend(J('kotlin.jvm.functions.Function3'),{invoke:function(p,item,s){
    try{if(valid(p,s)&&s instanceof Serv&&mine(p,s))convert(p,s,recipe);else tell(p,'Use logs on your own servant at home.')}catch(e){err2('servant mill',e)}
    return true
   }})
   IL6.add(log,id,2,new F())
  })
 })
})()

