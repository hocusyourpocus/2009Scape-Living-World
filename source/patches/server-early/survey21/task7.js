var tt21=J('core.game.activity.ActivityManager').getActivity('fishing trawler')
if(!tt21)tt21=new (J('content.minigame.fishingtrawler.FishingTrawlerActivity'))()
var summary=[]
Java.from(tt21.getClass().getMethods()).forEach(function(m){
 if(/border|contains|area|spawn|within|intersect|inside/i.test(String(m.getName())))summary.push(String(m))
})
var reg21=J('core.game.world.map.zone.ZoneBorders')
Java.from(reg21.class.getMethods()).forEach(function(m){if(/contain|inside/i.test(String(m.getName())))summary.push(String(m))})
save('result7.json',summary)

