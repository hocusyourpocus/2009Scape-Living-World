package lw4.server;

import java.lang.reflect.*;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import core.cache.def.impl.*;
import core.game.component.Component;
import core.game.container.Container;
import core.game.dialogue.DialogueAction;
import core.game.node.entity.Entity;
import core.game.node.entity.impl.GameAttributes;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.PlayerDetails;
import core.game.node.item.Item;
import core.game.system.MoneyPouch;
import core.game.system.command.CommandSystem;
import core.game.world.map.Location;
import core.game.world.update.flag.context.*;
import core.net.packet.in.Packet;
import kotlin.jvm.functions.Function4;

/** Disposable object fixtures only. Run in Java 11 with the patched server JAR. */
@SuppressWarnings({"deprecation", "unchecked"})
public final class OfflineChecks {
    static int count;
    static boolean finished;
    static final class Offline extends SecurityManager {
        @Override public void checkPermission(Permission permission) {
            String name = permission.getName();
            if (permission instanceof java.net.SocketPermission
                || permission instanceof java.io.FilePermission && !permission.getActions().equals("read")
                || permission instanceof RuntimePermission &&
                   (name.equals("shutdownHooks") || name.equals("setSecurityManager") || !finished && name.startsWith("exitVM")))
                throw new SecurityException("Offline only " + permission);
        }
    }
    public static final class Sample extends Player {
        boolean artificial, combat, online=true;
        List<String> messages = new ArrayList<>();
        Sample(String name) { super(new PlayerDetails(name)); }
        @Override public boolean isActive(){return online;}
        @Override public boolean isArtificial(){return artificial;}
        public int getUid(){return 7;}
        @Override public boolean inCombat(){return combat||super.inCombat();}
        @Override public void sendMessage(String message){messages.add(message);}
        @Override public void sendMessages(String... lines){messages.addAll(java.util.Arrays.asList(lines));}
    }

    static Field field(Class<?> cls,String name) throws Exception {
        Field f=cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
    static void check(String label, boolean good) {
        if(!good) throw new AssertionError(label);
        count++;
        System.out.println("OK "+label);
    }
    static void open(Sample p,String key,int id)throws Exception {
        field(p.getInterfaceManager().getClass(),key).set(p.getInterfaceManager(),id<0?null:new Component(id));
    }
    static void initDefinition(int id,String name) {
        ItemDefinition def=new ItemDefinition();
        def.setName(name); def.setValue(1); def.setStackable(true);
        ItemDefinition.getDefinitions().put(id,def);
    }
    static void account(Sample p, Sample other) throws Exception {
        CommandSystem command=new CommandSystem();
        command.parse(p,"lwv4map");
        ServerV4.tick(p);
        check("old clients stay silent before opt-in",!ServerV4.optedIn(p) && p.messages.isEmpty());
        check("ordinary commands remain available", !ServerV4.command(p,"pouch") && !ServerV4.command(p,"lwv4map 1"));
        command.parse(p,"::lwv4hello");
        check("unavailable pouch is masked",p.messages.equals(List.of("LWV4|P|-1|OFF|0")));
        int[] coins={0}; boolean[] auto={false}, blocked={false};
        MoneyPouch.handler = (Function4<Object,Object,Object,Object,Object>) (who,op,n,context) -> {
            if(who!=p) throw new AssertionError("wrong owner");
            switch((String)op){
                case "enabled":return blocked[0]?0:1;
                case "balance":return coins[0];
                case "auto":return auto[0]?1:0;
                default:throw new AssertionError("non-read operation "+op);
            }
        };
        ServerV4.tick(p);
        ServerV4.tick(other);
        check("empty owner balance",p.messages.get(1).equals("LWV4|P|0|OK|0") && other.messages.isEmpty());
        coins[0]=Integer.MAX_VALUE;
        auto[0]=true;
        ServerV4.tick(p);
        command.parse(p,"lwv4hello");
        ServerV4.tick(p);
        check("cap, auto and unchanged updates",p.messages.size()==3 && p.messages.get(2).equals("LWV4|P|2147483647|OK|1"));
        blocked[0]=true;
        ServerV4.tick(p);
        check("blocked state",p.messages.get(3).equals("LWV4|P|2147483647|LOCK|1"));
        p.getBankPinManager().setPin("1234");
        p.getBankPinManager().setUnlocked(false);
        ServerV4.tick(p);
        check("PIN masks amount",p.messages.get(4).equals("LWV4|P|-1|PIN|0"));
        p.getBankPinManager().setUnlocked(true);
        blocked[0]=false; coins[0]=123;
        ServerV4.tick(p);
        check("unlock resynchronizes",p.messages.get(5).equals("LWV4|P|123|OK|1"));
        ServerV4.session(p).lastHello-=5_000_000_000L;
        command.parse(p,"lwv4hello");
        check("paired retry resynchronizes once",p.messages.size()==7);
        MoneyPouch.handler=null;
    }

    static Object callback(Sample p,int slot,boolean withdraw)throws Exception {
        Class<?> type=Class.forName("content.global.handlers.iface.bank.BankUtils$transferX$1");
        Constructor<?> build=type.getDeclaredConstructors()[0]; build.setAccessible(true);
        return build.newInstance(withdraw,p,slot,null);
    }
    static void answer(Object cb,Object amount)throws Exception {
        Method call=cb.getClass().getDeclaredMethod("invoke",Object.class);
        call.setAccessible(true);
        call.invoke(cb,amount);
    }

    static void bank(Sample p, Sample other)throws Exception {
        for(Object input:Arrays.asList("-1",0,"","1.5"," 3","2147483648",null))
            if(ServerV4.amount(input)!=0)throw new AssertionError("invalid amount "+input);
        check("amount bounds",ServerV4.amount("2147483647")==Integer.MAX_VALUE);
        open(p,"opened",762);
        field(Container.class,"listeners").set(p.getBank(),new ArrayList<>());
        field(Container.class,"listeners").set(p.getInventory(),new ArrayList<>());
        Item stock=new Item(995,100);
        p.getBank().replace(stock,0,false);
        Object attempt=callback(p,0,true);
        answer(attempt,7);
        check("real BankContainer withdrawal and X",p.getBank().getAmount(995)==93 &&
            p.getInventory().getAmount(995)==7 && p.getBank().getLastAmountX()==7);
        answer(attempt,4);
        check("replay does not debit twice",p.getBank().getAmount(995)==93);
        answer(callback(p,0,false),3);
        check("deposit keeps previous withdraw X",p.getBank().getAmount(995)==96 &&
            p.getInventory().getAmount(995)==4 && p.getBank().getLastAmountX()==7);
        Object stale=callback(p,0,true);
        p.getBank().replace(new Item(995,96),0,false);
        answer(stale,2);
        check("replacement stack ignored",p.getBank().getAmount(995)==96 && p.getBank().getLastAmountX()==7);
        Object closed=callback(p,0,true);
        open(p,"opened",762);
        answer(closed,2);
        check("reopened bank invalidates old X",p.getBank().getAmount(995)==96);
        p.getBankPinManager().setUnlocked(false);
        answer(callback(p,0,true),1);
        check("PIN protects pending transfer",p.getBank().getAmount(995)==96);
        p.getBankPinManager().setUnlocked(true);
        answer(callback(p,0,true),"99999999999999");
        check("malformed X rejected",p.getBank().getAmount(995)==96);
        check("X only saved to withdrawing character",Integer.valueOf(7).equals(p.getAttribute(ServerV4.LAST_X))
            && other.getAttribute(ServerV4.LAST_X)==null && other.getBank().getLastAmountX()!=7);
        GameAttributes attrs=(GameAttributes)field(Entity.class,"attributes").get(p);
        check("only saved X is persistent",attrs.getSavedAttributes().contains("lw-v4-last-withdraw")
            && !attrs.getSavedAttributes().contains(ServerV4.SESSION));
        Class<?> iface=Class.forName("content.global.handlers.iface.bank.BankInterface");
        Object ui=iface.getDeclaredConstructor().newInstance();
        Method search=iface.getDeclaredMethod("lw4TransferSearch",Player.class); search.setAccessible(true);
        p.getBank().setTabIndex(3); p.setAttribute("bank:lasttab",1);
        search.invoke(ui,p);
        check("bank transfer preserves active tab",p.getBank().getTabIndex()==3);
        open(p,"opened",-1);
    }

    static void confirmation(Sample p)throws Exception {
        check("risk threshold uses stack value",!ServerV4.risky(99999) && ServerV4.risky(100000));
        Item item=new Item(995,100000);
        p.getInventory().replace(item,0,false);
        p.setAttribute("interact:option","drop");
        new Component(94).getDefinition().setType(core.game.component.InterfaceType.CHATBOX);
        p.getDetails().setSession(new core.net.IoSession(null,null,"offline"){
            @Override public void write(Object data){}
            @Override public void write(Object data,boolean immediately){}
            @Override public void write(){}
        });
        boolean handled=core.game.global.action.DropListener.Companion.drop(p,p.getInventory().get(0));
        check("valuable drop opens one classic warning",handled && p.getInterfaceManager().getChatbox().getId()==94
            && p.getDialogueInterpreter().getActions().size()==1 && p.getInventory().getAmount(995)==100000);
        open(p,"chatbox",-1);
        ServerV4.tick(p);
        check("closed warning unregistered",p.getDialogueInterpreter().getActions().isEmpty());
        AtomicInteger changes=new AtomicInteger();
        for(String mode:List.of("cancel","replace","quantity","close","wrong-box","logout","yes")){
            item.setAmount(100000); p.getInventory().replace(item,0,false);
            item=p.getInventory().get(0);
            open(p,"chatbox",94);
            p.getDialogueInterpreter().getActions().clear();
            ServerV4.guardDestroy(p,(who,child)->changes.incrementAndGet(),item);
            DialogueAction confirm=p.getDialogueInterpreter().getActions().get(0);
            switch(mode){
                case "replace":p.getInventory().replace(new Item(995,100000),0,false);break;
                case "quantity":item.setAmount(99999);break;
                case "close":open(p,"chatbox",94);break;
                case "logout":p.online=false;break;
            }
            int child=mode.equals("cancel")?4:3;
            Packet.ContinueOption reply=new Packet.ContinueOption(p,mode.equals("wrong-box")?95:94,child,0,132);
            ServerV4.reply(reply);
            open(p,"chatbox",-1);
            confirm.handle(p,child);confirm.handle(p,3);
            p.online=true;
            check("guarded native warning "+mode,changes.get()==(mode.equals("yes")?1:0));
        }
    }

    static void gestures(Sample p)throws Exception {
        check("map lease expires",ServerV4.intent(true,20,21,false)==0);
        p.getSkills().setLifepoints(10);
        p.getDialogueInterpreter().getActions().clear();
        ServerV4.command(p,"lwv4map");
        ServerV4.tick(p);
        check("unavailable animation is skipped",ServerV4.session(p).pose==null);
        ServerV4.command(p,"lwv4idle");ServerV4.tick(p);
        Map<Integer,AnimationDefinition> definitions=(Map<Integer,AnimationDefinition>)
            field(AnimationDefinition.class,"animDefs").get(null);
        AnimationDefinition gesture=new AnimationDefinition();gesture.durations=new int[]{50,50};
        definitions.put(857,gesture);definitions.put(855,gesture);
        ServerV4.command(p,"lwv4map");
        ServerV4.tick(p);
        Animation started=ServerV4.session(p).pose;
        check("start map thinking pose",started!=null && started.getId()==857);
        ServerV4.command(p,"lwv4map");ServerV4.tick(p);
        check("map refresh does not replay",ServerV4.session(p).pose==started);
        p.combat=true;ServerV4.tick(p);
        check("combat interruption releases pose",ServerV4.session(p).pose==null);
        p.combat=false;ServerV4.tick(p);
        check("no replay after interruption",ServerV4.session(p).pose==null);
        ServerV4.command(p,"lwv4idle");ServerV4.tick(p);
        open(p,"opened",620); p.setAttribute("shop-cont",true); ServerV4.tick(p);
        check("shop nod",ServerV4.session(p).pose!=null && ServerV4.session(p).pose.getId()==855);
        Animation other=new Animation(857);
        p.getAnimator().setAnimation(other);
        open(p,"opened",-1);ServerV4.tick(p);
        check("closing shop leaves new action alone",p.getAnimator().getAnimation()==other);
    }

    static void speech(Sample p, Sample other) {
        other.artificial=true;
        for(int n:List.of(79,80,81)){
            String wide="W".repeat(n);
            ChatMessage generated=new ChatMessage(other,wide,3,n);
            check("public and overhead bot limits "+n,generated.getText().length()<=80 &&
                generated.getNumChars()==generated.getText().length() &&
                generated.getText().equals(ServerV4.speech(other,wide)) &&
                (n<=80?wide.equals(generated.getText()):generated.getText().endsWith(".")));
        }
        String sentence="I'm at the north bank. "+"W".repeat(95);
        check("whole first sentence",ServerV4.speech(other,sentence).equals("I'm at the north bank."));
        check("human and system text unchanged",new ChatMessage(p,sentence,0,0).getText().equals(sentence)
            && ServerV4.speech(null,sentence).equals(sentence));
        check("artificial actors cannot opt in",ServerV4.command(other,"lwv4hello") && !ServerV4.optedIn(other));
        other.artificial=false;
    }
    // Read only the bundled V12.8 purse implementation from the local class file.
    // Neither register the economy nor evaluate its world startup or bot scripts.
    static String isolatedPouch(boolean menu) throws Exception {
        return localSource(menu?"menu":"purse");
    }
    static String localSource(String kind) throws Exception {
        String name="/core/game/system/command/sets/LocalEconomy.class";
        byte[] bytes;
        try(java.io.InputStream stream=OfflineChecks.class.getResourceAsStream(name)){
            bytes=stream.readAllBytes();
        }
        java.io.DataInputStream data=new java.io.DataInputStream(new java.io.ByteArrayInputStream(bytes));
        data.skipBytes(8);
        int size=data.readUnsignedShort();
        for(int i=1;i<size;i++){
            int tag=data.readUnsignedByte();
            switch(tag){
                case 1:
                    String text=data.readUTF();
                    if("reply".equals(kind)) {
                        int at=text.indexOf("function sendLine(r,t){");
                        if(at<0)break;
                        String helper=text.substring(at,text.indexOf("\n}",at)+2);
                        String replyHash=Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                            .digest(helper.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                        if(replyHash.equals("6oZ8x6n89O7fGxRt/rWJt/5sdo7NjNLOkkD8+PL08fQ="))return helper;
                        break;
                    }
                    if("menu".equals(kind)) {
                        int at=text.indexOf("function menu9(p,title,labels,chooseAction){");
                        if(at<0)break;
                        String helper=text.substring(at,text.indexOf("\n}",at)+2);
                        String menuHash=Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                            .digest(helper.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                        if(!menuHash.equals("mIwVX2VHWh2mUZ560CLUMlNACxFDPekr88CFH9fGUxM="))
                            throw new AssertionError("unexpected dialogue helper");
                        return helper;
                    }
                    int start=text.indexOf("var purse27=J(");
                    if(start<0)break;
                    int end=text.indexOf("purse27.handler=new Bridge()",start);
                    if(end<=start)throw new AssertionError("missing bridge");
                    String bridge=text.substring(start,end+"purse27.handler=new Bridge()".length())+"\n})();";
                    String hash=Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                        .digest(bridge.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                    if(!hash.equals("HJL3gqueR8FrEYdnrfcggvENsC427uBZaUV5NVBDM3I="))
                        throw new AssertionError("unexpected purse handler");
                    return bridge;
                case 5:case 6:data.skipBytes(8);i++;break;
                case 7:case 8:case 16:case 19:case 20:data.skipBytes(2);break;
                case 15:data.skipBytes(3);break;
                default:data.skipBytes(4);
            }
        }
        throw new AssertionError("missing local purse handler");
    }

    static javax.script.ScriptEngine loadEconomy() throws Exception {
        javax.script.ScriptEngine engine=new javax.script.ScriptEngineManager().getEngineByName("nashorn");
        String fixtures="var J=Java.type, cmd='core.game.system.command.', Item=J('core.game.node.item.Item');"
            +"var BH7=J('java.lang.String'), Duel=J('java.lang.Integer'), PC=J('java.lang.Short'), wild=false;"
            +"var wilderness6={isInZone:function(p){return wild}}, warF={get:function(){return {contains:function(){return false}}}},"
            +"rosters9={containsKey:function(){return false}},log=function(s){print(s)};\n";
        engine.eval(fixtures+isolatedPouch(false));
        return engine;
    }
    static void economy() throws Exception {
        Sample p=new Sample("Pocket");
        p.setLocation(Location.create(3000,3000,0));
        p.getSkills().setLifepoints(10);
        field(Container.class,"listeners").set(p.getInventory(),new ArrayList<>());
        p.getInventory().replace(new Item(995,1000),0,false);
        javax.script.ScriptEngine engine=loadEconomy();
        ServerV4.command(p,"lwv4hello");
        check("native pouch default",ServerV4.balance(p).equals("LWV4|P|0|OK|1"));
        check("native deposit",MoneyPouch.deposit(p,800)&&MoneyPouch.balance(p)==800&&p.getInventory().getAmount(995)==200);
        check("native withdraw",MoneyPouch.withdraw(p,300)&&MoneyPouch.balance(p)==500&&p.getInventory().getAmount(995)==500);
        String saved=MoneyPouch.snapshot(p);
        check("deposit and withdrawal history",saved.contains("Deposit")&&saved.contains("Withdrawal"));
        check("native unsupported withdrawal",!MoneyPouch.withdraw(p,600)&&saved.equals(MoneyPouch.snapshot(p)));
        check("automatic income",MoneyPouch.give(p,40,"income")&&MoneyPouch.balance(p)==540);
        check("native spending",MoneyPouch.take(p,10,"spend")&&MoneyPouch.balance(p)==530);
        check("toggle routes income to inventory",MoneyPouch.toggle(p)&&MoneyPouch.give(p,20,"income")
            &&MoneyPouch.balance(p)==530&&p.getInventory().getAmount(995)==520);
        ServerV4.tick(p);
        check("native display follows transfer",p.messages.get(p.messages.size()-1).equals("LWV4|P|530|OK|0"));
        p.combat=true;
        check("combat transfer blocked",!MoneyPouch.withdraw(p,20)&&ServerV4.balance(p).equals("LWV4|P|530|LOCK|0"));
        p.combat=false;
        engine.eval("wild=true;");
        check("Wilderness fixture blocks deposit",!MoneyPouch.deposit(p,10)&&ServerV4.balance(p).equals("LWV4|P|530|LOCK|0"));
        engine.eval("wild=false;");
        p.getBankPinManager().setPin("1234");p.getBankPinManager().setUnlocked(false);
        check("PIN blocks deposit",!MoneyPouch.deposit(p,10)&&ServerV4.balance(p).equals("LWV4|P|-1|PIN|0"));
        p.getBankPinManager().setUnlocked(true);
        Sample target=new Sample("Restored");
        MoneyPouch.restore(target,saved);
        check("snapshot restored to fresh fixture",MoneyPouch.balance(target)==500&&saved.equals(MoneyPouch.snapshot(target)));
        target.setLocation(Location.create(3000,3000,0));
        target.getSkills().setLifepoints(10);
        for(int i=0;i<target.getInventory().capacity();i++){
            initDefinition(400+i,"Filler");
            target.getInventory().replace(new Item(400+i,1),i,false);
        }
        check("full inventory rejects withdrawal",!MoneyPouch.withdraw(target,5)
            &&MoneyPouch.balance(target)==500&&target.getInventory().getAmount(995)==0);
        MoneyPouch.restore(p,"{\"v\":1,\"gp\":2147483647,\"collect\":false,\"log\":[]}");
        check("over cap blocked",!MoneyPouch.deposit(p,1)&&MoneyPouch.balance(p)==Integer.MAX_VALUE);
        p.setAttribute("money-pouch27","invalid");
        check("unreadable balance never becomes a fabricated zero",ServerV4.balance(p).equals("LWV4|P|-1|OFF|0"));
        MoneyPouch.handler=null;
    }
    public static void main(String[] args) {
        int code=1;
        try { run(); code=0; }
        catch(Throwable failure){failure.printStackTrace();}
        finally {
            finished=true;
            System.exit(code); // this standalone fixture process owns its logging threads
        }
    }
    static void run()throws Exception {
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        initDefinition(995,"Coins");
        Map<Integer,VarbitDefinition> definitions=(Map<Integer,VarbitDefinition>)field(VarbitDefinition.class,"MAPPING").get(null);
        definitions.put(7001,new VarbitDefinition(0,7001,0,0));
        definitions.put(4893,new VarbitDefinition(1,4893,0,3));
        Sample p=new Sample("SampleOne"), other=new Sample("SampleTwo");
        p.setLocation(Location.create(3000,3000,0));
        account(p,other);
        speech(p,other);
        bank(p,other);
        confirmation(p);
        gestures(p);
        ServerV4.logout(p);
        check("logout clears opt-in",!ServerV4.optedIn(p));
        p.getBank().updateLastAmountX(50);
        ServerV4.command(p,"lwv4hello");
        check("saved X loaded on opt-in",p.getBank().getLastAmountX()==7);
        economy();
        System.out.println("PASS "+count+" offline assertions");
    }
}
