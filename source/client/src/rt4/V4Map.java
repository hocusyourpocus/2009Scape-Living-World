package rt4;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.zip.CRC32;

/**
 * Drawn by the world map component (1400) on the client thread. Native maps keep
 * their own renderer, script controls and overview. Custom maps are read-only.
 */
public final class V4Map {
    static final int X0 = 2816, Z0 = 9664, W = 156, H = 192;
    static final int DARK = 0x191817, GOLD = 0xe4b85f, BRASS = 0x8f7344, IVORY = 0xf9e6bc;
    static final int[] COLOURS = {DARK, 0x483d36, 0x987c5b, 0x365a6b, 0xb34b27,
        0x6b5442, 0xae956e, 0xdeb475, 0x67734a, 0x493f35};
    static final String[] TYPES = {"", "Climb up", "Climb down", "Shortcut", "Gate or door", "Passage"};
    static final int[] NATIVE_ZOOM = {37, 50, 75, 100, 200};
    static final long TIMEOUT = 420_000_000L;
    static final int NONE = 0, NATIVE = 1, TAVERLEY = 2, LOCAL = 3, UNAVAILABLE = 4;
    static final int MAX_BYTES = 240000;
    /** Evidence for a way out that was used on a running server; the chart records where it led. */
    static final int EXIT = 3;
    static int point(int x,int z,int p) { return (p<<28) | (x<<14) | z; }
    static final class Connection {
        final int source, id, type, evidence, destination;
        Connection(int source,int id,int type,int evidence,int destination) {
            this.source=source;this.id=id;this.type=type;
            this.evidence=evidence;this.destination=destination;
        }
        long key() { return ((long)source<<32) | (id&0xffffffffL); }
    }
    static HashMap<Long,Connection> links = new HashMap<>();
    static final HashSet<Integer> visited = new HashSet<>();
    static final Layer[] explored = new Layer[4];
    static List<Mark> surfaceMarks = new ArrayList<>();
    static int anchorsX, anchorsZ;
    static boolean anchored;
    static final class Mark {
        final int x, z, type;
        final Connection link;
        Mark(int x, int z, int type) { this(x,z,type,null); }
        Mark(int x,int z,int type,Connection link) {
            this.x=x;this.z=z;this.type=type;this.link=link;
        }
        String caption() {
            if (link==null || link.evidence!=2 || !visited.contains(link.destination)) return TYPES[type];
            int p=link.destination>>>28;
            return TYPES[type] + " / visited floor " + p;
        }
    }
    static final class Layer {
        final int x, z, w, h;
        final List<Mark> marks = new ArrayList<>();
        final SoftwareSprite image;
        GlSprite texture;
        int context;
        boolean remembered;
        boolean whole;
        Layer(int x, int z, int w, int h) {
            this.x = x; this.z = z; this.w = w; this.h = h;
            image = new SoftwareSprite(w, h);
        }
        Sprite sprite() {
            if (!GlRenderer.enabled) return image;
            if (texture == null || context != GlCleaner.contextId) {
                texture = new GlSprite(image);
                context = GlCleaner.contextId;
            }
            return texture;
        }
        boolean covers(int wx, int wz) {
            return wx >= x && wx < x + w && wz >= z && wz < z + h
                && image.pixels[(z + h - 1 - wz) * w + wx - x] != DARK;
        }
    }

    static Layer[] atlas;
    static boolean tried;
    static Layer local;
    static int left, top, width, height, cx, cz, scale, px, pz, plane, floor, mode;
    static int baseX, baseZ, nativeZoom;
    // Exact on-map landing for the closest visible, server-recorded exit.
    // This is a temporary preview anchor, never a guessed 6400-tile offset.
    static int surfaceX=-1, surfaceZ=-1, previewScale=4;
    static boolean browsingSurface, follow, instance;
    static Object scene, minimap;
    static Map surfaceFailed;
    static long frame;
    static int layout;
    private V4Map() {}

    public static void reset() {
        clearView();
        V4Dungeons.reset();
        forgetExploration();
        scale = 0; nativeZoom = 0;
        // Generated data is immutable. Release any textures owned by the last GL context.
        if (atlas != null) for (Layer layer : atlas) layer.texture = null;
    }

    static void forgetExploration() {
        Arrays.fill(explored,null);
        surfaceX=surfaceZ=-1;browsingSurface=false;
        anchored=false;
        visited.clear();
        surfaceMarks.clear();
    }

    static void clearView() {
        frame = 0; mode = NONE; local = null; scene = null; minimap = null;
        surfaceX=surfaceZ=-1;
        surfaceMarks.clear();
        browsingSurface = false; follow = true; layout = 0;
    }

    static Layer[] parse(byte[] data) throws IOException {
        if (data.length < W * H * 2 + 10 || data.length > MAX_BYTES) throw new IOException("Map size");
        CRC32 crc = new CRC32();
        crc.update(data, 0, data.length - 4);
        ByteBuffer b = ByteBuffer.wrap(data);
        int format=b.getInt();
        if ((format != 0x56344D31 && format != 0x56344D32) || b.getInt(data.length - 4) != (int)crc.getValue())
            throw new IOException("Map version or checksum");
        Layer[] result = {new Layer(X0, Z0, W, H), new Layer(X0, Z0 - 6400, W, H)};
        for (Layer layer : result) {
            for (int i = 0; i < W * H; i++) {
                int style = b.get() & 255;
                if (style >= COLOURS.length) throw new IOException("Map style");
                layer.image.pixels[i] = COLOURS[style];
            }
        }
        int count = b.getShort() & 65535;
        if (count * 6 + 4 > b.remaining() || count>128) throw new IOException("Marker count");
        for (int i = 0; i < count; i++) {
            int k = b.get() & 255, x = b.getShort() & 65535, z = b.getShort() & 65535, t = b.get() & 255;
            if (k > 1 || x < X0 || x >= X0 + W || z < Z0 - 6400 * k || z >= Z0 + H - 6400 * k
                    || t == 0 || t >= TYPES.length) throw new IOException("Map marker");
            result[k].marks.add(new Mark(x, z, t));
        }
        HashMap<Long,Connection> next=new HashMap<>();
        if (format==0x56344D32) {
            if(b.remaining()<6) throw new IOException("Missing map connections");
            int n=b.getShort()&65535;
            if(n>12000 || b.remaining()!=n*14+4)throw new IOException("Connection count");
            for(int i=0;i<n;i++) {
                int source=b.getInt(),id=b.getInt(),type=b.get()&255,evidence=b.get()&255,dest=b.getInt();
                if(source<0 || source>=1<<30 || id<0 || type==0 || type>=TYPES.length || evidence>2 ||
                        dest < -1 || dest>=1<<30 || (dest==-1)!=(evidence==0))
                    throw new IOException("Bad map connection");
                Connection c=new Connection(source,id,type,evidence,dest);
                next.put(c.key(),c);
            }
        }
        if(b.remaining()!=4) throw new IOException("Map length");
        links=next;
        return result;
    }

    static void loadAtlas() {
        if (!tried) {
            tried = true;
            try (InputStream stream = V4Map.class.getResourceAsStream("/rt4/v4-atlas.bin")) {
                if (stream != null) atlas = parse(stream.readNBytes(MAX_BYTES+1));
            } catch (IOException | RuntimeException ex) { atlas = null; links.clear(); }
        }
    }

    static boolean taverley(int x, int z, int p) {
        if (p != 0 || x < X0 || x >= X0 + W || z < Z0 || z >= Z0 + H) return false;
        loadAtlas();
        return atlas != null && atlas[0].covers(x, z);
    }

    static int kind(JagString[] ops) {
        if (ops == null) return 0;
        for (JagString op : ops) {
            if (op == null) continue;
            String s = op.toString().toLowerCase(Locale.ROOT);
            if (s.equals("climb-up") || s.equals("climb-out") || s.equals("ascend")) return 1;
            if (s.equals("climb-down") || s.equals("descend")) return 2;
            if (s.contains("squeeze") || s.contains("crawl") || s.contains("jump")
                    || s.equals("cross") || s.equals("swing")) return 3;
            if (s.equals("enter") || s.equals("exit") || s.equals("climb")
                    || s.equals("leave") || s.equals("pass") || s.equals("pass-through")) return 5;
        }
        return 0;
    }

    static void mark(Layer layer, long key, int x, int z, int p) {
        if (key == 0 || layer.marks.size() >= 192) return;
        int id=(int)(key>>>32)&0x7fffffff;
        int wx=layer.x+x,wz=layer.z+z;
        Connection c=instance?null:links.get(((long)point(wx,wz,p)<<32)|id);
        LocType d = LocTypeList.get(id);
        if (d == null) return;
        int t = kind(d.ops);
        if(c!=null && c.type!=t) c=null;
        if(t<=0)return;
        // Several objects may share a tile. Prefer a known destination over
        // a generic option, and never stack identical symbols.
        for(int i=layer.marks.size()-1;i>=0;i--){
            Mark old=layer.marks.get(i);
            if(old.x!=wx || old.z!=wz)break;
            if(old.type==t){
                if(c!=null && (old.link==null || old.link.evidence<c.evidence))
                    layer.marks.set(i,new Mark(wx,wz,t,c));
                return;
            }
        }
        layer.marks.add(new Mark(wx,wz,t,c));
    }

    static void markSlot(Layer layer,long key,int x,int z,int p,boolean open) {
        if(key==0)return;
        if(open){
            // A ladder hole may have no floor primitive. Keep that tile blank.
            // Only a registered, visible source next to real terrain gets a pin.
            if(instance)return;
            int id=(int)(key>>>32)&0x7fffffff;
            Connection c=links.get(((long)point(layer.x+x,layer.z+z,p)<<32)|id);
            if(c==null || c.evidence!=2)return;
            boolean adjacent=false;
            for(int i=x-1;i<=x+1&&!adjacent;i++)for(int j=z-1;j<=z+1;j++){
                Tile a=SceneGraph.tiles[p][i][j];
                if(a!=null && (SceneGraph.renderFlags[p][i][j]&24)==0 && (a.plainTile!=null || a.shapedTile!=null)){
                    adjacent=true;break;
                }
            }
            if(!adjacent)return;
        }
        mark(layer,key,x,z,p);
    }
    static void collect(Layer layer,int p,int x,int z,boolean open) {
        Tile tile=SceneGraph.tiles[p][x][z];
        if(tile.sceneryLen>0)markSlot(layer,SceneGraph.getSceneryKey(p,x,z),x,z,p,open);
        if(tile.wall!=null)markSlot(layer,SceneGraph.getWallKey(p,x,z),x,z,p,open);
        if(tile.wallDecor!=null)markSlot(layer,SceneGraph.getWallDecorKey(p,x,z),x,z,p,open);
        if(tile.groundDecor!=null)markSlot(layer,SceneGraph.getGroundDecorKey(p,x,z),x,z,p,open);
    }

    /** Use the client's real minimap tile colours and visibility mask. No entity or item scan. */
    static Layer readScene(int p) {
        if (SceneGraph.tiles == null || p < 0 || p >= SceneGraph.tiles.length || SceneGraph.tiles[p] == null) return null;
        Layer layer = new Layer(Camera.originX, Camera.originZ, 104, 104);
        Arrays.fill(layer.image.pixels, DARK);
        int[] block = new int[512 * 4];
        int drawn = 0;
        for (int z = 1; z <= 102; z++) for (int x = 1; x <= 102; x++) {
            if ((SceneGraph.renderFlags[p][x][z] & 0x18) != 0 || SceneGraph.tiles[p][x][z] == null) continue;
            block[513] = block[0] = block[1539] = 0;
            MiniMap.renderTile(block, 0, p, x, z);
            int colour = block[513] != 0 ? block[513] : block[0] != 0 ? block[0] : block[1539];
            // Some loaded upper floors have geometry but a zero minimap colour.
            // Require an actual floor primitive. A placeholder tile is not a floor.
            if (colour == 0) {
                Tile tile = SceneGraph.tiles[p][x][z];
                if (tile.plainTile == null && tile.shapedTile == null) {
                    collect(layer,p,x,z,true);
                    continue;
                }
                colour = 0x82765b;
            }
            long wall = SceneGraph.getWallKey(p, x, z);
            layer.image.pixels[x + (103 - z) * 104] = wall != 0 ? 0x483c34 : colour;
            drawn++;
            collect(layer,p,x,z,false);
        }
        return drawn > 0 ? layer : null;
    }

    /** Merge only overlapping, previously drawn static scenes. A rebuild is
     * authoritative for the whole overlap, including newly hidden tiles.
     * The four buffers are bounded to 384 by 384 tiles each and never saved. */
    static Layer merge(Layer old,Layer fresh) {
        if(old==null || fresh==null) return fresh;
        int minX=Math.min(old.x,fresh.x), minZ=Math.min(old.z,fresh.z);
        int maxX=Math.max(old.x+old.w,fresh.x+fresh.w), maxZ=Math.max(old.z+old.h,fresh.z+fresh.h);
        if(maxX-minX>384 || maxZ-minZ>384 || maxX-minX>=old.w+fresh.w || maxZ-minZ>=old.h+fresh.h)
            return fresh;
        if(minX==fresh.x && minZ==fresh.z && maxX==fresh.x+fresh.w && maxZ==fresh.z+fresh.h)
            return fresh;
        Layer out=new Layer(minX,minZ,maxX-minX,maxZ-minZ);
        Arrays.fill(out.image.pixels,DARK);
        for(Layer layer:new Layer[]{old,fresh}) {
            int offset=(maxZ-layer.z-layer.h)*out.w+layer.x-minX;
            for(int row=0;row<layer.h;row++)
                System.arraycopy(layer.image.pixels,row*layer.w,out.image.pixels,offset+row*out.w,layer.w);
        }
        out.marks.addAll(fresh.marks);
        for(Mark m:old.marks) {
            if(m.x>=fresh.x && m.z>=fresh.z && m.x<fresh.x+fresh.w && m.z<fresh.z+fresh.h) continue;
            if(out.marks.size()>=512) break;
            out.marks.add(m);
        }
        return out;
    }

    static Layer readLocal(int p) {
        Layer fresh=readScene(p);
        if(instance) return fresh;
        if(fresh==null) {
            Layer old=explored[p];
            if (p==plane || old==null || SceneGraph.tiles==null || p>=SceneGraph.tiles.length) {
                explored[p]=null; return null;
            }
            // Single-level SD scenes discard the other floors when climbing.
            // Preview only geometry that this character already viewed, clipped to
            // this static scene. No live pins, hidden tiles or player dot.
            Layer seen=new Layer(Camera.originX,Camera.originZ,104,104);
            Arrays.fill(seen.image.pixels,DARK);
            boolean any=false;
            for(int x=1;x<103;x++)for(int z=1;z<103;z++) {
                int wx=seen.x+x, wz=seen.z+z;
                if((SceneGraph.renderFlags[p][x][z]&24)!=0 || !old.covers(wx,wz)) continue;
                seen.image.pixels[x+(103-z)*104]=old.image.pixels[wx-old.x+(old.z+old.h-1-wz)*old.w];
                any=true;
            }
            seen.remembered=true;
            return any?seen:null;
        }
        if(p!=plane) return fresh; // Preview layers do not count as exploration.
        return explored[p]=merge(explored[p],fresh);
    }

    /** Only offer markers backed by the visible, currently loaded object. */
    static void refreshSurfaceMarks() {
        surfaceMarks.clear();
        if(instance || SceneGraph.tiles==null || SceneGraph.tiles.length==0 || SceneGraph.tiles[0]==null) return;
        for(Connection c:links.values()) {
            if(c.source>>>28!=0 || c.type!=2 || c.destination<0 || (c.destination&16383)<6400)continue;
            int x=(c.source>>>14)&16383,z=c.source&16383;
            int lx=x-baseX,lz=z-baseZ;
            if(lx<=0 || lx>102 || lz<=0 || lz>102 || (SceneGraph.renderFlags[0][lx][lz]&24)!=0
                    || SceneGraph.tiles[0][lx][lz]==null || (x==2884 && z==3397)) continue;
            if(!matches(SceneGraph.getSceneryKey(0,lx,lz),c.id)
               && !matches(SceneGraph.getWallKey(0,lx,lz),c.id)
               && !matches(SceneGraph.getWallDecorKey(0,lx,lz),c.id)
               && !matches(SceneGraph.getGroundDecorKey(0,lx,lz),c.id))continue;
            surfaceMarks.add(new Mark(x,z,c.type,c));
        }
    }

    static boolean matches(long key,int id){return key!=0 && ((int)(key>>>32)&0x7fffffff)==id;}

    // The engine can recycle the outer tile array on a house rebuild. Check visible
    // tile identities and hidden flags each frame for dynamic scenes.
    static int dynamicLayout(int p) {
        if (SceneGraph.tiles == null || p < 0 || p >= SceneGraph.tiles.length) return 0;
        int hash = 1;
        for (int x = 1; x <= 102; x++) for (int z = 1; z <= 102; z++) {
            Tile tile=SceneGraph.tiles[p][x][z];
            hash = 31 * hash + System.identityHashCode(tile) + SceneGraph.renderFlags[p][x][z];
            if(tile==null)continue;
            // Doors and ladders can change in place while the map is open.
            if(tile.wall!=null)hash=31*hash+Long.hashCode(tile.wall.key);
            if(tile.wallDecor!=null)hash=31*hash+Long.hashCode(tile.wallDecor.key);
            if(tile.groundDecor!=null)hash=31*hash+Long.hashCode(tile.groundDecor.key);
            if(tile.sceneryLen>0)hash=31*hash+Long.hashCode(SceneGraph.getSceneryKey(p,x,z));
        }
        return hash;
    }

    static boolean inside(int x, int y) {
        return frame != 0 && System.nanoTime() - frame < TIMEOUT && x >= left && y >= top
            && x < left + width && y < top + height;
    }

    /**
     * Interface 755 draws its native player pins, filters, overview, zoom and legend
     * as siblings over the map. Suppress these only over a custom chart. Preserve
     * 755:3 (Close), 755:4 (the map) and all unrelated visibility decisions.
     */
    public static boolean hidden(Component component) {
        if (component != null && (component.id >>> 16) == 755 && mode != NONE && mode != NATIVE
                && frame != 0 && System.nanoTime() - frame < TIMEOUT) {
            switch (component.id & 65535) {
                case 5: case 15: case 25: case 26: case 27: return true;
                default: break;
            }
        }
        return InterfaceList.method947(component);
    }

    static int stored(String name, int fallback, int min, int max) {
        try {
            int v = Integer.parseInt(V4.pref(name, String.valueOf(fallback)));
            return v < min || v > max ? fallback : v;
        } catch (NumberFormatException e) { return fallback; }
    }

    static void zoom(int direction) {
        if(mode==LOCAL && browsingSurface){
            previewScale=bound(previewScale+direction,2,8);
            return;
        }
        if (mode == NATIVE) {
            int idx = Arrays.binarySearch(NATIVE_ZOOM, WorldMap.getTargetZoom());
            if (idx >= 0) WorldMap.setTargetZoom(NATIVE_ZOOM[bound(idx + direction, 0, NATIVE_ZOOM.length - 1)]);
        } else if (mode == TAVERLEY || mode == LOCAL) {
            int next = bound(scale + direction, 1, 10);
            if (next != scale) { scale = next; V4.put("map.localZoom", String.valueOf(scale)); }
        }
    }

    public static boolean wheel(int x, int y, int rotation) {
        if (!inside(x, y)) return false;
        zoom(-Integer.signum(rotation));
        return true;
    }

    static Layer current() {
        return mode == TAVERLEY && atlas != null ? atlas[browsingSurface ? 1 : 0] : local;
    }

    static int midX() { return left + width / 2; }
    static int midY() { return top + height / 2; }
    static int sx(int x) { return midX() + (x - cx) * scale; }
    static int sy(int z) { return midY() - (z - cz) * scale; }
    static int bound(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    static void centre() {
        browsingSurface = false; floor = plane; cx = px; cz = pz; follow = true;
    }

    static int buttonWidth(int id) {
        switch (id) {
            case 2: return 62;
            case 3: return mode == TAVERLEY ? 72 : 27;
            case 5: return 72;
            default: return 27;
        }
    }

    static int controls() {
        if (mode == TAVERLEY) return 4;
        return mode == LOCAL && !instance ? (surfaceX>=0 && floor==plane ? 6 : 5) : 3;
    }

    static int buttonX(int id) {
        int x = left + 8;
        for (int i = 0; i < id; i++) x += buttonWidth(i) + 3;
        return x;
    }

    static int buttonAt(int x, int y) {
        if (y < top + 7 || y >= top + 28) return -1;
        for (int i = 0; i < controls(); i++) if (x >= buttonX(i) && x < buttonX(i) + buttonWidth(i)) return i;
        return -1;
    }

    // The native Close button (755:3) is a sibling of the map panel (755:2).
    // Its 16px icon can overlap the map hit box in fixed and resizable layouts.
    static boolean closeAt(int x, int y) {
        Component[][] groups = InterfaceList.components;
        if (groups != null && groups.length > 755 && groups[755] != null && groups[755].length > 4) {
            Component panel = groups[755][2], close = groups[755][3], chart = groups[755][4];
            if (panel != null && close != null && chart != null && close.width > 0 && close.height > 0) {
                int x0 = left - chart.x - panel.x + close.x;
                int y0 = top - chart.y - panel.y + close.y;
                return x >= x0 && x < x0 + close.width && y >= y0 && y < y0 + close.height;
            }
        }
        return x >= left + width - 30 && y < top + 30;
    }

    public static boolean click(int x, int y, int button) {
        if (!inside(x, y) || mode == NATIVE || closeAt(x, y)) return false;
        if (mode == UNAVAILABLE || button == 0) return true;
        if (button == 2) {
            if (floor != plane) local = null;
            centre();
            return true;
        }
        if (button != 1) return true;
        int id = buttonAt(x, y);
        if (id == 0 || id == 1) zoom(id == 0 ? -1 : 1);
        else if (id == 2) {
            if (floor != plane) local = null;
            centre();
        } else if (id == 3 && mode == TAVERLEY) {
            if (browsingSurface) centre();
            else { browsingSurface = true; follow = false; cx = 2884; cz = 3397; }
        } else if (id==5 && mode==LOCAL && !instance && surfaceX>=0){
            if(browsingSurface)centre();
            else {browsingSurface=true;follow=false;cx=surfaceX;cz=surfaceZ;previewScale=4;}
        } else if (id == 3 || id == 4) {
            if(browsingSurface)centre();
            int next = bound(floor + (id == 3 ? -1 : 1), 0, 3);
            if (floor != next) { local = null;surfaceX=surfaceZ=-1;floor = next; follow = floor == plane; }
        } else if (y >= top + 33 && y < top + height - 22 && current() != null) {
            if(mode==LOCAL && browsingSurface){
                int targetX=cx+Math.round((x-midX())/(float)previewScale);
                int targetZ=cz-Math.round((y-midY())/(float)previewScale);
                if(WorldMap.currentMap!=null && MapCoverage.containing(targetX,targetZ)==WorldMap.currentMap){
                    cx=targetX;cz=targetZ;
                }
                return true;
            }
            Layer view = current();
            cx = bound(cx + Math.round((x - midX()) / (float)scale), view.x, view.x + view.w - 1);
            cz = bound(cz - Math.round((y - midY()) / (float)scale), view.z, view.z + view.h - 1);
            follow = false;
        }
        return true;
    }

    // The RT4 callback passes height before width.
    public static void draw(int x, int y, int h, int w) {
        if (w < 1 || h < 1 || w > 8192 || h > 8192 || (long)w * h > 16777216L) { clearView(); return; }
        left = x; top = y; height = h; width = w;
        long now = System.nanoTime();
        if (now - frame > TIMEOUT) clearView();
        frame = now;
        try {
            render();
        } catch (RuntimeException failure) {
            // A late or invalid map must never remove the game interface or retain a stale location.
            local = null; scene = null; mode = UNAVAILABLE; forgetExploration();
            try { unavailable("Map unavailable"); } catch (RuntimeException ignored) {}
        }
    }

    static void render() {
        if (PlayerList.self == null || MiniMap.state == 2 || MiniMap.state == 5) {
            mode = UNAVAILABLE; local = null; scene = null; forgetExploration();
            unavailable("Map unavailable"); return;
        }
        int newPlane = Player.plane;
        int newX = Camera.originX + (PlayerList.self.xFine >> 7);
        int newZ = Camera.originZ + (PlayerList.self.zFine >> 7);
        if (newPlane < 0 || newPlane > 3 || newX < 0 || newZ < 0 || newX >= 16384 || newZ >= 16384) {
            mode = UNAVAILABLE; local = null; forgetExploration(); unavailable("Map unavailable"); return;
        }
        boolean dynamic = SceneGraph.dynamicMapRegion;
        if (!dynamic) loadAtlas();
        Map nativeMap = dynamic || newPlane != 0 ? null : MapCoverage.containing(newX, newZ);
        int next = nativeMap != null && WorldMap.currentMap != null ? NATIVE
            : !dynamic && taverley(newX, newZ, newPlane) ? TAVERLEY : LOCAL;
        int inspect=next==LOCAL&&mode==LOCAL&&!dynamic&&newPlane==plane?floor:newPlane;
        int hash = next==LOCAL || next==NATIVE ? dynamicLayout(inspect) : 0;
        boolean rebuilt = baseX != Camera.originX || baseZ != Camera.originZ || scene != SceneGraph.tiles
                || minimap != MiniMap.sprite || layout != hash;
        boolean change = next != mode || plane != newPlane || instance != dynamic
                || Math.abs(px - newX) > 16 || Math.abs(pz - newZ) > 16 || (dynamic && rebuilt);
        boolean emerged = next == NATIVE && mode == LOCAL;
        px = newX; pz = newZ; plane = newPlane; mode = next;
        if(dynamic) {
            if(anchored || !visited.isEmpty()) forgetExploration();
        } else {
            if(anchored && (Math.abs(px-anchorsX)>=96 || Math.abs(pz-anchorsZ)>=96)) Arrays.fill(explored,null);
            anchored=true; anchorsX=px; anchorsZ=pz;
            if(visited.size()>=1024) visited.clear();
            visited.add(point(px,pz,plane));
        }
        if (change || rebuilt) {local = null;surfaceX=surfaceZ=-1;}
        if (change) centre();
        if (follow) { cx = px; cz = pz; }
        instance = dynamic; layout = hash; baseX = Camera.originX; baseZ = Camera.originZ;
        scene = SceneGraph.tiles; minimap = MiniMap.sprite;
        if (mode == NATIVE) {
            if(change || rebuilt) refreshSurfaceMarks();
            if(emerged && WorldMap.loadPercentage==100) {
                // The surface was loaded for an exit preview while underground.
                WorldMap.anInt435=px-WorldMap.originX;
                WorldMap.anInt919=WorldMap.originZ+WorldMap.length-pz-1;
            }
            WorldMap.method2225(left, top, height, width);
            if (WorldMap.loadPercentage == 100 && WorldMapSafety.allow(width, height)) {
                int z = WorldMap.getTargetZoom();
                if (change || nativeZoom == 0) {
                    int saved = stored("map.zoom", z, 37, 200);
                    if (Arrays.binarySearch(NATIVE_ZOOM, saved) >= 0 && saved != z) WorldMap.setTargetZoom(saved);
                    nativeZoom = WorldMap.getTargetZoom();
                } else if (z != nativeZoom) { nativeZoom = z; V4.put("map.zoom", String.valueOf(z)); }
                if (nativeMap == WorldMap.currentMap && WorldMap.zoom > 0) {
                    nativePoint(2884, 3397, "Taverley Dungeon");
                    nativePoint(2842, 3424, "Dungeon ladder");
                    for(Mark m:surfaceMarks) nativePoint(m.x,m.z,m.caption());
                    int mx = nativeX(px), my = nativeY(pz);
                    if (visible(mx, my)) player(mx, my);
                }
            }
            return;
        }
        if (scale == 0) scale = stored("map.localZoom", 3, 1, 10);
        if (mode == LOCAL) {
            if(!instance) {
                Layer area=V4Dungeons.view(px,pz,plane,floor);
                if(area!=null) local=area;
                else if(local!=null && local.whole) local=null;
            }
            if(local==null) local=readLocal(floor);
            if(local!=null && local.whole) {
                loadSurface();
                if(!browsingSurface) surfaceX=surfaceZ=-1; // Follow the nearest exit.
            }
            if(!instance && local!=null && floor==plane && surfaceX<0
                    && WorldMap.currentMap!=null && WorldMap.loadPercentage==100)
                findSurfaceExit(local);
            if(browsingSurface && (instance || surfaceX<0 || WorldMap.loadPercentage!=100 ||
                    WorldMap.currentMap==null || MapCoverage.containing(surfaceX,surfaceZ)!=WorldMap.currentMap))centre();
        }
        paint(current());
    }

    /** Load the surface in the usual small steps so an exit can be previewed. */
    static void loadSurface() {
        if(WorldMap.currentMap==null || WorldMap.loadPercentage>=100 || surfaceFailed==WorldMap.currentMap)return;
        try { WorldMap.load(); }
        catch(RuntimeException bad) { surfaceFailed=WorldMap.currentMap; }
    }

    /** Link a live, confirmed exit to its actual server landing. Never infer a
     * destination from a nearby ladder, a differently numbered floor or a name. */
    static void findSurfaceExit(Layer layer) {
        int best=Integer.MAX_VALUE;
        for(Mark m:layer.marks){
            Connection c=m.link;
            if(c==null || (c.evidence!=2 && c.evidence!=EXIT) || c.destination>>>28!=0 || (c.source>>>28)!=plane)continue;
            if(!layer.whole && (m.x<=baseX || m.z<=baseZ || m.x>baseX+102 || m.z>baseZ+102))continue;
            int x=(c.destination>>>14)&16383,z=c.destination&16383;
            if(Math.abs(m.x-x)<104 && Math.abs(m.z-z)<104)continue;
            if(MapCoverage.containing(x,z)!=WorldMap.currentMap)continue;
            int dx=px-m.x,dz=pz-m.z,dist=dx*dx+dz*dz;
            if(dist<best){best=dist;surfaceX=x;surfaceZ=z;}
        }
    }

    /** Preview the installed native surface without moving its own zoom or centre. */
    static void paintExit() {
        int oldX=WorldMap.anInt435,oldZ=WorldMap.anInt919;
        float oldScale=WorldMap.zoom;
        try {
            WorldMap.anInt435=cx-WorldMap.originX;
            WorldMap.anInt919=WorldMap.originZ+WorldMap.length-cz-1;
            WorldMap.zoom=previewScale*2f;
            WorldMap.method2225(left,top,height,width);
            clip();
            if(WorldMapSafety.allow(width,height))nativePoint(surfaceX,surfaceZ,"Exit to surface");
        } finally {
            WorldMap.anInt435=oldX;WorldMap.anInt919=oldZ;WorldMap.zoom=oldScale;
        }
    }

    static int nativeX(int x) {
        return midX() + Math.round((x - WorldMap.originX - WorldMap.anInt435 + .5f) * WorldMap.zoom / 2f);
    }
    static int nativeY(int z) {
        return midY() + Math.round((WorldMap.originZ + WorldMap.length - z - 1 - WorldMap.anInt919 + .5f) * WorldMap.zoom / 2f);
    }
    static void nativePoint(int x, int z, String name) {
        int mx = nativeX(x), my = nativeY(z);
        if (!visible(mx, my)) return;
        pin(mx, my, 2);
        if (near(mx, my)) hint(mx, my, name);
    }
    static boolean visible(int x, int y) {
        return x >= left + 6 && x < left + width - 6 && y >= top + 6 && y < top + height - 6;
    }
    static boolean near(int x, int y) {
        return Math.abs(Mouse.lastMouseX - x) < 8 && Math.abs(Mouse.lastMouseY - y) < 8;
    }
    static void box(int x, int y, int w, int h, int colour) {
        if (GlRenderer.enabled) GlRaster.fillRect(x, y, w, h, colour);
        else SoftwareRaster.fillRect(x, y, w, h, colour);
    }
    static void border(int x, int y, int w, int h, int colour) {
        if (GlRenderer.enabled) GlRaster.drawRect(x, y, w, h, colour);
        else SoftwareRaster.drawRect(x, y, w, h, colour);
    }
    static void clip() {
        if (GlRenderer.enabled) GlRaster.setClip(left, top, left + width, top + height);
        else SoftwareRaster.setClip(left, top, left + width, top + height);
    }
    static void text(String s, int x, int y, int colour) {
        if (Fonts.b12Full != null) Fonts.b12Full.renderCenter(JagString.of(s), x, y, colour, 0);
    }
    static void unavailable(String s) {
        clip();
        box(left, top, width, height, DARK);
        text(s, midX(), midY(), GOLD);
    }
    static void pin(int x, int y, int t) {
        int c = t == 3 ? 0x95d694 : t == 4 ? 0xd89860 : GOLD;
        box(x - 4, y - 5, 9, 11, 0x211809);
        if (t == 1 || t == 2) {
            box(x - 3, y - 4, 1, 9, c);
            box(x + 3, y - 4, 1, 9, c);
            for (int j = -3; j <= 3; j += 3) box(x - 2, y + j, 5, 1, c);
        } else {
            border(x - 3, y - 3, 7, 7, c);
            box(x - 1, y - 1, 3, 3, c);
        }
    }
    static void player(int x, int y) {
        for (int i = -5; i <= 5; i++) {
            int r = 5 - Math.abs(i);
            box(x - r, y + i, r * 2 + 1, 1, 0x153031);
            if (r > 0) box(x - r + 1, y + i, r * 2 - 1, 1, 0x78ece1);
        }
        box(x - 1, y - 1, 3, 3, 0xffffff);
    }
    static void hint(int x, int y, String s) {
        if (Fonts.b12Full == null) return;
        int half = Fonts.b12Full.getStringWidth(JagString.of(s)) / 2 + 6;
        int mx = bound(x, left + half, left + width - half);
        int my = y < top + 58 ? y + 24 : y - 12;
        box(mx - half, my - 14, half * 2, 18, 0x201a13);
        border(mx - half, my - 14, half * 2, 18, BRASS);
        text(s, mx, my, GOLD);
    }

    static void paint(Layer layer) {
        clip();
        box(left, top, width, height, DARK);
        Mark selected = null;
        boolean preview=mode==LOCAL && browsingSurface;
        if(preview)paintExit();
        else if (layer == null) text("Local area - no terrain on this floor", midX(), midY(), GOLD);
        else {
            layer.sprite().renderResized(sx(layer.x) - scale / 2, sy(layer.z + layer.h - 1) - scale / 2,
                layer.w * scale, layer.h * scale);
            for (Mark mark : layer.marks) {
                int x = sx(mark.x), y = sy(mark.z);
                if (!visible(x, y)) continue;
                pin(x, y, mark.type);
                if (near(x, y)) selected = mark;
            }
            if (!browsingSurface && floor == plane && visible(sx(px), sy(pz))) player(sx(px), sy(pz));
        }
        box(left, top, width, 34, 0x2f291f);
        box(left, top + 33, width, 1, BRASS);
        String[] labels = {"-", "+", "Centre", mode == TAVERLEY ? (browsingSurface ? "Dungeon" : "Surface") : "F-", "F+",preview?"Return":"Surface"};
        for (int i = 0; i < controls(); i++) {
            int x = buttonX(i), w = buttonWidth(i);
            box(x, top + 7, w, 21, i == buttonAt(Mouse.lastMouseX, Mouse.lastMouseY) ? 0x695033 : 0x493b2a);
            border(x, top + 7, w, 21, BRASS);
            text(labels[i], x + w / 2, top + 22, GOLD);
        }
        String place = layer!=null && layer.whole ? V4Dungeons.name(px,pz) : null;
        String title = mode == TAVERLEY ? (browsingSurface ? "Taverley - surface" : "Taverley Dungeon - floor 0")
            : preview ? "Surface exit" : (place!=null ? place : instance ? "Local area - instance" : surfaceX>=0 ? "Dungeon map" : layer!=null && layer.whole ? "Area map" : "Local area") + " - floor " + floor;
        if (width > 390) text(title, (buttonX(controls()) + left + width) / 2, top + 22, IVORY);
        int line = top + height - 22;
        box(left, line, width, 22, 0x2f291f); box(left, line, width, 1, BRASS);
        String footer = width <= 390 ? title : (preview ? "Surface exit" : mode == TAVERLEY ? "Local area" :
            layer!=null && layer.whole ? "Whole area" :
            layer!=null && layer.remembered ? "Previously seen" :
            layer!=null && (layer.w>104 || layer.h>104) ? "Explored tiles" : "Loaded tiles only")
            + "   /   Click to pan   /   Scroll to zoom   /   Right-click to centre";
        if (Fonts.p11Full != null) Fonts.p11Full.renderCenter(JagString.of(footer), midX(), line + 15, IVORY, 0);
        if (selected != null) hint(sx(selected.x), sy(selected.z), selected.caption());
    }
}
