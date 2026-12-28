// Restore native reciprocal hunter/target links for a third (or later)
// entrant. The native selector only sees unclaimed targets and skips self.
var Hint10=J('core.game.node.entity.player.link.HintIconManager')
function inCrater10(p,h,players){
 return alive2(p)&&!p.isTeleporting()&&p.getExtension(BH7.class)===h&&players.containsKey(p)&&h.getType().getZone().insideBorder(p.getLocation())
}
function hunterLink10(players,p,q){
 var e=players.get(p)
 e.setTarget(q);players.get(q).setHunter(p)
 p.getHintIconManager().clear()
 Hint10.registerHintIcon(p,q)
 e.update(p)
}
function joinCycle10(h,players,p){
 var e=players.get(p)
 if(e.getTarget()||e.getHunter()||players.size()<3)return
 // Split one bot-only link. Human vs human assignments are untouched.
 var a=null,b=null,best=999
 for each(var v in Java.from(players.keySet().toArray())){
 if(v===p||!pack7.some(function(o){return o&&o.b===v})||!inCrater10(v,h,players))continue
 var t=players.get(v).getTarget()
 if(!t||t===p||t===v||!pack7.some(function(o){return o&&o.b===t})||!inCrater10(t,h,players)||players.get(t).getHunter()!==v)continue
 var d=distance(p,t)
 if(d<best){best=d;a=v;b=t}
 }
 if(!a)return
 if(cp7(a).getVictim()===b){cp7(a).stop();a.getWalkingQueue().reset()}
 hunterLink10(players,p,b);hunterLink10(players,a,p)
 count8('Crater new targets')
}
function balanceCrater10(){
 var done=[]
 pack7.forEach(function(v){
 if(!v||v.role!==5||!activeWorker(v))return
 var h=v.b.getExtension(BH7.class)
 if(!h||done.indexOf(h)>=0)return
 done.push(h)
 var roster=entries7.get(h)
 if(roster.size()<2)return
 for each(var p in Java.from(roster.keySet().toArray())){
 if(!inCrater10(p,h,roster))continue
 if(!p.getInteraction().get(attackOpt8.getIndex()))p.getInteraction().set(attackOpt8)
 joinCycle10(h,roster,p)
 }
 })
}
function reactCrater10(v,h,e){
 var b=v.b,c=cp7(b),roster=entries7.get(h)
 if(!inCrater10(b,h,roster))return false
 var t=e.getTarget(),foe=null
 for each(var p in Java.from(roster.keySet().toArray())){
 if(p===b||!inCrater10(p,h,roster)||distance(p,b)>13)continue
 if(cp7(p).getVictim()===b&&(!p.isArtificial()||!pack7.some(function(o){return o&&o.b===p}))){foe=p;break}
 }
 if(!foe&&t&&inCrater10(t,h,roster)&&!pack7.some(function(o){return o&&o.b===t})&&distance(b,t)<=10)foe=t
 if(!foe)return false
 if(Number(foe.getAttribute('bh_joined')||0)>GW.getTicks())return true
 if(c.getVictim()!==foe||!c.isAttacking())attack5(v,foe)
 return true
}

