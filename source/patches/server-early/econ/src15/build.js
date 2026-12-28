const fs=require('fs'),read=f=>fs.readFileSync(f+'.js','utf8')
let s=read('base')
function patch(k,v){if(!s.includes(k))throw Error(k);s=s.replace(k,()=>v)}
patch('if((msg=benchTalk(r,t,phrase)))','if((msg=benchTalk(r,t,phrase,p)))')
patch('w.met=(w.met||0)+1','w.met=(w.met||0)+1;chatter6(z.p,z.r)')
patch('function benchTalk(r,t,phrase){','function benchTalk(r,t,phrase){var social=reply6(r,t,phrase,arguments[3]);if(social)return social')
patch('if(step5%20===0)try{leagueTick5()', "try{farmPulse10()}catch(e){err2('farm10',e)};try{pulse7();run9()}catch(e){err2('wild7',e)};if(step5%5===0)try{tick6()}catch(e){err2('world6',e)};if(step5%20===0)try{leagueTick5()")
patch('settleTown();dockOrders();foundry5()','settleTown();dockOrders();foundry5();economy6()')
patch('if(m.closed){if(step5>=m.ends)warClean5(m);return}', 'guestTick6(m);if(m.closed){if(step5>=m.ends){detach6(m);warClean5(m)}return}')
patch("if(mode==='join'){","if(battle5&&battle5.guest&&battle5.guest.p===p&&(mode==='join'||mode==='leave')){say('Finish the match first.');return}\n if(mode==='join'){")
patch('if(pvp5(x,y))return 2','if(safePair9(x,y))return 1;if(pvp5(x,y)||pitFight8(x,y))return 2')
s=s.replace(/\}\)\(\)\s*$/,()=> '\n'+['data','engine','quests','world','party','competition','expansion','signs','wild','trips','games','risk','matches','charge','clay','prizes','ui11Closing','targets','farmMap10','farm','brewing10','extraMenus10','arenaMenus10','mtaMenus10','baMenus10','moreMenus10','clayExtra10','guides10','services10','barriers10','baTools10','emerald11','orbPractice10','mini12Extras','mini12Plunder','door12Pairs','vertical12','travel12','log12','quest12native','grail12','tower12','eagle12','hand12','bio12','history12','miniNav13','miniMatch13','worldNav13','farmGuide13','duel13','clan13','arrav13','questInfo13','questUI13','world15Patch','map15Patch','build15Patch','furn15Patch','shop15Patch','servant15Patch','view15Patch','lever15Patch','dungeon15Patch','games15Patch','decor15Patch','cave15Patch','ring15Patch'].map(read).join('\n')+'\n})()\n')
patch('v.cave.configure();v.cave.start(b,false,empty)','v.cave.configure();watchCave15(v,v.cave);v.cave.start(b,false,empty)')
fs.writeFileSync('market.js',s)
require('./compiler')
console.log('bytes',s.length)



require('./crater')




require('./bounty')



require('./castlebuild')






require('./questBridge13')

require('./rooms15Native')

require('./build15Native')

require('./shop15Native')

require('./servant15Native')

require('./furn15Bone')

require('./house15Native')
