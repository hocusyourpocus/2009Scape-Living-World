// The installed BA plugin only marks the zone. Solo exercises award no items or Honour.
var rolesBA10=['Attacker','Collector','Healer','Defender'],callsBA10=[['Red','Green','Blue'],['Style1','Style2','Style3','Style4'],['Tofu','Crackers','Worms'],['Tofu','Worms','Meat']]
var skillsBA10=['Call an egg colour to the collector. Attack with the style called back.','Call an attack style to the attacker. Collect the requested egg colour.','Call a lure to the defender. Use the spring to refill your vial.','Call poison food to the healer. Lure the runners to a trap.']
function areaBA10(p){
 var l=p.getLocation(),x=l.getX(),y=l.getY()
 if(l.getZ()!==0)return 0
 if(x>=2518&&x<=2543&&y>=3555&&y<=3585)return 1
 if(x>=2574&&x<=2613&&y>=5258&&y<=5301)return 2
 if(x>=1856&&x<1920&&y>=5440&&y<5504)return 3
 return 0
}
function readyBA10(p){
 return idle6(p)&&!p.getLocks().isInteractionLocked()&&!p.getExtension(BH7.class)&&!rosters9.containsKey(p)
}
function moveBA10(p,x,y){
 var t=new L(x,y,0)
 if(!readyBA10(p)||RM2.isClipped(t)){msg6(p,'Finish your action or wait for the path to clear.');return false}
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(t);return true
}
function promptBA10(p,s){
 var list=callsBA10[s.role]
 s.ask=list[floor(Math.random()*list.length)]
 msg6(p,rolesBA10[s.role]+' practice. Call '+s.ask+' with ::bacall or your horn. Eggs '+s.bag+' / loaded '+s.loaded+' / hits '+s.hits+'/'+s.goal+'.')
}
function startBA10(p,wave,role){
 if(!moveBA10(p,1885,5458))return
 var s=ctx6(p).drillBA10={wave:wave,role:role,bag:0,loaded:0,hits:0,goal:1+floor((wave-1)/3),fatigue:0,vial:0,next:0}
 msg6(p,'Solo call drill '+wave+'. '+skillsBA10[role]+' Load eggs with ::bacall empty, then shoot at a launcher.')
 promptBA10(p,s)
}
function selectBA10(p,w){
 var area=areaBA10(p)
 menu9(p,'Practice wave '+w+' - pick a role',rolesBA10,function(i){
 if(areaBA10(p)===area&&area===2)startBA10(p,w,i)
 })
}
function roomBA10(p,w){
 if(areaBA10(p)!==2||w<1||w>11)return
 var x=[2579,2587,2599,2607][(w-1)%4],y=5296-10*floor((w-1)/4)
 if(moveBA10(p,w===11?2602:x,y))msg6(p,w===11?'Read the information scroll to practise. Pass the door to return.':'Take a scroll or climb down the ladder. Pass the door to return.')
}
function boardBA10(p,start){
 if(areaBA10(p)!==2){infoBA10(p);return}
 var ids=start===9?[9,10,11]:[start,start+1,start+2,start+3]
 var labels=ids.map(function(i){return i===11?'Quick start room':'Wave room '+i})
 labels.push(start===9?'Back to rooms 1-4':'More rooms')
 menu9(p,'Choose a practice room',labels,function(i){
 if(areaBA10(p)!==2)return
 if(i===ids.length)boardBA10(p,start===9?1:start+4);else roomBA10(p,ids[i])
 })
}
function infoBA10(p){
 menu9(p,'Barbarian Assault practice',rolesBA10.concat(['Getting started']),function(i){
 if(i<4)msg6(p,skillsBA10[i])
 msg6(p,'Climb down the outpost ladder, read the blackboard and pick a room. Solo drills give no Honour. Captain Cain sells the torso.')
 })
}
function callBA10(p,r,o){
 var s=ctx6(p).drillBA10
 if(areaBA10(p)!==3||!s){msg6(p,'Join a drill from the outpost training rooms first.');return}
 if(o==='leave'){if(moveBA10(p,2593,5264))delete ctx6(p).drillBA10;return}
 if(o==='look-in'){msg6(p,'Practice eggs '+s.bag+' / loaded '+s.loaded+' / healing doses '+s.vial+'.');return}
 if(o==='empty'){s.loaded+=s.bag;s.bag=0;s.poison=false;msg6(p,'Launcher ready with '+s.loaded+' practice eggs.');return}
 if(o==='medic'){
 if(s.vial&&s.fatigue>0){s.vial--;s.fatigue=0;msg6(p,'Practice fatigue cleared.')}else msg6(p,'Medic called. Refill at the spring to clear practice fatigue.')
 return
 }
 if(s.hits>=s.goal){msg6(p,'Drill complete. Exit by the ladder or ::bacall leave.');return}
 if(o==='menu'){
 var a=callsBA10[s.role]
 menu9(p,'Call '+s.ask,a.concat(['Medic']),function(i){if(s===ctx6(p).drillBA10)callBA10(p,s.role,i===a.length?'medic':'tell-'+a[i].toLowerCase())});return
 }
 if(r!==s.role||o!=='tell-'+s.ask.toLowerCase()){
 s.fatigue=min(3,s.fatigue+1);msg6(p,'Wrong call. Use '+rolesBA10[s.role]+' to call '+s.ask+'.');return
 }
 if(s.fatigue>=3){msg6(p,'Recover at the spring or use a healing dose with ::bacall medic.');return}
 if(s.bag+s.loaded>=s.goal-s.hits){msg6(p,'Load your eggs with ::bacall empty and shoot at a launcher.');return}
 if(s.next>step5)return
 s.next=step5+2;s.bag++;msg6(p,'Correct call. One practice egg added. Use ::bacall empty to load it.')
 promptBA10(p,s)
}
function actBA10(p,n,op){
 var id=n.getId(),l=n.getLocation(),x=l.getX(),y=l.getY(),a=areaBA10(p),c=ctx6(p)
 if(!a||distanceLoc(p.getLocation(),l)>4||!readyBA10(p))return
 if(id===5030||id===20134&&a===1){infoBA10(p);return}
 if(id===5029){
 var npc=spotNPC5(p).filter(function(t){return t.getId()===5030})[0]
 msg6(p,'No Honour is granted in practice. Captain Cain offers his normal Fighter torso purchase for coins.')
 if(npc)p.getDialogueInterpreter().open(5030,Java.to([npc],'java.lang.Object[]'))
 return
 }
 if(id>=20164&&id<=20168){msg6(p,['Fighter - use the called attack style.','Healer - feed it the called poisoned food.','Runner - lure it onto an armed trap.','Ranger - use the called attack style.','Queen spawn - watch your team health.'][id-20164]);return}
 if(id===20228){p.getBank().openDepositBox();return}
 if(id===20226&&a===1){if(moveBA10(p,2593,5264))msg6(p,'Read the blackboard on the west wall to choose a practice room.');return}
 if(a===2){
 if(id===20227){moveBA10(p,2534,3571);return}
 if(id===20134){boardBA10(p,1);return}
 if(id>=20199&&id<=20209){moveBA10(p,2593,5264);return}
 if(id===20149||id===20193||id===20229){
 var w=id===20229?1:(y>5290?0:y>5280?4:8)+(x<2583?1:x<2595?2:x<2605?3:4)
 selectBA10(p,w);return
 }
 }
 if(a!==3)return
 if(id===20194){if(moveBA10(p,2593,5264))delete c.drillBA10;return}
 var s=c.drillBA10
 if(!s){msg6(p,'Climb up the southwest ladder and join a practice room.');return}
 if(id===20151){moveBA10(p,1885,5458);msg6(p,'You emerge at the training area entrance.');return}
 if(id===20150){
 if(op==='drink-from'){s.fatigue=0;msg6(p,'You drink from the spring and recover from practice fatigue.')}
 else{s.vial=4;msg6(p,'Practice vial refilled. Use ::bacall medic to clear fatigue.')}
 return
 }
 if(id===20133){
 if(!s.loaded){msg6(p,'Load the launcher with ::bacall empty.');return}
 s.loaded--;s.hits++;p.animate(new Anim(827));msg6(p,'Practice hit '+s.hits+'/'+s.goal+'.')
 if(s.hits>=s.goal)msg6(p,'Completed wave '+s.wave+' call drill. Use ::bacall leave or the ladder to return.')
 }
}
function registerBA10(){
 var rows=[[5029,'get-rewards'],[5029,'talk-to'],[5030,'tutorial'],[20133,'shoot'],[20134,'read'],[20149,'take-from'],[20150,'drink-from'],[20150,'take-from'],[20151,'enter'],[20193,'climb-down'],[20194,'climb-up'],[20226,'climb-down'],[20227,'climb-up'],[20228,'deposit'],[20229,'read']]
 for(var id=20199;id<=20209;id++)rows.push([id,'pass'])
 for(var j=20164;j<=20168;j++)rows.push([j,'inspect'])
 rows.forEach(function(a){listen9(a[0],a[0]<10000?2:1,a[1],actBA10)})
 function horn(id,r,ops){ops.forEach(function(o){listen9(id,0,o,function(p){if(p.getInventory().getAmount(id)>0)callBA10(p,r,o)})})}
 ;[[10516,10520],[10560,10560],[10526,10530],[10538,10538]].forEach(function(pair,r){
 for(var i=pair[0];i<=pair[1];i++)horn(i,r,callsBA10[r].map(function(v){return 'tell-'+v.toLowerCase()}).concat(['medic']))
 })
 for(var b=10521;b<=10525;b++)horn(b,-1,['look-in','empty'])
 ;[[20133,'shoot'],[20194,'climb-up'],[20151,'enter']].forEach(function(a){
 if(IL6.getOverride(1,a[0],a[1])||IL6.getOverride(1,a[0]))return
 var D=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){return a[0]===20133?new L(n.getLocation().getX(),5477,0):a[0]===20194?new L(1877,5457,0):new L(1885,5454,0)}})
 IL6.addDestOverrides(1,Java.to([a[0]],'int[]'),Java.to([a[1]],'java.lang.String[]'),new D())
 })
 cmd6('bacall',function(p,k,a,say,c){
 if(areaBA10(p)===2){boardBA10(p,1);return}
 callBA10(p,c.drillBA10?c.drillBA10.role:0,a[0]||'menu')
 })
}
try{registerBA10()}catch(e){err2('ba10',e)}

