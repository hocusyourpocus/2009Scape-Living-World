// Visitors that can turn up while working outdoors. Their answers are private to each player.
;(function(R){
var T=Java.type,IL=T('core.game.interaction.InteractionListeners'),F3=T('kotlin.jvm.functions.Function3'),F2=T('kotlin.jvm.functions.Function2')
var N=T('core.cache.def.impl.NPCDefinition'),I=T('core.game.node.item.Item'),ID=T('core.cache.def.impl.ItemDefinition'),L=T('core.game.world.map.Location'),RM=T('core.game.world.map.RegionManager')
var A=T('core.api.ContentAPIKt'),Anim=T('core.game.world.update.flag.context.Animation')
function say(p,t){p.sendMessage(t)}
function label(i){return String(ID.forId(i).getName())}
function spawn(p,s,id,j){
 var a=s.home,steps=[[0,1],[1,0],[0,-1],[-1,0],[1,1],[1,-1],[-1,-1],[-1,1]]
 for(var i=0;i<8;i++){
  var d=steps[(i+j)%8],l=a.transform(d[0],d[1],0)
  if((RM.getClippingFlag(l)&0x200100)!==0||s.actors.some(function(n){return n.getLocation().equals(l)}))continue
  var n=R.actor(p,s,id,l.getX(),l.getY(),l.getZ());n.faceLocation(a);return n
 }
 return null
}
function refresh(p,s){R.defs[s.key].menu(p,s)}
function abort(p,s){say(p,'You decide to get back to work.');R.leave(p,s)}
function pay(p,s,id,n){say(p,'You receive '+(n>1?n+' x ':'')+label(id)+'.');R.win(p,s,id,n||1)}
function choice(p,s,t,labels,fn){R.ask(p,s,t,labels,function(i){if(!R.near(p,s.home,8)){R.leave(p,s);return}fn(i)})}
function visitor(key,title,id,intro,menu){
 R.add(key,{title:title,start:function(p,s){
  if(id)s.visitor=spawn(p,s,id,0)
  s.stage=0;intro(p,s);menu(p,s)
 },menu:menu})
}
function gem(p,s){
 var k=[1623,1621,1619,1617,995,995,995,995][s.seed%8]
 pay(p,s,k,k===995?50+(s.seed%301):1)
}
visitor('hand',"Cap'n Hand",2539,function(p,s){
 say(p,'The captain studies your face. He seems to have mistaken you for a rival sailor.')
},function(p,s){
 if(s.stage===1){choice(p,s,'An apology from the captain',['Accept his apology','Walk away'],function(i){if(i===0)gem(p,s);else abort(p,s)});return}
 choice(p,s,'Have we met at sea?',["You have the wrong person.",'What ship?','Leave'],function(i){
  if(i===2){abort(p,s);return}
  if(i===1){say(p,'He describes a vessel you have never seen.');refresh(p,s);return}
  s.stage=1;say(p,'The captain lowers his weapon and offers compensation.');refresh(p,s)
 })
})
visitor('gift','A mysterious visitor',410,function(p,s){say(p,'An old traveller holds out a little parcel.')},function(p,s){
 choice(p,s,'A gift from a stranger',['Accept the gift','Ask what is inside','Decline'],function(i){
  if(i===1){say(p,'The traveller offers you some spare gems or coins.');refresh(p,s);return}
  if(i===2)abort(p,s);else gem(p,s)
 })
})
var questions=[
 ['Who needs your bank PIN?',['A stranger','Nobody else','A clan recruiter'],1],
 ['A stranger offers to double your coins.',['Keep the coins','Trade your coins','Give a rare item'],0],
 ['A player asks for your password.',['Whisper it','Send half of it','Refuse'],2],
 ['Where should you keep valuables?',['On the ground','In the bank','With a stranger'],1]
]
visitor('guard','Security Guard',4375,function(p,s){
 s.quiz=questions[s.seed%questions.length];say(p,'The guard has one quick question about keeping your belongings safe.')
},function(p,s){
 var q=s.quiz
 choice(p,s,q[0],q[1].concat(['End conversation']),function(i){
  if(i===3){abort(p,s);return}
  if(i!==q[2]){say(p,'That would put your belongings at risk. Try again.');refresh(p,s);return}
  if(p.getInventory().getAmount(9003)||p.getBank().getAmount(9003))pay(p,s,995,100)
  else pay(p,s,9003,1)
 })
})
var mixes=[[269,189],[267,169],[2481,2454],[265,163],[3000,3026],[263,157],[261,3018],[259,145],[257,139],[2998,6687],[255,3010],[253,115],[251,175],[249,121]]
visitor('jekyll','Dr Jekyll and Mr Hyde',2540,function(p,s){
 s.mix=[249,121]
 for(var i=0;i<mixes.length;i++)if(p.getInventory().getAmount(mixes[i][0])>0){s.mix=mixes[i];break}
 say(p,'The doctor needs a herb for his next potion.')
},function(p,s){
 if(s.stage===1){
  choice(p,s,'Mr Hyde is getting agitated.',['Calm him down','Back away'],function(i){
   if(i===1){abort(p,s);return}
   if(s.hyde&&s.hyde.isActive())s.hyde.clear()
   s.visitor=spawn(p,s,2540,0);s.stage=0;refresh(p,s)
  });return
 }
 choice(p,s,'Dr Jekyll needs '+label(s.mix[0]).toLowerCase(),['Give one herb','I have no herbs','Ask about the potion','Keep him waiting','Leave'],function(i){
  if(i===4){abort(p,s);return}
  if(i===3){
   if(s.visitor&&s.visitor.isActive())s.visitor.clear()
   s.hyde=spawn(p,s,2541+Math.min(5,Math.floor(p.getProperties().getCurrentCombatLevel()/23)),0)
   s.stage=1;refresh(p,s);return
  }
  if(i===2){say(p,'Trade one '+label(s.mix[0])+' for '+label(s.mix[1])+'.');refresh(p,s);return}
  if(i===1){pay(p,s,117,1);return}
  var inv=p.getInventory(),h=s.mix[0]
  if(!inv.getAmount(h)||!inv.remove(new I(h,1),true)){say(p,'You do not have that clean herb.');refresh(p,s);return}
  pay(p,s,s.mix[1],1)
 })
})
var compass=['North','East','South','West']
function frogs(p,s){
 if(s.stage===0){
  var opts=compass.map(function(d,i){return d+(s.crown===i?' - a tiny gold crown':' - a green frog')})
  choice(p,s,'Find the enchanted royal',opts.concat(['Leave']),function(i){
   if(i===4){abort(p,s);return}
   if(i!==s.crown){
    ++s.misses;say(p,'The frog croaks and hops away from you.')
    if(s.misses%3===0){s.stage=2;say(p,'The enchantment makes you croak. Apologise to try again.')}
    frogs(p,s);return
   }
   s.stage=1;frogs(p,s)
  });return
 }
 if(s.stage===2){choice(p,s,'A chorus of croaks!',['Apologise','Leave'],function(i){if(i)abort(p,s);else{s.stage=0;frogs(p,s)}});return}
 choice(p,s,'Break the royal enchantment?',['Kiss the frog','Check the crown again','Decline'],function(i){
  if(i===2){abort(p,s);return}
  if(i===1){s.stage=0;frogs(p,s);return}
  s.actors.forEach(function(n){if(n.isActive())n.clear()})
  spawn(p,s,2474+(s.seed%2),s.crown);s.stage=3
  say(p,'The curse lifts! Use your frog token on Thessalia in Varrock for a costume or a mask.')
  pay(p,s,6183,1)
 })
}
visitor('frog','The royal frogs',0,function(p,s){
 s.misses=0;s.crown=(s.seed>>>4)%4
 for(var j=0;j<4;j++)spawn(p,s,j===s.crown?2471:2469,j)
 say(p,'One of these frogs is wearing a tiny crown. Can you break the spell?')
},frogs)
function exchange(p,npc){
 var d=p.getDialogueInterpreter(),im=p.getInterfaceManager(),inv=p.getInventory()
 if(d.getDialogue()||d.getActions().size()||R.get(p)||!inv.getAmount(6183)||!npc.isActive()||npc.getId()!==548||!R.near(p,npc.getLocation(),3))return true
 var spent=false,options=[[6188],[6184,6185],[6186,6187]],at=Number(A.getWorldTicks())
 var H=Java.extend(T('core.game.dialogue.DialogueAction'),{handle:function(q,b){
   if(q!==p||spent||b<2||b>5)return
   spent=true
   if(b===5||!npc.isActive()||!R.near(p,npc.getLocation(),3)||!inv.getAmount(6183)||Number(A.getWorldTicks())-at>80)return
   var ids=options[b-2]
   if(inv.freeSlots()+(inv.getAmount(6183)===1?1:0)<ids.length){say(p,'Make room for your outfit first.');return}
   if(!inv.remove(new I(6183),true))return
   var got=[]
   for(var j=0;j<ids.length;j++){
    if(!inv.add(new I(ids[j]),true)){got.forEach(function(k){inv.remove(new I(k),true)});inv.add(new I(6183),true);return}
    got.push(ids[j])
   }
   say(p,'Thessalia exchanges your frog token.')
 }})
 A.sendDialogueOptions(p,'Spend one frog token',Java.to(['Frog mask','Prince outfit','Princess outfit','Cancel'],'java.lang.String[]'));d.addAction(new H());return true
}
if(!IL.get(6183,548,2)){
 var Exchange=Java.extend(F3,{invoke:function(p,a,b){return exchange(p,a.getId()===548?a:b)}})
 IL.add(6183,548,2,new Exchange())
}
;[2469,2470,2471,2472,2539,2540,410,4375].forEach(function(id){
 if(IL.get(id,2,'talk-to')||N.getOptionHandler(id,'talk-to')||id===4375||id===410)return
 var H=Java.extend(F2,{invoke:function(p,n){
  var s=R.get(p)
  if(!s||s.actors.indexOf(n)<0||!n.isActive()||!R.near(p,n.getLocation(),4))return false
  if(s.key==='frog'&&s.stage===0){var j=s.actors.indexOf(n);if(j<4)R.choose(p,j)}
  else refresh(p,s)
  return true
 }})
 IL.add(id,2,Java.to(['talk-to'],'java.lang.String[]'),new H())
})
})(R17)

