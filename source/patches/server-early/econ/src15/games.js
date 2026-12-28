// Clan Wars lobby is inside the level 20+ Wilderness rectangle.
// SkullManager applies a regional teleport lock even when this room disables
// Wilderness. Only allow local portal admission here. Never clear a lock.
function portalReady11(p){
 if(idle6(p))return true
 var l=p.getLocation(),s=p.getSkullManager(),locks=p.getLocks()
 if(l.getZ()!==0||l.getX()<3264||l.getX()>3279||l.getY()<3672||l.getY()>3695||!s.isWildernessDisabled())return false
 if(!locks.isTeleportLocked()||locks.isMovementLocked()||locks.isInteractionLocked()||field5(J('core.game.node.entity.Entity'),'timers').get(p).getTimer('teleblock'))return false
 return p.isActive()&&!p.inCombat()&&!cp7(p).isAttacking()&&!p.isTeleporting()&&!p.getExtension(Duel.class)&&!p.getExtension(PC.class)&&!p.getAttribute('ft-session')&&!p.getAttribute('fight_caves')&&!p.getInterfaceManager().isOpened()
}
// Shared game lobby and unranked sparring.
var matches8={},guest8=null,previous8={},next8={},rules8={
 Spar:{home:[2860,5924,0],entry:[2860,5924,0],back:[3270,3689,0],radius:39,help:'Practice melee. Move beside rivals to strike automatically. First to 5 knockouts.'}
}
function area8(b,l,r){return distanceLoc(b.getLocation(),spot(l))<=r}
function say8(g,line){if(g.guest&&g.guest.isActive())msg6(g.guest,line)}
function board8(g){return g.key+' '+g.list.map(function(u){return nick(u.b)+' '+u.score}).join(' / ')}
function end8(g,why){
 if(g&&g.nine){close9(g,why);return}
 if(!g)return
 var score=board8(g),def=rules8[g.key]
 if(!why){count8(g.key+' matches');previous8[g.key]=score}
 say8(g,why||('Final '+score))
 if(g.guest){
 var p=g.guest
 if(p.isActive()&&def.back&&area8(p,def.home,def.radius)&&!p.inCombat()&&!p.isTeleporting()&&alive2(p))p.getProperties().setTeleportLocation(spot(def.back))
 guest8=null
 }
 g.list.forEach(function(u){if(u.v&&activeWorker(u.v))u.b.getWalkingQueue().reset()})
 delete matches8[g.key];next8[g.key]=step5+16
}
function squad8(k){return pack7.filter(function(v,i){return v&&v.role===9&&v.site[0]===k&&activeWorker(v)&&alive2(v.b)&&!v.retire&&i<config7().count})}
function play8(k,p){
 if(k==='Clay'||k==='Fog'){start9(k,p);return}
 var team=squad8(k),def=rules8[k]
 if(team.length<2){if(p)msg6(p,'Waiting for opponents. Use ::wildbots 40 and allow a minute.');return}
 if(p){
 if(guest8||!portalReady11(p)||p.getLocks().isInteractionLocked()||p.getExtension(BH7.class)){msg6(p,'Finish your current activity first.');return}
 if(matches8[k])end8(matches8[k],'Practice paused.')
 }
 var g={key:k,list:[],start:step5+8,guest:p,round:0}
 function add(b,v){g.list.push({b:b,v:v,score:0,hp:5,phase:0})}
 if(p)add(p,null)
 team.slice(0,p&&k==='Fog'?1:2).forEach(function(v){add(v.b,v);v.b.getWalkingQueue().reset()})
 matches8[k]=g
 if(p){guest8=g;if(def.back)p.getProperties().setTeleportLocation(spot(def.entry))
 say8(g,'Local '+k+' practice. '+def.help);say8(g,'::wildgame score or ::wildgame leave. No item rewards.')}
}
function stepTo8(u,l){
 if(!u.v||u.b.getWalkingQueue().hasPath())return
 travel2(u.v,spot(l))
}
function game8(g){
 var k=g.key,a=g.list,t=step5-g.start,def=rules8[k]
 if(t<0)return
 if(a.some(function(u){return !alive2(u.b)||u.v&&(!activeWorker(u.v)||u.v.retire)||u.b.inCombat()||!area8(u.b,def.home,def.radius)})){end8(g,'Practice ended. A participant left the field.');return}
 {
 a.forEach(function(u){
 if(u.wait>step5)return
 var targets=a.filter(function(o){return o!==u&&!(o.wait>step5)})
 targets.sort(function(x,y){return distance(x.b,u.b)-distance(y.b,u.b)})
 var q=targets[0];if(!q)return
 var p=q.b.getLocation()
 if(distance(q.b,u.b)>1){if(a.length===2&&a[0]===u)return;stepTo8(u,[p.getX(),p.getY(),0]);return}
 u.b.animate(new Anim(422));count8('Spar hits')
 q.hp-=1+floor(Math.random()*2)
 if(q.hp<=0){u.score++;q.hp=5;q.wait=step5+12;say8(g,nick(u.b)+' tagged out '+nick(q.b)+'. '+board8(g))}
 })
 if(t>=180||a.some(function(u){return u.score>=5})){end8(g);return}
 }
 if(t%32===0)say8(g,board8(g))
}
function tickGames8(){
 riskTick8()
 Object.keys(rules8).forEach(function(k){
 if(k!=='Spar')return
 var g=matches8[k]
 if(g){if(squad8(k).length<2)end8(g,'Roster closed.');else game8(g)}
 else if(!(next8[k]>step5)&&squad8(k).length>=2)play8(k,null)
 })
}
function stand8(k){return matches8[k]?board8(matches8[k]):previous8[k]||k+' waiting for a round.'}
function interact8(p,id){
 if(!last)return
 if(id===30205){msg6(p,stand8('Fog'));shop9('Fog',p,['balance'],function(s){msg6(p,s)});return}
 if(id===28194||id===38693){msg6(p,id===38693?stand8('Spar'):battle5?battleLine5():'No active league fixture.');return}
 if(id>=28209&&id<=28211){
 var key=['Low','Mid','High'][id-28209],team=pack7.filter(function(v){return v&&v.site[0]===key&&activeWorker(v)})
 msg6(p,key+' crater. '+team.length+' bots, '+team.filter(function(v){return cp7(v.b).isAttacking()}).length+' attacking. '+(stats8[key+' deaths']||0)+' bot deaths this boot.');return
 }
 if(id===38699&&area8(p,[3273,3693,0],6)){ctx6(p).confirm8=step5+50;msg6(p,'Dangerous arena. Bots attack you. Death can cost items. Type ::wildgame risk within 30 seconds to enter, or walk away.');return}
 if(guest8&&guest8.guest===p){if([30144,30145,38696,38697,39515].indexOf(id)>=0)end8(guest8,'Left practice.');else msg6(p,board8(guest8));return}
 if((id===38696||id===38697)&&riskPlayer8&&riskPlayer8.p===p){danger8(p,'leave');return}
 if(!(id===38698?portalReady11(p):idle6(p))||p.getLocks().isInteractionLocked())return
 if(id===30204&&area8(p,[3240,3575,0],6)){p.getProperties().setTeleportLocation(new L(1675,5598,0));msg6(p,'Use Go-through at the eastern passage to join. The stairs return to the Wilderness.');return}
 if(id===30203&&area8(p,[1673,5598,0],6)){p.getProperties().setTeleportLocation(new L(3240,3574,0));return}
 if(id===39515&&area8(p,[3133,3635,0],6))play8('Clay',p)
 if(id===38698&&area8(p,[3267,3693,0],6))play8('Spar',p)
 if(id===30224&&area8(p,[1719,5598,0],6))play8('Fog',p)
 if((id===30144||id===30145)&&area8(p,[1661,5695,0],45))p.getProperties().setTeleportLocation(new L(1717,5598,0))
 if((id===38696||id===38697)&&area8(p,[2860,5924,0],40))p.getProperties().setTeleportLocation(new L(3270,3689,0))
}
function register8(){
 var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,node){try{if(node.getId()===39830||node.getId()===14428)extras8(p,node);else interact8(p,node.getId())}catch(e){err2('portal8',e)}return true}})
 var options={14428:'bait',39830:'deposit-all',30203:'exit',30204:'enter',30205:'look-at',30224:'go-through',30144:'exit-through',30145:'exit-through',39515:'enter',38698:'enter',38699:'enter',38696:'escape',38697:'leave',38693:'use',28194:'use',28209:'view',28210:'view',28211:'view'}
 Object.keys(options).forEach(function(k){var id=+k,o=options[k]
 if(IL6.get(id,1,o)||IL6.get(o,1)||handlers6.containsKey('1:'+id+':'+o)||id!==30224&&defs6[1].getOptionHandler(id,o))return
 IL6.add(id,1,Java.to([o],'java.lang.String[]'),new F())
 })
}
cmd6('wildgame',function(p,k,a,say){
 var op=(a[0]||'').toLowerCase()
 if(op==='risk'||op==='leave'&&riskPlayer8&&riskPlayer8.p===p){danger8(p,op);return}
 if(op==='leave'&&!guest8&&idle6(p)){if(area8(p,pit8,42)){p.getProperties().setTeleportLocation(new L(3272,3690,0));return}if(area8(p,[1661,5695,0],42)){p.getProperties().setTeleportLocation(new L(1717,5598,0));return}}
 if(op==='leave'&&guest8&&guest8.guest===p){end8(guest8,'Withdrew.');return}
 if(op==='fog'&&area8(p,[1719,5598,0],6)){interact8(p,30224);return}
 if(op==='clay'&&area8(p,[3133,3635,0],6)){interact8(p,39515);return}
 if(op==='spar'&&area8(p,[3267,3693,0],6)){interact8(p,38698);return}
 Object.keys(rules8).forEach(function(key){say(stand8(key))})
 say('Games: fog at 1719,5598 | clay at 3133,3635 | spar at 3267,3693 | leave')
})
try{register8()}catch(e){err2('register8',e)}

