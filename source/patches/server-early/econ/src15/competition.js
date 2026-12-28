// Temporary league membership is scoped to a native safe arena.
function detach6(m){
 var u=m.guest
 if(!u)return
 var p=u.p
 m.guest=null;m.map.remove(p)
 if(p.getCommunication().getClan()===m.clans[u.side])p.getCommunication().setClan(null)
 if(p.isActive()&&nearWar5(p,m))p.getProperties().setTeleportLocation(point5('clanwars'))
}
function guestTick6(m){
 var g=m.guest
 if(!g)return
 if(!g.p.isActive()||step5>g.at+10&&!nearWar5(g.p,m)){
 if(m.lists[g.side].contains(g.p))m.lists[g.side].remove(g.p)
 detach6(m)
 }
}
function arena6(p,k,args,say,c){
 var m=battle5
 if(k==='warleave'){
 if(!m||!m.guest||m.guest.p!==p){say('You are not in a league match.');return}
 p.getProperties().getCombatPulse().stop()
 p.getProperties().setTeleportLocation(point5('clanwars'))
 say('Leaving for the Clan Wars hall.');return
 }
 if(!m||m.closed||m.guest||step5-m.started>180||!wall5.get(m.act).isRunning()){say('Join during preparation. ::league war shows the next fixture.');return}
 var w=member5(p),side=m.ids.indexOf(w.team)
 if(side<0){say('This fixture is '+battleLine5()+'. Check your league membership.');return}
 if(!p.isActive()||p.inCombat()||p.isTeleporting()||p.getLocks().isInteractionLocked()||field5(J('core.game.node.entity.Entity'),'timers').get(p).getTimer('teleblock')||c.party||!at6(p,[3271,3682,0],6)||p.getCommunication().getClan()){say('Use ::to clanwars. Leave clan chat and dismiss any patrol first.');return}
 try{
 m.guest={p:p,side:side,at:step5};m.map.put(p,{side:side})
 p.getCommunication().setClan(m.clans[side]);m.act.join(p)
 if(!m.lists[side].contains(p))throw Error('entry refused')
 say('Joined '+names5[w.team]+'. Use ::warleave to return to the hall.')
 }catch(e){m.lists[side].remove(p);detach6(m);throw e}
}
cmd6('warjoin warleave',arena6)
var trader6=null
function traderTick6(){
 var a=last.frontier
 if(!a)return
 if(!last.settings.merchants){if(trader6&&activeWorker(trader6))AI.deregister(trader6.b.getUid());trader6=null;return}
 var hub=book6.routes[a.event.town]
 if(!trader6||!activeWorker(trader6)){
 var b=new AI(spot(hub[0]));trader6={b:b,stuck:0}
 nameField.set(b,new java.lang.String('Mira Wares'));equip2(b,4,577);equip2(b,7,1011);equip2(b,1,1007);equip2(b,3,1379);b.getAppearance().sync()
 }
 if(trader6.site!==a.event.town){trader6.site=a.event.town;trader6.b.teleport(spot(hub[0]))}
 if(step5%100===0)move5(trader6,spot(choose(hub)),0)
}
function supply6(a){
 var w=a.wagon||(a.wagon={cash:12000,stock:{}})
 if(!S.settings.merchants||!S.settings.industry||a.clock%30)return
 var id=[385,379,440,453,1511,1779][floor(a.clock/30)%6],q=price(id),amount=min(3,10-(w.stock[id]||0),stock(id)-spec[id][2],floor(w.cash/q.p))
 if(amount<=0)return
 put(id,stock(id)-amount);w.stock[id]=(w.stock[id]||0)+amount;w.cash-=amount*q.p;S.gp+=amount*q.p;q.buy+=amount;commission(id,amount,amount*q.p)
 S.ledger.received+=amount*q.p;S.ledger.sold+=amount
}
function cart6(p,k,args,say,c){
 var a=last.frontier,w=a.wagon,e=a.event
 if(!w||!last.settings.merchants){say('The travelling market is closed.');return}
 function cost(id){return Math.ceil(price(id).p*(e.mode===5?1:1.15))}
 if(!args.length){
 say('Mira Wares / '+e.town+' '+book6.routes[e.town][0].join(', ')+'. ::wagon ITEM_ID')
 Object.keys(w.stock).forEach(function(id){if(w.stock[id])say(id+' '+itemName(+id)+' x'+w.stock[id]+' / '+cost(id)+' gp each')})
 return
 }
 var id=+args[0]
 if(!trader6||!activeWorker(trader6)||distance(p,trader6.b)>5||!idle6(p)){say('Stand within five tiles of Mira while idle.');return}
 if(!(w.stock[id]>0)){say('Not in stock.');return}
 var n=cost(id)
 if(!args[1]){c.cart={id:id,price:n,until:step5+40};say('::wagon '+id+' buy for '+n+' gp within 24 seconds.');return}
 if(!c.cart||c.cart.id!==id||c.cart.price!==n||step5>c.cart.until||args[1]!=='buy'){say('Request a new quote.');return}
 c.cart=null
 if(!p.getInventory().freeSlots()||!use5(p,995,n)){say('Check coins and free space.');return}
 if(!add6(p,id,1)){add6(p,995,n);return}
 w.stock[id]--;w.cash+=n;a.deals++;requests.worldTarget=last.settings.worldTarget;say('Bought one '+itemName(id)+' for '+n+' gp.')
}
cmd6('wagon',cart6)
function festival6(p,k,args,say,c){
 var x=profile6(p),d=new java.util.Date(),season=season6(),stamp=season+(1900+d.getYear()),tour=['Winter lights','Harvest vigil','Spring fair','Summer games','Wayfarers fair'].indexOf(season)
 var hubs=[['lumbridge','varrock','edgeville'],['draynor','rimmington','sarim'],['kharid','lumbridge','varrock'],['sarim','falador','seers'],['varrock','exchange','edgeville']][tour]
 var i=x.badges[stamp]||0
 if(i>=3){say(season+' completed. Badge earned.');return}
 if(args[0]==='check'&&at6(p,book6.routes[hubs[i]][0],9)){
 x.badges[stamp]=++i
 if(i===3){x.renown+=2;keep6(p,x);say(season+' badge earned. +2 renown.');return}
 keep6(p,x)
 }
 say(season+' '+i+'/3. Visit '+hubs[i]+' '+book6.routes[hubs[i]][0].join(', ')+' and use ::festival check.')
}
cmd6('festival',festival6)




