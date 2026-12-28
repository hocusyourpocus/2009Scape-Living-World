package rt4;

/** Keep the original opt-in channel. The authorizing server only supplies pouch GP. */
public final class Purse16V4 {
 private Purse16V4(){}
 static String lastOwner="";
 static Player lastActor;
 public static void clear(){
  V4.amount=-1;V4.auto=false;V4.state="";V4.coin=null;
  V4.nextHello=0;V4.retries=0;lastOwner="";lastActor=null;
 }
 public static void observe(){
  if(!lastOwner.isEmpty()&&(lastActor!=PlayerList.self||!lastOwner.equals(Purse16.who())))clear();
 }
 public static boolean packet(int type,JagString text,JagString sender){
  if(type!=0||text==null||sender!=null&&sender.length()!=0)return false;
  String message=text.toString();
  if(!message.startsWith("LWV4|P|"))return false;
  V4.amount=-1;V4.state="";V4.auto=false;
  if(!V4.active||!V4.paired||Purse16.who().isEmpty()){Purse16.invalidate(-1);return true;}
  lastOwner=Purse16.who();lastActor=PlayerList.self;
  String[] tokens=message.split("\\|",-1);
  if(tokens.length!=5||!tokens[3].matches("OK|LOCK|OFF|PIN")||!tokens[4].matches("[01]")){
   Purse16.invalidate(-1);return true;
  }
  long amount=Purse16.pouch(tokens[2],tokens[3],tokens[4]);
  if(amount>=0){
   V4.amount=amount;V4.auto=tokens[4].equals("1");V4.state="OK";
  }else if(!tokens[3].equals("OK")){
   V4.state=tokens[3];
  }
  return true;
 }
}
