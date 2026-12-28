package rt4;
import java.util.Arrays;
import java.awt.Rectangle;

/** Cache-only chat UI tests. In-memory messages, supplied V3 CS2, font and menu implementation. */
public final class NativeBudget {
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

            int b=sprites.js.getGroupId(JagString.of("b12_full")); 
            SpriteLoader.decode(sprites.js.fetchFile(b,0));
            bold=SoftwareFont.method4635(fonts.js.fetchFile(b,0));
            bold.setNameIcons(Sprites.nameIcons,null);Fonts.b12Full=bold;
            test(args);
        }
    }

    static Font bold;
    static int ink(int x0,int y0,int x1,int y1,int background) {
        int ink=0;
        for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++)if(pixels[y*600+x]!=background)ink++;
        return ink;
    }

    static void test(String[] args)throws Exception {
        java.util.List<String> entries=java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]));
        int n=0,maxchat=0,maxspeech=0;
        for(int b=0;b<entries.size();b+=64){
            int end=Math.min(b+64,entries.size());
            for(int j=b;j<end;j++){
                String[] parts=entries.get(j).split("\t");
                push(2,parts[0],parts[1]);
            }
            receive();receive();
            V4Text.begin();V4Text.layout(c);
            int last=0;
            for(int i=58;i<=157;i++)if(!c[i].hidden && c[i].text!=null && !c[i].text.toString().isBlank())last=i;
            check(last>=58+end-b-1,"missing lines "+last);
            for(int j=b;j<end;j++){
                Component t=c[last-(end-1-j)];
                String[] entry=entries.get(j).split("\t");
                String speaker=entry[0],message=entry[1],actual=t.text.toString();
                check(actual.contains(speaker)&&actual.endsWith(message),"arrival "+j+" wanted "+entries.get(j)+" got "+actual);
                int w=font.getStringWidth(t.text),sw=bold.getStringWidth(JagString.of(message));
                check(w<=t.width && sw<512,"overflow at row "+j);
                maxchat=Math.max(maxchat,w);maxspeech=Math.max(maxspeech,sw);
                java.util.Arrays.fill(pixels,0);
                SoftwareRaster.setClip(0,0,512,128);
                V4Text.draw(font,t.text,0,98,t.width,t.height,0xffffff,-1,0,0,14,t);
                V4Text.view(0,0,512,90);
                V4Text.say(bold,JagString.of(message),256,60,0xffff00,0);
                eq(V4Text.spoken.size(),1,"one caption");
                check(ink(0,0,512,90,0)>0,"missing speech "+j);
                check(ink(0,98,484,128,0)>0,"missing chat "+j);
                n++;
            }
        }
        eq(n,2048,"total");
        System.out.println("PASS "+n+" ordered public arrivals, actual UI refresh and paint, max row "+maxchat+" of 484, max bold "+maxspeech+" of 512");
    }
}