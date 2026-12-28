var fist9=tile9(1661,5695),stones9=[[1626,5697],[1661,5660],[1694,5676],[1700,5695],[1638,5721],[1661,5731],[1687,5715],[1634,5673]],houses9=[[1656,5683],[1676,5688],[1651,5703],[1667,5704]]
function round9(g){
 g.runner=g.list[g.round];g.hunter=g.list[1-g.round];g.start=step5+9;g.stop=g.start+1000
 g.list.forEach(function(u){
 u.hp=max(10,u.b.getSkills().getStaticLevel(3));u.full=u.hp;u.orb=true;u.band=5;u.runes=300;u.elements=1000;u.ready=0;u.hidden=0;u.cool=0;u.stone=false;u.style=u.v?['melee','range','magic'][u.v.type]:'melee';u.food=0
 var run=u===g.runner
 if(u.v){if(run)equip2(u.b,3,12845);else equip2(u.b,3,[1333,861,1387][u.v.type]);u.b.getEquipment().refresh();u.b.getAppearance().sync()}
 put9(u,run?tile9(1661,5661):tile9(1661,5730))
 tell9(u,'Round '+(g.round+1)+(run?' - Hunted. Take the stone beside you, then head for 1661,5695.':' - Hunter. Chase '+nick(g.runner.b)+'. Attacks fire automatically in range.'))
 tell9(u,'Right-click your opponent for Supplies, combat styles and match options. Use a barrier to hide.')
 })
}
function span9(u){return distanceLoc(u.b.getLocation(),fist9)}
function fogCmd9(u,op,a){
 var g=u.g,r=g.runner===u
 function near(list){return list.some(function(l){return at6(u.b,[l[0],l[1],0],3)})}
 if(op==='stone'&&!r){tell9(u,'Only the hunted player can take a stone.');return}
 if(op==='stone'&&r){
 if(u.stone){tell9(u,'You are already carrying the stone.');return}
 if(!near(stones9)){tell9(u,'Use a stone dispenser at the arena edge.');return}
 u.stone=true;u.b.animate(new Anim(827));tell9(u,'You hold the stone. Choose Supplies and then Teleport to centre to use your orb.');return
 }
 if(op==='heal'&&!u.band){tell9(u,'No bandages remain.');return}
 if(op==='heal'&&u.hp>=u.full){tell9(u,'You are already at full health.');return}
 if(op==='orb'&&!u.orb){tell9(u,'You have already used your orb this round.');return}
 if(op==='heal'&&u.band&&u.hp<u.full&&step5>=u.food){u.band--;u.hp=min(u.full,u.hp+15);u.food=step5+4;u.b.animate(new Anim(829));return}
 if(op==='orb'&&u.orb){u.orb=false;u.hidden=0;put9(u,fist9);return}
 if(op==='hide'&&r&&near(houses9)&&!(u.cool>step5)){u.hidden=step5+15;u.cool=step5+45;tell9(u,'Sheltered for 9 seconds. No charges while sheltered.');return}
 if(op==='portal'&&r&&u.hidden>step5){var h=choose(houses9.filter(function(a){return !at6(u.b,[a[0],a[1],0],3)}));put9(u,find5(tile9(h[0],h[1]),3)||fist9);u.hp=max(1,u.hp-5);u.hidden=0;return}
 if(!r&&/^(melee|range|magic)$/.test(op)){u.style=op;tell9(u,'Hunter style '+op);return}
 tell9(u,'Charges '+g.list[0].score+' / '+g.list[1].score+' | carrier HP '+g.runner.hp+' | bandages '+u.band+' | orb '+(u.orb?'ready':'used')+' | '+Math.ceil((g.stop-step5)*0.6)+'s')
}
function fogTick9(g){
 var t=step5-g.start,r=g.runner,h=g.hunter,d=distance(r.b,h.b),rad=span9(r)
 if(r.v){
 if(!r.stone)fogCmd9(r,'stone')
 if(r.stone&&r.orb&&t>=5)fogCmd9(r,'orb')
 if(r.hp<=r.full-15&&r.hp<=r.full*0.62)fogCmd9(r,'heal')
 if(t%10===0&&r.stone&&r.hidden<=step5){
 if(r.hp<25&&r.band===0&&d<4&&!(r.cool>step5)){walk9(r,tile9(1657,5683));fogCmd9(r,'hide')}
 else if(rad>5)walk9(r,fist9)
 else if(d<3)walk9(r,fist9.transform(floor(Math.random()*9)-4,floor(Math.random()*9)-4,0))
 }}
 if(h.v&&t>=10&&t%4===2){
 if(h.orb&&span9(r)<15)fogCmd9(h,'orb')
 else if(d>(h.style==='melee'?1:6)&&r.hidden<=step5){var pos=r.b.getLocation(),l=h.b.getLocation(),f=min(1,14/max(1,d));walk9(h,find5(l.transform(Math.round((pos.getX()-l.getX())*f),Math.round((pos.getY()-l.getY())*f),0),2)||fist9)}
 }
 if(t%5===0&&r.stone&&r.hidden<=step5)r.score=min(5000,r.score+(rad<=1?28:rad<=5?21:rad<=10?15:rad<=16?10:rad<=24?6:3))
 if(t>=12&&step5>=h.ready&&r.hidden<=step5&&d<=(h.style==='melee'?1:9)){
 var magic=h.style==='magic',skill=magic?6:h.style==='range'?4:2,lv=h.b.getSkills().getLevel(skill)
 if(magic&&(!h.runes||h.elements<4)){h.style='melee';return}
 if(magic){h.runes--;h.elements-=4}
 h.b.animate(new Anim(magic?711:skill===4?426:422))
 h.ready=step5+(magic?5:4)
 var defence=r.b.getSkills().getLevel(1)*min(1,0.15+rad/35)
 if(Math.random()<(lv+35)/(lv+45+defence))r.hp=max(0,r.hp-1-floor(Math.random()*(4+lv/6)))
 }
 if(t%25===0&&g.guest)fogCmd9(g.list[0],'status')
 if(r.hp<=0||r.score>=5000||step5>=g.stop||g.round===1&&r.score>h.score){
 if(g.round===0){say8(g,'Round complete. '+r.score+' charges. Switching roles.');g.round=1;round9(g)}
 else close9(g,null)
 }
}
listen9(30143,1,'take-stone',function(p){var u=rosters9.get(p);if(u&&u.g.key==='Fog')fogCmd9(u,'stone')})



// Both forfeit tunnels normally fall through to the global Abyss exit.
;[30144,30145].forEach(function(id){listen9(id,1,'exit-through',function(p,o){
 if(!at6(p,[1661,5695,0],43)||distanceLoc(p.getLocation(),o.getLocation())>4)return
 var u=rosters9.get(p)
 if(u&&u.g.key==='Fog'){close9(u.g,'Forfeited.');return}
 if(!u&&idle6(p))p.getProperties().setTeleportLocation(tile9(1717,5598))
})})
function fogShelter10(p,o,portal){
 var u=rosters9.get(p)
 if(!u||u.g.key!=='Fog'||u!==u.g.runner){msg6(p,'Only the hunted player can use the shelter.');return}
 var l=o.getLocation(),h=houses9.filter(function(z){return distanceLoc(l,tile9(z[0],z[1]))<=2})[0]
 if(!h||distanceLoc(p.getLocation(),l)>3)return
 var center=tile9(h[0],h[1])
 if(portal){
 if(u.hidden<=step5){tell9(u,'Pass through the energy barrier first.');return}
 var candidates=houses9.filter(function(z){return z!==h})
 var dest=choose(candidates)
 put9(u,find5(tile9(dest[0]+3,dest[1]),2)||fist9)
 u.hp=max(1,u.hp-5);u.hidden=0;tell9(u,'The portal drains 5 health.');return
 }
 var dx=(l.getX()-center.getX())/2,dy=(l.getY()-center.getY())/2
 var inside=distanceLoc(p.getLocation(),center)<=1
 if(!inside&&u.cool>step5){tell9(u,'The shelter is cooling down.');return}
 var to=l.transform((inside?1:-1)*dx,(inside?1:-1)*dy,0)
 if(inside){u.hidden=0;tell9(u,'You leave the shelter.')}
 else{u.hidden=step5+15;u.cool=step5+45;tell9(u,'Sheltered for 9 seconds. Use the portal to move to another shelter.')}
 put9(u,to)
}
listen9(30141,1,'pass',function(p,o){fogShelter10(p,o,false)})
listen9(30146,1,'use',function(p,o){fogShelter10(p,o,true)})
;[[12853,'heal'],[12855,'teleport']].forEach(function(r){listen9(r[0],0,r[1],function(p){
 var u=rosters9.get(p)
 if(!u||u.g.key!=='Fog'){msg6(p,'These supplies work only during Fist of Guthix.');return}
 fogCmd9(u,r[0]===12853?'heal':'orb')
})})
