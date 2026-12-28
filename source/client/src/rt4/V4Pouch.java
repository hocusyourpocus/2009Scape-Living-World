package rt4;
import java.awt.*;
import java.util.Locale;
import static rt4.V4.*;
import static rt4.V4Layer.*;

/** Positions are logical pixels in the same coordinate space as the native minimap. */
final class V4Pouch {
 static boolean compact,familiarDrawn;
 static int sidebarY=Integer.MAX_VALUE;
 static final class Target extends Rectangle {
  final Rectangle button,label;
  Target(Rectangle b,Rectangle t){
   super(t==null?b:b.union(t));button=b;label=t;
  }
  @Override public boolean contains(int x,int y){
   return button.contains(x,y)||label!=null&&label.contains(x,y);
  }
 }
 static void anchor(int x,int y,int w,int h,boolean fixed,boolean familiar){
  compact=fixed;
  if(fixed){
   // At 765 x 503 the top tab bar starts at y=168. The fourth orb can occupy the spare slot.
   px=familiar?x-78:x+w+19;
   py=y+h-37;
  }else{
   px=x+w/2-13;
   py=y+h+11;
  }
 }
 static void paint(Graphics2D g,int w,int h){
  int d=compact?23:27;
  int cx=px+d/2;
  if(compact&&familiarDrawn&&cx>695)cx=484;
  // A very short resizable window can leave less than one icon above the backpack.
  if(!compact&&py+d+22>sidebarY)cx=w-267;
  int x=cx-d/2,y=py;
  if(x<0||x+d>=w||y<1||y+d+19>=h){coin=null;return;}
  String value=state.equals("PIN")?"PIN":state.equals("OFF")?"Off":state.equals("LOCK")?"Locked":amount<0?"--":shortGP(amount);
  font(g,compact?11:12);
  FontMetrics f=g.getFontMetrics();
  int tw=Math.max(d,f.stringWidth(value)+10),th=compact?15:17;
  Rectangle b=new Rectangle(x-1,y-1,d+2,d+2);
  Rectangle t=expanded?new Rectangle(cx-tw/2,y+d+3,tw,th):null;
  Target hit=new Target(b,t);
  boolean hover=hit.contains(Mouse.lastMouseX,Mouse.lastMouseY);
  if(t!=null){
   box(g,t.x,t.y,t.width,t.height);
   g.setColor(gold);g.drawString(value,cx-f.stringWidth(value)/2,t.y+(th-f.getHeight())/2+f.getAscent());
  }
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setColor(Color.BLACK);g.fillOval(x-1,y-1,d+2,d+2);
  g.setColor(hover?cream:edge);g.fillOval(x,y,d,d);
  g.setColor(dark);g.fillOval(x+2,y+2,d-4,d-4);
  for(int i=0;i<3;i++){
   int row=y+d/2+2-i*4;
   g.setColor(new Color(0x9c5d16));g.fillOval(cx-7,row,15,7);
   g.setColor(gold);g.fillOval(cx-7,row,15,5);
   g.setColor(cream);g.drawArc(cx-6,row,12,4,30,130);
  }
  if(hover){
   String exact=amount<0?value:String.format(Locale.US,"%,d GP",amount);
   String hint="Auto "+(auto?"on":"off")+"   Right-click for pouch";
   font(g,11);f=g.getFontMetrics();int width=Math.max(f.stringWidth(exact),f.stringWidth(hint))+16;
   int tx=clamp(cx-width/2,2,w-width-2),ty=hit.y+hit.height+5;
   if(compact)tx=Math.min(tx,510-width);
   else if(ty+35>=sidebarY)tx=Math.min(tx,w-220-width);
   box(g,tx,ty,width,34);
   g.setColor(gold);g.drawString(exact,tx+(width-f.stringWidth(exact))/2,ty+14);
   g.setColor(cream);g.drawString(hint,tx+(width-f.stringWidth(hint))/2,ty+28);
  }
  coin=hit;
 }
}
