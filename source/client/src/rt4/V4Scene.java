package rt4;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.ImageObserver;

/** Native-resolution scene and a separate, logical-pixel SD interface. */
public final class V4Scene {
 private V4Scene(){}
 static BufferedImage output;
 static int[] world,dst,reference,source;
 static int physicalWidth,physicalHeight,logicalWidth,logicalHeight,stride;
 static int left,right,top,bottom;
 static int[] xs,ys;
 static double factor;
 static boolean ready;
 static final int[] clip=new int[4];
 // SD resize reports mode 2, then falls back to mode 0. No GL context exists in this case.
 static void releaseContext(java.awt.Canvas canvas,boolean wasHardware){
  if(wasHardware)GlRenderer.createAndDestroyContext(canvas);
 }
 static void begin(){ready=false;}
 static void clear(){ready=false;output=null;world=dst=source=reference=xs=ys=null;}
 static int scaled(int a){return (int)Math.round(a*factor);}
 static int edge(int a,int bound){return Math.min(bound,(a*(int)Math.round(factor*100)+99)/100);}
 static void sizes(int w,int h,double scale){
  factor=scale;
  int pw=scaled(w),ph=scaled(h),percent=(int)Math.round(scale*100);
  if(output!=null && logicalWidth==w&&logicalHeight==h&&physicalWidth==pw&&physicalHeight==ph)return;
  logicalWidth=w;logicalHeight=h;physicalWidth=pw;physicalHeight=ph;
  output=new BufferedImage(pw,ph,BufferedImage.TYPE_INT_RGB);
  world=new int[pw*ph+1];dst=((DataBufferInt)output.getRaster().getDataBuffer()).getData();
  reference=new int[w*h];xs=new int[pw];ys=new int[ph];
  for(int x=0;x<pw;x++)xs[x]=Math.min(w-1,x*100/percent);
  for(int y=0;y<ph;y++)ys[y]=Math.min(h-1,y*100/percent);
 }
 static void downsample(int x,int y,int w,int h){
  left=x;top=y;right=x+w;bottom=y+h;
  for(int row=y;row<bottom;row++){
   int from=edge(row,physicalHeight-1)*physicalWidth;
   int at=row*stride,ref=row*logicalWidth;
   for(int col=x;col<right;col++)reference[ref+col]=source[at+col]=world[from+edge(col,physicalWidth-1)];
  }
 }
 static void compose(){
  for(int py=0,p=0;py<physicalHeight;py++){
   int row=ys[py],at=row*stride,ref=row*logicalWidth;
   boolean in=row>=top&&row<bottom;
   for(int px=0;px<physicalWidth;px++,p++){
    int col=xs[px],ui=source[at+col];
    dst[p]=in&&col>=left&&col<right&&ui==reference[ref+col]?world[p]:ui;
   }
  }
 }
 // An in-game switch to HD can invalidate the current scene during the redraw.
 // Wait for the rebuilt region. Leave existing per-chunk lighting intact.
 static boolean ensureLighting(int state,int x,int z){
  if(state==25 || state==28) return false;
  if(state!=30) return true;
  if(x<0||z<0||x>=13||z>=13) return false;
  if(FogManager.chunksAtmosphere[x][z]==null)
   FogManager.chunksAtmosphere[x][z]=new Environment();
  return true;
 }
 public static void draw(int h,boolean special,int x,int w,int y){
  if(GlRenderer.enabled){
   Player me=PlayerList.self;
   if(!ensureLighting(client.gameState,me==null?-1:me.movementQueueX[0]>>3,me==null?-1:me.movementQueueZ[0]>>3)){
    GameShell.fullRedraw=true;
    return;
   }
  }
  int cw=GameShell.canvasWidth,ch=GameShell.canvasHeight;
  double scale=V4.scale;
  if(!V4.active||scale<=1||GlRenderer.enabled||special||ready||w<128||h<128||x<0||y<0||
     x+w>cw||y+h>ch||cw>SoftwareRaster.width||ch>SoftwareRaster.height||cw*scale*ch*scale>12500000){
    ScriptRunner.method4326(h,special,x,w,y);return;
  }
  sizes(cw,ch,scale);
  source=SoftwareRaster.pixels;stride=SoftwareRaster.width;
  int oldHeight=SoftwareRaster.height,mx=ScriptRunner.anInt3751,my=ScriptRunner.anInt1892;
  SoftwareRaster.saveClip(clip);
  try{
   SoftwareRaster.setSize(world,physicalWidth,physicalHeight);
   ScriptRunner.anInt3751=scaled(mx);ScriptRunner.anInt1892=scaled(my);
   int sx=edge(x,physicalWidth),sy=edge(y,physicalHeight);
   ScriptRunner.method4326(edge(y+h,physicalHeight)-sy,false,sx,edge(x+w,physicalWidth)-sx,sy);
  }finally{
   SoftwareRaster.setSize(source,stride,oldHeight);
   SoftwareRaster.restoreClip(clip);
   Rasteriser.prepare();
   ScriptRunner.anInt3751=mx;ScriptRunner.anInt1892=my;
  }
  downsample(x,y,w,h);ready=true;
 }
 public static boolean blit(Graphics g,Image image,int x,int y,ImageObserver observer){
  if(ready&&V4.active&&client.gameState==30&&factor==V4.scale&&g instanceof Graphics2D&&
     GameShell.canvasWidth==logicalWidth&&GameShell.canvasHeight==logicalHeight&&
     SoftwareRaster.pixels==source&&SoftwareRaster.width==stride){
   compose();
   Graphics2D out=(Graphics2D)g.create();
   try{out.scale(1.0/factor,1.0/factor);return out.drawImage(output,x,y,observer);}
   finally{out.dispose();}
  }
  return g.drawImage(image,x,y,observer);
 }
}
