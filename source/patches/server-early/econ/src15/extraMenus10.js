// Local league caller and Puro-Puro quick start. The wheat and ticket
// dispensers have native zone handlers and must not be processed twice.
function quickEM10(p,npc){
 if(!npc||npc.getId()!==6070||distance(p,npc)>3||!at6(p,[2589,4313,0],12)||p.inCombat()||p.isTeleporting())return
 var inv=p.getInventory(),data=p.getSavedData().getActivityData(),kit=!data.isElnockSupplies()
 // Share Elnock's one-time flag with his original dialogue. Do not generate
 // extra kits by banking the net or handing items back to Elnock.
 var scroll=!inv.getAmount(11273)&&!p.getBank().getAmount(11273)
 var need=(kit?8:0)+(scroll?1:0)
 if(inv.freeSlots()<need){msg6(p,'Make room for '+need+' items, then choose Quick-start again.');return}
 var items=kit?[[10010,1],[11262,1],[11260,6]]:[]
 if(scroll)items.push([11273,1])
 var done=[]
 try{
 for(var i=0;i<items.length;i++){
 var pair=items[i]
 if(!add6(p,pair[0],pair[1]))throw Error('Starter equipment did not fit')
 done.push(pair)
 }
 if(kit)data.setElnockSupplies(true)
 }catch(e){done.forEach(function(q){use5(p,q[0],q[1])});msg6(p,'Unable to issue the kit. Check your inventory.');throw e}
 if(kit)msg6(p,'Elnock gives you a butterfly net, imp repellent and six impling jars.')
 else msg6(p,'You already claimed your free equipment. Trade Elnock to exchange catches.')
 if(scroll)msg6(p,'Use the impling scroll to check your catch.')
 msg6(p,'Wield your butterfly net and carry empty jars. At 17 Hunter, push through the wheat and catch implings.')
}
listen9(6070,2,'quick-start',quickEM10)
// The generic Trade listener can claim this click before the option plugin.
// Route it to Elnock's own exchange interface, preserving its native recipes.
listen9(6070,2,'trade',function(p,n){
 if(distance(p,n)<=3&&at6(p,[2589,4313,0],12)&&!p.inCombat()&&!p.isTeleporting())J('content.minigame.puropuro.ElnockInquisitorDialogue').openShop(p)
})

function accessEM10(p){
 var m=battle5
 return at6(p,[3271,3682,0],10)||!!(m&&!m.closed&&m.guest&&m.guest.p===p&&nearWar5(p,m))
}
function callerEM10(p,page){
 if(!accessEM10(p)){msg6(p,'Visit Calladin in the Clan Wars hall or join a league match.');return}
 var m=battle5,teams=m&&!m.closed?m.units.filter(function(v){return activeWorker(v)&&m.lists[v.side].contains(v.b)}):[]
 var rows=teams.slice(page,page+3),more=teams.length>3
 var labels=rows.map(function(v){return names5[m.ids[v.side]]+' - '+nick(v.b)})
 if(!rows.length)labels=['Next ally','Next opponent']
 else if(more)labels.push(page+3<teams.length?'More callers':'First page')
 labels.push('Clear caller')
 if(!menu9(p,'Highlight calls from either side',labels,function(j){
 if(!accessEM10(p))return
 var c=ctx6(p)
 if(j===labels.length-1){delete c.callerEM10;msg6(p,'Caller cleared.');return}
 if(!rows.length){c.callerEM10={other:j===1};msg6(p,'Your next '+(j===1?'opposing':'allied')+' captain will call targets.');return}
 if(m!==battle5||m.closed){msg6(p,'That match ended. Pick a new caller.');return}
 if(j===rows.length){callerEM10(p,page+3<teams.length?page+3:0);return}
 var v=rows[j]
 if(!m.lists[v.side].contains(v.b)){msg6(p,'That caller is out. Choose another.');return}
 c.callerEM10={name:nick(v.b),start:m.started}
 msg6(p,'Highlighting '+nick(v.b)+' in this match. Use ::caller to change.')
 }))msg6(p,'Close the current dialogue before choosing a caller.')
}
listen9(8111,2,'set-caller',function(p,n){if(distance(p,n)<=4)callerEM10(p,0)})
listen9(8111,2,'talk-to',function(p,n){
 if(distance(p,n)>4||!accessEM10(p))return
 msg6(p,'Calladin: Use ::league war for fixtures and ::warjoin during preparation. Choose a caller to highlight their orders.')
 callerEM10(p,0)
})
cmd6('caller',function(p,k,a,say){if(a[0]==='off'){delete ctx6(p).callerEM10;say('Caller cleared.');return}callerEM10(p,0)})
var runGuestEM10=guestTick6
guestTick6=function(m){
 runGuestEM10(m)
 if(!m.guest||m.closed||step5%6)return
 try{
 var p=m.guest.p,c=ctx6(p),q=c.callerEM10
 if(!q||!nearWar5(p,m))return
 if(q.start!=null&&q.start!==m.started){delete c.callerEM10;return}
 var v=m.units.filter(function(a){return q.name?nick(a.b)===q.name:a.side===(q.other?1-m.guest.side:m.guest.side)})[0]
 if(!v||!m.lists[v.side].contains(v.b)||!alive2(v.b)){msg6(p,'Your caller is out. Use ::caller to select another.');delete c.callerEM10;return}
 q.name=nick(v.b);q.start=m.started
 var foe=v.b.getProperties().getCombatPulse().getVictim()
 var line=!m.live?'Rally at the wall.':foe&&m.lists[1-v.side].contains(foe)?'Focus on '+nick(foe)+'!':'Regroup and advance!'
 if(line===q.last||q.next>step5)return
 q.next=step5+10;q.last=line
 v.b.sendChat(line)
 msg6(p,'<col=bb5500>['+names5[m.ids[v.side]]+' / '+q.name+'] '+line+'</col>')
 }catch(e){err2('callerEM10',e)}
}

