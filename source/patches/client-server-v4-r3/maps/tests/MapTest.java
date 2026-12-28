package rt4;

import java.io.IOException;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.nio.ByteBuffer;
import java.nio.file.*;
import static rt4.V4Map.*;

public final class MapTest {
    static int checks;
    static int[] frameBuffer = new int[900 * 620];
    static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label + ": mode " + mode + " plane " + plane + " at " + px + "," + pz);
        System.out.println("PASS " + label);
        checks++;
    }
    static void drawMap() { draw(30, 20, 510, 765); }
    static void capture(String name) throws IOException {
        if (!Boolean.getBoolean("map.capture")) return;
        var image=new java.awt.image.BufferedImage(width,height,java.awt.image.BufferedImage.TYPE_INT_RGB);
        image.setRGB(0,0,width,height,frameBuffer,left+900*top,900);
        javax.imageio.ImageIO.write(image,"png",new java.io.File(name+".png"));
    }
    static int colour(int x, int y) { return frameBuffer[x + 900 * y]; }
    static void position(int x, int z, int p) {
        Player.plane = p; Camera.originX = x - 50; Camera.originZ = z - 50;
        PlayerList.self.xFine = PlayerList.self.zFine = (50 << 7) + 64;
    }
    static void region(int p, int x, int z, int color) {
        Tile t = new Tile(p, x, z);
        t.plainTile = new PlainTile(0,0,0,0,-1,color,false);
        SceneGraph.tiles[p][x][z] = t;
    }
    static void clearTerrain() { SceneGraph.tiles = new Tile[4][104][104]; }
    static void placement(int id,int p,int x,int z,String option) {
        region(p,x,z,0x6f6053);
        LocType d=new LocType();
        d.ops=new JagString[]{JagString.of(option)};
        LocTypeList.types.put(d,id);
        Scenery obj=new Scenery();
        obj.xMin=x; obj.zMin=z; obj.xMax=x; obj.zMax=z;
        obj.key=((long)id<<32)|(2L<<29)|x|(z<<7);
        Tile t=SceneGraph.tiles[p][x][z];t.scenery[0]=obj;t.sceneryLen=1;
    }
    static Connection at(int x,int z,int p,int id) {
        return links.get(((long)point(x,z,p)<<32)|id);
    }
    static void expandedChecks() throws Exception {
        check("E08 map contact index populated",links.size()>4000);
        check("E08 explicit ladder source count",links.values().stream().filter(v->v.evidence==2).count()==50);
        check("E08 opposite actions kept provisional",links.values().stream().filter(v->v.evidence==1).count()==1378);
        check("E02 provisional Taverley landing",at(2884,3397,0,20987).evidence==1
            && at(2884,3397,0,20987).destination==point(2884,9797,0));
        check("E04 Draynor northwest ladder landing",at(3084,9672,0,32015).destination==point(3084,3271,0));
        check("E04 Draynor southeast ladder landing",at(3118,9643,0,26518).destination==point(3118,3243,0));
        check("E03 Waterbirth sublevel crossing",at(1799,4387,2,10204).destination==point(1799,4388,1));
        check("E03 Jatizso nonadjacent floor explicit",at(2373,3800,0,21395).destination==point(2374,3800,2)
            && at(2373,3800,2,21396).destination==point(2374,3800,0));
        check("E03 Falador staircase two-way evidence",at(2960,3338,1,11729).destination==point(2959,3339,2)
            && at(2960,3339,2,11731).destination==point(2960,3340,1));
        position(2960,3338,1);clearTerrain();
        placement(11729,1,50,50,"Climb-up");drawMap();
        check("E03 visible RT4 staircase matched to server",current()!=null&&current().marks.size()==1
            && current().marks.get(0).link==at(2960,3338,1,11729));
        check("E03 unvisited landing withheld",!current().marks.get(0).caption().contains("floor"));
        position(2959,3339,2);clearTerrain();region(2,50,50,0x553311);drawMap();
        position(2960,3338,1);clearTerrain();placement(11729,1,50,50,"Climb-up");drawMap();
        check("E03 visited landing available on return",current().marks.get(0).caption().contains("floor 2"));
        position(2960,3338,1);clearTerrain();placement(11731,1,50,50,"Climb-down");drawMap();
        check("E03 mismatched object cannot inherit route",current().marks.get(0).link==null);
        position(3060,9680,0);clearTerrain();
        region(0,2,50,0x123456);region(0,50,50,0x741234);drawMap();
        check("E05 initial scene appears",current().covers(3012,9680));
        position(3068,9680,0);clearTerrain();region(0,50,50,0x654321);drawMap();
        check("E05 neighbouring scene retains previous western edge",current().w==112&&current().covers(3012,9680));
        check("E05 fresh overlap replaces old visible terrain",!current().covers(3060,9680)&&current().covers(3068,9680));
        check("E05 unknown gaps left clear",!current().covers(3030,9680)&&!current().covers(3030,9690));
        position(3328,9920,0);clearTerrain();region(0,50,50,0x223344);drawMap();
        check("E04 distant area has separate bounds",current().w==104&&!current().covers(3012,9680));
        SceneGraph.dynamicMapRegion=true;drawMap();
        check("E06 entering an instance purges session charts",Arrays.stream(explored).allMatch(java.util.Objects::isNull)
            &&visited.isEmpty());
        SceneGraph.dynamicMapRegion=false;drawMap();
        check("E06 static charts resume cleanly",current()!=null&&current().w==104&&visited.size()==1);
        MiniMap.state=2;drawMap();check("E06 restricted scene purges map history",visited.isEmpty()&&explored[0]==null);
        MiniMap.state=0;drawMap();reset();
        check("E06 logout erases location history",visited.isEmpty()&&explored[0]==null);
    }
    static void checkClose(int w,int h) {
        Component[] group=InterfaceList.components[755];
        for (int id:new int[]{0,2,3,4}) {
            Component c=group[id];
            int ch=id==0?h:group[c.overlayer&65535].height;
            int cw=id==0?w:group[c.overlayer&65535].width;
            InterfaceList.method2801(ch,cw,c,false);
            InterfaceList.method2291(c,ch,cw);
        }
        Component panel=group[2], close=group[3], widget=group[4];
        draw(panel.x+widget.x,panel.y+widget.y,widget.height,widget.width);
        check("E02 native close hit box at "+w+" x "+h,!click(close.x+8,close.y+8,1));
        check("E02 verified component 755 hit box "+w,widget.clientCode==1400 && close.width==16 && close.height==16);
        check("E02 toolbar interactive "+w,click(buttonX(2)+2,top+10,1));
    }
    static boolean reject(byte[] data) {
        try { parse(data); return false; } catch (IOException e) { return true; }
    }
    static void prepareNative() {
        WorldMap.currentMap = MapCoverage.containing(2884,3397);
        WorldMapSafety.reset();
        WorldMap.loadPercentage = 100;
        WorldMap.width = WorldMap.length = 512;
        WorldMap.originX = 2628; WorldMap.originZ = 3141;
        WorldMap.anInt435 = 256; WorldMap.anInt919 = 255;
        WorldMap.zoom = WorldMap.targetZoom = 8f;
        WorldMap.labels = new MapElementList(0);
        WorldMap.underlayColors = new int[8][8][];
        WorldMap.scenery = new int[8][8][];
        WorldMap.anIntArrayArrayArray17 = new int[8][8][4096];
        for(int[][] row:WorldMap.anIntArrayArrayArray17)for (int[] region:row)Arrays.fill(region,0x639352);
        WorldMap.overlayColors = new int[1024];
        WorldMap.aByteArrayArrayArray3 = new byte[8][8][];
        WorldMap.aByteArrayArrayArray7 = new byte[8][8][];
        WorldMap.aByteArrayArrayArray8 = new byte[8][8][];
        WorldMap.aByteArrayArrayArray10 = new byte[8][8][];
        WorldMap.aByteArrayArrayArray12 = new byte[8][8][];
    }
    public static void run() throws Throwable {
        check("A03 native map entry above Taverley", MapCoverage.containing(2884,3397) != null);
        check("A03 native coverage absent underground", MapCoverage.containing(2884,9797) == null && MapCoverage.containing(2884,9798) == null);
        byte[] input = V4Map.class.getResourceAsStream("/rt4/v4-atlas.bin").readAllBytes();
        Layer[] parsed = parse(input);
        check("E02 descending ladder marker", parsed[1].marks.stream().anyMatch(m -> m.x==2884 && m.z==3397 && m.type==2));
        check("E02 ascending ladder marker", parsed[0].marks.stream().anyMatch(m -> m.x==2884 && m.z==9797 && m.type==1));
        check("E02 landing and north gate are in same chart",parsed[0].covers(2884,9798) && parsed[0].covers(2887,9829));
        check("E04 empty adjacent cavern excluded", !parsed[0].covers(2969,9809) && !parsed[0].covers(2962,9685));
        check("E07 truncated map rejected",reject(Arrays.copyOf(input,2000)));
        input[18] ^= 1;
        check("E07 checksum mismatch rejected",reject(input));
        input[18] = (byte)255;
        CRC32 crc = new CRC32(); crc.update(input,0,input.length-4);
        ByteBuffer.wrap(input).putInt(input.length-4,(int)crc.getValue());
        check("E07 invalid tile style rejected",reject(input));

        PlayerList.self = new Player();
        GlRenderer.enabled = false;
        MiniMap.state = 0;
        SoftwareRaster.setSize(frameBuffer,900,620);
        SceneGraph.dynamicMapRegion = false;
        clearTerrain();
        position(2884,3397,0);
        prepareNative();
        reset();
        drawMap();
        check("E01 native path selected", mode==NATIVE);
        check("E01 native software renderer accepted preloaded fixture", WorldMapSafety.failures()==0);
        check("E01 native controls retain click",!click(midX(),midY(),1));
        Component legend = new Component(); legend.id = (755<<16) | 27;
        Component close = new Component(); close.id = (755<<16) | 3;
        check("E01 preserve native legend",!hidden(legend));
        check("E01 native wheel target",wheel(midX(),midY(),-1)&&WorldMap.getTargetZoom()==200);
        drawMap();
        check("E01 native zoom preference written",V4.pref("map.zoom","").equals("200"));
        check("E01 native projected marker centred",colour(nativeX(2884),nativeY(3397))==0xffffff);
        check("E01 region boundary coverage",MapCoverage.containing(3199,3200)==MapCoverage.containing(3200,3200));
        position(2884,9798,0);
        drawMap();
        check("E02 automatic underground chart", mode==TAVERLEY && !browsingSurface && current().covers(px,pz));
        check("E02 hide stale legend without hiding Close",hidden(legend) && !hidden(close));
        Component other = new Component(); other.id = (548<<16) | 27;
        check("E02 unrelated component visibility preserved",!hidden(other));
        checkClose(765,503);checkClose(880,600);drawMap();
        check("E02 current tile at centre",colour(midX(),midY())==0xffffff && sx(px)==midX() && sy(pz)==midY());
        check("E02 custom chart draws on software raster",Arrays.stream(frameBuffer).filter(v->v==COLOURS[2]).count()>1000);
        check("E02 native text drawn",Arrays.stream(frameBuffer,20*900,54*900).filter(v->v==IVORY).count()>10);
        capture("taverley");
        drawMap();
        check("E02 zoom wheel consumed",wheel(midX(),midY(),-1)&&scale==4);
        check("E02 upper bound",!click(left+width,midY(),1)&&!wheel(midX(),top+height,1));
        check("E02 pan consumes click",click(midX()+16,midY()-20,1)&&cx==2888&&cz==9803&&!follow);
        check("E02 pan leaves player unchanged",PlayerList.self.xFine==(50<<7)+64 && PlayerList.self.zFine==(50<<7)+64);
        check("E02 right-click centres",click(midX(),midY(),2)&&follow&&cx==px&&cz==pz);
        check("E02 inspect surface",click(buttonX(3)+2,top+10,1)&&browsingSurface);
        drawMap();
        check("E02 surface preview hides underground player",colour(midX(),midY())!=0xffffff&&cz==3397);
        capture("surface");
        drawMap();
        check("E02 return to player",click(buttonX(2)+2,top+10,1)&&!browsingSurface);
        int oldX=px;
        PlayerList.self.xFine += 128;
        drawMap();
        check("E02 movement follows",px==oldX+1&&cx==px);
        Camera.originX+=8;PlayerList.self.xFine-=8*128;
        drawMap();
        check("E02 region rebase preserves coordinates",px==oldX+1&&cx==px&&cz==9798);
        reset();
        check("E02 logout clears input target",!click(midX(),midY(),1)&&current()==null);
        drawMap();
        check("E02 reopen below ground restores profile zoom",mode==TAVERLEY&&scale==4);
        position(2884,3397,0); drawMap();
        check("E02 returning above ground clears chart",mode==NATIVE&&current()==null);
        position(3000,9900,0);
        clearTerrain();
        region(0,50,50,0x221133); region(1,51,50,0x551122);
        drawMap();
        check("E03 current local floor",mode==LOCAL&&current()!=null&&current().covers(px,pz)&&!current().covers(px+1,pz));
        click(buttonX(4)+3,top+8,1); drawMap();
        check("E03 inspect next floor without projecting player",floor==1&&current().covers(px+1,pz)&&colour(midX(),midY())!=0xffffff);
        click(buttonX(2)+2,top+8,1); drawMap();
        check("E03 centre switches to current floor",floor==0&&colour(midX(),midY())==0xffffff);
        Player.plane=1;PlayerList.self.xFine+=128;drawMap();
        check("E03 server plane change",plane==1&&floor==1&&current().covers(px,pz));
        check("E03 object options classified",kind(new JagString[]{JagString.of("Climb-up")})==1 &&
            kind(new JagString[]{JagString.of("Climb-down")})==2 && kind(new JagString[]{JagString.of("Search")})==0);
        position(4000,10888,0);clearTerrain();drawMap();
        check("E05 no local map stays blank",mode==LOCAL&&current()==null&&colour(midX(),midY())==DARK);
        region(0,50,50,0x655347);drawMap();
        check("E07 late data recovers",current()!=null&&current().covers(px,pz)&&!current().covers(px+1,pz));
        position(2884,9798,0);SceneGraph.dynamicMapRegion=true;
        clearTerrain(); region(0,50,50,0x334455);drawMap();
        check("E06 instance never uses static atlas",mode==LOCAL&&instance&&current().covers(px,pz));
        SceneGraph.tiles[0][50][50]=null;region(0,52,50,0x515151);drawMap();
        check("E06 recycled scene replaces old room",current()!=null&&!current().covers(px,pz)&&current().covers(px+2,pz));
        SceneGraph.renderFlags[0][52][50] = 0x18;drawMap();
        check("E06 hidden room omitted",current()==null);
        SceneGraph.renderFlags[0][52][50] = 0;
        MiniMap.state=2;drawMap();check("E06 blocked minimap",mode==UNAVAILABLE && current()==null);
        MiniMap.state=5;drawMap();check("E06 hidden minimap",mode==UNAVAILABLE && current()==null);
        MiniMap.state=0;SceneGraph.dynamicMapRegion=false;drawMap();
        check("E06 instance exit restores correct static view",mode==TAVERLEY&&!instance);
        atlas=null;tried=true;drawMap();
        check("E07 absent chart falls back to local terrain",mode==LOCAL&&current()!=null);
        tried=false;drawMap();check("E07 valid chart recovered",mode==TAVERLEY);
        expandedChecks();
        draw(10,10,0,9);check("E07 invalid map geometry clears capture",mode==NONE && frame==0L);
        reset();
        System.out.println("Targeted offline map assertions passed: "+checks);
    }
}
