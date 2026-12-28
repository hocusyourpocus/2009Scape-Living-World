import java.util.*;
import core.game.node.entity.Entity;
import core.game.node.entity.player.Player;
import core.game.node.entity.npc.NPC;
import core.game.bots.AIPlayer;
import content.minigame.blastfurnace.*;
/** Original private session-key handling for artificial players. Human account keys are unaffected. */
public final class BlastIdentity128 {
 public static int localBotKey128(Player p) {return p instanceof AIPlayer ? ~(((AIPlayer)p).getUid() & 0x3fffffff) : ~(0x40000000 | (p.getIndex() & 0x3fffffff));}
 public static BFPlayerState localBotState128(Player p, HashMap<Integer,BFPlayerState> states) {
  int key=localBotKey128(p); BFPlayerState old=states.get(key);
  if(old!=null && old.getPlayer()==p)return old;
  if(old!=null)localClearBelt128(old);
  BFPlayerState fresh=new BFPlayerState(p); states.put(key,fresh); return fresh;
 }
 public static void localClearBelt128(BFPlayerState state) {
  for(BFBeltOre ore:state.getOresOnBelt()){
   NPC npc=ore.getNpcInstance();if(npc!=null){npc.clear();ore.setNpcInstance(null);}
  }
 }
 public static void localPruneBots128(HashMap<Integer,BFPlayerState> states) {
  Iterator<Map.Entry<Integer,BFPlayerState>> it=states.entrySet().iterator();
  while(it.hasNext()) { Map.Entry<Integer,BFPlayerState> ent=it.next();
   if(ent.getKey()>=0)continue; BFPlayerState state=ent.getValue(); Player p=state.getPlayer();
   if(p.isArtificial() && (!p.isActive() || ent.getKey()!=localBotKey128(p))){localClearBelt128(state);it.remove();}
  }
 }
 public static void localBotLeave128(Entity e,boolean logout) {
  if(!(e instanceof Player))return;Player p=(Player)e;if(!p.isArtificial())return;
  BlastFurnace.Companion c=BlastFurnace.Companion;
  if(c.getPedaler()==p)c.setPedaler(null);if(c.getPumper()==p)c.setPumper(null);
  if(logout || !p.isActive()) {HashMap<Integer,BFPlayerState> states=c.getPlayerStates();int key=localBotKey128(p);BFPlayerState old=states.get(key);if(old!=null&&old.getPlayer()==p){localClearBelt128(old);states.remove(key);}}
 }
}
