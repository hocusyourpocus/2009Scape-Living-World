package rt4;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.InflaterInputStream;

/**
 * Whole-area maps for places the native surface map does not cover. The bundled
 * chart holds one colour per tile, painted from the game's own floor and wall data.
 * Only the connected area around the player is shown. Read-only, never saved.
 */
final class V4Dungeons {
    static final int MAGIC=0x56344432, MAX_FILE=1_500_000, MAX_RAW=16_000_000;
    static final int NEAR=4, MAX_SIDE=1024;

    /** Immutable tile colours, one 64 by 64 sheet per map square and floor. */
    static final class Chart {
        final int[] palette;
        final byte[] data;
        final HashMap<Integer,Integer> sheets=new HashMap<>();
        /** Ladder position to its landing on the surface map. */
        final HashMap<Integer,Integer> exits=new HashMap<>();
        /** Place names by a point known to be there. */
        final LinkedHashMap<Integer,String> names=new LinkedHashMap<>();
        Chart(int[] palette,byte[] data) { this.palette=palette;this.data=data; }
        static int key(int x,int z,int p) { return p<<16 | (x>>6)<<8 | z>>6; }
        /** Palette index, or 0 for no floor. */
        int at(int x,int z,int p) {
            if(x<0 || z<0 || x>=16384 || z>=16384 || p<0 || p>3)return 0;
            Integer from=sheets.get(key(x,z,p));
            return from==null?0:data[from+(z&63)*64+(x&63)]&255;
        }
        /** Unrelated squares are often packed side by side, and some are filled to the
         * edge. A filled edge only continues into a square that is filled there too,
         * with some of the same floor on both sides. */
        boolean joined(int x,int z,int i,int j,int p) {
            if(x>>6!=i>>6 && !open(Math.min(x,i)>>6,z>>6,p,true))return false;
            return z>>6==j>>6 || open(x>>6,Math.min(z,j)>>6,p,false);
        }
        final HashMap<Integer,Boolean> borders=new HashMap<>();
        /** Whether a square continues into its eastern, else northern, neighbour. */
        boolean open(int rx,int rz,int p,boolean east) {
            return borders.computeIfAbsent(p<<17|rx<<9|rz<<1|(east?1:0),k->{
                int nx=east?rx+1:rx,nz=east?rz:rz+1;
                boolean full=filled(rx,rz,p,east?1:3);
                if(full!=filled(nx,nz,p,east?0:2))return false;
                if(!full)return true;
                int alike=0;
                for(int i=0;i<64;i++) {
                    int a=palette[east?at(rx*64+63,rz*64+i,p):at(rx*64+i,rz*64+63,p)];
                    int b=palette[east?at(nx*64,nz*64+i,p):at(nx*64+i,nz*64,p)];
                    if(Math.abs((a>>16&255)-(b>>16&255))<=16 && Math.abs((a>>8&255)-(b>>8&255))<=16
                            && Math.abs((a&255)-(b&255))<=16)alike++;
                }
                return alike>=16;
            });
        }
        final HashMap<Integer,Boolean> edges=new HashMap<>();
        /** Sides are west, east, south, north. */
        boolean filled(int rx,int rz,int p,int side) {
            return edges.computeIfAbsent(p<<18|rx<<10|rz<<2|side,k->{
                for(int i=0;i<64;i++) {
                    int x=side==0?0:side==1?63:i,z=side==2?0:side==3?63:i;
                    if(at(rx*64+x,rz*64+z,p)==0)return false;
                }
                return true;
            });
        }
    }

    /** One connected area, with the matching parts of its other floors. */
    static final class Area {
        final int plane;
        final HashMap<Integer,BitSet> tiles;
        final int[] box;
        final V4Map.Layer[] floors=new V4Map.Layer[4];
        final boolean[] drawn=new boolean[4];
        Area(int plane,HashMap<Integer,BitSet> tiles,int[] box) { this.plane=plane;this.tiles=tiles;this.box=box; }
        boolean holds(int x,int z) { return has(tiles,x,z); }
    }

    static Chart chart;
    static Area area;
    static boolean tried;
    private V4Dungeons() {}

    static void reset() { area=null; }

    static Chart parse(byte[] file) throws IOException {
        if(file.length<16 || file.length>MAX_FILE)throw new IOException("Chart size");
        ByteBuffer head=ByteBuffer.wrap(file);
        int magic=head.getInt(),size=head.getInt(),sum=head.getInt();
        if(magic!=MAGIC || size<4 || size>MAX_RAW)throw new IOException("Chart version");
        byte[] raw;
        try(InputStream in=new InflaterInputStream(new ByteArrayInputStream(file,12,file.length-12))) {
            raw=in.readNBytes(size+1);
        }
        CRC32 crc=new CRC32();crc.update(raw,0,raw.length);
        if(raw.length!=size || (int)crc.getValue()!=sum)throw new IOException("Chart checksum");
        ByteBuffer b=ByteBuffer.wrap(raw);
        int colours=b.getShort()&65535;
        if(colours<1 || colours>255 || b.remaining()<colours*4+2)throw new IOException("Chart colours");
        int[] palette=new int[colours+1];
        for(int i=1;i<=colours;i++)palette[i]=b.getInt()&0xffffff;
        Chart result=new Chart(palette,raw);
        int exits=b.getShort()&65535;
        if(b.remaining()<exits*8+2)throw new IOException("Chart exits");
        for(int i=0;i<exits;i++) {
            int from=b.getInt(),to=b.getInt();
            if(from<0 || to<0 || from>=1<<30 || to>=1<<28)throw new IOException("Chart exit");
            result.exits.put(from,to);
        }
        int names=b.getShort()&65535;
        for(int i=0;i<names;i++) {
            if(b.remaining()<7)throw new IOException("Chart names");
            int at=b.getInt(),length=b.get()&255;
            if(at<0 || at>=1<<30 || length==0 || length>40 || b.remaining()<length+2)throw new IOException("Chart name");
            result.names.put(at,new String(raw,b.position(),length,StandardCharsets.ISO_8859_1));
            b.position(b.position()+length);
        }
        int count=b.getShort()&65535;
        if(b.remaining()!=count*4099)throw new IOException("Chart length");
        for(int i=0;i<count;i++) {
            int rx=b.get()&255,rz=b.get()&255,p=b.get()&255,from=b.position();
            if(p>3 || result.sheets.put(p<<16|rx<<8|rz,from)!=null)throw new IOException("Chart sheet");
            for(int j=from;j<from+4096;j++)if((raw[j]&255)>colours)throw new IOException("Chart tile");
            b.position(from+4096);
        }
        return result;
    }

    static Chart load() {
        if(!tried) {
            tried=true;
            try(InputStream in=V4Dungeons.class.getResourceAsStream("/rt4/v4-dungeons.bin")) {
                if(in!=null)chart=parse(in.readNBytes(MAX_FILE+1));
            } catch(IOException | RuntimeException bad) { chart=null; }
        }
        return chart;
    }

    static boolean has(HashMap<Integer,BitSet> tiles,int x,int z) {
        BitSet set=tiles.get(Chart.key(x,z,0));
        return set!=null && set.get((z&63)*64+(x&63));
    }
    static boolean add(HashMap<Integer,BitSet> tiles,int x,int z) {
        BitSet set=tiles.computeIfAbsent(Chart.key(x,z,0),k->new BitSet(4096));
        int i=(z&63)*64+(x&63);
        if(set.get(i))return false;
        set.set(i);
        return true;
    }

    /** Spread over drawn tiles. With a limit, stay inside that box. */
    static int[] spread(Chart c,int p,int[] queue,int size,HashMap<Integer,BitSet> tiles,int[] limit) {
        int[] box={16384,16384,-1,-1};
        for(int next=0;next<size;next++) {
            int x=queue[next]>>>14,z=queue[next]&16383;
            box[0]=Math.min(box[0],x);box[1]=Math.min(box[1],z);
            box[2]=Math.max(box[2],x);box[3]=Math.max(box[3],z);
            for(int i=x-1;i<=x+1;i++)for(int j=z-1;j<=z+1;j++) {
                if(limit!=null && (i<limit[0] || j<limit[1] || i>limit[2] || j>limit[3]))continue;
                if(c.at(i,j,p)==0 || !c.joined(x,z,i,j,p) || !add(tiles,i,j))continue;
                if(size==queue.length)queue=Arrays.copyOf(queue,size*2);
                queue[size++]=i<<14|j;
            }
        }
        return box;
    }

    static Area find(Chart c,int x,int z,int p) {
        int sx=-1,sz=-1,best=Integer.MAX_VALUE;
        for(int i=x-NEAR;i<=x+NEAR;i++)for(int j=z-NEAR;j<=z+NEAR;j++) {
            int away=(i-x)*(i-x)+(j-z)*(j-z);
            if(away<best && c.at(i,j,p)!=0){best=away;sx=i;sz=j;}
        }
        if(sx<0)return null;
        HashMap<Integer,BitSet> tiles=new HashMap<>();
        add(tiles,sx,sz);
        int[] queue=new int[4096];queue[0]=sx<<14|sz;
        int[] box=spread(c,p,queue,1,tiles,null);
        if(box[2]-box[0]>=MAX_SIDE || box[3]-box[1]>=MAX_SIDE)return null;
        return new Area(p,tiles,box);
    }

    /** The nearest named point inside the player's own area, or null. */
    static String name(int x,int z) {
        if(chart==null || area==null)return null;
        String found=null;
        long best=Long.MAX_VALUE;
        for(Map.Entry<Integer,String> e:chart.names.entrySet()) {
            int at=e.getKey(),i=(at>>>14)&16383,j=at&16383;
            if(at>>>28!=area.plane || !area.holds(i,j))continue;
            long away=(long)(i-x)*(i-x)+(long)(j-z)*(j-z);
            if(away<best){best=away;found=e.getValue();}
        }
        return found;
    }

    static V4Map.Layer draw(Chart c,Area a,int floor) {
        HashMap<Integer,BitSet> tiles=a.tiles;
        int[] box=a.box;
        if(floor!=a.plane) {
            // Rooms above or below this area, not every room at the same height.
            tiles=new HashMap<>();
            int[] queue=new int[4096];int size=0;
            for(int x=box[0];x<=box[2];x++)for(int z=box[1];z<=box[3];z++) {
                if(!a.holds(x,z) || c.at(x,z,floor)==0)continue;
                add(tiles,x,z);
                if(size==queue.length)queue=Arrays.copyOf(queue,size*2);
                queue[size++]=x<<14|z;
            }
            if(size==0)return null;
            box=spread(c,floor,queue,size,tiles,a.box);
        }
        V4Map.Layer layer=new V4Map.Layer(box[0],box[1],box[2]-box[0]+1,box[3]-box[1]+1);
        layer.whole=true;
        Arrays.fill(layer.image.pixels,V4Map.DARK);
        for(int z=0;z<layer.h;z++)for(int x=0;x<layer.w;x++)
            if(has(tiles,layer.x+x,layer.z+z))
                layer.image.pixels[(layer.h-1-z)*layer.w+x]=c.palette[c.at(layer.x+x,layer.z+z,floor)];
        for(V4Map.Connection link:V4Map.links.values()) {
            int x=(link.source>>>14)&16383,z=link.source&16383;
            if(link.source>>>28!=floor || x<box[0]-1 || z<box[1]-1 || x>box[2]+1 || z>box[3]+1)continue;
            // A ladder hole can be an empty tile beside the floor.
            boolean beside=false;
            for(int i=x-1;i<=x+1;i++)for(int j=z-1;j<=z+1;j++)beside|=has(tiles,i,j);
            Integer exit=(link.type==1 || link.type==5) && link.evidence<2?c.exits.get(link.source):null;
            if(exit!=null)link=new V4Map.Connection(link.source,link.id,link.type,V4Map.EXIT,exit);
            if(beside)pin(layer,new V4Map.Mark(x,z,link.type,link));
        }
        return layer;
    }

    static void pin(V4Map.Layer layer,V4Map.Mark mark) {
        for(int i=0;i<layer.marks.size();i++) {
            V4Map.Mark old=layer.marks.get(i);
            if(old.x!=mark.x || old.z!=mark.z || old.type!=mark.type)continue;
            if(old.link.evidence<mark.link.evidence)layer.marks.set(i,mark);
            return;
        }
        layer.marks.add(mark);
    }

    /** The whole area around a static position, or null where the chart has none. */
    static V4Map.Layer view(int x,int z,int plane,int floor) {
        Chart c=load();
        if(c==null)return null;
        if(area==null || area.plane!=plane || !area.holds(x,z)) {
            boolean close=false;
            if(area!=null && area.plane==plane && c.at(x,z,plane)==0)
                for(int i=x-NEAR;i<=x+NEAR&&!close;i++)for(int j=z-NEAR;j<=z+NEAR;j++)close|=area.holds(i,j);
            if(!close) {
                // Skip the search on ordinary upper floors of the surface.
                area=find(c,x,z,plane);
                if(area==null)return null;
            }
        }
        if(!area.drawn[floor]){area.drawn[floor]=true;area.floors[floor]=draw(c,area,floor);}
        return area.floors[floor];
    }
}
