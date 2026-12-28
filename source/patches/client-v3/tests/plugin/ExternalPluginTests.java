package plugin;
import livingworld.ClientTiming;
import livingworld.MenuSafety;
import plugin.api.API;
import rt4.*;
import java.lang.reflect.*;
import java.util.*;

public class ExternalPluginTests {
    private static int passed;
    private static void ok(boolean b,String n){if(!b)throw new AssertionError(n);passed++;System.out.println("PASS "+n);}
    private static Field f(Object x,String n)throws Exception{Field f=x.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
    private static long total(Object x)throws Exception{return f(x,"totalXp").getLong(x);}
    private static List<?> queue(Object x)throws Exception{return(List<?>)f(x,"activeGains").get(x);}
    public static void main(String[] args)throws Exception{
        Plugin xp=(Plugin)Class.forName("XPDropPlugin.plugin").getDeclaredConstructor().newInstance();
        int[] base=(int[])f(xp,"lastXp").get(xp);
        ok(base.length==24&&base[0]==-1,"XP initialized with distinct sentinel");
        xp.OnXPUpdate(0,0);ok(queue(xp).isEmpty()&&base[0]==0&&total(xp)==0,"zero-XP snapshot");
        xp.OnXPUpdate(0,7);ok(queue(xp).size()==1&&total(xp)==7,"first actual XP drop");
        xp.OnXPUpdate(0,7);ok(queue(xp).size()==1,"duplicate XP ignored");
        xp.OnXPUpdate(0,3);ok(queue(xp).isEmpty()&&total(xp)==3&&base[0]==3,"downward XP resync");
        xp.OnXPUpdate(0,5);ok(queue(xp).size()==1&&total(xp)==5,"new XP after resync");
        xp.OnXPUpdate(-1,123);xp.OnXPUpdate(24,123);xp.OnXPUpdate(0,-1);
        ok(total(xp)==5&&base[0]==5,"invalid skill/negative XP ignored");
        for(int i=0;i<24;i++)xp.OnXPUpdate(i,200000000);
        ok(total(xp)==4800000000L,"24 skills at 200M fit 64-bit total");
        String big=(String)xp.getClass().getMethod("addCommas",String.class).invoke(xp,"4800000000");
        ok("4,800,000,000".equals(big),"large XP display formatting");
        xp.OnLogout();ok(total(xp)==0&&queue(xp).isEmpty()&&base[0]==-1,"logout resets XP state");
        for(int fps:new int[]{30,60,120,144,240}) {
            double carry=0;int pixels=0;long previous=0;
            for(int i=1;i<=fps;i++){long now=Math.round(i*1000.0/fps);carry=ClientTiming.movement(carry,now-previous);int step=(int)carry;carry-=step;pixels+=step;previous=now;}
            ok(pixels>=49&&pixels<=50,"one-second animation distance at "+fps+" FPS");
        }
        Plugin timer=(Plugin)Class.forName("LoginTimer.plugin").getDeclaredConstructor().newInstance();
        timer.Init();Component c=new Component();c.id=f(timer,"COMPONENT_REPORT_ABUSE").getInt(timer);f(timer,"component").set(timer,c);
        f(timer,"timeMode").setInt(timer,f(timer,"PLAY_TIME_TIME_MODE").getInt(timer));
        for(int hour:new int[]{1,23,24,25,48}) {
            f(timer,"initTime").setLong(timer,ClientTiming.elapsedMillis()-hour*3600000L-1800000L);
            timer.Draw(0);
            ok(c.text.toString().startsWith(String.format("%02d:30:",hour)),"timer displays "+hour+" actual hours");
        }
        timer.OnLogout();timer.OnLogin();long login=f(timer,"initTime").getLong(timer);
        timer.OnLogin();ok(f(timer,"initTime").getLong(timer)==login,"repeated login callback does not reset elapsed time");
        ok(timer.OnPluginsReloaded(),"timer retained on reload");
        timer.OnLogout();timer.OnLogin();ok(f(timer,"lwSessionActive").getBoolean(timer),"new session timer started");
        ok(!MenuSafety.shouldProcess(null),"null mini-menu entry rejected");
        ok(!MenuSafety.shouldProcess(new plugin.api.MiniMenuEntry(10000)),"out-of-range menu entry rejected");
        MiniMenu.opBases[0]=JagString.of("<col=ffff00>Test NPC");
        MiniMenu.keys[0]=10;
        ok(!MenuSafety.shouldProcess(new plugin.api.MiniMenuEntry(0)),"despawned NPC menu entry rejected");
        Npc npc=new Npc();npc.type=new NpcType();NpcList.npcs[10]=npc;
        ok(MenuSafety.shouldProcess(new plugin.api.MiniMenuEntry(0)),"valid NPC menu entry retained");
        NpcList.npcs[10]=null;
        Plugin remember=(Plugin)Class.forName("RememberMyLogin.plugin").getDeclaredConstructor().newInstance();
        PluginRepository.pluginStorage.clear();
        GlobalJsonConfig.load("no-such-configuration.json");
        Player.usernameInput=JagString.of("local-test-user");Player.password=JagString.of("synthetic-password");
        remember.Init();remember.OnLogin();
        ok("local-test-user".equals(API.GetData("login-username:"+GlobalJsonConfig.loginProfile())),"username stored by server profile");
        ok(!PluginRepository.pluginStorage.containsValue("synthetic-password")&&API.GetData("login-pass")==null,"password not stored by new plugin");
        remember.ComponentDraw(0,null,0,0);ok(true,"null login component safe");
        System.out.println("EXTERNAL PLUGIN TESTS PASSED "+passed);
    }
}
