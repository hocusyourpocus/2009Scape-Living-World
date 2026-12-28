package rt4;

/** Exercise V3 cache tab scripts and the installed V4 profile hook without a world. */
public final class V4TabsTest {
    private static boolean patched;
    private static V4SkillCache cache;
    private static int root,checks;
    private static Component[] c;
    private static int button(int tab){
        return root==746?41+tab:tab<7?38+tab:13+tab;
    }
    private static int slot(int tab){
        return (root==746?93:83)+tab;
    }
    private static void check(boolean ok,String message){
        checks++;
        if(!ok)throw new AssertionError(message);
    }
    private static void run(Component source,Object[] args){
        HookRequest req=new HookRequest();req.source=source;req.arguments=args;req.op=1;
        ScriptRunner.run(100000,req);
        if(!patched)V4Tabs.after(req);
    }
    private static void select(int i){
        Component b=c[button(i)];
        check((int)b.onOptionClick[0]==1303,"native tab button");
        run(b,b.onOptionClick);
    }
    private static void assertCurrent(int i){
        for(int n=0;n<=14;n++)check(c[slot(n)].hidden==(n!=i),"root "+root+", expected tab "+i+", wrong panel "+n);
    }
    private static void attach(int i){
        ComponentPointer ptr=new ComponentPointer();
        ptr.interfaceId=i==1?320:i==3?149:700+i;
        InterfaceList.openInterfaces.put(ptr,((long)root<<16)|slot(i));
    }
    private static void shell(boolean resize,boolean skills){
        V4Tabs.reset();
        root=resize?746:548;
        DisplayMode.resizableSD=resize&&!GlRenderer.enabled;
        DisplayMode.resizable=resize&&GlRenderer.enabled;
        InterfaceList.topLevelInterface=root;
        c=InterfaceList.components[root]=cache.components(root);
        InterfaceList.openInterfaces=new HashTable(16);
        for(int t=0;t<14;t++)if(t!=1||skills)attach(t);
        Component inventory=c[button(3)];
        run(inventory,inventory.anObjectArray3);
        assertCurrent(resize?-1:3);
    }
    private static void frames(){for(int i=0;i<10;i++)V4Tabs.tick();}
    static void inputProfile(V4SkillCache widgets,boolean returning){
        cache=widgets;patched=true;
        shell(false,true);frames();
        if(!returning)select(1);
        assertCurrent(1);
    }
    static int verifyDisplayModes(){
        int start=checks;
        for(boolean hd:new boolean[]{true,false})for(boolean resize:new boolean[]{true,false}){
            GlRenderer.enabled=hd;
            shell(resize,true);frames();
            assertCurrent(1);
            check(GlRenderer.enabled==hd&&DisplayMode.getWindowMode()==(resize?2:hd?1:0),"display flags");
        }
        return checks-start;
    }
    private static void test(){
        V4.profile("tabs-A");
        shell(false,true);frames();
        for(int i=0;i<14;i++){
            select(i);assertCurrent(i);
            check(Integer.toString(i).equals(V4.pref("side.tab","")),"fixed "+i);
        }
        select(1);assertCurrent(1);
        Component logout=c[69];
        run(logout,logout.onOptionClick);
        check(V4.pref("side.tab","").equals("1"),"logout excluded");
        V4.profile("tabs-A");shell(false,false);
        frames();assertCurrent(3);
        attach(1);frames();assertCurrent(1);
        shell(true,true);frames();assertCurrent(1);
        for(int i=0;i<14;i++){
            select(i);assertCurrent(i);
            check(Integer.toString(i).equals(V4.pref("side.tab","")),"resizable "+i);
        }
        select(13);assertCurrent(-1);
        shell(true,true);frames();assertCurrent(-1);
        select(1);assertCurrent(1);
        System.out.println("PASS B04 14 native tabs in fixed and resizable SD, delayed attachment, restore, collapse and logout exclusion");
        V4.profile("tabs-B");shell(false,true);frames();assertCurrent(3);
        select(4);assertCurrent(4);
        V4.profile("tabs-A");shell(false,true);frames();assertCurrent(1);
        V4.profile("tabs-B");shell(true,true);frames();assertCurrent(4);
        System.out.println("PASS B05 independent tab profiles and fixed/resizable transitions");
        V4.profile("tabs-invalid");
        for(String invalid:new String[]{"not-an-id","99","15","-3"}){
            V4.put("side.tab",invalid);
            shell(false,true);frames();assertCurrent(3);
        }
        V4.put("side.tab","1");shell(false,true);select(6);frames();assertCurrent(6);
        System.out.println("PASS B06 invalid stored tab ignored, early user click wins");
        System.out.println("PASS "+checks+" offline tab assertions");
    }
    public static void main(String[] args)throws Exception{
        patched=args.length>1&&args[1].equals("staged");
        try(V4SkillCache widgets=new V4SkillCache(args[0],3);
            V4SkillCache sprites=new V4SkillCache(args[0],8);
            V4SkillCache scripts=new V4SkillCache(args[0],12);
            V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache enums=new V4SkillCache(args[0],17);
            V4SkillCache vars=new V4SkillCache(args[0],22)){
            cache=widgets;
            client.js5Archive12=scripts.js;
            client.js5Archive13=fonts.js;
            client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,cache.js,null);
            EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
            VarpDomain.activeVarps[281]=1000;
            test();
        }
    }
}
