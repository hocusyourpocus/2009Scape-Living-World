package rt4;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.io.File;
public final class V4Display{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("case "+n);}
 static void send(String v){
  int count=Chat.size;
  Chat.add(-1,0,JagString.of("LWV4|P|"+v),null,JagString.of(""));
  check(Chat.size==count);
 }
 public static void main(String[] args)throws Exception{
  SoftwareRaster.setSize(new int[1280*900],1280,900);
  client.gameState=30;PlayerList.self=new Player();PlayerList.self.username=JagString.of("Pilot");
  GlobalJsonConfig.instance=new GlobalJsonConfig();GlobalJsonConfig.instance.ip_address="127.0.0.1";
  V4.active=true;V4.paired=true;V4.expanded=true;V4.px=575;V4.py=70;
  for(long v:new long[]{0,2147483647L,2147483648L,99999999999999L,100000000000000L}){
   send(v+"|OK|1");check(V4.amount==v&&V4.auto&&"OK".equals(V4.state));check(V4Layer.shortGP(v).equals(Purse16.compact(v)));
   Mouse.lastMouseX=V4.px+8;Mouse.lastMouseY=V4.py+8;
   V4Layer.paint(765,503);
   if(v>=2147483648L)ImageIO.write(V4Layer.image.getSubimage(120,30,600,165),"png",new File(args[0]+"-minimap-"+v+".png"));
  }
  for(String text:new String[]{"-1|PIN|0","-1|LOCK|0","-1|OFF|0","100000000000001|OK|0","100|LOCK|1","pending","91|OK|7","01|OK|0"}){
   send(text);check(V4.amount<0&&!V4.auto);
  }
  send("77|OK|1");Player.worldId++;Purse16V4.observe();check(V4.amount<0&&!V4.auto&&V4.state.isEmpty());
  send("78|OK|1");check(V4.amount==78);
  PlayerList.self=new Player();PlayerList.self.username=JagString.of("Pilot");Purse16V4.observe();check(V4.amount<0);
  send("79|OK|1");check(V4.amount==79);
  V4.paired=false;send("77|OK|1");check(V4.amount<0);
  V4.paired=true;V4.active=false;send("77|OK|1");check(V4.amount<0);
  System.out.println("PASS "+args[0]+" "+n+" overlay checks.");
 }
}
