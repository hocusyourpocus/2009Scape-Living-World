import rt4.*;
import java.awt.Canvas;
import java.awt.image.BufferedImage;
import java.awt.event.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
public class Live {
 static Path dir=Path.of("..");
 static long afterGC(){
  long used=0;
  for(java.lang.management.MemoryPoolMXBean p:java.lang.management.ManagementFactory.getMemoryPoolMXBeans()){
   if(p.getType()!=java.lang.management.MemoryType.HEAP)continue;
   var u=p.getCollectionUsage();
   if(u!=null)used+=u.getUsed();
  }
  return used/1048576;
 }
 static void waitFor(int ms)throws Exception{Thread.sleep(ms);}
 static void key(int code,char c)throws Exception{
  Canvas v=GameShell.canvas;
  if(code!=0)Keyboard.instance.keyPressed(new KeyEvent(v,KeyEvent.KEY_PRESSED,System.currentTimeMillis(),0,code,c));
  if(c!=KeyEvent.CHAR_UNDEFINED)Keyboard.instance.keyTyped(new KeyEvent(v,KeyEvent.KEY_TYPED,System.currentTimeMillis(),0,0,c));
  if(code!=0){waitFor(54);Keyboard.instance.keyReleased(new KeyEvent(v,KeyEvent.KEY_RELEASED,System.currentTimeMillis(),0,code,c));}
 }
 static void act(String command)throws Exception{
  String[] z=command.split(" ");String op=z[0];Canvas v=GameShell.canvas;
  if(op.equals("terrain"))onGame(()->{
    try {
     var c=Class.forName("rt4.V4Map");
     for(String nm:new String[]{"explored","mode","plane","floor","local","anchored","instance","layout","scene"}){
       var f=c.getDeclaredField(nm);f.setAccessible(true);
       System.out.println("CHART "+nm+"="+(nm.equals("explored")?java.util.Arrays.toString((Object[])f.get(null)):f.get(null)));
     }
    } catch(Exception ignored){}
    for(int p=0;p<4;p++){
      int walls=0,surfaces=0,blank=0,links=0,full=0,hidden=0;
      int[] pixels=new int[2048];
      for(int x=1;x<103;x++)for(int y=1;y<103;y++){
       Tile t=SceneGraph.tiles[p][x][y]; if(t==null)continue;
       if((SceneGraph.renderFlags[p][x][y]&24)!=0){hidden++;continue;}
       if(t.wall!=null)walls++;
       if(t.sceneryLen>0)links++;
       if(t.plainTile!=null || t.shapedTile!=null){
        surfaces++;
        java.util.Arrays.fill(pixels,0);MiniMap.renderTile(pixels,0,p,x,y);
        if(java.util.Arrays.stream(pixels).anyMatch(c->c!=0))full++;else blank++;
       }
      }
      System.out.println("TERRAIN "+p+" surfaces="+surfaces+" colored="+full+" blank="+blank+" hidden="+hidden+" walls="+walls+" scenery="+links);
    }
  });
  if(op.equals("trace")){
   StringBuilder logs=new StringBuilder();
   Thread.getAllStackTraces().forEach((thread,frames)->{
    logs.append(thread.getName()+" "+thread.getState()+"\n");
    for(var frame:frames)logs.append(frame.toString()+"\n");
   }); Files.writeString(dir.resolve("stacks.txt"),logs);
  }
  if(op.equals("layout")){
    java.util.concurrent.FutureTask<String> t=new java.util.concurrent.FutureTask<>(()->{
     int id=InterfaceList.topLevelInterface;
     StringBuilder r=new StringBuilder("display "+v.getWidth()+" "+v.getHeight()+" "+v.getGraphicsConfiguration().getDefaultTransform().getScaleX()+" "+id+"\n");
     for(int root:new int[]{id,149,137,752}){
      if(root<1||InterfaceList.components[root]==null)continue;
      for(Component c:InterfaceList.components[root]){
       if(c==null)continue;
       int k=c.id&65535;
       if(root==id && (id==746?k<41||k>107:k<13||k>97))continue;
       int x=c.x,y=c.y;
       boolean hidden=c.hidden;
       Component p=c;
       for(int i=0;i<20;i++){
        int key=p.overlayer;
        if(key==-1){
         if((p.id>>>16)==id)break;
         for(Node head:InterfaceList.openInterfaces.nodes){
          int depth=0;for(Node ptr=head.nextNode;ptr!=head&&ptr!=null&&depth++<512;ptr=ptr.nextNode)if(ptr instanceof ComponentPointer && ((ComponentPointer)ptr).interfaceId==(p.id>>>16))key=(int)ptr.key;
         }
        }
        if(key==-1)break;
        p=InterfaceList.components[key>>>16][key&65535];
        if(p==null)break;
        hidden|=p.hidden;
        x+=p.x-p.scrollX;y+=p.y-p.scrollY;
       }
       r.append(root+" "+k+" "+x+" "+y+" "+c.width+" "+c.height+" "+(hidden?0:1)+" "+c.type+" "+c.invMarginX+" "+c.invMarginY+" "+"-"+"\n");
      }
     }
     return r.toString();
    });onGame(t);Files.writeString(dir.resolve("layout.txt"),t.get(22,java.util.concurrent.TimeUnit.SECONDS));
  }
  if(op.equals("wheel")){
   int x=Integer.parseInt(z[1]),y=Integer.parseInt(z[2]),r=Integer.parseInt(z[3]);
   act("move "+x+" "+y);
   for(MouseWheelListener mw:v.getMouseWheelListeners())mw.mouseWheelMoved(new MouseWheelEvent(v,507,System.currentTimeMillis(),z.length>4?64:0,x,y,0,false,0,1,r));
  }
  if(op.equals("drag")){
   int x=Integer.parseInt(z[1]),y=Integer.parseInt(z[2]),u=Integer.parseInt(z[3]),t=Integer.parseInt(z[4]),b=z.length==6?2:1;
   act("move "+x+" "+y);Mouse.instance.mousePressed(new MouseEvent(v,501,System.currentTimeMillis(),b==2?2048:1024,x,y,1,false,b));waitFor(100);
   for(int k=1;k<=9;k++){Mouse.instance.mouseDragged(new MouseEvent(v,506,System.currentTimeMillis(),b==2?2048:1024,x+(u-x)*k/9,y+(t-y)*k/9,1,false,0));waitFor(45);}
   Mouse.instance.mouseReleased(new MouseEvent(v,502,System.currentTimeMillis(),0,u,t,1,false,b));
  }
  if(op.equals("present")){
   var f=Class.forName("rt4.V4Scene").getDeclaredField("output");f.setAccessible(true);
   var buf=(BufferedImage)f.get(null);
   if(buf==null)throw new IllegalStateException("no SD composite");
   ImageIO.write(buf,"png",dir.resolve(z[1]+".png").toFile());
  }
  if(op.equals("capture")){
   if(GlRenderer.enabled)throw new IllegalStateException("GL requires a drawable capture");
   BufferedImage im=new BufferedImage(GameShell.canvasWidth,GameShell.canvasHeight,BufferedImage.TYPE_INT_RGB);
   Runnable r=()->im.setRGB(0,0,im.getWidth(),im.getHeight(),SoftwareRaster.frameBuffer.pixels,0,SoftwareRaster.width);
   if(hooks() && client.gameState==30 && PlayerList.self!=null && PlayerList.self.username!=null){
    java.util.concurrent.FutureTask<Void> t=new java.util.concurrent.FutureTask<>(r,null);onGame(t);t.get(12,java.util.concurrent.TimeUnit.SECONDS);
   }else r.run();
   ImageIO.write(im,"png",dir.resolve(z[1]+".png").toFile());
  }
  if(op.equals("focus")){for(FocusListener l:v.getFocusListeners())if(z[1].equals("in"))l.focusGained(new FocusEvent(v,1004));else l.focusLost(new FocusEvent(v,1005));}
  if(op.equals("drop")){if(Protocol.socket!=null)Protocol.socket.close();}
  if(op.equals("reset"))Keyboard.instance.keyPressed(new KeyEvent(v,401,System.currentTimeMillis(),128,48,'0'));
  if(op.equals("fixed")||op.equals("resizable"))onGame(()->{DisplayMode.resizableSD=op.equals("resizable");GameShell.method3662();ClientProt.sendWindowDetails();});
  if(op.equals("sd"))onGame(()->{DisplayMode.resizableSD=true;DisplayMode.setWindowMode(true,0,-1,-1);});
  if(op.equals("gpu")){
    java.util.concurrent.FutureTask<BufferedImage> task=new java.util.concurrent.FutureTask<>(()->{
     if(!GlRenderer.enabled)throw new IllegalStateException("HD not active");
     int w=GlRenderer.gl.getContext().getGLDrawable().getSurfaceWidth(),h=GlRenderer.gl.getContext().getGLDrawable().getSurfaceHeight();
     var b=java.nio.ByteBuffer.allocateDirect(4*w*h);
     var gl=GlRenderer.gl;
     System.out.println("gl "+gl.glGetString(7937)+" drawable "+w+"x"+h+" logical "+GlRenderer.canvasWidth+"x"+GlRenderer.canvasHeight);
     int[] mode={0};gl.glGetIntegerv(3074,mode,0);
     try{gl.glReadBuffer(1028);gl.glReadPixels(0,0,w,h,6408,5121,b);}finally{gl.glReadBuffer(mode[0]);}
     BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
     for(int y=0;y<h;y++)for(int x=0;x<w;x++)out.setRGB(x,h-1-y,b.getInt()>>>8);
     return out;
    }); onGame(task);
    ImageIO.write(task.get(20,java.util.concurrent.TimeUnit.SECONDS),"png",dir.resolve(z[1]+".png").toFile());
  }
  if(op.equals("hd"))onGame(()->{DisplayMode.resizableSD=false;DisplayMode.setWindowMode(true,2,-1,-1);});
  if(op.equals("exit"))System.exit(0);
  if(op.equals("sleep"))waitFor(Integer.parseInt(z[1]));
  if(op.equals("text")||op.equals("say")){
   for(char c:command.substring(op.length()+1).toCharArray()){key(0,c);waitFor(10);}
   if(op.equals("say")){waitFor(100);key(KeyEvent.VK_ENTER,KeyEvent.CHAR_UNDEFINED);}
  }
  if(op.equals("clearname")){for(int i=0;i<13;i++)key(8,KeyEvent.CHAR_UNDEFINED);}
  if(op.equals("key"))key(Integer.parseInt(z[1]),KeyEvent.CHAR_UNDEFINED);
  if(op.equals("click")||op.equals("move")||op.equals("right")){
   int x=Integer.parseInt(z[1]),y=Integer.parseInt(z[2]),b=op.equals("right")?3:1;
   Mouse.instance.mouseMoved(new MouseEvent(v,503,System.currentTimeMillis(),0,x,y,0,false,0));
   waitFor(132);
   if(!op.equals("move")){
    Mouse.instance.mousePressed(new MouseEvent(v,501,System.currentTimeMillis(),b==3?4096:1024,x,y,1,b==3,b));
    waitFor(60);Mouse.instance.mouseReleased(new MouseEvent(v,502,System.currentTimeMillis(),0,x,y,1,b==3,b));
   }
  }
  if(op.equals("size")){GameShell.frame.setSize(Integer.parseInt(z[1]),Integer.parseInt(z[2]));} if(op.equals("shot")){
    FrameBuffer f=SoftwareRaster.frameBuffer;
    if(f==null){System.out.println("frame pending");return;}
    var fw=FrameBuffer.class.getDeclaredField("width");fw.setAccessible(true);
    var fh=FrameBuffer.class.getDeclaredField("height");fh.setAccessible(true);
    int w=fw.getInt(f),h=fh.getInt(f);
    BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
    im.setRGB(0,0,w,h,f.pixels,0,w);
    ImageIO.write(im,"png",dir.resolve("frame.png").toFile());
  }
 }
 static boolean hooks(){try{Class.forName("rt4.V4");return true;}catch(Exception e){return false;}}
 static void onGame(Runnable r)throws Exception{
  if(!hooks()){r.run();return;}
  var q=Class.forName("rt4.V4").getDeclaredField("queue");q.setAccessible(true);((java.util.Queue<Runnable>)q.get(null)).add(r);
 }
 static void state()throws Exception{
  StringBuilder s=new StringBuilder("state "+client.gameState+" load "+client.mainLoadState+" fps "+GameShell.framesPerSecond+" canvas "+GameShell.canvasWidth+"x"+GameShell.canvasHeight+"\n");
  if(client.gameState>20){
   var me=PlayerList.self;
   if(me!=null)s.append("SELF "+me.username+" "+(me.xFine/128+Camera.originX)+","+(me.zFine/128+Camera.originZ)+","+Player.plane+" anim="+me.seqId+" shell="+InterfaceList.topLevelInterface+" gl="+GlRenderer.enabled+" focus="+GameShell.focusIn+" camera="+Camera.yawTarget+","+Camera.pitchTarget+","+Camera.ZOOM+" xp="+PlayerSkillXpTable.experience[10]+","+PlayerSkillXpTable.experience[7]+"\n");
   StringBuilder w=new StringBuilder();
   if(InterfaceList.openInterfaces!=null)for(Node bucket:InterfaceList.openInterfaces.nodes)
     for(Node n=bucket.nextNode;n!=null&&n!=bucket&&w.length()<2048;n=n.nextNode)if(n instanceof ComponentPointer)w.append(((ComponentPointer)n).interfaceId+",");
   s.append("UI "+w+"\n");
   try{
    if(InterfaceList.components!=null&&InterfaceList.components.length>762&&InterfaceList.components[762]!=null) s.append("TITLE "+InterfaceList.components[762][24].text+" y="+InterfaceList.components[762][73].scrollY+"\n");
    for(int id:new int[]{93,95}){
     Inv inv=null;
     for(Node head:Inv.objectContainerCache.nodes){
       int seen=0;
       for(Node link=head.nextNode;link!=head&&link!=null&&seen++<512;link=link.nextNode)
        if(link.key==id && link instanceof Inv)inv=(Inv)link;
     }
     if(inv!=null){
      s.append("inv "+id+" ");int total=0;for(int i=0;i<inv.objectIds.length;i++)if(inv.objectIds[i]>=0){if(i<32)s.append(i+":"+inv.objectIds[i]+"x"+inv.objectStackSizes[i]+" ");total++;}
      s.append("slots="+total+"\n");
     }
    }
   }catch(Exception ex){}
   s.append("MENU "+Cs1ScriptRunner.aBoolean108+" "+InterfaceList.anInt4271+","+InterfaceList.anInt5138+","+InterfaceList.anInt761+","+InterfaceList.anInt436+" size="+MiniMenu.size+"\n");
   for(int u=MiniMenu.size-1;u>=0;u--)s.append("op"+u+" "+MiniMenu.getOp(u)+"\n");
   if(me!=null){for(Npc npc:NpcList.npcs)if(npc!=null&&npc.type!=null && Math.abs(npc.xFine-me.xFine)+Math.abs(npc.zFine-me.zFine)<2000)s.append("npc "+npc.type.id+" "+npc.type.name+" "+(npc.xFine/128+Camera.originX)+","+(npc.zFine/128+Camera.originZ)+"\n");}
   
   for(Player p:PlayerList.players)if(p!=null)s.append(p.username+" "+p.xFine/128+","+p.zFine/128+" seq="+p.seqId+" "+p.chatMessage+"\n");
   for(int i=0;i<Math.min(Chat.messages.length,26);i++)if(Chat.messages[i]!=null)s.append(Chat.types[i]+" "+Chat.names[i]+">"+Chat.messages[i]+"\n");
  }
  
  try{
   if(InterfaceList.components!=null && InterfaceList.components.length>762 && InterfaceList.components[762]!=null){s.append("Bank search "+VarcDomain.varcs[188]+" mode "+VarcDomain.varcs[5]+" term "+VarcDomain.varcstrs[22]+"\n");}s.append("Memory buffer "+SoftwareRaster.width+"x"+SoftwareRaster.height+"\n");
   Class<?> k=Class.forName("rt4.V4");for(String n:new String[]{"state","amount","paired","active","panel","px","py","expanded","coin","mapVisible","scale","retries"}){
    var f=k.getDeclaredField(n);f.setAccessible(true);s.append(n+"="+f.get(null)+" ");
   }
  }catch(Exception ex){}
  Files.writeString(dir.resolve("view.txt"),s);
 }
 public static void main(String[] args)throws Exception{
  if(!Files.exists(dir.resolve("isolated.txt")))throw new Error();
  Path cmd=dir.resolve("cmd.txt");
  Files.deleteIfExists(cmd);
  livingworld.ClientLauncher.main(new String[]{"--config","config.json","1","live","english","game0"});
  System.out.println("LOCAL CLIENT started"); if(GameShell.frame!=null)GameShell.frame.setLocation(-5000,-5000);
  for(int n=0;n<148000;n++){
   try{
    if(Files.exists(cmd)){
     for(String z:Files.readAllLines(cmd))if(z.length()>0){act(z);state();}
     state();Files.delete(cmd);
    }
    if(Files.exists(dir.resolve("stop.txt")))System.exit(0);
    if(n%3==0)state();
    if(n%5==0){
     int anim=-1;for(Player p:PlayerList.players)if(p!=null&&p!=PlayerList.self&&p.seqId>=0)anim=p.seqId;
     Files.writeString(dir.resolve("perf.csv"),System.currentTimeMillis()+","+client.gameState+","+GameShell.framesPerSecond+","+((Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576)+","+anim+","+livingworld.ClientDiagnostics.p95()+","+afterGC()+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
    }
   }catch(Throwable t){t.printStackTrace();Files.deleteIfExists(cmd);}
   waitFor(100);
  }
  System.exit(0);
 }
}


