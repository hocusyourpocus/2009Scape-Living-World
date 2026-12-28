package rt4;
import livingworld.ClientDiagnostics;

/** Guard transient invalid widgets and restore the software target after an isolated map failure. */
public final class WorldMapSafety {
    private WorldMapSafety(){}
    private static Map failed;
    private static int failures;
    public static void reset(){failed=null;}
    public static int failures(){return failures;}
    public static boolean allow(int w,int h){
        if(w<=0||h<=0||w>8192||h>8192||(long)w*h>16_777_216L)return false;
        if(WorldMap.currentMap==null||WorldMap.currentMap==failed)return false;
        return WorldMap.loadPercentage<100||(WorldMap.width>0&&WorldMap.length>0&&WorldMap.zoom>0&&Float.isFinite(WorldMap.zoom));
    }
    public static final class Target {
        final int[] pixels=SoftwareRaster.pixels,starts=SoftwareRaster.anIntArray295, widths=SoftwareRaster.anIntArray296;
        final int w=SoftwareRaster.width,h=SoftwareRaster.height,l=SoftwareRaster.clipLeft,t=SoftwareRaster.clipTop,r=SoftwareRaster.clipRight,b=SoftwareRaster.clipBottom;
        public void restore(){
            SoftwareRaster.pixels=pixels;SoftwareRaster.width=w;SoftwareRaster.height=h;
            SoftwareRaster.clipLeft=l;SoftwareRaster.clipTop=t;SoftwareRaster.clipRight=r;SoftwareRaster.clipBottom=b;
            SoftwareRaster.anIntArray295=starts;SoftwareRaster.anIntArray296=widths;
        }
    }
    public static void failed(Target target,RuntimeException e){
        target.restore();
        failed=WorldMap.currentMap;failures++;
        ClientDiagnostics.recordError("worldMap",e);
        // Never suppress native GL-state failures: the renderer still needs its normal recovery.
        if(GlRenderer.enabled)throw e;
    }
}
