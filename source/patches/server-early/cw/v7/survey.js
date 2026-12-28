var I=J('core.game.interaction.InteractionListeners'),T=J('core.game.interaction.IntType'),Item=J('core.game.node.item.Item')
J('core.game.world.map.Region').load(RM.forId(9520))
var cw=J('rs09.game.content.activity.castlewars.CastleWars').INSTANCE, walls=cw.getCwCastleBattlementsMap()
print('walls',walls)
for(var x=2432;x<=2462;x++)for(var y=3074;y<=3110;y++){var o=RM.getObject(new L(x,y,0));if(o&&/board|score|portal/i.test(o.getDefinition().getName()))print(o.getId(),x,y,o.getDefinition().getName(),Java.from(o.getDefinition().getOptions()).join('|'))}
for(var i=4395;i<=4410;i++){var d=J('core.cache.def.impl.SceneryDefinition').forId(i);print(i,d.getName(),Java.from(d.getOptions()).join('|'))}
print(Java.from(new Item(4053).getDefinition().getInventoryOptions()))
var book=J('core.game.node.entity.player.link.SpellBookManager$SpellBook')
for(var i=0;i<100;i++){var sp=book.ANCIENT.getSpell(i);if(sp)print(i,sp.getClass())}
