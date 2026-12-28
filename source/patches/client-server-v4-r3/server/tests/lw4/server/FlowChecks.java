package lw4.server;

import static lw4.server.OfflineChecks.*;
import core.cache.def.impl.*;
import core.game.bots.ScriptAPI;
import core.game.component.Component;
import core.game.container.Container;
import core.game.dialogue.DialogueAction;
import core.game.node.entity.impl.Animator;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.login.*;
import core.game.node.item.Item;
import core.game.system.MoneyPouch;
import core.game.world.map.Location;
import core.game.world.update.flag.context.*;
import java.lang.reflect.Method;
import java.util.*;
import org.json.simple.*;

/** Extra flow fixtures for D and F. Native menu actions, save codecs and masks in memory. */
@SuppressWarnings({"deprecation","unchecked"})
public final class FlowChecks {
    static Sample sample(String name)throws Exception{
        Sample p=new Sample(name);
        p.setLocation(Location.create(3000,3000,0));
        p.getSkills().setLifepoints(10);
        field(Container.class,"listeners").set(p.getBank(),new ArrayList<>());
        field(Container.class,"listeners").set(p.getInventory(),new ArrayList<>());
        return p;
    }
    public static void box(Player p,int count)throws Exception{open((Sample)p,"chatbox",count==5?230:228);}
    static DialogueAction next(Sample p)throws Exception {
        List<DialogueAction> steps=p.getDialogueInterpreter().getActions();
        if(steps.size()!=1)throw new AssertionError("expected one choice, got "+steps.size()+" "+p.messages);
        open(p,"chatbox",-1);
        return steps.remove(0);
    }
    static void pouch(Sample p)throws Exception {
        var engine=loadEconomy();
        // The local transfer and once-only dialogue closures are original. Their display
        // adapter supplies in-memory component identities instead of network output.
        engine.eval("var step5=0,GW=J('core.game.world.GameWorld'),ctx={},ctx6=function(p){return ctx;},"
            +"API6={sendDialogueOptions:function(p,title,labels){J('lw4.server.FlowChecks').box(p,labels.length)}};"
            +"function err2(label,e){throw e;}\n"+isolatedPouch(true));
        p.getInventory().replace(new Item(995,1000),0,false);
        ServerV4.command(p,"lwv4hello");
        MoneyPouch.open(p);
        DialogueAction start=next(p);start.handle(p,2);start.handle(p,2);
        DialogueAction pay=next(p);pay.handle(p,2);pay.handle(p,2);
        check("D05 menu and transfer each settle once",MoneyPouch.balance(p)==1000&&p.getInventory().getAmount(995)==0);
        MoneyPouch.open(p);next(p).handle(p,3);
        DialogueAction stale=next(p);
        p.getInventory().replace(new Item(995,10),0,false);
        stale.handle(p,2);
        check("D05 changed inventory cancels pending withdrawal",MoneyPouch.balance(p)==1000&&p.getInventory().getAmount(995)==10);
        MoneyPouch.open(p);next(p).handle(p,3);
        DialogueAction expired=next(p);
        engine.eval("step5=200");
        expired.handle(p,2);
        check("D05 expired native confirmation moves no coins",MoneyPouch.balance(p)==1000&&p.getInventory().getAmount(995)==10);
        MoneyPouch.open(p);next(p).handle(p,3);
        DialogueAction interrupted=next(p);
        p.online=false;
        interrupted.handle(p,2);p.online=true;
        check("D05 disconnected owner cannot complete request",MoneyPouch.balance(p)==1000&&p.getInventory().getAmount(995)==10);
        p.setAttribute("state:death",true);
        check("D04 death flag blocks movement of GP",!MoneyPouch.withdraw(p,1)&&!MoneyPouch.deposit(p,1));
        p.removeAttribute("state:death");
        check("D02 transfer resumes",MoneyPouch.withdraw(p,200)&&MoneyPouch.balance(p)==800&&p.getInventory().getAmount(995)==210);
    }
    static void bankMenus(Sample p)throws Exception{
        Map<Integer,VarbitDefinition> bits=(Map<Integer,VarbitDefinition>)field(VarbitDefinition.class,"MAPPING").get(null);
        bits.put(7001,new VarbitDefinition(0,7001,0,0));
        bits.put(4893,new VarbitDefinition(1,4893,0,3));
        open(p,"opened",762);
        Object screen=Class.forName("content.global.handlers.iface.bank.BankInterface").getDeclaredConstructor().newInstance();
        Method withdraw=screen.getClass().getDeclaredMethod("handleBankMenu",Player.class,Component.class,int.class,int.class,int.class,int.class);
        Method deposit=screen.getClass().getDeclaredMethod("handleInventoryMenu",Player.class,Component.class,int.class,int.class,int.class,int.class);
        withdraw.setAccessible(true);deposit.setAccessible(true);
        Component bank=p.getInterfaceManager().getOpened();
        p.getBank().replace(new Item(995,20),0,false);
        p.getBank().setTabIndex(3);
        p.setAttribute("bank:lasttab",1);
        Object input=callback(p,0,true);
        check("D10 opening amount prompt moves nothing",p.getBank().getAmount(995)==20);
        answer(input,7);
        withdraw.invoke(screen,p,bank,199,0,0,995);
        check("D10 explicit native repeat-X action",p.getInventory().getAmount(995)==224&&p.getBank().getAmount(995)==6);
        deposit.invoke(screen,p,new Component(763),155,0,0,995);
        check("D09 native withdrawal and deposit preserve active tab",p.getBank().getTabIndex()==3&&
              p.getInventory().getAmount(995)==223&&p.getBank().getAmount(995)==7);
        answer(callback(p,0,true),50);
        check("D11 requested X larger than stock respects available quantity",p.getBank().getAmount(995)==0&&
              p.getInventory().getAmount(995)==230&&p.getBank().getLastAmountX()==50);
        answer(callback(p,0,true),3);
        check("D11 empty result does not replace X",p.getBank().getLastAmountX()==50);
        p.getBank().replace(new Item(995,20),0,false);
        answer(callback(p,0,true),4);
        open(p,"opened",-1);
    }
    static void saveLoad(Sample p)throws Exception{
        JSONObject persisted=new JSONObject();
        new PlayerSaver(p).saveAttributes(persisted);
        String text=persisted.toJSONString();
        Sample fresh=sample("Restored");
        PlayerSaveParser parser=new PlayerSaveParser(fresh);
        parser.setSaveFile((JSONObject)JSONValue.parse(text));parser.parseAttributes();
        check("D12 owner session not serialized",!text.contains("lw4:session")&&!ServerV4.optedIn(fresh));
        ServerV4.command(fresh,"lwv4hello");
        check("D12 native JSON round-trip restores X on new Player",fresh.getBank().getLastAmountX()==4);
        check("D02 native JSON round-trip restores pouch and history",
            MoneyPouch.snapshot(fresh).equals(MoneyPouch.snapshot(p))&&MoneyPouch.balance(fresh)==800);
        check("D01 owner receives restored amount",fresh.messages.contains("LWV4|P|800|OK|1"));
        ServerV4.logout(fresh);
        MoneyPouch.handler=null;
    }
    static void poses()throws Exception{
        Sample p=sample("Pose");
        ServerV4.command(p,"lwv4hello");
        Map<Integer,AnimationDefinition> definitions=(Map<Integer,AnimationDefinition>)
            field(AnimationDefinition.class,"animDefs").get(null);
        AnimationDefinition def=new AnimationDefinition();def.durations=new int[]{60,60};
        definitions.put(857,def);definitions.put(855,def);
        for(String mode:List.of("walking","teleporting","destination","timeout","close","logout")){
            ServerV4.command(p,"lwv4map");ServerV4.tick(p);
            Animation active=ServerV4.session(p).pose;
            if(active==null)throw new AssertionError("gesture did not start "+mode);
            switch(mode){
                case "walking":field(p.getWalkingQueue().getClass(),"walkDir").setInt(p.getWalkingQueue(),1);break;
                case "teleporting":p.getProperties().setTeleporting(true);break;
                case "destination":p.getProperties().setTeleportLocation(Location.create(3010,3010,0));break;
                case "timeout":ServerV4.session(p).mapExpires=System.nanoTime()-1;break;
                case "close":ServerV4.command(p,"lwv4idle");break;
                case "logout":ServerV4.logout(p);break;
            }
            ServerV4.tick(p);
            check("F02 map interrupted by "+mode,p.getAnimator().getAnimation()!=active);
            if(!ServerV4.optedIn(p))ServerV4.command(p,"lwv4hello");
            ServerV4.command(p,"lwv4idle");ServerV4.tick(p);
            field(p.getWalkingQueue().getClass(),"walkDir").setInt(p.getWalkingQueue(),-1);
            p.getProperties().setTeleporting(false);p.getProperties().setTeleportLocation(null);
        }
        Animation skill=new Animation(855,Animator.Priority.HIGH);
        p.animate(skill);
        ServerV4.command(p,"lwv4map");ServerV4.tick(p);
        ServerV4.command(p,"lwv4idle");ServerV4.tick(p);
        check("F02 ongoing high-priority activity untouched",p.getAnimator().getAnimation()==skill);
    }
    static void publicMasks()throws Exception{
        Sample actor=sample("Speech");
        actor.artificial=true;
        var engine=new javax.script.ScriptEngineManager().getEngineByName("nashorn");
        engine.put("actor",actor);
        engine.eval("var ScriptAPI=Java.type('core.game.bots.ScriptAPI'), AI={get:function(i){return actor}},"
            +"GW=Java.type('core.game.world.GameWorld'), spoken={},lastSpeak=0,responses=0;\n"+localSource("reply"));
        for(int n:List.of(79,80,81,120)){
            actor.getUpdateMasks().reset();
            String line="I am fishing by the bank. ";
            line+="W".repeat(n-line.length());
            if(n==120)line="I caught a swordfish! I'm taking the long way back to the bank because I still need a few more logs for the fire.";
            engine.put("reply",line);
            engine.eval("sendLine({b:actor,name:'fixture'},reply)");
            Object[] masks=(Object[])field(actor.getUpdateMasks().getClass(),"elements").get(actor.getUpdateMasks());
            String forced=null,publicText=null;
            for(Object entry:masks)if(entry!=null){
                Object data=field(entry.getClass(),"context").get(entry);
                if(data instanceof String)forced=(String)data;
                if(data instanceof ChatMessage)publicText=((ChatMessage)data).getText();
            }
            check("F07 original sendLine wrapper and public/forced masks "+line.length(),
                (n<=80?line:n==120?"I caught a swordfish!":"I am fishing by the bank.").equals(publicText)
                &&publicText.equals(forced));
        }
        check("F07 exactly one response per input",((Number)engine.get("responses")).intValue()==4);
    }
    public static void main(String[] args) {
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new Offline());
        int code=1;
        try {
            initDefinition(995,"Coins");
            Sample p=sample("Ledger");
            pouch(p);bankMenus(p);saveLoad(p);poses();publicMasks();
            System.out.println("PASS "+OfflineChecks.count+" flow assertions");code=0;
        }catch(Throwable failure){failure.printStackTrace();}
        finally{OfflineChecks.finished=true;System.exit(code);}
    }
}
