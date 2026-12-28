package rt4;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Drives the real client by sending its own canvas mouse and key events. Usage: WinCheck sd|small|full OUT_DIR [client args] */
public class WinCheck {
    static int pass,fail,warn;static String out,run;
    static String state(){
        String s="gs="+client.gameState+" hd="+GlRenderer.enabled+" canvas="+GameShell.canvas.getWidth()+"x"+GameShell.canvas.getHeight();
        if(PlayerList.self!=null&&client.gameState==30)s+=" pos="+x()+","+z()+","+Player.plane+" map="+V4Map.mode+" open="+open()
            +" name="+V4Dungeons.name(x(),z())+" layer="+(V4Map.local==null?"-":V4Map.local.w+"x"+V4Map.local.h+(V4Map.local.whole?" whole":""))+" surface="+V4Map.surfaceX+","+V4Map.surfaceZ;
        return s;
    }
    static int x(){return Camera.originX+(PlayerList.self.xFine>>7);}
    static int z(){return Camera.originZ+(PlayerList.self.zFine>>7);}
    static boolean open(){return V4Map.frame!=0&&System.nanoTime()-V4Map.frame<420000000L;}
    static void log(String s){System.out.println("WIN "+run+" "+s);System.out.flush();}
    static void check(String s,boolean ok){if(ok)pass++;else fail++;log((ok?"PASS ":"FAIL ")+s+" | "+state());}
    interface Test{boolean ok();}
    static boolean await(int ms,Test t)throws Exception{long end=System.currentTimeMillis()+ms;do{try{if(t.ok())return true;}catch(RuntimeException e){}Thread.sleep(100);}while(System.currentTimeMillis()<end);return false;}
    static int raw(int v){int r=v;while(V4.logical(r)<v)r++;return r;}
    static void send(AWTEvent e)throws Exception{EventQueue.invokeAndWait(()->((java.awt.Component)e.getSource()).dispatchEvent(e));}
    static void click(int x,int y)throws Exception{
        Canvas c=GameShell.canvas;int i=raw(x),j=raw(y);
        send(new MouseEvent(c,MouseEvent.MOUSE_MOVED,System.currentTimeMillis(),0,i,j,0,false));Thread.sleep(300);
        send(new MouseEvent(c,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),InputEvent.BUTTON1_DOWN_MASK,i,j,1,false,MouseEvent.BUTTON1));Thread.sleep(80);
        send(new MouseEvent(c,MouseEvent.MOUSE_RELEASED,System.currentTimeMillis(),0,i,j,1,false,MouseEvent.BUTTON1));Thread.sleep(500);
    }
    /** Coordinates of the 765 by 503 page, centred in a larger window. */
    static void page(int x,int y)throws Exception{click(x+(GameShell.canvasWidth-765)/2,y+(GameShell.canvasHeight-503)/2);}
    static void key(int code)throws Exception{
        Canvas c=GameShell.canvas;char ch=code==8?'\b':'\n';
        send(new KeyEvent(c,KeyEvent.KEY_PRESSED,System.currentTimeMillis(),0,code,ch));
        send(new KeyEvent(c,KeyEvent.KEY_TYPED,System.currentTimeMillis(),0,0,ch));
        send(new KeyEvent(c,KeyEvent.KEY_RELEASED,System.currentTimeMillis(),0,code,ch));Thread.sleep(45);
    }
    static void type(String s)throws Exception{for(char ch:s.toCharArray()){send(new KeyEvent(GameShell.canvas,KeyEvent.KEY_TYPED,System.currentTimeMillis(),0,0,ch));Thread.sleep(45);}}
    static void shot(String name){
        try{
            Frame f=GameShell.frame;f.setAlwaysOnTop(true);f.toFront();Thread.sleep(700);
            Point p=GameShell.canvas.getLocationOnScreen();
            BufferedImage i=new Robot().createScreenCapture(new Rectangle(p.x,p.y,GameShell.canvas.getWidth(),GameShell.canvas.getHeight()));
            javax.imageio.ImageIO.write(i,"png",new File(out,run+"-"+name+".png"));f.setAlwaysOnTop(false);
        }catch(Exception e){warn++;log("no picture "+name+": "+e);}
    }
    static void orb()throws Exception{if(run.equals("full"))click(GameShell.canvasWidth-24,149);else click(543,139);}
    static void close()throws Exception{if(run.equals("full"))click(GameShell.canvasWidth-18,18);else click(745,18);await(3000,()->!open());}
    static void visit(String label,int x,int z,int p,int mode,String name,int sx,int sz)throws Exception{
        type("::tele "+x+" "+z+" "+p);key(10);
        if(!await(15000,()->x()==x&&z()==z&&Player.plane==p)){check(label+": arrive",false);return;}
        Thread.sleep(2500);orb();
        await(8000,()->open()&&V4Map.mode==mode&&(sx==0||V4Map.surfaceX==sx));Thread.sleep(500);
        boolean dungeon=name!=null;
        check(label,open()&&V4Map.mode==mode&&(!dungeon||V4Map.local.whole&&V4Map.local.covers(x,z)&&name.equals(V4Dungeons.name(x,z)))
            &&(sx==0||V4Map.surfaceX==sx&&V4Map.surfaceZ==sz));
        if(label.equals("Falador Mole Lair"))check("the mole lair leaves out its neighbours",V4Map.local.w==64&&V4Map.local.h==128);
        shot(label);
        if(sx!=0){
            click(V4Map.buttonX(5)+8,18);Thread.sleep(700);check(label+": Surface button",V4Map.browsingSurface&&open());shot(label+"-surface");
            click(V4Map.buttonX(5)+8,18);Thread.sleep(500);check(label+": Return button",!V4Map.browsingSurface&&open());
        }
        close();check(label+": map closes",!open());
    }
    static void go()throws Exception{
        boolean hd=!run.equals("sd");
        check("login screen",await(120000,()->client.gameState==10));Thread.sleep(3000);shot("start");
        boolean big=GameShell.canvasWidth>765;
        if(hd!=GlRenderer.enabled||hd&&big!=run.equals("full")){
            page(381,346);Thread.sleep(800);
            page(run.equals("sd")?220:run.equals("small")?303:456,119);
            await(8000,()->GlRenderer.enabled==hd);Thread.sleep(1200);shot("mode");
            page(335,348);Thread.sleep(1000);shot("kept");page(381,422);Thread.sleep(800);
        }
        check("display mode",GlRenderer.enabled==hd&&(!run.equals("full")||GameShell.canvasWidth>765));
        page(381,183);Thread.sleep(1200);page(381,277);for(int i=0;i<14;i++)key(8);type("maptester");
        page(381,339);for(int i=0;i<10;i++)key(8);type("test123");key(10);
        check("log in",await(40000,()->client.gameState==30));Thread.sleep(4000);shot("welcome");
        page(383,349);Thread.sleep(3000);
        type("::god");key(10);Thread.sleep(1500); // Monsters attack in some of these places.
        visit("Edgeville Dungeon",3097,9869,0,3,"Edgeville Dungeon",3097,3469);
        visit("Varrock Sewers",3237,9860,0,3,"Varrock Sewers",3236,3458);
        visit("Brimhaven Dungeon",2713,9565,0,3,"Brimhaven Dungeon",2745,3152);
        visit("Falador Mole Lair",1760,5185,0,3,"Falador Mole Lair",0,0);
        visit("Taverley Dungeon",2884,9800,0,2,null,0,0);
        visit("Lumbridge",3222,3218,0,1,null,0,0);
        visit("Upstairs in Lumbridge",3207,3222,1,3,null,0,0);
        check("upstairs keeps the nearby map",V4Map.local==null||!V4Map.local.whole);
        // Last, because its monsters attack and the game keeps the map shut in combat.
        visit("God Wars Dungeon",2882,5310,2,3,"God Wars Dungeon",2915,3746);
    }
    public static void main(String[] a)throws Exception{
        run=a[0];out=a[1];new File(out).mkdirs();
        Thread t=new Thread(()->{
            try{await(60000,()->GameShell.canvas!=null);go();}
            catch(Throwable e){fail++;e.printStackTrace(System.out);}
            log("RESULT pass="+pass+" fail="+fail+" pictures missed="+warn);
            Runtime.getRuntime().halt(fail==0?0:1);
        });t.setDaemon(true);t.start();
        livingworld.ClientLauncher.main(java.util.Arrays.copyOfRange(a,2,a.length));
    }
}
