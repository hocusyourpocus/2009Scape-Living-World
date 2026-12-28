package rt4;
import java.util.Arrays;
import java.awt.Rectangle;

/** Cache-only chat UI tests. In-memory messages, supplied V3 CS2, font and menu implementation. */
public final class ChatScreen {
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
        int q=0;
        for(String line:entries){
            String[] parts=line.split("\t");
            int type=Integer.parseInt(parts[0]);
            push(type,parts[1],parts[2]);
            if(++q==2)receive();
        }
        receive(); receive();
        SoftwareRaster.fillRect(0,0,512,194,0x24322d);
        SoftwareRaster.fillRect(0,194,512,318,0xc9bb9f);
        int top=16,sy=202,count=0,speakers=0;
        V4Text.begin();V4Text.layout(c);V4Text.view(0,0,512,194);
        for(int i=58;i<=157;i++){
            Component t=c[i];
            if(t.hidden || t.text==null || t.text.toString().isBlank())continue;
            String[] parts=entries.get(count++).split("\t");
            int type=Integer.parseInt(parts[0]);
            String text=parts[2];
            check(t.text.toString().contains(text),"missing in native widget "+i+" expected "+text+" got "+t.text);
            check(t.text.toString().contains(parts[1]),"wrong sender");
            int w=font.getStringWidth(t.text);
            int h=t.height;
            int sw=bold.getStringWidth(JagString.of(text));
            System.out.println("WIDGET "+i+" px="+w+"/"+t.width+" h="+h+" bold="+sw+" body="+font.getStringWidth(JagString.of(text))+" "+t.text);
            check(sy+h<=512,"chat outside raster");
            SoftwareRaster.setClip(10,sy,10+t.width,sy+h);
            int n=V4Text.draw(font,t.text,10,sy,t.width,h,0,-1,0,0,14,t);
            eq(14*n,h,"V4 line height");for(int z=0;z<n;z++)check(ink(10,sy+14*z,10+t.width,sy+14*z+14,0xc9bb9f)>0,"missing continuation");
            check(ink(10,sy,10+t.width,sy+h,0xc9bb9f)>0,"empty row "+i);
            SoftwareRaster.setClip(0,0,512,512);
            sy+=h;
            if(type==2){
                int y=top+32;
                check(y<=190,"too many overheads");
                V4Text.say(bold,JagString.of(text),256,y,0xffff00,0);
                eq(V4Text.spoken.size(),speakers+1,"public caption count");
                check(ink(0,top,512,y+4,0x24322d)>0,"empty caption "+i);
                top+=44;
                speakers++;
            }
        }
        eq(count,entries.size(),"one widget per arrival");
        System.out.println("PASS "+count+" native chat widgets and "+speakers+" public speech captions");
        StringBuilder str=new StringBuilder("");
        for(int x=32;x<=126;x++){String ch=String.valueOf((char)x); str.append((x==32?"":",")+font.getStringWidth(JagString.of(ch)));}
        System.out.println("Font widths "+str);
        str.setLength(0);for(int x=32;x<=126;x++){String ch=String.valueOf((char)x); str.append((x==32?"":",")+bold.getStringWidth(JagString.of(ch)));}
        System.out.println("Bold widths "+str);
        java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(512,sy+8,java.awt.image.BufferedImage.TYPE_INT_RGB);
        img.setRGB(0,0,512,sy+8,pixels,0,600);
        javax.imageio.ImageIO.write(img,"png",new java.io.File(args[2]));
    }
}