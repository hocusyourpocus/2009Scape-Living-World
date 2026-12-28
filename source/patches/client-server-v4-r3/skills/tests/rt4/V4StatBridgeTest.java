package rt4;

import static rt4.V4Skills.*;
import content.global.skill.fishing.Fish;
import content.global.skill.cooking.CookableItems;
import core.net.packet.IoBuffer;
import java.util.Arrays;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import plugin.PluginRepository;

/** SkillLevel payloads from the supplied game rules delivered to the actual
 * native opcode-38 handler. This unconnected adapter uses only memory streams. */
public final class V4StatBridgeTest {
    private static final class Memory extends Socket {
        final ByteArrayInputStream data;
        Memory(byte[] packet){data=new ByteArrayInputStream(packet);}
        @Override public void setTcpNoDelay(boolean value){}
        @Override public void setSoTimeout(int value){}
        @Override public InputStream getInputStream(){return data;}
        @Override public OutputStream getOutputStream(){return OutputStream.nullOutputStream();}
    }
    static int tests;
    static final int FISH=10,COOK=7;
    static final Graphics2D canvas=new BufferedImage(765,503,BufferedImage.TYPE_INT_RGB).createGraphics();
    static void test(boolean ok,String msg){
        tests++;if(!ok)throw new AssertionError(msg);
    }
    static void sample(long seconds){
        renderAt(canvas,765,503,1_000_000_000L*seconds);
    }
    static void deliver(int skill,int amount)throws Exception{
        int level=levelOf(amount);
        IoBuffer packet=new IoBuffer(38);
        int from=packet.toByteBuffer().position();
        packet.putA(level);packet.putIntA(amount);packet.put(skill);
        int end=packet.toByteBuffer().position();
        test(end-from==6,"native stat payload width");
        try(Memory wire=new Memory(Arrays.copyOfRange(packet.array(),from,end))){
            Protocol.socket=new BufferedSocket(wire,null);
            Protocol.opcode=38;Protocol.length=6;
            test(Protocol.readPacketInternal(),"native stat handler");
            test(wire.data.available()==0 && !wire.isConnected(),"memory stream consumed");
            test(PlayerSkillXpTable.experience[skill]==amount,"native XP");
            test(PlayerSkillXpTable.baseLevels[skill]==level,"native level");
        }finally{Protocol.socket=null;}
    }
    static void newSession(int f,int c)throws Exception{
        reset();
        Arrays.fill(PlayerSkillXpTable.experience,0);
        Arrays.fill(PlayerSkillXpTable.baseLevels,0);
        InterfaceList.openInterfaces=new HashTable(8);
        InterfaceList.topLevelInterface=548;
        V4.profile("bridge-stat-A");
        deliver(FISH,f);deliver(COOK,c);sample(0);
        test(progress.sum()==0,"existing totals baseline");
    }
    static void plugins()throws Exception{
        Path parent=Files.createTempDirectory(Path.of(".").toRealPath(),"plugin-check-");
        Path folder=Files.createDirectory(parent.resolve("XPDropPlugin"));
        for(String name:new String[]{"plugin.class","plugin$XPGain.class","XPSprites.class"}){
            try(InputStream source=XPDropPlugin.plugin.class.getResourceAsStream(name)){
                if(source==null)throw new IOException("Missing XP drop class");
                Files.copy(source,folder.resolve(name));
            }
        }
        GlobalJsonConfig config=new GlobalJsonConfig();
        config.pluginsFolder=parent.toString();
        GlobalJsonConfig.instance=config;
        PluginRepository.Init();
        test(PluginRepository.loadedCount()==1,"only the isolated XP drop plugin loaded");
        deliver(COOK,1000);sample(60);
        long gain=progress.sum();
        PluginRepository.reloadPlugins();
        test(PluginRepository.loadedCount()==1,"one XP plugin after reload");
        deliver(COOK,1000);sample(61);
        test(progress.sum()==gain,"native reload did not duplicate current total");
        deliver(FISH,1000);deliver(COOK,1030);sample(62);
        test(progress.gain[COOK]==970,"simultaneous post-reload award");
        System.out.println("PASS C03 native PluginRepository.Init and reloadPlugins with isolated stock XP drop classes and packet updates");
    }
    public static void main(String[] args)throws Exception{
        try{
            newSession(0,0);
            test(progress.set(FISH,12),"Fishing goal");
            int f=0,c=0;
            Fish[] fish={Fish.CRAYFISH,Fish.SHRIMP,Fish.TROUT,Fish.LOBSTER};
            CookableItems[] food={CookableItems.CRAYFISH,CookableItems.SHRIMP,CookableItems.TROUT,CookableItems.LOBSTER};
            for(int i=0;i<fish.length;i++){
                test(fish[i].getId()==food[i].raw,"matched raw catch "+fish[i]);
                test(fish[i].getExperience()>0 && food[i].experience>0,"positive base values");
                System.out.printf("Rule %s fishing %d +%.1f, cooking %d +%.1f%n",fish[i],fish[i].getLevel(),fish[i].getExperience(),food[i].level,food[i].experience);
                if(fish[i].getLevel()>1 || food[i].level>1)continue;
                f+=(int)fish[i].getExperience();c+=(int)food[i].experience;
                deliver(FISH,f);deliver(COOK,c);sample(60);
                test(progress.gain[FISH]==f && progress.gain[COOK]==c,"native totals by skill");
            }
            test(f>0 && c>0 && progress.sum()==f+c,"aggregate from both skill packets");
            System.out.printf("PASS C01 native skill payload values Fishing +%d, Cooking +%d, total +%d at base table rates%n",f,c,f+c);
            deliver(FISH,f);deliver(COOK,c);sample(90);
            test(progress.sum()==f+c,"duplicate packet ignored");
            int remaining=threshold(12)-f;
            test(progress.left(FISH,12)==remaining,"before reconnect");
            newSession(f,c);
            test(progress.target[FISH]==12 && progress.left(FISH,12)==remaining,"after reconnect");
            test(progress.set(FISH,15),"revise target");
            deliver(FISH,f+10);sample(60);
            newSession(f+10,c);
            test(progress.target[FISH]==15 && progress.left(FISH,15)==threshold(15)-f-10,"profile goal survives edited target");
            System.out.println("PASS C04 native gains, duplicate update, profile reload, revised goal and new session baseline");
            plugins();
            // Replay the saved native FishingPulse and StandardCookingPulse totals in Skills-Latest-enabled.log.
            newSession(1154,273742);
            deliver(FISH,1164);sample(14);
            test(progress.gain[FISH]==10 && progress.gain[COOK]==0 && progress.sum()==10,"shrimp catch");
            deliver(COOK,273772);sample(21);
            test(progress.gain[FISH]==10 && progress.gain[COOK]==30 && progress.sum()==40,"cooked shrimp");
            newSession(1164,273772);
            test(progress.sum()==0,"no replay after saving both skills");
            System.out.println("PASS C01 native 1.4 saved catch and cook totals 1154/273742 to 1164/273772, tracker +10/+30 and reconnect");
            System.out.println("PASS "+tests+" stat bridge checks");
        }finally{canvas.dispose();}
    }
}
