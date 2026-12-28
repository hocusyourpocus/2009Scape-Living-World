package rt4;
import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.nio.charset.StandardCharsets;

/** Exercise the actual F6 key handler and native outbound game command buffer with no socket. */
public final class PairCheck{
 static int n;
 static void check(boolean x){n++;if(!x)throw new AssertionError("case "+n);}
 static String command(){
  Packet p=Protocol.outboundBuffer;
  check(p.offset>=3&&p.data[p.offset-1]==0&&(p.data[1]&255)==p.offset-2);
  String s=new String(p.data,2,p.offset-3,StandardCharsets.US_ASCII);p.offset=0;return s;
 }
 public static void main(String[] a){
  boolean enabled=a[0].equals("enabled");
  check(Purse16.paired()==enabled);
  client.gameState=30;PlayerList.self=new Player();PlayerList.self.username=JagString.of("Probe");
  GlobalJsonConfig.instance=new GlobalJsonConfig();GlobalJsonConfig.instance.ip_address="127.0.0.1";
  Protocol.outboundBuffer.setKey(new int[4]);
  KeyEvent e=new KeyEvent(new Canvas(),KeyEvent.KEY_PRESSED,0,0,KeyEvent.VK_F6,KeyEvent.CHAR_UNDEFINED);
  check(Purse16.key(e));Purse16.frame();
  if(enabled){
   String q=command();
   check(q.matches("gp16 [0-9]{8}"));
   String nonce=q.substring(5);
   Chat.add(-1,0,JagString.of("LW16|P|100000000000000|100000000000000|OK|"+nonce),null,JagString.of(""));
   Purse16.Session s=Purse16.current;
   check(s.gp==Purse16.CAP);
   check(Purse16.post(s,new Purse16.Transfer(false,"2147483647",s),System.nanoTime()));
   Purse16.frame();check(command().equals(q+" withdraw 2147483647 100000000000000"));
   Chat.add(-1,0,JagString.of("LW16|P|99997852516353|100000000000000|OK|"+nonce),null,JagString.of(""));
   check(s.gp==99997852516353L);Purse16.reset();
  }
  check(Purse16.current==null&&Protocol.outboundBuffer.offset==0);
  System.out.println("PASS "+n+" F6 integration checks with "+a[0]+" server");
 }
}