package plugin;
import rt4.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.awt.Canvas;
public class V2PluginTests {
    static int count;
    static void ok(boolean b,String n){if(!b)throw new AssertionError(n);count++;System.out.println("PASS "+n);}
    static class Bad extends Plugin {
        int calls,draws;
        public void Init(){}
        public void Update(){calls++;throw new IllegalStateException("secret synthetic");}
        public void Draw(long dt){draws++;}
    }
    static class Good extends Plugin {
        int calls;
        public void Init(){}
        public void Update(){calls++;}
    }
    public static void main(String[] a)throws Exception{
        GameShell.canvas=new Canvas();
        Path config=Files.createTempFile("v2config",".json");
        Files.write(config,("{\"safeMode\":true,\"pluginsFolder\":\""+a[0].replace("\\","\\\\")+"\"}").getBytes(StandardCharsets.UTF_8));
        GlobalJsonConfig.load(config.toString());PluginRepository.Init();
        ok(PluginRepository.loadedCount()==0,"safe mode prevents actual external plugin loading");
        GlobalJsonConfig.instance.safeMode=false;
        GlobalJsonConfig.instance.disabledPlugins=java.util.Collections.singleton("xpdropplugin");
        PluginRepository.Init();
        ok(PluginRepository.loadedCount()==5,"actual plugin directory filter loads five remaining plugins");
        GlobalJsonConfig.instance.safeMode=true;PluginRepository.reloadPlugins();
        ok(PluginRepository.loadedCount()==0&&GameShell.canvas.getMouseListeners().length==0&&GameShell.canvas.getKeyListeners().length==0,"safe reload unloads and detaches plugin listeners");
        GlobalJsonConfig.instance.safeMode=false;
        Bad bad=new Bad();Good good=new Good();
        PluginRepository.registerPlugin(new PluginInfo("test","bad",1),bad);PluginRepository.registerPlugin(new PluginInfo("test","good",1),good);
        for(int i=0;i<20;i++)PluginRepository.Update();
        ok(bad.calls==8&&good.calls==20&&PluginRepository.quarantinedCount()==1,"actual repeated failing hook quarantined; healthy plugin continues");
        PluginRepository.Draw();
        ok(bad.draws==1,"only defective hook disabled, independent callbacks preserved");
        System.out.println("V2 PLUGIN TESTS PASSED "+count);
    }
}
