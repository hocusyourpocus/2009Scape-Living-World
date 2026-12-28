var cls=java.lang.ClassLoader.getSystemClassLoader()
;['core.net.packet.PacketProcessor','content.global.dialogue.BankHelpDialogue','content.global.handlers.iface.tabs.EquipmentTabInterface$defineInterfaceListeners$2','content.global.handlers.npc.BankerNPC$BankerDialogueLabellerFile'].forEach(function(s){
 var c=java.lang.Class.forName(s,false,cls)
 print(s,c.getDeclaredMethods().length,String(c.getProtectionDomain().getCodeSource().getLocation()))
})
print('VERIFY_OK')
