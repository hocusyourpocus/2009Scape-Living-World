// 2009-era rescue events. All puzzle state and visual markers belong to the participant.
;(function(R){
var T=Java.type,A=T('core.api.ContentAPIKt'),L=T('core.game.world.map.Location'),RM=T('core.game.world.map.RegionManager')
var IL=T('core.game.interaction.InteractionListeners'),UI=T('core.game.interaction.InterfaceListeners'),F2=T('kotlin.jvm.functions.Function2'),F6=T('kotlin.jvm.functions.Function6')
var H=T('core.game.node.entity.player.link.HintIconManager'),Sc=T('core.game.node.scenery.Scenery')
function say(p,m){p.sendMessage(m)}
function rand(s,n){s.rng=(s.rng*1664525+1013904223)>>>0;return Math.floor(s.rng/4294967296*n)}
function shuffled(s,n){
 var a=[],i,j,t
 for(i=0;i<n;i++)a.push(i)
 for(i=n-1;i>0;i--){j=rand(s,i+1);t=a[i];a[i]=a[j];a[j]=t}
 return a
}
function opened(p,id){var c=p.getInterfaceManager().getOpened();return !!(c&&c.getId()===id)}
function shut(p,id){if(opened(p,id))p.getInterfaceManager().close()}
function actor(p,s,id,x,y,z){
 var a=R.actor(p,s,id,x,y,z)
 if(a){a.setWalks(false);a.setWalkRadius(0);a.setNeverWalks(true)}
 return a
}
function ready(p,s,key){
 return !!(s&&s.key===key&&s.accepted&&!s.ended&&p.isActive()&&!p.inCombat()&&R.near(p,s.scene||s.home,s.scene?14:8))
}
function hook(key,id,type,act,fn){
 if(IL.get(id,type,act))return
 var C=Java.extend(F2,{invoke:function(p,o){
  var s=R.get(p)
  if(!ready(p,s,key)||!o||o.getId()!==id||!o.isActive())return false
  if(type===2&&s.actors.indexOf(o)<0)return false
  if(!R.near(p,o.getLocation(),type===1?4:10))return false
  fn(p,s,o);return true
 }})
 IL.add(id,type,Java.to([act],'java.lang.String[]'),new C())
}
function exit(p,s,back){R.ask(p,s,'Leave without a reward?',['Keep helping','Leave'],function(i){if(i)R.leave(p,s);else back(p,s)})}

// Pete's original prison region has no usable scenery. Run the lock puzzle at the encounter site.
// Only event-local keys are used, keeping player-owned keys and full backpacks intact.
var shapes=['A','B','C','D']
function pshow(p,s,kind,caption){
 var im=p.getInterfaceManager(),c=im.getOpened()
 if(c&&c.getId()!==273)return
 if(!c)A.openInterface(p,273)
 p.getPacketDispatch().sendModelOnInterface(10734+kind,273,3,196)
 p.getPacketDispatch().sendString(caption,273,1)
}
function lever(p,s){
 if(s.prPhase!==0)return
 s.prPhase=1;s.prOrder=shuffled(s,4);s.prCode=shuffled(s,4);s.prTarget=rand(s,4)
 s.prSample=shapes[s.prCode[s.prTarget]]
 say(p,'Pete needs a key from balloon shape '+s.prSample+'.')
 pMenu(p,s)
}
function pop(p,s,kind){
 if(s.prPhase!==1){say(p,'Pete wants you to check the locks first.');pMenu(p,s);return}
 shut(p,273)
 if(kind!==s.prTarget){s.prLocks=Math.min(3,s.prLocks+1);s.prPhase=0;s.prMistakes++;say(p,'That balloon had the wrong key. The lock clicked shut.')}
 else{s.prPhase=2;say(p,'A key fell out. Give it to Pete.')}
 pMenu(p,s)
}
function hand(p,s){
 if(s.prPhase!==2)return
 s.prLocks--;s.prPhase=s.prLocks?0:3
 say(p,s.prLocks?'Pete opened one lock.':'All three locks are open.')
 pMenu(p,s)
}
function pMenu(p,s){
 if(s.prPhase===0)R.ask(p,s,'Prison Pete - '+s.prLocks+' locks left',['Pull the lever','Ask Pete for help','Leave'],function(i){
  if(i===0)lever(p,s)
  else if(i===1){say(p,'Match the sample to a balloon, then give me its key. A mistake can add a lock.');pMenu(p,s)}
  else exit(p,s,pMenu)
 })
 else if(s.prPhase===1){
  pshow(p,s,s.prTarget,'Match this balloon. Shape '+s.prSample)
  R.ask(p,s,'Pop shape '+s.prSample,s.prOrder.map(function(k){return 'Pop balloon '+shapes[s.prCode[k]]}).concat(['Check the sample']),function(i){
   if(i===4)pMenu(p,s);else pop(p,s,s.prOrder[i])
  })
 }else if(s.prPhase===2)R.ask(p,s,'One key found',['Give Pete the key','Check locks','Leave'],function(i){
  if(i===0)hand(p,s);else if(i===1){say(p,s.prLocks+' locks remain. Give Pete your key.');pMenu(p,s)}else exit(p,s,pMenu)
 })
 else R.ask(p,s,'The gate is open',['Escape with Pete','Check the locks'],function(i){if(!i)R.win(p,s);else pMenu(p,s)})
}
function pStart(p,s){
 s.rng=s.seed;s.prLocks=3;s.prMistakes=0;s.prPhase=0
 var x=s.home.getX(),y=s.home.getY(),z=s.home.getZ(),ids=[3118,3119,3120,3121,3122]
 var around=[[0,1],[1,0],[0,-1],[-1,0],[1,1],[1,-1],[-1,-1],[-1,1]]
 s.prActors=[]
 for(var k=0;k<around.length&&ids.length;k++){
  var a=x+around[k][0],b=y+around[k][1]
  if((RM.getClippingFlag(new L(a,b,z))&0x200100)!==0)continue
  s.prActors.push(actor(p,s,ids.shift(),a,b,z))
 }
 say(p,'Help Pete open the three locks. Each matching balloon holds a key.')
 pMenu(p,s)
}
hook('prison',3118,2,'talk-to',function(p,s){if(s.prPhase===2)hand(p,s);else pMenu(p,s)})
for(var ix=0;ix<4;ix++)hook('prison',3119+ix,2,'pop',function(p,s,o){pop(p,s,o.getId()-3119)})
R.add('prison',{title:'Prison Pete',menu:pMenu,start:pStart,cleanup:function(p){shut(p,273)},tick:function(p,s){if(!R.near(p,s.home,8))R.leave(p,s)}})

// Leo. The five coffins stay in Leo's care while you inspect and assign them.
var symbols=['Chef hat','Plant pot','Watering can','Pickaxe','Axe']
var contents=['Cake and kebab','Bowl and pot','Dibber and secateurs','Ore and apron','Logs and a bird nest']
function gReport(p,s){
 if(s.grDone===5){R.win(p,s);return}
 say(p,'Leo still needs help with '+(5-s.grDone)+' graves.')
 gMenu(p,s)
}
function gPick(p,s,i){
 if(s.grLocked[i]){say(p,'That coffin is already at rest.');gMenu(p,s);return}
 s.grPick=i;say(p,'Coffin '+(i+1)+' contains '+contents[s.grCoffins[i]].toLowerCase()+'.')
 gMenu(p,s)
}
function gPlace(p,s,i){
 if(s.grPick<0){say(p,'The stone shows a '+symbols[s.grMarks[i]].toLowerCase()+'.');gMenu(p,s);return}
 if(s.grFilled[i]){say(p,'That grave already has the correct coffin.');gMenu(p,s);return}
 if(s.grCoffins[s.grPick]!==s.grMarks[i]){s.grMiss++;say(p,'The belongings do not match that stone. Try another.');gMenu(p,s);return}
 s.grLocked[s.grPick]=true;s.grFilled[i]=true;s.grDone++;s.grPick=-1
 say(p,'Leo sets the coffin in place. '+s.grDone+' of 5 matched.')
 gMenu(p,s)
}
function gMenu(p,s){
 if(s.grDone===5){R.ask(p,s,'All five graves match',['Report to Leo','Review headstones'],function(i){if(!i)gReport(p,s);else{say(p,s.grMarks.map(function(k){return symbols[k]}).join(', '));gMenu(p,s)}});return}
 if(s.grPick<0)R.ask(p,s,'Check a coffin - west to east',s.grCoffins.map(function(k,i){return 'Coffin '+(i+1)+(s.grLocked[i]?' - matched':'')}),function(i){gPick(p,s,i)})
 else R.ask(p,s,contents[s.grCoffins[s.grPick]],s.grMarks.map(function(k,i){return (i+1)+'. '+symbols[k]+(s.grFilled[i]?' (full)':'')}),function(i){gPlace(p,s,i)})
}
function gStart(p,s){
 s.rng=s.seed;s.grLocked=[];s.grFilled=[];s.grCoffins=shuffled(s,5);s.grMarks=shuffled(s,5);s.grDone=0;s.grMiss=0;s.grPick=-1
 R.go(p,s,1928,5002,0);actor(p,s,3508,1929,5002,0)
 say(p,'Leo holds your coffins. Check each one, then choose its matching headstone.')
 say(p,'Use the graves or the menu. Talk to Leo to leave.')
 gMenu(p,s)
}
for(var gi=0;gi<5;gi++){
 hook('grave',12721+gi,1,'take-coffin',function(p,s,o){gPick(p,s,o.getId()-12721)})
 hook('grave',12716+gi,1,'read',function(p,s,o){var i=o.getId()-12716;say(p,'Carved on the stone: '+symbols[s.grMarks[i]]+'.')
  if(s.grPick>=0)R.ask(p,s,'Place here? '+symbols[s.grMarks[i]],['Place coffin','Keep looking'],function(j){if(!j)gPlace(p,s,i);else gMenu(p,s)})
  else gMenu(p,s)
 })
}
hook('grave',12731,1,'deposit',function(p,s){A.openDepositBox(p)})
hook('grave',3508,2,'talk-to',function(p,s){
 if(s.grDone===5)gReport(p,s)
 else R.ask(p,s,'Leo the gravedigger',['Check progress','Put coffin down','Leave'],function(i){
   if(i===0)gReport(p,s);else if(i===1){s.grPick=-1;gMenu(p,s)}else exit(p,s,gMenu)
 })
})
R.add('grave',{title:'Gravedigger',start:gStart,menu:gMenu})

// Molly. Native scene, matching model pairs, method 240 controls and a private tile marker.
function unmark(p,s){if(s.mHint>=0){var n=s.mHint;s.mHint=-1;H.removeHintIcon(p,n)}}
function mark(p,s){
 unmark(p,s)
 var node=new Sc(14976,new L(1868+s.mx,5128+s.my,0),10,0)
 s.mHint=H.registerHintIcon(p,node)
}
function cell(s){return s.my*5+s.mx}
function mMenu(p,s){
 if(s.mCaught){R.ask(p,s,'The twin is in custody',['Report to Molly','Check the pen'],function(i){if(!i)R.win(p,s);else mMenu(p,s)});return}
 if(!s.mOn){
  R.ask(p,s,'Molly - find my twin',['Use claw controls','Repeat the clue','Leave'],function(i){
   if(!i)engage(p,s)
   else if(i===1){clue(p,s);mMenu(p,s)}
   else exit(p,s,mMenu)
  })
  return
 }
 var k=s.mCells.indexOf(cell(s)),txt=String.fromCharCode(65+s.mx)+(5-s.my)+' - '+(k<0?'Empty':'Look '+(s.mLooks[k]+1))+' / Need '+(s.mLook+1)
 if(opened(p,240))p.getPacketDispatch().sendString('Tries = '+s.mTries,240,27)
 R.ask(p,s,txt,['Grab','Up','Down','Left','Right'],function(i){move(p,s,i)})
}
function clue(p,s){say(p,'Find the suspect dressed like Molly (look '+(s.mLook+1)+'). You have two grabs.')}
function engage(p,s){
 if(s.mCaught){mMenu(p,s);return}
 if(!p.getInterfaceManager().getOpened())A.openInterface(p,240)
 s.mOn=true;mark(p,s);mMenu(p,s)
}
function move(p,s,i){
 if(!s.mOn||s.mCaught||s.mTries<=0)return
 if(i===5){s.mOn=false;unmark(p,s);shut(p,240);mMenu(p,s);return}
 if(i===0){
  var k=s.mCells.indexOf(cell(s))
  if(k===s.mTarget){s.mCaught=true;s.mOn=false;unmark(p,s);shut(p,240);say(p,'The claw caught the matching suspect.');mMenu(p,s);return}
  s.mTries--;say(p,k<0?'The claw closed on empty space.':'That was the wrong suspect.')
  if(!s.mTries){say(p,'The twin got away.');R.leave(p,s);return}
 }else{
  var x=s.mx+[0,0,0,-1,1][i],y=s.my+[0,1,-1,0,0][i]
  if(x<0||x>4||y<0||y>4)say(p,'The claw cannot go farther that way.')
  else{s.mx=x;s.my=y;mark(p,s)}
 }
 mMenu(p,s)
}
function mStart(p,s){
 s.rng=s.seed;s.mLooks=shuffled(s,19).slice(0,5);s.mTarget=rand(s,5);s.mLook=s.mLooks[s.mTarget]
 s.mCells=shuffled(s,25).slice(0,5);s.mTries=2;s.mx=2;s.my=4;s.mHint=-1;s.mOn=false;s.mCaught=false
 R.go(p,s,1870,5136,0);actor(p,s,3892+s.mLook,1869,5136,0)
 s.mCells.forEach(function(v,i){actor(p,s,3852+s.mLooks[i],1868+v%5,5128+Math.floor(v/5),0)})
 clue(p,s);mMenu(p,s)
}
hook('molly',14978,1,'use',function(p,s){engage(p,s)})
for(var mi=0;mi<19;mi++){
 hook('molly',3892+mi,2,'talk-to',function(p,s){if(s.mCaught){R.win(p,s);return}clue(p,s);mMenu(p,s)})
 hook('molly',3852+mi,2,'grab',function(p,s,o){
  var i=s.mLooks.indexOf(o.getId()-3852)
  if(i>=0){if(!s.mOn)engage(p,s);if(s.mCells[i]===cell(s))move(p,s,0);else say(p,'Move the claw above that suspect first.')}
 })
}
function bind(button){
 if(UI.get(240,button))return
 var C=Java.extend(F6,{invoke:function(p,c,op,b,slot,item){
  var s=R.get(p)
  if(!ready(p,s,'molly')||!s.mOn||!opened(p,240)||!c||c.getId()!==240||Number(b)!==button)return java.lang.Boolean.FALSE
  move(p,s,button-28);return java.lang.Boolean.TRUE
 }})
 UI.add(240,button,new C())
}
for(var mb=28;mb<=33;mb++)bind(mb)
R.add('molly',{title:'Evil Twin',start:mStart,menu:mMenu,cleanup:function(p,s){unmark(p,s);shut(p,240)}})
})(R17)

