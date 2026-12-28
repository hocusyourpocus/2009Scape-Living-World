package lw4.server;
import core.game.node.entity.player.Player;
import core.game.system.MoneyPouch;

/** Existing V4 owner update. No spendable total, bank or loose coins in the label. */
public final class Balance16 {
 private Balance16(){}
 public static String packet(long gp,String status,boolean collect){
  if("PIN".equals(status))return "LWV4|P|-1|PIN|0";
  if("LOCK".equals(status))return "LWV4|P|-1|LOCK|0";
  if(!"OK".equals(status)||gp<0||gp>100000000000000L)return "LWV4|P|-1|OFF|0";
  return "LWV4|P|"+gp+"|OK|"+(collect?'1':'0');
 }
 public static String balance(Player player){
  synchronized(MoneyPouch.class){
   if(player==null||player.isArtificial()||MoneyPouch.handler==null)return packet(-1,"OFF",false);
   if(!player.getBankPinManager().isUnlocked())return packet(-1,"PIN",false);
   if(MoneyPouch.balanceLong(player)<0)return packet(-1,"OFF",false);
   if(!MoneyPouch.enabled(player)||player.getLocks().isInteractionLocked())return packet(-1,"LOCK",false);
   return packet(MoneyPouch.balanceLong(player),"OK",MoneyPouch.auto(player));
  }
 }
}
