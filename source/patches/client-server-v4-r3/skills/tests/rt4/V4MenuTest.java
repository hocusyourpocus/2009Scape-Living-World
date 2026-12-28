package rt4;

import java.awt.Canvas;
import java.awt.event.*;
import java.util.Arrays;
import static rt4.InterfaceList.*;
import static rt4.MiniMenu.*;

/** Real menu builders, mouse and dispatch. Outbound packets stay in an unconnected memory buffer. */
public final class V4MenuTest {
    static final Canvas canvas=new Canvas();
    static int assertions;
    static final int BANK=353, FIRST=301;
    static final int[] SEED={8,7,6,5};
    static final Packet buffer=Protocol.outboundBuffer;
    static void test(boolean value,String msg){assertions++;if(!value)throw new AssertionError(msg);}
    static void screen(int w,int h){
        GameShell.canvasWidth=w;GameShell.canvasHeight=h;
        SoftwareRaster.setSize(new int[w*h],w,h);
    }
    static Player resident(int id){
        Player p=new Player();
        p.username=JagString.of("Resident "+id);
        p.movementQueueX[0]=51;p.movementQueueZ[0]=50;
        return p;
    }
    static void populate(){
        size=0;
        buffer.offset=0;buffer.setKey(SEED);
        openInterfaces=new HashTable(4);
        Npc npc=NpcList.npcs[BANK]=new Npc();
        npc.type=new NpcType();npc.type.id=494;npc.type.name=JagString.of("Banker");
        npc.type.ops[1]=JagString.of("Bank");
        npc.movementQueueX[0]=51;npc.movementQueueZ[0]=50;
        addNpcEntries(npc.type,50,BANK,51);
        Player.options[2]=JagString.of("Follow");
        Player.options[3]=JagString.of("Trade with");
        for(int i=FIRST;i<FIRST+44;i++){
            Player p=PlayerList.players[i]=resident(i);
            addPlayerEntries(i,50,p,51);
        }
        sort();
        test(size>=89,"native resident list "+size);
    }
    static void click(int x,int y,int button){
        int X=(int)Math.ceil(x*V4.scale),Y=(int)Math.ceil(y*V4.scale);
        int mask=button==3?InputEvent.BUTTON3_DOWN_MASK|InputEvent.META_DOWN_MASK:InputEvent.BUTTON1_DOWN_MASK;
        long now=System.currentTimeMillis();
        Mouse.instance.mouseMoved(new MouseEvent(canvas,MouseEvent.MOUSE_MOVED,now,0,X,Y,0,false));
        Mouse.instance.mousePressed(new MouseEvent(canvas,MouseEvent.MOUSE_PRESSED,now,mask,X,Y,1,false,button));
        Mouse.loop();
        test(Mouse.clickX==x&&Mouse.clickY==y,"coordinate transform");
        test(Mouse.clickButton==(button==3?2:1),"native button "+Mouse.clickButton);
        ScriptRunner.anInt3751=x;ScriptRunner.anInt1892=y;
        Protocol.method843();
        Mouse.instance.mouseReleased(new MouseEvent(canvas,MouseEvent.MOUSE_RELEASED,now,0,X,Y,1,false,button));
        Mouse.loop();
    }
    static void open(int x,int y){
        click(x,y,3);
        test(Cs1ScriptRunner.aBoolean108&&V4Menu.items!=null,"native menu open");
        test(V4Menu.rows<size,"long list");
        test(anInt4271>=0&&anInt4271+anInt761<=GameShell.canvasWidth,"width");
        test(anInt5138>=0&&anInt5138+anInt436<=GameShell.canvasHeight,"height");
        test(buffer.offset==0,"opening does not send");
    }
    static int bank(){
        for(int i=0;i<size;i++)if(actions[i]==NPC_ACTION_2&&keys[i]==BANK)return i;
        throw new AssertionError("Bank missing");
    }
    static void select(int i){
        int remaining=size-1-V4Menu.top-i;
        if(remaining>=V4Menu.rows){
            JavaMouseWheel wheel=(JavaMouseWheel)client.mouseWheel;
            wheel.mouseWheelMoved(new MouseWheelEvent(canvas,MouseEvent.MOUSE_WHEEL,1,0,anInt4271+5,anInt5138+26,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,1,remaining));
            test(wheel.getRotation()==0,"menu owns mouse wheel");
            V4.queue.remove().run();
            remaining=size-1-V4Menu.top-i;
        }
        int x=anInt4271+12,y=anInt5138+26+15*remaining;
        Mouse.lastMouseX=x;Mouse.lastMouseY=y;
        Arrays.fill(SoftwareRaster.pixels,0);
        if(aBoolean298)V4Menu.drawB();else V4Menu.drawA();
        test(V4Menu.index(x,y)==i,"index");
        int yellow=0;boolean onlyHere=true;
        // Native NPC labels also have a yellow colour tag. Only sample the action verb.
        for(int j=0;j<SoftwareRaster.pixels.length;j++)if(SoftwareRaster.pixels[j]==0xffff00&&j%GameShell.canvasWidth<anInt4271+20){
            int row=j/GameShell.canvasWidth;
            onlyHere&=row>=y-8&&row<=y+8;yellow++;
        }
        test(yellow>0,"highlight missing");
        test(onlyHere,"highlight on another line");
        click(x,y,1);
        test(!Cs1ScriptRunner.aBoolean108,"selection closes menu");
    }
    static void checkPacket(int action,int id){
        int opcode=action==NPC_ACTION_2?3:action==PLAYER_FOLLOW_ACTION?71:action==PLAYER_ACTION_TRADE?180:-1;
        test(opcode!=-1,"unrecognized action "+action);
        // Movement type 2 encodes an interaction path, even when already adjacent.
        // Its sole point must be our own tile. Standalone walk uses a different opcode.
        test(buffer.offset==10,"one stationary path and action, actual "+buffer.offset+" actor "+id);
        Packet reference=new Packet(10);reference.setKey(SEED);
        reference.p1isaac(77);reference.p1(5);reference.p1add(0);reference.p2(50);reference.p2add(50);
        reference.p1isaac(opcode);reference.ip2add(id);
        test(Arrays.equals(Arrays.copyOf(buffer.data,10),reference.data),"native action mismatch "+action+" on "+id+" "+Arrays.toString(Arrays.copyOf(buffer.data,10)));
        Protocol.method843();
        test(buffer.offset==10,"no repeat without a second click");
    }
    static void borders(){
        for(boolean style:new boolean[]{false,true})for(double scale:new double[]{1,1.25,2}){
            aBoolean298=style;V4.scale=scale;
            for(int[] dims:new int[][]{{765,503},{1057,691}}){
                int w=dims[0],h=dims[1];screen(w,h);
                for(int x:new int[]{1,w-1})for(int y:new int[]{1,h-1}){
                    populate();open(x,y);
                    int i=size-1;
                    int action=actions[i],id=(int)keys[i];
                    select(i);checkPacket(action,id);
                    populate();open(x,y);select(bank());checkPacket(NPC_ACTION_2,BANK);
                    populate();open(x,y);
                    test(actions[0]==NPC_EXAMINE,"last native action");
                    select(0);
                    Packet examine=new Packet(3);examine.setKey(SEED);examine.p1isaac(72);examine.p2(494);
                    test(buffer.offset==3&&Arrays.equals(Arrays.copyOf(buffer.data,3),examine.data),"bottom option");
                    populate();open(x,y);screen(w+1,h+1);Protocol.method843();
                    test(!Cs1ScriptRunner.aBoolean108&&buffer.offset==0,"resize cancels stale list");screen(w,h);
                }
            }
        }
        System.out.println("PASS B09/B10 native banker and 44 residents, top Follow, Bank and bottom Examine highlights and exact outbound actions, four corners, two menu styles, two layouts, three scales, resize cancellation");
    }
    static void dialogue(int slot,int group){
        ComponentPointer p=new ComponentPointer();p.interfaceId=group;
        openInterfaces.put(p,(752<<16)|slot);
    }
    static void stale(){
        V4.scale=1;
        for(int kind=0;kind<=9;kind++){
            populate();
            if(kind==5)dialogue(12,241);
            if(kind==8)dialogue(8,137);
            open(100,100);
            int i=kind==6||kind==7?bank():size-1,id=(int)keys[i],action=actions[i];
            if(kind!=6&&kind!=7)PlayerList.players[id].movementQueueX[0]++;
            switch(kind){
                case 0:PlayerList.players[id]=null;break;
                case 1:PlayerList.players[id]=resident(id);break;
                case 2:PlayerList.players[id].username=JagString.of("Someone");break;
                case 3:dialogue(12,241);break;
                case 4:dialogue(8,64);break;
                case 5:break;
                case 6:NpcList.npcs[id].type=new NpcType();break;
                case 7:NpcList.npcs[id]=null;break;
                case 8:case 9:PlayerList.players[id].movementQueueX[0]--;break;
            }
            select(i);
            if(kind>=8)checkPacket(action,id);
            else test(buffer.offset==0,"invalid actor interaction leaked in case "+kind);
        }
        System.out.println("PASS B11 despawn, same-name replacement, rename, dialogue before and after open, chat replacement and same-slot NPC type change rejected. Normal chat permits action.");
    }
    public static void main(String[] args)throws Exception{
        try(V4SkillCache cache=new V4SkillCache(args[0],3);V4SkillCache sprites=new V4SkillCache(args[0],8);V4SkillCache fonts=new V4SkillCache(args[0],13)){
            client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
            InterfaceList.init(fonts.js,sprites.js,cache.js,null);
            Fonts.b12Full=cache.components(137)[58].method491(null);
            client.gameState=30;V4.active=true;
            client.mouseWheel=new JavaMouseWheel();
            Mouse.instance=new Mouse();GameShell.focusIn=true;
            PlayerList.self=resident(0);PlayerList.self.movementQueueX[0]=50;
            PathFinder.collisionMaps[0]=new CollisionMap(104,104);
            for(int[] row:PathFinder.collisionMaps[0].flags)Arrays.fill(row,0);
            borders();stale();
            System.out.println("PASS "+assertions+" menu checks");
        }
    }
}
