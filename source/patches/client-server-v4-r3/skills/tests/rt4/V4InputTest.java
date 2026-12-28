package rt4;
import java.awt.Canvas;
import java.awt.Rectangle;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.event.*;
import java.util.Arrays;

import static rt4.V4.*;
import static rt4.Camera.*;

/** Send AWT events through the actual stock plugin listeners and patched RT4 handlers.
 * No game loop, applet, window, connection or world is started. */
public final class V4InputTest {
    static final Canvas canvas=new Canvas();
    static final Graphics2D graphics=new BufferedImage(765,503,BufferedImage.TYPE_INT_RGB).createGraphics();
    static final JavaMouseWheel wheel=new JavaMouseWheel();
    static final Mouse mouse=new Mouse();
    static MouseAdapter drag;
    static MouseWheelListener zoom;
    static int checks;
    static void check(boolean value,String message){
        checks++;
        if(!value)throw new AssertionError(message);
    }
    static void drain(){
        Runnable next;
        while((next=queue.poll())!=null)next.run();
    }
    static int physical(int x){return (int)Math.ceil(x*V4.scale);}
    static void press(int x,int y){
        mouse.mousePressed(new MouseEvent(canvas,MouseEvent.MOUSE_PRESSED,0,InputEvent.BUTTON1_DOWN_MASK,
                physical(x),physical(y),1,false,MouseEvent.BUTTON1));
        drain();
    }
    static void settingRow(int row){
        panel=true;
        press(V4Layer.left+280,V4Layer.top+49+row*29);
        panel=false;
    }
    static void rotateBy(int x,int y){
        MouseEvent press=new MouseEvent(canvas,MouseEvent.MOUSE_PRESSED,0,InputEvent.BUTTON2_DOWN_MASK,300,200,1,false,MouseEvent.BUTTON2);
        MouseEvent move=new MouseEvent(canvas,MouseEvent.MOUSE_DRAGGED,1,InputEvent.BUTTON2_DOWN_MASK,300+x,200+y,0,false,MouseEvent.NOBUTTON);
        mouse.mousePressed(press);drag.mousePressed(press);
        mouse.mouseDragged(move);drag.mouseDragged(move);Mouse.loop();
        check(Mouse.clickButton==0,"middle click leaked");
        advance();
    }
    static int turn(int x,int y,int steps){
        MouseWheelEvent e=new MouseWheelEvent(canvas,MouseEvent.MOUSE_WHEEL,2,InputEvent.SHIFT_DOWN_MASK,
                physical(x),physical(y),0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,1,steps);
        Keyboard.pressedKeys[81]=true;
        wheel.mouseWheelMoved(e);zoom.mouseWheelMoved(e);drain();
        Keyboard.pressedKeys[81]=false;
        return wheel.getRotation();
    }
    static void pose(double yaw,double pitch,int z){
        check(Math.abs(yawTarget-yaw)<.01&&Math.abs(pitchTarget-pitch)<.01&&ZOOM==z,
              "camera "+yawTarget+"/"+pitchTarget+"/"+ZOOM+" expected "+yaw+"/"+pitch+"/"+z);
    }
    static void defaults(){
        settingRow(7);advance();
        check(speed==100&&step==50&&!invX&&!invY&&!smooth&&want==100,"camera and input defaults");
        pose(0,128,600);
    }
    static void controls(){
        defaults();
        yawTarget=400;pitchTarget=220;
        rotateBy(8,4);pose(384,228,600);
        settingRow(1);rotateBy(8,4);pose(364,238,600);
        settingRow(2);turn(300,250,1);pose(364,238,660);
        settingRow(3);rotateBy(8,4);pose(384,248,660);
        settingRow(4);rotateBy(8,4);pose(404,238,660);
        V4.scale=2;rotateBy(16,8);pose(424,228,660);V4.scale=1;
        GameShell.focusIn=false;rotateBy(8,4);turn(300,250,1);pose(424,228,660);GameShell.focusIn=true;
        V4.zoom(1);GameShell.focusIn=false;drain();pose(424,228,660);GameShell.focusIn=true;
        V4.zoom(1);panel=true;drain();pose(424,228,660);panel=false;
        cameraType=2;rotateBy(8,4);turn(300,250,-1);pose(424,228,660);cameraType=1;
        settingRow(5);rotateBy(8,4);pose(431.6,224.2,660);
        blur();advance();pose(431.6,224.2,660);
        rotateBy(8,4);
        defaults();
        System.out.println("PASS B07 native AWT middle-button drag and Shift+wheel through BasicInputQOL, independent speed, zoom step, axis inversion, scaling, focus, cutscene, smoothing and default reset");
    }
    static void skills(){V4Skills.render(graphics,765,503);}
    static void profileCheck(V4SkillCache widgets,boolean returning){
        V4.profile("input-check");
        V4TabsTest.inputProfile(widgets,returning);
        camera(false);
        if(returning){
            check(want==125&&speed==125&&step==60&&invX&&!invY&&smooth,"device choices on restart");
            pose(774,211,720);
            check(!expanded&&pref("side.tab","").equals("1"),"character choices restored");
            skills();check(V4Skills.compact&&V4Skills.pinned==0,"tracker restored");
            check(!GlRenderer.enabled&&!DisplayMode.resizableSD,"display mode changed");
            checks+=V4TabsTest.verifyDisplayModes();
            System.out.println("PASS B04 fresh JVM restored scale, camera, rotation settings, collapsed pouch, Skills tab and pinned tracker in fixed SD. Native Skills tab restored across all four display flags without opening a graphics context.");
        }else{
            settingRow(0);settingRow(0);settingRow(1);settingRow(2);settingRow(3);settingRow(5);
            yawTarget=774;pitchTarget=211;ZOOM=720;
            coin=new Rectangle(660,160,60,22);press(667,164);
            check(!expanded,"pouch clicked");
            V4Skills.toggle();skills();press(204,302);skills();
            check(V4Skills.compact&&V4Skills.pinned==0,"tracker pinned");
            check(pref("side.tab","").equals("1"),"saved Skills tab");
            V4.reset();
            System.out.println("PASS B04 stored controls and character preferences in isolated V4 profile");
        }
    }
    static void nativeScroll(Component row,int amount){
        check(row.onScroll!=null,"native onScroll for "+row.id);
        MouseWheel.wheelRotation=amount;
        InterfaceList.lowPriorityRequests.clear();
        InterfaceList.method946(new Component[]{row},row.overlayer,0,0,765,503,95-row.x,105-row.y);
        MouseWheel.wheelRotation=0;
        int calls=0;
        HookRequest event;
        while((event=(HookRequest)InterfaceList.lowPriorityRequests.removeHead())!=null){
            if(event.source==row&&event.arguments==row.onScroll){
                check(event.mouseY==amount,"wheel delta forwarded once");
                calls++;ScriptRunner.run(500000,event);
            }
        }
        check(calls==1,"native onScroll request count "+calls+" for "+row.id);
    }
    static void hover(Component row){
        Mouse.lastMouseX=120;Mouse.lastMouseY=130;
        scrollFrame=false;widget(row,95,105);underWidget=scrollFrame;
        check(underWidget,"hover "+row.id+" "+row.width+"x"+row.height);
    }
    static void surfaces(){
        Component[][] ui=InterfaceList.components;
        int init=ZOOM;
        V4BankTest.bank=ui[762];Component bank=V4BankTest.rows=ui[762][73];
        V4BankTest.patched=true;
        for(int i=0;i<151;i++)Inv.updateContainer(554+i%3,i,100,95);
        client.loop=100;V4BankTest.run(bank,bank.anObjectArray3);
        V4BankTest.run(ui[762][20],ui[762][20].onOptionClick);
        V4BankTest.search("rune");V4BankTest.scroll(110);
        int prev=bank.scrollY;
        hover(bank);int amount=turn(120,130,1);check(amount==1&&ZOOM==init,"bank wheel");
        nativeScroll(bank,amount);check(bank.scrollY>prev,"bank results scrolled");prev=bank.scrollY;
        Component[] c=ui[137];Component chat=c[56];
        V4BankTest.run(c[57],c[57].anObjectArray3);V4BankTest.run(c[51],c[51].anObjectArray3);
        for(int i=0;i<34;i++)Chat.add(-1,2,JagString.of("Message "+i),null,JagString.of("Reader"));
        V4BankTest.run(ui[751][0],ui[751][0].onMsg);V4Text.begin();V4Text.layout(c);
        int original=chat.scrollY;
        hover(chat);amount=turn(120,130,-1);check(amount==-1&&ZOOM==init,"chat wheel");
        nativeScroll(chat,amount);check(chat.scrollY<original,"chat scrolled");check(bank.scrollY==prev,"inactive bank");original=chat.scrollY;
        Component guide=ui[499][7];
        ComponentPointer pointer=new ComponentPointer();pointer.interfaceId=499;
        InterfaceList.openInterfaces.put(pointer,(548L<<16)+11);
        VarpDomain.activeVarps[965]=15;
        V4BankTest.run(guide,guide.onVarpTransmit);guide.scrollY=0;skills();hover(guide);
        int before=guide.scrollY;
        amount=turn(120,130,1);skills();
        check(amount==0&&guide.scrollY>before&&ZOOM==init,"guide owns wheel "+amount+" row "+guide.scrollY+" before "+before+" zoom "+ZOOM);
        check(chat.scrollY==original&&bank.scrollY==prev,"other panels unchanged");
        InterfaceList.openInterfaces=new HashTable(8);skills();underWidget=false;
        V4Map.mode=V4Map.NATIVE;V4Map.left=0;V4Map.top=0;V4Map.width=512;V4Map.height=334;
        mapVisible=true;WorldMap.setTargetZoom(100);V4Map.frame=System.nanoTime();
        amount=turn(120,130,-1);
        check(amount==0&&WorldMap.getTargetZoom()>100&&ZOOM==init,"map owns wheel");
        mapVisible=false;V4Map.reset();
        turn(260,190,1);check(ZOOM==init+step,"game wheel after closing panels");
        check(chat.scrollY==original&&bank.scrollY==prev,"camera did not scroll panels");
        System.out.println("PASS B08 native bank search, chat, guide, map and game wheel ownership with stock zoom plugin");
    }
    public static void main(String[] args)throws Exception{
        try(V4SkillCache widgets=new V4SkillCache(args[0],3);V4SkillCache sprites=new V4SkillCache(args[0],8);
            V4SkillCache scripts=new V4SkillCache(args[0],12);V4SkillCache fonts=new V4SkillCache(args[0],13);
            V4SkillCache enums=new V4SkillCache(args[0],17);V4SkillCache vars=new V4SkillCache(args[0],22);
            V4SkillCache config=new V4SkillCache(args[0],2);V4SkillCache items=new V4SkillCache(args[0],19)){
            client.js5Archive12=scripts.js;client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,widgets.js,null);
            EnumTypeList.init(enums.js);VarbitTypeList.init(vars.js);
            InvTypeList.init(config.js);ObjTypeList.archive=items.js;ObjTypeList.setAllowMembers(true);
            InterfaceList.topLevelInterface=548;
            for(int group:new int[]{137,499,548,751,752,762})V4BankTest.setup(InterfaceList.components[group]=widgets.components(group));
            Fonts.p12Full=InterfaceList.components[137][58].method491(null);
            PlayerList.self=new Player();PlayerList.self.username=JagString.of("Observer");
            VarpDomain.activeVarps[281]=1000;
            client.gameState=30;client.mouseWheel=wheel;Mouse.instance=mouse;
            GameShell.focusIn=true;GameShell.canvasWidth=765;GameShell.canvasHeight=503;cameraType=1;
            drag=(MouseAdapter)Class.forName("BasicInputQOL.plugin$MouseCallbacks").getField("INSTANCE").get(null);
            zoom=(MouseWheelListener)Class.forName("BasicInputQOL.plugin$MouseWheelCallbacks").getField("INSTANCE").get(null);
            boolean returning=Arrays.asList(args).contains("restart");
            if(!returning){active=true;controls();surfaces();}
            profileCheck(widgets,returning);
            System.out.println("PASS "+checks+" input checks");
        }finally{graphics.dispose();}
    }
}
