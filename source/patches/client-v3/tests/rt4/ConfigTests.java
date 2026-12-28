package rt4;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
public class ConfigTests {
    private static int passed;
    private static void ok(boolean b,String name){if(!b)throw new AssertionError(name);passed++;System.out.println("PASS "+name);}
    private static void cfg(Path path,String input)throws Exception{Files.write(path,input.getBytes(StandardCharsets.UTF_8));GlobalJsonConfig.load(path.toString());}
    public static void main(String[] args)throws Exception{
        Path d=Files.createTempDirectory("lw-config-test"),p=d.resolve("config.json");
        GlobalJsonConfig.load(p.toString());GlobalJsonConfig c=GlobalJsonConfig.instance;
        ok("localhost".equals(c.ip_address)&&c.server_port==43594&&c.js5_port==43595,"missing config local defaults");
        cfg(p,"{bad");ok("localhost".equals(GlobalJsonConfig.instance.ip_management),"malformed config local fallback");
        cfg(p,"null");ok(GlobalJsonConfig.instance.world==1,"null config");
        cfg(p,"{}");ok(GlobalJsonConfig.instance.fps==60&&GlobalJsonConfig.instance.wl_port==43595,"partial config");
        cfg(p,"{\"ip_address\":\"external.invalid\",\"ip_management\":\"external.invalid\",\"world\":2,\"server_port\":44000,\"wl_port\":44005,\"js5_port\":44006,\"fps\":144}");
        c=GlobalJsonConfig.instance;
        ok("localhost".equals(c.ip_address)&&"localhost".equals(c.ip_management),"external endpoints rejected by default");
        ok(c.world==2&&c.server_port==44000&&c.wl_port==44005&&c.js5_port==44006,"independent ports retained");
        ok(c.fps==144,"JSON FPS applied");
        cfg(p,"{\"allowRemote\":true,\"ip_address\":\"lan.example\",\"ip_management\":\"lan.example\"}");ok("lan.example".equals(GlobalJsonConfig.instance.ip_address),"remote opt-in");
        cfg(p,"{\"ip_address\":\"::1\",\"server_port\":65535,\"world\":44,\"fps\":-4,\"js5_port\":999999}");c=GlobalJsonConfig.instance;
        ok("::1".equals(c.ip_address)&&c.world==1&&c.server_port==43594&&c.js5_port==43595&&c.fps==60,"overflow and invalid settings");
        cfg(p,"{\"server_port\":50000,\"world\":2,\"fps\":0}");ok(GlobalJsonConfig.instance.js5_port==50002&&GlobalJsonConfig.instance.wl_port==50002,"legacy derived service ports");
        for(int n:new int[]{15,30,60,120,144,240,360})ok(GlobalJsonConfig.resolveFps(null,n,80)==n,"FPS "+n);
        ok(GlobalJsonConfig.resolveFps("144",60,75)==144,"valid JVM override");
        ok(GlobalJsonConfig.resolveFps("oops",30,60)==30,"invalid JVM override");
        ok(GlobalJsonConfig.resolveFps("-5",60,120)==60,"negative JVM override");
        ok(GlobalJsonConfig.resolveFps("0",60,144)==144,"auto refresh");
        ok(GlobalJsonConfig.resolveFps("0",60,0)==60,"unknown refresh fallback");
        GameShell.setFpsTarget(0);ok(GameShell.VARIABLE_RENDER_RATE_NS>0,"direct zero FPS sanitized");
        GameShell.setFpsTarget(-100);ok(GameShell.VARIABLE_RENDER_RATE_NS>0,"direct negative FPS sanitized");
        GameShell.setFpsTarget(144);ok(Math.abs(GameShell.VARIABLE_RENDER_RATE-1000.0/144)<0.001,"actual GameShell interval");
        System.out.println("CONFIG TESTS PASSED "+passed);
    }
}
