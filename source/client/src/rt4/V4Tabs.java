package rt4;

/** Restore only a confirmed native side tab, never a modal or a logout panel. */
public final class V4Tabs {
    private V4Tabs() {}
    private static final String KEY="side.tab";
    private static Component[] shell;
    private static int waiting;
    private static boolean applied;
    public static void reset(){shell=null;waiting=0;applied=false;}
    private static int button(int root,int tab){
        return root==746?41+tab:(tab<7?38+tab:13+tab);
    }
    private static int slot(int root,int tab){return (root==746?93:83)+tab;}
    private static Component[] widgets(int id){
        if(id!=548 && id!=746)return null;
        Component[][] table=InterfaceList.components;
        if(table==null || table.length<=id || table[id]==null || table[id].length<=slot(id,14))return null;
        return table[id];
    }
    private static boolean available(int root,int tab){
        if(InterfaceList.openInterfaces==null)return false;
        int key=(root<<16)|slot(root,tab);
        for(Node bucket:InterfaceList.openInterfaces.nodes)
            for(Node n=bucket.nextNode;n!=null && n!=bucket;n=n.nextNode)
                if(n.key==key && n instanceof ComponentPointer)return true;
        return false;
    }
    private static int visible(int root,Component[] c){
        for(int t=0;t<15;t++){
            Component panel=c[slot(root,t)];
            if(panel!=null && !panel.hidden)return t;
        }
        return -1;
    }
    /** Called after a native CS2 run. Only 1303 is a user side-button action. */
    public static void after(HookRequest r){
        if(r==null || r.source==null || r.arguments==null || r.arguments.length!=2
            || !(r.arguments[0] instanceof Integer) || (int)r.arguments[0]!=1303
            || !(r.arguments[1] instanceof Integer) || !V4.active)return;
        int tab=(int)r.arguments[1],root=InterfaceList.topLevelInterface;
        Component[] c=widgets(root);
        if(c==null || tab<0 || tab>=14 || r.source!=c[button(root,tab)])return;
        int chosen=visible(root,c);
        if(chosen!=tab && !(root==746 && chosen==-1))return;
        shell=c;
        applied=true;
        String next=Integer.toString(chosen);
        if(!next.equals(V4.pref(KEY,"")))V4.put(KEY,next);
    }
    /** Wait for the native login/resize scripts and attachment of the chosen panel. */
    public static void tick(){
        if(!V4.active)return;
        int root=InterfaceList.topLevelInterface;
        Component[] c=widgets(root);
        if(c==null)return;
        if(shell!=c){shell=c;waiting=0;applied=false;}
        if(applied || ++waiting<5)return;
        if(waiting>240){applied=true;return;}
        if((DisplayMode.getWindowMode()>=2)!=(root==746))return;
        int target;
        try{target=Integer.parseInt(V4.pref(KEY,""));}
        catch(NumberFormatException bad){applied=true;return;}
        if(target<-1 || target>13 || (target==-1 && root==548)){applied=true;return;}
        int active=visible(root,c);
        // Respect a server-directed screen, tutorial or a user choice during login.
        if(active!=3 && active!=-1){applied=true;return;}
        if(target>=0 && !available(root,target))return;
        Component owner=c[button(root,3)];
        if(owner==null || owner.anObjectArray3==null || owner.anObjectArray3.length!=2
                || !Integer.valueOf(115).equals(owner.anObjectArray3[0]))return;
        applied=true;
        if(active==target)return;
        HookRequest show=new HookRequest();
        show.source=owner;
        show.arguments=new Object[]{115,target};
        ScriptRunner.run(20000,show);
    }
}
