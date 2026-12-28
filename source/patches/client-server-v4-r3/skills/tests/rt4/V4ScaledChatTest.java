package rt4;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import static rt4.V4ChatTest.*;

/** The installed V4 logical-to-display transform, native SD glyphs and indexed menus. */
public final class V4ScaledChatTest {
    private static final int X=11,Y=20;
    static final java.awt.Canvas canvas=new java.awt.Canvas();
    private static final BufferedImage source=new BufferedImage(600,512,BufferedImage.TYPE_INT_RGB);
    private static final BufferedImage stretched=new BufferedImage(1200,1024,BufferedImage.TYPE_INT_RGB);
    private static int px(int n){return (int)Math.ceil(n*V4.scale-0.00001);}
    private static void stretch(){
        source.setRGB(0,0,600,512,pixels,0,600);
        Graphics original=stretched.createGraphics(),out=V4.graphics(original);
        out.drawImage(source,0,0,null);
        out.dispose();original.dispose();
    }
    private static boolean ink(int x,int y,int w,int h){
        for(int j=px(y);j<px(y+h);j++)
            for(int i=px(x);i<px(x+w);i++)
                if((stretched.getRGB(i,j)&0xffffff)!=0)return true;
        return false;
    }
    private static void target(int i,String verb){
        Component selected=c[i];
        V4Text.Row data=row(i);
        check(data.lines>=2,"wrapped native target");
        for(int line=0;line<data.lines;line++){
            int logical=selected.y+line*14;
            c[56].scrollY=Math.max(0,Math.min(c[56].scrollMaxV-c[56].height,logical-22));
            layout();
            int first=Y+logical-c[56].scrollY;
            Arrays.fill(pixels,0);
            SoftwareRaster.setClip(X,Y,X+selected.width,Y+c[56].height);
            for(int k=58;k<=157;k++)if(row(k)!=null){
                Component r=c[k];
                V4Text.draw(font,r.text,X,Y+r.y-c[56].scrollY,r.width,r.height,0xffffff,-1,0,0,14,r);
            }
            SoftwareRaster.setClip(0,0,600,512);
            stretch();
            check(ink(X,first,selected.width,14),"scaled line has glyphs");
            check(!ink(X+selected.width,first,4,14),"row respects right clip");
            for(int dy:new int[]{0,6,13})for(int dx:new int[]{0,selected.width/2,selected.width-1}){
                int displayX=px(X+dx),displayY=px(first+dy);
                int x=V4.logical(displayX)-X;
                int y=V4.logical(displayY)-Y+c[56].scrollY;
                eq(x,dx,"display X");
                eq(y,logical+dy,"display Y");
                MiniMenu.size=0;
                mouseMenu(displayX,displayY,selected);
                boolean found=false;
                for(int j=0;j<MiniMenu.size;j++){
                    eq(MiniMenu.intArgs2[j],selected.id,"scaled target ID");
                    if(MiniMenu.ops[j].toString().contains(verb)){
                        check(MiniMenu.opBases[j].toString().contains(i==65?"WWWWWWWWWWWW":"Trader"),"menu sender");
                        found=true;
                    }
                }
                check(found,"scaled "+verb);
                V4Menu.cancel();
            }
        }
    }
    static void mouseMenu(int displayX,int displayY,Component sender){
        int mask=java.awt.event.InputEvent.META_DOWN_MASK|java.awt.event.InputEvent.BUTTON3_DOWN_MASK;
        Mouse.instance.mousePressed(new java.awt.event.MouseEvent(canvas,501,0,mask,displayX,displayY,1,false,3));
        Mouse.loop();
        eq(Mouse.clickButton,2,"native right click");
        ScriptRunner.anInt3751=Mouse.clickX;ScriptRunner.anInt1892=Mouse.clickY;
        Cs1ScriptRunner.renderComponent(X,Y-c[56].scrollY,X-sender.x,c,X+sender.width,c[56].id,Y,Y+c[56].height,0);
        SoftwareRaster.setClip(0,0,600,512);
        Protocol.method843();
        check(Cs1ScriptRunner.aBoolean108&&V4Menu.items!=null,"native menu opened");
        Mouse.instance.mouseReleased(new java.awt.event.MouseEvent(canvas,502,0,0,displayX,displayY,1,false,3));
        Mouse.loop();
    }
    static void caption(int size){
        for(int edge:new int[]{-9,0,388,391}){
            Arrays.fill(pixels,0);
            V4Text.view(31,30,390,295);
            V4Text.say(font,JagString.of("W".repeat(80)),31+edge,edge<=0?28:333,0xffdd00,0);
            eq(V4Text.spoken.size(),1,"edge speech event");
            Rectangle box=V4Text.spoken.get(0);
            check(new Rectangle(31,30,390,295).contains(box),"caption rectangle in view");
            stretch();
            check(ink(box.x,box.y,box.width,box.height/2),"scaled upper line");
            check(ink(box.x,box.y+box.height/2,box.width,box.height/2),"scaled lower line");
            check(!ink(19,30,12,295)&&!ink(421,30,12,295),"horizontal edge clip");
            check(!ink(31,20,390,10)&&!ink(31,325,390,10),"vertical edge clip");
        }
    }
    static void wordLimits(){
        String shortWords="No split inside a word until required.";
        String token="W".repeat(24);
        int limit=V4Text.measure(font,token);
        JagString exact=JagString.of("Prefix "+token+" suffix");
        check(V4Text.breakWords(font,exact,limit)==exact,"exact fitting word left intact");
        int longest=Arrays.stream(shortWords.split(" ")).mapToInt(s->V4Text.measure(font,s)).max().orElseThrow();
        check(V4Text.breakWords(font,JagString.of(shortWords),longest).toString().equals(shortWords),"ordinary words left intact");
        check(V4Text.breakWords(font,JagString.of("Prefix "+token+"W suffix"),limit).toString().equals("Prefix "+token+" W suffix"),"only oversized run split");
        c[56].scrollY=104;layout();
        String first=anchor();
        for(int scale:new int[]{100,125,150,175,200}){
            V4.scale=scale/100.0;
            push(2,"Reader","R"+scale+" "+"W".repeat(70));
            receive();
            for(int i=58;i<=157;i++)c[i].width=scale==125||scale==175?484:310;
            layout();verifyGeometry();
            check(first.equals(anchor()),"history anchor after arrival and scale "+scale);
            eq((int)Arrays.stream(V4Text.rows).filter(r->r!=null&&r.source.toString().contains("R"+scale+" ")).count(),1,"new message occurs once");
        }
        System.out.println("PASS F05 exact-fit boundary and one-glyph overflow, arrivals while changing available width and display scale, scroll anchor preserved");
    }
    static void captionBoundary(){
        // Find an exact two-line fit for a legal 80-character sentence then
        // narrow the viewport by a single logical pixel.
        String text="We will wait by the west bank. Meet us near the willow trees before we leave.";
        int edge=15;
        while(V4Text.pair(font,text,edge)==null)edge++;
        check(text.length()<=80&&edge>125,"sentence within the message limit");
        Player actor=PlayerList.players[13]=new Player();actor.username=JagString.of("Banker");
        speech(actor,13,text);receive();
        for(int i=58;i<=157;i++)c[i].width=310;
        layout();
        V4Text.Row chat=Arrays.stream(V4Text.rows).filter(r->r!=null&&r.source.toString().contains(text)).findFirst().orElseThrow();
        check(chat.lines>1,"whole sentence retained in expandable row");
        for(int size:V4.SIZES){
            V4.scale=size/100.0;
            for(int cap:new int[]{edge,edge-1}){
                int width=cap+10;
                String[] result=V4Text.caption(font,text,cap,2);
                if(cap==edge){
                    eq(result.length,2,"fits on two lines");
                    check(String.join("",result).replace(" ","").equals(text.replace(" ","")),"every glyph at exact boundary");
                }else{
                    eq(result.length,1,"over-limit notice");
                    check(result[0].equals("Full message in chat."),"complete chat reference");
                }
                for(int x:new int[]{19,23+width}){
                    Arrays.fill(pixels,0);
                    V4Text.view(21,30,width,245);
                    V4Text.say(font,actor.chatMessage,x,33,0xffdd00,0);
                    eq(V4Text.spoken.size(),1,"one visible edge caption");
                    Rectangle r=V4Text.spoken.get(0);
                    check(new Rectangle(21,30,width,245).contains(r),"exact boundary contained");
                    check(r.height<=2*Math.max(14,font.lineHeight+2)+3,"at most two visible lines");
                    stretch();
                    check(ink(r.x,r.y,r.width,r.height),"caption visible");
                    check(!ink(12,30,9,245)&&!ink(21+width,30,9,245),"caption inside horizontal bounds");
                    check(Chat.messages[0].toString().equals(text),"chat history still complete");
                }
            }
        }
        System.out.println("PASS F08 full native actor sentence at two-line width "+edge+" and notice one pixel narrower, full chat at all scales");
    }
    static void crowd(){
        JagString[] actors=new JagString[8];
        for(int i=0;i<8;i++)actors[i]=JagString.of("Speaker "+i+" beside the bank");
        for(int frame=0;frame<36;frame++){
            V4Text.view(22,21,512,330);
            for(int i=0;i<actors.length;i++)
                V4Text.say(font,actors[i],45+frame*13+2*i,15+frame*9+i,0xffdd00,0);
            eq(V4Text.spoken.size(),8,"moving group visible");
            for(int i=0;i<8;i++){
                Rectangle r=V4Text.spoken.get(i);
                check(new Rectangle(22,21,512,330).contains(r),"moving group containment");
                for(int j=0;j<i;j++)check(!r.intersects(V4Text.spoken.get(j)),"moving caption collision");
            }
        }
        V4Text.view(10,10,150,100);
        for(int i=0;i<30;i++)V4Text.say(font,actors[i%8],80,60,0xffff00,0);
        check(V4Text.moreSpeech,"notice when area filled");
        V4Text.view(10,10,150,100);
        V4Text.say(font,actors[0],80,60,0xffff00,0);
        check(!V4Text.moreSpeech && V4Text.spoken.size()==1,"speech returns after temporary crowding");
        V4Skills.compact=true;V4Skills.pinned=10;
        try{
            Rectangle box=V4Skills.trackerBounds();
            check(box!=null,"tracker active");
            for(int height:new int[]{330,480}){
                V4Text.view(4,4,512,height);
                for(int k=0;k<4;k++){
                    V4Text.say(font,actors[k],175+k*15,92,0xffff00,0);
                    eq(V4Text.spoken.size(),k+1,"tracker and captions fit");
                    check(!V4Text.spoken.get(k).intersects(box),"caption under Fishing tracker");
                }
            }
        }finally{ V4Skills.compact=false;V4Skills.pinned=-1; }
    }
    static void speech(Player actor,int id,String text){
        Packet inbound=Protocol.inboundBuffer;
        inbound.offset=0;inbound.pjstr(JagString.of((actor==PlayerList.self?"":"~")+text));
        int end=inbound.offset;inbound.offset=0;
        Protocol.readExtendedPlayerInfo(32,id,actor);
        eq(inbound.offset,end,"one actor mask consumed");
        check(actor.chatMessage.toString().equals(text)&&actor.chatLoops>0,"native speech state");
        check(Chat.messages[0].toString().equals(text),"same message in local history");
    }
    static V4SkillCache widgetCache;
    static void switchSession(String name){
        Player old=PlayerList.self;
        plugin.PluginRepository.OnLogout();
        check(V4Text.spoken.isEmpty()&&Arrays.stream(V4Text.rows).allMatch(r->r==null),"logout cleared speech and layout");
        check(!V4.active&&V4.identity==null,"no active profile");
        for(int i=58;i<=157;i++)check(c[i].text.length()==0&&c[i].ops==null,"outgoing character row "+i);
        // Native reset allocates a new self, clears the old actors/history and
        // writes window information only to the isolated, unconnected buffer.
        MouseRecorder.instance=new MouseRecorder();
        Protocol.outboundBuffer.setKey(new int[4]);
        InterfaceList.topLevelInterface=-1;
        InterfaceList.openInterfaces=new HashTable(8);
        client.method4221();
        plugin.PluginRepository.OnLogin();
        check(PlayerList.self!=old&&PlayerList.self.chatMessage==null,"new local actor");
        check(PlayerList.players[13]==null,"old sender no longer visible");
        check(Chat.size==0&&Arrays.stream(Chat.messages).allMatch(s->s==null),"native history cleared");
        PlayerList.self.username=JagString.of(name);
        V4.profile("reconnect-"+name);
        for(int id:new int[]{548,751,752,137})InterfaceList.components[id]=widgetCache.components(id);
        c=InterfaceList.components[137];setup(c);
        HookRequest all=new HookRequest();
        all.source=InterfaceList.components[751][2];all.arguments=all.source.onOptionClick;all.op=1;
        ScriptRunner.run(500000,all);
        eq(VarcDomain.varcs[41],0,"All channel selected");
        for(int id:new int[]{57,51}){
            HookRequest h=new HookRequest();h.source=c[id];h.arguments=h.source.anObjectArray3;
            ScriptRunner.run(500000,h);
        }
        messages=new HookRequest();messages.source=InterfaceList.components[751][0];messages.arguments=messages.source.onMsg;
        receive();layout();
        check(Arrays.stream(V4Text.rows).allMatch(r->r==null),"no native row replayed on startup");
    }
    static void exchange(){
        switchSession("Alder");
        for(String next:new String[]{"Alder","Maple"}){
            Player source=PlayerList.players[13]=new Player();
            source.username=JagString.of("Walker");
            PlayerList.size=1;PlayerList.ids[0]=13;
            speech(PlayerList.self,2047,"Last line sent to "+next);
            receive();layout();V4Text.view(12,11,512,330);
            V4Text.say(font,PlayerList.self.chatMessage,130,201,0xffee00,0);
            speech(source,13,"Reply just before "+next);
            receive();
            eq(Chat.size,2,"outgoing and incoming count");
            check(Chat.messages[0].toString().equals("Reply just before "+next)&&Chat.messages[1].toString().equals("Last line sent to "+next),"messages in order");
            V4Text.say(font,source.chatMessage,250,201,0xffee00,0);
            eq(V4Text.spoken.size(),2,"both actors speaking");
            switchSession(next);
        }
        speech(PlayerList.self,2047,"Only Maple is here now.");receive();layout();
        eq(Chat.size,1,"single new message");
        eq((int)Arrays.stream(V4Text.rows).filter(r->r!=null).count(),1,"single new row");
        check(Arrays.stream(V4Text.rows).anyMatch(r->r!=null&&r.source.toString().contains("Only Maple is here now.")),"new character's text");
        System.out.println("PASS F10 native actor speech masks, self and incoming before final redraw, actual plugin logout/login and native actor/history reset on same character and switch, no replay");
    }
    public static void main(String[] args)throws Exception{
        try(V4SkillCache widgets=new V4SkillCache(args[0],3);
            V4SkillCache sprites=new V4SkillCache(args[0],8);
            V4SkillCache scripts=new V4SkillCache(args[0],12);
            V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache enums=new V4SkillCache(args[0],17);
            V4SkillCache vars=new V4SkillCache(args[0],22)){
            client.js5Archive12=scripts.js;client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,widgets.js,null);
            EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
            for(int id:new int[]{548,751,752,137})InterfaceList.components[id]=widgets.components(id);
            c=InterfaceList.components[137];setup(c);
            Sprites.nameIcons=SpriteLoader.loadSoftwareIndexedSprites(sprites.js.getGroupId(Sprites.NAME_ICONS),sprites.js);
            font=c[58].method491(Sprites.nameIcons);font.setNameIcons(Sprites.nameIcons,null);
            SoftwareRaster.setSize(pixels,600,512);Fonts.p12Full=font;
            GameShell.canvasWidth=765;GameShell.canvasHeight=503;
            Mouse.instance=new Mouse();Fonts.b12Full=font;
            PlayerList.self=new Player();PlayerList.self.username=JagString.of("Reader");
            for(int id:new int[]{57,51}){
                HookRequest h=new HookRequest();h.source=c[id];h.arguments=h.source.anObjectArray3;
                ScriptRunner.run(500000,h);
            }
            messages=new HookRequest();messages.source=InterfaceList.components[751][0];messages.arguments=messages.source.onMsg;
            for(int i=0;i<7;i++)push(0,"","A normal bank notice.");
            push(2,"<img=0>WWWWWWWWWWWW","W".repeat(80));
            push(4,"Trader","wishes to trade with you. "+"A longer invitation. ".repeat(5));
            for(int i=0;i<7;i++)push(0,"","Another normal notice.");
            receive();layout();
            for(int width:new int[]{484,310}){
                for(int i=58;i<=157;i++)c[i].width=width;
                layout();verifyGeometry();
                for(int size:V4.SIZES){
                    V4.scale=V4.fit(1920,1080,size)/100.0;
                    target(65,"Add friend");target(66,"Accept trade");caption(size);
                }
            }
            System.out.println("PASS F05/F06/F08 native SD raster and installed transforms 100, 110, 125, 150, 175 and 200%, two widths, AWT right-click through Cs1ScriptRunner and Protocol.method843 on every sender/trade line, four edge captions");
            wordLimits();captionBoundary();
            crowd();
            System.out.println("PASS F09 eight moving captions through 36 frames and overflow recovery");
            widgetCache=widgets;exchange();
            System.out.println("PASS "+checks+" scaled chat checks");
        }finally{V4.scale=1.0;}
    }
}
