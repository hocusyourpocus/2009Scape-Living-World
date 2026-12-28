// Two advanced chapters. Story components are per-character flags, never tradeable.
tales6.push(['A Survey in Brass',[4],6,[
 [519,'Bob: Doric needs a field compass. Check both roadside boards and bring him your bearings.'],
 [284,'Read the signposts at 2920,3424 and 2661,3314. Return to Doric with both rubbings.',{signs:[15522,31300]}],
 [284,'Doric: Bring a hammer, an iron bar and one coal. Use ::story forge at my anvil.',{forge:1}],
 [519,'Bob: A compass needs a case. Bring one leather.',{give:[1741,1]}],
 [0,'Hans: Meet the surveyor outside the castle. Use ::story escort here, then walk to the store at 3217,3241.',{escort:1}],
 [520,'Surveyor: These bearings are true. The guild will use your compass.']
]],['A Watch Beneath the City',[6,7],10,[
 [0,'Hans: Your survey found a breach. Ask Betty about a lamp that will hold underground.'],
 [583,'Betty: The light will last only with five fire runes and a tinderbox.',{tool:590,give:[554,5]}],
 [558,'Gerrant: Pick a patrol route. Tunnels lead to the mole, caverns to the dragon.',{words:['tunnels','caverns']}],
 [580,'Flynn: Finish the selected boss with a matching kill credit. Return here afterwards.',{boss:1,count:1}],
 [584,'Herquin: What number did you use for the cipher in the rain ledger?',{words:['321']}],
 [0,'Hans: The last patrol has returned. Your brass compass will hang in the guildhall.']
]])
function progress6(p,x,a,say){
 var r=a.row[2]||{},w=a.w
 if(r.signs)say('Rubbings: '+(w.read||[]).length+'/2. Choose Read at the two signposts.')
 if(r.boss)say('Defeat '+(w.choices[0]==='tunnels'?'Giant Mole':'King Black Dragon')+'. You need the kill credit.')
}
function read6(p,id){
 var x=profile6(p),a=active6(x)
 if(!a||!a.row[2]||!a.row[2].signs||a.row[2].signs.indexOf(id)<0)return
 var w=a.w;w.read=w.read||[]
 if(w.read.indexOf(id)<0){w.read.push(id);keep6(p,x);msg6(p,'You take a rubbing. '+w.read.length+'/2')}
}
function releaseEscort6(c){
 var v=c.escort;c.escort=null
 if(v&&activeWorker(v))AI.deregister(v.b.getUid())
}
function follow6(c){
 var v=c.escort,p=c.p
 if(!v)return
 if(!activeWorker(v)||!alive2(v.b)||!alive2(p)||p.inCombat()||step5>=v.until||distance(p,v.b)>16||!at6(p,[3220,3230,0],35)){
 releaseEscort6(c);msg6(p,'Escort interrupted. Restart with ::story escort at Hans.');return
 }
 if(distance(p,v.b)>2)move5(v,p.getLocation().transform(1,0,0),2)
}
function extra6(p,c,x,a,mode,say){
 var rule=a.row[2]||{},w=a.w
 if(mode==='forge'){
 if(!rule.forge||!at6(p,[2953,3450,0],5)){say('Visit Doric at the compass stage.');return}
 if(w.compass){say('Compass ready. Use ::story next.');return}
 if(!p.getInventory().getAmount(2347)||!consume6(p,[[2351,1],[453,1]])){say('Bring a hammer, an iron bar and coal.');return}
 w.compass=true;keep6(p,x);p.animate(new Anim(898));say('You fit the needle. Your compass is recorded in the journal. Use ::story next.');return
 }
 if(mode==='escort'){
 if(!rule.escort||!at6(p,[3221,3218,0],5)||!idle6(p)){say('Start the survey escort by Hans when idle.');return}
 releaseEscort6(c)
 var b=new AI(spot(book6.points['3221,3218'][0]))
 c.escort={b:b,until:step5+420,stuck:0}
 nameField.set(b,new java.lang.String('Survey aide'));equip2(b,4,1131);equip2(b,1,1007);b.getAppearance().sync()
 say('Walk to 3217,3241. Use ::story next when the aide arrives.');return
 }
}
function readyExtra6(p,c,rule,w,say){
 if(rule.signs&&(!w.read||w.read.length<2)){say('Find both signposts first.');return false}
 if(rule.forge&&!w.compass){say('Use ::story forge first.');return false}
 if(rule.escort){
 var stop=[3217,3241,0]
 if(!c.escort||!activeWorker(c.escort)||!at6(p,stop,4)||!at6(c.escort.b,stop,6)){say('Walk with the survey aide to 3217,3241 then use ::story next.');return false}
 releaseEscort6(c)
 }
 return true
}

