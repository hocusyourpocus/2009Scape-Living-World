package rt4;

/**
 * Preserve the bank's native search viewport across CS2 1452 inventory refreshes.
 * Carry a query across a temporary bank-tab visit until Search is clicked again.
 * No credentials, stack actions, bank contents or player settings are written.
 */
public final class V4Bank {
    private V4Bank(){}
    private static HookRequest pending;
    private static JagString term;
    private static int top;
    private static ComponentPointer session;
    private static Component searchView;
    private static JagString savedQuery;
    private static int savedY,waiting;
    private static boolean amount;
    private static int amountTab;
    private static HookRequest mainTabRefresh;
    private static HookRequest toggle;
    private static JagString[] buttonOps;
    private static Object[] buttonHook;
    private static void clearButton(){
        toggle=null;buttonOps=null;buttonHook=null;
    }
    // CS2 1452 expects search tab zero. This server keeps the all-items tab
    // at one while a native search is open. Supply zero only for that script,
    // without writing any bank or player varbit.
    public static int readVarbit(int id){
        int v=VarpDomain.getVarbit(id);
        return id==4893 && v==1 && mainTabRefresh!=null && VarcDomain.varcs[188]==1 ? 0 : v;
    }

    private static ComponentPointer bank(){
        HashTable open=InterfaceList.openInterfaces;
        if(open!=null)for(Node bucket:open.nodes)
            for(Node n=bucket.nextNode;n!=null && n!=bucket;n=n.nextNode)
                if(n instanceof ComponentPointer && ((ComponentPointer)n).interfaceId==762)return (ComponentPointer)n;
        return null;
    }
    private static void discard(){
        session=null;searchView=null;savedQuery=null;savedY=waiting=0;amount=false;
    }
    public static void reset(){mainTabRefresh=null;clearButton();discard();pending=null;term=null;top=0;}
    private static int script(HookRequest request){
        if(request==null || request.source==null || (request.source.id>>>16)!=762
                || request.arguments==null || request.arguments.length==0 || !(request.arguments[0] instanceof Integer))return -1;
        return (int)request.arguments[0];
    }
    private static void remember(HookRequest request,int script){
        if(script<1492 || script>1499 || (request.source.id&65535)!=39-2*(script-1492)
                || request.op!=1 || VarcDomain.varcs[188]!=1)return;
        capture(false);
    }
    private static void capture(boolean quantity){
        if(VarcDomain.varcs[5]!=0 && VarcDomain.varcs[5]!=11)return;
        ComponentPointer owner=bank();
        if(owner==null || InterfaceList.components==null || InterfaceList.components.length<=762
                || InterfaceList.components[762]==null || InterfaceList.components[762].length<=95)return;
        Component view=InterfaceList.components[762][73];
        if(view==null || !current(view))return;
        session=owner;
        searchView=view;
        savedQuery=JagString.of(VarcDomain.varcstrs[22].toString());
        savedY=view.scrollY;
        waiting=0;
        amount=quantity;
        amountTab=VarpDomain.getVarbit(4893);
    }
    private static boolean attached(){
        if(session!=bank() || InterfaceList.components==null || InterfaceList.components.length<=762
                || InterfaceList.components[762]==null || InterfaceList.components[762].length<=95
                || InterfaceList.components[762][73]!=searchView){
            discard();return false;
        }
        return true;
    }
    private static boolean quantityPrompt(HookRequest request){
        return request!=null && request.arguments!=null && request.arguments.length==2
            && request.arguments[0] instanceof Integer && (int)request.arguments[0]==109
            && request.arguments[1] instanceof JagString
            && "Enter the amount:".equals(request.arguments[1].toString());
    }
    // CS2 109 and bank search share string slot 22. Keep quantity entry fully
    // native and only restore a filter which the same bank still has selected.
    private static void resumeAmount(boolean refresh){
        if(!amount || !attached())return;
        int mode=VarcDomain.varcs[5];
        if(VarcDomain.varcs[188]!=1 || VarpDomain.getVarbit(4893)!=amountTab
                || searchView.hidden || (mode!=8 && mode!=0)){discard();return;}
        if(mode==8){
            // An inventory update while typing must not turn the amount into a search.
            if(refresh)filter(searchView,savedQuery,savedY);
            return;
        }
        Component view=searchView;
        JagString query=savedQuery;
        int y=savedY;
        discard();
        VarcDomain.varcstrs[22]=query;
        filter(view,query,y);
    }
    public static void tick(){
        if(savedQuery==null)return;
        if(amount){resumeAmount(false);return;}
        if(!attached())return;
        if(waiting<=0)return;
        // Wait for the server-selected search tab. Never replace newly typed input.
        if(--waiting==0 || VarcDomain.varcs[188]!=1 || VarcDomain.varcs[5]!=11
                || (VarcDomain.varcstrs[22]!=null && VarcDomain.varcstrs[22].length()>0)){
            discard();return;
        }
        if(VarpDomain.getVarbit(4893)>1)return;
        Component[] chat=InterfaceList.components[752];
        if(chat==null || chat.length<=5 || chat[5]==null)return;
        Component view=searchView;
        JagString query=savedQuery;
        int y=savedY;
        discard();
        VarcDomain.varcstrs[22]=query;
        String text=query.toString();
        StringBuilder escaped=new StringBuilder();
        for(int i=0;i<text.length();i++){
            char ch=text.charAt(i);
            if(ch=='<')escaped.append("<lt>");
            else if(ch=='>')escaped.append("<gt>");
            else escaped.append(ch);
        }
        chat[5].text=JagString.of(escaped.append('*').toString());
        if(chat[5].rectangle>=0)InterfaceList.redraw(chat[5]);
        filter(view,query,y);
    }
    private static void filter(Component view,JagString query,int y){
        HookRequest filter=new HookRequest();
        filter.source=view;
        filter.arguments=new Object[]{1479,query};
        ScriptRunner.run(200000,filter);
        restore(view,y);
    }

    private static boolean refresh(HookRequest request){
        return request!=null && request.source!=null && request.source.id==((762<<16)|73)
            && request.arguments!=null && request.arguments.length>0
            && request.arguments[0] instanceof Integer && (int)request.arguments[0]==1452;
    }
    private static boolean current(Component view){
        Component[][] widgets=InterfaceList.components;
        if(widgets==null || widgets.length<=762 || widgets[762]==null || widgets[762].length<=95
                || widgets[762][73]!=view || view.hidden || view.height<=0)return false;
        return VarcDomain.varcs[188]==1 && VarcDomain.varcstrs[22]!=null
             && VarcDomain.varcstrs[22].length()>0 && VarpDomain.getVarbit(4893)<=1;
    }
    public static void before(HookRequest request){
        mainTabRefresh=null;
        if(refresh(request) && VarcDomain.varcs[188]==1 && VarpDomain.getVarbit(4893)==1
                && !request.source.hidden && (amount || current(request.source)))
            mainTabRefresh=request;
        if(quantityPrompt(request)){
            if(!amount && VarcDomain.varcs[188]==1)capture(true);
            return;
        }
        int id=script(request);
        if(id<0)return;
        if(id==1471 && (request.source.id&65535)==20){
            // 1471 removes its own action until CS2 1472 gets a varc 190
            // acknowledgement. This server can stay on tab one without sending
            // that acknowledgement. Retain only the native Search bindings.
            Component c=request.source;
            toggle=request;buttonOps=c.ops;buttonHook=c.onOptionClick;
            // The nested 1474 must run the all-items layout on exit as well.
            if(VarcDomain.varcs[188]==1 && VarpDomain.getVarbit(4893)==1)mainTabRefresh=request;
        }
        if(amount && (id==1471 || id==1474 || (id>=1491 && id<=1499))){discard();return;}
        if(id==1449 || (id==1471 && VarcDomain.varcs[188]==1))discard();
        if(id>=1492 && id<=1499)remember(request,id);
        if(amount)return;
        if(!refresh(request))return;
        pending=null;
        term=null;
        Component view=request.source;
        if(view.scrollY<=0 || !current(view))return;
        pending=request;
        term=VarcDomain.varcstrs[22];
        top=view.scrollY;
    }
    public static void after(HookRequest request){
        if(request==mainTabRefresh)mainTabRefresh=null;
        if(request!=null && request==toggle){
            Component c=request.source;
            if(c.onOptionClick==null && c.ops==null && buttonHook!=null && buttonOps!=null){
                c.onOptionClick=buttonHook;
                c.ops=buttonOps;
            }
            if(VarcDomain.varcs[188]==0){
                // Cancel a pending text debounce so it cannot reapply a closed filter.
                if(c.onTimer!=null && c.onTimer.length>0 && Integer.valueOf(1476).equals(c.onTimer[0]))c.onTimer=null;
                if(VarcDomain.varcs[5]==0)VarcDomain.varcstrs[22]=JagString.EMPTY;
            }
            clearButton();
        }
        if(amount){
            if(quantityPrompt(request) && VarcDomain.varcs[5]!=8)discard();
            else if(refresh(request))resumeAmount(true);
            return;
        }
        if(savedQuery!=null && script(request)==1471 && (request.source.id&65535)==20
                && VarcDomain.varcs[188]==1 && VarcDomain.varcs[5]==11)waiting=160;
        if(request==null || request!=pending)return;
        JagString original=term;
        pending=null;
        term=null;
        Component view=request.source;
        if(!current(view) || !original.strEquals(VarcDomain.varcstrs[22]))return;
        restore(view,top);
    }
    private static void restore(Component view,int y){
        int bounded=Math.min(y,Math.max(0,view.scrollMaxV-view.height));
        if(bounded<=0 || view.scrollY!=0)return;
        Component scrollbar=InterfaceList.components[762][95];
        if(scrollbar==null || scrollbar.createdComponents==null || scrollbar.createdComponents.length<2
                || scrollbar.createdComponents[1]==null)return;
        // CS2 1479 resets both the content and thumb. Its own final scrollbar
        // routine (157) synchronizes both, using the freshly filtered extent.
        HookRequest position=new HookRequest();
        position.source=view;
        position.arguments=new Object[]{157,scrollbar.id,view.id,bounded,1};
        ScriptRunner.run(10000,position);
    }
}
