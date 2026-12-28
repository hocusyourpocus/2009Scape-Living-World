package lw4.server;

import static lw4.server.NativeCases.*;
import static lw4.server.OfflineChecks.*;
import static lw4.server.StageReview.*;
import core.cache.def.impl.*;
import core.game.component.Component;
import core.game.container.Container;
import core.game.dialogue.DialoguePlugin;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.login.*;
import core.game.node.entity.impl.Animator;
import core.game.node.item.Item;
import core.game.system.MoneyPouch;
import core.game.world.GameWorld;
import core.game.world.update.flag.context.Animation;
import java.lang.reflect.*;
import java.util.*;
import org.json.simple.*;
import content.global.skill.construction.*;
import content.global.skill.summoning.familiar.*;

/** Inputs are in-memory. Use only a disposable test JVM with OfflineChecks.Offline installed. */
@SuppressWarnings({"deprecation","unchecked"})
public final class StageTransitions {
    static Sample reconnect(Sample old)throws Exception{
        PlayerSaver saver=new PlayerSaver(old);
        JSONObject state=new JSONObject();saver.saveAttributes(state);saver.saveCoreData(state);
        old.clear();old.online=false;
        Sample restored=actor(old.getName());ServerV4.logout(restored);
        restored.messages.clear();
        PlayerSaveParser parser=new PlayerSaveParser(restored);
        parser.setSaveFile((JSONObject)JSONValue.parse(state.toJSONString()));parser.parseAttributes();parser.parseCore();
        console.parse(restored,"::lwv4hello");
        return restored;
    }
    static void ledger()throws Exception{
        Sample p=actor("Wallet");
        for(int i=0;i<=995;i++)if(!ItemDefinition.getDefinitions().containsKey(i))item(i,"Unused"+i,1,false);
        p.getInventory().replace(new Item(COIN,1200),0,false);
        check("D04 baseline purse 1000 and loose 200",MoneyPouch.deposit(p,1000)&&MoneyPouch.balance(p)==1000
            &&p.getInventory().getAmount(COIN)==200);
        check("D04 deposit 100 and withdraw 50",MoneyPouch.deposit(p,100)&&MoneyPouch.withdraw(p,50)
            &&MoneyPouch.balance(p)==1050&&p.getInventory().getAmount(COIN)==150);
        String before=MoneyPouch.snapshot(p);
        for(String mode:List.of("travelling","target","clanwars","wilderness","pin","death")){
            switch(mode){
                case "travelling":p.setAttribute("tele-pulse",true);break;
                case "target":p.getProperties().setTeleportLocation(WILD);break;
                case "clanwars":p.setAttribute("clanwars13",true);break;
                case "wilderness":p.setLocation(WILD);break;
                case "pin":p.getBankPinManager().setPin("1234");p.getBankPinManager().setUnlocked(false);break;
                case "death":p.setAttribute("state:death",true);break;
            }
            check("D04 "+mode+" blocks deposit and withdrawal preserving both balances",
                !MoneyPouch.deposit(p,20)&&!MoneyPouch.withdraw(p,20)&&MoneyPouch.snapshot(p).equals(before)
                &&p.getInventory().getAmount(COIN)==150);
            p.removeAttribute("tele-pulse");p.getProperties().setTeleportLocation(null);
            p.removeAttribute("clanwars13");p.setLocation(SAFE);p.getBankPinManager().setUnlocked(true);p.removeAttribute("state:death");
        }
        var engine=loadEconomy();
        engine.eval("var step5=0,GW=J('core.game.world.GameWorld'),ctx={},ctx6=function(p){return ctx;},"
            +"API6={sendDialogueOptions:function(p,title,labels){J('lw4.server.FlowChecks').box(p,labels.length)}};"
            +"function err2(label,e){throw e;}\n"+isolatedPouch(true));
        MoneyPouch.open(p);FlowChecks.next(p).handle(p,3);
        var waiting=FlowChecks.next(p);
        Sample newer=reconnect(p);
        waiting.handle(p,2);waiting.handle(p,2);
        check("D05 full JSON restore after interrupted withdrawal agrees with ledger and loose coins",
            MoneyPouch.snapshot(newer).equals(before)&&MoneyPouch.balance(newer)==1050
            &&newer.getInventory().getAmount(COIN)==150&&newer.messages.contains("LWV4|P|1050|OK|1"));
        check("D05 old owner inactive and disconnected",!ServerV4.optedIn(p)&&!p.isActive()&&((Memory)p.getDetails()).saved);
        check("D05 restored player resumes use",MoneyPouch.withdraw(newer,50)&&MoneyPouch.balance(newer)==1000
            &&newer.getInventory().getAmount(COIN)==200);
    }
    static void approval()throws Exception{
        Sample p=actor("Groom");
        for(int id:new int[]{6873,6874}){
            NPCDefinition def=new NPCDefinition(id);def.setName("Pack yak");NPCDefinition.getDefinitions().put(id,def);
        }
        PackYakNPC yak=new PackYakNPC(p,6873);yak.setLocation(SAFE);p.getFamiliarManager().setFamiliar(yak);
        Container cargo=yak.getContainer();cargo.replace(new Item(LOG),0,false);
        for(String mode:List.of("timeout","escape","replaced","logout")){
            DismissDialoguePlugin q=new DismissDialoguePlugin(p);
            question(p,q);
            if(mode.equals("timeout")){
                Object token=field(q.getClass(),"lw4Guard").get(q);
                field(ActionGuard.class,"created").setLong(token,System.nanoTime()-ServerV4.REQUEST_LEASE-1L);
            }
            if(mode.equals("escape"))escape(p);
            if(mode.equals("replaced"))question(p,new DismissDialoguePlugin(p));
            if(mode.equals("logout")){p.clear();console.parse(p,"lwv4hello");}
            q.handle(228,1);q.handle(228,1);
            check("D07 familiar and cargo preserved on "+mode,p.getFamiliarManager().getFamiliar()==yak&&cargo.getAmount(LOG)==1);
        }
        p=actor("Decoration");
        p.getViewport().setRegion(new core.game.world.map.Region(50,50));
        int x=SAFE.getChunkX(),y=SAFE.getChunkY();
        Room room=p.getHouseManager().getRooms()[0][x][y]=new Room(RoomProperties.PARLOUR);
        Hotspot spot=new Hotspot(BuildHotspot.CHAIRS_1,1,1);room.setHotspots(new Hotspot[]{spot});spot.setDecorationIndex(1);
        var constructor=Class.forName("content.global.skill.construction.BuildOptionPlugin$RemoveDialogue").getDeclaredConstructor(Player.class);
        constructor.setAccessible(true);
        DialoguePlugin q=(DialoguePlugin)constructor.newInstance(p);
        question(p,q,new core.game.node.scenery.Scenery(13581,SAFE));
        escape(p);q.handle(228,1);
        check("D07 Escape closes furniture prompt and retains decoration",p.getDialogueInterpreter().getDialogue()!=q
            &&p.getHouseManager().getRooms()[0][x][y]==room&&spot.getDecorationIndex()==1);
    }
    static void bankOwner()throws Exception{
        Sample p=actor("Owner");open(p,"opened",762);
        p.getBank().replace(new Item(COIN,100),0,false);
        p.getBank().replace(new Item(ARROW,60),1,false);
        answer(callback(p,0,true),14);
        answer(callback(p,0,false),3);
        check("D12 custom deposit 3 preserves last successful withdrawal 14",p.getBank().getLastAmountX()==14
            &&p.getInventory().getAmount(COIN)==11);
        Object pending=callback(p,1,true);
        p.getBankPinManager().setPin("1234");p.getBankPinManager().setUnlocked(false);answer(pending,5);
        check("D12 PIN interrupts open prompt",p.getBank().getLastAmountX()==14&&p.getInventory().getAmount(ARROW)==0);
        p.getBankPinManager().setUnlocked(true);
        Object closed=callback(p,1,true);
        escape(p);open(p,"opened",762);answer(closed,5);
        check("D12 Escape and reopening invalidate earlier entry without moving a stack",p.getBank().getLastAmountX()==14
            &&p.getBank().getAmount(ARROW)==60);
        Object screen=Class.forName("content.global.handlers.iface.bank.BankInterface").getDeclaredConstructor().newInstance();
        Method repeat=screen.getClass().getDeclaredMethod("handleBankMenu",Player.class,Component.class,int.class,int.class,int.class,int.class);
        repeat.setAccessible(true);repeat.invoke(screen,p,p.getInterfaceManager().getOpened(),199,0,1,ARROW);
        check("D12 explicit 14 applied to another stack",p.getBank().getAmount(ARROW)==46&&p.getInventory().getAmount(ARROW)==14);
        Sample saved=reconnect(p),other=actor("Neighbor");
        check("D12 owner retains X and items, second character starts clean",saved.getBank().getLastAmountX()==14
            &&saved.getInventory().getAmount(COIN)==11&&saved.getInventory().getAmount(ARROW)==14
            &&other.getBank().getLastAmountX()!=14&&other.getInventory().getAmount(ARROW)==0);
    }
    static void interruptions()throws Exception{
        Sample legacy=FlowChecks.sample("Oldclient");
        Map<Integer,AnimationDefinition> defs=(Map<Integer,AnimationDefinition>)field(AnimationDefinition.class,"animDefs").get(null);
        AnimationDefinition def=new AnimationDefinition();def.durations=new int[]{60,60};defs.put(857,def);defs.put(855,def);
        for(String mode:List.of("attack","travel","death","skill","logout","expire")){
            Sample p=actor("Reader");
            p.getUpdateMasks().reset();console.parse(p,"lwv4map");tick(p);
            if(observed(p,legacy)!=857)throw new AssertionError("no start "+mode);
            p.getUpdateMasks().reset();
            switch(mode){
                case "attack":actor("Attacker").getProperties().getCombatPulse().setCombatFlags(p);break;
                case "travel":p.getProperties().setTeleporting(true);break;
                case "death":p.setAttribute("state:death",true);break;
                case "skill":p.animate(new Animation(855,Animator.Priority.HIGH));break;
                case "logout":p.clear();break;
                case "expire":ServerV4.session(p).mapExpires=System.nanoTime()-10;break;
            }
            tick(p);
            check("F02 native tick interrupts "+mode,observed(p,legacy)==(mode.equals("skill")?855:-1));
            p.getUpdateMasks().reset();
            check("F02 late arrival sees no stale map after "+mode,synced(p,legacy)!=857);
        }
        for(int id:new int[]{857,855}){
            Sample p=actor("Missing");p.getUpdateMasks().reset();
            defs.remove(id);
            if(id==857)console.parse(p,"lwv4map");else {p.setAttribute("shop-cont",new Container(4));open(p,"opened",620);}
            tick(p);
            check("F03 missing definition "+id+" leaves activity usable",observed(p,legacy)==-2
                &&ServerV4.session(p).pose==null&&(id==857?ServerV4.session(p).viewingMap:p.getInterfaceManager().hasMainComponent(620)));
            p.getUpdateMasks().reset();console.parse(p,"lwv4idle");escape(p);tick(p);
            check("F03 no stale frame or lost peer on close "+id,observed(p,legacy)==-2&&legacy.isActive()
                &&!ServerV4.optedIn(legacy)&&!p.getAnimator().isAnimating());
            defs.put(id,def);
        }
    }
    public static void main(String[] args){
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        int rc=1;
        try{
            NativeCases.init();
            NativeCases.run("ledger",StageTransitions::ledger);
            NativeCases.run("bank",StageTransitions::bankOwner);
            NativeCases.run("approval",StageTransitions::approval);
            NativeCases.run("interruptions",StageTransitions::interruptions);
            System.out.println("STAGE TRANSITIONS checks="+count+" assertion failures="+failures);
            rc=failures==0?0:1;
        }catch(Throwable ex){ex.printStackTrace(System.out);}
        finally{OfflineChecks.finished=true;System.exit(rc);}
    }
}
