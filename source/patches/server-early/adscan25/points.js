const points=`2098 3919 0 Lunar Isle
2336 3807 0 Neitiznot
2353 3164 0 Lletya
2385 4458 0 Zanaris
2442 3487 1 Grand Tree west
2449 3482 1 Grand Tree south
2445 3425 1 Tree Gnome Stronghold
2556 2838 0 Oo'glog
2586 3420 0 Fishing Guild
2612 3092 0 Yanille
2617 3333 0 Ardougne north
2654 3283 0 Ardougne south
2667 2653 0 Void Knights Outpost
2701 5349 0 Dorgesh-Kaan
2725 3492 0 Seers' Village
2766 5140 0 Sophanem A
2799 5169 0 Sophanem B
2809 3439 0 Catherby
2837 10208 0 Keldagrim
2842 3543 0 Misc
2947 3370 0 Falador west
3012 3356 0 Falador east
3093 3244 0 Draynor
3093 3493 0 Edgeville
3147 3450 0 Cooks Guild
3185 3439 0 Varrock west
3208 3220 2 Lumbridge
3254 3421 0 Varrock east
3270 3167 0 Al Kharid
3428 2892 0 Nardah
3496 3211 0 Burgh de Rott
3511 3480 0 Canifis
3679 2982 0 Mos Le'Harmless
3689 3467 0 Port Phasmatys
2852 2955 0 Shilo Village
2618 3896 0 Etceteria
2539 4716 0 Mage Bank
2844 5214 0 Misc2
2416 3801 0 Jatizso
3165 3490 0 Grand Exchange
3209 9620 0 Lumbridge cellar
2515 3514 0 Barbarian Outpost
2446 5179 0 TzHaar South
2418 5203 0 TzHaar West
4644 5149 0 TzHaar Alt
`.trim().split('\n').map((q,id)=>{let [x,y,z,...n]=q.split(' ');return {x:+x,y:+y,z:+z,n:n.join(' '),id}})
require('fs').writeFileSync('points.json',JSON.stringify(points))
const path=require('path'),dir=path.join(process.env.USERPROFILE,'2009scape/singleplayer/game/data/configs/'),list=require(dir+'npc_configs.json'),ns=require(dir+'npc_spawns.json'),defs=Object.fromEntries(list.map(r=>[r.id,r]));
for(let a of points){
 let c=[]
 for(let n of ns){for(let m of n.loc_data.matchAll(/{(\d+),(\d+),(\d+),(\d+),(\d+)}/g)){let [,x,y,z]=m;if(+z==a.z&&Math.max(Math.abs(+x-a.x),Math.abs(+y-a.y))<=9)c.push([defs[n.npc_id]?.name,n.npc_id,x,y].join('/'))}}
 if([1,15,16,19,30,35,36,37,38,39,40].includes(a.id))console.log(a.id,a.n,c.join(';'))
}

