// Location-bound help for NPCs without registered dialogue on this build.
// Preserve handlers outside the site, especially other uses of common gnomes.
function helpersGuide10(){
 var generic=IL6.get('talk-to',2),di=J('core.game.dialogue.DialogueInterpreter')
 function offer(id,within,fn){
 if(di.contains(id)||IL6.get(id,2,'talk-to')||handlers6.containsKey('2:'+id+':talk-to'))return
 listen9(id,2,'talk-to',function(p,npc){
 if(!within(npc)){if(generic)generic.invoke(p,npc);return}
 if(distance(p,npc)>4)return
 fn(p,npc)
 })
 }
 function around(x,y,r){return function(n){var l=n.getLocation();return Math.abs(l.getX()-x)<=r&&Math.abs(l.getY()-y)<=r}}
 ;[66,67,68,600,851,4573,4575,4587,4588].forEach(function(id){
 offer(id,around(2446,3505,12),function(p,npc){
 var options=['Find work','Buy supplies','Learn to cook'],trade=IL6.get(id,2,'trade')||IL6.get('trade',2)
 if((id===600||id===851)&&trade)options.push('Trade')
 menu9(p,String(npc.getName()),options,function(i){
 if(distance(p,npc)>4)return
 if(i===3){trade.invoke(p,npc);return}
 msg6(p,['Talk to Gianne jnr. by the food counter at 2448,3510 on the first floor.','Hudo trades ingredients at 2449,3511. The waiter stands at 2449,3503 on the same floor.','Look for Aluft Gianne snr. near 2439,3502 on the first floor.'][i])
 })
 })
 })
 ;[5031,5032,5033].forEach(function(id){offer(id,around(2520,3555,65),function(p){infoBA10(p)})})
 ;[8230,8232,8239].forEach(function(id){offer(id,around(3133,3635,25),function(p){guide10(p,'Clay',id)})})
 offer(3805,around(2443,3093,12),function(p){
 menu9(p,'Castle Wars lobby',['Choose a team','Check the score','What should I bank?'],function(i){
 msg6(p,['Use the blue or red portal to pick a side. The green portal chooses for you.','View the scoreboard at 2439,3086 for the active match and time left.','Leave your cape, helmet and any Castle Wars flags in the bank. The bank chest is at 2445,3083.'][i])
 })
 })
 offer(4358,around(3751,2977,20),function(p){
 msg6(p,'For Trouble Brewing practice, visit the brewing camp near 3813,3022. Use ::brewpractice to check your supplies.')
 })
 offer(4298,around(2864,3541,12),function(p){
 menu9(p,'Warriors Guild',['Check my tokens','Find the cyclopes','Find the animation room'],function(i){
 msg6(p,[p.getInventory().getAmount(8851)+' guild tokens in your pack.','Take your guild tokens upstairs and speak to Kamfreena at 2845,3539.','Find Shanomi on the ground floor at 2854,3542. Bring a matching helm, platebody and platelegs.'][i])
 })
 })
}
try{helpersGuide10()}catch(e){err2('guides10',e)}
