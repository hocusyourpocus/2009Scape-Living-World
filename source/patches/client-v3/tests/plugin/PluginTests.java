package plugin;
import plugin.api.API;
import plugin.api.MiniMenuEntry;
import rt4.*;
import java.awt.Canvas;
import java.awt.event.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import livingworld.ClientTiming;

public class PluginTests {
    private static int passed;
    private static void ok(boolean b,String n){if(!b)throw new AssertionError(n);passed++;System.out.println("PASS "+n);}
    private static Field field(Class<?> c,String n)throws Exception{Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}
    private static Object value(Object o,String n)throws Exception{return field(o.getClass(),n).get(o);}
    private static void set(Object o,String n,Object v)throws Exception{field(o.getClass(),n).set(o,v);}
    private static void write(Path p,Object data)throws Exception{try(ObjectOutputStream o=new ObjectOutputStream(Files.newOutputStream(p))){o.writeObject(data);}}
    private static Map<?,?> read(Path p)throws Exception{try(ObjectInputStream i=new ObjectInputStream(Files.newInputStream(p))){return(Map<?,?>)i.readObject();}}
    private static void config(Path p)throws Exception{
        Path c=Files.createTempFile("lw-plugins",".json");
        String text="{\"pluginsFolder\":\""+p.toString().replace("\\","\\\\")+"\",\"fps\":60}";
        Files.write(c,text.getBytes(StandardCharsets.UTF_8));GlobalJsonConfig.load(c.toString());
    }
    private static class Healthy extends Plugin {
        int count;long delta=-1;long late=-1;String command;String[] args;
        @Override public void Init(){}
        @Override public void Update(){count++;}
        @Override public void Draw(long dt){count++;delta=dt;}
        @Override public void LateDraw(long dt){count++;late=dt;}
        @Override public void OnLogin(){count++;}
        @Override public void OnLogout(){count++;}
        @Override public void OnXPUpdate(int s,int xp){count++;}
        @Override public void OnVarpUpdate(int id,int v){count++;}
        @Override public void NPCOverheadDraw(Npc n,int x,int y){count++;}
        @Override public void PlayerOverheadDraw(Player n,int x,int y){count++;}
        @Override public void OnKillingBlowNPC(int a,int b,int c){count++;}
        @Override public void ComponentDraw(int i,Component c,int x,int y){count++;}
        @Override public void DrawMiniMenu(MiniMenuEntry e){count++;}
        @Override public void OnMiniMenuCreate(MiniMenuEntry[] e){count++;}
        @Override public void ProcessCommand(String c,String[] a){count++;command=c;args=a;}
    }
    private static class Broken extends Healthy {
        private void fail(){throw new IllegalStateException("synthetic");}
        @Override public void Update(){fail();}
        @Override public void Draw(long dt){fail();}
        @Override public void LateDraw(long dt){throw new NoSuchMethodError("synthetic");}
        @Override public void OnLogin(){fail();}
        @Override public void OnLogout(){fail();}
        @Override public void OnXPUpdate(int s,int xp){fail();}
        @Override public void OnVarpUpdate(int id,int v){fail();}
        @Override public void NPCOverheadDraw(Npc n,int x,int y){fail();}
        @Override public void PlayerOverheadDraw(Player n,int x,int y){fail();}
        @Override public void OnKillingBlowNPC(int a,int b,int c){fail();}
        @Override public void ComponentDraw(int i,Component c,int x,int y){fail();}
        @Override public void DrawMiniMenu(MiniMenuEntry e){fail();}
        @Override public void ProcessCommand(String c,String[] a){fail();}
        @Override public void OnMiniMenuCreate(MiniMenuEntry[] e){fail();}
    }
    public static void main(String[] args)throws Exception{
        GameShell.canvas=new Canvas();
        Path p=Paths.get(args[0]).toAbsolutePath();
        HashMap<String,Object> data=new HashMap<>();data.put("login-user","test-local");data.put("login-pass","synthetic-not-real");data.put("test-preference",42);
        write(p.resolve("plsto"),data);
        config(p);PluginRepository.Init();
        int expected=Integer.parseInt(args[1]);
        ok(PluginRepository.loadedPlugins.size()==expected,"all expected bundled/fixture plugins load");
        ok(!PluginRepository.pluginStorage.containsKey("login-pass")&&read(p.resolve("plsto")).get("login-pass")==null,"legacy password scrubbed from readable settings");
        ok((Integer)read(p.resolve("plsto")).get("test-preference")==42,"unrelated settings preserved");
        API.StoreData("test-preference",43);PluginRepository.SaveStorage();
        ok((Integer)read(p.resolve("plsto")).get("test-preference")==43,"atomic settings save");
        // Force a write failure (settings path becomes a directory), then retry.
        Path target=p.resolve("plsto"),backup=p.resolve("synthetic-settings-backup");
        Files.move(target,backup);Files.createDirectory(target);
        API.StoreData("test-preference",44);PluginRepository.SaveStorage();
        ok(PluginRepository.pluginStorage.containsKey("_keystoreDirty"),"dirty survives failed write");
        Files.delete(target);Files.move(backup,target);PluginRepository.SaveStorage();
        ok((Integer)read(target).get("test-preference")==44,"retry persists settings");
        int keys=GameShell.canvas.getKeyListeners().length,mice=GameShell.canvas.getMouseListeners().length,wheels=GameShell.canvas.getMouseWheelListeners().length;
        int registered=API.registeredKeyListeners.size()+API.registeredMouseListeners.size()+API.registeredWheelListeners.size();
        for(int i=0;i<20;i++){PluginRepository.reloadPlugins();ok(PluginRepository.loadedPlugins.size()==expected,"reload "+(i+1)+" loaded count");}
        ok(GameShell.canvas.getKeyListeners().length==keys&&GameShell.canvas.getMouseListeners().length==mice&&GameShell.canvas.getMouseWheelListeners().length==wheels,"listener counts stable after 20 reloads");
        Canvas old=GameShell.canvas;GameShell.canvas=new Canvas();PluginRepository.reloadPlugins();
        ok(old.getKeyListeners().length==0&&old.getMouseListeners().length==0&&old.getMouseWheelListeners().length==0,"old canvas listeners detached");
        ok(GameShell.canvas.getKeyListeners().length==keys&&GameShell.canvas.getMouseListeners().length==mice&&GameShell.canvas.getMouseWheelListeners().length==wheels,"new canvas listeners reattached");
        ok(API.registeredKeyListeners.size()+API.registeredMouseListeners.size()+API.registeredWheelListeners.size()==registered,"registered listener list stable");
        ListCheck.check(PluginRepository.class);
        // Test original callback API using real repository, with controlled plugins only.
        PluginRepository.loadedPlugins.clear();Healthy good=new Healthy();
        PluginRepository.registerPlugin(new PluginInfo("test","bad",1),new Broken());
        PluginRepository.registerPlugin(new PluginInfo("test","good",1),good);
        PluginRepository.Update();PluginRepository.Draw();PluginRepository.LateDraw();
        ok(good.count==3&&good.delta==0&&good.late==0,"fault isolation and first-frame delta");
        Thread.sleep(12);PluginRepository.Draw();PluginRepository.LateDraw();
        ok(good.delta>=0&&good.delta<500&&good.late>=0&&good.late<500,"monotonic frame deltas bounded");
        int count=good.count;PluginRepository.ProcessCommand(null);PluginRepository.ProcessCommand(JagString.of("   "));
        ok(good.count==count,"blank commands ignored");
        PluginRepository.ProcessCommand(JagString.of("::test  one   two"));
        ok("::test".equals(good.command)&&good.args.length==2&&"two".equals(good.args[1]),"command argument parsing");
        PluginRepository.OnXPUpdate(1,10);PluginRepository.OnVarpUpdate(1,2);
        PluginRepository.NPCOverheadDraw(null,0,0);PluginRepository.PlayerOverheadDraw(null,0,0);
        PluginRepository.OnKillingBlowNPC(1,2,3);PluginRepository.ComponentDraw(0,null,0,0);PluginRepository.DrawMiniMenu(null);
        ok(good.count==count+8,"seven independent callbacks continue after exception");
        client.gameState=30;count=good.count;PluginRepository.OnLogin();ok(good.count==count,"duplicate same-state login ignored");
        client.gameState=25;PluginRepository.OnLogin();ok(good.count==count+1,"actual state transition callback");
        PluginRepository.OnLogout();ok(good.count==count+2,"logout callback isolation");
        Path corrupt=Files.createTempDirectory("lw-bad-storage");
        byte[] invalid={1,2,3,4};Files.write(corrupt.resolve("plsto"),invalid);
        config(corrupt);PluginRepository.Init();API.StoreData("x",1);PluginRepository.SaveStorage();
        ok(java.util.Arrays.equals(invalid,Files.readAllBytes(corrupt.resolve("plsto"))),"corrupt settings preserved");
        Path malformed=Files.createTempFile("lw-bad-meta",".properties");
        Files.write(malformed,"VERSION=NaN".getBytes(StandardCharsets.UTF_8));ok(PluginInfo.loadFromFile(malformed.toFile())==null,"invalid plugin metadata rejected");
        System.out.println("PLUGIN TESTS PASSED "+passed);
    }
    private static class ListCheck {
        static void check(Class<?> c)throws Exception{
            java.util.List<?> loaders=(java.util.List<?>)field(c,"loaders").get(null);
            ok(loaders.size()<=2,"classloader generations bounded");
            ok(field(c,"hookInstalled").getBoolean(null),"single shutdown hook installed");
        }
    }
}
