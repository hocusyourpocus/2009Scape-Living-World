package rt4;
import java.util.Arrays;
import java.awt.Rectangle;

/** Cache-only chat UI tests. In-memory messages, supplied V3 CS2, font and menu implementation. */
public final class V4ChatTest {
    static Component[] c;
    static Font font;
    static HookRequest messages;
    static int checks;
    static final int[] pixels=new int[600*512];
    static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
    static void eq(int got,int wanted,String msg){check(got==wanted,msg+" got="+got+" wanted="+wanted);}
    static void setup(Component[] widgets){
        for(Component a:widgets)if(a!=null){
            a.x=a.baseX;a.y=a.baseY;a.width=a.baseWidth;a.height=a.baseHeight;
        }
    }
    static void push(int type,String sender,String message){
        Chat.add(-1,type,JagString.of(message),JagString.of("Test Clan"),JagString.of(sender));
    }
    static void receive(){ScriptRunner.run(500000,messages);}
    static void layout(){V4Text.begin();V4Text.layout(c);}
    static V4Text.Row row(int i){return V4Text.rows[i-58];}
    static void verifyGeometry(){
        int end=-1;
        for(int i=58;i<=157;i++){
            Component t=c[i];
            V4Text.Row r=row(i);
            if(r==null)continue;
            if(end>=0)eq(t.y,end,"contiguous row "+i);
            eq(t.height,14*r.lines,"height "+i);
            end=t.y+t.height;
            check(r.source==t.text,"native component still owns message "+i);
            if(r.parts==null){
                check(font.getMaxLineWidth(r.paint,r.width)<=r.width,"unindented width "+i);
            }else{
                for(int j=0;j<r.lines;j++){
                    int px=font.getStringWidth(r.parts[j]);
                    check(px<=r.width-(j==0?0:r.indent),"indented width "+i+" line "+j+" px "+px);
                }
            }
        }
        if(end>=0)eq(end,c[56].scrollMaxV,"extent");
        check(c[56].scrollY>=0 && c[56].scrollY<=c[56].scrollMaxV-c[56].height,"scroll bounded");
        int track=c[57].height-32;
        int thumb=Math.max(10,track*c[56].height/c[56].scrollMaxV);
        int range=c[56].scrollMaxV-c[56].height;
        eq(c[57].createdComponents[1].height,thumb,"scrollbar size");
        eq(c[57].createdComponents[1].y,16+(range>0?(track-thumb)*c[56].scrollY/range:0),"scrollbar position");
    }
    static void verifyPaint(int index){
        Component t=c[index];
        V4Text.Row r=row(index);
        Arrays.fill(pixels,0);
        int lines=V4Text.draw(font,t.text,10,12,t.width,t.height,0xffffff,-1,0,0,14,t);
        eq(lines,r.lines,"render lines "+index);
        for(int i=0;i<lines;i++){
            int ink=0;
            for(int y=12+i*14;y<12+i*14+14;y++)for(int x=10;x<10+t.width;x++){
                if(pixels[y*600+x]!=0)ink++;
            }
            check(ink>0,"rendered ink "+index+" line "+i);
        }
        for(int y=0;y<12+t.height+4;y++)for(int x=10+t.width;x<600;x++)
            if(pixels[y*600+x]!=0)throw new AssertionError("horizontal overflow "+index+" @"+x+","+y);
    }
    static void hit(int i,String verb){
        Component t=c[i];
        for(int line=0;line<row(i).lines;line++){
            int y=t.y+line*14+5;
            MiniMenu.size=0;
            for(int j=58;j<=157;j++){
                Component other=c[j];
                if(!other.hidden && other.y<=y && y<other.y+other.height)
                    MiniMenu.addComponentEntries(6,y-other.y,other);
            }
            boolean found=false;
            for(int j=0;j<MiniMenu.size;j++){
                eq(MiniMenu.intArgs2[j],t.id,"action widget "+i);
                if(MiniMenu.ops[j].toString().contains(verb))found=true;
            }
            check(found,"action "+verb+" on line "+line+" of "+i);
        }
    }
    static String anchor(){
        for(int i=58;i<=157;i++)if(row(i)!=null && c[i].y<=c[56].scrollY && c[i].y+c[i].height>c[56].scrollY)
            return c[i].text.toString();
        return "";
    }
    static void test(){
        String longWord="W".repeat(80);
        String bot="Meet me by the fishing shop once you have collected your lobster pots and bait.";
        push(0,"",longWord);
        push(2,"<img=0>WWWWWWWWWWWW",bot);
        push(3,"Whisper","<col=3388dd>These coloured words should keep their colour when the text wraps to a new line.</col>");
        push(4,"Trader","wishes to trade with you. "+"A long invitation. ".repeat(4));
        push(9,"ClanMember","Look for me near the bank. ".repeat(4));
        receive();
        eq(c[61].baseY,42,"native blank padding");
        eq(c[61].height,14,"native row height");
        check(c[61].text.toString().equals(longWord),"80 wide letters preserved");
        check(c[62].text.toString().contains(bot),"bot line preserved");
        int width0=font.getStringWidth(c[61].text),width1=font.getStringWidth(c[62].text);
        check(width0>c[61].width && width1>c[62].width,"V3 row too narrow");
        System.out.println("PASS A04 V3 in-memory Chat.add -> CS2 81, 80 wide letters "+width0+"px and named line "+width1+"px in "+c[61].width+"x"+c[61].height+" widgets, message intact");
        String[] before=new String[5];
        for(int i=0;i<5;i++)before[i]=c[61+i].text.toString();
        layout();verifyGeometry();
        eq(c[61].y,0,"remove blank padding");
        for(int i=61;i<=65;i++){
            check(c[i].text.toString().equals(before[i-61]),"untouched component text "+i);
            verifyPaint(i);
        }
        check(row(62).indent>0 && row(62).parts!=null,"icon and sender indent");
        check(row(63).parts!=null && row(63).parts[1].toString().contains("<col=3388dd>"),"continuation colour");
        check(row(61).paint.toString().replace(" ","").equals(longWord),"long word preserved");
        System.out.println("PASS F04 five native channels, sender icon, hanging continuation, colour and native software font pixels");
        hit(64,"Accept trade");
        hit(62,"Add friend");
        for(int i=0;i<13;i++)push(2,"Player "+i,"Extra "+i+" A good day to be fishing. ".repeat(4));
        receive();layout();verifyGeometry();
        c[56].scrollY=110;layout();
        String initial=anchor();int original=c[56].scrollY;
        push(2,"New","Added new message to chat");
        receive();
        int overwritten=c[56].scrollY;
        layout();
        eq(c[56].scrollY,original,"arrival scroll");
        check(anchor().equals(initial),"arrival source");
        for(int i=58;i<=157;i++)c[i].width=310;
        layout();verifyGeometry();
        check(initial.equals(anchor()),"resize anchor");
        System.out.println("PASS F05 80-letter wrap, scroll arrival restored "+overwritten+" -> "+original+", resize 484 -> 310 preserves first visible message");
        hit(61,"Accept trade");hit(59,"Add friend");
        System.out.println("PASS F06 native MiniMenu menu targets across wrapped sender and trade lines before and after resize");
        for(int i=0;i<100;i++)push(2,"Tester","Row "+i+" "+"Short sentence. ".repeat(4));
        receive();layout();verifyGeometry();
        c[56].scrollY=200;layout();String old=anchor();
        push(2,"Late","New arrival");
        receive();layout();verifyGeometry();
        check(anchor().equals(old),"100-row eviction anchor");
        System.out.println("PASS 100-slot rollover preserves visible message");
        int line=Math.max(14,font.lineHeight+2);
        for(int viewport:new int[]{512,390})for(int edge:new int[]{0,viewport}){
            V4Text.view(0,0,viewport,334);
            V4Text.say(font,JagString.of(longWord),edge,2,0xffffff,-1);
            eq(V4Text.spoken.size(),1,"one edge caption");
            Rectangle r=V4Text.spoken.get(0);
            check(r.height<=2*line+3 && r.x>=0 && r.x+r.width<=viewport && r.y>=0,"two-line edge containment");
            String[] lines=V4Text.pair(font,longWord,viewport-10);
            check(lines.length==2 && String.join("",lines).equals(longWord),"edge letters preserved");
        }
        String[] shortText=V4Text.caption(font,"A very long story about the fishing trip. ".repeat(8),174,2);
        check(shortText.length==1 && shortText[0].equals("Full message in chat."),"complete oversize caption notice");
        check(V4Text.caption(font,longWord,65,2)[0].equals("See chat."),"narrow complete notice");
        for(String part:shortText)check(V4Text.measure(font,part)<=174,"bounded caption");
        V4Text.view(0,0,184,110);
        String full="W".repeat(110);
        push(2,"Speaker",full);receive();layout();
        Arrays.fill(pixels,0);
        V4Text.say(font,JagString.of(full),0,0,0xffffff,-1);
        eq(V4Text.spoken.size(),1,"overwide text still displayed");
        check(Arrays.stream(pixels).anyMatch(p->p!=0),"rendered notice is visible");
        check(Chat.messages[0].toString().equals(full),"complete player text stays in native history");
        System.out.println("PASS F08 edge placement, intact 80-letter speech and explicit two-line fallback for overwide text");
        V4Text.view(0,0,512,334);
        for(int i=0;i<8;i++)V4Text.say(font,JagString.of("Speaker "+i+" at the bank"),227,260,0xffffff,-1);
        eq(V4Text.spoken.size(),8,"eight speakers");
        for(int i=0;i<8;i++)for(int j=0;j<i;j++)
            check(!V4Text.spoken.get(i).intersects(V4Text.spoken.get(j)),"no speech overlap");
        V4Text.view(0,0,512,334);
        for(int i=0;i<8;i++)V4Text.say(font,JagString.of("Speaker "+i+" at the top"),227,0,0xffffff,-1);
        eq(V4Text.spoken.size(),8,"use free space below a top edge speaker");
        for(int i=0;i<8;i++)for(int j=0;j<i;j++)
            check(!V4Text.spoken.get(i).intersects(V4Text.spoken.get(j)),"no overlap at top edge");
        V4Text.view(0,0,142,104);
        Arrays.fill(pixels,0);
        for(int i=0;i<24;i++)V4Text.say(font,JagString.of("Crowded area, actor "+i),71,25,0xffffff,-1);
        check(V4Text.moreSpeech,"visible overflow notification");
        check(Arrays.stream(pixels).anyMatch(p->p==0xffdd88),"overflow notice glyphs visible");
        V4Text.view(0,0,512,334);check(!V4Text.moreSpeech,"notice expires with crowd");
        System.out.println("PASS F09 eight coincident speech positions at baseline and screen edge, explicit notice for overflow");
        // A CS2 arrival can replace a widget between drawing the last frame and
        // logging out. Even these rows must belong exclusively to the old session.
        push(2,"Late sender","A last line before the connection dropped.");
        receive();
        V4Text.reset();
        check(Arrays.stream(V4Text.rows).allMatch(r->r==null) && V4Text.previousExtent==0 && V4Text.spoken.isEmpty(),"reset clears cached state");
        for(int i=58;i<=157;i++){
            check(c[i].text.length()==0,"old text cleared "+i);
            check(c[i].ops==null && c[i].optionBase.length()==0,"old menu cleared "+i);
        }
        // Mirror the V3 login reset of the 100 native message slots. Reuse the
        // same widget objects to catch stale rows and controls from the last profile.
        Arrays.fill(Chat.messages,null);
        Chat.size=0;
        PlayerList.self.username=JagString.of("New Reader");
        HookRequest startup=new HookRequest();
        startup.source=c[51];startup.arguments=startup.source.anObjectArray3;
        ScriptRunner.run(500000,startup);
        push(2,"Second","Only the new speaker should remain.");receive();layout();
        eq((int)Arrays.stream(V4Text.rows).filter(r->r!=null).count(),1,"one message after login");
        check(Arrays.stream(V4Text.rows).anyMatch(r->r!=null && r.source.toString().contains("Only the new speaker")),"new history rendered");
        System.out.println("PASS F10 reset and simulated login clear old rows and speech rectangles, only new history remains");
        System.out.println("PASS "+checks+" offline chat assertions");
    }
    static void boundaries()throws Exception{
        // Only the pure string function from the staged patch is used. No server bootstrap.
        java.lang.reflect.Method shorten=Class.forName("lw4.server.ServerV4").getDeclaredMethod("concise",String.class);
        shorten.setAccessible(true);
        for(int n:new int[]{79,80,81}){
            for(String source:new String[]{"W".repeat(n),"Fishing here. "+"W".repeat(n-14)}){
                eq(source.length(),n,"boundary input");
                String sent=(String)shorten.invoke(null,source);
                if(n<=80)check(source.equals(sent),"already bounded line unchanged");
                else check(sent.length()<=80 && sent.endsWith("."),"complete bounded sentence");
                push(2,"Speaker",sent);
                receive();layout();
                check(Chat.messages[0].toString().equals(sent),"native history retained complete line");
                String[] caption=V4Text.caption(font,sent,380,2);
                check(caption.length<=2,"bounded lines");
                check(String.join("",caption).replace(" ","").equals(sent.replace(" ","")),"all sent letters retained");
                V4Text.view(0,0,390,334);
                V4Text.say(font,JagString.of(sent),0,0,0xffffff,-1);
                eq(V4Text.spoken.size(),1,"edge label displayed");
            }
        }
        System.out.println("PASS F07 staged pure speech formatter -> native history and caption at 79/80/81 characters");
    }
    public static void main(String[] args)throws Exception {
        try(V4SkillCache cache=new V4SkillCache(args[0],3);
            V4SkillCache scripts=new V4SkillCache(args[0],12);
            V4SkillCache vars=new V4SkillCache(args[0],22);
            V4SkillCache enums=new V4SkillCache(args[0],17);
            V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache sprites=new V4SkillCache(args[0],8)){
            client.js5Archive12=scripts.js;
            client.js5Archive13=fonts.js;
            client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,cache.js,null);
            InterfaceList.components[548]=cache.components(548);
            InterfaceList.components[752]=cache.components(752);
            InterfaceList.components[751]=cache.components(751);
            c=InterfaceList.components[137]=cache.components(137);
            setup(c);
            EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
            Sprites.nameIcons=SpriteLoader.loadSoftwareIndexedSprites(sprites.js.getGroupId(Sprites.NAME_ICONS),sprites.js);
            font=c[58].method491(Sprites.nameIcons);
            font.setNameIcons(Sprites.nameIcons,null);
            SoftwareRaster.setSize(pixels,600,512);
            Fonts.p12Full=font;
            PlayerList.self=new Player();
            PlayerList.self.username=JagString.of("Reader");
            HookRequest hook=new HookRequest();hook.source=c[57];hook.arguments=c[57].anObjectArray3;
            ScriptRunner.run(500000,hook);
            hook.source=c[51];hook.arguments=c[51].anObjectArray3;
            ScriptRunner.run(500000,hook);
            messages=new HookRequest();messages.source=InterfaceList.components[751][0];messages.arguments=messages.source.onMsg;
            eq((int)messages.arguments[0],81,"native onMsg script");
            test();
            if(args.length>2 && args[2].equals("formatter")){
                boundaries();
                System.out.println("PASS "+checks+" offline chat assertions including formatter");
            }
        }
    }
}
