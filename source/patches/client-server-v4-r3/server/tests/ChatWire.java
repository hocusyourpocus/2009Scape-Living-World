package rt4;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.PlayerDetails;
import core.game.world.map.Location;
import core.game.world.update.flag.context.ChatMessage;
import core.net.packet.IoBuffer;
import java.util.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.awt.Rectangle;
import java.lang.reflect.*;

/** Capture 530 UpdateMasks to memory, resolve with the local client font and WordPack. No process startup. */
public final class ChatWire {
    public static final class Speaker extends Player{
        boolean bot;
        Speaker(String name,boolean bot){super(new PlayerDetails(name));this.bot=bot;setLocation(Location.create(3183,3436,0));}
        @Override public boolean isActive(){return true;}
        @Override public boolean isArtificial(){return bot;}
        public int getUid(){return 56;}
        @Override public void sendMessage(String line){}
    }
    static int passed;
    static void check(boolean test,String label){if(!test)throw new AssertionError(label);passed++;}
    static String helper(boolean raw)throws Exception{
        try(DataInputStream data=new DataInputStream(ChatWire.class.getResourceAsStream("/core/game/system/command/sets/LocalEconomy.class"))){
            data.skipBytes(8);
            int size=data.readUnsignedShort();
            for(int i=1;i<size;i++){
                switch(data.readUnsignedByte()){
                case 1:
                    String text=data.readUTF();
                    int start=text.indexOf("function sendLine(r,t){");
                    if(start<0)break;
                    String fn=text.substring(start,text.indexOf("\n}",start)+2);
                    String normalized=fn.replace("String(t).slice(0,78)","String(t)");
                    String hash=Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                        .digest(normalized.getBytes(StandardCharsets.UTF_8)));
                    if(!hash.equals("6oZ8x6n89O7fGxRt/rWJt/5sdo7NjNLOkkD8+PL08fQ="))break;
                    if(raw==normalized.equals(fn))break; // Ignore orphaned pre-transform constants in the class pool.
                    check(raw==!normalized.equals(fn),"verified raw or revised wrapper");
                    return fn;
                case 5:case 6:data.skipBytes(8);i++;break;
                case 7:case 8:case 16:case 19:case 20:data.skipBytes(2);break;
                case 15:data.skipBytes(3);break;
                default:data.skipBytes(4);
                }
            }
        }
        throw new AssertionError("unrecognized sendLine helper");
    }
    static Font font;
    static Speaker observer;
    static javax.script.ScriptEngine engine;
    static String transmit(String who,String text,boolean bot,String expected)throws Exception{
        Speaker actor=new Speaker(who,bot);
        actor.getUpdateMasks().reset();
        if(bot){
            engine.put("line",text);engine.put("actor",actor);engine.put("name",who);
            engine.eval("sendLine({b:actor,name:name},line)");
        }else new core.game.bots.ScriptAPI(actor).sendChat(text);
        IoBuffer packet=new IoBuffer();
        actor.getUpdateMasks().write(observer,actor,packet);
        ByteBuffer wire=packet.toByteBuffer();
        wire.flip();
        check(wire.remaining()>5&&(wire.get()&255)==160,"simultaneous chat and forced masks");
        wire.getShort();wire.get();
        int bytes=wire.get()&255;
        byte[] payload=new byte[bytes];
        for(int i=bytes-1;i>=0;i--)payload[i]=wire.get();
        int length=payload[0]&255;
        byte[] decoded=new byte[length];
        WordPack.codec.decode(0,length,decoded,payload,1);
        String publicText=new String(decoded,StandardCharsets.ISO_8859_1);
        StringBuilder forced=new StringBuilder();
        while(wire.hasRemaining()){
            int ch=wire.get()&255;
            if(ch==0)break;
            forced.append((char)ch);
        }
        int prior=Chat.size;
        Chat.add(-1,2,JagString.of(publicText),null,JagString.of(who));
        String history=Chat.messages[0].toString();
        int width=font.getStringWidth(JagString.of(publicText));
        System.out.println(who+" sent="+text.length()+" public="+publicText.length()+" forced="+forced.length()
             +" history="+history.length()+" width="+width+"px received=["+publicText+"]");
        check(!wire.hasRemaining()&&publicText.contentEquals(forced),"observer mask mismatch "+who);
        check(history.equals(publicText)&&Chat.size==prior+1,"history mismatch "+who);
        if(expected!=null)check(expected.equals(history),"unexpected delivered text "+who);
        return history;
    }
    static void crowd()throws Exception{
        String[] spoken=new String[8];
        for(int i=0;i<8;i++){
            String line="Bank line "+(i+1)+".";
            spoken[i]=transmit("Speaker"+i,line,i%2==0,line);
        }
        String warning="Trade declined. The offer changed. Check both amounts before accepting again.";
        int before=Chat.size;
        Chat.add(-1,0,JagString.of(warning),null,JagString.EMPTY);
        check(Chat.size==before+1&&Chat.messages[0].toString().equals(warning),"intact warning");
        for(int i=0;i<8;i++)check(Chat.messages[8-i].toString().equals(spoken[i]),"history order");
        Class<?> overlay=Class.forName("rt4.V4Text");
        Method view=overlay.getDeclaredMethod("view",int.class,int.class,int.class,int.class);
        Method say=overlay.getDeclaredMethod("say",Font.class,JagString.class,int.class,int.class,int.class,int.class);
        Field boxes=overlay.getDeclaredField("spoken");boxes.setAccessible(true);
        int frames=0;
        for(int w:new int[]{512,390})for(int x=10;x<w;x+=9){
            view.invoke(null,0,0,w,334);
            for(int i=0;i<8;i++)say.invoke(null,font,JagString.of(spoken[i]),x+((i%3)-1)*7,223+((i%2)*5),0xffff00,0);
            List<?> live=(List<?>)boxes.get(null);
            check(live.size()==8,"missing caption "+live.size()+" at "+x);
            for(int i=0;i<live.size();i++){
                Rectangle a=(Rectangle)live.get(i);
                check(a.x>=0&&a.y>=0&&a.x+a.width<=w&&a.y+a.height<=334,"caption outside viewport");
                for(int j=0;j<i;j++)check(!a.intersects((Rectangle)live.get(j)),"caption overlap");
            }
            frames++;
        }
        System.out.println("PASS F09 "+frames+" projected crowd positions, 8 mixed-sender captions at both widths plus warning in history");
    }
    static void run(String[] args)throws Exception{
        boolean raw=args[1].equals("raw");
        engine=new javax.script.ScriptEngineManager().getEngineByName("nashorn");
        engine.eval("var ScriptAPI=Java.type('core.game.bots.ScriptAPI'),AI={get:function(i){return actor}},"
            +"GW=Java.type('core.game.world.GameWorld'),spoken={},lastSpeak=0,responses=0;\n"+helper(raw));
        observer=new Speaker("Observer",false);
        try(V4SkillCache data=new V4SkillCache(args[0],10);V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache sprites=new V4SkillCache(args[0],8);V4SkillCache interfaces=new V4SkillCache(args[0],3)){
            WordPack.init(new HuffmanCodec(data.js.fetchFile(JagString.EMPTY,JagString.of("huffman"))));
            InterfaceList.init(fonts.js,sprites.js,interfaces.js,null);
            client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
            font=interfaces.components(137)[58].method491(null);
            SoftwareRaster.setSize(new int[600*512],600,512);
            String line="I caught a swordfish! I'm taking the long way back to the bank because I still need a few more logs for the fire.";
            String word="W".repeat(100);
            transmit("Sentence",line,true,raw?line.substring(0,78):"I caught a swordfish!");
            transmit("Word",word,true,raw?word.substring(0,78):null);
            transmit("Human",word,false,word);
            if(!raw)crowd();
            System.out.println("PASS "+passed+" "+args[1]+" observer and client checks");
        }
    }
    public static void main(String[] args)throws Exception{
        java.util.logging.LogManager.getLogManager();
        System.setSecurityManager(new SecurityManager(){
            public void checkPermission(java.security.Permission permission){
                if(permission instanceof java.net.SocketPermission||permission instanceof java.io.FilePermission&&!permission.getActions().equals("read"))
                    throw new SecurityException("offline only "+permission);
            }
        });
        try{run(args);System.exit(0);}catch(Throwable t){t.printStackTrace(System.out);System.exit(1);}
    }
}
