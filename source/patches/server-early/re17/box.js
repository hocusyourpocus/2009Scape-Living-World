// Strange box. Keep copies on the event rather than introducing hard-to-remove inventory items.
;(function(r){
var J=Java.type,A=J('core.api.ContentAPIKt'),G=J('core.game.world.GameWorld'),UI=J('core.game.interaction.InterfaceListeners'),RM=J('core.game.world.map.RegionManager')
var F=J('kotlin.jvm.functions.Function6'),B=J('java.lang.Boolean'),names=['Circle','Square','Pentagon','Star','Triangle'],cap=3
function alive(p,s){
 return s&&s.key==='box'&&s.accepted&&!s.ended&&r.get(p)===s&&p.isActive()&&!p.inCombat()&&G.getTicks()<s.until&&r.near(p,s.home,8)
}
function draw(s,n){
 s.randomBox=48271*s.randomBox%2147483647
 return Math.floor(n*s.randomBox/2147483647)
}
function shuffle(s,a){
 for(var k=a.length-1;k>0;k--){var j=draw(s,k+1),v=a[k];a[k]=a[j];a[j]=v}
 return a
}
function roll(s){
 var shapes=shuffle(s,[0,1,2,3,4]).slice(0,3),numbers=shuffle(s,[1,2,3,4,5,6,7,8,9]).slice(0,3)
 var query=draw(s,3),askShape=draw(s,2)===0,faces=[],answers=[],models=[],clues=[]
 for(var j=0;j<3;j++){
  var a=names[shapes[j]],n=String(numbers[j])
  faces.push([a,n]);clues.push(a+' '+n);answers.push(askShape?a:n)
  // Each opposing pair of cube faces has its own orientation in the supplied cache.
  models[j]=11058+shapes[j]*3+j;models[j+3]=11028+numbers[j]*3+j
 }
 var title=askShape?'Which shape contains '+numbers[query]+'?':'Which number is in the '+names[shapes[query]].toLowerCase()+'?'
 s.puzzle={faces:faces,models:models,clue:clues.join(' / '),title:title,query:query,shape:askShape,options:shuffle(s,answers)}
}
function closed(p,s){
 var m=p.getInterfaceManager(),c=s.panel;s.panel=null
 if(c&&m.getOpened()===c)m.close()
}
function duplicate(p,s){
 if(s.boxes<cap){s.boxes++;p.sendMessage('The box multiplied. You now have '+s.boxes+' to solve.')}
 else p.sendMessage('The boxes are rattling. Solve the three you have.')
 s.multiplyAt=Number(G.getTicks())+60
}
function solve(p,s,old,index){
 if(!alive(p,s)||s.puzzle!==old||index<0||index>2)return false
 s.puzzle=null
 closed(p,s)
 var correct=old.options[index]===old.faces[old.query][old.shape?0:1]
 if(!correct)duplicate(p,s)
 else if(--s.boxes===0){r.win(p,s,995,50+draw(s,151));return true}
 else{p.sendMessage('Correct. One box disappears.');s.multiplyAt=Number(G.getTicks())+60}
 roll(s);menu(p,s);return true
}
function menu(p,s){
 if(!alive(p,s)){r.leave(p,s);return}
 var t=s.puzzle
 r.ask(p,s,'Strange box - '+s.boxes+' remaining',['Open the box','Read the faces in chat','Leave without a reward'],function(k){
  if(k===2||!alive(p,s)){r.leave(p,s);return}
  var pd=p.getPacketDispatch()
  if(k===1){
   p.sendMessage(t.clue)
   r.ask(p,s,t.title,t.options.concat(['Back']),function(choice){
    if(choice===3)menu(p,s);else solve(p,s,t,choice)
   })
   return
  }
  A.openInterface(p,190)
  var c=p.getInterfaceManager().getOpened()
  if(!c||c.getId()!==190){p.sendMessage('Choose the chat option to read the faces.');return}
  s.panel=c
  for(var j=0;j<6;j++)pd.sendModelOnInterface(t.models[j],190,1+j,390)
  pd.sendString(t.title,190,7)
  for(var n=0;n<3;n++)pd.sendString(t.options[n],190,11+n)
  p.sendMessage(t.clue)
 })
}
;[8,9,10,14].forEach(function(button){
 if(UI.get(190,button))throw Error('Strange box control already claimed '+button)
 var Listener=Java.extend(F,{invoke:function(p,c,op,b,slot,id){
  var s=r.get(p)
  if(!alive(p,s)||!c||c!==s.panel||c!==p.getInterfaceManager().getOpened()||c.getId()!==190||button!==Number(b))return B.FALSE
  if(button===14){closed(p,s);menu(p,s);return B.TRUE}
  return solve(p,s,s.puzzle,button-8)?B.TRUE:B.FALSE
 }})
 UI.add(190,button,new Listener())
})
r.add('box',{title:'Strange box',start:function(p,s){
 var l=s.home,spots=[[0,1],[1,0],[0,-1],[-1,0],[1,1],[-1,-1],[1,-1],[-1,1]]
 for(var i=0;i<spots.length;i++){
  var offset=spots[(s.seed+i)%spots.length],v=l.transform(offset[0],offset[1],0)
  if((RM.getClippingFlag(v)&0x200100)!==0||RM.getObject(v))continue
  r.actor(p,s,410,v.getX(),v.getY(),v.getZ()).faceLocation(l)
  break
 }
 s.boxes=1;s.randomBox=1+s.seed;s.multiplyAt=Number(G.getTicks())+60
 p.sendMessage('The Mysterious Old Man offers a strange box. Wrong answers and long waits can create up to three boxes.')
 roll(s);menu(p,s)
},menu:menu,tick:function(p,s){
 if(!r.near(p,s.home,8)){r.leave(p,s);return}
 if(Number(G.getTicks())>=s.multiplyAt&&s.boxes<cap)duplicate(p,s)
},cleanup:closed})
})(R17)
