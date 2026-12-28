package lw4.server;

import core.net.packet.PacketProcessor;
import core.game.world.update.flag.PlayerFlags530;
import core.game.world.update.flag.context.ChatMessage;
import core.game.bots.ScriptAPI;
import content.global.skill.construction.*;
import content.global.skill.summoning.familiar.*;
import content.global.skill.magic.modern.ModernListeners;
import core.game.node.scenery.Scenery;
import core.game.dialogue.DialoguePlugin;

import static lw4.server.OfflineChecks.*;
import core.api.ContentAPIKt;
import core.cache.def.impl.*;
import core.game.component.Component;
import core.game.container.Container;
import core.game.dialogue.DialogueAction;
import core.game.global.action.DropListener;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.impl.Animator;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.login.*;
import core.game.node.entity.player.link.request.trade.TradeModule;
import core.game.node.item.Item;
import core.game.shops.*;
import core.game.system.MoneyPouch;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.game.world.map.zone.impl.WildernessZone;
import core.game.world.update.flag.context.Animation;
import core.net.packet.IoBuffer;
import core.net.packet.in.Packet;
import java.lang.reflect.Method;
import java.util.*;
import org.json.simple.*;

@SuppressWarnings({"unchecked","deprecation"})
public final class NativeCases {
    static final Location SAFE=Location.create(3222,3218,0), WILD=Location.create(3100,3670,0);
    static final int COIN=995, LOG=1511, NOTE=1512, ARROW=882;
    static int failures;
    interface Case {void run()throws Exception;}
    static void run(String label,Case action){
        try {action.run();}
        catch(Throwable failure){System.out.println("FAILED "+label);failure.printStackTrace(System.out);failures++;}
    }
    static ItemDefinition item(int id,String name,int price,boolean stack){
        initDefinition(id,name);
        ItemDefinition definition=ItemDefinition.forId(id);
        definition.setValue(price);definition.setStackable(stack);
        return definition;
    }
    static Sample owner(String name)throws Exception{
        Sample p=FlowChecks.sample(name);
        p.getDetails().setSession(new core.net.IoSession(null,null,"offline"){
            @Override public void write(Object payload){}
            @Override public void write(Object payload,boolean flush){}
            @Override public void write(){}
        });
        p.setLocation(SAFE);
        p.setPlaying(true);
        p.getProperties().setSpawnLocation(SAFE);
        ServerV4.command(p,"lwv4hello");
        return p;
    }
    static Sample restore(Sample old)throws Exception{
        JSONObject data=new JSONObject();
        new PlayerSaver(old).saveAttributes(data);
        Sample fresh=FlowChecks.sample(old.getName());
        fresh.setLocation(SAFE);
        PlayerSaveParser parser=new PlayerSaveParser(fresh);
        parser.setSaveFile((JSONObject)JSONValue.parse(data.toJSONString()));parser.parseAttributes();
        ServerV4.command(fresh,"lwv4hello");
        return fresh;
    }
    static void init()throws Exception{
        GameWorld.setSettings(PopulationChecks.settings());
        Map<Integer,VarbitDefinition> bits=(Map<Integer,VarbitDefinition>)field(VarbitDefinition.class,"MAPPING").get(null);
        bits.put(7001,new VarbitDefinition(0,7001,0,0));
        bits.put(4893,new VarbitDefinition(1,4893,0,3));
        item(COIN,"Coins",1,true);
        ItemDefinition log=item(LOG,"Logs",40,false),note=item(NOTE,"Logs",40,true);
        log.setNoteId(NOTE);log.setUnnoted(true);note.setUnnoted(false);
        note.setNoteId(LOG); note.setNoteTemplateId(799);
        item(ARROW,"Bronze arrow",5,true);
        var engine=loadEconomy();
        engine.eval("wilderness6=Java.type('core.game.world.map.zone.impl.WildernessZone')");
    }
    static void purchases()throws Exception{
        Sample p=owner("Customer");
        Shop shop=new Shop("Supplies",new ShopItem[]{new ShopItem(ARROW,120,10)},false,995,false,true);
        Container stock=new Container(1);
        stock.replace(new Item(ARROW,120),0,false);
        p.setAttribute("shop-main",true);
        p.setAttribute("shop-cont",stock);
        check("D03 income goes to automatic purse",MoneyPouch.auto(p)&&MoneyPouch.give(p,1000,"earn")&&MoneyPouch.balance(p)==1000);
        for(int pass=0;pass<3;pass++){
            if(pass>0){
                check("D03 toggle auto preference "+pass,MoneyPouch.toggle(p)&&MoneyPouch.auto(p)==(pass==2));
                int loose=p.getInventory().getAmount(COIN);
                int gp=MoneyPouch.balance(p);
                check("D03 income destination "+pass,MoneyPouch.give(p,100,"earn")&&
                    MoneyPouch.balance(p)==gp+(pass==2?100:0)&&p.getInventory().getAmount(COIN)==loose+(pass==1?100:0));
            }
            int before=MoneyPouch.balance(p), count=p.getInventory().getAmount(ARROW);
            int cost=shop.getBuyPrice(p,0).getAmount();
            Object result=shop.buy(p,0,1);
            System.out.println("shop "+result+" cost="+cost+" balance="+MoneyPouch.balance(p));
            check("D03 native shop purchase "+pass,cost>0&&p.getInventory().getAmount(ARROW)==count+1
                &&MoneyPouch.balance(p)==before-cost);
            ServerV4.tick(p);
            check("D03 final display after purchase "+pass,p.messages.contains(ServerV4.balance(p)));
        }
        Sample restored=restore(p);
        check("D03 restored automatic preference",MoneyPouch.auto(restored)&&MoneyPouch.balance(restored)==MoneyPouch.balance(p));
    }
    static void death()throws Exception{
        Sample p=owner("Traveller");
        p.getInventory().replace(new Item(COIN,1000),0,false);
        check("D04 prepaid purse",MoneyPouch.deposit(p,900));
        String before=MoneyPouch.snapshot(p);
        p.setLocation(WILD);
        System.out.println("zone "+WildernessZone.isInZone(p)+" state "+ServerV4.balance(p));
        check("D04 native Wilderness blocks both directions",WildernessZone.isInZone(p)
            &&!MoneyPouch.deposit(p,1)&&!MoneyPouch.withdraw(p,1)&&MoneyPouch.balance(p)==900);
        p.getSkullManager().setSkulled(true);
        Container[] risk=DeathTask.getContainers(p);
        check("D04 skulled loss excludes purse",risk[0].getAmount(COIN)==0&&risk[1].getAmount(COIN)==100);
        p.setAttribute("state:death",true);
        DeathTask.getSingleton().stop(p);
        check("D04 native death leaves zero loose GP",p.getInventory().getAmount(COIN)==0);
        check("D04 death preserves pouch and history",before.equals(MoneyPouch.snapshot(p)));
        check("D04 native respawn destination",SAFE.equals(p.getProperties().getTeleportLocation()));
        p.setLocation(p.getProperties().getTeleportLocation());p.getProperties().setTeleportLocation(null);
        check("D04 pouch resumes in safety",!WildernessZone.isInZone(p)&&MoneyPouch.withdraw(p,10)&&MoneyPouch.balance(p)==890);
    }
    static void question(Sample p,DialoguePlugin q,Object... args)throws Exception{
        new Component(228).getDefinition().setType(core.game.component.InterfaceType.CHATBOX);
        p.getDialogueInterpreter().setDialogue(q);
        if(!q.open(args))throw new AssertionError("Question did not open");
        check("D06 native options "+q.getClass().getSimpleName(),p.getInterfaceManager().getChatbox()!=null
             &&p.getInterfaceManager().getChatbox().getId()==228&&p.getDialogueInterpreter().getDialogue()==q);
    }
    static void rooms()throws Exception{
        Sample p=owner("Builder");
        Room[][] floor=p.getHouseManager().getRooms()[0];
        int x=SAFE.getChunkX(),y=SAFE.getChunkY();
        Room a=floor[x][y]=new Room(RoomProperties.PARLOUR);
        a.setHotspots(new Hotspot[]{new Hotspot(BuildHotspot.CHAIRS_1,1,1)});
        int[] pos={x,y};
        RemovalDialogue q=new RemovalDialogue(p);
        question(p,q,null,pos,0);
        p.getDialogueInterpreter().handle(228,3);
        q.handle(228,1);
        check("D07 native cancelled room remains after replay",floor[x][y]==a);
        q=new RemovalDialogue(p);
        question(p,q,null,pos,0);
        Room replacement=floor[x][y]=new Room(RoomProperties.PARLOUR);
        replacement.setHotspots(a.getHotspots());
        p.getDialogueInterpreter().handle(228,2);
        check("D08 native room replacement unchanged",floor[x][y]==replacement);
        q=new RemovalDialogue(p);
        question(p,q,null,pos,0);
        Object token=field(RemovalDialogue.class,"lw4Guard").get(q);
        check("D08 exact room accepted once",ActionGuard.allow(token,q,1)&&!ActionGuard.allow(token,q,1));
        q=new RemovalDialogue(p);
        question(p,q,null,pos,0);
        ServerV4.logout(p);
        ServerV4.command(p,"lwv4hello");
        p.getDialogueInterpreter().handle(228,2);
        check("D07 old room request after login cannot change room",floor[x][y]==replacement);
    }
    static void furniture()throws Exception{
        Sample p=owner("Carpenter");
        p.getViewport().setRegion(new core.game.world.map.Region(50,50));
        Room[][] floor=p.getHouseManager().getRooms()[0];
        int x=SAFE.getChunkX(),y=SAFE.getChunkY();
        Room a=floor[x][y]=new Room(RoomProperties.PARLOUR);
        a.setHotspots(new Hotspot[]{new Hotspot(BuildHotspot.CHAIRS_1,1,1)});
        Scenery object=new Scenery(13581,SAFE);
        var constructor=Class.forName("content.global.skill.construction.BuildOptionPlugin$RemoveDialogue")
            .getDeclaredConstructor(Player.class);
        constructor.setAccessible(true);
        DialoguePlugin q=(DialoguePlugin)constructor.newInstance(p);
        question(p,q,object);
        Hotspot spot=a.getHotspots()[0];
        spot.setDecorationIndex(1);
        p.getDialogueInterpreter().handle(228,2);
        check("D08 changed furniture preserved",floor[x][y]==a&&spot.getDecorationIndex()==1);
        q=(DialoguePlugin)constructor.newInstance(p);
        question(p,q,object);
        Object token=field(q.getClass(),"lw4Guard").get(q);
        check("D08 exact furniture accepted once",ActionGuard.allow(token,q,1)&&!ActionGuard.allow(token,q,1));
    }
    static void familiars()throws Exception{
        Sample p=owner("Summoner");
        for(int id:new int[]{6873,6874}){
            NPCDefinition def=new NPCDefinition(id);def.setName("Pack yak");NPCDefinition.getDefinitions().put(id,def);
        }
        PackYakNPC yak=new PackYakNPC(p,6873);
        p.getFamiliarManager().setFamiliar(yak);
        Container cargo=yak.getContainer();
        cargo.replace(new Item(LOG,1),0,false);
        DismissDialoguePlugin q=new DismissDialoguePlugin(p);
        question(p,q);
        p.getDialogueInterpreter().handle(228,3);q.handle(228,1);
        check("D07 native dismissal cancelled, cargo kept",cargo.getAmount(LOG)==1&&p.getFamiliarManager().getFamiliar()==yak);
        q=new DismissDialoguePlugin(p);
        question(p,q);
        cargo.replace(new Item(LOG,1),0,false);
        p.getDialogueInterpreter().handle(228,2);
        check("D08 changed cargo cancels dismissal",cargo.getAmount(LOG)==1&&p.getFamiliarManager().getFamiliar()==yak);
        q=new DismissDialoguePlugin(p);
        question(p,q);
        PackYakNPC replacement=new PackYakNPC(p,6873);
        p.getFamiliarManager().setFamiliar(replacement);
        p.getDialogueInterpreter().handle(228,2);
        check("D08 replacement familiar retained",p.getFamiliarManager().getFamiliar()==replacement);
        p.getFamiliarManager().setFamiliar(yak);
        q=new DismissDialoguePlugin(p);
        question(p,q);
        Object token=field(q.getClass(),"lw4Guard").get(q);
        check("D08 original cargo accepted once",ActionGuard.allow(token,q,1)&&!ActionGuard.allow(token,q,1));
    }
    static void alchemy()throws Exception{
        Sample p=owner("Mage");
        ModernListeners magic=new ModernListeners();
        p.getInventory().replace(new Item(COIN,100),0,false);
        check("D06 native high alchemy refuses coins",!magic.alchemize(p,p.getInventory().get(0),true,true)
            &&p.getInventory().getAmount(COIN)==100);
        ItemDefinition eligible=new ItemDefinition(){@Override public boolean isTradeable(){return true;}};
        eligible.setName("Longbow");eligible.setValue(1000);eligible.setUnnoted(true);
        ItemDefinition.getDefinitions().put(839,eligible);
        p.getInventory().replace(new Item(839,1),1,false);
        boolean cast=magic.alchemize(p,p.getInventory().get(1),true,false);
        System.out.println("high alch "+cast+" "+p.messages+" gp="+MoneyPouch.balance(p)+" loose="+p.getInventory().getAmount(COIN));
        check("D06 ordinary high alchemy unchanged",cast&&p.getInventory().getAmount(839)==0
            &&MoneyPouch.balance(p)==600&&p.getInventory().getAmount(COIN)==100);
    }
    static void trade()throws Exception{
        Sample p=owner("Trader"),other=owner("Buyer");
        p.getInventory().replace(new Item(COIN,1000),0,false);
        check("D04 safe trader deposit",MoneyPouch.deposit(p,700));
        String before=MoneyPouch.snapshot(p);
        TradeModule trade=new TradeModule(p,other);
        p.addExtension(TradeModule.class,trade);
        check("D04 native trade locks both directions",!MoneyPouch.deposit(p,10)&&!MoneyPouch.withdraw(p,20)
            &&before.equals(MoneyPouch.snapshot(p))&&p.getInventory().getAmount(COIN)==300
            &&ServerV4.balance(p).equals("LWV4|P|700|LOCK|1"));
        p.removeExtension(TradeModule.class);
        p.getBankPinManager().setPin("1234");p.getBankPinManager().setUnlocked(false);
        check("D04 bank PIN conceals and blocks both directions",!MoneyPouch.deposit(p,10)&&!MoneyPouch.withdraw(p,20)
            &&ServerV4.balance(p).equals("LWV4|P|-1|PIN|0")&&before.equals(MoneyPouch.snapshot(p)));
        p.getBankPinManager().setUnlocked(true);
        p.combat=true;
        check("D04 combat blocks both directions",!MoneyPouch.deposit(p,10)&&!MoneyPouch.withdraw(p,20)
            &&ServerV4.balance(p).equals("LWV4|P|700|LOCK|1")&&before.equals(MoneyPouch.snapshot(p)));
        p.combat=false;
        check("D04 unlocked after trade PIN and combat",MoneyPouch.withdraw(p,100)&&MoneyPouch.balance(p)==600
            &&p.getInventory().getAmount(COIN)==400);
    }
    static void retries()throws Exception{
        Sample p=owner("Saver");
        var engine=loadEconomy();
        engine.eval("var step5=0,GW=J('core.game.world.GameWorld'),ctx={},ctx6=function(p){return ctx;},"
            +"API6={sendDialogueOptions:function(p,title,labels){J('lw4.server.FlowChecks').box(p,labels.length)}};"
            +"function err2(label,e){throw e;}\n"+isolatedPouch(true));
        p.getInventory().replace(new Item(COIN,600),0,false);
        MoneyPouch.open(p);DialogueAction menu=FlowChecks.next(p);menu.handle(p,2);menu.handle(p,2);
        DialogueAction deposit=FlowChecks.next(p);deposit.handle(p,2);deposit.handle(p,2);
        String snapshot=MoneyPouch.snapshot(p);
        check("D05 deposit clicked twice records once",MoneyPouch.balance(p)==600&&snapshot.contains("Deposit")
            &&snapshot.indexOf("Deposit")==snapshot.lastIndexOf("Deposit")&&p.getInventory().getAmount(COIN)==0);
        MoneyPouch.open(p);FlowChecks.next(p).handle(p,3);
        DialogueAction pending=FlowChecks.next(p);
        ServerV4.logout(p);p.online=false;
        pending.handle(p,2);
        Sample fresh=restore(p);
        pending.handle(p,2);
        ServerV4.tick(fresh);
        check("D05 interrupted withdrawal and stale callback after restoration",snapshot.equals(MoneyPouch.snapshot(fresh))
            &&fresh.getInventory().getAmount(COIN)==0&&fresh.messages.contains("LWV4|P|600|OK|1")&&MoneyPouch.balance(fresh)==600);
        for(int i=0;i<fresh.getInventory().capacity();i++)fresh.getInventory().replace(new Item(LOG,1),i,false);
        check("D05 full inventory preserves ledger",!MoneyPouch.withdraw(fresh,5)&&snapshot.equals(MoneyPouch.snapshot(fresh))
            &&fresh.getInventory().getAmount(COIN)==0);
        Sample capped=owner("Fullpurse");
        capped.getInventory().replace(new Item(COIN,Integer.MAX_VALUE),0,false);
        check("D05 fill to native max",MoneyPouch.deposit(capped,Integer.MAX_VALUE));
        capped.getInventory().replace(new Item(COIN,1),0,false);
        String full=MoneyPouch.snapshot(capped);
        check("D05 overflowing deposit preserves ledger",!MoneyPouch.deposit(capped,1)&&MoneyPouch.balance(capped)==Integer.MAX_VALUE
            &&capped.getInventory().getAmount(COIN)==1&&full.equals(MoneyPouch.snapshot(capped)));
    }
    static void bank()throws Exception{
        Sample p=owner("Banker");
        Object screen=Class.forName("content.global.handlers.iface.bank.BankInterface").getDeclaredConstructor().newInstance();
        Method withdraw=screen.getClass().getDeclaredMethod("handleBankMenu",Player.class,Component.class,int.class,int.class,int.class,int.class);
        withdraw.setAccessible(true);
        open(p,"opened",762);
        Component bank=p.getInterfaceManager().getOpened();
        p.getBank().replace(new Item(COIN,100),0,false);
        p.getBank().replace(new Item(ARROW,20),1,false);
        p.getBank().replace(new Item(LOG,40),2,false);
        p.getBank().setTabIndex(3);p.setAttribute("bank:lasttab",1);
        Object custom=callback(p,0,true);
        check("D10 amount dialog no debit",p.getInventory().getAmount(COIN)==0&&p.getBank().getAmount(COIN)==100);
        answer(custom,7);answer(custom,7);
        check("D10 custom 7 settles once",p.getInventory().getAmount(COIN)==7&&p.getBank().getLastAmountX()==7);
        withdraw.invoke(screen,p,bank,199,0,1,ARROW);
        check("D10 explicit repeat on second stack",p.getInventory().getAmount(ARROW)==7&&p.getBank().getAmount(ARROW)==13);
        answer(callback(p,1,true),4);
        check("D10 subsequent explicit 4 replaces 7",p.getBank().getLastAmountX()==4&&p.getInventory().getAmount(ARROW)==11);
        answer(callback(p,1,false),3);
        check("D09 native deposit keeps active tab and withdrawal value",p.getBank().getTabIndex()==3&&p.getBank().getLastAmountX()==4
            &&p.getInventory().getAmount(ARROW)==8&&p.getBank().getAmount(ARROW)==12);
        p.getBank().setNoteItems(true);
        answer(callback(p,2,true),8);
        check("D12 notes transferred instead of raw logs",p.getInventory().getAmount(NOTE)==8&&p.getInventory().getAmount(LOG)==0
            &&p.getBank().getAmount(LOG)==32&&p.getBank().getLastAmountX()==8);
        p.getBank().setNoteItems(false);
        for(int i=3;i<27;i++)p.getInventory().replace(new Item(LOG,1),i,false);
        answer(callback(p,2,true),3);
        check("D12 one slot limits three requested logs",p.getBank().getAmount(LOG)==31&&p.getInventory().getAmount(LOG)==25);
        answer(callback(p,2,true),5);
        check("D12 full inventory refuses and retains prior X",p.getBank().getLastAmountX()==3&&p.getBank().getAmount(LOG)==31);
        Object stale=callback(p,1,true);
        p.getBankPinManager().setPin("1234");p.getBankPinManager().setUnlocked(false);
        answer(stale,2);
        check("D12 PIN lock while prompt open cancels transfer",p.getBank().getAmount(ARROW)==12);
        p.getBankPinManager().setUnlocked(true);
        open(p,"opened",-1);open(p,"opened",762);
        Sample restored=restore(p),other=owner("Bankalt");
        check("D12 saved X follows owner across reopen and character switch",p.getBank().getLastAmountX()==3
            &&restored.getBank().getLastAmountX()==3&&other.getBank().getLastAmountX()!=3&&other.getAttribute(ServerV4.LAST_X)==null);
        answer(callback(p,1,true),100);
        check("D11 excess request empties just matching stack",p.getInventory().getAmount(ARROW)==20&&p.getBank().getAmount(ARROW)==0);
        int left=p.getBank().getAmount(LOG);
        withdraw.invoke(screen,p,p.getInterfaceManager().getOpened(),199,0,1,ARROW);
        check("D11 stale menu cannot select shifted stack",p.getBank().getAmount(LOG)==left);
    }
    static void warnings(String option)throws Exception{
        new Component(94).getDefinition().setType(core.game.component.InterfaceType.CHATBOX);
        for(String mode:List.of("cancel","close","logout","replace","quantity","charge","yes")){
            Sample p=owner("Dropper");open(p,"windowsPane",548);
            p.getInventory().replace(new Item(COIN,100000),0,false);
            p.setAttribute("interact:option",option);
            Item item=p.getInventory().get(0);
            if(!DropListener.Companion.drop(p,item)||p.getInterfaceManager().getChatbox().getId()!=94
                ||p.getDialogueInterpreter().getActions().size()!=1)throw new AssertionError(option+" warning");
            if(mode.equals("cancel"))check("D06 original interface 94 only once "+option,ServerV4.session(p).pending!=null);
            DialogueAction action=p.getDialogueInterpreter().getActions().get(0);
            switch(mode){
                case "close":p.getInterfaceManager().closeChatbox();ServerV4.tick(p);break;
                case "logout":ServerV4.logout(p);ServerV4.command(p,"lwv4hello");break;
                case "replace":p.getInventory().replace(new Item(COIN,100000),0,false);break;
                case "quantity":item.setAmount(99999);break;
                case "charge":item.setCharge(5);break;
            }
            Packet.ContinueOption answer=new Packet.ContinueOption(p,94,mode.equals("cancel")?4:3,0,132);
            PacketProcessor.enqueue(answer);
            PacketProcessor.processQueue();
            action.handle(p,3);
            if(option.equals("drop")){GameWorld.setTicks(GameWorld.getTicks()+1);p.scripts.processQueue();}
            int expected=mode.equals("yes")?0:mode.equals("quantity")?99999:100000;
            check((List.of("cancel","close","logout").contains(mode)?"D07 ":"D08 ")+option+" "+mode+" incl replay",
                p.getInventory().getAmount(COIN)==expected);
        }
    }
    static int observed(Sample actor,Sample observer){
        IoBuffer packet=new IoBuffer();
        actor.getUpdateMasks().write(observer,actor,packet);
        var bytes=packet.toByteBuffer();bytes.flip();
        if(bytes.remaining()==1&&bytes.get(0)==0)return -2;
        if(bytes.remaining()!=4||(bytes.get()&255)!=8)
            throw new AssertionError("unexpected animation frame "+Arrays.toString(Arrays.copyOf(bytes.array(),bytes.limit())));
        int id=bytes.getShort();
        if(bytes.get()!=0)throw new AssertionError("animation delay changed");
        return id;
    }
    static void gestures()throws Exception{
        Sample actor=owner("Reader"),legacy=FlowChecks.sample("Peer");
        Map<Integer,AnimationDefinition> definitions=(Map<Integer,AnimationDefinition>)field(AnimationDefinition.class,"animDefs").get(null);
        actor.getUpdateMasks().reset();
        definitions.remove(857);
        ServerV4.command(actor,"lwv4map");ServerV4.tick(actor);
        check("F03 missing map definition sends no animation",ServerV4.session(actor).pose==null&&observed(actor,legacy)==-2);
        ServerV4.command(actor,"lwv4idle");ServerV4.tick(actor);
        AnimationDefinition def=new AnimationDefinition();def.durations=new int[]{60,60};
        definitions.put(857,def);definitions.put(855,def);
        actor.setAttribute("shop-cont",new Container(10));
        for(int id:new int[]{857,855,857,855}){
            actor.getUpdateMasks().reset();
            if(id==857)ServerV4.command(actor,"lwv4map");else open(actor,"opened",620);
            ServerV4.tick(actor);
            check("F01 original animation frame to legacy observer "+id,observed(actor,legacy)==id);
            actor.getUpdateMasks().reset();
            if(id==857)ServerV4.command(actor,"lwv4map");
            ServerV4.tick(actor);
            check("F01 no duplicate frame "+id,observed(actor,legacy)==-2);
            if(id==857)ServerV4.command(actor,"lwv4idle");else open(actor,"opened",-1);
            ServerV4.tick(actor);
            check("F01 stock reset frame "+id,observed(actor,legacy)==-1);
        }
        check("F03 legacy observer stays active without opting in",legacy.isActive()&&!ServerV4.optedIn(legacy)&&legacy.messages.isEmpty());
        for(String mode:List.of("walk","attack","teleport","logout","skill")){
            actor.getUpdateMasks().reset();
            ServerV4.command(actor,"lwv4map");ServerV4.tick(actor);
            if(observed(actor,legacy)!=857)throw new AssertionError("pose missing "+mode);
            actor.getUpdateMasks().reset();
            if(mode.equals("walk"))field(actor.getWalkingQueue().getClass(),"walkDir").setInt(actor.getWalkingQueue(),1);
            if(mode.equals("attack"))actor.combat=true;
            if(mode.equals("teleport"))actor.getProperties().setTeleportLocation(WILD);
            if(mode.equals("logout"))ServerV4.logout(actor);
            if(mode.equals("skill"))actor.animate(new Animation(855,Animator.Priority.HIGH));
            ServerV4.tick(actor);
            check("F02 observer sees interruption "+mode,observed(actor,legacy)==(mode.equals("skill")?855:-1));
            actor.combat=false;actor.getProperties().setTeleportLocation(null);
            field(actor.getWalkingQueue().getClass(),"walkDir").setInt(actor.getWalkingQueue(),-1);
            if(!ServerV4.optedIn(actor))ServerV4.command(actor,"lwv4hello");
            ServerV4.command(actor,"lwv4idle");ServerV4.tick(actor);
        }
    }
    static void staleSpeech()throws Exception{
        Sample actor=owner("Speaker");
        actor.getUpdateMasks().reset();
        actor.artificial=true;
        String msg="I caught three trout. "+"x".repeat(80);
        new ScriptAPI(actor).sendChat(msg);
        int before=0;
        for(Object part:(Object[])field(actor.getUpdateMasks().getClass(),"elements").get(actor.getUpdateMasks()))if(part!=null){
            Object data=field(part.getClass(),"context").get(part);
            if(data instanceof String&&data.equals("I caught three trout."))before++;
            if(data instanceof ChatMessage&&((ChatMessage)data).getText().equals("I caught three trout."))before++;
        }
        check("F10 paired masks carry the same final text",before==2);
        actor.getUpdateMasks().reset();
        actor.artificial=false;
        ServerV4.logout(actor);
        for(Sample fresh:List.of(actor,restore(actor),owner("Different"))){
            for(Object part:(Object[])field(fresh.getUpdateMasks().getClass(),"elements").get(fresh.getUpdateMasks()))if(part!=null){
                Object data=field(part.getClass(),"context").get(part);
                if(data instanceof String||data instanceof ChatMessage)throw new AssertionError("replayed speech");
            }
        }
        check("F10 no stale speech in next update or restored/alternate player",!ServerV4.optedIn(actor));
    }
    static void delayedDrop()throws Exception{
        Sample p=owner("Queued");
        new Component(94).getDefinition().setType(core.game.component.InterfaceType.CHATBOX);
        open(p,"windowsPane",548);
        p.getInventory().replace(new Item(COIN,100000),0,false);
        p.setAttribute("interact:option","drop");
        DropListener.Companion.drop(p,p.getInventory().get(0));
        PacketProcessor.enqueue(new Packet.ContinueOption(p,94,3,0,132));
        PacketProcessor.processQueue();
        if(!p.scripts.hasTypeInQueue(core.game.interaction.QueueStrength.SOFT))throw new AssertionError("drop not queued");
        ServerV4.logout(p);ServerV4.command(p,"lwv4hello");
        GameWorld.setTicks(GameWorld.getTicks()+1);p.scripts.processQueue();
        check("D07 re-handshake before queued drop cannot reuse old approval",p.getInventory().getAmount(COIN)==100000);
    }
    static void runAll()throws Exception{
        init();
        run("shop",NativeCases::purchases);run("death",NativeCases::death);
        run("gestures",NativeCases::gestures);run("speech",NativeCases::staleSpeech);
        run("queued drop",NativeCases::delayedDrop);
        run("trade",NativeCases::trade);run("bank",NativeCases::bank);
        for(String option:List.of("destroy","dissolve","drop"))run(option,()->warnings(option));
        run("retries",NativeCases::retries);
        run("rooms",NativeCases::rooms);run("furniture",NativeCases::furniture);
        run("familiar",NativeCases::familiars);run("alchemy",NativeCases::alchemy);
        System.out.println((failures==0?"PASS ":"FAIL ")+count+" native checks, failures="+failures);
    }
    public static void main(String[] args){
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        int result=1;
        try{runAll();result=failures==0?0:1;}
        catch(Throwable failure){failure.printStackTrace(System.out);}
        finally{OfflineChecks.finished=true;System.exit(result);}
    }
}
