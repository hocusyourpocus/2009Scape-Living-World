// Living World V10.8. One saved balance, outside the three item containers.
var purse27=J('core.game.system.MoneyPouch')
;(function(){
 var key='money-pouch27',cap=2147483647,Trade=J('core.game.node.entity.player.link.request.trade.TradeModule')
 var Int=java.lang.Integer,Fn=J('kotlin.jvm.functions.Function4'),Cmd=J(cmd+'Command')
 function raw(p){var v=p.getAttribute(key);return v==null?'':String(v)}
 function read(t){
  if(t==='')return {v:1,gp:0,collect:true,log:[]}
  var s=JSON.parse(t)
  if(!s||s.v!==1||!valid(s.gp)||typeof s.collect!=='boolean'||!Array.isArray(s.log))throw Error('unreadable saved balance')
  return s
 }
 function valid(n){return typeof n==='number'&&n>=0&&n<=cap&&n===Math.floor(n)}
 function fmt(n){return String(n).replace(/\B(?=(\d{3})+(?!\d))/g,',')}
 function store(p,s){if(s==='')p.removeAttribute(key);else p.setAttribute('/save:'+key,new java.lang.String(s))}
 function tell(p,m){p.sendMessage(String(m))}
 function blocked(p){
  if(!p.isActive()||p.isArtificial())return 'Pouch unavailable.'
  if(wilderness6.isInZone(p)||p.getSkullManager().isWilderness()||p.getExtension(BH7.class)||p.getAttribute('clanwars13'))return 'Your pouch is locked here. Loose coins are at risk.'
  if(p.getSkills().getLifepoints()<1||p.getAttribute('state:death')||p.inCombat()||p.getProperties().getCombatPulse().isAttacking())return 'You cannot use the pouch in combat.'
  if(p.isTeleporting()||p.getProperties().getTeleportLocation())return 'Finish travelling first.'
  if(p.getExtension(Duel.class)||p.getExtension(PC.class)||p.getExtension(Trade.class)||warF.get(null).contains(p)||rosters9.containsKey(p)||p.getAttribute('ft-session')||p.getAttribute('fight_caves'))return 'Finish your activity before using your pouch.'
  if(!p.getBankPinManager().isUnlocked())return 'Unlock your bank PIN at a bank before using the pouch.'
  return ''
 }
 function manual(p){return blocked(p)||(p.getLocks().isInteractionLocked()?'Finish your current action first.':'')}
 function slots(inv){return Math.max(0,Number(inv.getMaximumAdd(new Item(995,1))))}
 function slot(inv){for(var i=0;i<28;i++){var q=inv.get(i);if(q&&q.getId()===995)return i}return -1}
 // All validation takes place before either side is modified. Revert a partial container write.
 function change(p,pre,s,delta,physical,label){
  var inv=p.getInventory(),loose=Number(inv.getAmount(995)),at=slot(inv),old=at<0?null:inv.get(at).copy()
  if(!valid(loose+physical)||!valid(s.gp+delta)||physical>slots(inv)||pre!==raw(p))return false
  if(delta){
   s.gp+=delta
   s.log.unshift([delta,String(label||'Coins').replace(/[^a-zA-Z0-9 ._-]/g,'').slice(0,32),s.gp])
   if(s.log.length>10)s.log.length=10
  }
  try{
   if(physical){
    var ok=physical<0?inv.remove(new Item(995,-physical),false):inv.add(new Item(995,physical),false)
    if(!ok||inv.getAmount(995)!==loose+physical)throw Error('coin stack did not settle')
   }
   if(delta)store(p,JSON.stringify(s))
   if(physical)inv.refresh()
   return true
  }catch(e){
   if(delta)store(p,pre)
   if(physical){
    var i=slot(inv)
    if(i>=0&&i!==at)inv.replace(null,i,false)
    if(at>=0)inv.replace(old,at,false)
    inv.refresh()
   }
   log('Pouch operation cancelled. '+e)
   return false
  }
 }
 function op(p,k,n,why){
  if(!p)return 0
  var pre=raw(p)
  if(k==='snapshot')return new java.lang.String(pre)
  if(k==='restore'){read(String(why));store(p,String(why));return 1}
  if(k==='open'){show(p);return 1}
  var s
  try{s=read(pre)}catch(corrupt){
   if(k==='available')return p.getInventory().getAmount(995)
   if(k==='room')return slots(p.getInventory())
   if(k==='take'||k==='give')return valid(n)&&n>0&&change(p,pre,{gp:0},0,k==='give'?n:-n,why)?1:0
   return 0
  }
  if(k==='balance')return s.gp
  var ok=!blocked(p),cash=ok?s.gp:0,add=ok&&s.collect?cap-s.gp:0,inv=p.getInventory()
  if(k==='enabled')return ok?1:0
  if(k==='auto')return ok&&s.collect?1:0
  if(k==='available')return Math.min(cap,cash+Number(inv.getAmount(995)))
  if(k==='room')return Math.min(cap,add+slots(inv))
  if(k==='toggle'&&!manual(p)){s.collect=!s.collect;store(p,JSON.stringify(s));return 1}
  if(!valid(n)||n===0)return 0
  var d
  if(k==='give'){d=Math.min(n,add);return change(p,pre,s,d,n-d,why)?1:0}
  if(k==='take'){d=Math.min(n,cash);return change(p,pre,s,-d,d-n,why)?1:0}
  if(!manual(p)&&(k==='deposit'||k==='withdraw')){
   d=k==='deposit'?n:-n
   return change(p,pre,s,d,-d,k==='deposit'?'Deposit':'Withdrawal')?1:0
  }
  return 0
 }
 function show(p){
  var stop=manual(p)
  if(stop){tell(p,stop);return}
  var di=p.getDialogueInterpreter(),pending=p.getAttribute('pouch27:action')
  if(pending&&p.getAttribute('pouch27:window')!==p.getInterfaceManager().getChatbox()){
   di.getActions().remove(pending)
   p.removeAttribute('pouch27:action');p.removeAttribute('pouch27:window')
  }
  if(di.getDialogue()||di.getActions().size()){tell(p,'Finish the other dialogue first.');return}
  var s=read(raw(p)),origin=p.getLocation(),ctx=ctx6(p),nonce={},until=GW.getTicks()+150
  ctx.pouch27=nonce
  function current(){
   if(ctx.pouch27!==nonce)return false
   var reason=manual(p)
   if(reason||GW.getTicks()>until||!origin.equals(p.getLocation())){
    ctx.pouch27=null;tell(p,reason||'Your pouch request expired. Please open it again.');return false
   }
   return true
  }
  function page(title,rows,fn){
   var action
   if(!menu9(p,title,rows,function(i){
    if(p.getAttribute('pouch27:action')===action){p.removeAttribute('pouch27:action');p.removeAttribute('pouch27:window')}
    if(current())fn(i)
   })){tell(p,'Finish the other dialogue first.');return}
   // Match the actual packet interface. A repeated five-row click cannot select a three-row transfer.
   var screen=p.getInterfaceManager().getChatbox()
   if(screen&&di.getActions().size()===1){
    action=di.getActions().get(0)
    p.setAttribute('pouch27:window',screen)
    p.setAttribute('pouch27:action',action)
   }else ctx.pouch27=null
  }
  function transfer(dep){
   var pre=raw(p),loose=p.getInventory().getAmount(995)
   var max=dep?Math.min(Number(p.getInventory().getAmount(995)),cap-s.gp):Math.min(s.gp,slots(p.getInventory()))
   var verb=dep?'Deposit':'Withdraw'
   if(max<1){tell(p,dep?(s.gp===cap?'Your pouch is full.':'You have no loose coins.'):(s.gp?'Make room for coins in your inventory.':'Your pouch is empty.'));return}
   function move(n){
    if(!current())return
    ctx.pouch27=null
    if(!valid(n)||n<1||n>max){tell(p,'Choose between 1 and '+fmt(max)+' coins. No coins moved.');return}
    if(pre!==raw(p)||loose!==p.getInventory().getAmount(995)||!op(p,dep?'deposit':'withdraw',n,null)){tell(p,'Coins or available space changed. No coins moved.');return}
    tell(p,(dep?'Deposited ':'Withdrew ')+fmt(n)+' gp. Pouch now holds '+fmt(read(raw(p)).gp)+' gp.')
   }
   page(verb+' coins',[verb+' '+fmt(max)+' gp',verb+' another amount','Back'],function(i){
    if(i===2)return show(p)
    if(i===0)return move(max)
    var Answer=Java.extend(J('kotlin.jvm.functions.Function1'),{invoke:function(x){move(Number(x));return UNIT}})
    API6.sendInputDialogue(p,true,verb+' how much? (up to '+fmt(max)+')',new Answer())
   })
  }
  function history(from){
   var lines=s.log.slice(from,from+3).map(function(x){return (x[0]>0?'+':'')+fmt(x[0])+' gp   '+x[1]})
   if(!lines.length){tell(p,'No pouch transactions yet.');return show(p)}
   var len=lines.length,next=from+len<s.log.length
   if(next)lines.push('Older transactions')
   lines.push('Back to pouch')
   page('Pouch history - newest first',lines,function(i){
    if(i<len){tell(p,'Balance after this transaction was '+fmt(s.log[from+i][2])+' gp.');return history(from)}
    if(i===len&&next)return history(from+len)
    show(p)
   })
  }
  page('Money pouch - '+fmt(s.gp)+' gp',['Deposit coins','Withdraw coins','Auto-deposit is '+(s.collect?'ON':'OFF')+' - change','Transaction history','Close'],function(i){
   if(i===0||i===1)return transfer(i===0)
   if(i===2){if(purse27.toggle(p))tell(p,'Automatic deposits are now '+(purse27.auto(p)?'on.':'off.'));return show(p)}
   if(i===3)return history(0)
   ctx.pouch27=null
  })
 }
 var Bridge=Java.extend(Fn,{invoke:function(p,k,n,label){
  try{return op(p,String(k),Number(n),label)}catch(e){
   log('Pouch '+k+' stopped: '+e+' '+e.stack)
   if(String(k)==='open')tell(p,'The pouch could not open. Your saved funds have not changed.')
   if(String(k)==='snapshot')return new java.lang.String(raw(p))
   return Int.valueOf(0)
  }
 }})
 purse27.handler=new Bridge()
 var Action=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,args){purse27.open(p);return UNIT}})
 if(!mapping.get('pouch'))mapping.register(new Cmd('pouch',J(cmd+'Privilege').STANDARD,'::pouch','Open your protected money pouch.',new Action()))
})()

