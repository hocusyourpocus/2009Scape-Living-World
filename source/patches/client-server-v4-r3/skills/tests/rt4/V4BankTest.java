package rt4;

/** Exercises the original bank search, scrollbar and refresh scripts in memory. */
public final class V4BankTest {
 static Component[] bank;
 static Component rows;
 static boolean enabled;
 static boolean patched;
 static void setup(Component[] c){
    for(Component t:c)if(t!=null){
        t.x=t.baseX;t.y=t.baseY;t.width=t.baseWidth;t.height=t.baseHeight;
    }
 }
 static void run(Component source,Object... args){
    HookRequest req=new HookRequest();req.source=source;req.arguments=args;
    req.op=1;
    if(enabled&&!patched)V4Bank.before(req);
    ScriptRunner.run(500000,req);
    if(enabled&&!patched)V4Bank.after(req);
 }
 static int checks;
 static void check(boolean value,String message){
    checks++;
    if(!value)throw new AssertionError(message);
 }
 static int count(){
    int n=0;
    if(rows.createdComponents!=null)for(Component r:rows.createdComponents)if(r!=null&&!r.hidden)n++;
    return n;
 }
 static void search(String term){
    VarcDomain.varcstrs[22]=JagString.of(term);
    client.loop+=15;
    run(bank[20],1475);
 }
 static void refresh(){
    run(rows,rows.onInvTransmit);
    check(rows.onTimer!=null&&(int)rows.onTimer[0]==1452,"native refresh queued");
    client.loop+=15;
    run(rows,rows.onTimer);
 }
 static void scroll(int y){
    run(rows,157,bank[95].id,rows.id,y,1);
 }
 static int thumb(){
    return bank[95].createdComponents[1].baseY;
 }
 static void searchButton(){
    MiniMenu.size=0;
    MiniMenu.addComponentEntries(10,10,bank[20]);
    int chosen=-1;
    for(int i=0;i<MiniMenu.size;i++)if(MiniMenu.ops[i].toString().equals("Search"))chosen=i;
    check(chosen>=0,"native search button missing after previous toggle");
    MiniMenu.doAction(chosen);
 }
 static void amountExit(){
    InterfaceList.openInterfaces=new HashTable(8);
    ComponentPointer owner=new ComponentPointer();owner.interfaceId=762;
    InterfaceList.openInterfaces.put(owner,(548L<<16)+11);
    Protocol.outboundBuffer.setKey(new int[4]);
    change(4893,1);
    for(int i=0;i<109;i++)Inv.updateContainer(i%5==0?1511:554,i,100,95);
    client.loop=100;
    run(rows,rows.anObjectArray3);
    searchButton();V4Bank.tick();
    check(VarcDomain.varcs[188]==1&&VarcDomain.varcs[5]==11,"native menu opened search");
    search("e");scroll(180);
    check(count()==87&&rows.scrollY==180,"one-letter filtered bank");
    int outgoing=Protocol.outboundBuffer.offset;
    for(int q:new int[]{7,3}){
       run(null,109,JagString.of("Enter the amount:"));
       VarcDomain.varcstrs[22]=JagString.of(Integer.toString(q));
       run(InterfaceList.components[752][5],1548,8);
       Inv.updateContainer(554,1,q==7?93:90,95);
       refresh();V4Bank.tick();
       check(count()==87&&rows.scrollY==180&&VarcDomain.varcs[5]==0&&VarcDomain.varcs[188]==1,"filter survived quantity");
       if(q==7)for(int n:new int[]{86,87}){
           Inv.updateContainer(554,1,n,95);refresh();V4Bank.tick();
           check(rows.createdComponents[1].objCount==n&&rows.scrollY==180&&count()==87,"repeat and deposit updates");
       }
    }
    check(rows.createdComponents[1].objCount==90&&Protocol.outboundBuffer.offset==outgoing,"refresh issued no extra actions");
    searchButton();V4Bank.tick();
    check(VarcDomain.varcs[188]==0&&VarcDomain.varcs[5]==0,"exit after amount restore");
    check(count()==109&&!rows.createdComponents[0].hidden,"unfiltered list after exit "+count());
    check(!bank[24].text.toString().contains("search"),"default title");
    check(VarpDomain.getVarbit(4893)==1&&VarcDomain.varcstrs[22].length()==0,"tab unchanged and input cleared");
    searchButton();V4Bank.tick();
    check(VarcDomain.varcs[188]==1&&VarcDomain.varcs[5]==11&&VarcDomain.varcstrs[22].length()==0,"fresh empty prompt after exit");
    search("log");check(count()==22,"different query works");
    VarcDomain.varcstrs[22]=JagString.of("logs");run(bank[20],1475);
    check(bank[20].onTimer!=null&&Integer.valueOf(1476).equals(bank[20].onTimer[0]),"pending text debounce");
    searchButton();V4Bank.tick();
    check(count()==109&&VarcDomain.varcs[188]==0&&bank[20].onTimer==null,"normal clear while typing");
    owner.unlink();V4Bank.reset();change(4893,0);
    System.out.println("PASS D09 native menu Search with no acknowledgement, 109 stacks, e at y180, amounts 7 and 3, full clear and new log query");
 }
 static void change(int varbit,int value){
    VarbitType t=VarbitTypeList.get(varbit);
    int mask=(1<<(t.endBit+1-t.startBit))-1;
    VarpDomain.activeVarps[t.baseVar]=(VarpDomain.activeVarps[t.baseVar]&~(mask<<t.startBit))|((value&mask)<<t.startBit);
    check(VarpDomain.getVarbit(varbit)==value,"fixture varbit "+varbit);
 }
 static void roundTrip(Object[] option){
    InterfaceList.openInterfaces=new HashTable(8);
    ComponentPointer owner=new ComponentPointer();owner.interfaceId=762;
    InterfaceList.openInterfaces.put(owner,(548L<<16)+11);
    change(4885,25);
    change(4893,0);
    search("rune");scroll(110);
    int amount=count();
    check(amount>25 && rows.scrollY==110,"prepare long query");
    run(bank[39],bank[39].onOptionClick);
    change(4893,2);
    V4Bank.tick();
    check(VarcDomain.varcs[188]==0,"ordinary tab ends search");
    run(bank[20],option);
    V4Bank.tick();
    check(VarcDomain.varcstrs[22].length()==0,"wait for server mode");
    change(4893,0);
    V4Bank.tick();
    check(VarcDomain.varcstrs[22].toString().equals("rune"),"restore query");
    check(count()==amount && rows.scrollY==110,"restore search rows and scroll");
    check(InterfaceList.components[752][5].text.toString().equals("rune*"),"search prompt mirrors restored query");
    run(bank[39],bank[39].onOptionClick);
    change(4893,2);
    run(bank[20],option);
    search("coins");change(4893,0);V4Bank.tick();
    check(VarcDomain.varcstrs[22].toString().equals("coins"),"keep newly typed query");
    search("rune");run(bank[39],bank[39].onOptionClick);
    owner.unlink();V4Bank.tick();
    run(bank[20],option);V4Bank.tick();
    check(VarcDomain.varcstrs[22].length()==0,"discard query on close");
    V4Bank.reset();
    System.out.println("PASS D09/D12 native search-to-tab-to-search round trip, newer query wins, close expires cache");
 }
 static void quantityRoundTrip(Object[] option){
    ComponentPointer owner=new ComponentPointer();owner.interfaceId=762;
    InterfaceList.openInterfaces.put(owner,(548L<<16)+11);
    change(4893,patched?1:0); // The staged client must also support the live main tab.
    for(int i=0;i<120;i++)Inv.updateContainer(i%4==0?995:1511,i,100,95);
    refresh();
    if(VarcDomain.varcs[188]==0)run(bank[20],option);
    check(VarcDomain.varcs[188]==1,"open an actual search on active tab");
    search("log");scroll(101);
    check(count()==90 && rows.scrollY==101,"native log query with 90 matching entries");
    String title=bank[24].text.toString();
    check(title.contains("log"),"native search title");
    run(null,109,JagString.of("Enter the amount:"));
    check(VarcDomain.varcs[5]==8 && VarcDomain.varcs[188]==1,"quantity interrupts search without disabling toggle");
    check(VarcDomain.varcstrs[22].length()==0,"109 overwrites the shared query");
    VarcDomain.varcstrs[22]=JagString.of("7");
    V4Bank.tick();refresh();
    check(VarcDomain.varcstrs[22].toString().equals("7") && VarcDomain.varcs[5]==8,"do not alter active quantity input");
    check(bank[24].text.toString().equals(title) && count()==90 && rows.scrollY==101,"inventory refresh during input keeps native filter");
    // Close the native input surface locally. No Enter action or packet.
    run(InterfaceList.components[752][5],1548,8);
    Inv.updateContainer(1511,1,93,95);
    refresh();V4Bank.tick();
    check(VarcDomain.varcs[5]==0 && VarcDomain.varcs[188]==1,"closed input stays closed and search stays selected");
    check(VarcDomain.varcstrs[22].toString().equals("log"),"amount did not replace the query");
    check(bank[24].text.toString().equals(title) && rows.scrollY==101 && count()==90,"restored matching rows, title and position");
    check(rows.createdComponents[1].objCount==93,"only fixture inventory update is present");
    run(null,109,JagString.of("Enter the amount:"));
    VarcDomain.varcstrs[22]=JagString.of("2");
    run(InterfaceList.components[752][5],1548,8);
    V4Bank.tick();refresh();
    check(VarcDomain.varcstrs[22].toString().equals("log") && rows.scrollY==101,"resume before inventory refresh");
    run(null,109,JagString.of("Enter the amount:"));
    run(bank[20],option);
    run(InterfaceList.components[752][5],1548,8);
    V4Bank.tick();
    check(VarcDomain.varcs[188]==0 && !bank[24].text.toString().contains("log"),"explicit clear cancels amount resume");
    run(bank[20],option);search("log");
    run(null,109,JagString.of("Enter the amount:"));
    owner.unlink();
    run(InterfaceList.components[752][5],1548,8);
    V4Bank.tick();
    check(VarcDomain.varcstrs[22].length()==0,"removed bank cannot resume stale search");
    V4Bank.reset();
    System.out.println("PASS D09/D10 shared input interruption, native title and scroll retention, no search reopen or stack actions");
 }
 static void test(){
    // Repeated fixture IDs exercise a tall native list without touching a save.
    for(int i=0;i<151;i++)Inv.updateContainer(i%5==0?995:554+i%3,i,100,95);
    client.loop+=100;
    run(rows,rows.anObjectArray3);
    check(VarcDomain.varcs[188]==0,"search initially closed");
    Object[] option=bank[20].onOptionClick;
    run(bank[20],option);
    check(VarcDomain.varcs[188]==1,"open native search");
    search("rune");
    check(count()==120,"120 matching slots");
    scroll(135);
    check(rows.scrollY==135&&thumb()==60,"native scroll position");
    Inv.updateContainer(-1,1,0,95);
    refresh();
    if(patched){
        check(count()==119 && rows.scrollY==135 && thumb()==60,"staged ScriptRunner hook applied");
        System.out.println("PASS staged client ScriptRunner hook preserved scroll and thumb");
    }else{
        check(count()==119 && rows.scrollY==0 && thumb()==16,"V3 search reset reproduced");
        System.out.println("V3 baseline CS2 1452 refreshed 120 -> 119 results and lost scroll 135 -> 0, thumb 60 -> 16");
    }
    enabled=true;
    scroll(135);
    Inv.updateContainer(554,1,5,95);
    refresh();
    check(count()==120 && rows.scrollY==135 && thumb()==60,"deposited matching slot");
    check(rows.createdComponents[1].objId==554 && rows.createdComponents[1].objCount==5,"fixture updated");
    Inv.updateContainer(-1,1,0,95);
    refresh();
    check(count()==119 && rows.scrollY==135 && thumb()==60,"removed matching slot");
    check(rows.createdComponents[1].hidden,"removed slot not actionable");
    check(VarcDomain.varcstrs[22].toString().equals("rune") && VarcDomain.varcs[188]==1,"query retained");
    scroll(300);
    for(int i=110;i<=150;i++)Inv.updateContainer(-1,i,0,95);
    refresh();
    check(rows.scrollY>0&&rows.scrollY==rows.scrollMaxV-rows.height,"shorter list clamped");
    System.out.println("PASS D09 CS2 refresh kept query and scroll on deposit/removal and clamped shrinking result set");
    search("doesnotexist");
    check(count()==0 && !bank[99].hidden && rows.scrollY==0,"no match");
    search("coins");
    check(count()==22 && bank[99].hidden && rows.scrollY==0,"new query usable");
    for(int i=0;i<110;i+=5)Inv.updateContainer(-1,i,0,95);
    refresh();
    check(count()==0 && !bank[99].hidden && rows.scrollY==0,"last matching stack removed");
    search("rune");
    check(count()>0 && bank[99].hidden,"matching query after empty results");
    System.out.println("PASS D11 no-match and last-match removal remained usable with no visible stale slots");
    int before=count();
    run(bank[20],1474);
    check(VarcDomain.varcs[188]==0&&count()==before,"ordinary bank after clearing");
    run(bank[20],option);
    check(VarcDomain.varcs[188]==1 && VarcDomain.varcstrs[22].length()==0,"native new search starts empty");
    System.out.println("PASS D12 closing and reopening native search clears the term");
    roundTrip(option);
    quantityRoundTrip(option);
    System.out.println("PASS "+checks+" offline bank assertions");
 }
 public static void main(String[] args)throws Exception {
    patched=args.length>1 && args[1].equals("staged");
    try(V4SkillCache cache=new V4SkillCache(args[0],3);
        V4SkillCache scripts=new V4SkillCache(args[0],12);
        V4SkillCache config=new V4SkillCache(args[0],2);
        V4SkillCache vars=new V4SkillCache(args[0],22);
        V4SkillCache enums=new V4SkillCache(args[0],17);
        V4SkillCache fonts=new V4SkillCache(args[0],13);
        V4SkillCache sprites=new V4SkillCache(args[0],8);
        V4SkillCache items=new V4SkillCache(args[0],19)){
        client.js5Archive12=scripts.js;
        client.js5Archive13=fonts.js;
        client.js5Archive8=sprites.js;
        InterfaceList.init(fonts.js,sprites.js,cache.js,null);
        for(int group:new int[]{137,548,751,752,762}){
            Component[] c=InterfaceList.components[group]=cache.components(group);
            setup(c);
        }
        bank=InterfaceList.components[762];
        rows=bank[73];
        EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
        InvTypeList.init(config.js);
        ObjTypeList.archive=items.js;
        ObjTypeList.setAllowMembers(true);
        PlayerList.self=new Player();
        PlayerList.self.username=JagString.of("Reader");
        if(patched)amountExit();
        test();
    }
 }
}
