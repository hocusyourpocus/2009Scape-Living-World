import core.ServerConstants;
import core.cache.Cache;
import core.cache.CacheFileManager;
import core.cache.def.impl.SceneryDefinition;
import core.cache.misc.buffer.ByteBufferUtils;
import core.game.system.config.XteaParser;
import core.game.global.action.SpecialLadders;
import core.game.world.map.Location;
import core.tools.StringUtils;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;

/**
 * One-time conversion using the installed game's own cache reader and configuration.
 * No server startup, network, or writes to game data. Output contains a tile-category
 * mask and a few location types, never cache archives or credentials.
 */
public final class V4AtlasBuild {
    static final int X0 = 2816, Z0 = 9664, W = 156, H = 192, SURFACE = 6400;
    static final int EMPTY = 0, ROCK = 1, FLOOR = 2, WATER = 3, LAVA = 4,
        EDGE = 5, PAVE = 6, DOOR = 7, GRASS = 8, BUILDING = 9;
    static final int UP = 1, DOWN = 2, SHORTCUT = 3, GATE = 4;
    final byte[][] tiles = new byte[2][W * H];
    final List<int[]> marks = new ArrayList<>();
    static CacheFileManager maps;
    static final int MAX_LINKS = 12000;

    /** Match placements to server records, retaining uncertainty for ordinary ladders.
     * Coordinates are only used for matching visible locations in the live scene. */
    static final class Connection {
        int source, id, type, destination = -1, evidence;
        Connection(int source, int id, int type) { this.source=source; this.id=id; this.type=type; }
    }
    static int point(int x, int z, int p) {
        if (x<0 || z<0 || x>=16384 || z>=16384 || p<0 || p>3) return -1;
        return (p<<28) | (x<<14) | z;
    }
    static int action(String[] options) {
        if (options==null) return 0;
        for (String option : options) {
            if (option==null) continue;
            String s=option.toLowerCase(Locale.ROOT);
            if (s.equals("climb-up") || s.equals("ascend") || s.equals("climb-out")) return UP;
            if (s.equals("climb-down") || s.equals("descend")) return DOWN;
            if (s.contains("squeeze") || s.contains("crawl") || s.contains("jump")
                    || s.equals("cross") || s.equals("swing")) return SHORTCUT;
            if (s.equals("enter") || s.equals("exit") || s.equals("leave")
                    || s.equals("pass") || s.equals("pass-through") || s.equals("climb")) return 5;
        }
        return 0;
    }
    static List<Connection> connections() {
        var index=maps.getInformation();
        Set<Integer> groups=new HashSet<>();
        for (int i:index.getContainersIndexes()) groups.add(index.getContainers()[i].getNameHash());
        List<Connection> contacts=new ArrayList<>();
        int unreadable=0, regionCount=0;
        for (int rx=0;rx<256;rx++) for (int rz=0;rz<256;rz++) {
            if(!groups.contains(StringUtils.getNameHash("m"+rx+"_"+rz))) continue;
            regionCount++;
            List<Connection> staged=new ArrayList<>();
            try {
                readLocs(open(rx,rz,true),rx,rz,(id,x,z,p,shape,angle,def)->{
                    if(!def.hasOptions() || def.getName()==null || "null".equalsIgnoreCase(def.getName()))return;
                    int type=action(def.getOptions());
                    if(type!=0) staged.add(new Connection(point(x,z,p),id,type));
                });
                contacts.addAll(staged);
            } catch(IOException | RuntimeException failure) {
                // No guess or alternate data source for an unreadable region.
                unreadable++;
            }
        }
        Map<Integer,Connection> bySource=new HashMap<>();
        for (Connection c:contacts) if (c.type==UP || c.type==DOWN) bySource.put(c.source,c);
        int explicit=0, pairs=0;
        for(Connection c:contacts) {
            if(c.type!=UP && c.type!=DOWN) continue;
            int x=(c.source>>>14)&16383, z=c.source&16383, p=c.source>>>28;
            Location to=SpecialLadders.getDestination(Location.create(x,z,p));
            if (to!=null) {
                int dest=point(to.getX(),to.getY(),to.getZ());
                if (dest>=0) { c.destination=dest; c.evidence=2; explicit++; }
                continue;
            }
            int dir=c.type==UP?1:-1;
            for(int key:new int[]{point(x,z,p+dir),point(x,z-6400*dir,p)}) {
                Connection other=bySource.get(key);
                if(other!=null && other.type!=c.type) {
                    c.destination=key; c.evidence=1; pairs++; break;
                }
            }
        }
        if(contacts.size()>MAX_LINKS) throw new IllegalStateException("Unexpected number of map contacts");
        System.out.println("Region scenery read: "+(regionCount-unreadable)+" of "+regionCount+
            ". Visible-object contacts: "+contacts.size()+". Explicit server matches: "+explicit+
            ". Unverified opposite-direction objects: "+pairs);
        return contacts;
    }

    static void init(Path game) throws Throwable {
        Path data = game.toAbsolutePath().resolve("data");
        if (!Files.isRegularFile(data.resolve("configs/xteas.json")) ||
            !Files.isDirectory(data.resolve("cache"))) throw new IOException("Missing game data");
        ServerConstants.Companion.setCONFIG_PATH(data.resolve("configs").toString() + "/");
        Cache.init(data.resolve("cache").toString());
        new XteaParser().load();
        SceneryDefinition.parse();
        maps = Cache.getIndexes()[5];
    }

    static ByteBuffer open(int x, int z, boolean scenery) throws IOException {
        String archive = (scenery ? "l" : "m") + x + "_" + z;
        int id = maps.getArchiveId(archive);
        if (id < 0) throw new IOException("Missing archive " + archive);
        byte[] data = scenery ?
            maps.getFileData(id, 0, XteaParser.Companion.getRegionXTEA(x * 256 + z)) :
            maps.getFileData(id, 0);
        if (data == null || data.length == 0) throw new IOException("No content in " + archive);
        return ByteBuffer.wrap(data);
    }

    static int index(int k, int x, int z) {
        int col = x - X0, row = z - Z0 + k * SURFACE;
        if (col < 0 || row < 0 || col >= W || row >= H) return -1;
        // The separate cavern to the east isn't connected to Taverley.
        if (k == 0 && x >= 2950 && z >= 9792) return -1;
        return col + (H - 1 - row) * W;
    }

    static int terrain(ByteBuffer b, boolean surface) {
        int flags = 0, underlay = 0, overlay = 0;
        while (true) {
            int op = b.get() & 255;
            if (op == 0) break;
            if (op == 1) { b.get(); break; }
            if (op <= 49) overlay = b.get() & 255;
            else if (op <= 81) flags = op - 49;
            else underlay = op - 81;
        }
        if (overlay == 152) return LAVA;
        if (overlay == 91 || overlay == 78 || overlay == 75 || (surface && (overlay == 37 || overlay == 112))) return WATER;
        if ((flags & 1) != 0) return underlay != 0 ? EDGE : EMPTY;
        if (underlay == 0 && overlay == 0) return EMPTY;
        if (surface) return overlay == 0 ? GRASS : PAVE;
        return overlay == 42 ? EDGE : overlay == 115 || underlay == 39 ? PAVE : FLOOR;
    }

    void readRegion(int k, int rx, int rz) throws IOException {
        // South-east of the fortress is an absent region in this revision.
        if (k == 0 && rx == 46 && rz == 151) return;
        ByteBuffer b = open(rx, rz, false);
        byte[] out = tiles[k];
        for (int x = rx * 64; x < rx * 64 + 64; x++) {
            for (int z = rz * 64; z < rz * 64 + 64; z++) {
                int at = index(k, x, z);
                int style = terrain(b, k == 1);
                if (at >= 0) out[at] = (byte)style;
            }
        }
        readLocs(open(rx, rz, true), rx, rz, (id, x, z, plane, shape, angle, definition) -> {
            if (plane != 0) return;
            int at = index(k, x, z);
            if (at < 0) return;
            String name = definition.getName();
            int mark = 0;
            if (k == 0) {
                if (id == 32015 && "Ladder".equals(name)) mark = UP;
                if (id == 9293 || id == 9294) mark = SHORTCUT;
                if (id == 2623 || id == 2407) mark = GATE;
            } else if ((id == 20987 || id == 1754) && "Ladder".equals(name)) mark = DOWN;
            if (mark > 0) marks.add(new int[]{k, x, z, mark});
            if (name != null && (name.endsWith("door") || name.endsWith("Door") || name.endsWith("Gate"))) {
                out[at] = DOOR;
            } else if (definition.getClipType() != 0 && shape != 22 && mark == 0
                    && out[at] != EMPTY && out[at] != LAVA && out[at] != WATER && out[at] != DOOR) {
                out[at] = (byte)(k == 1 ? BUILDING : ROCK);
            }
        });
    }

    interface Visitor {
        void found(int id, int x, int z, int p, int shape, int angle, SceneryDefinition definition);
    }

    static void readLocs(ByteBuffer b, int rx, int rz, Visitor visitor) throws IOException {
        int id = -1;
        while (true) {
            int delta = ByteBufferUtils.getBigSmart(b);
            if (delta == 0) return;
            if (delta < 0) throw new IOException("Invalid placement");
            id = Math.addExact(id, delta);
            SceneryDefinition definition = SceneryDefinition.forId(id);
            int pos = 0;
            while (true) {
                int step = ByteBufferUtils.getSmart(b);
                if (step == 0) break;
                pos += step - 1;
                int info = b.get() & 255;
                if (pos < 0 || pos >= 4 * 4096 || definition == null) throw new IOException("Bad location");
                visitor.found(id, rx * 64 + ((pos >> 6) & 63), rz * 64 + (pos & 63),
                    pos >> 12, info >> 2, info & 3, definition);
            }
        }
    }

    void generate(Path output) throws IOException {
        for (int k = 0; k < 2; k++)
            for (int x = X0 / 64; x <= (X0 + W - 1) / 64; x++)
                for (int z = Z0 / 64; z <= (Z0 + H - 1) / 64; z++) readRegion(k, x, z - k * 100);
        for (int k = 0; k < 2; k++) {
            int[] main = {k, 2884, 9797 - SURFACE * k, k == 0 ? UP : DOWN};
            if (marks.stream().noneMatch(m -> Arrays.equals(main, m)))
                throw new IOException("Taverley ladder missing from installed cache");
            int count = 0;
            for (byte v : tiles[k]) if (v != EMPTY) count++;
            if (count < 1000) throw new IOException("Insufficient map coverage");
            System.out.println("Taverley " + (k == 0 ? "underground" : "surface") + " classified tiles: " + count);
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(buffer)) {
            out.writeInt(0x56344D32);
            out.write(tiles[0]); out.write(tiles[1]);
            out.writeShort(marks.size());
            for (int[] m : marks) {
                out.writeByte(m[0]); out.writeShort(m[1]); out.writeShort(m[2]); out.writeByte(m[3]);
            }
            List<Connection> contacts=connections();
            out.writeShort(contacts.size());
            for (Connection c:contacts) {
                out.writeInt(c.source); out.writeInt(c.id);
                out.writeByte(c.type); out.writeByte(c.evidence); out.writeInt(c.destination);
            }
            CRC32 crc = new CRC32();
            crc.update(buffer.toByteArray());
            out.writeInt((int)crc.getValue());
        }
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, buffer.toByteArray());
        System.out.println("Taverley map markers: " + marks.size());
    }

    public static void main(String[] args) throws Throwable {
        if (args.length != 2) throw new IllegalArgumentException("Expected GAME_ROOT OUTPUT");
        init(Path.of(args[0]));
        new V4AtlasBuild().generate(Path.of(args[1]));
    }
}
