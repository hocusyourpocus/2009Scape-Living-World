// Extra BA practice equipment. Counters live only on the current drill.
var firstBAT10=startBA10,placedBAT10=false
function setupBAT10(){
 if(placedBAT10)return
 placedBAT10=true
 ;[[20233,1877,5463],[20250,1884,5463],[20232,1891,5463],[20231,1898,5463],[20264,1886,5476]].forEach(function(a){
 var l=new L(a[1],a[2],0)
 if(!RM2.getObject(l)&&!RM2.isClipped(l))SCB9.add(new Object5(a[0],l))
 })
}
startBA10=function(p,w,r){
 firstBAT10(p,w,r)
 try{if(ctx6(p).drillBA10)setupBAT10()}catch(e){err2('kitBA10',e)}
}
function useBAT10(p,n,o){
 if(areaBA10(p)!==3||!readyBA10(p)||distanceLoc(p.getLocation(),n.getLocation())>4)return
 var id=n.getId(),s=ctx6(p).drillBA10
 if(!s){msg6(p,'Start a practice drill from a room to use this equipment.');return}
 var supplies=s.kit||(s.kit={}),key=o.replace('take-',''),a=n.getLocation(),xy=a.getX()+','+a.getY()
 if(id===20247||id===20248){callBA10(p,s.role,'menu');return}
 if(id===20241||id===20242||id===20243){
 var items=id===20241?['arrows','runes']:id===20242?['crackers','tofu','worms']:['vial','tofu','worms','meat']
 var added=o==='stock-up'?items:[key]
 added.forEach(function(k){if(k==='vial')s.vial=4;else supplies[k]=3})
 msg6(p,'Practice supplies refilled - '+added.join(', ')+'. '+(id===20241?'Use them to block the north caves.':id===20242?'Use the bait to fix the runner trap.':'Use meat to poison an egg, or ::bacall medic to heal fatigue.'));return
 }
 if(id>=20237&&id<=20239){
 var blocked=s.blocked||(s.blocked={})
 if(id===20238){
 if(blocked[xy]){delete blocked[xy];p.animate(new Anim(827));msg6(p,'You reopen the practice cave.')}else msg6(p,'The temporary barrier will clear shortly.')
 return
 }
 if(blocked[xy]&&blocked[xy]>step5){msg6(p,'That cave is already protected.');return}
 var k=supplies.arrows?'arrows':supplies.runes?'runes':null
 if(!k){msg6(p,'Take arrows or runes from the attacker machine to secure a practice cave.');return}
 supplies[k]--;blocked[xy]=step5+50;s.fatigue=max(0,s.fatigue-1)
 p.animate(new Anim(827))
 if(id===20237)SCB9.replace(n,n.transform(20238),50)
 msg6(p,'You secure the cave for 30 seconds and clear one point of fatigue.');return
 }
 if(id===20230||id===20231){
 if(!supplies.crackers&&!supplies.worms&&!supplies.tofu){msg6(p,'Stock up at the defender machine for practice bait.');return}
 var bait=supplies.crackers?'crackers':supplies.worms?'worms':'tofu'
 if(SCB9.replace(n,n.transform(20135),50)){supplies[bait]--;s.fatigue=0;p.animate(new Anim(827));msg6(p,'Trap repaired and baited for 30 seconds. Fatigue cleared.')}
 return
 }
 if(id===20250){supplies.spikes=1;p.animate(new Anim(827));msg6(p,'You gather practice spikes. Dip a poisoned egg into lava.');return}
 if(id>=20232&&id<=20235){
 if(!s.bag){msg6(p,'Make a correct role call to collect a practice egg first.');return}
 if(id===20233||id===20235){
 if(!supplies.meat){msg6(p,'Collect meat from the healer machine to practise poisoning.');return}
 if(s.poison){msg6(p,'The egg is already poisoned.');return}
 supplies.meat--;s.poison=true;msg6(p,'Practice egg poisoned. Gather spikes and dip it into lava.');return
 }
 if(!s.poison||!supplies.spikes){msg6(p,'Poison a practice egg and take spikes from the mushroom first.');return}
 s.poison=false;supplies.spikes=0;s.bag--;s.loaded++;s.fatigue=0
 msg6(p,'Omega egg prepared and loaded. Shoot it at the launcher.');return
 }
 if(id>=20264&&id<=20266){if(o==='load')s.poison=false;callBA10(p,s.role,o==='load'?'empty':'look-in')}
}
function registerBAT10(){
 ;[[20230,'fix'],[20231,'fix'],[20232,'dunk'],[20233,'dunk'],[20234,'dunk'],[20235,'dunk'],[20237,'block'],[20238,'demolish'],[20239,'fix'],[20241,'take-runes take-arrows'],[20242,'stock-up take-crackers take-tofu take-worms'],[20243,'stock-up take-vial take-tofu take-worms take-meat'],[20247,'call'],[20248,'call'],[20250,'get-spikes'],[20264,'look-in load'],[20265,'look-in load'],[20266,'look-in load']].forEach(function(row){
 row[1].split(' ').forEach(function(o){listen9(row[0],1,o,useBAT10)})
 })
 if(!IL6.getOverride(1,20247,'call')){
 var Dest=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(){return new L(1905,5459,0)}})
 IL6.addDestOverrides(1,Java.to([20247],'int[]'),Java.to(['call'],'java.lang.String[]'),new Dest())
 }
}
try{registerBAT10()}catch(e){err2('toolsBA10',e)}

