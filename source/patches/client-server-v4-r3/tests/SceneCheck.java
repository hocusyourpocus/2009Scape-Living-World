package rt4;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.util.Arrays;
public final class SceneCheck {
 static int passed;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);passed++;}
 public static void main(String[] args){
  for(int percent:new int[]{110,125,150,175,200}){
   int w=819,h=614;
   double z=percent/100.0;
   V4.scale=z; V4.active=true; client.gameState=30;
   GameShell.canvasWidth=w;GameShell.canvasHeight=h;
   V4Scene.sizes(w,h,z);
   int pw=V4Scene.physicalWidth,ph=V4Scene.physicalHeight;
   int[] pixels=new int[(w+5)*h+1];Arrays.fill(pixels,0x123456);
   SoftwareRaster.setSize(pixels,w+5,h);
   V4Scene.source=pixels;V4Scene.stride=w+5;
   int[] world=V4Scene.world;for(int j=0;j<world.length;j++)world[j]=j+1;
   V4Scene.downsample(4,5,731,484);
   V4Scene.ready=true;
   pixels[200*(w+5)+301]=0xccaa99;
   BufferedImage screen=new BufferedImage(pw,ph,BufferedImage.TYPE_INT_RGB);
   Graphics2D g=screen.createGraphics();g.scale(z,z);
   BufferedImage fallback=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
   ok(V4Scene.blit(g,fallback,0,0,null),"present");
   int bad=0;
   for(int y=0;y<ph;y++)for(int x=0;x<pw;x++){
    int a=V4.logical(x),b=V4.logical(y);
    int expected=b==200&&a==301?0xccaa99:b>=5&&b<489&&a>=4&&a<735?world[y*pw+x]:0x123456;
    if((screen.getRGB(x,y)&0xffffff)!=expected)bad++;
   }
   ok(bad==0,percent+" percent mismatch "+bad);
   V4Scene.sizes(w,h,z);ok(V4Scene.world==world,"unnecessary allocation");
   V4Scene.begin();V4Scene.blit(g,fallback,0,0,null);
   ok(screen.getRGB(300,200)==0xff000000,"stale pixel");
   V4Scene.clear();ok(V4Scene.output==null&&V4Scene.dst==null&&V4Scene.world==null&&V4Scene.source==null,"reset");
   System.out.println("PASS "+percent+"% "+pw+"x"+ph+" SD frame, HUD, edge hit mapping, padded stride and restart");
   g.dispose();
  }
  V4Scene.releaseContext(null,false);
  ok(!GlRenderer.enabled,"software resize must not enter JOGL");
  Environment existing=FogManager.chunksAtmosphere[3][4]=new Environment();
  FogManager.chunksAtmosphere[3][5]=null;
  ok(!V4Scene.ensureLighting(25,3,5) && !V4Scene.ensureLighting(28,3,5),"HD waits for scene rebuild");
  ok(!V4Scene.ensureLighting(30,-1,5) && !V4Scene.ensureLighting(30,3,13),"missing scene");
  ok(V4Scene.ensureLighting(30,3,5) && FogManager.chunksAtmosphere[3][5]!=null,"fill only missing lighting");
  ok(V4Scene.ensureLighting(30,3,4) && existing==FogManager.chunksAtmosphere[3][4],"keep authored lighting");
  System.out.println("PASS "+passed+" scene checks");
 }
}
