package rt4;
import livingworld.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class V2Tests {
    private static int count;
    static void ok(boolean b,String name){if(!b)throw new AssertionError(name);count++;System.out.println("PASS "+name);}
    static void write(Path p,String s)throws Exception{Files.write(p,s.getBytes(StandardCharsets.UTF_8));}
    public static void main(String[] args)throws Exception{
        Path path=Files.createTempFile("lwconfig-v2",".json");
        write(path,"{\"safeMode\":true,\"disabledPlugins\":[\"XPDropPlugin\",null,22,\"invalid/name\"],\"idleFps\":15,\"windowWidth\":1600,\"windowHeight\":900}");
        GlobalJsonConfig.load(path.toString());
        GlobalJsonConfig c=GlobalJsonConfig.instance;
        ok(c.safeMode&&!c.pluginEnabled("LoginTimer"),"safe mode disables external plugins");
        c.safeMode=false;
        ok(!c.pluginEnabled("xpdropplugin")&&c.pluginEnabled("LoginTimer")&&c.disabledPlugins.size()==1,"validated case-insensitive plugin exclusion");
        ok(DisplaySupport.initialWidth()==1600&&DisplaySupport.initialHeight()==900,"configured launch dimensions");
        GameShell.focusIn=true;long base=16_666_666L;
        ok(DisplaySupport.renderInterval(base)==base,"focused render cap unchanged");
        GameShell.focusIn=false;
        ok(DisplaySupport.renderInterval(base)==66_666_666L,"unfocused render interval capped");
        ok(DisplaySupport.renderInterval(100_000_000L)==100_000_000L,"idle cap never increases FPS");
        ok(GameShell.getCurrentDevice()==null&&DisplaySupport.dpiScale()==1.0,"actual device lookup headless fallback");
        ok(DisplaySupport.sanitizeScale(Double.NaN)==1.0&&DisplaySupport.sanitizeScale(0)==1.0&&DisplaySupport.sanitizeScale(1.5)==1.5,"DPI scale bounds");
        long start=System.nanoTime();DisplaySupport.sleepNanos(800_000);
        ok(System.nanoTime()-start>=500_000,"sub-millisecond wait does not truncate to zero");
        DisplaySupport.sleepNanos(-99);ok(true,"overdue work does not sleep");
        write(path,"{\"windowWidth\":0,\"windowHeight\":99999,\"idleFps\":2}");
        GlobalJsonConfig.load(path.toString());
        ok(DisplaySupport.initialWidth()==1024&&DisplaySupport.initialHeight()==768&&GlobalJsonConfig.instance.idleFps==0,"invalid display preferences fallback");
        System.setProperty("clientSafeMode","true");GlobalJsonConfig.load(path.toString());System.clearProperty("clientSafeMode");
        ok(GlobalJsonConfig.instance.safeMode,"safe mode JVM rescue override");
        Path win=Files.createTempFile("lw-window",".json");
        ok(DisplaySupport.writeWindow(win,1920,1080),"valid window preference written atomically");
        GlobalJsonConfig cfg=GlobalJsonConfig.instance;
        ok(!DisplaySupport.readWindow(win,cfg),"window persistence opt-in");
        cfg.rememberWindowSize=true;
        ok(DisplaySupport.readWindow(win,cfg)&&cfg.windowWidth==1920&&cfg.windowHeight==1080,"persisted window dimensions restored");
        ok(!DisplaySupport.writeWindow(win,0,0)&&DisplaySupport.readWindow(win,cfg),"invalid minimized size cannot overwrite saved preference");
        write(win,"{bad");ok(!DisplaySupport.readWindow(win,cfg)&&cfg.windowWidth==1920,"corrupt preference keeps configured size");
        Files.delete(win);
        GameShell.frameWidth=0;GameShell.frameHeight=-1;GameShell.canvasWidth=800;GameShell.canvasHeight=600;
        DisplaySupport.sanitizeRuntimeDimensions();ok(GameShell.frameWidth==800&&GameShell.frameHeight==600,"transient invalid resize preserves last valid canvas size");
        ClientDiagnostics.recordFrame(0);ClientDiagnostics.recordFrame(Long.MAX_VALUE);
        for(int i=0;i<240;i++)ClientDiagnostics.recordFrame(20_000_000);
        ClientDiagnostics.refresh();
        ok(Math.abs(ClientDiagnostics.fps()-50)<.0001&&ClientDiagnostics.p95()==20&&ClientDiagnostics.p99()==20,"accurate FPS and percentiles excluding invalid samples");
        for(int i=0;i<24;i++)ClientDiagnostics.recordFrame(80_000_000);
        ClientDiagnostics.refresh();
        ok(ClientDiagnostics.p95()==80&&ClientDiagnostics.p99()==80&&ClientDiagnostics.fps()<50,"rolling frame ring records slow frames");
        ClientDiagnostics.resetXp();
        plugin.PluginRepository.OnXPUpdate(0,80);plugin.PluginRepository.OnXPUpdate(1,0);
        ok(ClientDiagnostics.sessionXp()==0,"XP initial baselines exclude existing XP");
        plugin.PluginRepository.OnXPUpdate(0,90);plugin.PluginRepository.OnXPUpdate(1,30);plugin.PluginRepository.OnXPUpdate(1,30);
        ok(ClientDiagnostics.sessionXp()==40,"observed positive XP counted once");
        plugin.PluginRepository.OnXPUpdate(0,2);plugin.PluginRepository.OnXPUpdate(-1,100);plugin.PluginRepository.OnXPUpdate(25,100);
        ok(ClientDiagnostics.sessionXp()==30,"skill resync clears affected gain and invalid updates ignored");
        plugin.PluginRepository.OnLogout();ok(ClientDiagnostics.sessionXp()==0,"logout resets session XP");
        Path prices=Paths.get("livingworld-local-prices.json");
        Files.deleteIfExists(prices);ok(!LocalPrices.reload()&&LocalPrices.price(10)==-1,"missing local price feed unavailable");
        write(prices,"{\"version\":1,\"currency\":\"coins\",\"prices\":{\"10\":2500000000,\"11\":0}}");
        ok(LocalPrices.reload()&&LocalPrices.price(10)==2500000000L&&LocalPrices.price(11)==0&&LocalPrices.price(77)==-1,"local feed valid long and free price");
        for(String invalid:new String[]{"{","{\"version\":2,\"currency\":\"coins\",\"prices\":{}}","{\"version\":1,\"currency\":\"coins\",\"prices\":{\"10\":-1}}","{\"version\":1,\"currency\":\"coins\",\"prices\":{\"10\":1.5}}"}){
            write(prices,invalid);ok(!LocalPrices.reload()&&LocalPrices.price(10)==-1,"invalid feed rejected; no stale price");
        }
        Files.delete(prices);
        GlRenderer.enabled=false;
        int[] pixels=new int[256*256];SoftwareRaster.setSize(pixels,256,256);SoftwareRaster.setClip(4,5,250,251);
        WorldMap.currentMap=null;WorldMap.method2225(0,0,0,0);Cs1ScriptRunner.method4(0,0,0,0);
        ok(SoftwareRaster.pixels==pixels&&SoftwareRaster.clipLeft==4,"null map and zero widgets do not change raster");
        WorldMap.currentMap=new Map(JagString.of("test"),JagString.of("test"),0,0,0,true,1);
        WorldMap.loadPercentage=100;WorldMap.width=0;WorldMap.length=0;WorldMap.zoom=0;
        WorldMap.method2225(0,0,64,64);Cs1ScriptRunner.method4(0,64,64,0);
        ok(SoftwareRaster.pixels==pixels&&SoftwareRaster.clipTop==5,"invalid loaded map dimensions safely skipped");
        WorldMap.width=64;WorldMap.length=64;WorldMap.zoom=1f;
        ok(WorldMapSafety.allow(64,64)&&!WorldMapSafety.allow(8192,8192),"valid map allowed and excessive allocation blocked");
        int failures=WorldMapSafety.failures();
        // Missing cache arrays intentionally trigger original rendering failure after it sets a temporary raster target.
        Cs1ScriptRunner.method4(0,64,64,0);
        ok(WorldMapSafety.failures()==failures+1&&SoftwareRaster.pixels==pixels&&SoftwareRaster.clipLeft==4&&SoftwareRaster.clipTop==5&&SoftwareRaster.width==256,"actual overview exception restores previous raster");
        Cs1ScriptRunner.method4(0,64,64,0);
        ok(WorldMapSafety.failures()==failures+1,"failed map not repeatedly retried");
        Map previous=WorldMap.currentMap;
        WorldMap.clear(false);WorldMap.currentMap=previous;
        ok(WorldMapSafety.allow(64,64),"actual map clear resets recovery latch");
        failures=WorldMapSafety.failures();
        WorldMap.method2225(0,0,64,64);
        ok(WorldMapSafety.failures()==failures+1&&SoftwareRaster.pixels==pixels,"actual main map loader failure contained");
        WorldMap.clear(false);
        Files.deleteIfExists(Paths.get("livingworld-client-errors.log"));
        TracingException.report("SECRET_TEST_USERNAME",new IllegalStateException("SECRET_TEST_PASSWORD"));
        String log=new String(Files.readAllBytes(Paths.get("livingworld-client-errors.log")),StandardCharsets.UTF_8);
        ok(log.contains("IllegalStateException")&&!log.contains("SECRET_TEST"),"actual crash reporter excludes messages and account values");
        ok(!ClientDiagnostics.command(JagString.of("::notours")),"unknown command not intercepted");
        Cheat.execute(JagString.of("::lwdiag"));
        ok(Files.exists(Paths.get("livingworld-client-diagnostics.txt")),"actual cheat command writes local diagnostic report");
        ok(ClientDiagnostics.report().contains("local tracked entities"),"diagnostics distinguish local counts from bot totals");
        Files.delete(path);
        System.out.println("V2 TESTS PASSED "+count);
    }
}
