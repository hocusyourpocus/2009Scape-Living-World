var J=Java.type, GW=J("core.game.world.GameWorld"), L=J("core.game.world.map.Location"), RM=J("core.game.world.map.RegionManager")
try{
J('core.game.system.config.ServerConfigParser').INSTANCE.parse('worldprops/default.conf')
GW.prompt(false)
print('WORLD READY')
var loc=new L(2442,3090,0);print('clip',RM.isClipped(loc))
var AI=J("core.game.bots.AIPlayer"); var bob=new AI(loc);print('BOT',bob.getUsername(),bob.isActive(),bob.getLocation())
load('../v7/test.js')
exit(0)
}catch(e){print(e,e.stack);if(e.printStackTrace)e.printStackTrace();exit(1)}








