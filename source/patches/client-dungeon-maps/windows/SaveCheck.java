package rt4;

import java.io.File;
import java.nio.file.*;
import static rt4.WinCheck.*;

/** Logs in and out five times within seconds, moving each time, and checks that the move was kept. Usage: SaveCheck OUT_DIR, from the world folder in SD. */
public class SaveCheck {
    static final int[][] SPOTS={{3222,3218,0},{3210,3424,0},{2964,3378,0},{3093,3493,0},{2757,3477,0},{3164,3485,0}};
    static boolean near(int[] s){return Math.abs(x()-s[0])<=2&&Math.abs(z()-s[1])<=2&&Player.plane==s[2];}
    static String saved()throws Exception{
        String t=Files.readString(Path.of("data/players/maptester.json"));int i=t.indexOf("\"location\"");
        return i<0?"?":t.substring(i,Math.min(t.length(),i+40)).replaceAll("[^0-9,]","");
    }
    static void login()throws Exception{
        page(381,183);Thread.sleep(700);page(381,277);for(int i=0;i<14;i++)key(8);type("maptester");
        page(381,339);for(int i=0;i<10;i++)key(8);type("test123");key(10);
        if(!WinCheck.await(40000,()->client.gameState==30&&PlayerList.self!=null))throw new Exception("No login: "+state());
    }
    static void go()throws Exception{
        check("login screen",WinCheck.await(120000,()->client.gameState==10));Thread.sleep(3000);
        if(GlRenderer.enabled)throw new Exception("Start this check in SD");
        int[] last=null;
        for(int i=0;i<SPOTS.length;i++){
            login();long in=System.currentTimeMillis();Thread.sleep(2500);
            if(last!=null){int[] l=last;check("login "+(i+1)+" returns to "+l[0]+","+l[1],near(l));}
            page(383,349);Thread.sleep(1500);
            int[] s=SPOTS[i];type("::tele "+s[0]+" "+s[1]+" "+s[2]);key(10);
            if(!WinCheck.await(8000,()->near(s))){check("move "+(i+1),false);shot("move"+i);}
            if(i==0)shot("save-test");
            page(752,12);Thread.sleep(700);page(641,376);
            boolean out=WinCheck.await(15000,()->client.gameState==10);
            check("log out "+(i+1)+" after "+(System.currentTimeMillis()-in)/1000+"s",out);
            Thread.sleep(2500);
            check("file "+(i+1)+" holds the move, has "+saved(),saved().startsWith(s[0]+","+s[1]));
            last=s;
        }
    }
    public static void main(String[] a)throws Exception{
        run="save";out=a[0];new File(out).mkdirs();
        Thread t=new Thread(()->{
            try{WinCheck.await(60000,()->GameShell.canvas!=null);go();}
            catch(Throwable e){fail++;e.printStackTrace(System.out);}
            log("RESULT pass="+pass+" fail="+fail);
            Runtime.getRuntime().halt(fail==0?0:1);
        });t.setDaemon(true);t.start();
        livingworld.ClientLauncher.main(new String[0]);
    }
}
