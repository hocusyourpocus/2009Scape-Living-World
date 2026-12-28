var J=Java.type, Z=J('core.game.world.map.zone.ZoneMonitor'),N=J('core.game.node.Node'),I=J('java.lang.Integer')
var f=Z.class.getDeclaredMethod('canTeleportByJewellery', I.TYPE, N.class)
f.setAccessible(true)
try{var r=f.invoke(new Z(null),I.valueOf(1),null);print('ALLOWED',r)}catch(e){print('CAUGHT',String(e),e.getCause())}
