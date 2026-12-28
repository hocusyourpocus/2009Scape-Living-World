var agenda6=['Skilling cup','Supply run','Treasure trail','Hunting season','Clan challenge','Travelling market'],party6={},rally6=['castlewars','pest','pits','trawler','clanwars','duel']
var mobs6=['hill giant','black bear','moss giant','lesser demon','black demon','giant mole','king black dragon','kalphite queen','dagannoth rex','chaos elemental']
function season6(){
 var m=new java.util.Date().getMonth()
 return m===11?'Winter lights':m===9?'Harvest vigil':m>=2&&m<=4?'Spring fair':m>=5&&m<=7?'Summer games':'Wayfarers fair'
}
function economy6(){
 var a=S.frontier||(S.frontier={tour:0,trades:0,deals:0,rounds:0,prior:'No contests yet',clock:0})
 a.clock+=6;supply6(a)
 if(!a.event||a.clock>=a.event.end){
 if(a.event){
 var e=a.event,b=top6(e)[0]
 a.prior=agenda6[e.mode]+': '+(b?b.name+' won with '+b.score:'no finishers')
 if(b&&b.side>=0)S.lw5.clans[b.side].points+=12
 a.rounds++
 }
 var n=a.rounds
 a.event={mode:n%6,end:a.clock+600,score:{},item:[1511,440,453,379,1779,385][floor(n/6)%6],town:Object.keys(book6.routes)[(n*3+1)%11],meet:rally6[(n+1)%rally6.length],hops:[0,1,2].map(function(i){return Object.keys(book6.routes)[(n+i*2)%5]})}
 }
 var e=a.event
 if(e.mode===1&&S.settings.demand&&S.settings.industry&&a.clock%60===0&&stock(e.item)>spec[e.item][1]/3)consume(e.item,2)
 if(!S.settings.industry)return
 for(var i=0;i<S.town.length;i++){
 var w=S.town[i],seed=hash(w.name)
 if(!w.home6)w.home6={bank:0,trip:w.trips,count:0,team:seed%4,stock:0,chapter:0,goal:5+seed%12,rank:0}
 var h=w.home6
 if(w.trips<=h.trip)continue
 var diff=w.trips-h.trip;h.trip=w.trips;h.count+=diff
 var deposit=min(max(0,w.cash-25000),min(150,15*diff))
 h.bank+=deposit;w.cash-=deposit
 if(h.bank>0&&w.cash<8000){var withdraw=min(3000,h.bank);w.cash+=withdraw;h.bank-=withdraw}
 if(h.count>=h.goal){h.count-=h.goal;h.chapter++;h.goal=6+(seed+h.chapter)%15;h.rank+=2}
 if(h.stock<4&&h.trip%3===0&&w.trips>w.sales){h.stock++;w.sales++}
 var id=jobs[w.job][1]
 if(e.mode===0||e.mode===4||e.mode===1&&id===e.item)score6(e,'b'+i,w.name,h.team,diff)
 }
}
function score6(e,k,n,side,points){
 if(e.mode===4){if(side<0)return;k='c'+side;n=names5[side]}
 var row=e.score[k]||(e.score[k]={name:n,score:0,side:side})
 row.score+=points
}
function top6(e){return Object.keys(e.score).map(function(k){return e.score[k]}).sort(function(a,b){return b.score-a.score})}
function status6(a){
 var e=a.event
 return season6()+' / '+agenda6[e.mode]+' '+(e.end-a.clock)+'s. '+['Gain skill XP.','Gather '+itemName(e.item)+'.', 'Visit '+e.hops.join(' > ')+'.','Defeat monsters.','Join a league team and gain XP.', 'Market at '+e.town+'.'][e.mode]
}
function nearest6(p,town){
 return locals(p).filter(function(r){return r.d<=6&&(!town||r.index===-2&&r.w.home6)}).sort(function(a,b){return a.d-b.d})[0]
}
function bond6(x,r){
 var k='b_'+norm6(r.name)
 return x.friends[k]||(x.friends[k]={name:r.name,trust:0,met:0,trades:0})
}
function reply6(r,t,phrase,p){
 if(!p||!last||!last.frontier)return ''
 var x=profile6(p),f=bond6(x,r)
 if(/\b(remember|recognize|friends|friendship|met before|know me)\b/.test(t))return f.met?phrase('met6','Of course, |Good to see you, ')+p.getUsername()+'. We have met '+f.met+' times.':'I am '+r.name+'. Say hi with ::bond.'
 if(/\b(trade|barter|offer|selling anything)\b/.test(t)&&r.index===-2)return 'Try ::barter to check my '+itemName(jobs[r.w.job][1])+' stock.'
 if(/\b(events|contest|tournament|what is on)\b/.test(t))return agenda6[last.frontier.event.mode]+' is on. See ::events.'
 if(/\b(adventure|expedition|party|come with me)\b/.test(t))return 'Try ::party here for a patrol. Use ::living for the other jobs.'
 if(/\b(quest|quests|story|stories|advice)\b/.test(t))return phrase('story6','Hans has news by the castle.|Have you tried ::story list?|I heard the bell is broken.')
 return ''
}
function chatter6(p,r){
 var x=profile6(p),f=bond6(x,r),time=last.frontier.clock
 if(f.at===undefined||time-f.at>=60){f.at=time;f.met++;f.trust=min(100,f.trust+1);keep6(p,x)}
}
function person6(p,k,args,say,c){
 var x=profile6(p),a=last.frontier
 if(k==='bonds'){
 var arr=Object.keys(x.friends).map(function(key){return x.friends[key]}).sort(function(u,v){return v.trust-u.trust})
 say('Local contacts '+arr.length+'. Use ::bond near a player bot.')
 arr.slice(0,6).forEach(function(f){say(f.name+' trust '+f.trust+' / trades '+f.trades+' / '+(f.trust>=6?'friend':f.trust<0?'rival':'acquaintance'))});return
 }
 var r=nearest6(p,k==='barter'||k==='resident')
 if(!r){say(k==='bond'?'Move within six tiles of a bot.':'Find a town resident within six tiles. Try ::living nearby.');return}
 var w=r.w,f=bond6(x,r),h=w.home6
 if(k==='bond'){
 if(args[0]==='help'&&f.request){
 if(!use5(p,f.request)){say('Bring one '+itemName(f.request)+'.');return}
 f.trust=min(100,f.trust+4);f.request=0;f.helped=a.clock;say('Thanks for the help.');keep6(p,x);return
 }
 if(args[0]==='rival'){f.trust=-3;f.met++;f.at=a.clock;keep6(p,x);say('A friendly rivalry with '+f.name+' has begun.');return}
 if(!f.request&&(f.helped===undefined||a.clock-f.helped>=300))f.request=[1511,440,1779,315][hash(r.name)%4]
 if(f.at===undefined||a.clock-f.at>=60){f.trust=min(100,f.trust+1);f.met++;f.at=a.clock}
 keep6(p,x)
 say(f.name+' / '+(f.met>1?'Welcome back!':'Hello!')+' Trust '+f.trust+' / visits '+f.met)
 if(f.request)say('Could you bring one '+itemName(f.request)+'? ::bond help gives it to the nearest bot.')
 return
 }
 var id=jobs[w.job][1],cost=max(1,Math.ceil(price(id).p*(f.trust>=6?1:1.1))),offer=max(1,floor(price(id).p*0.8))
 if(k==='resident'){
 say(r.name+' / '+jobs[w.job][0]+' level '+level(w,w.job)+' / '+names5[h.team])
 say('Cash '+w.cash+' bank '+h.bank+' / gear tier '+w.gear+' / personal errands '+h.chapter+' / next '+h.count+'/'+h.goal)
 return
 }
 if(!args.length){
 c.offer={w:w,until:step5+40,id:id,cost:cost,offer:offer}
 say(r.name+' offers '+itemName(id)+' x'+h.stock+'. Buy one for '+cost+' gp or sell one for '+offer+' gp.')
 say('::barter buy or ::barter sell within 24 seconds.');return
 }
 var q=c.offer
 if(!q||q.w!==w||q.until<step5||q.id!==id||!idle6(p)){say('Ask for a fresh ::barter quote while idle.');return}
 c.offer=null
 if(args[0]==='buy'){
 if(h.stock<1||p.getInventory().freeSlots()<1||!use5(p,995,q.cost)){say('Check stock, inventory space and coins.');return}
 if(!add6(p,id,1)){add6(p,995,q.cost);return}
 w.cash+=q.cost;h.stock--
 }else if(args[0]==='sell'){
 if(h.stock>=5||w.cash<q.offer||p.getInventory().getAmount(995)>2100000000||p.getInventory().freeSlots()<1||!use5(p,id)){say('Check inventory, room and resident funds.');return}
 if(!add6(p,995,q.offer)){add6(p,id,1);return}
 w.cash-=q.offer;h.stock++
 }else return
 f.trades++;a.trades++;keep6(p,x);requests.worldTarget=last.settings.worldTarget;say('Traded one '+itemName(id)+' with '+r.name+'.')
}
function activity6(p,kind,e){
 if(!last||!last.frontier)return
 var c=ctx6(p),a=last.frontier,ev=a.event,x=profile6(p)
 if(kind==='SelfDeathEvent'){releaseEscort6(c);disband6(c);return}
 if(kind!=='XPGainEvent'&&kind!=='NPCKillEvent'&&kind!=='ResourceProducedEvent')return
 advanceStory6(p,x,kind,e)
 var gain=0
 if(kind==='XPGainEvent'&&e.getAmount()>0){
 var i=e.getSkillId(),lv=p.getSkills().getStaticLevel(i)
 if(i>=0&&i<24&&!x.quiet){var old=c.levels&&c.levels[i];if(!c.levels)c.levels={};c.levels[i]=lv
 if(old&&lv>old){var r=nearest6(p,false);if(r)sendLine(r,'Grats on '+lv+' '+skills[i]+', '+p.getUsername()+'!')}}
 if((ev.mode===0||ev.mode===4)&&c.lastXp!==step5){gain=1;c.lastXp=step5}
 }
 if(kind==='NPCKillEvent'&&ev.mode===3)gain=1
 if(kind==='ResourceProducedEvent'&&ev.mode===1&&e.getItemId()===ev.item)gain=1
 if(gain)score6(ev,'u'+nick(p),String(p.getUsername()),member5(p).team,gain)
}
function socialTick6(c){
 var p=c.p,a=last.frontier
 if(!a)return
 var x=profile6(p),ev=a.event
 
 if(ev.mode===2){
 if(x.round!==a.rounds){x.round=a.rounds;x.hop=0;keep6(p,x)}
 if(x.hop<3&&at6(p,book6.routes[ev.hops[x.hop]][0],9)){
 x.hop++;keep6(p,x);score6(ev,'u'+nick(p),String(p.getUsername()),member5(p).team,1);msg6(p,'Trail stop '+x.hop+'/3'+(x.hop===3?' complete!':''))
 if(x.hop===3){x.renown++;keep6(p,x)}
 }
 }
 if(!x.quiet&&last.settings.chat===2&&c.announced!==a.rounds&&step5>120&&idle6(p)){
 c.announced=a.rounds;msg6(p,status6(a));msg6(p,'Meet at '+ports5[ev.meet][0]+'. ::rally to travel.')
 }
 if(!x.quiet&&last.settings.chat===2&&step5>240&&(!c.tradeAt||step5>=c.tradeAt)&&idle6(p)){
 c.tradeAt=step5+300;var r=nearest6(p,true)
 if(r&&r.w.home6.stock)sendLine(r,'Selling '+itemName(jobs[r.w.job][1])+'. Try ::barter nearby.')
 }
}
function living6(p,k,args,say,c){
 var x=profile6(p),a=last.frontier,e=a.event
 if(k==='rally'){say(direct5(p,e.meet)?'Travelling to '+ports5[e.meet][0]+' lobby.':'Travel blocked.');return}
 if(k==='events'){
 say(status6(a));say('Last: '+a.prior);say('Next meetup: '+ports5[e.meet][0]+' via ::rally')
 top6(e).slice(0,5).forEach(function(row,i){say((i+1)+'. '+row.name+' '+row.score)});return
 }
 if(args[0]==='quiet'||args[0]==='on'){x.quiet=args[0]==='quiet';keep6(p,x);say('Local announcements '+(x.quiet?'off':'on'));return}
 if(args[0]==='nearby'){
 var r=nearest6(p,true);if(r)say('Closest '+r.name+' at '+r.b.getLocation())
 else{var list=residents.filter(function(v){return v&&activeWorker(v)}).sort(function(v,w){return distance(p,v.b)-distance(p,w.b)})
 if(list.length)say('Nearest resident '+list[0].w.name+' '+list[0].b.getLocation());else say('Residents are arriving.')}
 return
 }
 say('::festival | ::wagon | ::warjoin | ::warleave');say('::living nearby | ::resident | ::barter | ::bond | ::bonds | ::party')
 say('::events | ::rally | ::story | ::routes | ::devhelp | ::living quiet/on')
 say('Renown '+x.renown+'. Economy deals '+a.trades+'. '+status6(a))
}
cmd6('bond bonds resident barter',person6);cmd6('living events rally',living6)



