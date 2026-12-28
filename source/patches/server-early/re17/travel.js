// Native chest panel and player-specific appendage scenery. No global object changes.
;(function(R){
 var T=Java.type,L=T('core.game.world.map.Location'),A=T('core.api.ContentAPIKt'),RM=T('core.game.world.map.RegionManager')
 var IL=T('core.game.interaction.InteractionListeners'),UI=T('core.game.interaction.InterfaceListeners')
 var F2=T('kotlin.jvm.functions.Function2'),F6=T('kotlin.jvm.functions.Function6'),GW=T('core.game.world.GameWorld')
 function active(p,k){var s=R.get(p);return (s&&s.accepted&&s.key===k&&!s.ended&&p.isActive()&&!p.inCombat()&&GW.getTicks()<s.until)?s:null}
 function register(id,t,verb,fn){
  if(IL.get(id,t,verb))return
  var H=Java.extend(F2,{invoke:fn})
  IL.add(id,t,Java.to([verb],'java.lang.String[]'),new H())
 }
 var symbols=['NECKLACE','GOLD BAR','COINS','RING'],prizes=[[1635,1],[1654,1],[995,125],[995,640]]
 function paint(p,s,col){
  var d=p.getPacketDispatch()
  for(var row=0;row<3;row++)d.sendModelOnInterface(7750+((s.wheel[col]+row+3)%4),185,6+3*row+col,420)
 }
 function hints(p,s){
  p.getPacketDispatch().sendString('Match each middle picture to the word below it.<br>Use the arrows, then UNLOCK.<br>Attempts left: '+s.tries,185,25)
 }
 function open(p,s){
  var im=p.getInterfaceManager()
  if(im.getOpened()||!R.near(p,s.home,8))return
  s.chest=im.openComponent(185)
  if(!s.chest||s.chest.getId()!==185){s.chest=null;return}
  for(var j=0;j<3;j++){paint(p,s,j);p.getPacketDispatch().sendString(symbols[s.words[j]],185,15+j)}
  hints(p,s)
 }
 function arnavMenu(p,s){
  if(!R.near(p,s.home,8)){R.leave(p,s);return}
  R.ask(p,s,"Cap'n Arnav's treasure",['Open the lock','How does it work?','Leave the chest'],function(i){
   if(i===0)open(p,s)
   else if(i===1){p.sendMessage('Use the arrows to match each middle picture to the word below it.');p.sendMessage('Only unlocking a different combination uses another try.');arnavMenu(p,s)}
   else R.leave(p,s)
  })
 }
 function arnavBegin(p,s){
  var deck=[0,1,2,3],u=s.seed,i
  s.words=[];s.wheel=[];s.tries=2;s.lastGuess=null
  for(i=0;i<3;i++){s.words.push(deck.splice(u%deck.length,1)[0]);u=Math.floor(u/(4-i))}
  for(i=0;i<3;i++){s.wheel.push(u%4);u=Math.floor(u/4)}
  if(s.words.join('')===s.wheel.join(''))s.wheel[0]=(s.wheel[0]+1)%4
  s.prize=prizes[(s.seed+Math.floor(s.seed/11))%prizes.length]
  var around=[[1,0],[0,1],[-1,0],[0,-1],[1,1],[-1,-1],[-1,1],[1,-1]],dest=s.home
  for(i=0;i<8;i++){
   var v=around[(s.seed+i)%8],l=s.home.transform(v[0],v[1],0)
   if(!(RM.getClippingFlag(l)&0x200100)){dest=l;break}
  }
  s.captain=R.actor(p,s,2308,dest.getX(),dest.getY(),dest.getZ())
  p.sendMessage("Cap'n Arnav needs help opening a buried chest. You have two tries.")
  arnavMenu(p,s)
 }
 function pressed(p,component,opcode,button,slot,item){
  var s=active(p,'arnav')
  if(!s||!s.chest||component!==s.chest||p.getInterfaceManager().getOpened()!==s.chest||!R.near(p,s.home,8))return false
  var b=Number(button)
  if(Number(opcode)!==155||b<18||b>24)return false
  if(b!==18){var col=(b-19)%3;s.wheel[col]=(s.wheel[col]+(b<22?1:3))%4;paint(p,s,col);return true}
  var guess=s.wheel.join('')
  if(guess===s.words.join('')){R.win(p,s,s.prize[0],s.prize[1]);return true}
  if(s.lastGuess===guess){p.sendMessage('You already tried this combination. Turn a wheel.');return true}
  s.lastGuess=guess;s.tries--
  if(!s.tries){R.leave(p,s);p.sendMessage("The lock jams. Cap'n Arnav takes the chest and leaves.")}
  else{p.sendMessage('That combination did not work. You have one attempt left.');hints(p,s)}
  return true
 }
 R.add('arnav',{title:"Cap'n Arnav's Chest",start:arnavBegin,menu:arnavMenu,
  tick:function(p,s){if(!R.near(p,s.home,8))R.leave(p,s)},
  cleanup:function(p,s){
   var im=p.getInterfaceManager()
   if(s.chest&&im.getOpened()===s.chest)im.close()
   s.chest=null
  }})
 var H=Java.extend(F6,{invoke:pressed})
 if(!UI.get(185))UI.add(185,new H())
 register(2308,2,'talk-to',function(p,n){
  var s=active(p,'arnav')
  if(!s||s.captain!==n||!n.isActive()||!R.near(p,n.getLocation(),4))return true
  if(!p.getInterfaceManager().getOpened()){
   if(s.answer)R.choose(p,0);else open(p,s)
  }
  return true
 })
 var center=new L(2338,4747,0),places=[[2339,4747],[2338,4748],[2336,4747],[2338,4745]]
 function abyssMenu(p,s){
  R.ask(p,s,'Pull the odd appendage',['East','North','West','South','Leave without a reward'],function(n){
   if(n===4){R.leave(p,s);return}
   if(!R.near(p,center,0)){R.leave(p,s);return}
   if(n===s.odd){if((s.seed>>>6)%2)R.win(p,s,563,2);else R.win(p,s,556,6)}
   else{s.wrong++;p.sendMessage('That one matches two of its neighbours. Try the odd one.');abyssMenu(p,s)}
  })
 }
 function abyssBegin(p,s){
  var plain=(s.seed>>>2)%8,other=plain^([1,2,4][(s.seed>>>5)%3])
  s.odd=s.seed%4;s.bits=[];s.shapes=[];s.wrong=0
  for(var n=0;n<4;n++){
   s.bits[n]=A.getVarbit(p,874+n)
   s.shapes[n]=n===s.odd?other:plain
   A.setVarbit(p,874+n,s.shapes[n],false)
  }
  R.go(p,s,2338,4747,0)
  p.sendMessage('A teleportation fault! Operate the appendage that looks different.')
  abyssMenu(p,s)
 }
 R.add('abyss',{title:'Lost and Found',start:abyssBegin,menu:abyssMenu,
  cleanup:function(p,s){if(s.bits)for(var i=0;i<s.bits.length;i++)A.setVarbit(p,874+i,s.bits[i],false)}})
 function pull(p,obj){
  var s=active(p,'abyss')
  if(!s||!R.near(p,center,0))return true
  var l=obj.getLocation(),real=RM.getObject(l)
  if(!real||l.getZ()!==0||!real.isActive())return true
  var n=real.getId()-8994
  if(n<0||n>3||l.getX()!==places[n][0]||l.getY()!==places[n][1])return true
  var child=real.getChild(p)
  if(!child||child.getId()!==8998+s.shapes[n]||(obj.getId()!==child.getId()&&obj.getId()!==real.getId()))return true
  if(!s.answer)abyssMenu(p,s)
  R.choose(p,n)
  return true
 }
 var Aim=Java.extend(F2,{invoke:function(p,o){return active(p,'abyss')&&R.near(p,center,0)?center:o.getLocation()}})
 for(var i=8994;i<=9005;i++){
  register(i,1,'operate',pull)
  if(!IL.getOverride(1,i,'operate')&&!IL.getOverride(1,i))IL.addDestOverrides(1,Java.to([i],'int[]'),Java.to(['operate'],'java.lang.String[]'),new Aim())
 }
})(R17)
