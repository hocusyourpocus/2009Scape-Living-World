var stream6=new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(java.util.Base64.getDecoder().decode(new java.lang.String(blob6))))
var book6=JSON.parse(String(new java.lang.String(stream6.readAllBytes(),'UTF-8')));stream6.close();blob6=null
var API6=J('core.api.ContentAPIKt'),EV6='core.game.event.',IL6=J('core.game.interaction.InteractionListeners'),session6={},safe6={},track6=['InteractionEvent','NPCKillEvent','ResourceProducedEvent','XPGainEvent','UseWithEvent','PickUpEvent','SelfDeathEvent','TeleportEvent']
var defs6=['Item','Scenery','NPC'].map(function(t){return J('core.cache.def.impl.'+t+'Definition')})
function ctx6(p){var k='p_'+nick(p);if(!session6[k]||session6[k].p!==p)session6[k]={p:p,events:[],trace:[],stages:{},page:0};return session6[k]}
function msg6(p,s){if(p.isArtificial())print('NOTE6 '+s);p.getPacketDispatch().sendMessage(String(s).slice(0,235))}
function norm6(a){return String(a).toLowerCase().replace(/[^a-z0-9]/g,'')}
function at6(p,l,r){return distanceLoc(p.getLocation(),spot(l))<=r}
function profile6(p){
 var raw=p.getAttribute('/save:frontier6')
 return raw?JSON.parse(String(raw)):{stories:{},friends:{},badges:{},renown:0}
}
function keep6(p,v){p.setAttribute('/save:frontier6',new java.lang.String(JSON.stringify(v)))}
function idle6(p){return p.isActive()&&!p.inCombat()&&!p.isTeleporting()&&!p.isTeleBlocked()&&!p.getExtension(Duel.class)&&!p.getExtension(PC.class)&&!p.getAttribute('ft-session')&&!p.getAttribute('fight_caves')&&!p.getInterfaceManager().isOpened()}
function jump6(p,loc){
 if(!idle6(p))return false
 var a=find5(spot(loc),3)
 return !!a&&p.getTeleporter().send(a,J('core.game.node.entity.player.link.TeleportManager$TeleportType').NORMAL)
}
function add6(p,id,n){var inv=p.getInventory(),old=inv.getAmount(id);if(!addItem5(p,id,n)||inv.getAmount(id)!==old+n){var d=inv.getAmount(id)-old;if(d>0)use5(p,id,d);return false}return true}
function ring6(a,line){a.push(line);if(a.length>50)a.shift()}
function watch6(p){
 var c=ctx6(p);if(c.watched)return;recover9(p)
 var Hook=Java.extend(J(EV6+'EventHook'),{process:function(player,e){
 try{if(ctx6(player).extra9)return;event9(player,e);notice6(player,e)}catch(err){err2('observer',err)}
 }})
 c.hook=new Hook()
 track6.forEach(function(n){p.hook(J(EV6+n).class,c.hook)})
 c.watched=true
}
function notice6(p,e){
 var c=ctx6(p),kind=String(e.getClass().getSimpleName()),line=kind
 if(kind==='InteractionEvent'){
 var t=e.getTarget(),id=t.getId(),o=String(e.getOption()).toLowerCase(),i=t instanceof Object5?1:t instanceof J('core.game.node.entity.npc.NPC')?2:t instanceof Item?0:-1
 line=(['Item','Object','NPC'][i]||'Node')+' '+id+' '+t.getName()+' '+o+' '+(t.getLocation()||p.getLocation())
 if(c.inspect||c.once){msg6(p,line);c.once=false}
 if(c.dev&&i>=0&&!/^(attack|take|examine|drop|walk here)$/.test(o)){
 var found=IL6.get(id,i,o)||IL6.get(o,i)||defs6[i].getOptionHandler(id,o)||handlers6.containsKey(i+':'+id+':'+o)
 if(!found){ring6(c.events,line);if(c.debug)msg6(p,'Check handler: '+line)}
 }
 }else if(kind==='UseWithEvent')line='Used '+e.getUsed()+' on '+e.getWith()
 else if(kind==='NPCKillEvent')line='Defeated '+e.getNpc().getName()+' #'+e.getNpc().getId()
 else if(kind==='XPGainEvent')line='Skill '+e.getSkillId()+' +'+e.getAmount()
 else if(kind==='PickUpEvent'||kind==='ResourceProducedEvent')line=kind+' '+e.getItemId()
 else if(kind==='SelfDeathEvent'||kind==='TeleportEvent')stopScene6(c)
 if(c.debug){ring6(c.trace,line);if(kind!=='InteractionEvent')msg6(p,line)}
 activity6(p,kind,e)
}
var handlers6=field5(IL6,'interactions').get(IL6.INSTANCE)
function snapshot6(p){var r=p.getQuestRepository(),out={};book6.q.forEach(function(row){var q=r.forIndex(row[1]);if(q)out[row[1]]=r.getStage(q)});return out}
function refresh6(p){var r=p.getQuestRepository();r.syncPoints();r.syncronizeTab(p)}
function match6(rows,s,idx){
 var a=norm6(s),partial=[],exact=null
 if(!a)return null
 rows.forEach(function(row){var n=norm6(row[idx]);if(n===a)exact=row;else if(n.indexOf(a)>=0)partial.push(row)})
 return exact||(partial.length===1?partial[0]:null)
}
function quest6(p,k,args,say,c){
 var r=p.getQuestRepository(),s=args.join(' '),id,q
 if(k==='savepoint'){c.cp=snapshot6(p);say('Saved native stages for this session. Inventory and rewards are separate.');return}
 if(k==='restorepoint'){
 if(!c.cp){say('No stage checkpoint this session.');return}
 var now=snapshot6(p),changed=Object.keys(now).filter(function(i){return now[i]!==c.cp[i]})
 if(changed.some(function(i){return now[i]>=100||c.cp[i]>=100})){say('Completion changed. Restore an offline backup to include rewards.');return}
 if(args[0]!=='confirm'){say(changed.length+' stages differ. ::restorepoint confirm to restore stages only.');return}
 changed.forEach(function(i){r.setStageNonmonotonic(r.forIndex(+i),c.cp[i])});refresh6(p);say('Stages restored: '+changed.length);return
 }
 var confirm=args[args.length-1]==='confirm'
 if(confirm)s=args.slice(0,-1).join(' ')
 if(/^\d+$/.test(s)){q=r.forIndex(+s);if(q)s=String(q.getQuest().name())}
 var row=match6(book6.quests,s,0)||match6(book6.quests,s,2)
 if(!row){say('Use the full title or ::quest index. For local stories use ::story.');return}
 var key=row[2],def=book6.q.filter(function(a){return a[0]===key})[0]
 if(!def){say(row[0]+' is unregistered. '+(row[4]?'Prerequisites: '+row[4]:row[5]));return}
 q=r.forIndex(def[1]);var stage=r.getStage(q),start=book6.starts[key],kit=book6.kits[key]
 if(k==='questinfo'){say(row[0]+' #'+def[1]+' stage '+stage+' / '+def[2]+' QP. '+(start?'Start: '+book6.names.npc[start]:'No start mapped.')+(kit?' Kit ready.':''));say('Gates: '+row[3]);return}
 if(k==='queststart'){
 if(!start){say('No verified starting NPC in the manifest.');return}
 say(jump6(p,JSON.parse(book6.live[start][0]))?'Near '+book6.names.npc[start]+'.':'Travel blocked.');return
 }
 if(k==='questitems'){
 if(!kit){say('No test kit for this quest yet.');return}
 var need=kit.map(function(x){return [x[0],max(0,x[1]-p.getInventory().getAmount(x[0]))]}).filter(function(x){return x[1]})
 if(need.reduce(function(a,x){return a+x[1]},0)>p.getInventory().freeSlots()){say('Make room for the kit first.');return}
 need.forEach(function(x){add6(p,x[0],x[1])});say('Supplied missing test materials for '+row[0]+'.');return
 }
 if(stage>=100){say('Completed quests are protected against duplicate rewards.');return}
 if(!confirm){say('Stage only. ::questreset '+def[1]+' confirm');return}
 r.setStageNonmonotonic(q,0);refresh6(p);say(row[0]+' stage reset. Quest-specific flags are unchanged.')
}
function dev6(p,k,args,say,c){
 if(k==='devmode'){c.dev=args[0]==='on'||args[0]!=='off'&&!c.dev;if(!c.dev)c.debug=c.inspect=c.once=false;say('Development mode '+(c.dev?'on. ::devhelp':'off'));return}
 if(k==='devhelp'){say('::devmode on | ::inspect on/off | ::questdebug | ::gaps | ::trace');say('::findnpc ::finditem ::findobject NAME | ::findanim ::findgfx ID');say('::questinfo ::queststart ::questitems ::questreset TITLE');say('::savepoint ::restorepoint | ::routes ::story ::living');return}
 if(!c.dev&&k!=='questinfo'&&k!=='inspect'){say('Use ::devmode on first.');return}
 if(k==='inspect'){c.inspect=args[0]==='on';c.once=!args.length;say(c.once?'Inspect next interaction.':'Inspect '+(c.inspect?'on':'off'));return}
 if(k==='questdebug'){c.debug=!c.debug;c.stages=snapshot6(p);say('Quest tracing '+(c.debug?'on':'off'));return}
 if(k==='trace'||k==='gaps'){var a=k==='trace'?c.trace:c.events;say(a.length+' recent '+(k==='trace'?'events':'handler candidates')+'.');a.slice(-7).forEach(say);return}
 if(k.indexOf('find')===0){
 var t=k.slice(4),id=Number(args[0]);if(t==='object')t='obj'
 if(t==='anim'||t==='gfx'){
 if(book6.ids[t].indexOf(id)<0||!idle6(p)){say('Choose a valid ID while idle.');return}
 if(t==='anim')p.animate(new Anim(id));else p.graphics(J('core.game.world.update.flag.context.Graphics').create(id));say(t+' #'+id);return
 }
 var n=book6.names[t],s=norm6(args.join(' ')),matches=Object.keys(n).filter(function(i){return i===s||s.length>1&&!/^\d+$/.test(s)&&norm6(n[i]).indexOf(s)>=0})
 say(matches.length+' results. First 6:');matches.slice(0,6).forEach(function(i){say(i+' '+n[i]+(t==='npc'&&book6.live[i]?' '+book6.live[i][0]:''))});return
 }
 quest6(p,k,args,say,c)
}
function cmd6(keys,fn){
 keys.split(' ').forEach(function(key){
 if(mapping.get(key)){log('Kept existing ::'+key);return}
 registerExtra(key,'::'+key,'Frontier',function(p,k,a,say){watch6(p);fn(p,k,Java.from(a).slice(1).map(String),say,ctx6(p))})
 })
}
cmd6('devhelp devmode inspect findnpc finditem findobject findanim findgfx questinfo questreset questitems queststart questdebug savepoint restorepoint gaps trace',dev6)
function tick6(){
 if(step5%20===0){traderTick6()
 var it=Repo.getPlayers().iterator()
 while(it.hasNext()){var p=it.next();if(p&&p.isActive()&&!p.isArtificial()&&p.isAdmin())watch6(p)}
 }
 Object.keys(session6).forEach(function(key){
 var c=session6[key],p=c.p
 if(!p.isActive()){releaseEscort6(c);disband6(c);if(c.hook)p.unhook(c.hook);delete session6[key];return}
 if(c.debug&&step5%10===0){
 var now=snapshot6(p);Object.keys(now).forEach(function(i){if(now[i]!==c.stages[i]){var s='Quest '+i+': '+c.stages[i]+' -> '+now[i];ring6(c.trace,s);msg6(p,s)}});c.stages=now
 }
 if((c.brewTB10||c.drillBA10||c.den11)&&!p.isTeleporting()&&!p.getProperties().getTeleportLocation()){
  if(c.brewTB10&&!validTB10(p))delete c.brewTB10
  if(c.drillBA10&&areaBA10(p)!==3)delete c.drillBA10
  if(c.den11&&(!denMM10(p)||p.getLocation().getY()<4991)){delete c.den11;p.removeAttribute('den-practice10')}
 }
 if(c.scene)sceneTick6(c)
 if(c.escort)follow6(c);if(c.party)patrol6(c);if(step5%20===0)socialTick6(c)
 })
}



