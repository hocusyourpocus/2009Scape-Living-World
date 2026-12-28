package rt4;

import core.cache.Cache;
import core.cache.misc.buffer.ByteBufferUtils;
import core.game.system.config.XteaParser;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Build-time converter. Draws every map square outside the native surface map with the
 * client's own minimap tile painter and stores one palette index per tile.
 * Reads the game cache only. The output holds colours, never cache archives or keys.
 * Arguments: GAME_ROOT (with client.jar and data) OUTPUT
 */
public final class DungeonAtlasBuild {
    static final int EDGE=CandidateScenes.OFFSET;

    static byte[] open(String name,int[] keys) {
        var maps=Cache.getIndexes()[5];
        int id=maps.getArchiveId(name);
        if(id<0)return null;
        return keys==null?maps.getFileData(id,0):maps.getFileData(id,0,keys);
    }

    interface Visitor { void found(int id,int x,int z,int p,int shape,int angle); }

    static void placements(byte[] data,int rx,int rz,Visitor visitor) {
        ByteBuffer b=ByteBuffer.wrap(data);
        List<int[]> found=new ArrayList<>();
        int id=-1;
        for(int delta;(delta=ByteBufferUtils.getBigSmart(b))!=0;) {
            id+=delta;
            int pos=0;
            for(int step;(step=ByteBufferUtils.getSmart(b))!=0;) {
                pos+=step-1;
                int info=b.get()&255;
                if(pos<0 || pos>=4*4096)throw new IllegalStateException("Bad location");
                found.add(new int[]{id,rx*64+((pos>>6)&63),rz*64+(pos&63),pos>>12,info>>2,info&3});
            }
        }
        for(int[] w:found)visitor.found(w[0],w[1],w[2],w[3],w[4],w[5]);
    }

    /** Walls only: they outline rooms on the minimap. */
    static void walls(byte[] data,int rx,int rz) {
        placements(data,rx,rz,(id,x,z,p,shape,angle)->{
            if(shape<=3)CandidateScenes.object(id,x,z,p,shape,angle);
        });
    }

    /** Ground-floor objects per surface square: 1 for any object, 2 for a ladder or trapdoor. */
    static final java.util.Map<Integer,byte[]> above=new HashMap<>();
    static int above(int x,int z) {
        byte[] tiles=above.computeIfAbsent((x>>6)<<8|z>>6,key->{
            byte[] found=new byte[4096];
            int rx=key>>8,rz=key&255;
            try {
                byte[] data=open("l"+rx+"_"+rz,XteaParser.Companion.getRegionXTEA(key));
                if(data!=null)placements(data,rx,rz,(id,i,j,p,shape,angle)->{
                    if(p!=0 || shape<9)return;
                    var d=core.cache.def.impl.SceneryDefinition.forId(id);
                    boolean ladder="Trapdoor".equals(d.getName());
                    if(d.getOptions()!=null)for(String o:d.getOptions())ladder|=o!=null && o.contains("Climb");
                    int at=(j&63)*64+(i&63);
                    found[at]=(byte)Math.max(found[at],ladder?2:1);
                });
            } catch(RuntimeException noKey) { /* No exit is claimed without its surface object. */ }
            return found;
        });
        return tiles[(z&63)*64+(x&63)];
    }

    /** Follows the server's ordinary ladder rule (ClimbActionHandler.getLadder): an object
     * on the same tile 6400 south, otherwise a ladder or trapdoor within five tiles. */
    static int landing(int source) {
        int x=(source>>>14)&16383,z=(source&16383)-6400;
        if(source>>>28!=0 || z<0)return -1;
        for(V4Map.Connection c:V4Map.links.values()) {
            // A ladder on the next floor wins over the surface.
            int i=(c.source>>>14)&16383,j=c.source&16383;
            if(c.source>>>28==1 && Math.abs(i-x)<=5 && Math.abs(j-z-6400)<=5)return -1;
        }
        if(MapCoverage.containing(x,z)==null)return -1;
        if(above(x,z)>0)return x<<14|z;
        for(int i=x-5;i<=x+5;i++)for(int j=z-5;j<=z+5;j++)if(above(i,j)==2)return i<<14|j;
        return -1;
    }

    static boolean surface(int rx,int rz) {
        return MapCoverage.containing(rx*64+32,rz*64+32)!=null;
    }

    public static void main(String[] args) throws Throwable {
        Path game=Path.of(args[0]).toAbsolutePath();
        Fixture.start(game);

        java.util.Map<Integer,Integer> palette=new LinkedHashMap<>();
        ByteArrayOutputStream body=new ByteArrayOutputStream();
        DataOutputStream out=new DataOutputStream(body);
        int squares=0,sheets=0,noWalls=0,failed=0;long tiles=0;
        for(int rx=0;rx<256;rx++)for(int rz=0;rz<256;rz++) {
            if(surface(rx,rz))continue;
            byte[] terrain=open("m"+rx+"_"+rz,null);
            if(terrain==null || terrain.length==0)continue;
            try { CandidateScenes.load(rx,rz,terrain); }
            catch(RuntimeException bad) { failed++; System.out.println("Unreadable terrain "+rx+"_"+rz); continue; }
            try {
                byte[] locs=open("l"+rx+"_"+rz,XteaParser.Companion.getRegionXTEA(rx<<8|rz));
                if(locs==null)noWalls++; else walls(locs,rx,rz);
            } catch(RuntimeException noKey) { noWalls++; }
            Layer4 planes=new Layer4();
            boolean any=false;
            for(int p=0;p<4;p++) {
                int count=0;
                byte[] sheet=new byte[4096];
                for(int x=0;x<64;x++)for(int z=0;z<64;z++) {
                    // Bridges are stored one floor up and drawn on the floor below.
                    boolean bridge=(SceneGraph.renderFlags[1][x+EDGE][z+EDGE]&2)!=0;
                    int from=bridge?p+1:p;
                    if(from>3)continue;
                    int c=planes.colour(from,x+EDGE,z+EDGE);
                    if(c==V4Map.DARK)continue;
                    // Floor with no colour of its own, mostly cave rims: draw it as an outline.
                    if(c==0x82765b)c=0x483c34;
                    // Near-black caves would vanish against the dark page.
                    if((c>>16&255)<0x38 && (c>>8&255)<0x38 && (c&255)<0x38)c+=0x202020;
                    c=(c&0xf8f8f8)|0x040404;
                    Integer at=palette.get(c);
                    if(at==null) {
                        if(palette.size()==255)throw new IllegalStateException("Too many colours");
                        palette.put(c,at=palette.size()+1);
                    }
                    sheet[z*64+x]=(byte)(int)at;
                    count++;
                }
                if(count==0)continue;
                out.writeByte(rx);out.writeByte(rz);out.writeByte(p);out.write(sheet);
                sheets++;tiles+=count;any=true;
            }
            if(any)squares++;
        }
        SortedMap<Integer,Integer> exits=new TreeMap<>();
        int ladders=0;
        for(V4Map.Connection c:V4Map.links.values()) {
            int x=(c.source>>>14)&16383,z=c.source&16383;
            if(c.type!=1 || c.evidence==2 || c.source>>>28!=0 || surface(x>>6,z>>6))continue;
            ladders++;
            int to=landing(c.source);
            if(to>=0)exits.put(c.source,to);
        }
        ByteArrayOutputStream raw=new ByteArrayOutputStream();
        DataOutputStream head=new DataOutputStream(raw);
        head.writeShort(palette.size());
        for(int c:palette.keySet())head.writeInt(c);
        head.writeShort(exits.size());
        for(var e:exits.entrySet()){head.writeInt(e.getKey());head.writeInt(e.getValue());}
        head.writeShort(sheets);
        body.writeTo(head);
        byte[] plain=raw.toByteArray();
        CRC32 crc=new CRC32();crc.update(plain);
        ByteArrayOutputStream file=new ByteArrayOutputStream();
        DataOutputStream f=new DataOutputStream(file);
        f.writeInt(V4Dungeons.MAGIC);f.writeInt(plain.length);f.writeInt((int)crc.getValue());
        Deflater best=new Deflater(9);
        try(DeflaterOutputStream z=new DeflaterOutputStream(f,best)){z.write(plain);}
        Files.write(Path.of(args[1]),file.toByteArray());
        System.out.println("Map squares "+squares+", floors "+sheets+", tiles "+tiles+", colours "+palette.size()
            +", surface exits "+exits.size()+" of "+ladders+" ladders up"
            +", squares without readable walls "+noWalls+", unreadable "+failed+", bytes "+file.size()+" from "+plain.length);
    }

    /** Lazily painted floors of the currently loaded square. */
    static final class Layer4 {
        final V4Map.Layer[] floors=new V4Map.Layer[4];
        final boolean[] read=new boolean[4];
        int colour(int p,int x,int z) {
            if(!read[p]){read[p]=true;floors[p]=V4Map.readScene(p);}
            return floors[p]==null?V4Map.DARK:floors[p].image.pixels[x+(103-z)*104];
        }
    }
}
