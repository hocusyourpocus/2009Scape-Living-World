// Local Guild practice. Movement, rivalry and scores are confined to this
// room. No issued equipment, essence or currency on entry or completion.
var roundOrb10=null,staffOrb10={},npcOrb10=J('core.game.node.entity.npc.NPC')
function locOrb10(x,y){return new L(x,y,2)}
function hallOrb10(p){return p&&p.isActive()&&at6(p,[1696,5468,2],10)}
function spawnOrb10(id,x,y){
 var b=npcOrb10.create(id,locOrb10(x,y),Java.to([],'java.lang.Object[]'))
 b.setRespawn(false);b.setWalks(false);b.setWalkRadius(0);b.init();return b
}
function wizardsOrb10(){
 var locals=Java.from(RM2.getLocalNpcs(locOrb10(1696,5468),12).toArray())
 ;[[8029,1691,5467],[8030,1692,5464],[8031,1699,5464],[8032,1702,5468],[8033,1695,5462]].forEach(function(t){
 if(staffOrb10[t[0]]&&staffOrb10[t[0]].isActive())return
 var old=locals.filter(function(n){return n.isActive()&&n.getId()===t[0]&&hallOrb10(n)})[0]
 staffOrb10[t[0]]=old||spawnOrb10(t[0],t[1],t[2])
 })
}
function noteOrb10(g){
 return 'Yellow '+g.points[0]+' / green '+g.points[1]+' | '+Math.ceil(max(0,g.end-step5)*0.6)+'s | '+(g.pull?'attract':'repel')
}
function finishOrb10(g,reason){
 if(!g||roundOrb10!==g)return
 roundOrb10=null
 g.objs.forEach(function(n){try{if(n&&n.isActive())n.clear()}catch(e){err2('orbCleanup',e)}})
 if(g.p.isActive())msg6(g.p,reason+' '+noteOrb10(g)+'. Practice only.')
}
function startOrb10(p,side){
 if(!hallOrb10(p))return
 if(roundOrb10){msg6(p,roundOrb10.p===p?noteOrb10(roundOrb10):'The practice lanes are in use.');return}
 if(p.getSkills().getLevel(20)<50){msg6(p,'You need level 50 Runecrafting.');return}
 if(p.inCombat()||p.isTeleporting()||p.getLocks().isInteractionLocked()||rosters9.containsKey(p)||p.getExtension(BH7.class)){msg6(p,'Finish your current activity first.');return}
 var g={p:p,side:side,pull:true,points:[0,0],objs:[],end:step5+150,next:0,ai:step5+22,wall:0}
 roundOrb10=g
 try{
 g.objs.push(spawnOrb10(8023,1692,5471))
 g.objs.push(spawnOrb10(8027,1700,5472))
 g.objs.push(spawnOrb10(side?8020:8019,1696,5472))
 p.getProperties().setTeleportLocation(locOrb10(1696,5474))
 msg6(p,'You are '+(side?'green':'yellow')+'. Get three goals in 90 seconds. No token rewards in practice.')
 msg6(p,'Pull your orb toward the centre from its inner side, or change wand and push from outside. Repel their orb to defend.')
 msg6(p,'The portal marks both goals. Enter it or use ::orbs leave to stop.')
 }catch(e){finishOrb10(g,'Could not open the field.');throw e}
}
function moveOrb10(g,i,dx){
 var b=g.objs[i],x=b.getLocation().getX(),y=i?5472:5471
 if(!dx||x+dx<1692||x+dx>1700){msg6(g.p,'Move to the other side of the orb or change your wand.');return}
 if(x+dx===1696){
 g.points[i]++
 if(g.points[i]>=3){finishOrb10(g,g.side===i?'You win!':'Your opponent wins.');return}
 msg6(g.p,(i?'Green':'Yellow')+' scores! '+noteOrb10(g));b.teleport(locOrb10(i?1700:1692,y))
 }else b.teleport(locOrb10(x+dx,y))
}
function clickOrb10(p,n,op){
 var g=roundOrb10,i=g&&g.objs.indexOf(n)
 if(!g||g.p!==p||!hallOrb10(p)||i<0||i!==2&&step5<g.next)return
 if(i===2){finishOrb10(g,'Practice ended.');return}
 g.next=step5+2
 if(op==='change-wand'){
 g.pull=!g.pull;g.objs[0].transform(g.pull?8023:8024);g.objs[1].transform(g.pull?8027:8028)
 msg6(p,g.pull?'Attractor selected.':'Repeller selected.');return
 }
 if(op!==(g.pull?'attract':'repel'))return
 var dx=p.getLocation().getX()-n.getLocation().getX()
 if(!dx){msg6(p,'Stand east or west of the orb to guide it.');return}
 p.faceLocation(n.getLocation());p.animate(new Anim(791));moveOrb10(g,i,(dx>0?1:-1)*(g.pull?1:-1))
}
;[8023,8024,8027,8028].forEach(function(id){listen9(id,2,id%2?'attract':'repel',clickOrb10);listen9(id,2,'change-wand',clickOrb10)})
;[8019,8020].forEach(function(id){listen9(id,2,'enter',clickOrb10)})
function wallOrb10(p){
 var g=roundOrb10
 if(!g||p!==g.p||!hallOrb10(p)){msg6(p,'Barriers can be used during orb practice.');return}
 if(g.wall>step5){msg6(p,'The generator is recharging.');return}
 g.wall=step5+65;g.ai+=12;msg6(p,'Your barrier delays the opposing wizard.')
}
;[13647,13648].forEach(function(id){listen9(id,0,'make-barrier',function(p){if(p.getInventory().getAmount(id))wallOrb10(p)})})
function exchangeOrb10(p,n){
 if(!hallOrb10(p)||distance(p,n)>4)return
 var inv=p.getInventory()
 if(!menu9(p,'Guild tokens '+inv.getAmount(13650),['1 pure essence - 1 token','10 pure essence - 10 tokens','Cancel'],function(i){
 if(!hallOrb10(p)||distance(p,n)>4||i===2)return
 var count=i?10:1
 if(inv.freeSlots()<count||inv.getAmount(13650)<count){msg6(p,'Check your guild tokens and free inventory space.');return}
 if(!use5(p,13650,count))return
 if(!add6(p,7936,count)){add6(p,13650,count);return}
 msg6(p,'Exchanged '+count+(count===1?' token':' tokens')+' for '+count+' pure essence.')
 }))msg6(p,'Close the current dialogue first.')
}
listen9(8032,2,'exchange',exchangeOrb10)
function joinOrb10(p,n){
 if(!hallOrb10(p)||distance(p,n)>4)return
 var id=n.getId()
 if(id===8030||id===8031){startOrb10(p,id-8030);return}
 if(!menu9(p,'Orb practice - choose a team',['Yellow','Green','Cancel'],function(i){if(i<2&&distance(p,n)<=4)startOrb10(p,i)}))msg6(p,'Close your current dialogue first.')
}
;[8029,8030,8031,8032,8033,8034,8035,8036,8037,8038,8039,8040].forEach(function(id){
 if(id!==8029&&id!==8032)listen9(id,2,id<8032?'join':'join-game',joinOrb10)
 listen9(id,2,'talk-to',function(p,n){
 if(!hallOrb10(p)||distance(p,n)>4)return
 if(id===8032){msg6(p,'Practice grants no tokens. I exchange existing guild tokens for pure essence.');return}
 if(id===8029){msg6(p,'The team wizards are to the south. Aim for the centre and keep the other colour out.');return}
 msg6(p,'Practice with Vief for yellow or Acantha for green. Use Join or Join-game to start.')
 })
})
cmd6('orbs',function(p,k,a,say){
 var g=roundOrb10
 if(!g||g.p!==p){say('Use Join at Vief or Acantha in the Runecrafting Guild. Practice only.');return}
 if(a[0]==='leave')finishOrb10(g,'Withdrew.')
 else if(a[0]==='barrier')wallOrb10(p)
 else say(noteOrb10(g)+' | ::orbs barrier | ::orbs leave')
})
var beforeOrb10=run9
run9=function(){
 beforeOrb10()
 try{
 if(step5>20&&(!staffOrb10[8033]||step5%500===25)&&step5%5===0)wizardsOrb10()
 var g=roundOrb10
 if(!g)return
 if(!hallOrb10(g.p)||!alive2(g.p)||g.p.inCombat()||g.objs.some(function(n){return !n.isActive()})){finishOrb10(g,'Left the field.');return}
 if(step5>=g.end){finishOrb10(g,g.points[0]===g.points[1]?'Draw.':g.points[g.side]>g.points[1-g.side]?'You win!':'Your opponent wins.');return}
 if(step5>=g.ai){g.ai=step5+12;moveOrb10(g,1-g.side,g.side?1:-1)}
 }catch(e){err2('orbPractice',e);if(roundOrb10)finishOrb10(roundOrb10,'Practice stopped.')}
}

