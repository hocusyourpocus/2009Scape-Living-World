// The cache contains the arena but only a zone marker. This is a local practice drill.
// The practice kit, logs, bark and bottles are session counters, never tradeable items.
var stepsTB10={
 '3777,2960':[3781,2973],'3777,2985':[3781,2973],
 '3789,2974':[3800,2974],'3799,2974':[3788,2974],
 '3820,2975':[3829,2975],'3828,2975':[3819,2975],
 '3838,2964':[3836,2975],'3838,2987':[3836,2975]
}
function moveTB10(p,x,y){
 var l=new L(x,y,0)
 if(RM2.isClipped(l)){msg6(p,'The landing is blocked.');return false}
 p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(l);return true
}
function validTB10(p){
 var l=p.getLocation()
 return l.getZ()===0&&l.getX()>=3776&&l.getX()<=3839&&l.getY()>=2944&&l.getY()<=3007
}
function readyTB10(p){
 return idle6(p)&&!p.getLocks().isInteractionLocked()&&!p.getExtension(BH7.class)&&!rosters9.containsKey(p)
}
function showTB10(p,s){
 msg6(p,'Brewing practice | bottles '+s.score+' | kit '+(s.tool?'yes':'no')+' | logs '+s.wood+' | bark '+s.bark+' | pressure '+s.pressure+'/10.')
 if(s.until>step5)msg6(p,'Take your rum from the belt at '+s.belt.join(', ')+'.')
 else msg6(p,'Take a tool, collect a log, cut a Scrapey tree, pump and vent, then collect the bottle. Use ::brewpractice leave to exit.')
}
function openTB10(p,top){
 var c=ctx6(p),s=c.brewTB10={tool:false,wood:0,bark:0,storage:75,pressure:0,score:0,until:0,cool:0,belt:top?[3821,3003]:[3812,2948],top:top}
 showTB10(p,s);return s
}
function leaveTB10(p){
 var c=ctx6(p),s=c.brewTB10
 if(moveTB10(p,3813,3022)){msg6(p,'Brewing practice finished. Bottles collected '+(s?s.score:0)+'.');delete c.brewTB10}
}
function hopTB10(p,n,x,y){
 if(!readyTB10(p)||!validTB10(p)||distanceLoc(p.getLocation(),n.getLocation())>2)return
 if(moveTB10(p,x,y)){p.faceLocation(n.getLocation());p.animate(new Anim(3067));p.lock(2)}
}
function useTB10(p,n,op){
 var l=n.getLocation(),x=l.getX(),y=l.getY(),id=n.getId(),top=y>2974
 if(l.getZ()!==0||x<3776||x>3839||y<2944||y>3025||distanceLoc(p.getLocation(),l)>max(n.getSizeX(),n.getSizeY())+1)return
 if(!readyTB10(p)){msg6(p,'Finish your current action first.');return}
 if(id===15985){p.getBank().openDepositBox();return}
 if(id===15984){
 if(y!==3015||(x!==3802&&x!==3823))return
 if(moveTB10(p,3816,x===3823?2999:2951))openTB10(p,x===3823)
 return
 }
 if(!validTB10(p))return
 if(id===15996){leaveTB10(p);return}
 var c=ctx6(p),s=c.brewTB10||openTB10(p,top)
 if(id===16005){
 var q=stepsTB10[x+','+y]
 if(q){hopTB10(p,n,q[0],q[1]);return}
 var west=x<3808
 if(!menu9(p,'Choose a landing',['North shore','South shore'],function(i){hopTB10(p,n,west?3777:3838,west?(i?2959:2986):(i?2963:2988))}))msg6(p,'Close your other dialogue first.')
 return
 }
 if(id===15934){s.tool=true;msg6(p,'You take a practice kit with a hatchet and knife. Cut a Scrapey tree to collect bark.');return}
 if(s.cool>step5){msg6(p,'Give it a moment.');return}
 if(id===15931){
 if(s.wood>=10||s.storage<1){msg6(p,s.wood>=10?'Your practice log bag is full.':'The store is empty. Cut a jungle tree for logs.');return}
 s.storage--;s.wood++;msg6(p,'Practice logs '+s.wood+'. Store '+s.storage+'.');return
 }
 if(id===15948||id===15951||id===15954||id===15970){
 var bark=id===15970
 if(!s.tool){msg6(p,'Take a tool from the workbench first.');return}
 if((bark?s.bark:s.wood)>=10){msg6(p,'Your practice bag is full.');return}
 s.cool=step5+4;p.animate(new Anim(879))
 if(bark){s.bark++;msg6(p,'You cut and strip a scrapey log. Bark '+s.bark+'.')}
 else{s.wood++;msg6(p,'You cut a jungle log. Practice logs '+s.wood+'.')}
 return
 }
 if(id===15928){
 if(op==='pump'){
 var settings=p.getSettings()
 if(s.pressure>=10||settings.getRunEnergy()<=50){msg6(p,s.pressure>=10?'The boiler is at full pressure.':'Rest until your run energy is above 50%.');return}
 settings.updateRunEnergy(10);s.pressure++;s.cool=step5+2;p.animate(new Anim(827));msg6(p,'Pressure '+s.pressure+'/10. Vent with a practice log and bark to bottle a batch.');return
 }
 if(!s.pressure){msg6(p,'Pump the boiler first.');return}
 if(s.until>step5){showTB10(p,s);return}
 if(!s.wood||!s.bark){s.pressure=0;msg6(p,'You vent the steam. For a practice batch, carry a log and scrapey bark.');return}
 var belt=top?[3821,3003]:[3812,2948],o=RM2.getObject(new L(belt[0],belt[1],0))
 if(!o||o.getId()!==15924||!SCB9.replace(o,o.transform(15926),100)){msg6(p,'The belt is busy. Try again shortly.');return}
 s.belt=belt;s.pressure=0;s.wood--;s.bark--;s.until=step5+100
 msg6(p,'The steam fills a practice bottle! Take-rum at '+belt.join(', ')+' within a minute.');return
 }
 if(id===15926){
 if(s.until<=step5||s.belt[0]!==x||s.belt[1]!==y){msg6(p,'No practice bottle ready for you.');return}
 s.until=0;s.score++;msg6(p,'Practice bottle '+s.score+' collected. The conveyor resets after one minute.');return
 }
}
function registerTB10(){
 ;[[15984,'open'],[15985,'deposit'],[15928,'pump'],[15928,'vent'],[15931,'take-log'],[15934,'take-tool'],[15948,'cut-down'],[15951,'cut-down'],[15954,'cut-down'],[15970,'cut-down'],[15996,'exit'],[16005,'jump-to'],[15926,'take-rum']].forEach(function(a){listen9(a[0],1,a[1],useTB10)})
 // Both log stores have collision on all four adjacent tiles. Approach from inside the brewery.
 if(!IL6.getOverride(1,15931,'take-log')&&!IL6.getOverride(1,15931)){
 var Dest=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){return n.getLocation().getY()>2974?new L(3810,2998,0):new L(3811,2947,0)}})
 IL6.addDestOverrides(1,Java.to([15931],'int[]'),Java.to(['take-log'],'java.lang.String[]'),new Dest())
 }
 cmd6('brewpractice',function(p,k,a,say,c){
 if(validTB10(p)){
 if(a[0]==='leave'){if(readyTB10(p))leaveTB10(p);else say('Finish your current action first.');return}
 if(c.brewTB10)showTB10(p,c.brewTB10);else openTB10(p,p.getLocation().getY()>2974)
 }else say('Open a waiting room door at 3802,3015 or 3823,3015 for solo brewing practice.')
 })
}
try{registerTB10()}catch(e){err2('brewing10',e)}

