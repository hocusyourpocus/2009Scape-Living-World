const path=require('path'),dir=path.join(process.env.USERPROFILE,'2009scape/singleplayer/game/data/configs/'),list=require(dir+'npc_configs.json'),ns=require(dir+'npc_spawns.json');
for(let n of ns){let d=list.find(k=>k.id==n.npc_id);if(d&&(/bank|money safe/i.test(d.examine)||(Number(n.npc_id)>5474&&Number(n.npc_id)<5496)))console.log(n.npc_id,d.name,d.examine,n.loc_data.slice(0,25))}
