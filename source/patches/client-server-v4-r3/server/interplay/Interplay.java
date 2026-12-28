import core.game.bots.AIPlayer;
import content.global.skill.construction.*;
import core.game.bots.ScriptAPI;
import core.game.container.Container;
import core.game.interaction.IntType;
import core.game.interaction.InteractionListeners;
import core.game.interaction.Option;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.request.trade.TradeModule;
import core.game.node.item.Item;
import core.game.shops.Shop;
import core.game.shops.Shops;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.repository.Repository;
import java.nio.file.*;
import java.util.*;
import kotlin.jvm.functions.Function2;

/** Disposable, loopback rig only. Compile next to Host.java, outside the server jar.
 * Call poll() in the Host loop. Atomically rename a single command to ../interplay.in.
 * Syntax: VERB TESTPLAYER [RIDGE_NAME [ARG1 ARG2]]. No background thread.
 * No offers, approvals, chat hooks, changes to balances or AI profiles on behalf of the bot.
 */
public final class Interplay {
    private static final Path IN=Path.of("../interplay.in");
    private static void log(String msg) {System.out.println("INTERPLAY "+GameWorld.getTicks()+" "+msg);}
    private static void require(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
    public static void poll() {
        if(!Files.isRegularFile(IN, LinkOption.NOFOLLOW_LINKS))return;
        try {
            require(Files.readString(Path.of("../isolated.txt")).trim().equals("loopback only")
                && Files.isRegularFile(Path.of("../Host.java")),"disposable loopback host only");
            require(Files.size(IN)<160,"one short line expected");
            String line=Files.readString(IN).trim();
            Files.delete(IN);
            if(!line.matches("[a-zA-Z0-9 -]+")){log("bad command");return;}
            GameWorld.getPulser().submit(new Pulse(1) {
                public boolean pulse(){
                    try {log(line);runCase(line.split(" +"));}
                    catch(Exception e){log("REFUSED "+e);}
                    return true;
                }
            });
        } catch(Exception e){log("input "+e);}
    }
    private static TradeModule trade(Player p){return (TradeModule)p.getExtension(TradeModule.class);}
    private static String bag(Container c){
        Map<Integer,Integer> amounts=new TreeMap<>();
        for(Item x:c.toArray())if(x!=null)amounts.merge(x.getId(),x.getAmount(),Integer::sum);
        return amounts.toString();
    }
    private static void report(Player p) {
        TradeModule t=trade(p);
        log(p.getUsername()+" at "+p.getLocation()+" bag="+bag(p.getInventory())
            +(t==null?" no-trade":" with="+t.getTarget().getUsername()+" stage="+t.getStage()+
               " accepted="+t.isAccepted()+" offer="+bag(t.getContainer())));
    }
    private static boolean free(Player b) {
        return trade(b)==null&&!b.inCombat()&&!b.isTeleporting()&&b.getProperties().getTeleportLocation()==null
            &&!b.getInterfaceManager().isOpened()&&!b.getLocks().isInteractionLocked()&&b.getSkills().getLifepoints()>0;
    }
    private static int num(String s,int min,int max){
        int value=Integer.parseInt(s);require(value>=min&&value<=max,"numerical range");return value;
    }
    private static void place(Player p,Player b,int dx,int dy) {
        require(free(b),"resident busy");
        b.getWalkingQueue().reset();
        b.getProperties().setTeleportLocation(p.getLocation().transform(dx,dy,0));
    }
    private static void say(Player b,String text){
        new ScriptAPI(b).sendChat(text);
        log(b.getUsername()+" "+b.getLocation()+" says "+text);
    }
    @SuppressWarnings({"unchecked","rawtypes"})
    private static void runCase(String[] a) {
        String op=a[0],human=a[1].toLowerCase(Locale.ROOT);
        require(human.matches("sable|river|angler|farley|grove|moss|lock|reed|oak|brook|dale|wren"),"test player");
        Player p=null;Map<String,Player> pool=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(Player x:Repository.getPlayers())if(x!=null&&x.isActive()){
            if(!x.isArtificial()&&human.equalsIgnoreCase(x.getUsername()))p=x;
            if(x instanceof AIPlayer&&x.isArtificial()&&x.getUsername()!=null&&x.getUsername().matches("(?i)ridge[0-9]+")
               &&AIPlayer.get(((AIPlayer)x).getUid())==x)pool.put(x.getUsername(),x);
        }
        require(p!=null&&pool.size()>0&&pool.size()<=48,"test client and small Ridge cohort required");
        if(op.equals("list")){report(p);for(Player b:pool.values())report(b);return;}
        if(op.equals("gather")||op.equals("lines")){
            int n=0;
            for(Player b:pool.values()){
                if(!free(b))continue;
                if(op.equals("gather"))place(p,b,n%3-1,n<3?1:n<6?-1:n==6?2:-2);
                else{
                    if(!p.getLocation().withinDistance(b.getLocation(),8))continue;
                    say(b,"Bank queue "+(n+1)+". I have "+(21+n)+" logs.");
                }
                if(++n==8)break;
            }
            if(op.equals("lines"))p.getPacketDispatch().sendMessage(
                "Warning: Always check both trade screens carefully. Confirm the amount and item before agreeing. Check 7319.");
            log(op+" count="+n);return;
        }
        Player b=pool.get(a[2]);require(b!=null,"named active Ridge test resident required");
        if(op.equals("houseleave")){HouseManager.leave(p);return;}
        if(op.equals("own")||op.equals("visit")||op.equals("checkhome")){
            Player owner=op.equals("own")?p:b;
            if(op.equals("checkhome")){
                HouseManager h=HouseRoomChecks.currentHouse(p);
                require(h!=null && h.isInHouse(p),"no current house");
                log("Home "+(h==p.getHouseManager()?"own":h==b.getHouseManager()?"other":"unexpected")+" location "+p.getLocation()+" region "+h.getHouseRegion().getId()+" rooms "+h.getRoomAmount());
                return;
            }
            HouseManager h=owner.getHouseManager();
            if(!h.hasHouse()){
                h.createNewHouseAt(HouseLocation.RIMMINGTON);
                if(owner!=p){
                    h.redecorate(HousingStyle.FANCY_STONE);
                    h.getRooms()[0][4][4]=Room.create(owner,RoomProperties.PARLOUR);
                }
            }
            if(owner==p)h.enter(p,false);
            else {
                if(!h.isLoaded())h.construct();
                require(!h.isBuildingMode()&&!h.isLocked()&&h.isLoaded(),"host");
                p.setAttribute("con:portal",h.getLocation().getPortalId());
                HouseRoomChecks.admit(p,b);
            }
            return;
        }
        if(op.equals("inspect")){report(p);report(b);return;}
        if(op.equals("place")){place(p,b,num(a[3],-8,8),num(a[4],-8,8));return;}
        require(p.getLocation().withinDistance(b.getLocation(),10),"out of local view");
        if(op.equals("wide")){
            int n=num(a[3],1,70);
            say(b,"Code "+"W".repeat(n)+" 731.");return;
        }
        if(op.equals("sentence")){
            say(b,"We will wait by the west bank. Meet us near the willow trees before we leave.");return;
        }
        if(op.equals("long")){
            say(b,"I caught a swordfish! I'm taking the long way back to the bank because I still need a few more logs for the fire.");
            return;
        }
        if(op.equals("shop")){
            require(free(b)&&!b.getAnimator().isAnimating()&&!b.getWalkingQueue().hasPath()
                &&!b.getWalkingQueue().isMoving()&&!b.getPulseManager().hasPulseRunning(),"need idle resident");
            Shop s=(Shop)Shops.getShopsById().get(2);require(s!=null,"Edgeville General Store missing");
            s.openFor(b);
            require(b.getInterfaceManager().hasMainComponent(620),"shop was not opened");
            log("real shop 620, transient event="+(b.getAttribute("lw4:shop-event")!=null));
            b.getInterfaceManager().close();return;
        }
        require(p.getLocation().withinDistance(b.getLocation(),2),"stand beside trader");
        if(op.equals("trade")){
            require(free(p)&&free(b),"both actors must be free");
            String key=Option._P_TRADE.getName().toLowerCase(Locale.ROOT);
            Function2 listener=InteractionListeners.get(-1,IntType.PLAYER.ordinal(),key);
            require(listener!=null,"resident trade listener missing");
            listener.invoke(p,b);
        }else if(op.equals("offer")){
            TradeModule t=trade(p);
            require(t!=null&&t.getTarget()==b&&t.getStage()==0&&!t.isAccepted(),"no matching first stage");
            int id=num(a[3],1,65535),n=num(a[4],1,100000);
            int slot=p.getInventory().getSlot(new Item(id));
            require(slot>=0&&p.getInventory().getAmount(id)>=n&&t.getContainer().getAmount(id)==0,"check offer");
            t.getContainer().offer(slot,n);
        }else throw new IllegalArgumentException("unknown command");
        report(p);report(b);
    }
}
