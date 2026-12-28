package rt4;
import javax.swing.*;
import java.awt.Graphics2D;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import static rt4.Purse16.*;
public final class ClientChecks {
 static int n;
 static String version;
 static void check(boolean b,String label){n++;if(!b)throw new AssertionError(label);}
 static void fails(Runnable r,String label){try{r.run();}catch(IllegalArgumentException ex){check(true,label);return;}throw new AssertionError(label);}
 static Session open(){reset();Session s=new Session(who(),PlayerList.self,++sequence);current=s;return s;}
 static String query(Session s){
  s.received=0;String request=request(s,System.nanoTime());
  check(request!=null&&request.matches("::gp16 [0-9]{8}"),"private query");return ""+s.nonce;
 }
 static void deliver(String payload){
  int before=Chat.size;
  Chat.add(-1,0,JagString.of(payload),null,JagString.of(""));
  check(Chat.size==before,"did not leak to visible chat");
 }
 static void send(Session s,long balance,long total){
  String nonce=query(s);deliver("LW16|P|"+balance+"|"+total+"|OK|"+nonce);
  check(s.gp==balance&&s.state.equals("OK"),"pouch only "+balance);
 }
 static void layout(Container c){c.doLayout();for(java.awt.Component v:c.getComponents())if(v instanceof Container)layout((Container)v);}
 static void paint(Panel p,String name,int w,int h)throws Exception{
  p.refresh();p.setSize(w,h);layout(p);
  for(JLabel l:new JLabel[]{p.heading,p.shortValue,p.balance,p.caption,p.preview}){
   check(l.getFontMetrics(l.getFont()).stringWidth(l.getText())<=l.getWidth(),name+" label clipped "+l.getText());
   check(l.getHeight()>=l.getFontMetrics(l.getFont()).getHeight(),"label height");
  }
  BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();
  p.printAll(g);g.dispose();ImageIO.write(img,"png",new File(version+"-"+name+".png"));
 }
 static void test()throws Exception{
  client.gameState=30;PlayerList.self=new Player();PlayerList.self.username=JagString.of("Pilot");
  GlobalJsonConfig.instance=new GlobalJsonConfig();
  GlobalJsonConfig.instance.ip_address="127.0.0.1";
  check(!who().isEmpty(),"local identity");Session s=open();
  for(String bad:new String[]{"","0","00"," 5","5 ","-1","+1","001","1.1","100T","999E8","100,000","100000000000001","2147483647321000","9223372036854775807","5\n"}){
   fails(()->parse(bad,false),"rejected "+bad);
  }
  check(parse("100000000000000",false)==CAP,"exact cap amount");
  check(compact(CAP).equals("100T"),"compact cap");
  check(exact(CAP).equals("100,000,000,000,000 GP"),"exact cap");
  for(long gp:new long[]{0,1,2147483647L,2147483648L,99999999999999L,CAP})check(parse(""+gp,true)==gp,"roundtrip");
  for(long gp=CAP-10000;gp<CAP;gp++)if(compact(gp).equals("100T"))throw new AssertionError("lower value rounded up");
  check(true,"no cap rounding in last 10,000 values");
  check(compact(CAP-1).equals("99.9T"),"cap predecessor");check(compact(2147483648L).equals("2.1B"),"billion");
  String q=query(s);
  deliver("LW16|P|17|19|OK|00000000");
  check(s.gp==-1&&s.outstanding,"unexpected nonce ignored");
  String message="LW16|P|17|19|OK|"+q;
  check(!packet(0,JagString.of(message),JagString.of("a"))&&!packet(2,JagString.of(message),null),"wrong sender or type");
  check(s.gp==-1,"wrong sender had no effect");
  deliver(message);check(s.gp==17,"current pouch");
  deliver("LW16|P|44|44|OK|"+q);check(s.gp==17,"duplicate ignored");
  for(String x:new String[]{"0|1|PIN","2|-1|OFF","5|4|OK","100000000000001|100000000000001|OK","002|4|OK","-1|4|OK","4|5|bad"}){
   deliver("LW16|P|"+x+"|"+query(s));check(s.gp==-1,"invalid masked "+x);
  }
  final Session first=s;send(s,CAP-100,CAP);
  Transfer deposit=new Transfer(true,"100",s);check(deposit.after==CAP,"deposit preview");
  fails(()->new Transfer(true,"101",first),"capacity");
  fails(()->new Transfer(false,"2147483648",first),"physical limit");
  fails(()->new Transfer(false,"100000000000000",first),"full amount rejected for inventory");
  send(s,24,30);
  check(!post(s,deposit,System.nanoTime()),"stale transfer rejected");
  fails(()->new Transfer(false,"25",first),"short balance");
  Transfer take=new Transfer(false,"23",s);int nonce=s.nonce;
  check(post(s,take,System.nanoTime())&&!post(s,take,System.nanoTime()),"double submit blocked");
  check(("::gp16 "+nonce+" withdraw 23 24").equals(request(s,System.nanoTime())),"exact request");
  check(s.gp==-1,"no speculative update");deliver("LW16|P|1|30|OK|"+nonce);check(s.gp==1,"authoritative transfer result");
  check(!post(s,take,System.nanoTime()),"nonce exhausted");
  send(s,2147483648L,CAP);
  final Panel p=new Panel(s);
  paint(p,"billion",554,354);
  check(p.balance.getText().equals("2,147,483,648 GP"),"display respects separate stores");
  send(s,CAP-1,CAP);paint(p,"near",650,395);
  p.field.setText("1");p.approve.doClick(0);paint(p,"deposit",554,354);
  check(p.preview.getText().contains("100,000,000,000,000 GP"),"exact review");
  send(s,CAP,CAP);paint(p,"cap",554,354);check(p.review==null,"withdraw stale proposal");
  p.direction.setSelectedIndex(1);p.field.setText("2147483647");p.approve.doClick(0);
  check(p.preview.getText().contains("2,147,483,647 GP")&&p.preview.getText().contains("99,997,852,516,353 GP"),"exact withdrawal");
  paint(p,"withdraw",554,354);
  for(String m:new String[]{"PIN","LOCK","OFF"}){
   deliver("LW16|P|-1|-1|"+m+"|"+query(s));p.refresh();
   check(s.gp<0&&!p.approve.isEnabled()&&!p.field.isVisible()&&p.review==null,"blocked "+m);
   if(m.equals("PIN"))paint(p,"pin",554,354);
   send(s,20,30);p.refresh();check(p.balance.getText().equals("20 GP")&&!p.caption.getText().contains("PIN"),"fresh unlock");
  }
  s.asked=System.nanoTime()-6*SECOND;s.outstanding=true;
  deliver("LW16|P|72|72|OK|"+s.nonce);check(s.gp==-1,"expired packet");
  send(s,15,40);String prior=query(s);Player.worldId++;frame();check(current==null&&s.gp==-1,"world switch clears inspector");
  s=open();send(s,40,40);deliver("LW16|P|72|72|OK|"+prior);check(s.gp==40,"old session ignored");
  PlayerList.self=new Player();PlayerList.self.username=JagString.of("Pilot");frame();
  check(current==null&&s.gp==-1,"replacement actor");
  s=open();send(s,24,24);reset();check(current==null&&s.gp==-1,"logout reset");
  s=open();send(s,42,42);check(s.gp==42,"reconnect");
  GlobalJsonConfig.instance.ip_address="game.invalid";frame();check(current==null&&s.gp==-1&&who().isEmpty(),"unknown host");
  check(!paired(),"no paired server detected outside client world");
 }
 public static void main(String[] args)throws Exception{
  version=args[0];SwingUtilities.invokeAndWait(()->{try{test();}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS "+version+" "+n+" private client checks, including 10,000 near-cap amounts.");
 }
}
