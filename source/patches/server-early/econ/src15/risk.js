// Explicit entry, bounded arena, ordinary combat and death. No player skull flags overwritten.
var pit8=[2880,5908,0],riskPlayer8=null,attackOpt8=J('core.game.interaction.Option')._P_ATTACK
outposts8[42]=['Risk',2878,5908,10,85];outposts8[43]=['Risk',2882,5908,10,92]
function entrants8(){
 var list=pack7.filter(function(v){return v&&v.role===10&&activeWorker(v)&&!v.dead&&!v.retire&&alive2(v.b)&&area8(v.b,pit8,9)}).map(function(v){return v.b})
 if(riskPlayer8&&alive2(riskPlayer8.p)&&area8(riskPlayer8.p,pit8,9))list.push(riskPlayer8.p)
 return list
}
function pitFight8(x,y){
 if(!x||!y||x===y||!area8(x,pit8,9)||!area8(y,pit8,9)||!GW.getSettings().getWild_pvp_enabled())return false
 var a=entrants8();return a.indexOf(x)>=0&&a.indexOf(y)>=0
}
function exitRisk8(p){
 if(!riskPlayer8||riskPlayer8.p!==p)return
 var old=riskPlayer8.old,set=riskPlayer8.set;riskPlayer8=null;if(!set)return
 if(p.isActive()&&p.getInteraction().get(attackOpt8.getIndex())===attackOpt8){p.getInteraction().remove(attackOpt8);if(old)p.getInteraction().set(old)}
}
function riskTick8(){
 var r=riskPlayer8
 if(!r)return
 var p=r.p
 if(!alive2(p)){exitRisk8(p);return}
 if(step5-r.start<8)return
 if(!area8(p,pit8,9)){
 exitRisk8(p)
 if(area8(p,pit8,42)&&!p.inCombat())p.getProperties().setTeleportLocation(new L(3272,3690,0))
 return
 }
 if(config7().count<43&&!p.inCombat()&&!cp7(p).isAttacking()){danger8(p,'leave');return}
 if(!r.set){r.old=p.getInteraction().get(attackOpt8.getIndex());p.getInteraction().set(attackOpt8);r.set=true}
}
function danger8(p,op){
 if(op==='leave'&&riskPlayer8&&riskPlayer8.p===p){
 if(p.inCombat()||cp7(p).isAttacking()||p.isTeleBlocked()||!alive2(p)){msg6(p,'Finish combat before leaving.');return}
 exitRisk8(p);p.getProperties().setTeleportLocation(new L(3272,3690,0));return
 }
 if(op!=='risk'||!area8(p,[3273,3693,0],5)||!(ctx6(p).confirm8>step5)){msg6(p,'Use the dangerous portal first, then confirm within 30 seconds.');return}
 if(guest8||riskPlayer8||!portalReady11(p)||p.getLocks().isInteractionLocked()||p.getExtension(BH7.class)||!GW.getSettings().getWild_pvp_enabled()||!entrants8().length){msg6(p,'No available match. Check ::wildbots 46 and finish any other activity.');return}
 ctx6(p).confirm8=0;riskPlayer8={p:p,start:step5};p.getProperties().setTeleportLocation(spot(pit8))
 msg6(p,'Dangerous free-for-all. Attack nearby entrants. Use ::wildgame leave when out of combat.')
}
function riskBot8(v){
 var b=v.b
 if(!area8(b,pit8,9)){if(!b.inCombat())v.retire=true;return}
 eat5(v)
 if(cp7(b).isAttacking()||step5-v.born<23)return
 if(riskPlayer8&&cp7(riskPlayer8.p).getVictim()===b&&pitFight8(b,riskPlayer8.p)){attack5(v,riskPlayer8.p);return}
 var foes=entrants8().filter(function(p){return p!==b&&pitFight8(b,p)&&(!p.inCombat()||cp7(p).getVictim()===b)})
 if(foes.length){var p=choose(foes);attack5(v,p);if(!v.pit){v.pit=true;count8('Risk bouts')}}
}
function extras8(p,o,worker){
 var id=o.getId()
 if(distance(p,o)>3||!p.isActive()||p.inCombat()||p.isTeleporting()||p.getInterfaceManager().isOpened()||p.getLocks().isInteractionLocked())return
 if(id===39830){
 var deposit=handlers6.get('1:39830:deposit');if(!deposit)return
 deposit.getHandler().invoke(p,o,java.lang.Integer.valueOf(0))
 var ui=p.getInterfaceManager().getOpened()
 if(!ui||ui.getId()!==11)return
 var bag=p.getInventory()
 for(var i=27;i>=0;i--){var it=bag.get(i);if(it)p.getBank().addItem(i,bag.getAmount(it.getId()))}
 p.getInterfaceManager().close();return
 }
 if(id===14428){
 var c=worker||ctx6(p),inv=p.getInventory(),s=p.getSkills()
 if(c.fish8>step5)return
 if(s.getLevel(10)<53||!inv.getAmount(1585)||!inv.getAmount(313)||!inv.freeSlots()){msg6(p,'You need 53 Fishing, an oily fishing rod, bait and a free slot.');return}
 c.fish8=step5+12;p.animate(new Anim(623))
 if(!use5(p,313))return
 if(!addItem5(p,2148))addItem5(p,313)
 else{p.getSkills().addExperience(10,30);if(!worker)msg6(p,'You catch a raw lava eel.')}
 }
}

