package rt4;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.lang.reflect.*;
/** Real local socket smoke test. No public server, no actual login, no game/cache assets. */
public class NetworkTests {
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("lw-network-test");
        System.setProperty("clientHomeOverride",dir.toString()+File.separator);
        SignLink link=null;Socket js5Client=null,wlClient=null;
        try(ServerSocket js5=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"));
            ServerSocket wl=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))) {
            js5.setSoTimeout(4000);wl.setSoTimeout(4000);
            Path config=dir.resolve("cfg.json");
            String json="{\"ip_management\":\"127.0.0.1\",\"ip_address\":\"127.0.0.1\",\"world\":2,\"server_port\":43594,\"wl_port\":"+wl.getLocalPort()+",\"js5_port\":"+js5.getLocalPort()+"}";
            Files.write(config,json.getBytes(StandardCharsets.UTF_8));GlobalJsonConfig.load(config.toString());
            link=new SignLink(null,42,"lw-test",0);GameShell.signLink=link;
            client.js5NetQueue=new Js5NetQueue();client.gameState=0;client.worldListId=2;
            // Allocate the Applet instance without opening or constructing a display.
            Class<?> unsafeClass=Class.forName("sun.misc.Unsafe");Field uf=unsafeClass.getDeclaredField("theUnsafe");uf.setAccessible(true);
            Object unsafe=uf.get(null);Object instance=unsafeClass.getMethod("allocateInstance",Class.class).invoke(unsafe,client.class);
            Method connect=client.class.getDeclaredMethod("js5Connect");connect.setAccessible(true);
            connect.invoke(instance);
            js5Client=js5.accept();js5Client.setSoTimeout(4000);
            if(client.port!=js5.getLocalPort())throw new AssertionError("wrong JS5 port");
            System.out.println("PASS actual JS5 socket opened on explicit configured port "+js5.getLocalPort());
            long begin=System.nanoTime();
            for(int i=0;i<50 && client.js5ConnectState<3;i++){Thread.sleep(20);connect.invoke(instance);}
            connect.invoke(instance);
            if((System.nanoTime()-begin)/1000000L>1500)throw new AssertionError("JS5 blocked while waiting for greeting");
            System.out.println("PASS startup JS5 wait returns without blocking the client loop");
            DataInputStream in=new DataInputStream(js5Client.getInputStream());
            if(in.readUnsignedByte()!=15||in.readInt()!=530)throw new AssertionError("JS5 handshake mismatch");
            System.out.println("PASS actual JS5 handshake revision 530 unchanged");
            WorldList.fetch();wlClient=wl.accept();wlClient.setSoTimeout(4000);
            if(client.worldListPort!=wl.getLocalPort())throw new AssertionError("wrong world-list port");
            System.out.println("PASS actual world-list socket opened independently on explicit port "+wl.getLocalPort());
            Field step=WorldList.class.getDeclaredField("step");step.setAccessible(true);
            begin=System.nanoTime();
            for(int i=0;i<50 && step.getInt(null)!=4;i++){Thread.sleep(20);WorldList.fetch();}
            WorldList.fetch();
            if((System.nanoTime()-begin)/1000000L>1500 || step.getInt(null)!=4)throw new AssertionError("WorldList blocked waiting for greeting");
            System.out.println("PASS world-list handshake wait is nonblocking");
            DataInputStream win=new DataInputStream(wlClient.getInputStream());
            if(win.readUnsignedByte()!=255||win.readInt()!=0)throw new AssertionError("world-list handshake");
            wlClient.getOutputStream().write(0);wlClient.getOutputStream().flush();
            for(int i=0;i<50 && step.getInt(null)!=2;i++){Thread.sleep(10);WorldList.fetch();}
            if(step.getInt(null)!=2)throw new AssertionError("World-list response state transition");
            System.out.println("PASS world-list handshake and response state transition");
            WorldList.close(0);
            System.out.println("NETWORK TESTS PASSED 6");
        } finally {
            if(js5Client!=null)js5Client.close();if(wlClient!=null)wlClient.close();
            try{Field f=client.class.getDeclaredField("js5Socket");f.setAccessible(true);Object s=f.get(null);if(s!=null)((BufferedSocket)s).close();}catch(Exception ignored){}
            if(Protocol.socket!=null)Protocol.socket.close();
            if(link!=null)link.stop();
        }
    }
}
