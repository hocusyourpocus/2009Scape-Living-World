function carrying(p){var w=p.getEquipment().get(3);return w&&w.getId()===4039}
function refresh(p){p.getEquipment().refresh();p.getInventory().refresh();p.getInterfaceManager().getTabs()[0].updateInterface();p.getAppearance().sync()}
function resetBanner(m){
 var p=m.p,eq=p.getEquipment(),bag=p.getInventory()
 if(!m.flag)return
 m.flag=false;m.hero.plan=null
 if(carrying(p))eq.replace(null,3)
 if(bag.contains(4039,1))bag.remove(new Item(4039))
 var gear=m.gear||[]
 if(!eq.get(3)&&!eq.get(5))gear.forEach(function(g){
   if(bag.get(g.i)===g.item){bag.replace(null,g.i);eq.replace(g.item,g.slot)}
 })
 m.gear=[];refresh(p)
}
function capture(m,id){
 var p=m.p,eq=p.getEquipment(),bag=p.getInventory(),red=id===4903
 if(dist(p.getLocation(),standard(red?1:0))>1)return
 if(!red){
   if(!m.flag||!carrying(p)){say(p,'Capture the Zamorak standard first.');return}
   resetBanner(m);m.score++
   say(p,'Capture '+m.score+'/3! The red banner has been returned.')
   return
 }
 if(m.flag){say(p,'You already have the banner. Capture at the blue standard.');return}
 var gear=[],i=0
 ;[3,5].forEach(function(slot){
   var item=eq.get(slot)
   if(item){while(i<28&&bag.get(i))i++;gear.push({i:i++,slot:slot,item:item})}
 })
 if(i>28){say(p,'Make room for your equipped weapon and shield first.');return}
 stopFight(p);m.hero.plan=null;m.gear=gear;m.flag=true
 gear.forEach(function(g){bag.replace(g.item,g.i);g.item=bag.get(g.i);eq.replace(null,g.slot)})
 eq.replace(new Item(4039),3);refresh(p)
 say(p,'You wield the Zamorak banner! Click Capture on your blue rooftop standard.')
}
function fire(m,o){
 var p=m.p,bag=p.getInventory(),src=o.getLocation().transform(1,1,0)
 if(o.getId()!==4382){say(p,'Only the red team can use that catapult.');return}
 if(dist(p.getLocation(),src)>2){say(p,'Stand next to your catapult on the field.');return}
 if(m.reload>m.t){say(p,'The catapult is reloading.');return}
 if(!bag.contains(4043,1)){say(p,'Take a rock from the western supply table in the blue courtyard.');return}
 var targets=m.units.filter(function(u){return exposed(m,u)&&dist(src,u.b.getLocation())<=40})
 if(!targets.length){say(p,'No red fighters in range on the battlefield.');return}
 var best=0,aim
 targets.forEach(function(u){
   var l=u.b.getLocation(),count=targets.filter(function(v){return dist(l,v.b.getLocation())<=2}).length
   if(count>best){best=count;aim=new L(l)}
 })
 if(!bag.remove(new Item(4043)))return
 m.reload=m.t+10;m.shot={at:m.t+3,aim:aim}
 say(p,'Rock launched toward '+aim.getX()+', '+aim.getY()+'!')
 J('core.game.node.entity.impl.Projectile').create(src,aim,304,60,8,0,90,35,0).send()
}
function exposed(m,u){return u.side===1&&!u.down&&!(u.safe>m.t||u.transit>m.t)&&u.b.isActive()&&sector(u.b.getLocation())==='0A'}
function land(m){
 var shot=m.shot,n=0;m.shot=null
 m.units.forEach(function(u){
   if(exposed(m,u)&&dist(shot.aim,u.b.getLocation())<=2){
     u.b.getImpactHandler().manualHit(m.p,12+Math.floor(Math.random()*14),J('core.game.node.entity.combat.ImpactHandler$HitsplatType').NORMAL);n++
   }
 })
 say(m.p,'Catapult impact! Red fighters caught: '+n+'.')
}
function pass(m,o){
 var b=m.p,l=b.getLocation(),a=sector(l),obj=o.getLocation()
 if(o.getId()!==4469||m.flag){say(b,'You cannot enter this spawn room.');return}
 var name=obj.getX()===2426?'outer barrier':'inner barrier'
 var e=edges.filter(function(k){return k.a===a&&k.name===name&&(k.a==='1A'||k.b==='1A')})[0]
 if(!e||dist(l,obj)>2){say(b,'Move beside the blue barrier.');return}
 stopFight(b);m.hero.plan=null
 b.teleport(e.q);m.hero.transit=m.t+2
}
function scenery(p,o){
 try{
  var m=current
  if(!m||m.p!==p){say(p,'These controls are for a local Castle Wars match.');return true}
  if(m.hero.down||m.hero.transit>m.t||m.hero.safe>m.t||p.getLocks().isMovementLocked()||m.score>=3)return true
  var id=o.getId()
  if(id===4469||id===4470)pass(m,o)
  else if(id===4902||id===4903)capture(m,id)
  else fire(m,o)
 }catch(e){log(e);if(current&&current.p===p)close(current,'Interaction interrupted.')}
 return true
}
function bind(){
 var I=J('core.game.interaction.InteractionListeners'),t=J('core.game.interaction.IntType').SCENERY.ordinal()
 var H=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:scenery})
 ;[[4469,'pass'],[4470,'pass'],[4902,'capture'],[4903,'capture'],[4381,'operate'],[4382,'operate']].forEach(function(a){
   if(!I.get(a[0],t,a[1]))I.add(a[0],t,Java.to([a[1]],'java.lang.String[]'),new H())
 })
}


