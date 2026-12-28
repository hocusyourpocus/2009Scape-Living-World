// Tower of Life. Quest-owned state stays on each player. The tower and
// basement are shared scenes. No area-wide transformations or door toggles.
;(function(){
 var KEY='TOWER_OF_LIFE',NPC=J('core.game.node.entity.npc.NPC')
 function stage(p){return stageQuest12(p,KEY)}
 function move(p,n){return advanceQuest12(p,KEY,n)}
 function say(p,s){msg6(p,s)}
 function near(p,n){return p&&p.isActive()&&n&&n.isActive()&&distanceLoc(p.getLocation(),n.getLocation())<=4&&!p.isTeleporting()}
 function later(f){var T=Java.extend(Pulse,{pulse:function(){try{f()}catch(e){err2('tower12',e)}return true}});GW.getPulser().submit(new T(1))}
 function ask(p,node,title,labels,fn){
 var initial=stage(p)
 if(!near(p,node))return
 menu9(p,title,labels,function(i){
 if(stage(p)!==initial||!near(p,node)||p.inCombat())return
 later(function(){if(stage(p)===initial&&near(p,node)&&!p.inCombat())fn(i)})
 })
 }
 function flag(p,k){return !!p.getAttribute('/save:twelve-tower-'+k)}
 function mark(p,k){p.setAttribute('/save:twelve-tower-'+k,java.lang.Boolean.TRUE)}
 function builder(p){return [10862,10863,10864,10865].every(function(i){return p.getEquipment().getAmount(i)>0})}
 function owns(p,id){return p.getInventory().getAmount(id)||p.getBank().getAmount(id)||p.getEquipment().getAmount(id)}
 function award(p,id){
 if(owns(p,id)){say(p,'You already have that piece of the outfit. Check your bank.');return false}
 if(!add6(p,id,1)){say(p,'Make one free inventory space first.');return false}
 say(p,'You receive a '+new Item(id).getName()+'.');return true
 }
 function route(p,x,y,z){
 if(p.inCombat()||p.isTeleporting())return
 var l=new L(x,y,z)
 if(!RM2.isTeleportPermitted(l)){say(p,'The way is blocked.');return}
 p.getProperties().setTeleportLocation(l)
 }
 function goal(s){
 if(s===0)return ['Speak to Effigy north of the Tower of Life,','south of East Ardougne.','I need 10 Construction, a beer, a hammer','and a saw or crystal saw.']
 if(s===10)return ['Find the foreman Bonafido by the tower.']
 if(s===11)return ["I need to look the part of a builder.","Black-eye has a spare hard hat.","The Guns might trade his shirt for a beer.","Gummy lost trousers near the southeast shore.","No fingers has boots in his pockets.","I should wear it all and find Bonafido."]
 if(s===20)return ['Search supply crates on the ground floor.','Bring 4 valve wheels, 4 coloured balls and','3 metal sheets to the pressure machine','one floor up. Keep a hammer and saw.']
 if(s>=21&&s<=24)return ['I have fitted the pressure parts.','Seal and fill the four pipes at the machine.',(s-21)+' of 4 are full.']
 if(s===25)return ['Carry 4 pipes, 5 pipe rings and 6 rivets','from the crates to the pipe machine','two floors up. Bring the hammer and saw.']
 if(s>=26&&s<=29)return ['Finish laying the pipe route on floor two.',(s-26)+' of 4 connections are secure.']
 if(s===30)return ['Take 5 metal bars, 4 binding fluids,','a hammer and a saw up the ladder.','Repair the cage at the top.']
 if(s>=31&&s<=42)return ['Repair the cage at the top of the tower.',(s-31)+' of 12 gaps are closed.']
 if(s===43)return ['Tell Effigy the machines are ready.']
 if(s===50)return ['Go to the top and activate the cage.']
 if(s===55)return ['The creature is awake. Find Effigy outside.']
 if(s===60)return ['Speak to the Homunculus at the top.','Help it decide between logic and magic.']
 if(s===71||s===72)return ['Tell Effigy what the Homunculus decided.']
 if(s===80||s===81)return ['Open the trapdoor by the south wall inside','the tower and climb down.']
 if(s===90||s===91)return ['Find the Homunculus north of the ladder','in the basement laboratory.']
 return ['I returned the laboratory to the Homunculus.','The builders are free to go home.','I can visit the tower and its basement.']
 }
 registerQuest12({key:KEY,qp:2,xp:[[22,1000],[12,500],[17,500]],icon:10862,
 rewards:['1,000 Construction XP','500 Crafting XP','500 Thieving XP','Builder outfit and laboratory access'],
 journal:function(p,s){return ['Tower of Life',''].concat(goal(s))},
 updateVarps:function(p,s){
 API6.setVarbit(p,3339,s>=30?2:0,true)
 API6.setVarbit(p,3354,s>=55?1:0,true)
 API6.setVarbit(p,3372,s>=80&&flag(p,'open')?1:0,true)
 }})
 var htest=[
 ['Black-eye: Nails in a rocking chair?',['Two','Three','Five'],1],
 ['Three nails, planks and cloth give me...',['Torn curtains','A wooden bed','A screen'],0],
 ['A fish pond calls for which material?',['Five limestone bricks','Two oak planks','Ten soft clay'],2]]
 var btest=[
 ['Bonafido: Drink for a short work break?',['Grog','Tea','Wine'],1],
 ['How do you get the crew to notice you?',['Whistle loudly','Whisper','Hide behind a barrel'],0],
 ['When do you replace worn trousers?',['Every week','When stained','When my legs feel cold'],2],
 ['A tiny nick on your finger. What now?',['Quit the job','Carry on building','Demand a pay rise'],1]]
 function quiz(p,n,test,i){
 var r=test[i]
 ask(p,n,r[0],r[1],function(j){
 if(r[2]!==j){say(p,'That did not convince him. Speak to him to try again.');return}
 if(i+1<test.length){quiz(p,n,test,i+1);return}
 if(test===htest)award(p,10862)
 else if(builder(p)&&move(p,20))say(p,'Bonafido opens the site to you. Find parts in the crates, then take the west stairs.')
 })
 }
 function awaken(p,n){
 ask(p,n,'Power the cage for Effigy?',['Start the machinery.','Leave it alone.'],function(i){
 if(i||!move(p,55))return
 p.animate(new Anim(898))
 say(p,'The pipes roar. A voice inside the cage asks for a name. Effigy reaches for a shackle.')
 say(p,'A bolt of light sends the alchemists running. Speak to Effigy outside.')
 })
 }
 function effigy(p,n){
 var s=stage(p)
 if(!s){
 if(p.getSkills().getStaticLevel(22)<10){say(p,'Effigy needs a builder with at least 10 Construction.');return}
 say(p,'Effigy: The builders walked off the job. We need someone to finish the tower.')
 ask(p,n,'Help the alchemists?',['I will speak to the foreman.','Not today.'],function(i){if(!i&&move(p,10))say(p,'Ask Bonafido why his crew left.')})
 }else if(s===43){if(move(p,50))say(p,'Effigy: Meet us by the cage. Start it when you are ready.')}
 else if(s===55){if(move(p,60))say(p,'Effigy: I never expected it to speak! Please go back up and calm it down.')}
 else if(s===71||s===72){
 ask(p,n,'Who should decide the creature\'s fate?',['The Homunculus should decide.','Give me a moment.'],function(i){
 if(!i&&move(p,s+9)){say(p,'The Homunculus sends the alchemists away and invites you downstairs.');say(p,'Open the trapdoor by the south wall of the ground floor.')}
 })
 }else say(p,goal(s).join(' '))
 }
 function foreman(p,n){
 var s=stage(p)
 if(s===10){if(move(p,11))say(p,'Bonafido: My crew heard cries inside. Get a hard hat, shirt, trousers and boots from the four builders, then show me you belong here.');return}
 if(s===11&&builder(p)){quiz(p,n,btest,0);return}
 say(p,goal(s).join(' '))
 }
 function worker(p,n){
 var id=n.getId(),s=stage(p)
 if(s<11){say(p,'Ask Effigy and Bonafido what happened here first.');return}
 if(id===5589){
 if(owns(p,10862)){say(p,'Black-eye: Keep that hat on while you work.');return}
 quiz(p,n,htest,0)
 }else if(id===5590){mark(p,'boots');say(p,'No fingers: Spare boots? I keep a pair in my pocket. They stay there, understood?')}
 else if(id===5591){mark(p,'trousers');say(p,'Gummy: My trousers blew into the plants southeast of the tower. Search by the shore.')}
 else if(id===5592){
 if(owns(p,10863)){say(p,'The Guns: You already have the shirt.');return}
 ask(p,n,'The Guns offers a shirt for one beer.',['Hand over a beer.','Keep it.'],function(i){
 if(i||owns(p,10863))return
 if(!use5(p,1917)){say(p,'Bring a beer from the pub.');return}
 if(!award(p,10863))add6(p,1917,1)
 })
 }
 }
 function boots(p,n){
 if(stage(p)<11||!flag(p,'boots')){say(p,'Try talking to him about his boots first.');return}
 if(owns(p,10865)){say(p,'You already have the boots.');return}
 p.animate(new Anim(881))
 if(Math.random()<Math.min(0.95,0.55+p.getSkills().getLevel(17)*0.01))award(p,10865)
 else say(p,'He turns around before you reach his pocket. Try again.')
 }
 function searchPlant(p,n){
 if(stage(p)<11||!flag(p,'trousers')){say(p,'There are only leaves here.');return}
 if(n.getLocation().getX()>=2654&&n.getLocation().getY()<=3212)award(p,10864)
 else say(p,'Search farther southeast near the water.')
 }
 var materials=[[10873,3],[10870,4],[10872,5],[10871,4],[10866,6],[10876,5],[10874,4],[10875,4],[10875,4],[10873,3]]
 var kits=[[[10875,4],[10873,3],[10874,4]],[[10871,4],[10872,5],[10866,6]],[[10876,5],[10870,4]]]
 function crate(p,n){
 var item=materials[n.getId()-21908],s=stage(p),id=item[0],amount=item[1]
 if(s<20){say(p,'The foreman has not authorised you to take anything.');return}
 if(s>=43||kits.some(function(kit,i){return s>[20,25,30][i]&&kit.some(function(v){return id===v[0]})})){say(p,'You no longer need this material.');return}
 var left=amount-p.getInventory().getAmount(id)
 var name=String(new Item(id).getName())
 if(left<1){say(p,'You have enough '+name.toLowerCase()+'.');return}
 ask(p,n,name+' in this crate',['Take one.','Take what I need ('+left+').','Leave it.'],function(i){
 if(i===2)return
 var count=Math.min(i?left:1,amount-p.getInventory().getAmount(id))
 if(count<1)return
 if(!add6(p,id,count)){say(p,'Make more inventory space first.');return}
 say(p,'Collected '+count+' x '+name+'.')
 })
 }
 function fitParts(p,kit){
 var inv=p.getInventory()
 if(!inv.getAmount(2347)||!inv.getAmount(8794)&&!inv.getAmount(9625)){say(p,'Bring a hammer and a saw or crystal saw.');return false}
 if(kit.some(function(a){return inv.getAmount(a[0])<a[1]})){say(p,'Required parts: '+kit.map(function(a){return a[1]+' x '+new Item(a[0]).getName()}).join(', ')+'. Search the ground-floor crates.');return false}
 var used=[]
 for(var i=0;i<kit.length;i++){
 var id=kit[i][0],q=kit[i][1],before=inv.getAmount(id)
 use5(p,id,q)
 var taken=before-inv.getAmount(id)
 if(taken)used.push([id,taken])
 if(taken!==q){used.forEach(function(a){add6(p,a[0],a[1])});say(p,'I could not fit the parts.');return false}
 }
 p.animate(new Anim(898))
 return true
 }
 function fail(p){say(p,'That did not fit. Select Fix to continue from this step.')}
 var pressureSteps=[[2,0,0],[4,1,2],[3,1,1],[1,0,0]]
 function pressure(p,n){
 var s=stage(p),t=pressureSteps[s-21]
 say(p,'The left lever controls pipes 1 and 2. The right lever controls 3 and 4.')
 ask(p,n,'Pipe '+t[0]+': choose the supply lever.',['Left lever','Right lever'],function(i){
 if(i!==t[1]){fail(p);return}
 var hints=['Leak two turns to the left.','Two right turns, then back one.','Three right turns, then back one.']
 ask(p,n,hints[t[2]],['Left twice, then fill.','Right twice, back one, then fill.','Right three, back one, then fill.'],function(j){
 if(j!==t[2]){fail(p);return}
 if(!move(p,s+1))return
 if(s===24)say(p,'All four pipes hold water. Repair the pipe machine upstairs.')
 else pressure(p,n)
 })
 })
 }
 var pipeParts=[['West inlet, east outlet.',0],['West inlet, south outlet.',2],['North inlet, east outlet.',1],['West inlet, north outlet.',3]]
 function pipes(p,n){
 var s=stage(p),r=pipeParts[s-26]
 ask(p,n,'Join '+(s-25)+': '+r[0],['Straight across','Bend north to east','Bend west to south','Bend west to north'],function(i){
 if(i!==r[1]){fail(p);return}
 if(!move(p,s+1))return
 if(s===29)say(p,'Water reaches the roof. Bring metal bars and binding fluid to the cage.')
 else pipes(p,n)
 })
 }
 var cageBars=[2,3,-2,2,-4,-2,4,-2,-3,2,2,-2]
 function cage(p,n){
 var s=stage(p),i=s-31,bar=cageBars[i]
 say(p,'Face '+(1+Math.floor(i/3))+' of 4. One full square takes two units of metal.')
 ask(p,n,bar>0?'Join the left and right sockets.':'Join the top and bottom sockets.',['Horizontal bar','Vertical bar'],function(z){
 if(z!==(bar<0?1:0)){fail(p);return}
 ask(p,n,'Gap spans '+(Math.abs(bar)/2)+' squares.',['1 unit','2 units','3 units','4 units'],function(j){
 if(j+1!==Math.abs(bar)){fail(p);return}
 if(!move(p,s+1))return
 if(s===42)say(p,'The cage is secure. Tell Effigy outside.')
 else cage(p,n)
 })
 })
 }
 function machine(p,n,index){
 var s=stage(p),start=[20,25,30][index],end=[25,30,43][index]
 if(index===2&&s===50){awaken(p,n);return}
 if(s<start||s>=end){say(p,goal(s).join(' '));return}
 if(s===start){
 if(!fitParts(p,kits[index]))return
 if(!move(p,s+1))return
 }
 ;[pressure,pipes,cage][index](p,n)
 }
 var riddles=[
 ['What makes a seed wake?','Heat, water and time.','A sleeping spirit stirs.'],
 ['How do birds know the way home?','They follow familiar landmarks.','The wind carries a charm.'],
 ['Why do stars fade at dawn?','Daylight is too bright to see them.','The sun hides them with a spell.'],
 ['How did you know I was afraid?','I heard your voice shake.','Our minds share an enchantment.'],
 ['What holds these walls together?','Stone and careful measurements.','The will of an earth elemental.'],
 ['Where do dreams come from?','Our memories meet in new ways.','A door opens to another realm.'],
 ['What gives me a future?','Decisions I can make for myself.','The spark inside my soul.']]
 function ponder(p,n,count,score){
 var r=riddles[count%riddles.length]
 var flip=count%2===1
 say(p,'The Homunculus leans towards '+(score<0?'magic':score>0?'logic':'neither side')+' ('+Math.abs(score)+'/7).')
 ask(p,n,r[0],flip?[r[2],r[1],'I am unsure.']:[r[1],r[2],'I am unsure.'],function(i){
 score+=i===2?0:i===(flip?1:0)?1:-1
 if(Math.abs(score)<7){ponder(p,n,count+1,score);return}
 if(move(p,score>0?71:72))say(p,'The Homunculus has chosen '+(score>0?'logic':'magic')+'. Speak with Effigy outside.')
 })
 }
 function homunculus(p,n){
 var s=stage(p)
 if(n.getLocation().getZ()===3){
 if(s===60)ponder(p,n,0,0)
 else if(s<55)say(p,'The figure is motionless. Work on the cage first.')
 else say(p,goal(s).join(' '))
 }else if(s===90||s===91){
 ask(p,n,'This laboratory is finally mine.',['I trust you to use it well.','I will come back.'],function(i){if(!i&&move(p,100))say(p,'The Homunculus thanks you for helping it find its own purpose.')})
 }else say(p,s===100?'The Homunculus welcomes you back to the laboratory.':goal(s).join(' '))
 }
 function entrance(p,n){
 if(p.getLocation().getY()<=3224){route(p,2649,3226,0);return}
 if(stage(p)<20){say(p,'Bonafido is keeping the tower closed. Speak to Effigy and the builders.');return}
 route(p,2649,3224,0)
 }
 function trap(p,n,op){
 var s=stage(p)
 if(s<80){say(p,'The lower laboratory is still locked.');return}
 if(op==='close'){p.removeAttribute('twelve-tower-open');API6.setVarbit(p,3372,0,true);return}
 if(op==='open'){mark(p,'open');API6.setVarbit(p,3372,1,true);say(p,'You open the hatch. Choose Climb-down to enter the laboratory.');return}
 if(!flag(p,'open'))return
 if(s===80||s===81)move(p,s+10)
 route(p,3038,4376,0)
 }
 function bind(ids,t,op,fn){
 ids.forEach(function(id){listen9(id,t,op,function(p,n,option){if(near(p,n))fn(p,n,option)})})
 }
 bind([5578],2,'talk-to',effigy)
 bind([5580],2,'talk-to',foreman)
 bind([5589,5590,5591,5592],2,'talk-to',worker)
 bind([5590],2,'pickpocket',boots)
 bind([5585,5587],2,'talk-to',function(p,n){say(p,stage(p)<71?'Effigy is in charge. Ask him about our work.':'I think we should find another line of work.')})
 bind([5581,5582],2,'talk-to',homunculus)
 bind([21814],1,'open',entrance)
 bind([21924],1,'search',searchPlant)
 bind([21908,21909,21910,21911,21912,21913,21914,21915,21916,21917],1,'search',crate)
 bind([21873],1,'fix',function(p,n){machine(p,n,0)})
 bind([21943,21880],1,'fix',function(p,n){machine(p,n,1)})
 bind([21941,21870],1,'fix',function(p,n){machine(p,n,2)})
 bind([21944,21921],1,'open',trap)
 bind([21944,21922],1,'climb-down',trap)
 bind([21944,21922],1,'close',trap)
 var exitLoc=new L(3038,4375,0),routes=J('core.game.global.action.SpecialLadders')
 function spawn(a){
 var l=new L(a[1],a[2],a[3]),nearby=Java.from(RM2.getLocalNpcs(l,12).toArray())
 if(nearby.some(function(n){return n.isActive()&&n.getId()===a[0]}))return
 if(!RM2.isTeleportPermitted(l)){err2('tower12','Blocked NPC '+a[0]);return}
 var n=NPC.create(a[0],l,Java.to([],'java.lang.Object[]'))
 n.setRespawn(false);n.setWalks(false);n.setWalkRadius(0);n.init()
 }
 later(function(){
 var ladder=RM2.getObject(exitLoc)
 if(ladder&&ladder.getId()===17974&&!routes.getDestination(exitLoc))routes.add(exitLoc,new L(2647,3214,0))
 ;[[5578,2646,3227,0],[5580,2648,3228,0],[5585,2645,3226,0],[5587,2646,3229,0],
 [5589,2644,3228,0],[5590,2643,3226,0],[5591,2641,3224,0],[5592,2640,3223,0],
 [5581,2647,3217,3],[5582,3039,4396,0]].forEach(spawn)
 })
})()
