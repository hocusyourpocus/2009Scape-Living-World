package rt4;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import static rt4.V4.*;
public class Pouch16Grid {
 static int n;
 static void ok(boolean b){if(!b)throw new AssertionError("geometry check "+n);n++;}
 public static void main(String[] args)throws Exception{
  active=paired=true;
  SoftwareRaster.setSize(new int[1280*900],1280,900);
  for(int mode=0;mode<4;mode++){
   boolean fixed=mode<2;
   int width=fixed?765:1280,height=fixed?503:720;
   int x=fixed?551:width-159,y=fixed?9:5;
   V4Pouch.sidebarY=mode==3?162:380;
   V4Pouch.anchor(x,y,152,152,fixed,mode==1);
   for(String s:new String[]{"OK","LOCK","PIN","OFF"})for(long gp:new long[]{0,1,99999,100000,9999999,10000000,Integer.MAX_VALUE,2147483648L,99999999999999L,100000000000000L})
    for(int toggle=0;toggle<4;toggle++){
     expanded=(toggle&1)==1;state=s;amount=s.equals("OK")?gp:-1;
     Mouse.lastMouseX=(toggle&2)==0?-1:mode==3?width-267:px+10;Mouse.lastMouseY=py+10;
     V4Layer.paint(width,height);
     V4Pouch.Target t=(V4Pouch.Target)coin;
     ok(t!=null&&t.contains(t.button.x+10,t.button.y+10));
     ok(!t.intersects(new Rectangle(x-5,y-5,162,162)));
     ok(t.label==null?!expanded:t.label.y>t.button.y+t.button.height-1&&Math.abs(t.label.getCenterX()-t.button.getCenterX())<=1);
     if(t.label!=null)ok(t.contains(t.label.x,t.label.y)&&!t.contains(t.label.x,t.label.y-1));
     if(fixed)ok(t.y+t.height<168&&!t.intersects(new Rectangle(520,120,42,44)));
     else if(mode==2)ok(Math.abs(t.getCenterX()-(x+76))<=1&&t.y>=y+162);
     else ok(t.x+t.width<width-210);
     for(int row=y-4;row<y+156;row++)for(int col=x-4;col<x+156;col++)
       if(V4Layer.pixels[row*width+col]!=0)throw new AssertionError("map pixel touched");
    }
  }
  mapVisible=true;V4Layer.paint(765,503);ok(coin==null);
  System.out.println("PASS 640 paired pouch frames. No map pixels covered. Fixed, familiar, resizable, short sidebar, locked and full balances. "+n+" assertions.");
 }
}
