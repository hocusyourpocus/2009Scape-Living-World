var I=J('core.game.interaction.InteractionListeners'),T=J('core.game.interaction.IntType').SCENERY
var f=I.class.getDeclaredField('listeners');f.setAccessible(true);var listeners=f.get(null)
J('core.game.world.map.Region').load(RM.forId(9520))
for(var x=2432;x<=2456;x++)for(var y=3074;y<=3106;y++){var o=RM.getObject(new L(x,y,0));if(o&&/Portal/i.test(o.getDefinition().getName()))print(o.getId(),x,y,o.getDefinition().getName(),Java.from(o.getDefinition().getOptions()).join('|'))}
;[[2385,3134],[2415,3073]].forEach(function(a){var o=RM.getObject(new L(a[0],a[1],0));print(o.getId(),Java.from(o.getDefinition().getOptions()).join('|'))})
var it=listeners.entrySet().iterator();while(it.hasNext()){var en=it.next();if(/4387|4388|4408|4465|4467/.test(en.getKey()))print(en.getKey(),en.getValue().getClass())}
print('action',Java.from(J('core.game.dialogue.DialogueAction').class.getDeclaredMethods()).join())
print('priv',bob.getRights(),GW.getSettings().getClass())
var book=J('core.game.node.entity.player.link.SpellBookManager$SpellBook')
print(Java.from(book.values()))
for(var i=0;i<100;i++){var sp=book.values()[0].getSpell(i);if(sp&&/blast|bolt|strike/i.test(sp.getClass().getName()))print(i,sp.getClass())}
