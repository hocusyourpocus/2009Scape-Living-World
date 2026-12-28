package rt4;

import core.cache.Cache;
import java.io.*;
import java.nio.file.*;
import java.util.Arrays;
import java.util.zip.CRC32;
import static rt4.V4Map.*;

/** Candidate classes are taken from the installed client JAR, never recompiled or patched.
 * All providers are read-only views of the installed cache. No game shell or connection. */
public final class CandidateScenes {
    static final class Offline extends Js5ResourceProvider {
        final int id;
        final Js5Index index;
        Offline(int id) {
            this.id=id;
            byte[] raw=Cache.getReferenceFile().getContainerData(id);
            if(raw==null) throw new IllegalStateException("Missing index "+id);
            index=new Js5Index(raw,Buffer.crc32(raw,raw.length));
        }
        public Js5Index fetchIndex(){return index;}
        public byte[] fetchGroup(int group){return Cache.getIndexes()[id].getCacheFile().getContainerData(group);}
        public void prefetchGroup(int group){}
        public int getPercentageComplete(int group){return 100;}
    }
    static Js5 archive(int id) {return new Js5(new Offline(id),false,false);}
    static int[] framePixels=new int[765*503];
    static int rx,rz;
    static int a,b,h,w;
    static final int OFFSET=20;
    static int passed;
    static void require(String check,boolean result) {
        if(!result)throw new AssertionError(check+" mode "+mode+" at "+px+","+pz+","+plane);
        System.out.println("PASS "+check); passed++;
    }
    public static void init(Path candidate) throws Exception {
        Path loaded=Path.of(V4Map.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        require("Using installed candidate map class",Files.isSameFile(loaded,candidate.resolve("client.jar")));
        PlayerList.self=new Player();
        GlRenderer.enabled=false; MiniMap.state=0;
        SoftwareRaster.setSize(framePixels,765,503);
        SceneGraph.dynamicMapRegion=false;
        SceneGraph.tileHeights=new int[4][105][105];
        SceneGraph.tileShapes=new byte[4][104][104];
        SceneGraph.tileOverlays=new byte[4][104][104];
        SceneGraph.tileUnderlays=new byte[4][104][104];
        SceneGraph.tileAngles=new byte[4][104][104];
        SceneGraph.tiles=new Tile[4][104][104];
        Js5 conf=archive(2);
        FluTypeList.init(conf); FloTypeList.init(conf);
        LocTypeList.init(archive(16),archive(7));
        Rasteriser.textureProvider=new Js5GlTextureProvider(archive(9),archive(26),archive(8),20,true);
        Rasteriser.setBrightness(.8f);
        MapList.init(new SoftwareSprite[0],archive(23));
        Map m=MapCoverage.containing(2884,3397);
        require("Actual native map index and known Taverley gap",m!=null&&MapCoverage.containing(2884,9797)==null);
        WorldMap.currentMap=m;
        WorldMap.originX=m.displayMinX&~63;WorldMap.originZ=m.displayMaxX&~63;
        WorldMap.width=(m.displayMaxZ&~63)+64-WorldMap.originX;
        WorldMap.length=(m.displayMinZ&~63)+64-WorldMap.originZ;
        WorldMap.zoom=WorldMap.targetZoom=8;
        int iw=WorldMap.width/64,ih=WorldMap.length/64;
        System.out.println("Native atlas dimensions "+WorldMap.width+" x "+WorldMap.length);
        WorldMap.labels=new MapElementList(0);
        WorldMap.underlayColors=new int[iw][ih][];
        WorldMap.anIntArrayArrayArray17=new int[iw][ih][];
        WorldMap.scenery=new int[iw][ih][];
        WorldMap.aByteArrayArrayArray3=new byte[iw][ih][];
        WorldMap.aByteArrayArrayArray7=new byte[iw][ih][];
        WorldMap.aByteArrayArrayArray8=new byte[iw][ih][];
        WorldMap.aByteArrayArrayArray10=new byte[iw][ih][];
        WorldMap.aByteArrayArrayArray12=new byte[iw][ih][];
        WorldMap.overlayColors=new int[FloTypeList.capacity+1];
        WorldMap.loadOverlayColors(0,0);
        byte[] u=MapList.archive.fetchFile(WorldMap.UNDERLAY,m.group);
        byte[] v=MapList.archive.fetchFile(WorldMap.OVERLAY,m.group);
        byte[] t=MapList.archive.fetchFile(WorldMap.OVERLAY2,m.group);
        require("Loaded installed native terrain streams",u!=null&&v!=null&&t!=null);
        WorldMap.readUnderlay(new Buffer(u));
        WorldMap.readOverlay(new Buffer(v));
        WorldMap.readOverlay2(new Buffer(t));
        WorldMap.loadPercentage=100;
        WorldMapSafety.reset();
        Component[] group=InterfaceList.components[755];
        for(int id:new int[]{0,2,3,4}) {
            Component c=group[id];
            int ch=id==0?503:group[c.overlayer&65535].height;
            int cw=id==0?765:group[c.overlayer&65535].width;
            InterfaceList.method2801(ch,cw,c,false);
            InterfaceList.method2291(c,ch,cw);
        }
        a=group[2].x+group[4].x;b=group[2].y+group[4].y;
        h=group[4].height;w=group[4].width;
        require("Actual 755 map widget decoded",group[4].clientCode==1400&&w>600&&h>400);
        reset();loadAtlas();
        require("Generated chart loads from installed client",atlas!=null&&links.size()>4000);
        position(2884,3397,0);
        drawNow();
        require("Surface projected using real world map raster",mode==NATIVE&&WorldMapSafety.failures()==0&&worldPixels()>1000);
    }
    static int worldPixels() {
        int n=0;
        for(int i=b+34;i<b+h-23;i++) for(int j=a+1;j<a+w-1;j++) {
            int c=framePixels[i*765+j];
            if(c!=0&&c!=DARK)n++;
        }
        return n;
    }
    public static void position(int x,int z,int p) {
        Player.plane=p;
        PlayerList.self.xFine=((x-Camera.originX)<<7)+64;
        PlayerList.self.zFine=((z-Camera.originZ)<<7)+64;
        WorldMap.anInt435=x-WorldMap.originX;
        WorldMap.anInt919=WorldMap.originZ+WorldMap.length-z-1;
    }
    public static void drawNow() {
        Arrays.fill(framePixels,0);
        V4.map(a,b,h,w);
    }
    static int[] floorColours=new int[256];
    static int underColour(int id) {
        if(id==0) return 0;
        if(floorColours[id]!=0) return floorColours[id];
        FluType f=FluTypeList.get(id-1);
        if(f==null)return 0;
        int hue=f.chroma==0?0:f.weightedHue*256/f.chroma;
        int hsl=ColorUtils.method1309(f.lightness,f.saturation,hue);
        return floorColours[id]=Rasteriser.palette[ColorUtils.multiplyLightnessSafe(hsl,96)];
    }
    static void clearTiles() {
        SceneGraph.tiles=new Tile[4][104][104];
        for(int p=0;p<4;p++)for(int i=0;i<104;i++) {
            Arrays.fill(SceneGraph.tileShapes[p][i],(byte)0);
            Arrays.fill(SceneGraph.tileAngles[p][i],(byte)0);
            Arrays.fill(SceneGraph.tileOverlays[p][i],(byte)0);
            Arrays.fill(SceneGraph.tileUnderlays[p][i],(byte)0);
            Arrays.fill(SceneGraph.renderFlags[p][i],(byte)0);
        }
    }
    static int[] raw=new int[4], masked=new int[4];
    public static boolean continuous;
    public static void load(int regionX,int regionZ,byte[] terrain) {
        if(!continuous) reset();
        clearTiles();
        SceneGraph.dynamicMapRegion=false;
        rx=regionX;rz=regionZ;
        Camera.originX=rx*64-OFFSET;
        Camera.originZ=rz*64-OFFSET;
        Arrays.fill(raw,0);Arrays.fill(masked,0);
        if(terrain==null)return;
        Buffer buf=new Buffer(terrain);
        try {
            for(int p=0;p<4;p++)for(int x=OFFSET;x<OFFSET+64;x++)for(int z=OFFSET;z<OFFSET+64;z++) {
                SceneGraph.readTile(Camera.originX,Camera.originZ,false,buf,z,x,0,p);
                int u=SceneGraph.tileUnderlays[p][x][z]&255,v=SceneGraph.tileOverlays[p][x][z]&255;
                if(u==0 && v==0)continue;
                raw[p]++;
                if((SceneGraph.renderFlags[p][x][z]&24)!=0)masked[p]++;
                int shape=v==0?0:(SceneGraph.tileShapes[p][x][z]&255)+1;
                int angle=SceneGraph.tileAngles[p][x][z]&3;
                int overlay=v<WorldMap.overlayColors.length?WorldMap.overlayColors[v]:0;
                int y=SceneGraph.tileHeights[p][x][z];
                // The scene fixture uses the real tile mask and floor palette with neutral
                // lighting. 3D model height interpolation is irrelevant to the 2D map.
                SceneGraph.setTile(p,x,z,shape,angle,-1,y,y,y,y,0,0,0,0,0,0,0,0,underColour(u),overlay);
            }
        } catch(RuntimeException bad) {
            clearTiles();Arrays.fill(raw,0);Arrays.fill(masked,0);throw bad;
        }
    }
    public static void object(int id,int x,int z,int p,int shape,int angle) {
        x-=Camera.originX;z-=Camera.originZ;
        if(x<0||x>=104||z<0||z>=104||p<0||p>3)return;
        if(shape>3 && shape<9 || shape>=22)return;
        Tile tile=SceneGraph.tiles[p][x][z];
        if(tile==null)tile=SceneGraph.tiles[p][x][z]=new Tile(p,x,z);
        long key=((long)id<<32)|(2L<<29)|x|(z<<7)|(shape<<14)|(angle<<20);
        if(shape<=3){Wall wall=new Wall();wall.key=key;tile.wall=wall;}
        else if(tile.sceneryLen<tile.scenery.length){
            Scenery s=new Scenery();s.key=key;s.xMin=x;s.xMax=x;s.zMin=z;s.zMax=z;
            tile.scenery[tile.sceneryLen++]=s;
        }
    }
    public static String label(){return new String[]{"none","native","taverley","local","unavailable"}[mode];}
    static int countVisible(Layer layer) {
        if(layer==null)return 0;
        int count=0;
        for(int x=0;x<64;x++)for(int z=0;z<64;z++) if(layer.covers(rx*64+x,rz*64+z))count++;
        return count;
    }
    static boolean sampled(int x,int z,int p) {
        switch(mode) {
            case NATIVE: return WorldMapSafety.failures()==0 && framePixels[765*nativeY(z)+nativeX(x)]==0xffffff;
            case TAVERLEY: case LOCAL: return current()!=null && current().covers(x,z) && framePixels[765*sy(z)+sx(x)]==0xffffff;
            default:return false;
        }
    }
    static void openAt(int x,int z,int p) {
        position(x,z,p);drawNow();
        if(!follow) {click(midX(),midY(),2);drawNow();}
    }
    static boolean playerPixel(int x,int z) {
        int sx=mode==NATIVE?nativeX(x):V4Map.sx(x);
        int sy=mode==NATIVE?nativeY(z):V4Map.sy(z);
        return sx>=0&&sx<765&&sy>=0&&sy<503&&framePixels[765*sy+sx]==0xffffff;
    }
    static boolean marker(int x,int z) {
        if(mode==NATIVE) {
            if((x==2884&&z==3397)||(x==2842&&z==3424))return true;
            for(Mark m:surfaceMarks)if(m.x==x&&m.z==z)return true;
        } else if(current()!=null)for(Mark m:current().marks)if(m.x==x&&m.z==z)return true;
        return false;
    }
    static int nearby(int x,int z) {
        if(mode==NATIVE)return 0;
        Layer layer=current();
        if(layer==null)return -1;
        for(int r=0;r<=2;r++)for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++)
            if(layer.covers(x+i,z+j)) return r;
        return -1;
    }
    static int exceptionCount;
    public static String floorEvidence(int p) {
        int oldFailures=WorldMapSafety.failures();
        Layer layer=readScene(p);
        int count=countVisible(layer);
        int distance=10000, ax=rx*64+32,az=rz*64+32;
        int west=16384,east=-1,south=16384,north=-1,nativeCount=0,atlasCount=0;
        CRC32 visibility=new CRC32();
        for(int x=rx*64;x<(rx+1)*64;x++)for(int z=rz*64;z<(rz+1)*64;z++) {
            boolean known=layer!=null&&layer.covers(x,z);
            boolean natural=p==0&&MapCoverage.containing(x,z)!=null;
            boolean chart=!natural&&taverley(x,z,p);
            if(natural)nativeCount++;
            if(chart)atlasCount++;
            visibility.update((known?1:0)|(natural?2:0)|(chart?4:0));
            if(!known) continue;
            west=Math.min(west,x);east=Math.max(east,x);south=Math.min(south,z);north=Math.max(north,z);
            int dx=x-(rx*64+32), dz=z-(rz*64+32);
            if(dx*dx+dz*dz<distance){distance=dx*dx+dz*dz;ax=x;az=z;}
        }
        openAt(ax,az,p);
        boolean projection=sampled(ax,az,p);
        if(mode==UNAVAILABLE||WorldMapSafety.failures()>oldFailures)exceptionCount++;
        String bounds=count==0?",,,":west+","+south+","+east+","+north;
        return raw[p]+","+masked[p]+","+count+","+nativeCount+","+atlasCount+","+bounds+","
                +Long.toHexString(visibility.getValue())+","+ax+","+az+","+label()+","+projection+","+
                (layer==null?0:layer.marks.size())+","+worldPixels();
    }
    public static String objectEvidence(int x,int z,int p,int id) {
        openAt(x,z,p);
        int lx=x-Camera.originX,lz=z-Camera.originZ;
        boolean represented=false;
        if(SceneGraph.tiles[p][lx][lz]!=null) {
            long s=SceneGraph.getSceneryKey(p,lx,lz),wall=SceneGraph.getWallKey(p,lx,lz);
            represented=(s!=0&&((s>>>32)&0x7fffffffL)==id)||(wall!=0&&((wall>>>32)&0x7fffffffL)==id);
        }
        boolean visible=marker(x,z);
        Connection c=links.get(((long)point(x,z,p)<<32)|id);
        String status=c==null?"no staged match":c.evidence==2?"server table":c.evidence==1?"opposite object":"object only";
        int radius=nearby(x,z);
        boolean hiddenTile=(SceneGraph.renderFlags[p][lx][lz]&24)!=0;
        String reason=visible?"V4 marker at coordinate":hiddenTile?"visibility mask":mode==NATIVE?"native view without V4 pin":
                !represented?"no matching scene slot":radius!=0?"no local tile at object":c==null?"not staged":"no displayable action";
        return represented+","+status+","+label()+","+sampled(x,z,p)+","+visible+","+hiddenTile+","+playerPixel(x,z)+","+radius+","+reason;
    }

    public static String routePoint(int x,int z,int p,boolean control) {
        openAt(x,z,p);
        int startX=PlayerList.self.xFine,startZ=PlayerList.self.zFine,startPlane=Player.plane;
        boolean stateCorrect=px==x&&pz==z&&plane==p&&floor==p&&!browsingSurface&&!instance&&mode!=UNAVAILABLE;
        boolean projected=sampled(x,z,p);
        boolean pin=marker(x,z),pixel=playerPixel(x,z);
        int radius=nearby(x,z);
        boolean action=true;
        if(control) {
            if(mode==NATIVE){
                int initial=WorldMap.getTargetZoom();
                action=wheel(midX(),midY(),-1)&&WorldMap.getTargetZoom()>initial;
                WorldMap.setTargetZoom(initial);
            } else {
                int initial=scale;
                action=wheel(midX(),midY(),-1)&&scale==initial+1;
                wheel(midX(),midY(),1);
                if(current()!=null) {
                    action&=click(midX()+12,midY()-6,1)&&!follow;
                    action&=click(midX(),midY(),2)&&follow&&cx==px&&cz==pz;
                }
                action&=scale==initial;
            }
            action&=PlayerList.self.xFine==startX&&PlayerList.self.zFine==startZ&&Player.plane==startPlane;
        }
        if(!stateCorrect || !action)throw new AssertionError("Route projection or controls "+x+","+z+","+p+" view="+label());
        return label()+","+projected+","+pixel+","+pin+","+radius;
    }

    public static void beginReplay() {
        reset();continuous=true;
        SceneGraph.dynamicMapRegion=false;
    }
    public static void inspectFloor() {
        openAt(2960,3338,1);
        require("E03 Falador staircase on plane 1",mode==LOCAL&&floor==1&&sampled(px,pz,1)&&marker(px,pz));
        int wx=px,wz=pz;
        boolean up=click(buttonX(4)+4,top+9,1);drawNow();
        require("E03 inspect decoded plane 2 without a false player projection",
                up&&floor==2&&plane==1&&current()!=null&&current().covers(2959,3339)&&!playerPixel(px,pz));
        boolean back=click(buttonX(2)+4,top+9,1);drawNow();
        require("E03 return to actual plane without moving the player",back&&floor==1&&plane==1&&px==wx&&pz==wz&&sampled(px,pz,1));
    }
    public static void inspectDistant(int x,int z,int oldX,int oldZ) {
        openAt(x,z,0);
        require("E04 new Draynor section excludes former scene",
            mode==LOCAL&&current()!=null&&current().covers(x,z)&&!current().covers(oldX,oldZ)&&
            current().w==104&&current().h==104&&px==x&&pz==z);
    }

    static long lastGeometry;
    public static void instanceCheck(int x,int z,int p,boolean second) {
        SceneGraph.dynamicMapRegion=true;
        position(x,z,p);
        // Use two distinct decoded terrain sets with a common instance origin.
        Camera.originX=8000;Camera.originZ=8100;
        drawNow();
        require("E06 real cache scene "+(second?"B":"A")+" restricted to active instance",
                instance&&mode==LOCAL&&current()!=null&&current().x==8000&&current().z==8100
                &&controls()==3&&visited.isEmpty()&&Arrays.stream(explored).allMatch(java.util.Objects::isNull));
        CRC32 geometry=new CRC32();
        // RT4 varies rendering brightness by design. Record a binary coverage mask.
        for(int v:current().image.pixels) geometry.update(v==DARK?0:1);
        if(second)require("E06 rebuilt scene replaced earlier geometry at identical base",geometry.getValue()!=lastGeometry);
        lastGeometry=geometry.getValue();
        System.out.println("Instance fixture "+(second?"B":"A")+" mask checksum "+Long.toHexString(lastGeometry));
        if(!second)return;
        for(int state:new int[]{2,5}) {
            MiniMap.state=state;drawNow();
            require("E06 minimap restriction "+state+" clears instance data",mode==UNAVAILABLE&&current()==null&&visited.isEmpty());
        }
        MiniMap.state=0;SceneGraph.dynamicMapRegion=false;
    }
    public static void interruptionChecks(byte[] good) throws Exception {
        reset();continuous=true;
        load(45,153,null);
        openAt(2884,9798,1);
        require("E05 empty unsupported floor has no terrain or projected player",mode==LOCAL&&current()==null&&!playerPixel(px,pz));
        int x=2884-Camera.originX,z=9798-Camera.originZ;
        SceneGraph.setTile(1,x,z,0,0,-1,0,0,0,0,0,0,0,0,0,0,0,0,0,0);
        SceneGraph.setTile(1,x+1,z,0,0,-1,0,0,0,0,0,0,0,0,0,0,0,0,0,0);
        SceneGraph.renderFlags[1][x+1][z]=24;
        SceneGraph.tiles[1][x-1][z]=new Tile(1,x-1,z);
        reset();openAt(2884,9798,1);
        require("E03 zero colour floor visible, masked tiles and placeholders blank",sampled(px,pz,plane)
             && !current().covers(px+1,pz) && !current().covers(px-1,pz));
        clearTiles();
        SceneGraph.setTile(2,x,z,0,0,-1,0,0,0,0,0,0,0,0,0,0,0,0,0,0);
        clearView();openAt(2884,9798,2);
        click(buttonX(3)+5,top+10,1);drawNow();
        require("E03 previous static floor preview has no current marker or live links",floor==1&&plane==2
             &&current()!=null&&current().remembered&&current().covers(px,pz)&&current().marks.isEmpty()&&!playerPixel(px,pz));
        SceneGraph.renderFlags[1][x][z]=24;
        require("E03 masked preview cannot reuse history",readLocal(1)==null);
        SceneGraph.renderFlags[1][x][z]=0;instance=true;
        require("E06 no history fallback in instance",readLocal(1)==null);
        instance=false;reset();
        boolean rejected=false;
        try {load(45,153,Arrays.copyOf(good,131));}catch(IndexOutOfBoundsException truncated){rejected=true;}
        openAt(2884,9798,1);
        require("E07 truncated native terrain decoder stops, fixture discards partial scene",rejected&&mode==LOCAL&&current()==null);
        byte[] bytes=V4Map.class.getResourceAsStream("/rt4/v4-atlas.bin").readAllBytes();
        byte[] invalid=bytes.clone();invalid[invalid.length-8]^=1;
        rejected=false;try {parse(invalid);}catch(IOException e){rejected=true;}
        require("E07 installed chart checksum rejects corruption",rejected);
        int offset=4+156*192*2;
        int count=((bytes[offset]&255)<<8)|(bytes[offset+1]&255);
        offset+=2+6*count;
        invalid=bytes.clone();invalid[offset]=(byte)255;
        CRC32 crc=new CRC32();crc.update(invalid,0,invalid.length-4);
        java.nio.ByteBuffer.wrap(invalid).putInt(invalid.length-4,(int)crc.getValue());
        rejected=false;try{parse(invalid);}catch(IOException e){rejected=true;}
        require("E07 malformed contact count rejected even with valid checksum",rejected);
        reset();
        require("E07 closed map releases location and old controls",mode==NONE&&!click(40,40,1));
        load(45,153,good);openAt(2884,9796,0);
        require("E07 moved to another tile and reopened on valid floor",mode==TAVERLEY&&plane==0&&pz==9796&&sampled(px,pz,0));
        reset();
        // Simulate no install-time resource before an ordinary local rebuild.
        atlas=null;tried=true;links.clear();
        load(45,153,good);openAt(2884,9798,0);
        require("E05 missing atlas displays real visible local terrain",mode==LOCAL&&sampled(px,pz,plane));
        tried=false;drawNow();
        require("E07 replacement chart recovers at actual Taverley coordinates",mode==TAVERLEY&&sampled(px,pz,plane)&&!instance);
        draw(1,1,0,1);
        require("E07 invalid dimensions cannot leave stale click target",mode==NONE&&!click(40,40,1));
        reset();continuous=false;
    }
    public static void finalCheck(){
        require("E08 no candidate renderer errors returned",exceptionCount==0&&WorldMapSafety.failures()==0);
        System.out.println("Candidate assertions "+passed);
    }
}
