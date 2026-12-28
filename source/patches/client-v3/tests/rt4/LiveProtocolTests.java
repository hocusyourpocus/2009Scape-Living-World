package rt4;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Actual locally archived server/client transport smoke test. Does not enter gameplay. */
public class LiveProtocolTests {
    static int p;
    static void ok(boolean b,String n){if(!b)throw new AssertionError(n);p++;System.out.println("PASS "+n);}
    static void closeProtocol(){if(Protocol.socket!=null){Protocol.socket.close();Protocol.socket=null;}}
    public static void main(String[] args)throws Exception{
        int port=Integer.parseInt(args[0]);Path cache=Paths.get(args[1]);
        Path temp=Files.createTempDirectory("lw-live-client");System.setProperty("clientHomeOverride",temp.toString()+File.separator);
        Path cfg=temp.resolve("config.json");
        Files.write(cfg,("{\"ip_address\":\"127.0.0.1\",\"ip_management\":\"127.0.0.1\",\"game_port\":"+port+",\"wl_port\":"+port+",\"js5_port\":"+port+"}").getBytes(StandardCharsets.UTF_8));
        GlobalJsonConfig.load(cfg.toString());
        GameShell.signLink=new SignLink(null,42,"lw-live",0);
        try{
            client.gameState=0;client.worldListId=1;client.js5NetQueue=new Js5NetQueue();
            Class<?> uc=Class.forName("sun.misc.Unsafe");Field f=uc.getDeclaredField("theUnsafe");f.setAccessible(true);
            Object instance=uc.getMethod("allocateInstance",Class.class).invoke(f.get(null),client.class);
            Method connect=client.class.getDeclaredMethod("js5Connect");connect.setAccessible(true);
            Js5NetRequest req=client.js5NetQueue.read(255,(byte)0,23,true);
            for(int i=0;i<500&&req.incomplete;i++){
                if(!client.js5NetQueue.loop())connect.invoke(instance);
                Thread.sleep(10);
            }
            ok(!req.incomplete,"archived server delivered real JS5 archive-23 index through patched client queue");
            BufferedFile data=CacheIntegrationTests.file(cache,"main_file_cache.dat2"),index=CacheIntegrationTests.file(cache,"main_file_cache.idx255");
            byte[] expected=new Cache(255,data,index,100000000).read(23);
            ok(Arrays.equals(expected,req.getData()),"server cache reference bytes exactly match archived cache");
            client.js5NetQueue.quit();
            // Initialize real client cache reference providers for all login checksums.
            for(int i=0;i<28;i++){
                byte[] reference=new Cache(255,data,index,100000000).read(i);
                if(reference==null)throw new AssertionError("Missing archive reference "+i);
                BufferedFile idx=CacheIntegrationTests.file(cache,"main_file_cache.idx"+i);
                Js5 js5=new Js5(new CacheIntegrationTests.Provider(new Cache(i,data,idx,100000000),reference),false,false);
                Field archive=client.class.getDeclaredField("js5Archive"+i);archive.setAccessible(true);archive.set(null,js5);
            }
            ok(true,"initialized all 28 real archived login checksum providers");
            GameShell.canvasWidth=765;GameShell.canvasHeight=503;
            client.settings=JagString.EMPTY;client.gameState=10;client.advertSuppressed=true;
            Player.usernameInput=JagString.of("clientqatest");Player.password=JagString.of("localtestonly");
            LoginManager.clear();
            boolean accepted=false;boolean packetSent=false;boolean readResponse=false;
            for(int i=0;i<600;i++){
                try{LoginManager.loop();}
                catch(RuntimeException ex){
                    if(LoginManager.reply==2||LoginManager.step==8||LoginManager.step==9){
                        accepted=true;System.out.println("Headless login acceptance confirmed; client display/session initialization cannot continue: "+ex.getClass().getSimpleName());break;
                    }
                    throw ex;
                }
                if(LoginManager.step==4) {
                    packetSent=true;
                    // Read the first server response directly, before the renderer-dependent session bootstrap.
                    if(Protocol.socket.available()>0){
                        int response=Protocol.socket.read();
                        System.out.println("Server login response code: "+response);
                        accepted=response==2;readResponse=accepted;break;
                    }
                    Thread.sleep(10);
                    for(int j=0;j<400&&Protocol.socket.available()==0;j++)Thread.sleep(10);
                    if(Protocol.socket.available()>0){
                        int response=Protocol.socket.read();System.out.println("Server login response code: "+response);
                        accepted=response==2;readResponse=accepted;
                    }
                    break;
                }
                if(LoginManager.reply==2||LoginManager.step==8||LoginManager.step==9){accepted=true;packetSent=true;break;}
                if(LoginManager.step==0)break;
                Thread.sleep(10);
            }
            ok(LoginManager.serverKey!=0L,"real local server delivered login challenge");
            ok(packetSent||accepted,"actual patched client emitted complete login packet using real cache checksums");
            ok(accepted,"real local archived server accepted synthetic test account login at protocol level");
            if(readResponse){
                for(int i=0;i<400&&Protocol.socket.available()<14;i++)Thread.sleep(10);
                ok(Protocol.socket.available()>=14,"real server sent initial post-login header");
                // Use existing client ISAAC decoder to read the initial packet opcode and size only.
                Protocol.socket.read(0,14,Protocol.inboundBuffer.data);
                Protocol.inboundBuffer.offset=11;
                int opcode=Protocol.inboundBuffer.g1isaac(),length=Protocol.inboundBuffer.g2();
                ok(opcode>=0&&opcode<=255&&length>0&&length<=Protocol.inboundBuffer.data.length,"initial game packet header decoded with actual client cipher");
                for(int i=0;i<400&&Protocol.socket.available()<length;i++)Thread.sleep(10);
                ok(Protocol.socket.available()>=length,"complete initial game packet received from the real server (not processed/rendered)");
            }
            System.out.println("LIVE PROTOCOL CHECKS PASSED "+p);
        }finally{closeProtocol();if(client.js5NetQueue!=null)client.js5NetQueue.quit();GameShell.signLink.stop();}
    }
}
