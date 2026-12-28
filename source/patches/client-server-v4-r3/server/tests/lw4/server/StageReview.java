package lw4.server;

import static lw4.server.NativeCases.*;
import static lw4.server.OfflineChecks.*;
import core.cache.def.impl.*;
import core.game.component.Component;
import core.game.component.InterfaceType;
import core.game.container.Container;
import core.game.dialogue.*;
import core.game.global.action.DropListener;
import core.game.node.Node;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.PlayerDetails;
import core.game.node.entity.player.info.login.*;
import core.game.node.entity.impl.Animator;
import core.game.node.item.Item;
import core.game.system.MoneyPouch;
import core.game.system.command.CommandSystem;
import core.game.world.GameWorld;
import core.game.world.update.flag.context.Animation;
import core.net.IoSession;
import core.net.packet.IoBuffer;
import core.net.packet.PacketProcessor;
import core.net.packet.in.Packet;
import java.lang.reflect.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import kotlin.jvm.functions.Function2;
import org.json.simple.*;
import content.global.skill.construction.*;
import content.global.skill.summoning.familiar.*;

@SuppressWarnings({"unchecked","deprecation"})
public final class StageReview {
    static final CommandSystem console=new CommandSystem();
    static int findings;
    static void result(String name, boolean actual){
        System.out.println((actual?"OBSERVED ":"GAP ")+name);
        if(!actual)findings++;
    }
    static final class Memory extends PlayerDetails {
        final List<String> writes=new ArrayList<>();
        boolean saved;
        Memory(String name){
            super(name);
            setSession(new IoSession(null,null,"offline"){
                @Override public void write(Object payload){append(payload);}
                @Override public void write(Object payload,boolean flush){append(payload);}
                @Override public void write(){}
            });
        }
        void append(Object x){
            if(x instanceof IoBuffer){
                IoBuffer payload=(IoBuffer)x;
                ByteBuffer buf=payload.toByteBuffer();
                String text=new String(buf.array(),0,buf.position(),StandardCharsets.ISO_8859_1).replaceAll("[^ -~]"," ");
                writes.add(payload.opcode()+" "+text.trim());
            }else writes.add(String.valueOf(x));
        }
        @Override public void save(){saved=true;}
    }
    static Sample actor(String name)throws Exception{
        Sample p=owner(name);
        ServerV4.logout(p);
        field(Player.class,"details").set(p,new Memory(name));
        open(p,"windowsPane",548);
        if(!console.parse(p,"::lwv4hello")||!ServerV4.optedIn(p))throw new AssertionError("handshake");
        return p;
    }
    static void reply(Sample p,int box,int child){
        PacketProcessor.enqueue(new Packet.ContinueOption(p,box,child,0,132));PacketProcessor.processQueue();
    }
    static void escape(Sample p){
        PacketProcessor.enqueue(new Packet.CloseIface(p));PacketProcessor.processQueue();
    }
    static void tick(Sample p){
        GameWorld.setTicks(GameWorld.getTicks()+1);p.tick();
    }
    static void nativeListener(Sample p,Item item)throws Exception{
        var constructor=Class.forName("core.game.global.action.DropListener$defineListeners$1").getDeclaredConstructor(Object.class);
        constructor.setAccessible(true);
        Function2<Player,Node,Boolean> fn=(Function2<Player,Node,Boolean>)constructor.newInstance(DropListener.Companion);
        if(!fn.invoke(p,item))throw new AssertionError("listener did not handle input");
    }
    static void prepare(Sample p,String option,boolean direct)throws Exception{
        new Component(94).getDefinition().setType(InterfaceType.CHATBOX);
        p.getInventory().replace(new Item(COIN,100000),0,false);
        p.setAttribute("interact:option",option);
        Item item=p.getInventory().get(0);
        // The world packet sender is absent in these disposable JVMs. Inspect the original context
        // writer's queue directly, before optional per-connection transport serialization.
        List<core.net.packet.QueuedPacket<?>> queue=(List<core.net.packet.QueuedPacket<?>>)
            field(core.net.packet.PacketWriteQueue.class,"packetsToWrite").get(null);
        queue.clear();
        Memory recipient=(Memory)p.getDetails();
        recipient.writes.clear();
        if(direct)DropListener.Companion.drop(p,item);else nativeListener(p,item);
        for(var queued:queue){
            Object context=queued.getContext();
            if(context instanceof core.net.packet.context.StringContext){
                var text=(core.net.packet.context.StringContext)context;
                if(text.getPlayer()==p&&text.getInterfaceId()==94)
                    recipient.writes.add("94."+text.getLineId()+"="+text.getString());
            }
            if(context instanceof core.net.packet.context.InterfaceContext){
                var window=(core.net.packet.context.InterfaceContext)context;
                if(window.getPlayer()==p&&window.getInterfaceId()==94)recipient.writes.add("open 94");
            }
        }
        queue.clear();
    }
    static void twoRoutes()throws Exception{
        for(String option:List.of("drop","destroy","dissolve")){
            List<String> first=null;
            for(boolean direct:List.of(false,true)){
                Sample p=actor("Listener");
                prepare(p,option,direct);
                List<String> messages=new ArrayList<>(((Memory)p.getDetails()).writes);
                if(!direct)System.out.println(option+" native writes "+messages);
                check("D06 "+option+" "+(direct?"companion":"listener")+" reaches one warning",
                    p.getInterfaceManager().getChatbox().getId()==94&&p.getDialogueInterpreter().getActions().size()==1);
                if(!direct)first=messages;
                else check("D06 "+option+" one matching interface open, target and question",first.equals(messages)
                    && Collections.frequency(messages,"open 94")==1
                    && messages.contains(option.equals("drop")?"94.8=Coins x 100000":"94.8=Coins")
                    && messages.contains(option.equals("drop")?"94.7=Are you sure you want to drop this item?":
                        "94.7=Are you sure you want to destroy this object?"));
                reply(p,94,4);reply(p,94,3);
                check("D07 "+option+" negative plus queued duplicate keeps full stack",p.getInventory().getAmount(COIN)==100000
                    &&!p.scripts.hasTypeInQueue(core.game.interaction.QueueStrength.SOFT));
            }
        }
    }
    static void logout()throws Exception{
        Sample p=actor("Quitter");prepare(p,"destroy",false);
        DialogueAction action=p.getDialogueInterpreter().getActions().get(0);
        p.clear();
        check("D07 Player.clear invokes logout and memory-only save",!ServerV4.optedIn(p)&&((Memory)p.getDetails()).saved);
        console.parse(p,"::lwv4hello");action.handle(p,3);
        check("D07 discarded action after real player clear",p.getInventory().getAmount(COIN)==100000);
    }
    static void exits()throws Exception{
        for(String option:List.of("drop","destroy","dissolve")){
            for(String mode:List.of("escape","expiry","move","swap","double")){
                Sample p=actor("Warning");prepare(p,option,false);
                Item item=p.getInventory().get(0);
                if(mode.equals("escape"))escape(p);
                if(mode.equals("expiry"))field(ServerV4.Target.class,"deadline").setLong(ServerV4.session(p).pending,System.nanoTime()-1000);
                if(mode.equals("move"))p.setLocation(WILD);
                if(mode.equals("swap")){
                    p.getInventory().replace(new Item(ARROW,2),0,false);
                    p.getInventory().replace(item,1,false);
                }
                reply(p,94,3);reply(p,94,3);
                GameWorld.setTicks(GameWorld.getTicks()+1);p.scripts.processQueue();
                result("D07/D08 "+option+" "+mode,p.getInventory().getAmount(COIN)==(mode.equals("double")?0:100000)
                    &&(!mode.equals("swap")||p.getInventory().getAmount(ARROW)==2));
            }
        }
    }
    static int synced(Sample p,Sample observer){
        IoBuffer buffer=new IoBuffer();p.getUpdateMasks().writeSynced(observer,p,buffer,false);
        ByteBuffer data=buffer.toByteBuffer();data.flip();
        int header=data.remaining()>0?data.get()&255:0;
        if(header==8&&data.remaining()==3)return data.getShort();
        return -2;
    }
    static void late()throws Exception{
        Sample p=actor("Reader"),observer=FlowChecks.sample("Peer");
        Map<Integer,AnimationDefinition> definitions=(Map<Integer,AnimationDefinition>)field(AnimationDefinition.class,"animDefs").get(null);
        AnimationDefinition def=new AnimationDefinition();def.durations=new int[]{60,60};
        definitions.put(857,def);definitions.put(855,def);
        p.getUpdateMasks().reset();
        console.parse(p,"::lwv4map");tick(p);
        System.out.println("F01 actor="+ServerV4.session(p).pose+" observed="+observed(p,observer));
        check("F01 parse -> Player.tick -> existing peer 857",observed(p,observer)==857);
        check("F01 late peer within initial update receives 857",synced(p,observer)==857);
        p.getUpdateMasks().reset();tick(p);
        result("F01 a new peer joining on the next tick receives the active gesture",
            p.getAnimator().isAnimating()&&synced(p,observer)==857);
        p.getUpdateMasks().reset();console.parse(p,"::lwv4idle");tick(p);
        check("F01 original peer reset on close",observed(p,observer)==-1);
    }
    static void cycles()throws Exception{
        Sample p=actor("Cycler"),observer=FlowChecks.sample("Observer");
        p.setAttribute("shop-cont",new Container(10));
        for(int i=0;i<100;i++){
            p.getUpdateMasks().reset();
            console.parse(p,"lwv4map");console.parse(p,"lwv4map");tick(p);
            if(observed(p,observer)!=857)throw new AssertionError("map missing at "+i);
            p.getUpdateMasks().reset();
            open(p,"opened",620);console.parse(p,"lwv4idle");tick(p);
            if(observed(p,observer)!=855)throw new AssertionError("shop missing at "+i);
            p.getUpdateMasks().reset();
            escape(p);tick(p);
            if(observed(p,observer)!=-1||ServerV4.session(p).pose!=null)throw new AssertionError("shop not reset at "+i);
        }
        check("F01 100 command-driven map -> shop -> interface-close cycles",!p.getAnimator().isAnimating());
    }
    static void shopAction(boolean bot)throws Exception{
        Sample p=actor("Customer"),observer=FlowChecks.sample("Observer");
        if(bot){ServerV4.logout(p);p.artificial=true;}
        p.getUpdateMasks().reset();
        Animation old=p.getAnimator().getAnimation();
        new Component(620).getDefinition().setType(InterfaceType.DEFAULT);
        new Component(621).getDefinition().setType(InterfaceType.SINGLE_TAB);
        var shop=new core.game.shops.Shop("Supplies",new core.game.shops.ShopItem[]{
            new core.game.shops.ShopItem(ARROW,120,10)},false,995,false,true);
        shop.openFor(p);
        check("F01 native shop opens 620 bot="+bot,p.getInterfaceManager().hasMainComponent(620)&&p.getAttribute("shop-cont")!=null);
        if(bot)p.getInterfaceManager().close();
        tick(p);
        result("F01 native shop emits 855 bot="+bot,observed(p,observer)==855);
        p.getUpdateMasks().reset();
        if(!bot){
            p.getInterfaceManager().close();tick(p);
            check("F01 native shop close emits reset",observed(p,observer)==-1);return;
        }
        check("F01 no resident UI session or animation lock",!ServerV4.optedIn(p)
            &&p.getAnimator().getAnimation()==old&&!p.getLocks().isInteractionLocked());
        tick(p);
        result("F01 late peer receives resident nod during interval",synced(p,observer)==855);
        p.getUpdateMasks().reset();tick(p);
        check("F01 end of resident gesture clears synced mask",synced(p,observer)!=855&&p.getAttribute("lw4:shop-event")==null);
        p.getUpdateMasks().reset();p.combat=true;
        shop.openFor(p);p.getInterfaceManager().close();tick(p);
        check("F02 no resident gesture during combat",observed(p,observer)!=855&&p.getAttribute("lw4:shop-event")==null);
        p.combat=false;
        p.getUpdateMasks().reset();shop.openFor(p);tick(p);p.getUpdateMasks().reset();
        ServerV4.logout(p);
        check("F02 resident despawn clears gesture",synced(p,observer)!=855&&p.getAttribute("lw4:shop-event")==null);
    }
    static void guardHouse()throws Exception{
        Sample p=actor("Carpenter");
        int x=SAFE.getChunkX(),y=SAFE.getChunkY();
        Room room=p.getHouseManager().getRooms()[0][x][y]=new Room(RoomProperties.PARLOUR);
        room.setHotspots(new Hotspot[]{new Hotspot(BuildHotspot.CHAIRS_1,1,1)});
        RemovalDialogue q=new RemovalDialogue(p);
        question(p,q,null,new int[]{x,y},0);
        escape(p);
        result("D07 Escape closes original room dialogue",p.getDialogueInterpreter().getDialogue()!=q);
        if(p.getDialogueInterpreter().getDialogue()!=q){
            q.handle(228,1);
            check("D07 room close and stale approval keep room",p.getHouseManager().getRooms()[0][x][y]==room);
        }
    }
    public static void main(String[] args){
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        int rc=1;
        try{
            NativeCases.init();
            NativeCases.run("routes",StageReview::twoRoutes);
            NativeCases.run("logout",StageReview::logout);
            NativeCases.run("exits",StageReview::exits);
            NativeCases.run("late",StageReview::late);
            NativeCases.run("cycles",StageReview::cycles);
            NativeCases.run("shopAction",()->shopAction(false));
            NativeCases.run("resident",()->shopAction(true));
            NativeCases.run("room",StageReview::guardHouse);
            System.out.println("STAGE REVIEW confirmations="+count+" gaps="+findings+" assertion failures="+failures);
            rc=failures==0&&findings==0?0:1;
        }catch(Throwable ex){ex.printStackTrace(System.out);}
        finally{OfflineChecks.finished=true;System.exit(rc);}
    }
}
