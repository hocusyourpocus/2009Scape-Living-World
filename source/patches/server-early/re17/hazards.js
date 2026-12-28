// Skill incidents. All broken tools and loose parts stay inside the event.
// Real inventory and equipment are never swapped, deleted or placed on the floor.
;(function(R){
var T=Java.type,A=T('core.api.ContentAPIKt'),M=T('core.game.world.map.RegionManager'),G=T('core.game.world.update.flag.context.Graphics')
var Item=T('core.game.node.item.Item'),Obj=T('core.game.node.scenery.Scenery'),Packet=T('core.net.packet.PacketRepository')
var Ctx=T('core.net.packet.context.BuildSceneryContext'),Add=T('core.net.packet.out.ConstructScenery'),Del=T('core.net.packet.out.ClearScenery')
var GW=T('core.game.world.GameWorld')
var picks=[1265,1267,1269,1273,1271,1275],axes=[1351,1349,1353,1361,1355,1357,1359,6739],tackle=[303,307,309,301,311,305]
var dirs=['north','east','south','west'],dx=[0,1,0,-1],dy=[1,0,-1,0]
function say(p,t){p.sendMessage(t)}
function tool(p,list){for(var i=list.length-1;i>=0;i--)if(p.getEquipment().getAmount(list[i])||p.getInventory().getAmount(list[i]))return i;return 0}
function closePreview(p,h){
 if(h.preview&&h.preview===p.getInterfaceManager().getChatbox())p.getInterfaceManager().closeChatbox()
 h.preview=null
}
function scene(p,s){
 var h=s.hazard,t=s.home,v=h.place
 for(var i=0;i<4;i++){
  var j=(v+i)%4,l=t.transform(dx[j],dy[j],0)
  if(M.getObject(l))continue
  h.spot=l
  if(s.key==='rock')p.getPacketDispatch().sendPositionedGraphics(new G(86),l)
  if(s.key==='ent'||s.key==='bigfish')R.actor(p,s,s.key==='ent'?7084:390,l.getX(),l.getY(),l.getZ())
  if(s.key==='whirlpool'){
   h.scenery=new Obj(2118,l,10,0)
   Packet.send(Add.class,new Ctx(p,h.scenery))
  }
  break
 }
}
function cleanup(p,s){
 var h=s.hazard;if(!h)return
 closePreview(p,h)
 if(h.scenery&&p.isActive()&&R.near(p,h.spot,32)){
  var here=M.getObject(h.spot)
  if(here)Packet.send(Add.class,new Ctx(p,here))
  else Packet.send(Del.class,new Ctx(p,h.scenery))
 }
 h.scenery=null
}
function done(p,s){
 say(p,s.hazard.finish)
 R.win(p,s,-1)
}
function preview(p,s){
 var h=s.hazard
 A.sendDoubleItemDialogue(p,new Item(h.pic[0]),new Item(h.pic[1]),h.note)
 h.preview=p.getInterfaceManager().getChatbox()
 s.refresh=Number(GW.getTicks())+1
}
function menu(p,s){
 var h=s.hazard,key=s.key
 if(!R.near(p,s.home,8)){R.leave(p,s);return}
 closePreview(p,h)
 var options=[],title='',phase=h.phase
 if(phase===0){
  title=h.warning
  options=[h.safe,h.risk,'Inspect the equipment']
 }else if(phase===1){
  title=h.kind+' landed '+dirs[h.place]+'!'
  options=['Look north','Look east','Look south','Look west']
 }else if(phase===2){
  title='Match the '+h.kind.toLowerCase()
  options=[h.join,h.fake,'Inspect both parts']
 }else if(phase===3){
  title='Who fixes this tool?'
  options=[key==='ent'?'Bob':'Nurmof',key==='ent'?'Nurmof':'Bob','Inspect the damage']
 }else if(phase===4){
  title=h.after
  options=['Wait for the all-clear',h.risk,'Inspect the equipment']
 }
 // Rotate click positions, keeping the safe exit last.
 var shift=(s.seed+phase*5+Math.floor(s.seed/7))%options.length
 var labels=options.slice(shift).concat(options.slice(0,shift))
 labels.push('Leave with my gear')
 h.labels=labels
 R.ask(p,s,title,labels,function(i){
  if(!R.near(p,s.home,8)||i===options.length){R.leave(p,s);return}
  var k=(i+shift)%options.length
  if(phase!==1&&k===2){preview(p,s);return}
  if(phase===0||phase===4){
   if(k===0){
    if(phase===4)return done(p,s)
    h.phase=4;say(p,'The danger has not passed. Give it another moment.')
   }else{
    h.errors++
    if(key==='whirlpool'){h.phase=1;say(p,'The current has pulled your tackle loose! Look '+dirs[h.place]+'.')}
    else{
     h.phase=3
     if(key==='rock'&&h.spot)p.getPacketDispatch().sendPositionedGraphics(new G(86),h.spot)
     say(p,key==='ent'?'The branches twist the axe head. Bob knows how to fix it.':'The rock bursts! Nurmof can repair a damaged pickaxe.')
    }
   }
  }else if(phase===1){
   if(k!==h.place){h.errors++;say(p,'Nothing there. Try looking '+dirs[h.place]+'.')}
   else{h.phase=2;say(p,'You recover the '+h.kind.toLowerCase()+'. '+h.hint)}
  }else{
   if(k===0)return done(p,s)
   h.errors++;say(p,phase===3?(key==='ent'?'Try the axe shop in Lumbridge.':'Try the pickaxe expert in the Dwarven Mine.'):h.hint)
  }
  menu(p,s)
 })
}
function start(p,s){
 var key=s.key,idx=tool(p,picks),ax=tool(p,axes),fish=tool(p,tackle)
 var h=s.hazard={phase:0,place:(s.seed+Math.floor(s.seed/11))%4,errors:0,finish:'You can get back to work safely.'}
 if(key==='ent'){
  h.warning='The tree starts to twist!';h.safe='Stop chopping';h.risk='Keep chopping';h.after='The branches still move'
  h.pic=[axes[ax],ax===7?6741:494+ax*2];h.note='Keep the axe clear of twisting wood. Bob repairs broken axes.'
 }else if(key==='rock'){
  h.warning='Smoke rises from the rock!';h.safe='Stop mining';h.risk='Strike the rock';h.after='The rock is still hissing'
  h.pic=[picks[idx],468+idx*2];h.note='Let the rock cool down. Nurmof can repair damaged pickaxes.'
 }else if(key==='whirlpool'||key==='bigfish'){
  h.warning='A whirlpool forms!';h.safe='Pull the line back';h.risk='Keep fishing';h.after='The water still swirls'
  h.kind='Tackle';h.join='Check the tackle';h.fake='Cast before checking';h.hint='Check your fishing tackle before casting.'
  h.pic=[tackle[fish],317];h.note='Inspect your equipment and wait for the water to settle.'
  if(key==='bigfish'){h.phase=1;say(p,'A big fish flings your tackle '+dirs[h.place]+'!')}
 }else{
  h.phase=1
  if(key==='rake'){h.kind='Rake head';h.pic=[5348,5347];h.join='Use the rake handle';h.fake='Use the spade handle'}
  if(key==='spade'){h.kind='Spade head';h.pic=[5328,5327];h.join='Use the spade handle';h.fake='Use the rake handle'}
  if(key==='pickhead'){h.kind='Pick head';h.pic=[480+idx*2,466];h.join='Use the pickaxe handle';h.fake='Use the rake handle'}
  h.hint='Fit it to its matching handle.';h.note=h.hint
  say(p,'The '+h.kind.toLowerCase()+' flies off to the '+dirs[h.place]+'!');h.finish='You fit the head back onto its handle.'
 }
 say(p,'Your own tools are protected during this event.')
 scene(p,s);menu(p,s)
}
var names={ent:'Ent',rock:'Exploding rock',bigfish:'Big fish',whirlpool:'Whirlpool',pickhead:'Flying pickaxe head',spade:'Flying spade head',rake:'Flying rake head'}
Object.keys(names).forEach(function(k){
 R.add(k,{title:names[k],start:start,menu:menu,cleanup:cleanup,tick:function(p,s){
   if(!R.near(p,s.home,8))R.leave(p,s)
 }})
})
})(R17)

