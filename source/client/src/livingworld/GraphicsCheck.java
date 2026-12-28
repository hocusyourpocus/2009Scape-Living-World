package livingworld;
import java.awt.*;

/** AWT initialization is intentionally deferred until the bootstrap has configured scaling. */
public final class GraphicsCheck {
    private GraphicsCheck(){}
    public static boolean check(boolean verbose) {
        try {
            if(GraphicsEnvironment.isHeadless()) {
                System.err.println("[Client graphics] No graphical desktop available; run with a full desktop Java runtime and a usable display.");
                return false;
            }
            Toolkit.getDefaultToolkit();
            GraphicsDevice device=GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            GraphicsConfiguration cfg=device.getDefaultConfiguration();
            if(cfg==null)return false;
            if(verbose){
                DisplayMode mode=device.getDisplayMode();
                System.out.println("[Client graphics] AWT ready; display "+mode.getWidth()+"x"+mode.getHeight()+
                    ", DPI transform "+cfg.getDefaultTransform().getScaleX()+"x"+cfg.getDefaultTransform().getScaleY());
            }
            return true;
        }catch(RuntimeException|LinkageError e){
            System.err.println("[Client graphics] AWT initialization failed ("+e.getClass().getSimpleName()+"). Verify that Java includes its desktop graphics libraries and can access the display.");
            return false;
        }catch(java.awt.AWTError e){
            System.err.println("[Client graphics] Cannot access the graphical display.");
            return false;
        }
    }
}
