// Match state is scoped to participants. No inventory is confiscated.
var rosters9=new java.util.IdentityHashMap(),field9=null,seen9={},SCB9=J('core.game.node.scenery.SceneryBuilder'),opt9=J('core.game.interaction.Option')._P_ATTACK
for(var ix9=46;ix9<54;ix9++)outposts8[ix9]=['Clay',3134+ix9%2,3635,9,75+ix9%21]
function tile9(x,y){return new L(x,y,0)}
function walk9(u,l){if(!u.v||u.b.getWalkingQueue().hasPath())return;travel2(u.v,l)}
function put9(u,l){u.b.getWalkingQueue().reset();u.b.getProperties().setTeleportLocation(l)}
function tell9(u,line){if(!u.v)msg6(u.b,line)}
function safePair9(x,y){
 if(!rosters9||!rosters9.size())return false
 var a=rosters9.get(x),b=rosters9.get(y)
 return !!(a&&y instanceof Player5||b&&x instanceof Player5)
}
function event9(p,e){
 var n=String(e.getClass().getSimpleName())
 if(n==='XPGainEvent'){gain9(p,e);return}
 if(n!=='InteractionEvent')return
 var o=String(e.getOption()).toLowerCase(),b=e.getTarget()
 if(o!=='attack'||!(b instanceof Player5))return
 var u=rosters9.get(p),enemy=rosters9.get(b)
 if(u||enemy)return
 if(!deep7(p)||!b.isArtificial())return
 var c=ctx6(p);if(c.help9>step5)return
 c.help9=step5+6
 if(!valid7(p,b)){msg6(p,'Check wilderness level, combat level difference and distance.');return}
 if(at6(p,[3104,3933,0],20)||at6(b,[3104,3933,0],20)){
 if(!p.getProperties().getAutocastSpell())msg6(p,'Mage Arena allows magic only. Select a combat spell or use autocast.')
 }
 if(b.inCombat()&&cp7(b).getVictim()!==p)msg6(p,'That opponent is already fighting. Single combat may prevent your attack.')
}
function recover9(p){
 var mark=p.getAttribute('/save:wild-match9')
 if(!mark||rosters9.containsKey(p))return
 if(p.isActive()&&alive2(p)&&!p.inCombat()){
 var l=p.getLocation()
 if(String(mark)==='Clay'&&l.getX()<2048&&l.getY()<3000)p.getProperties().setTeleportLocation(tile9(3134,3635))
 if(String(mark)==='Fog'&&at6(p,[1661,5695,0],45))p.getProperties().setTeleportLocation(tile9(1717,5598))
 p.removeAttribute('wild-match9')
 }
}
function member9(g,v,p){
 var b=v?v.b:p,idx=g.list.length
 var u={b:b,v:v,g:g,side:idx%2,index:idx,score:0,old:b.getInteraction().get(0),old4:b.getInteraction().get(4),old5:b.getInteraction().get(5),hp:99,ready:0,target:null}
 g.list.push(u);rosters9.put(b,u);setMatchOptions10(u);b.getWalkingQueue().reset()
 return u
}
function nearLobby9(k,p){return k==='Fog'?at6(p,[1719,5598,0],6):at6(p,[3133,3635,0],6)}
function start9(k,p){
 var fog=k==='Fog',bots=squad8(k),req=2
 if(bots.length<req){if(p)msg6(p,'Waiting for competitors. Use ::wildbots 54 and allow one minute.');return}
 if(p){
 if(guest8||riskPlayer8||!idle6(p)||!nearLobby9(k,p)||p.getLocks().isInteractionLocked()||p.getExtension(BH7.class)){msg6(p,'Finish other activities and stand by the entrance.');return}
 if(!fog&&(p.getInventory().freeSlots()!==28||Java.from(p.getEquipment().toArray()).some(Boolean)||p.getFamiliarManager().hasFamiliar())){msg6(p,'Bank inventory and equipment and dismiss followers before joining Stealing Creation.');return}
 }
 if(!fog&&!field9)makeField9()
 if(matches8[k])close9(matches8[k],'New match requested.')
 var g={nine:true,key:k,guest:p,list:[],start:step5+8,done:false,round:0}
 matches8[k]=g
 if(p){watch6(p);guest8=g;member9(g,null,p);p.setAttribute('/save:wild-match9',new java.lang.String(k))}
 if(!fog&&p)bots=bots.slice(0,bots.length-1)
 bots.slice(0,fog?(p?1:2):10).forEach(function(v){member9(g,v)})
 if(fog)round9(g);else beginClay9(g)
}
function close9(g,why){
 if(!g||g.done)return
 g.done=true;var k=g.key,score=board8(g)
 delete matches8[k];next8[k]=step5+25
 if(guest8===g)guest8=null
 if(!why){count8(k+' finishes');previous8[k]=score.slice(0,160)}
 g.list.forEach(function(u){
 rosters9.remove(u.b)
 if(!u.b.isActive())return
 if(!u.v)u.b.removeAttribute('wild-match9')
 clearMatchOptions10(u)
 if(!alive2(u.b)||u.b.inCombat())return
 if(u.v||inside9(g,u.b)||u.b.isTeleporting()&&step5<=g.start)put9(u,u.v?u.v.home:k==='Fog'?tile9(1717,5598):tile9(3134,3635))
 })
 if(g.guest&&g.guest.isActive()){
 if(why){if(k==="Fog"&&(why==="Forfeited."||why==="Withdrew."||why==="Left practice.")){var wallet=purse9(g.guest);wallet.games9.rating=max(0,wallet.games9.rating-10);g.guest.getSavedData().getActivityData().setFogRating(wallet.games9.rating);keep6(g.guest,wallet)}msg6(g.guest,why+' No payout.');return}
 if(k==='Fog')payFog9(g);else payClay9(g)
 }
}
function inside9(g,b){return g.key==='Fog'?at6(b,[1661,5695,0],39):field9&&distanceLoc(b.getLocation(),field9.center)<=19}
function run9(){
 if(!last)return
 ;['Fog','Clay'].forEach(function(k){
 var g=matches8[k]
 try{
 if(!g){if(step5%20===0&&step5>85&&!(next8[k]>step5)&&squad8(k).length>=2)start9(k,null);return}
 if(step5<g.start)return
 var waiting11=false
 for(var j11=0;j11<g.list.length;j11++){
 var unit11=g.list[j11],actor11=unit11.b,bot11=unit11.v
 if(!alive2(actor11)||actor11.inCombat()){close9(g,'Contestant entered outside combat or disconnected.');return}
 if(bot11&&(!activeWorker(bot11)||bot11.retire||pack7.indexOf(bot11)>=config7().count)){close9(g,'Bot roster changed.');return}
 if(inside9(g,actor11))continue
 // A path around scenery can briefly overshoot the compact clay field.
 // Only recover an active match bot still in this region, never the player.
 if(k==='Clay'&&bot11&&distanceLoc(actor11.getLocation(),field9.center)<=23&&(unit11.recover11||0)<3){
 unit11.recover11=(unit11.recover11||0)+1
 unit11.source=null;unit11.target=null;unit11.job=unit11.bag.length?'deposit':'gather'
 put9(unit11,field9.bases[unit11.side].l.transform(unit11.side?-2:2,0,0))
 count8('clay path returns');waiting11=true;continue
 }
 close9(g,bot11?'Bot left the match area.':'You left the match area.');return
 }
 if(waiting11)return
 if(g.guest)setMatchOptions10(g.list[0]);if(k==='Fog')fogTick9(g);else clayTick9(g)
 }catch(e){err2(k+'9',e);next8[k]=step5+150;if(matches8[k])close9(matches8[k],'Match stopped.')}
 })
}
function listen9(id,t,op,fn){
 if(IL6.get(id,t,op)||handlers6.containsKey(t+':'+id+':'+op))return
 var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,node){try{fn(p,node,op)}catch(e){err2('option9',e)}return true}})
 IL6.add(id,t,Java.to([op],'java.lang.String[]'),new F())
}
function help9(k,p,a,say){
 var op=(a[0]||'').toLowerCase(),g=matches8[k],u=rosters9.get(p)
 if(op==='join'){start9(k,p);return}
 if(op==='leave'&&u&&u.g.key===k){close9(u.g,'Forfeited.');return}
 if(/^(shop|buy|claim|balance|repair|transform|charges|revert)$/.test(op)){shop9(k,p,a,say);return}
 if(!u||u.g.key!==k){
 say(k==='Fog'?'::fog join at 1719,5598 | shop | balance | claim':'::sc join empty-handed at 3133,3635 | shop | balance | transform')
 if(g)say(board8(g).slice(0,165));return
 }
 if(k==='Fog')fogCmd9(u,op,a);else clayCmd9(u,op,a)
}
cmd6('fog sc',function(p,k,a,say){help9(k==='fog'?'Fog':'Clay',p,a,say)})


// These are per-contest Option instances. Never change the server's shared
// Attack handler, PVP eligibility or a non-participant's interaction slots.
function action10(p,b,op){
 var u=rosters9.get(p),q=rosters9.get(b)
 if(!u||!q||u.g!==q.g||u===q||u.g.done){msg6(p,'This opponent is not in your match.');return}
 var g=u.g
 if(!inside9(g,p)||!inside9(g,b)||step5<g.start||!alive2(p)||!alive2(b)){tell9(u,'Wait for the round to start.');return}
 if(op==='supplies'){supplies10(u);return}
 if(g.key==='Fog'){
 if(u!==g.hunter){tell9(u,'You are hunted. Hold the stone and evade the hunter.');return}
 if(q.hidden>step5){tell9(u,'Your opponent is sheltered.');return}
 if(p.getProperties().getAutocastSpell())u.style='magic'
 if(distance(p,b)>(u.style==='melee'?1:9))travel2(u,b.getLocation())
 tell9(u,'Hunting '+nick(b)+' with '+u.style+'. Get within '+(u.style==='melee'?1:9)+' tiles.');return
 }
 if(u.side===q.side){tell9(u,'That player is on your team.');return}
 u.source=null;u.target=null
 if(op==='pickpocket'){duel9(u,q,true);return}
 if(q.safe>step5||dist9(q,field9.bases[q.side])<=2){tell9(u,'Your opponent is protected at the base.');return}
 u.target=q
 if(distance(p,b)>(u.wep&&u.style!=='weapon'?7:1))travel2(u,b.getLocation())
 tell9(u,'Attacking '+nick(b)+'. Get within '+(u.wep&&u.style!=='weapon'?7:1)+' tiles.')
}
function matchOption10(label,idx){
 var H=Java.extend(J('core.game.interaction.OptionHandler'),{
 isWalk:function(){return false},isDelayed:function(){return false},
 newInstance:function(){return this},
 handle:function(p,q){try{action10(p,q,label.toLowerCase())}catch(e){err2('matchOption10',e)}return true}
 })
 var opt=new (J('core.game.interaction.Option'))(label,idx)
 opt.setHandler(new H())
 return opt
}
var attack10=matchOption10('Attack',0),steal10=matchOption10('Pickpocket',4),supply10=matchOption10('Supplies',5)
function setMatchOptions10(u){
 var ip=u.b.getInteraction()
 if(ip.get(5)!==supply10)ip.set(supply10)
 if(ip.get(0)!==attack10)ip.set(attack10)
 if(u.g.key==='Clay'&&ip.get(4)!==steal10)ip.set(steal10)
}
function clearMatchOptions10(u){
 var ip=u.b.getInteraction()
 if(ip.get(5)===supply10){ip.remove(supply10);if(u.old5)ip.set(u.old5)}
 if(ip.get(0)===attack10){ip.remove(attack10);if(u.old)ip.set(u.old)}
 if(ip.get(4)===steal10){ip.remove(steal10);if(u.old4)ip.set(u.old4)}
}

function supplies10(u){
 var p=u.b,g=u.g,round=g.round
 function valid(){return !g.done&&g.round===round&&rosters9.get(p)===u&&inside9(g,p)}
 function act(op){if(valid())fogCmd9(u,op)}
function more13(){
 var clay=g.key==='Clay',labels=clay?['Check status','Find resources','Leave match','Back']:['Check status','Leave match','Back']
 menu9(p,'Match options',labels,function(i){
 if(!valid())return
 if(i===0){if(clay)clayCmd9(u,'status',[]);else act('status');return}
 if(clay&&i===1){clayCmd9(u,'guide',[]);return}
 if(i===labels.length-1){supplies10(u);return}
 if(i===labels.length-2)menu9(p,'Forfeit this match and return to the lobby?',['Stay','Leave'],function(j){if(valid()&&j===1&&g.guest===p)close9(g,'Forfeited.')})
 })
}
 if(g.key==='Fog'){
 var actions=['heal','orb','status',u===g.hunter?'styles':'stone']
 var opts=['Bandage ('+u.band+')',u.orb?'Teleport to centre':'Orb already used','Match options',u===g.hunter?'Combat style':'Take stone by dispenser']
 menu9(p,'Your supplies',opts,function(i){
 if(!valid())return
 if(i===2){more13();return}
 if(actions[i]==='styles')menu9(p,'Hunting style',['Melee','Range','Magic'],function(j){act(['melee','range','magic'][j])})
 else act(actions[i])
 })
 return
 }
 function chooseSupply(page){
 var kinds=[];u.bag.forEach(function(q){if(q.kind!=='clay'&&kinds.indexOf(q.kind)<0)kinds.push(q.kind)})
 if(!kinds.length){tell9(u,'No crafted supplies. Use clay at a creation kiln.');return}
 var opts=kinds.slice(page,page+4)
 if(kinds.length>page+4)opts.push('More')
 if(opts.length===1)opts.push('Cancel')
 menu9(p,'Use an item',opts,function(i){
 if(!valid()||opts[i]==='Cancel')return
 if(opts[i]==='More')chooseSupply(page+4)
 else clayCmd9(u,'use',['use',opts[i]])
 })
 }
 menu9(p,'Your supplies',['View bag','Use an item','Eat ('+u.food+')','Match options','Stop action'],function(i){
 if(!valid())return
 if(i===3){more13();return}
 if(i===1)chooseSupply(0)
 else clayCmd9(u,['bag','','eat','status','stop'][i],[])
 })
}

