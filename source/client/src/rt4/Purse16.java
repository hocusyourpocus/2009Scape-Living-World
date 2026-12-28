package rt4;

import java.awt.*;
import java.awt.event.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.zip.ZipFile;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import plugin.api.API;

/**
 * Local, private owner UI. All coin amounts received from the game are decimal text.
 * This class never credits a balance, changes an item or sends a public chat line.
 * Only the game thread writes the protocol. The Swing thread posts request intents.
 */
public final class Purse16 {
 static final long CAP=100000000000000L, SECOND=1_000_000_000L;
 static final int MAX_STACK=Integer.MAX_VALUE;
 static final String PRIVATE="Only you can inspect this pouch.";
 static long sequence;
 static volatile Session current;
 static final class Session {
  final String owner;
  final long id;
  final Player actor;
  volatile boolean closing;
  volatile int nonce;
  int lastQueryNonce;
  volatile long gp=-1, revision, received;
  volatile String state="Loading", caption="Waiting for a private balance.";
  long asked;
  volatile boolean outstanding;
  volatile String pending;
  String expected;
  long expectedBalance;
  WindowUI view;
  Session(String key,Player p,long generation){owner=key;actor=p;id=generation;}
 }
 static final class Transfer {
  final boolean deposit; final long amount,before,after,revision;
  Transfer(boolean add,String text,Session s){
   deposit=add; amount=parse(text,false);
   if(amount>MAX_STACK)throw new IllegalArgumentException("One physical stack holds up to 2,147,483,647 GP.");
   before=s.gp; revision=s.revision;
   if(before<0 || !"OK".equals(s.state))throw new IllegalArgumentException("Refresh your private balance first.");
   after=deposit?Math.addExact(before,amount):Math.subtractExact(before,amount);
   if(after<0)throw new IllegalArgumentException("There is not enough gold in the pouch.");
   if(after>CAP)throw new IllegalArgumentException("This would exceed the pouch limit.");
  }
  String verb(){return deposit?"deposit":"withdraw";}
 }
 static long parse(String text,boolean zero){
  if(text==null||!text.matches("0|[1-9][0-9]{0,14}"))throw new IllegalArgumentException("Use whole GP, digits only. Leave out commas and symbols.");
  long amount=Long.parseLong(text);
  if(amount>CAP||!zero&&amount==0)throw new IllegalArgumentException("Enter 1 to 100,000,000,000,000 GP.");
  return amount;
 }
 static String exact(long v){return v<0||v>CAP?"Hidden":String.format(Locale.US,"%,d GP",v);}
 public static String compact(long gp){
  if(gp<0||gp>CAP)return "--";
  if(gp<100000)return String.format(Locale.US,"%,d",gp);
  long div=gp>=1000000000000L?1000000000000L:gp>=1000000000L?1000000000L:gp>=1000000?1000000:1000;
  String unit=div==1000?"K":div==1000000?"M":div==1000000000L?"B":"T";
  long whole=gp/div,tenth=gp/(div/10)%10;
  return Long.toString(whole)+(whole>=100||tenth==0?"":"."+tenth)+unit;
 }
 static String who(){
  if(client.gameState!=30||GlobalJsonConfig.instance==null||PlayerList.self==null||PlayerList.self.username==null)return "";
  GlobalJsonConfig g=GlobalJsonConfig.instance;
  if(!"127.0.0.1".equals(g.ip_address)&&!"::1".equals(g.ip_address)&&!"localhost".equalsIgnoreCase(g.ip_address))return "";
  String n=PlayerList.self.username.toString();
  return n.isEmpty()?"":n+"|"+g.ip_address+"|"+g.game_port+"|"+g.world+"|"+Player.worldId;
 }
 static boolean paired(){
  try(ZipFile j=new ZipFile("server.jar")){
   java.util.zip.ZipEntry e=j.getEntry("core/game/system/MoneyPouch.class");
   if(e==null || e.getSize()>1048576 || j.getEntry("local/livingworld/Autonomy11.js")==null)return false;
   try(java.io.InputStream in=j.getInputStream(e)){
    return new String(in.readAllBytes(),StandardCharsets.ISO_8859_1).contains("balanceLong");
   }
  }catch(Exception ex){return false;}
 }
 static volatile boolean toggle;
 public static boolean key(KeyEvent e){
  if(e.getKeyCode()!=KeyEvent.VK_F6||e.getModifiersEx()!=0||client.gameState!=30)return false;
  toggle=true;return true;
 }
 public static synchronized void reset(){
  toggle=false;
  Session old=current;
  current=null;
  if(old!=null){
   old.closing=true;old.pending=null;old.nonce=0;old.outstanding=false;
   old.expected=null;old.expectedBalance=0;old.received=0;
   mask(old,"Closed","Private balance");
   EventQueue.invokeLater(()->{if(old.view!=null)old.view.dispose();});
  }
 }
 // LoginManager's frame hook is on the same thread as native outbound messages.
 public static void frame(){
  Session s=current;
  if(s==null&&!toggle)return;
  if(toggle){
   toggle=false;
   if(s!=null){reset();return;}
   String identity=who();
   if(identity.isEmpty()||!paired())return;
   final Session created=new Session(identity,PlayerList.self,++sequence);
   current=created;s=created;
   EventQueue.invokeLater(()->{if(created==current&&!created.closing&&!GraphicsEnvironment.isHeadless())created.view=new WindowUI(created);});
  }
  if(s==null)return;
  if(s.closing||s.actor!=PlayerList.self||!s.owner.equals(who())){reset();return;}
  String command=request(s,System.nanoTime());
  if(command!=null)API.DispatchCommand(command);
 }
 static synchronized String request(Session s,long now){
  if(s!=current||s.closing)return null;
  if(s.pending!=null){
   String action=s.pending;s.pending=null;
   if(s.nonce!=0&&!s.outstanding&&"OK".equals(s.state)&&s.gp==s.expectedBalance&&now-s.received<5*SECOND){
    s.asked=now;s.outstanding=true;
    mask(s,"Waiting","Waiting for the server to verify the transfer.");
    return "::gp16 "+s.nonce+" "+action;
   }
   mask(s,"Refresh","The balance changed. Review a fresh amount.");
   s.nonce=0;s.expected=null;s.outstanding=false;
  }
  if(s.outstanding && now-s.asked>=5*SECOND){
   mask(s,"Unavailable","No private reply. Check that the matching server is running.");
   s.expected=null;s.outstanding=false;s.nonce=0;s.received=now;return null;
  }
  if(s.gp>=0&&now-s.received>=5*SECOND)mask(s,"Refreshing","Waiting for a fresh balance.");
  // A transfer consumes the server's one-use request. Its reply is still a fresh balance.
  boolean needsNonce=s.nonce==0&&"OK".equals(s.state);
  if(!s.outstanding&&(s.received==0||needsNonce||now-s.received>=4*SECOND)){
   s.asked=now; s.outstanding=true;
   do{s.nonce=ThreadLocalRandom.current().nextInt(10000000,100000000);}while(s.nonce==s.lastQueryNonce);
   s.lastQueryNonce=s.nonce;
   return "::gp16 "+s.nonce;
  }
  return null;
 }
 static synchronized boolean post(Session s,Transfer t,long now){
  if(s!=current||s.closing||!"OK".equals(s.state)||s.gp!=t.before||t.revision!=s.revision
      ||s.nonce==0||s.pending!=null||s.outstanding||now-s.received>=5*SECOND)return false;
  s.expectedBalance=t.before;s.expected=Long.toString(t.after);
  s.caption="Waiting for the server to verify the transfer.";
  s.pending=t.verb()+" "+t.amount+" "+t.before;
  return true;
 }
 static void mask(Session s,String status,String label){
  s.gp=-1;s.state=status;s.caption=label;s.revision++;
 }
 static synchronized void invalidate(long balance){
  Session s=current;
  if(s==null||s.closing)return;
  if(balance>=0&&(s.gp<0||balance==s.gp))return;
  if(balance<0&&s.gp<0&&!s.outstanding)return;
  s.pending=null;s.nonce=0;s.expected=null;s.received=0;s.outstanding=false;
  mask(s,"Refreshing","Pouch updated. Waiting for a private balance.");
 }
 static synchronized void receive(String line,long now){
  Session s=current;
  if(s==null||s.closing||!s.outstanding||s.nonce==0)return;
  String[] p=line.split("\\|",-1);
  if(p.length!=6||!"LW16".equals(p[0])||!"P".equals(p[1])||!p[5].equals(Integer.toString(s.nonce)))return;
  if(now-s.asked>=5*SECOND){
   mask(s,"Unavailable","The server reply expired. Refreshing.");s.outstanding=false;s.received=0;s.nonce=0;s.expected=null;return;
  }
  s.outstanding=false;s.received=now;
  boolean settlement=s.expected!=null;
  try{
   if("OK".equals(p[4])){
    long balance=parse(p[2],true),total=parse(p[3],true);
    if(total<balance)throw new IllegalArgumentException();
    boolean changed=s.gp!=balance||!"OK".equals(s.state);
    if(changed||settlement)s.revision++;
    s.state="OK";s.gp=balance;
    if(settlement)s.caption=p[2].equals(s.expected)?"Server balance matches your request.":"Balance differs. Check your inventory and messages.";
    else if(changed)s.caption=PRIVATE;
   }else if(p[4].matches("LOCK|PIN|OFF")&&"-1".equals(p[2])&&"-1".equals(p[3])){
    mask(s,p[4],"PIN".equals(p[4])?"Unlock your bank PIN in game.":"Pouch unavailable at this time.");
   }else throw new IllegalArgumentException();
  }catch(IllegalArgumentException error){mask(s,"Unavailable","Unexpected balance. No transfer requested.");s.nonce=0;}
  if(settlement)s.nonce=0;
  s.expected=null;
 }
 public static boolean packet(int type,JagString text,JagString actor){
  if(type!=0||text==null||actor!=null&&actor.length()!=0)return false;
  String line=text.toString();
  if(!line.startsWith("LW16|"))return false;
  Session s=current;
  if(s!=null && (s.actor!=PlayerList.self||!s.owner.equals(who())))reset();
  else receive(line,System.nanoTime());
  return true;
 }
 // Invoked by the existing V4 hook. A bad, private-locked or missing value is never rendered.
 public static long pouch(String amount,String status,String auto){
  long v=-1;
  if("OK".equals(status)&&("1".equals(auto)||"0".equals(auto))){
   try{v=parse(amount,true);}catch(IllegalArgumentException ignored){}
  }
  invalidate(v);return v;
 }
 static final Color GROUND=new Color(0x211f1b), INSET=new Color(0x312d26), GOLD=new Color(0xffcf75), TEXT=new Color(0xf3efdf), MUTED=new Color(0xd8cebb);
 static final class Panel extends JPanel{
  final Session s;
  final JLabel heading=label("MONEY POUCH",12,GOLD), shortValue=label("",32,GOLD), balance=label("",17,TEXT), caption=label("",12,MUTED),
    preview=label("Enter an amount to preview the transfer.",13,TEXT);
  final JComboBox<String> direction=new JComboBox<>(new String[]{"Deposit coins","Withdraw coins"});
  final JTextField field=new JTextField();
  final JButton approve=new JButton("Review amount"), back=new JButton("Close");
  Transfer review;
  long shown=-2;
  static JLabel label(String msg,int size,Color c){
   JLabel l=new JLabel(msg);l.setFont(new java.awt.Font("Dialog",java.awt.Font.BOLD,size));l.setForeground(c);return l;
  }
  Panel(Session source){
   s=source;
   setLayout(new BorderLayout(0,12));setBackground(GROUND);
   setBorder(new EmptyBorder(20,24,20,24));
   JPanel area=new JPanel(new GridLayout(3,1));area.setOpaque(false);area.add(heading);area.add(shortValue);area.add(balance);add(area,BorderLayout.NORTH);
   JPanel mid=new JPanel(new GridLayout(5,1,0,7));mid.setOpaque(false);add(mid,BorderLayout.CENTER);
   mid.add(caption);mid.add(label("Move loose coins     /     Whole GP, up to 2,147,483,647",12,GOLD));
   JPanel line=new JPanel(new BorderLayout(10,0));line.setOpaque(false);
   line.add(direction,BorderLayout.WEST);line.add(field,BorderLayout.CENTER);mid.add(line);
   field.setToolTipText("Type the exact amount in digits, without commas.");field.setFont(new java.awt.Font("Dialog",java.awt.Font.BOLD,15));
   mid.add(preview);mid.add(label("Deposits and withdrawals move coins between your inventory and pouch.",11,MUTED));
   JPanel actions=new JPanel(new GridLayout(1,2,10,0));actions.setOpaque(false);add(actions,BorderLayout.SOUTH);
   actions.add(back);actions.add(approve);
   back.addActionListener(e->{if(review!=null){review=null;refresh();}else{s.closing=true;}});
   approve.addActionListener(e->{
    if(review==null){
     try{review=new Transfer(direction.getSelectedIndex()==0,field.getText(),s);}catch(IllegalArgumentException ex){preview.setText(ex.getMessage());return;}
    }else{
     if(post(s,review,System.nanoTime()))field.setText("");
     else synchronized(Purse16.class){
      if(s==current&&!s.closing&&"OK".equals(s.state))s.caption="Review the latest balance before confirming again.";
     }
     review=null;
    }
    refresh();
   });
   field.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){edit();}public void removeUpdate(DocumentEvent e){edit();}public void changedUpdate(DocumentEvent e){edit();}});
   direction.addActionListener(e->edit());
   refresh();
  }
  void edit(){synchronized(Purse16.class){
   if(s==current&&!s.closing&&s.pending==null&&"OK".equals(s.state))s.caption=PRIVATE;
   paintValues();
  }}
  void refresh(){synchronized(Purse16.class){paintValues();}}
  private void paintValues(){
   if(shown!=s.revision){review=null;shown=s.revision;}
   boolean ok=s.gp>=0&&s==current&&!s.closing&&"OK".equals(s.state)&&System.nanoTime()-s.received<5*SECOND;
   if(!ok)review=null;
   shortValue.setText(ok?compact(s.gp):"PIN".equals(s.state)?"PIN required":"Hidden");
   balance.setText(ok?exact(s.gp):"Private balance");
   caption.setText(s.caption);
   boolean editing=ok&&review==null&&s.pending==null;
   field.setVisible(ok);field.setEnabled(editing);direction.setEnabled(editing);
   back.setText(review==null?"Close":"Change amount");
   approve.setText(review==null?"Review amount":"Confirm transfer");
   if(!ok){
    approve.setEnabled(false);preview.setText("No transfer is available.");return;
   }
   if(s.pending!=null){approve.setEnabled(false);preview.setText("Waiting for confirmation.");return;}
   if(review!=null){
    preview.setText((review.deposit?"Deposit ":"Withdraw ")+exact(review.amount)+"   /   New pouch "+exact(review.after));
    approve.setEnabled(!s.outstanding&&s.nonce!=0);return;
   }
   if(field.getText().isEmpty()){approve.setEnabled(false);preview.setText("Enter an amount to preview the transfer.");return;}
   try{
    Transfer attempt=new Transfer(direction.getSelectedIndex()==0,field.getText(),s);
    preview.setText("After transfer    "+exact(attempt.after));approve.setEnabled(!s.outstanding&&s.nonce!=0);
   }catch(IllegalArgumentException ex){preview.setText(ex.getMessage());approve.setEnabled(false);}
  }
 }
 static final class WindowUI{
  final JDialog dialog;
  final javax.swing.Timer timer;
  final Panel panel;
  WindowUI(Session s){
   dialog=new JDialog(GameShell.canvas==null?null:SwingUtilities.getWindowAncestor(GameShell.canvas),"Living World   /   Private pouch",Dialog.ModalityType.MODELESS);
   panel=new Panel(s);dialog.setContentPane(panel);
   dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
   dialog.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){s.closing=true;dispose();}});
   dialog.getRootPane().registerKeyboardAction(e->{s.closing=true;dispose();},KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
   dialog.setPreferredSize(new Dimension(574,405));dialog.pack();dialog.setMinimumSize(dialog.getSize());
   dialog.setLocationRelativeTo(GameShell.canvas);dialog.setVisible(true);
   timer=new javax.swing.Timer(120,e->{if(s!=current||s.closing)dispose();else panel.refresh();});timer.start();
  }
  void dispose(){timer.stop();dialog.dispose();}
 }
}
