package rt4;

import static rt4.V4Skills.*;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.Locale;
import javax.imageio.ImageIO;
import plugin.api.API;

/** Offline integration tests. No Applet, game thread, world, socket, live cache writes or player file. */
public final class V4SkillsTest {
    static final int FISH=10, COOK=7;
    static final long MINUTE=60_000_000_000L;
    static final BufferedImage surface=new BufferedImage(765,503,BufferedImage.TYPE_INT_RGB);
    static final Graphics2D graphics=surface.createGraphics();
    static Component[] nativeGuide, tab;
    static final int[] xp=PlayerSkillXpTable.experience;
    static long now;
    static int checks;
    static boolean patched;
    static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    static void eq(long actual,long expected,String msg){check(actual==expected,msg+" expected="+expected+" actual="+actual);}
    static void frame(){
        graphics.clearRect(0,0,765,503);
        renderAt(graphics,765,503,now);
    }
    static void snap(String name,int x,int y,int w,int h)throws Exception{
        ImageIO.write(surface.getSubimage(x,y,w,h),"png",new File("build/"+name+".png"));
    }
    static void tap(int x,int y){
        check(click(x+14,y+14,1),"modal consumed "+x+","+y);
        frame();
    }
    static void login(){
        reset();
        Arrays.fill(xp,0);
        Arrays.fill(PlayerSkillXpTable.baseLevels,0);
        Arrays.fill(PlayerSkillXpTable.boostedLevels,0);
        InterfaceList.openInterfaces=new HashTable(8);
        InterfaceList.topLevelInterface=548;
        frame();
        check(!progress.ready,"wait for real stat packet");
        Arrays.fill(PlayerSkillXpTable.baseLevels,1);
        xp[FISH]=threshold(20);
        xp[COOK]=threshold(30);
        frame();
        check(progress.ready && progress.sum()==0,"first totals are baselines");
    }
    static void testSessions() throws Exception {
        login();
        xp[FISH]+=1200;
        xp[COOK]+=440;
        frame();
        frame();
        eq(progress.gain[FISH],1200,"Fishing");
        eq(progress.gain[COOK],440,"Cooking");
        eq(progress.sum(),1640,"one delta per skill");
        System.out.println("PASS C01 session gains from native stat arrays, repeated snapshots and existing XP");
        eq(progress.rate(FISH),-1,"first frame");
        now+=MINUTE-1;
        frame();
        eq(progress.rate(FISH),-1,"first minute");
        now=10*MINUTE;
        frame();
        eq(progress.rate(FISH),7200,"ten-minute rate");
        now+=10*MINUTE;
        frame();
        eq(progress.rate(FISH),3600,"idle included");
        toggle();frame();
        tap(340,290);
        eq(progress.sum(),1640,"reset confirmation");
        tap(340,290);
        eq(progress.sum(),0,"session reset");
        eq(xp[FISH],threshold(20)+1200,"no stat writes");
        eq(progress.rate(FISH),-1,"reset clock");
        toggle();
        reset();frame();
        eq(progress.sum(),0,"reconnect baseline");
        System.out.println("PASS C02 monotonic rates after 60 seconds, idle inclusion, confirmed reset and reconnect");
        for(int i=0;i<COUNT;i++)xp[i]+=i+1;
        frame();
        eq(progress.sum(),300,"24 simultaneous skills");
        XPDropPlugin.plugin drops=new XPDropPlugin.plugin();
        for(int s=0;s<COUNT;s++)drops.OnXPUpdate(s,xp[s]);
        java.lang.reflect.Field visible=XPDropPlugin.plugin.class.getDeclaredField("activeGains");
        visible.setAccessible(true);
        eq(((java.util.List<?>)visible.get(drops)).size(),0,"stock initial totals create no drops");
        xp[0]++;
        drops.OnXPUpdate(0,xp[0]);drops.OnXPUpdate(0,xp[0]);frame();
        eq(((java.util.List<?>)visible.get(drops)).size(),1,"one original drop per change");
        eq(progress.sum(),301,"one V4 gain after stock notification");
        drops.OnLogout();
        drops=new XPDropPlugin.plugin();
        for(int s=0;s<COUNT;s++)drops.OnXPUpdate(s,xp[s]);
        frame();
        eq(((java.util.List<?>)visible.get(drops)).size(),0,"stock replacement does not replay a gain");
        eq(progress.sum(),301,"stock replacement leaves V4 accumulation unchanged");
        toggle();frame();
        check(wheel(65,100,4),"scroll skills");
        frame();
        eq(first,4,"scroll position");
        tap(65,43+20*6);
        eq(selected,FISH,"Fishing row");
        tap(190,288);
        check(!open() && compact && pinned==FISH,"pin Fishing");
        snap("compact",10,42,222,54);
        check(!click(8,42,1),"compact click-through outside");
        check(click(20,45,1),"compact click");
        frame();
        tap(180,279);
        check(!compact,"hide compact");
        xp[0]++;
        frame();
        eq(progress.sum(),302,"overlay toggles never double count");
        toggle();frame();
        check(!click(20,45,1),"hidden pin");
        xp[0]=0;
        frame();
        eq(progress.sum(),302,"downward correction not counted");
        V4.profile("worldA-playerB");
        login();
        eq(progress.sum(),0,"account boundary");
        V4.profile("worldA-playerA");
        System.out.println("PASS C03 simultaneous changes, two stock XP plugin instances, hidden and pinned views, rollback, account reset");
    }
    static void view(int config){
        VarpDomain.activeVarps[965]=config;
        nativeGuide[7].height=nativeGuide[7].baseHeight;
        nativeGuide[8].height=nativeGuide[8].baseHeight;
        HookRequest hook=new HookRequest();
        hook.source=nativeGuide[7];
        hook.arguments=nativeGuide[7].onVarpTransmit;
        ScriptRunner.run(500000,hook);
        check(nativeGuide[7].createdComponents!=null,"native guide script populated");
        nativeGuide[7].height=nativeGuide[7].baseHeight;
    }
    static void testGoals()throws Exception{
        login();
        MiniMenu.size=0;
        API.customMiniMenuIndex=0;
        MiniMenu.addComponentEntries(1,1,tab[143]);
        eq(MiniMenu.size,1,"one native Fishing menu entry");
        int nativeCode=MiniMenu.actions[0];
        eq(MiniMenu.intArgs2[0],(320<<16)+143,"native widget id");
        if(patched)plugin.PluginRepository.OnMiniMenuCreate();
        else menu();
        eq(MiniMenu.size,2,"one extra goal entry");
        MiniMenu.sort();
        eq(MiniMenu.actions[1],nativeCode,"View remains primary");
        eq(MiniMenu.intArgs2[1],(320<<16)+143,"native View target preserved");
        eq(MiniMenu.actions[0],9990,"custom goal action");
        MiniMenu.doAction(0);
        frame();
        check(open() && selected==FISH && editing,"native goal entry to Fishing editor");
        tap(433,211);
        eq(draft,31,"adjust +10");
        tap(242,211);
        eq(draft,30,"adjust -1");
        tap(179,244);
        eq(progress.target[FISH],30,"save target");
        xp[FISH]+=100;
        now+=MINUTE;
        frame();
        eq(progress.left(FISH,30),threshold(30)-threshold(20)-100,"remaining XP");
        tap(180,245);
        check(wheel(303,220,-2),"goal wheel");
        frame();
        eq(draft,32,"goal step");
        tap(180,244);
        eq(progress.from[FISH],xp[FISH],"revised goal sets new baseline");
        xp[FISH]+=500;
        now+=MINUTE;
        frame();
        snap("progress",14,14,PANEL_W,PANEL_H);
        int old=progress.pct(FISH);
        check(old>0 && old<100,"partial progress");
        tap(340,290);tap(340,290);
        eq(progress.pct(FISH),old,"session reset independent");
        reset();frame();
        eq(progress.target[FISH],32,"saved level");
        eq(progress.pct(FISH),old,"saved progress");
        V4.profile("worldA-playerB");
        reset();frame();eq(progress.target[FISH],0,"no character bleed");
        V4.profile("worldB-playerA");
        reset();frame();eq(progress.target[FISH],0,"no world bleed");
        V4.profile("worldA-playerA");
        reset();frame();
        System.out.println("PASS C04 native 320 Fishing menu, editor steps, persisted goal in "+(patched?"isolated V4 profile files":"simulated scoped preference store"));
        check(!progress.set(FISH,20) && !progress.set(FISH,-1) && !progress.set(FISH,100),"reject invalid");
        eq(progress.target[FISH],32,"preserve valid target");
        xp[FISH]=threshold(36);
        frame();
        eq(progress.left(FISH,32),0,"past target");
        eq(progress.pct(FISH),100,"progress bounded");
        toggle();frame();
        select(FISH,false);
        tap(330,240);
        eq(progress.target[FISH],0,"goal cleared");
        reset();frame();eq(progress.target[FISH],0,"goal clear survives restart");
        V4.put("skill.goal.10","zz,123");reset();frame();eq(progress.target[FISH],0,"bad preference ignored");
        System.out.println("PASS C05 invalid target handling, overshoot, clear, corrupted local goal");
        eq(threshold(2),83,"level two");
        eq(threshold(99),13034431,"level cap");
        // Independent cross-check of the server Skills.getExperienceByLevel
        // arithmetic, without creating an Entity or starting a game world.
        int points=0;
        for(int i=2;i<=MAX;i++){
            points+=(int)Math.floor((i-1)+300.0*Math.pow(2.0,(i-1)/7.0));
            eq(threshold(i),points/4,"server threshold formula "+i);
            eq(levelOf(threshold(i)-1),i-1,"level below threshold "+i);
            eq(levelOf(threshold(i)),i,"level exact threshold "+i);
        }
        xp[FISH]=threshold(99)-1;
        frame();
        check(progress.set(FISH,99),"last reachable level");
        PlayerSkillXpTable.boostedLevels[FISH]=109;
        frame();eq(progress.left(FISH,99),1,"boost ignored");
        xp[FISH]++;frame();
        eq(progress.pct(FISH),100,"cap progress");
        eq(progress.left(FISH,progress.next(FISH)),0,"cap next XP");
        select(FISH,true);
        check(!editing && !progress.set(FISH,99),"no unreachable goals");
        System.out.println("PASS C06 all level boundaries, temporary boosts, maximum level");
    }

    static void testGuides()throws Exception{
        login();
        Class<?> table=Class.forName("content.global.handlers.iface.tabs.StatsTabInterface$SkillConfig");
        Object[] entries=table.getEnumConstants();
        eq(entries.length,24,"server skill count");
        int headings=0, numbered=0, memberships=0;
        for(Object entry:entries){
            int config=(int)table.getMethod("getConfigID").invoke(entry);
            int skill=(int)table.getMethod("getSkillID").invoke(entry);
            int child=(int)table.getMethod("getButtonID").invoke(entry);
            eq(SKILLS_TAB[child-125],skill,"320 mapping "+entry);
            eq(GUIDE[config],skill,"499 mapping "+entry);
            check(tab[child].ops[0].toString().equals("View"),"native View "+entry);
            view(config);
            check(nativeGuide[6].text.toString().equalsIgnoreCase(NAMES[skill]),"native guide "+entry);
            int low=100, firstY=-1;
            for(Component row:nativeGuide[7].createdComponents){
                if(row==null || row.type!=4 || row.text==null)continue;
                String text=row.text.toString();
                if(text.contains("Members:"))memberships++;
                if(row.baseX==0 && text.matches("[0-9]{1,2}") && Integer.parseInt(text)<low){
                    low=Integer.parseInt(text);firstY=row.baseY;
                }
            }
            if(firstY>=0){
                progress.xp[skill]=threshold(low);
                Guide g=new Guide();
                g.attach(nativeGuide[7],config,0);
                eq(g.prior,firstY,"first level row "+entry);
                int next=100,where=-1;
                for(Component row:nativeGuide[7].createdComponents){
                    if(row==null || row.type!=4 || row.text==null || row.baseX!=0)continue;
                    String label=row.text.toString().trim();
                    if(!label.matches("[0-9]{1,2}"))continue;
                    int level=Integer.parseInt(label);
                    if(level>low && level<next){next=level;where=row.baseY;}
                }
                eq(g.upcoming,next==100?-1:next,"next requirement "+entry);
                eq(g.next,where,"upcoming row "+entry);
                if(where>=0){
                    progress.xp[skill]=threshold(next)-1;
                    g.attach(nativeGuide[7],config,0);
                    eq(g.next,where,"unearned row remains upcoming "+entry);
                    progress.xp[skill]++;
                    g.attach(nativeGuide[7],config,0);
                    eq(g.prior,where,"earning the listed level selects it "+entry);
                }
                numbered++;
            }else{
                check(skill==3,"only Hitpoints explanatory first page lacks levels");
                headings++;
            }
        }
        check(numbered==23 && headings==1 && memberships>0,"guide page types");
        System.out.println("PASS C07 24 real opening pages via CS2 script 23, server enum cross-check, 23 numbered and one explanatory");
        login();
        ComponentPointer pointer=new ComponentPointer();
        pointer.interfaceId=499;
        InterfaceList.openInterfaces.put(pointer,(548L<<16)+11);
        view(15);
        Component list=nativeGuide[7];
        list.scrollY=0;
        frame();
        snap("guide-tools",25,58,311,21);
        Mouse.lastMouseX=170;Mouse.lastMouseY=64;frame();
        check((surface.getRGB(26,9)&0xffffff)!=0,"native guide hover shown");
        snap("guide-upcoming",25,8,311,71);
        Mouse.lastMouseX=Mouse.lastMouseY=-1;frame();
        check((surface.getRGB(26,9)&0xffffff)==0,"guide preview clears on leave");
        check(click(43,60,1),"jump to current");
        frame();
        eq(list.scrollY,128,"level 20 row");
        check(click(155,60,1),"jump next");
        frame();
        eq(list.scrollY,160,"level 35 row");
        eq(nativeGuide[8].createdComponents[1].y,89,"guide scrollbar follows jump");
        check(wheel(200,120,-2),"wheel consumed");
        frame();eq(list.scrollY,96,"wheel scroll");
        check(!wheel(600,390,-1),"camera available outside");
        pointer.unlink();frame();
        view(15);list.scrollY=0;
        InterfaceList.openInterfaces.put(pointer,(548L<<16)+11);
        frame();eq(list.scrollY,96,"reopen remembers position");
        view(16);list.scrollY=0;
        frame();eq(list.scrollY,0,"different skill separate");
        wheel(50,150,3);frame();
        view(15);list.scrollY=0;
        frame();eq(list.scrollY,96,"Fishing restored");
        VarbitType section=VarbitTypeList.get(3289);
        eq(section.baseVar,965,"native guide subsection variable");
        view(15|(1<<section.startBit));
        frame();
        eq(VarpDomain.getVarbit(3289),1,"native fishing subsection");
        eq(list.scrollY,0,"unvisited subsection starts at top");
        wheel(120,150,1);frame();
        int second=list.scrollY;
        view(15);frame();
        eq(list.scrollY,96,"main Fishing page unaffected by subsection");
        view(15|(1<<section.startBit));frame();
        eq(list.scrollY,second,"subsection remembers its own position");
        view(15);frame();
        list.height=list.scrollMaxV-18;
        renderAt(graphics,1100,760,now);
        eq(list.scrollY,18,"scroll clamp after resize");
        check(click(255,60,1),"open goal from guide");
        frame();check(open() && selected==FISH,"Fishing from guide");
        reset();check(!open() && !wheel(120,80,1),"logout clears input");
        System.out.println("PASS C08 native guide current and upcoming, scroll capture, close-reopen, switch, resize and goal link");
    }
    public static void main(String[] args)throws Exception {
        patched=args.length>1 && args[1].equals("staged");
        V4.profile("worldA-playerA");
        try(V4SkillCache cache=new V4SkillCache(args[0],3);
            V4SkillCache scripts=new V4SkillCache(args[0],12);
            V4SkillCache vars=new V4SkillCache(args[0],22);
            V4SkillCache enums=new V4SkillCache(args[0],17);
            V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache sprites=new V4SkillCache(args[0],8);
            V4SkillCache items=new V4SkillCache(args[0],19)){
            client.js5Archive12=scripts.js;
            client.js5Archive13=fonts.js;
            client.js5Archive8=sprites.js;
            InterfaceList.aClass153_12=sprites.js;
            InterfaceList.aClass153_64=fonts.js;
            InterfaceList.components=new Component[800][];
            InterfaceList.components[548]=cache.components(548);
            for(Component c:InterfaceList.components[548])if(c!=null){c.x=c.baseX;c.y=c.baseY;}
            nativeGuide=InterfaceList.components[499]=cache.components(499);
            tab=InterfaceList.components[320]=cache.components(320);
            EnumTypeList.init(enums.js);
            VarbitTypeList.init(vars.js);
            ObjTypeList.archive=items.js;
            testSessions();
            testGoals();
            testGuides();
            System.out.println("PASS "+checks+" offline assertions");
        }finally{
            graphics.dispose();
        }
    }
}
