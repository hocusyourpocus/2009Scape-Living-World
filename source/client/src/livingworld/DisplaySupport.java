package livingworld;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import com.google.gson.*;
import java.util.concurrent.locks.LockSupport;
import rt4.GameShell;
import rt4.GlobalJsonConfig;

/** Uses the actual canvas graphics configuration, never a fabricated UI transform. */
public final class DisplaySupport {
    private DisplaySupport(){}
    public static GraphicsDevice currentDevice() {
        try {
            if (GameShell.canvas!=null && GameShell.canvas.getGraphicsConfiguration()!=null)
                return GameShell.canvas.getGraphicsConfiguration().getDevice();
            Frame f=GameShell.fullScreenFrame!=null?GameShell.fullScreenFrame:GameShell.frame;
            if(f!=null && f.getGraphicsConfiguration()!=null) return f.getGraphicsConfiguration().getDevice();
            if(!GraphicsEnvironment.isHeadless()) return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        } catch(RuntimeException ignored) {}
        return null;
    }
    public static double sanitizeScale(double scale) {
        return Double.isFinite(scale)&&scale>=0.5&&scale<=8?scale:1.0;
    }
    public static double dpiScale() {
        try {
            GraphicsConfiguration config=GameShell.canvas==null?null:GameShell.canvas.getGraphicsConfiguration();
            if(config==null) {
                GraphicsDevice device=currentDevice();
                if(device!=null) config=device.getDefaultConfiguration();
            }
            if(config!=null) return sanitizeScale(config.getDefaultTransform().getScaleX());
        } catch(RuntimeException ignored) {}
        return 1.0;
    }
    private static final Path WINDOW=Paths.get("livingworld-client-window.json");
    static boolean validWindow(int w,int h){return w>=765&&w<=4096&&h>=503&&h<=2160;}
    public static boolean readWindow(Path path,GlobalJsonConfig c) {
        if(c==null||!c.rememberWindowSize)return false;
        try {
            if(!Files.isRegularFile(path)||Files.size(path)>4096)return false;
            try(Reader reader=Files.newBufferedReader(path,StandardCharsets.UTF_8)){
                JsonObject o=new Gson().fromJson(reader,JsonObject.class);
                if(o.get("version").getAsBigDecimal().intValueExact()!=1)return false;
                int w=o.get("width").getAsBigDecimal().intValueExact(),h=o.get("height").getAsBigDecimal().intValueExact();
                if(!validWindow(w,h))return false;
                c.windowWidth=w;c.windowHeight=h;return true;
            }
        }catch(IOException|RuntimeException e){return false;}
    }
    public static boolean writeWindow(Path path,int w,int h) {
        if(!validWindow(w,h))return false;
        Path temp=null;
        try {
            path=path.toAbsolutePath();
            temp=Files.createTempFile(path.getParent(),".lw-window-",".tmp");
            Files.write(temp,("{\"version\":1,\"width\":"+w+",\"height\":"+h+"}\n").getBytes(StandardCharsets.UTF_8));
            Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            return true;
        }catch(IOException|RuntimeException e){return false;}
        finally{if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
    public static void restoreWindowPreference(GlobalJsonConfig c){readWindow(WINDOW,c);}
    public static void saveWindowPreference(){
        GlobalJsonConfig c=GlobalJsonConfig.instance;
        Frame f=GameShell.frame;
        if(c==null||!c.rememberWindowSize||f==null||GameShell.fullScreenFrame!=null)return;
        try {
            if(f.getExtendedState()!=Frame.NORMAL)return;
            Insets in=f.getInsets();
            int w=f.getWidth()-in.left-in.right,h=f.getHeight()-in.top-in.bottom;
            writeWindow(WINDOW,w,h);
        }catch(RuntimeException ignored){}
    }
    public static void sanitizeRuntimeDimensions(){
        if(GameShell.frameWidth<=0||GameShell.frameHeight<=0) {
            GameShell.frameWidth=GameShell.canvasWidth>0?GameShell.canvasWidth:765;
            GameShell.frameHeight=GameShell.canvasHeight>0?GameShell.canvasHeight:503;
        }
    }
    public static int initialWidth(){return GlobalJsonConfig.instance==null?1024:GlobalJsonConfig.instance.windowWidth;}
    public static int initialHeight(){return GlobalJsonConfig.instance==null?768:GlobalJsonConfig.instance.windowHeight;}
    public static long renderInterval(long base) {
        GlobalJsonConfig c=GlobalJsonConfig.instance;
        return !GameShell.focusIn&&c!=null&&c.idleFps>=5?Math.max(base,1_000_000_000L/c.idleFps):base;
    }
    public static void sleepNanos(long nanos) {
        if(nanos>0) LockSupport.parkNanos(Math.min(nanos,20_000_000L));
        // The legacy engine does not use interruption as a shutdown mechanism.
        // Clear an interrupt so it cannot make every subsequent park spin.
        Thread.interrupted();
    }
}
