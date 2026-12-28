package rt4;
import java.awt.*;
import java.awt.image.*;
import java.util.*;
import static rt4.V4.*;
/** Transparent overlay, with a bounded texture pool for the HD raster. */
final class V4Layer {
 static BufferedImage image;static int[] pixels;
 static final int SZ=128;
 static int left,top;
 static final HashMap<Integer,Tile> tiles=new HashMap<>();
 static Object context;
 static class Tile{GlAlphaSprite sprite;int[] last;int frame;}
 static int frame;
 static void clear(){tiles.clear();context=null;image=null;pixels=null;}
 static void paint(int w,int h){
  if(w<=0||h<=0||w>8192||h>8192||(long)w*h>18000000)return;
  if(image==null||image.getWidth()!=w||image.getHeight()!=h){
   image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);pixels=((DataBufferInt)image.getRaster().getDataBuffer()).getData();
  }else Arrays.fill(pixels,0);
  Graphics2D g=image.createGraphics();
  try{
   g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
   if(!panel)V4Skills.render(g,w,h);
   if(px>=0&&!mapVisible&&!panel&&!V4Skills.open())V4Pouch.paint(g,w,h);else coin=null;
   if(panel)settings(g,w,h);
  }finally{g.dispose();}
  if(GlRenderer.enabled)hd(w,h);else sd(w,h);
 }
 static void sd(int w,int h){
  int[] dest=SoftwareRaster.pixels;
  int stride=SoftwareRaster.width;if(dest==null||stride<w||dest.length<stride*h)return;
  for(int i=0;i<w*h;i++){
   int s=pixels[i],a=s>>>24;if(a==0)continue;int p=i+(stride-w)*(i/w);
   if(a==255){dest[p]=s&0xffffff;continue;}
   int d=dest[p],b=256-a;
   dest[p]=(((s&0xff00ff)*a+(d&0xff00ff)*b&0xff00ff00)+((s&0xff00)*a+(d&0xff00)*b&0xff0000))>>>8;
  }
 }
 static void hd(int w,int h){
  if(context!=GlRenderer.gl){tiles.clear();context=GlRenderer.gl;}
  frame++;GlRaster.setClip(0,0,w,h);
  for(int y=0;y<h;y+=SZ)for(int x=0;x<w;x+=SZ){
   int end=Math.min(h,y+SZ),ww=Math.min(w-x,SZ);
   boolean any=false;
   outer:for(int j=y;j<end;j++)for(int p=j*w+x;p<j*w+x+ww;p++)if(pixels[p]!=0){any=true;break outer;}
   if(!any)continue;
   Tile tile=tiles.computeIfAbsent(y*8192+x,n->new Tile());tile.frame=frame;
   boolean changed=tile.last==null;
   if(changed)tile.last=new int[SZ*SZ];
   for(int r=0;r<SZ;r++){
    int len=y+r<h?ww:0,src=(y+r)*w+x,off=r*SZ;
    if(len>0&&!Arrays.equals(pixels,src,src+len,tile.last,off,off+len)){
     System.arraycopy(pixels,src,tile.last,off,len);changed=true;
    }
    if(len<SZ){Arrays.fill(tile.last,off+len,off+SZ,0);changed=true;}
   }
   if(tile.sprite==null)tile.sprite=new GlAlphaSprite(SZ,SZ,0,0,SZ,SZ,tile.last);
   else if(changed)tile.sprite.method1430(tile.last);
   tile.sprite.render(x,y);
  }
  if(frame%120==0)tiles.values().removeIf(t->frame-t.frame>120);
 }
 static final Color gold=new Color(0xffbf43),cream=new Color(0xefe1bf),edge=new Color(0x957e53),dark=new Color(0x251f19);
 static void font(Graphics2D g,int size){g.setFont(new java.awt.Font("Dialog",java.awt.Font.BOLD,size));}
 static void box(Graphics2D g,int x,int y,int w,int h){g.setColor(Color.BLACK);g.fillRect(x-1,y-1,w+2,h+2);g.setColor(dark);g.fillRect(x,y,w,h);g.setColor(edge);g.drawRect(x,y,w-1,h-1);}
 static String shortGP(long gp){return gp>=10000000?gp/1000000+"M":gp>=100000?gp/1000+"K":String.format(Locale.US,"%,d",gp);}
 static void settings(Graphics2D g,int w,int h){
  left=(w-354)/2;top=(h-314)/2;g.translate(left,top);box(g,0,0,354,314);
  font(g,15);g.setColor(gold);g.drawString("Living World   /   Interface",16,24);g.drawString("X",326,24);
  String[] keys={"Interface size","Rotation speed","Zoom step","Reverse horizontal","Reverse vertical","Smooth rotation","Skills and goals","Reset display and camera"};
  String[] val={want+"%",speed+"%",String.valueOf(step),invX?"On":"Off",invY?"On":"Off",smooth?"On":"Off","F7","Reset"};
  font(g,12);int x=Mouse.lastMouseX-left,y=Mouse.lastMouseY-top;
  for(int n=0;n<8;n++){
   int t=38+n*29;boolean hot=x>0&&x<354&&y>=t&&y<t+29;
   g.setColor(new Color(hot?0x594934:0x382f26));g.fillRect(10,t,334,27);
   g.setColor(cream);g.drawString(keys[n],18,t+18);g.setColor(hot?Color.WHITE:gold);
   if(n<3){g.drawString("-",205,t+18);g.drawString("+",319,t+18);}
   g.drawString(val[n],264-g.getFontMetrics().stringWidth(val[n])/2,t+18);
  }
  font(g,11);g.setColor(cream);g.drawString("In use "+Math.round(scale*100)+"%    •    Resize to fit larger settings",16,289);
  g.drawString("Ctrl+0 for 100%     F8 to close     Shift + wheel to zoom",16,305);
 }
}
