from pathlib import Path
p=Path('patch.py')
s=p.read_text().replace('PrinceAliRescue PiratesTreasure SirTiffy','PrinceAliRescue PiratesTreasurePlugin SirTiffy')
s=s.replace("   if base=='LunarListeners' and meth!='plankMake':continue",'''   # Constrain the changes further to methods that actually refer to GP,
   # explicitly identified material arrays or static coin prices.
   special={'BuildingUtils':('openBuildInterface','eligible15'),'BuildingUtils$1':('pulse',),
            'ConstructionInterface':('handle',),'PiratesTreasurePlugin':('handle',),
            'BarcrawlDialogue':('handle',),'PrinceAliRescue':('hasItem',)}
   if gp not in code and meth not in special.get(base,()):
    if not any(o==178 and 'COINS ' in show(u2(code,i+1)) for i,o in instructions(code)):continue''')
p.write_text(s)
p=Path('econ/services.js');s=p.read_text().replace('d.setPlayer(p);d.handle','d.setPlayer(p);d.setInterpreter(p.getDialogueInterpreter());d.handle').replace("trial('inventory full",'''trial("Pirate's Treasure casket opened once",function(){
 var T=J('content.region.asgarnia.portsarim.quest.piratestreasure.PiratesTreasurePlugin'),t=new T(),p=actor(10,3)
 add(p,7956,1);t.handle(p,new Coin(7956,1),'open');desc(p,460,3,'casket GP')
 ok(p.getInventory().contains(1635,1)&&p.getInventory().contains(1605,1),'gems')
 t.handle(p,new Coin(7956,1),'open');desc(p,460,3,'no replay')
})
trial('inventory full''');p.write_text(s)
