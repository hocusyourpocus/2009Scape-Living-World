package lw4.server;
import static lw4.server.OfflineChecks.*;
import static lw4.server.NativeCases.*;
import core.cache.def.impl.*;
import core.game.container.Container;
import core.game.dialogue.DialoguePlugin;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.node.item.GroundItemManager;
import core.game.node.scenery.Scenery;
import core.game.system.MoneyPouch;
import content.global.skill.summoning.familiar.*;
import content.global.skill.construction.*;
import java.util.*;

@SuppressWarnings({"unchecked","deprecation"})
public final class ProtectionChecks {
    static void combatFlags()throws Exception{
        Sample victim=owner("Target"),attacker=owner("Attacker"),legacy=FlowChecks.sample("Observer");
        open(victim,"windowsPane",548);open(attacker,"windowsPane",548);
        Map<Integer,AnimationDefinition> definitions=(Map<Integer,AnimationDefinition>)field(AnimationDefinition.class,"animDefs").get(null);
        AnimationDefinition def=new AnimationDefinition();def.durations=new int[]{60,60};
        definitions.put(857,def);
        victim.getInventory().replace(new Item(COIN,1000),0,false);
        check("D04 pre-attack deposit",MoneyPouch.deposit(victim,200));
        victim.getUpdateMasks().reset();
        ServerV4.command(victim,"lwv4map");ServerV4.tick(victim);
        check("F02 live native mask before incoming combat",observed(victim,legacy)==857);
        victim.getUpdateMasks().reset();
        attacker.getProperties().getCombatPulse().setCombatFlags(victim);
        check("D04 native combat flag applied",victim.inCombat()&&victim.getAttribute("combat-time")!=null);
        ServerV4.tick(victim);
        check("D04 native combat pulse blocks both directions",!MoneyPouch.deposit(victim,20)&&!MoneyPouch.withdraw(victim,20)
            &&MoneyPouch.balance(victim)==200&&victim.getInventory().getAmount(COIN)==800&&victim.messages.contains("LWV4|P|200|LOCK|1"));
        check("F02 native incoming combat emits reset",observed(victim,legacy)==-1&&ServerV4.session(victim).pose==null);
        victim.setAttribute("combat-time",System.currentTimeMillis()-1L);
        ServerV4.tick(victim);
        check("D04 lock expires with native combat timer",!victim.inCombat()&&MoneyPouch.withdraw(victim,20)
            &&victim.getInventory().getAmount(COIN)==820&&MoneyPouch.balance(victim)==180);
    }
    static void pack()throws Exception{
        Sample p=owner("Freight");
        open(p,"windowsPane",548);
        for(int id:new int[]{6873,6874}){
            NPCDefinition def=new NPCDefinition(id);def.setName("Pack yak");NPCDefinition.getDefinitions().put(id,def);
        }
        PackYakNPC animal=new PackYakNPC(p,6873);
        animal.setLocation(SAFE);
        p.getFamiliarManager().setFamiliar(animal);
        Container cargo=animal.getContainer();
        cargo.replace(new Item(LOG,1),0,false);
        DismissDialoguePlugin q=new DismissDialoguePlugin(p);
        question(p,q);
        p.getDialogueInterpreter().handle(228,2);
        q.handle(228,1);
        var dropped=GroundItemManager.get(LOG,SAFE,p);
        check("D08 familiar dismissed only after Yes",p.getFamiliarManager().getFamiliar()==null);
        check("D08 native owner cargo drop happens once",cargo.getAmount(LOG)==0&&dropped!=null&&dropped.getAmount()==1);
    }
    static void portal()throws Exception{
        Sample p=owner("Portal");
        open(p,"windowsPane",548);
        p.getViewport().setRegion(new core.game.world.map.Region(50,50));
        int x=SAFE.getChunkX(),y=SAFE.getChunkY();
        Room[][] floor=p.getHouseManager().getRooms()[0];
        Room room=floor[x][y]=new Room(RoomProperties.GARDEN);
        Hotspot spot=new Hotspot(BuildHotspot.CENTREPIECE_1,1,1);
        spot.setDecorationIndex(0);room.setHotspots(new Hotspot[]{spot});
        var constructor=Class.forName("content.global.skill.construction.BuildOptionPlugin$RemoveDialogue").getDeclaredConstructor(Player.class);
        constructor.setAccessible(true);
        DialoguePlugin q=(DialoguePlugin)constructor.newInstance(p);
        Scenery portal=new Scenery(Decoration.PORTAL.getObjectId(),SAFE);
        question(p,q,portal);
        p.getDialogueInterpreter().handle(228,2);
        check("D08 valid Yes retains native last portal veto",p.messages.stream().anyMatch(s->s.contains("at least one portal"))
            &&floor[x][y]==room&&spot.getDecorationIndex()==0);
        q=new RemovalDialogue(p);
        question(p,q,null,new int[]{x,y},0);
        p.getDialogueInterpreter().handle(228,2);
        check("D08 garden with last portal cannot be removed",floor[x][y]==room);
    }
    static void ordinary()throws Exception{
        Sample p=owner("Ordinary");
        open(p,"windowsPane",548);
        p.setAttribute("interact:option","drop");
        p.getInventory().replace(new Item(COIN,99999),0,false);
        core.game.global.action.DropListener.Companion.drop(p,p.getInventory().get(0));
        check("D06 ordinary drop below threshold uses native queue",p.getDialogueInterpreter().getActions().isEmpty()
            &&p.scripts.hasTypeInQueue(core.game.interaction.QueueStrength.SOFT));
        core.game.world.GameWorld.setTicks(core.game.world.GameWorld.getTicks()+1);
        p.scripts.processQueue();
        check("D06 ordinary 99999 GP native ground stack",p.getInventory().getAmount(COIN)==0
            &&GroundItemManager.get(COIN,SAFE,p).getAmount()==99999);
        Sample old=owner("Legacy");
        ServerV4.logout(old);open(old,"windowsPane",548);
        old.setAttribute("interact:option","drop");
        old.getInventory().replace(new Item(COIN,100000),0,false);
        core.game.global.action.DropListener.Companion.drop(old,old.getInventory().get(0));
        check("D06 non-opted player keeps native choice",!ServerV4.optedIn(old)&&old.getDialogueInterpreter().getActions().isEmpty()
            &&old.scripts.hasTypeInQueue(core.game.interaction.QueueStrength.SOFT));
    }
    static void changedAfterYes()throws Exception{
        Sample p=owner("Replaced");
        open(p,"windowsPane",548);
        p.setAttribute("interact:option","drop");
        p.getInventory().replace(new Item(COIN,100000),0,false);
        new core.game.component.Component(94).getDefinition().setType(core.game.component.InterfaceType.CHATBOX);
        core.game.global.action.DropListener.Companion.drop(p,p.getInventory().get(0));
        core.net.packet.PacketProcessor.enqueue(new core.net.packet.in.Packet.ContinueOption(p,94,3,0,132));
        core.net.packet.PacketProcessor.processQueue();
        check("D08 native Yes queues drop for next tick",p.scripts.hasTypeInQueue(core.game.interaction.QueueStrength.SOFT));
        p.getInventory().get(0).setAmount(200000);
        core.game.world.GameWorld.setTicks(core.game.world.GameWorld.getTicks()+1);
        p.scripts.processQueue();
        check("D08 stack changed after Yes stays in inventory",p.getInventory().getAmount(COIN)==200000);
    }
    static void runCases()throws Exception{
        init();
        NativeCases.run("combat flags",ProtectionChecks::combatFlags);
        NativeCases.run("cargo",ProtectionChecks::pack);
        NativeCases.run("portal",ProtectionChecks::portal);
        NativeCases.run("ordinary",ProtectionChecks::ordinary);
        NativeCases.run("after yes",ProtectionChecks::changedAfterYes);
        System.out.println((failures==0?"PASS ":"FAIL ")+count+" protection checks, failures="+failures);
    }
    public static void main(String[] args){
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        int result=1;
        try{runCases();result=failures==0?0:1;}catch(Throwable failure){failure.printStackTrace(System.out);}
        finally{OfflineChecks.finished=true;System.exit(result);}
    }
}
