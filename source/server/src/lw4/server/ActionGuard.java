package lw4.server;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import content.global.skill.construction.*;
import content.global.skill.summoning.familiar.*;
import core.game.container.Container;
import core.game.dialogue.DialoguePlugin;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.world.map.Location;

/** Short-lived authority for the existing removal and dismissal dialogues only. */
public final class ActionGuard {
    private final ServerV4.Session session;
    private final Location origin;
    private final long created=System.nanoTime();
    private final AtomicBoolean consumed=new AtomicBoolean();
    private final BooleanSupplier matches;
    private ActionGuard(Player p,BooleanSupplier matches) {
        this.session=ServerV4.session(p);
        this.origin=Location.create(p.getLocation());
        this.matches=matches;
    }

    private static BooleanSupplier familiar(Player p){
        Familiar target=p.getFamiliarManager().getFamiliar();
        if(target==null||target.getOwner()!=p)return ()->false;
        BooleanSupplier exact=()->p.getFamiliarManager().getFamiliar()==target&&target.getOwner()==p;
        if(!(target instanceof BurdenBeast))return exact;
        Container cargo=((BurdenBeast)target).getContainer();
        int count=cargo.capacity();
        Item[] refs=new Item[count];
        int[] id=new int[count],amount=new int[count],charge=new int[count];
        for(int i=0;i<count;i++){
            Item item=refs[i]=cargo.get(i);
            if(item==null)continue;
            id[i]=item.getId();
            amount[i]=item.getAmount();
            charge[i]=item.getCharge();
        }
        return ()->{
            if(!exact.getAsBoolean()||((BurdenBeast)target).getContainer()!=cargo||cargo.capacity()!=count)return false;
            for(int i=0;i<count;i++){
                Item now=cargo.get(i);
                if(now!=refs[i]||(now!=null&&(id[i]!=now.getId()||amount[i]!=now.getAmount()||charge[i]!=now.getCharge())))return false;
            }
            return true;
        };
    }

    private static BooleanSupplier room(Player p,Object target,int plane,int[] pos){
        HouseManager house=p.getHouseManager();
        boolean building=house.isBuildingMode();
        Scenery furniture=target instanceof Scenery?(Scenery)target:null;
        Location at=furniture==null?null:Location.create(furniture.getLocation());
        int id=furniture==null?-1:furniture.getId();
        int floor=at==null?plane:(HouseManager.isInDungeon(p)?3:at.getZ());
        int x=at==null?pos[0]:at.getChunkX(),y=at==null?pos[1]:at.getChunkY();
        Room selected=house.getRooms()[floor][x][y];
        if(selected==null||(at==null&&selected!=target))return ()->false;
        Object orientation=selected.getRotation();
        Hotspot[] spots=selected.getHotspots().clone();
        int[] decoration=new int[spots.length];
        for(int i=0;i<spots.length;i++)if(spots[i]!=null)decoration[i]=spots[i].getDecorationIndex();
        return ()->{
            if(house!=p.getHouseManager()||house.isBuildingMode()!=building||house.getRooms()[floor][x][y]!=selected
                    ||orientation!=selected.getRotation())return false;
            if(at==null){
                if(pos[0]!=x||pos[1]!=y)return false;
            }else if(!at.equals(furniture.getLocation())||furniture.getId()!=id
                    ||floor!=(HouseManager.isInDungeon(p)?3:at.getZ()))return false;
            Hotspot[] now=selected.getHotspots();
            if(now.length!=spots.length)return false;
            for(int i=0;i<now.length;i++)if(now[i]!=spots[i]||(now[i]!=null&&now[i].getDecorationIndex()!=decoration[i]))return false;
            return true;
        };
    }

    public static Object capture(boolean opened,DialoguePlugin plugin,Object target,int floor,int[] pos){
        Player p=plugin.getPlayer();
        if(!ServerV4.optedIn(p))return null;
        if(!opened)return Boolean.FALSE;
        try{
            return new ActionGuard(p,target==null&&pos==null?familiar(p):room(p,target,floor,pos));
        }catch(RuntimeException incomplete){return Boolean.FALSE;}
    }

    public static boolean allow(Object token,DialoguePlugin plugin,int button){
        Player p=plugin.getPlayer();
        if(token==null&&!ServerV4.optedIn(p))return true;
        if(p==null||p.getDialogueInterpreter().getDialogue()!=plugin)return false;
        if(token instanceof ActionGuard){
            ActionGuard guard=(ActionGuard)token;
            if(guard.consumed.compareAndSet(false,true)){
                if(button==2)return true;
                if(button==1&&p.isActive()&&guard.session==ServerV4.session(p)&&guard.origin.equals(p.getLocation())
                        &&System.nanoTime()-guard.created<ServerV4.REQUEST_LEASE){
                    try{if(guard.matches.getAsBoolean())return true;}
                    catch(RuntimeException incomplete){/* A changed target is never permission to act. */}
                }
            }
        }
        plugin.end();
        return false;
    }
}
