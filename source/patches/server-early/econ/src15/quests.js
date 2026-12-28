// Original side stories. Stages are declarative so adding a chapter needs no command changes.
var tales6=[
 ['Bell Without a Clapper',[],2,[
 [0,'Hans: The river bell has gone quiet. Ask Bob about a spare clapper.'],
 [519,'Bob: Iron rings loud. Wood will carry in fog. Bring an iron bar or two logs.',{choice:[[2351,1],[1511,2]]}],
 [0,'Hans: Which side of the river needs to hear it first? Pick east or west.',{words:['east','west']}],
 [278,'Cook: I can hear it through the kitchen wall. The ferry can sail again!']]],
 ['A Parcel of Rain',[1],3,[
 [278,'Cook: A flour order vanished. Take my sealed receipt to Varrock.'],
 [550,'Lowe: My runner left a cipher. Three arrows north, two east, one south. Type the digits in that order.',{words:['321']}],
 [553,'Aubury: I can dry the ledger. Bring three air runes.',{give:[556,3]}],
 [278,'Cook: There is the signature. You saved my winter stores.']]],
 ['Smoke on the Quay',[1],3,[
 [558,'Gerrant: Our smokehouse needs fresh fish. Catch two fish after we speak. Or deliver three raw shrimps.'],
 [558,'Gerrant: Show me two Fishing XP gains or bring three raw shrimps.',{skill:10,count:2,alternative:[317,3]}],
 [583,'Betty: The chimney is plugged. Bring one rope to clear it.',{give:[954,1]}],
 [558,'Gerrant: The smoke is drifting out over the water again.']]],
 ['The Missing Rivets',[2],4,[
 [284,'Doric: My rivets keep vanishing. Check the road for goblin raiders.'],
 [580,'Flynn: Defeat three goblins anywhere, then check back here.',{kill:'goblin',count:3}],
 [284,'Doric: Bring a hammer and a steel bar. We can forge a lock.',{tool:2347,give:[2353,1]}],
 [519,'Bob: A fine lock. I will send the pattern on to the quay.']]],
 ['Two Copies of the Truth',[2,3],5,[
 [553,'Aubury: Two ledgers, two seals. Ask Herquin who cut the originals.'],
 [584,'Herquin: I need a chisel. Keep it after I check the seal.',{tool:1755}],
 [583,'Betty: The first seal bears a wave, the second a flame. Pick wave or flame.',{words:['wave','flame']}],
 [553,'Aubury: I need a binding. Bring a ball of wool and a mind rune.',{bundle:[[1759,1],[558,1]]}],
 [0,'Hans: The courier ledgers finally agree.']]],
 ['The Last Night Watch',[4,5],8,[
 [0,'Hans: Three roads need guards tonight. Start with the hill giants.'],
 [551,'Shopkeeper: Defeat two hill giants, then report to me.',{kill:'hill giant',count:2}],
 [580,'Flynn: Drive off one moss giant, then meet me.',{kill:'moss giant',count:1}],
 [558,'Gerrant: A lesser demon broke through. Defeat one before you return.',{kill:'lesser demon',count:1}],
 [284,'Doric: Bring two coal and an iron bar to repair the beacon.',{bundle:[[453,2],[2351,1]]}],
 [0,'Hans: All three roads are lit. The watch is yours to command.']]]
]
function stopScene6(c){
 var scene=c.scene;c.scene=null
 if(scene&&scene.camera)scene.camera.reset()
}
function startScene6(p,text){
 var c=ctx6(p);stopScene6(c)
 if(c.simple||p.inCombat())return
 var cam=new (J('core.api.utils.PlayerCamera'))(p)
 c.scene={camera:cam,origin:p.getLocation(),at:step5,caption:text,frame:0}
 try{cam.setPosition(2,3,460);p.animate(new Anim(863))}catch(e){stopScene6(c);err2('scene6',e)}
}
function sceneTick6(c){
 var s=c.scene,p=c.p,t=step5-s.at
 try{
 if(t>=12||p.inCombat()||p.isTeleporting()||distanceLoc(s.origin,p.getLocation())>0){stopScene6(c);return}
 if(!s.frame&&t>=3){s.frame=1;s.camera.rotateTo(0,0,120,70);msg6(p,s.caption)}
 }catch(e){stopScene6(c);err2('camera6',e)}
}
function tale6(x,id){return x.stories['t'+id]||{stage:0,n:0,choices:[]}}
function active6(x){
 var id=x.current,t=tales6[id-1],w=tale6(x,id)
 return t&&t[3][w.stage]?{t:t,w:w,id:id,row:t[3][w.stage]}:null
}
function advanceStory6(p,x,kind,e){
 var a=active6(x);if(!a)return
 var rule=a.row[2]||{},w=a.w
 if(!rule.count||w.n>=rule.count)return
 var foe=rule.boss?(w.choices[0]==='tunnels'?'giant mole':'king black dragon'):rule.kill
 if(kind==='NPCKillEvent'&&foe&&String(e.getNpc().getName()).toLowerCase()===foe||kind==='XPGainEvent'&&rule.skill!==undefined&&e.getSkillId()===rule.skill&&e.getAmount()>0){
 w.n++;keep6(p,x);msg6(p,a.t[0]+' '+w.n+'/'+rule.count)
 }
}
function hint6(a,say){
 var i=a.row[0],l=book6.live[i][0],rule=a.row[2]||{}
 say(a.t[0]+' '+(a.w.stage+1)+'/'+a.t[3].length+'. '+book6.names.npc[i]+' '+l+(rule.count?' ('+a.w.n+'/'+rule.count+')':''))
 say(a.row[1]);progress6(null,null,a,say);say('At the marked stop use ::story next'+(rule.choice?' iron or ::story next wood':rule.words?' followed by your answer.':'.'))
}
function consume6(p,pairs){
 var inv=p.getInventory(),done=[]
 if(!pairs.every(function(r){return inv.getAmount(r[0])>=r[1]}))return false
 for(var i=0;i<pairs.length;i++){
 var r=pairs[i];if(!use5(p,r[0],r[1])){done.forEach(function(q){add6(p,q[0],q[1])});return false}
 done.push(r)
 }
 return true
}
function story6(p,k,args,say,c){
 var mode=args[0]||'status',x=profile6(p),a=active6(x),id=+args[1],t=tales6[id-1],word=String(args[1]||'').toLowerCase()
 if(mode==='skip'){stopScene6(c);return}
 if(mode==='scenes'){c.simple=word==='off';if(c.simple)stopScene6(c);say('Cameras '+(c.simple?'off':'on'));return}
 if(mode==='list'||!a&&mode==='status'){
 tales6.forEach(function(z,i){var w=tale6(x,i+1);say((i+1)+' '+z[0]+' '+(w.done?'complete':w.stage+'/'+z[3].length)+(z[1].length?' needs '+z[1].join(','):''))})
 say('::story start NUMBER | next | list | skip | scenes off');return
 }
 if(mode==='start'){
 if(!t||!t[1].every(function(n){return tale6(x,n).done})){say('Check chapter numbers and requirements with ::story list.');return}
 var entry=tale6(x,id);if(entry.done){say('Already completed.');return}
 releaseEscort6(c);x.current=id;x.stories['t'+id]=entry;keep6(p,x);a=active6(x)
 }
 if(!a){say('Use ::story list');return}
 if(mode==='go'&&c.dev){say(jump6(p,JSON.parse(book6.live[a.row[0]][0]))?'Heading to this stop.':'Travel blocked.');return}
 if(mode==='escort'||mode==='forge')return extra6(p,c,x,a,mode,say)
 if(mode!=='next'){hint6(a,say);return}
 var loc=JSON.parse(book6.live[a.row[0]][0])
 if((!a.row[2]||!a.row[2].escort)&&!at6(p,loc,5)||p.inCombat()||p.isTeleporting()){say('Visit the marked stop first.');hint6(a,say);return}
 var rule=a.row[2]||{},w=a.w,needs=rule.bundle||[],answer=null
 if(!readyExtra6(p,c,rule,w,say))return
 if(rule.tool&&!p.getInventory().getAmount(rule.tool)){say('Bring '+book6.names.item[rule.tool]);return}
 if(rule.give)needs=[rule.give]
 if(rule.choice){var i=['iron','wood'].indexOf(word);if(i<0){say('Choose iron or wood.');return}needs=[rule.choice[i]];answer=word}
 if(rule.words){if(rule.words.indexOf(word)<0){say('Try again. '+a.row[1]);return}answer=word}
 if(rule.count&&w.n<rule.count){if(!rule.alternative){say('Objective incomplete. '+a.row[1]);return}needs=[rule.alternative]}
 if(!consume6(p,needs)){say('Still needed: '+needs.map(function(q){return q[1]+' '+book6.names.item[q[0]]}).join(', '));return}
 if(answer)w.choices.push(answer)
 w.stage++;w.n=0
 if(w.stage===a.t[3].length){
 w.done=true;x.current=0;x.renown+=a.t[2];keep6(p,x)
 say(a.row[1]);say(a.t[0]+' complete. +'+a.t[2]+' renown. Total '+x.renown+'.')
 startScene6(p,a.id===1?'A '+w.choices[0]+' bell sounds to the '+w.choices[1]+'.':'The guild records your service.')
 }else{keep6(p,x);hint6(active6(x),say)}
}
function routes6(p,k,args,say,c){
 var s=String(args[0]||''),r=book6.routes,names=Object.keys(r),t=r[s]
 if(names.indexOf(s)<0){say('::routes NAME from a stop | ::routes NAME info');say(names.join(', '));return}
 if(args[1]==='info'){say(s+' '+r[s][0].join(', '));return}
 var h=names.filter(function(n){return at6(p,r[n][0],9)})[0]
 if(!h||h===s){say('Stand within nine tiles of another stop. Use ::routes NAME info.');return}
 if(['seers','ardougne'].indexOf(s)>=0&&profile6(p).renown<5){say('Western passage requires 5 story renown.');return}
 say(jump6(p,t[0])?'Departing for '+s+'.':'Travel blocked.')
}
cmd6('story',story6);cmd6('routes',routes6)

