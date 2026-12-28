// PvE helpers never acquire a player or initiate a fight for the player.
var wilderness6=J('core.game.world.map.zone.impl.WildernessZone')
function allowed6(p){
 var l=p.getLocation(),x=l.getX(),y=l.getY()
 return p.isActive()&&(x>=2500&&x<=3520&&(y>=3100&&y<3600||y>=9400&&y<10050)||[[1759,5182],[2273,4698],[2923,4443],[2870,5359]].some(function(t){return max(Math.abs(x-t[0]),Math.abs(y-t[1]))<=40}))&&!wilderness6.isInZone(p)&&!p.getAttribute('fight_caves')&&!p.getExtension(PC.class)&&!p.getExtension(Duel.class)
}
function disband6(c){
 if(!c.party)return
 var squad=c.party;c.party=null
 squad.units.forEach(function(v){if(activeWorker(v)){v.b.getProperties().getCombatPulse().stop();AI.deregister(v.b.getUid())}})
}
function patrol6(c){
 var p=c.p,s=c.party
 if(!s)return
 if(!allowed6(p)||step5>=s.end||distanceLoc(p.getLocation(),s.home)>45){disband6(c);msg6(p,'Patrol ended.');return}
 var cp=p.getProperties().getCombatPulse(),n=cp.isAttacking()?cp.getVictim():null
 if(!n&&s.focus&&step5<s.until)n=s.focus
 if(!(n instanceof J('core.game.node.entity.npc.NPC'))||!alive2(n)||mobs6.indexOf(String(n.getName()).toLowerCase())<0||distance(p,n)>12)n=null
 s.units.forEach(function(v){
 if(!activeWorker(v)||!alive2(v.b))return
 if(n){attack5(v,n);return}
 var pulse=v.b.getProperties().getCombatPulse()
 if(pulse.isAttacking())pulse.stop()
 if(distance(p,v.b)>4)move5(v,p.getLocation().transform(v.i===0?1:-1,1,0),2)
 })
}
function group6(p,k,args,say,c){
 if(args[0]==='leave'){disband6(c);say('Patrol dismissed.');return}
 if(args[0]==='targets'){say(mobs6.join(', '));return}
 if(c.party&&args[0]==='focus'){
 var target=spotNPC5(p).filter(function(z){return alive2(z)&&z.getId()===Number(args[1])&&distance(p,z)<=9&&mobs6.indexOf(String(z.getName()).toLowerCase())>=0}).sort(function(a,b){return distance(p,a)-distance(p,b)})[0]
 if(!target){say('No eligible target in nine tiles.');return}
 c.party.focus=target;c.party.until=step5+120;say('Patrol target: '+target.getName());return
 }
 if(c.party){say('Patrol active. Stay within 45 tiles of '+c.party.home+'. ::party leave');return}
 if(!idle6(p)||!allowed6(p)){say('Start while idle in a supported mainland or dungeon area outside the Wilderness.');return}
 var home=p.getLocation(),team=c.party={home:home,end:step5+1000,units:[]}
 try{
 for(var i=0;i<2;i++){
 var l=find5(home.transform(i===0?1:-1,0,0),2)
 if(!l)throw Error('No room')
 var b=new AI(l),v={i:i,b:b,kind:'patrol',type:i,w:{seed:hash(nick(b))},stuck:0}
 team.units.push(v);dress(v);supply(v,385,8);b.getAppearance().sync()
 }
 say(team.units.map(function(v){return v.b.getUsername()}).join(' and ')+' joined for 10 minutes. Attack an eligible NPC. ::party targets')
 }catch(e){disband6(c);throw e}
}
cmd6('party',group6)


