package rt4;
import plugin.api.API;
import java.awt.*;
import java.awt.event.*;
import java.util.Locale;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class V4 {
 static final Path DIR=Path.of(".livingworld-v4");
 static V4Prefs device=new V4Prefs(DIR,"display"),user;
 static String identity;
 static final int[] SIZES={100,110,125,150,175,200};
 static int want=device.num("scale",100,100,200),speed=device.num("speed",100,25,250),step=device.num("zoom",50,10,150);
 static boolean invX=on("invX"),invY=on("invY"),smooth=on("smooth");
 static volatile double scale=1.0;
 static volatile boolean panel,active,mapVisible,paired;
 static boolean mapFrame,scrollFrame,oldMap,restored,expanded,auto;
 static volatile boolean underWidget;
 static volatile Rectangle coin;
 static int px,py,frames,retries;
 static String state="";
 static long amount=-1,nextHello,nextMap,nextSave;
 static double dx,dy;
 static final ConcurrentLinkedQueue<Runnable> queue=new ConcurrentLinkedQueue<>();
 static boolean on(String name){return "1".equals(device.get(name,"0"));}
 public static String pref(String k,String d){V4Prefs p=user;return p==null?d:p.get(k,d);}
 public static void put(String k,String s){V4Prefs p=user;if(p!=null&&!java.util.Objects.equals(s,p.get(k,null))){p.put(k,s);p.save();}}
 static int clamp(int n,int lo,int hi){return Math.max(lo,Math.min(hi,n));}
 static int fit(int w,int h,int desired){
  int chosen=100;for(int z:SIZES)if(z<=desired&&w*100>=765*z&&h*100>=503*z)chosen=z;return chosen;
 }
 public static double dpi(double base){return base*scale;}
 public static void resize(boolean flexible){
  int w=GameShell.frameWidth,h=GameShell.frameHeight;
  double prev=scale;
  scale=fit(w,h,want)/100.0;
  if(flexible){GameShell.canvasWidth=logical(w);GameShell.canvasHeight=logical(h);}
  else GameShell.leftMargin=Math.max(0,(w-(int)Math.round(765*scale))/2);
  GameShell.canvasScale=GameShell.canvasScale/prev*scale;
  V4Menu.cancel();
 }
 public static void canvas(Canvas c,int w,int h){c.setSize((int)Math.round(w*scale),(int)Math.round(h*scale));}
 public static int logical(int pos){return pos<0?pos:(int)((long)pos*100/Math.round(scale*100));}
 public static Graphics graphics(Graphics g){Graphics copy=g.create();if(copy instanceof Graphics2D)((Graphics2D)copy).scale(scale,scale);return copy;}
 static void setScale(int s){
  want=s;device.put("scale",""+s);device.save();
  if(GameShell.canvas!=null){GameShell.method3662();GameShell.fullRedraw=true;}
 }
 static boolean local(){
  if(GlobalJsonConfig.instance==null)return false;
  String ip=GlobalJsonConfig.instance.ip_address;
  if(!"127.0.0.1".equals(ip)&&!"localhost".equalsIgnoreCase(ip)&&!"::1".equals(ip))return false;
  try(ZipFile file=new ZipFile("server.jar")){return file.getEntry("lw4/server/ServerV4.class")!=null;}
  catch(Exception ignored){return false;}
 }
 static void send(String cmd){if(active&&paired&&client.gameState==30)API.DispatchCommand("::"+cmd);}
 public static boolean packet(int t,JagString msg,JagString sender){
  if(t!=0||msg==null||(sender!=null&&sender.length()!=0))return false;
  String line=msg.toString();if(!line.startsWith("LWV4|P|"))return false;
  if(!paired||!active)return true;
  String[] f=line.split("\\|",-1);
  amount=-1;state="";auto=false;
  if(f.length==5&&f[3].matches("OK|LOCK|PIN|OFF")&&f[4].matches("[01]")){
   try{long gp=Long.parseLong(f[2]);if((f[3].equals("OK")||f[3].equals("LOCK"))&&gp>=0)amount=gp;
    state=f[3];auto=f[4].equals("1");}catch(NumberFormatException ignored){}
  }
  return true;
 }
 // RT4 also emits OnLogin when setGameState(30) finishes a scene reload.
 static Object chartSocket;
 static String chartIdentity;
 public static void login(){
  boolean same=chartSocket!=null && chartSocket==Protocol.socket
      && (client.gameState==25||client.gameState==30)
      && !SceneGraph.dynamicMapRegion && !V4Map.instance && PlayerList.self!=null
      && PlayerList.self.username!=null && chartIdentity!=null
      && chartIdentity.equals(V4Prefs.profile(Path.of("").toAbsolutePath().normalize().toString(),PlayerList.self.username.toString()));
  resetState(same);
 }
 static void profile(String key){
  identity=key;chartIdentity=key;chartSocket=Protocol.socket;user=new V4Prefs(DIR,key);
  expanded="1".equals(pref("pouch","1"));paired=local();V4Skills.readLocalRules(paired);active=true;
 }
 static void camera(boolean save){
  if(user==null||Camera.cameraType!=1)return;
  if(save){if(!restored)return;
   String s=(int)Camera.yawTarget+","+(int)Camera.pitchTarget+","+Camera.ZOOM;
   put("camera",s);
  }else{
   String[] v=pref("camera","").split(",");
   if(v.length==3)try{
    int yaw=Integer.parseInt(v[0]),pitch=Integer.parseInt(v[1]),z=Integer.parseInt(v[2]);
    if(yaw>=0&&yaw<2048&&pitch>=128&&pitch<=383&&z>=1&&z<=2000){API.SetCameraYaw(yaw);API.SetCameraPitch(pitch);API.SetCameraZoom(z);}
   }catch(NumberFormatException ignored){}
   restored=true;
  }
 }
 public static void reset(){resetState(false);}
 static void resetState(boolean keepChart){
  // Consecutive rebuilds can finish before the next frame restores the UI profile.
  if(!keepChart){chartSocket=null;chartIdentity=null;}
  active=false;camera(true);paired=false;oldMap=mapFrame=mapVisible=panel=restored=false;
  V4Tabs.reset();V4Bank.reset();
  if(keepChart)V4Map.clearView();else V4Map.reset();
  V4Skills.reset();V4Text.reset();V4Menu.cancel();V4Layer.clear();V4Scene.clear();
  user=null;identity=null;amount=-1;coin=null;state="";nextHello=nextMap=nextSave=0;frames=retries=0;
  blur();queue.clear();
 }
 public static synchronized void blur(){dx=dy=0;queue.clear();}
 public static synchronized boolean rotate(double delta,boolean yaw){
  if(!active)return false;if(panel||V4Skills.open()||Camera.cameraType!=1||!GameShell.focusIn)return true;
  double z=delta*speed/100.0/scale;if(yaw)dx+=invX?-z:z;else dy+=invY?-z:z;return true;
 }
 static synchronized void advance(){
  if(Camera.cameraType!=1||!GameShell.focusIn){dx=dy=0;return;}
  double k=smooth?0.38:1.0;
  if(Math.abs(dx)>.05)API.SetCameraYaw(Camera.yawTarget+dx*k);
  if(Math.abs(dy)>.05)API.SetCameraPitch(Camera.pitchTarget+dy*k);
  dx*=1-k;dy*=1-k;
 }
 public static boolean zoom(int delta){
  if(!active)return false;
  if(delta!=0&&GameShell.focusIn&&!panel&&!mapVisible&&!underWidget&&!V4Skills.open()&&!Cs1ScriptRunner.aBoolean108&&Camera.cameraType==1)
   queue.offer(()->{if(GameShell.focusIn&&Camera.cameraType==1&&!panel&&!mapVisible&&!underWidget&&!V4Skills.open()&&!Cs1ScriptRunner.aBoolean108)API.SetCameraZoom(Camera.ZOOM+Integer.signum(delta)*step);});
  return true;
 }
 public static boolean key(KeyEvent e){
  if(!active||client.gameState!=30)return false;
  int k=e.getKeyCode();char ch=e.getKeyChar();
  if(k==KeyEvent.VK_F8||k==KeyEvent.VK_F7){
   queue.offer(()->{V4Menu.cancel();if(k==KeyEvent.VK_F8){if(V4Skills.open())V4Skills.toggle();panel=!panel;}else {panel=false;V4Skills.toggle();}});return true;
  }
  if(e.isControlDown()&&k==KeyEvent.VK_0){queue.offer(()->setScale(100));return true;}
  if(panel){if(k==KeyEvent.VK_ESCAPE)panel=false;return true;}
  if(V4Skills.open()){queue.offer(()->V4Skills.key(k,ch));return true;}
  if(k==KeyEvent.VK_ESCAPE&&Cs1ScriptRunner.aBoolean108){queue.offer(V4Menu::cancel);return true;}
  return false;
 }
 public static boolean typed(KeyEvent e){return active&&(panel||V4Skills.open());}
 public static boolean wheel(MouseWheelEvent e){
  if(!active||client.gameState!=30)return false;
  int x=logical(e.getX()),y=logical(e.getY()),d=e.getWheelRotation();
  if(panel)return true;
  if(Cs1ScriptRunner.aBoolean108){queue.offer(()->V4Menu.scroll(d));return true;}
  if(V4Skills.wheel(x,y,d)||V4Skills.open())return true;
  return mapVisible&&V4Map.wheel(x,y,d);
 }
 public static boolean mouse(MouseEvent e){
  if(!active||client.gameState!=30)return false;
  int x=logical(e.getX()),y=logical(e.getY()),b=e.getButton()==MouseEvent.BUTTON3?2:1;
  if(e.getButton()==MouseEvent.BUTTON2)return true;
  if(Cs1ScriptRunner.aBoolean108)return false;
  if(panel){queue.offer(()->setting(x,y));return true;}
  if(V4Skills.click(x,y,b)||V4Skills.open())return true;
  Rectangle r=coin;
  if(r!=null&&r.contains(x,y)){
   queue.offer(()->{if(b==2)send("pouch");else{expanded=!expanded;put("pouch",expanded?"1":"0");}});return true;
  }
  return mapVisible&&V4Map.click(x,y,b);
 }
 static void setting(int x,int y){
  int u=x-V4Layer.left,v=y-V4Layer.top;
  if(u<0||u>354||v<0||v>=314||v<32&&u>=316){panel=false;return;}
  if(v<38)return;
  int row=(v-38)/29,dir=u>=263?1:-1;
  if(row<3&&u<178)return;
  switch(row){
   case 0:int idx=0;while(idx<SIZES.length-1&&SIZES[idx]<want)idx++;setScale(SIZES[clamp(idx+dir,0,SIZES.length-1)]);return;
   case 1:speed=clamp(speed+dir*25,25,250);break;
   case 2:step=clamp(step+dir*10,10,150);break;
   case 3:invX=!invX;break;
   case 4:invY=!invY;break;
   case 5:smooth=!smooth;break;
   case 6:panel=false;V4Skills.toggle();return;
   case 7:dx=dy=0;invX=invY=smooth=false;speed=100;step=50;setScale(100);if(Camera.cameraType==1){API.SetCameraYaw(0);API.SetCameraPitch(128);API.SetCameraZoom(600);}break;
   default:return;
  }
  device.put("speed",""+speed);device.put("zoom",""+step);device.put("invX",invX?"1":"0");device.put("invY",invY?"1":"0");device.put("smooth",smooth?"1":"0");device.save();
 }
 public static void widget(Component c,int x,int y){
  if(c!=null&&c.id==(746<<16|73)&&y>0)V4Pouch.sidebarY=y;
  // The familiar socket is always attached. Only visible sprites occupy its slot.
  if(c!=null&&c.type==5&&c.id>>>16!=548&&x>=686&&x<762&&y>=124&&y<166&&c.width>4&&c.width<=65)V4Pouch.familiarDrawn=true;
  if(c!=null&&c.type==0&&(c.scrollMaxV>c.height||c.id>>>16==137||c.id>>>16==762||c.id>>>16==499)
    &&Mouse.lastMouseX>=x&&Mouse.lastMouseX<x+c.width&&Mouse.lastMouseY>=y&&Mouse.lastMouseY<y+c.height)scrollFrame=true;
 }
 public static void mini(int index,int y,int x,Component c){
  MiniMap.render(index,y,x,c);
  if(!state.isEmpty()&&MiniMap.state!=2&&MiniMap.state!=5){boolean fixed=(c.id>>>16)==548;
   V4Pouch.anchor(x,y,c.width,c.height,fixed,false);}
 }
 public static void map(int x,int y,int h,int w){mapFrame=true;V4Map.draw(x,y,h,w);}
 public static void start(){
  V4Scene.begin();
  if(PlayerList.self!=null&&PlayerList.self.username!=null&&PlayerList.self.username.length()>0){
   if(identity==null)profile(V4Prefs.profile(Path.of("").toAbsolutePath().normalize().toString(),PlayerList.self.username.toString()));
  }
  if(!active)return;
  V4Tabs.tick();V4Bank.tick();
  long now=System.currentTimeMillis();
  if(paired&&state.isEmpty()&&now>=nextHello&&retries<4){nextHello=now+5000;retries++;send("lwv4hello");}
  if(++frames>8&&!restored)camera(false);
  if(restored&&now>nextSave){nextSave=now+30000;camera(true);}
  for(int n=0;n<64;n++){Runnable action=queue.poll();if(action==null)break;action.run();}
  advance();px=-1;V4Pouch.sidebarY=Integer.MAX_VALUE;V4Pouch.familiarDrawn=false;mapFrame=scrollFrame=false;V4Text.begin();
  if(!GlRenderer.enabled){InterfaceList.fullRedrawAllInterfaces();GameShell.fullRedraw=true;}
 }
 public static void render(){
  if(!active)return;
  mapVisible=mapFrame;underWidget=scrollFrame;
  long now=System.currentTimeMillis();
  if(!state.isEmpty()){
   if(mapFrame&&(!oldMap||now>=nextMap)){send("lwv4map");nextMap=now+20000;}
   if(oldMap&&!mapFrame)send("lwv4idle");
  }
  oldMap=mapFrame;
  if(!Cs1ScriptRunner.aBoolean108)V4Layer.paint(GameShell.canvasWidth,GameShell.canvasHeight);else coin=null;
 }
}
