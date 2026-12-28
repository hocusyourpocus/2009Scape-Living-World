var J=Java.type,GW=J('core.game.world.GameWorld'),GE=J('core.game.ge.GrandExchange').Companion,DB=J('core.game.ge.GEDB'),O=J('core.game.ge.GrandExchangeOffer')
try{
 J('core.game.system.config.ServerConfigParser').INSTANCE.parse('worldprops/default.conf');GW.prompt(false)
 var AI=J('core.game.bots.AIPlayer'),L=J('core.game.world.map.Location'),PF=J('core.game.world.map.path.Pathfinder'),RM=J('core.game.world.map.RegionManager')
 load('../simtest.js')
 load('../../econ/'+java.lang.System.getProperty('farm23','probe')+'.js')
 print('END_OK');exit(0)
}catch(e){print('ERROR',String(e),e.stack);if(e.printStackTrace)e.printStackTrace();exit(1)}
