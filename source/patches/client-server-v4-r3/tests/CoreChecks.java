package rt4;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import java.awt.Graphics;
import java.util.*;
public final class CoreChecks {
 static int n;
 static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);n++;}
 static void log(String t){System.out.println("OK "+t);}
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory(Path.of("."),"test-");
  String a=V4Prefs.profile("World 1","Fred"),b=V4Prefs.profile("World 1","Jess"),c=V4Prefs.profile("World 2","Fred");
  V4Prefs p=new V4Prefs(root,a);p.put("pouch","1");p.put("skill.goal.5","27,5");ok(p.save(),"initial write");
  ok(new V4Prefs(root,b).get("pouch","0").equals("0"),"cross character");
  ok(new V4Prefs(root,c).get("pouch","0").equals("0"),"cross world");
  for(int i=0;i<10;i++){
   V4Prefs x=new V4Prefs(root,i%2==0?b:c);x.put("skill.pin","3");ok(x.save(),"save second");
   ok(new V4Prefs(root,a).get("skill.goal.5","").equals("27,5"),"first goal");
   ok(new V4Prefs(root,a).get("skill.pin",null)==null,"cross profile pin");
  }
  log("B05 Separate characters/worlds, ten reopens");
  p.put("scale","oops");ok(p.save(),"second write");ok(new V4Prefs(root,a).num("scale",100,100,200)==100,"scale fallback");
  Files.writeString(p.file,"version=1\ncount=23\npouch=X\n");p=new V4Prefs(root,a);
  ok("1".equals(p.get("pouch","0")),"last good copy");p.put("scale","100");ok(p.save(),"restore");
  ok(new V4Prefs(root,a).num("scale",0,100,200)==100,"reopen after corruption");
  log("B06 Truncated properties and invalid scale recovered with backup");
  for(int size:V4.SIZES){
   int z=V4.fit(1920,1080,size);ok(size==z,"scale limited unexpectedly");
   ok(V4.fit(765,503,size)==100,"unsafe scale");
   V4.scale=size/100.0;
   for(int i=0;i<765;i++)ok(V4.logical((int)Math.ceil(i*V4.scale-1e-8))==i,"coordinate mismatch "+size+" "+i);
   BufferedImage raster=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);
   Graphics parent=raster.getGraphics(),child=V4.graphics(parent);
   child.setColor(java.awt.Color.WHITE);child.fillRect(100,90,40,28);child.dispose();parent.dispose();
   ok(raster.getRGB((int)(120*V4.scale),(int)(100*V4.scale))==-1,"raster pointer");
  }
  V4.scale=1;
  log("B01/B02/B03 logical bounds and software image round trips at six scale values");
  SoftwareRaster.width=1024;SoftwareRaster.height=768;SoftwareRaster.pixels=new int[1024*768];
  V4Layer.pixels=new int[765*503];V4Layer.pixels[765*44+30]=0xff00ff00;V4Layer.sd(765,503);
  ok(SoftwareRaster.pixels[44*1024+30]==0xff00,"SD frame stride");log("SD fixed-layout stride 1024x768 / 765x503");
  V4.active=true;V4.paired=true;
  Chat.add(-1,0,JagString.of("LWV4|P|1000|OK|1"),null,JagString.EMPTY);
  ok(V4.amount==1000&&V4.auto&&Chat.size==0,"private reply");
  Chat.add(-1,2,JagString.of("LWV4|P|0|OK|1"),null,JagString.of("other"));
  ok(Chat.size==1&&V4.amount==1000,"spoof");
  Chat.add(-1,0,JagString.of("LWV4|P|222|PIN|1"),null,JagString.EMPTY);
  ok(V4.amount==-1,"pin concealment");
  Chat.add(-1,0,JagString.of("LWV4|P|0|OK|0"),null,JagString.EMPTY);
  ok(V4.amount==0&&!V4.auto,"zero");
  V4.paired=false;Chat.add(-1,0,JagString.of("LWV4|P|777|OK|1"),null,JagString.EMPTY);
  ok(V4.amount==0,"unpaired");log("A05/A07/D01/D04 private balance and sender, lock, zero and fallback handling");
  GameShell.focusIn=true;Camera.cameraType=1;Camera.yawTarget=100;Camera.pitchTarget=185;Camera.ZOOM=600;
  V4.speed=200;V4.smooth=false;V4.invX=true;V4.invY=false;V4.rotate(11,true);V4.rotate(15,false);V4.advance();
  ok(Camera.yawTarget==78&&Camera.pitchTarget==215,"rotation");
  Camera.cameraType=2;V4.rotate(100,true);V4.advance();ok(Camera.yawTarget==78,"cutscene");
  Camera.cameraType=1;V4.rotate(15,true);V4.blur();V4.advance();ok(Camera.yawTarget==78,"blur");
  V4.step=70;V4.underWidget=true;V4.zoom(1);ok(V4.queue.isEmpty(),"wheel leaked");
  V4.underWidget=false;V4.zoom(1);V4.queue.remove().run();ok(Camera.ZOOM==670,"zoom");
  log("B07/B08 speed, inversion, focus loss, cutscene, zoom and panel ownership");
  GameShell.canvasWidth=765;GameShell.canvasHeight=503;
  for(int x:new int[]{-80,760})for(int y:new int[]{-100,495}){
   MiniMenu.size=88;InterfaceList.anInt4271=x;InterfaceList.anInt5138=y;InterfaceList.anInt761=210;InterfaceList.anInt436=1342;
   Cs1ScriptRunner.aBoolean108=true;
   V4Menu.snapshot();
   int x0=InterfaceList.anInt4271,y0=InterfaceList.anInt5138;
   ok(x0>=0&&x0+210<=765&&y0>=0&&y0+InterfaceList.anInt436<=503,"menu escaped");
   ok(V4Menu.index(x0+6,y0+30)==87,"top");
   V4Menu.scroll(400);ok(V4Menu.index(x0+6,y0+30+(V4Menu.rows-1)*15)==0,"bottom");
   V4Menu.cancel();
  }
  MiniMenu.size=1;MiniMenu.keys[0]=2;MiniMenu.actions[0]=31;PlayerList.players[2]=new Player();
  PlayerList.players[2].username=JagString.of("A");
  V4Menu.Target target=new V4Menu.Target(0);ok(target.matches(0),"initial actor");
  PlayerList.players[2]=new Player();PlayerList.players[2].username=JagString.of("B");ok(!target.matches(0),"replaced actor");
  MiniMenu.actions[0]=25;MiniMenu.intArgs1[0]=0;MiniMenu.intArgs2[0]=1<<16;InterfaceList.components=new Component[2][];
  Component inv=new Component();inv.objTypes=new int[]{995};inv.objCounts=new int[]{500};InterfaceList.components[1]=new Component[]{inv};
  target=new V4Menu.Target(0);ok(target.matches(0),"initial slot");inv.objTypes[0]=1511;ok(!target.matches(0),"replaced item");
  log("B09/B10/B11 menu viewport, 88 rows, four corners, changed player and item rejection");
  System.out.println("PASS "+n+" checks in isolated runtime");
 }
}
