package rt4;
import livingworld.*;
import com.google.gson.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.net.*;
import java.util.Arrays;
public class V3Tests {
    static int passed;
    static void ok(boolean b,String n){if(!b)throw new AssertionError(n);passed++;System.out.println("PASS "+n);}
    static void waitLoop(Runnable loop,java.util.function.BooleanSupplier done)throws Exception{
        for(int i=0;i<100&&!done.getAsBoolean();i++){loop.run();Thread.sleep(10);}
        if(!done.getAsBoolean())throw new AssertionError("State transition timeout");
    }
    static void close(){if(Protocol.socket!=null){Protocol.socket.close();Protocol.socket=null;}}
    public static void main(String[] args)throws Exception{
        Path tmp=Files.createTempDirectory("v3test"),config=tmp.resolve("config.json");
        System.setProperty("clientHomeOverride",tmp.toString()+File.separator);
        ok("config.json".equals(LaunchSettings.configPath(new String[]{})),"default bootstrap config");
        ok("other.json".equals(LaunchSettings.configPath(new String[]{"1","live","english","game0","--config","other.json"})),"bootstrap named config");
        ok(Arrays.equals(LaunchSettings.gameArgs(new String[]{"1","live","english","game0","--config","other.json"}),new String[]{"1","live","english","game0"}),"config option preserves all four positional arguments");
        ok(LaunchSettings.scaleValue(new JsonPrimitive(1))==null&&LaunchSettings.scaleValue(new JsonPrimitive("auto"))==null,"legacy scale and auto preserve OS DPI");
        ok("1.25".equals(LaunchSettings.scaleValue(new JsonPrimitive(1.25)))&&"3".equals(LaunchSettings.scaleValue(new JsonPrimitive(3))),"fractional and upper scale values accepted");
        ok(LaunchSettings.scaleValue(new JsonPrimitive(4))==null&&LaunchSettings.scaleValue(new JsonPrimitive(-1))==null&&LaunchSettings.scaleValue(new JsonPrimitive("bogus"))==null,"unsupported scale rejected");
        Files.write(config,"{\"ui_scale\":1.5}".getBytes(StandardCharsets.UTF_8));
        System.clearProperty("sun.java2d.uiScale");ok(LaunchSettings.apply(config.toString())&&"1.5".equals(System.getProperty("sun.java2d.uiScale")),"JVM scale configured before Applet initialization");
        System.setProperty("sun.java2d.uiScale","2");ok(!LaunchSettings.apply(config.toString())&&"2".equals(System.getProperty("sun.java2d.uiScale")),"explicit JVM override wins");System.clearProperty("sun.java2d.uiScale");
        MapList.aBooleanArray130=null;ok(!MapList.method1855(0),"actual map visibility null-safe before load");
        MapList.method4332(0);ok(true,"actual map visibility toggle null-safe before load");
        MapList.aBooleanArray130=new boolean[1];MapList.method4332(0);ok(MapList.method1855(0)&&!MapList.method1855(1),"existing map toggle semantics retained");
        ok(MapCoverage.containing(-1,0)==null&&MapCoverage.status().contains("no local player"),"coverage unavailable without loaded player");
        Path status=tmp.resolve("status.json");long now=System.currentTimeMillis();
        ok(LocalStatus.read(status,now).contains("unavailable"),"no server status export means unavailable");
        Files.write(status,("{\"version\":1,\"generatedAtEpochMillis\":"+now+",\"totalBots\":500,\"activeBots\":250,\"tickWorkMs\":42}").getBytes(StandardCharsets.UTF_8));
        ok(LocalStatus.read(status,now).contains("250 active / 500 total")&&LocalStatus.read(status,now).contains("42 ms"),"valid explicit status export");
        ok(LocalStatus.read(status,now+121000).contains("unavailable")&&LocalStatus.read(status,now-10000).contains("unavailable"),"stale and future status rejected");
        Files.write(status,("{\"version\":1,\"generatedAtEpochMillis\":"+now+",\"totalBots\":10,\"activeBots\":11}").getBytes(StandardCharsets.UTF_8));
        ok(LocalStatus.read(status,now).contains("unavailable"),"inconsistent server totals rejected");
        SignLink link=new SignLink(null,42,"lw-test",0);GameShell.signLink=link;
        try(ServerSocket game=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"));
            ServerSocket wl=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
            game.setSoTimeout(4000);wl.setSoTimeout(4000);
            String json="{\"ip_management\":\"localhost\",\"ip_address\":\"127.0.0.1\",\"game_port\":"+game.getLocalPort()+",\"wl_port\":"+wl.getLocalPort()+"}";
            Files.write(config,json.getBytes(StandardCharsets.UTF_8));GlobalJsonConfig.load(config.toString());
            ok(GlobalJsonConfig.instance.game_port==game.getLocalPort(),"explicit game port validated");
            Player.usernameInput=JagString.of("qatest");LoginManager.clear();LoginManager.loop();
            try(Socket s=game.accept()){
                s.setSoTimeout(4000);
                long begin=System.nanoTime();waitLoop(LoginManager::loop,()->LoginManager.step==11);
                LoginManager.loop();
                ok((System.nanoTime()-begin)/1000000<1500,"actual login waiting for greeting does not block");
                ok("127.0.0.1".equals(client.hostname)&&client.port==game.getLocalPort(),"actual login uses separate configured game endpoint");
                DataInputStream in=new DataInputStream(s.getInputStream());
                ok(in.readUnsignedByte()==14&&in.readUnsignedByte()<=31,"actual initial login packet unchanged");
                s.getOutputStream().write(0);s.getOutputStream().flush();
                waitLoop(LoginManager::loop,()->LoginManager.step==3);
                ok(LoginManager.step==3,"actual login proceeds to challenge only after greeting");
                close();LoginManager.step=0;
            }
            Protocol.outboundBuffer.offset=0;Protocol.outboundBuffer.p1(1);
            LoginManager.anInt4937=1;LoginManager.loopAuto();
            try(Socket s=wl.accept()){
                s.setSoTimeout(4000);
                waitLoop(LoginManager::loopAuto,()->LoginManager.anInt4937==4);
                LoginManager.loopAuto();ok(LoginManager.anInt4937==4,"world auto-selection greeting waits nonblocking");
                ok(s.getInputStream().read()==1,"world auto-selection sends greeting once");
                s.getOutputStream().write(7);s.getOutputStream().flush();
                waitLoop(LoginManager::loopAuto,()->LoginManager.anInt4937==0);
                ok(LoginManager.reply==7,"world auto-selection handles refusal");
            }
            Protocol.outboundBuffer.offset=0;Protocol.outboundBuffer.p1(2);
            CreateManager.step=1;CreateManager.loops=0;CreateManager.errors=0;CreateManager.loop();
            try(Socket s=game.accept()){
                s.setSoTimeout(4000);
                waitLoop(CreateManager::loop,()->CreateManager.step==4);
                CreateManager.loop();ok(CreateManager.step==4,"account-creation greeting waits nonblocking");
                ok(s.getInputStream().read()==2,"account-creation sends initial packet once");
                s.getOutputStream().write(7);s.getOutputStream().flush();
                waitLoop(CreateManager::loop,()->CreateManager.step==0);
                ok(CreateManager.reply==7,"account-creation refusal handled");
            }
        }finally{close();link.stop();}
        System.out.println("V3 TESTS PASSED "+passed);
    }
}
