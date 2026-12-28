import core.game.global.action.SpecialLadders;
import core.game.world.map.Location;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;

/** Check staged contacts against the actual installed placements and server rule table. */
public final class RouteAudit {
    static final class Contact {
        int x,z,p,id,type,source,target,rule;
        boolean placed;
    }
    static final Map<Integer,byte[]> terrain=new HashMap<>();
    static int cell(Location l) {
        int x=l.getX(),z=l.getY(),rx=x>>6,rz=z>>6;
        int region=rx*256+rz;
        byte[] tiles=terrain.get(region);
        if(tiles==null) {
            tiles=new byte[16384];
            try {
                ByteBuffer b=V4AtlasBuild.open(rx,rz,false);
                for(int i=0;i<tiles.length;i++)tiles[i]=(byte)V4AtlasBuild.terrain(b,false);
            } catch (IOException|RuntimeException error) {
                Arrays.fill(tiles,(byte)-1);
            }
            terrain.put(region,tiles);
        }
        return tiles[(l.getZ()<<12)+((x&63)<<6)+(z&63)];
    }
    static String style(int v) {
        return v<0?"unreadable":v==0?"no classified tile":"classified tile";
    }
    static long key(int source,int object) {
        return (long)source<<32 | (object & 0xffffffffL);
    }
    static String existingObject(Location p) {
        int rx=p.getX()>>6,rz=p.getY()>>6;
        List<String> found=new ArrayList<>();
        try {
            V4AtlasBuild.readLocs(V4AtlasBuild.open(rx,rz,true),rx,rz,(id,x,z,level,shape,angle,d)->{
                if(x!=p.getX()||z!=p.getY()||level!=p.getZ())return;
                String name=d.getName();
                if(name!=null&&!"null".equalsIgnoreCase(name))found.add(id+" "+name.replace(',',' '));
            });
        } catch(IOException | RuntimeException ignored){return "unreadable scenery";}
        return found.isEmpty()?"no named object at registered tile":String.join(" / ",found);
    }
    static void require(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Throwable {
        Path root=Path.of(args[0]),out=Path.of(args[1]);
        V4AtlasBuild.init(root);
        byte[] data=Files.readAllBytes(Path.of(args[2]));
        ByteBuffer b=ByteBuffer.wrap(data);
        CRC32 crc=new CRC32();crc.update(data,0,data.length-4);
        require(b.getInt()==0x56344D32 && (int)crc.getValue()==b.getInt(data.length-4),"Bad staged chart");
        b.position(4+156*192*2);
        int n=b.getShort()&65535; b.position(b.position()+6*n);
        int size=b.getShort()&65535;
        require(size*14+4==b.remaining(),"Contact count mismatch");
        Set<Integer> regions=new TreeSet<>(),planes=new TreeSet<>();
        Map<Long,Contact> records=new HashMap<>();
        Map<Integer,Contact> indexed=new HashMap<>();
        List<Contact> all=new ArrayList<>();
        for(int i=0;i<size;i++) {
            Contact c=new Contact();
            c.source=b.getInt();c.id=b.getInt();c.type=b.get()&255;c.rule=b.get()&255;c.target=b.getInt();
            c.x=(c.source>>>14)&16383;c.z=c.source&16383;c.p=c.source>>>28;
            int region=(c.x>>6)*256+(c.z>>6);
            regions.add(region);planes.add(region*4+c.p);
            records.put(key(c.source,c.id),c);indexed.put(c.source,c);all.add(c);
        }
        for(int r:regions) {
            int rx=r>>8,rz=r&255;
            V4AtlasBuild.readLocs(V4AtlasBuild.open(rx,rz,true),rx,rz,(id,x,z,p,shape,angle,def)->{
                Contact c=records.get(key(V4AtlasBuild.point(x,z,p),id));
                if(c!=null&&def.hasOptions()&&def.getOptions()!=null)c.placed=true;
            });
        }
        int confirmed=0,opposite=0,provisional=0,qualified=0,unmatched=0,classified=0,planeChange=0,far=0;
        for(Contact c:all) {
            require(records.get(key(c.source,c.id)).placed,"No actual placement at "+c.x+","+c.z);
            if(c.rule==2) {
                Location landing=SpecialLadders.getDestination(Location.create(c.x,c.z,c.p));
                require(landing!=null&&c.target==V4AtlasBuild.point(landing.getX(),landing.getY(),landing.getZ()),
                        "Server destination mismatch");
                confirmed++;
            } else if(c.rule==1) {
                provisional++;
                Contact d=indexed.get(c.target);
                if(d!=null&&d.type+c.type==3)opposite++;
            } else require(c.target==-1,"Unexpected destination on unverified route");
        }
        var src=SpecialLadders.class.getDeclaredField("ladderLoc");
        src.setAccessible(true);
        try(var routes=new PrintWriter(Files.newBufferedWriter(out.resolve("route-review.csv")))) {
            routes.println("serverEntry,sourceX,sourceZ,sourcePlane,targetX,targetZ,targetPlane,sourceTerrain,targetTerrain,sourceContact,scope,access,liveTest,sourceObjectReview");
            for(SpecialLadders l:SpecialLadders.values()) {
                Location from=(Location)src.get(l),to=SpecialLadders.getDestination(from);
                require(from!=null&&to!=null,"Missing server table endpoint");
                int source=V4AtlasBuild.point(from.getX(),from.getY(),from.getZ());
                Contact obj=indexed.get(source);
                int start=cell(from),end=cell(to);
                boolean match=obj!=null&&obj.placed&&obj.rule==2;
                if(!match)unmatched++;
                if(end>0)classified++;
                if(match&&end>0)qualified++;
                boolean vertical=from.getZ()!=to.getZ();
                boolean remote=Math.abs(from.getX()-to.getX())>104||Math.abs(from.getY()-to.getY())>104;
                if(vertical)planeChange++;
                if(remote)far++;
                routes.println(l.name()+","+from.getX()+","+from.getY()+","+from.getZ()+","+to.getX()+","+to.getY()+","+to.getZ()
                        +","+style(start)+","+style(end)+","+(match?String.valueOf(obj.id):"no matching placement")
                        +","+(vertical?"different plane":remote?"separate scene":"same scene")+",requires in-game check,not run,"
                        +(match?"matched action":existingObject(from)));
            }
        }
        System.out.println("Staged contacts checked against installed scenery: "+size+
                ". Unique object placements: "+records.size()+". Regions: "+regions.size()+". Region-plane pairs: "+planes.size());
        System.out.println("Installed server landing coordinates matched: "+confirmed+
                ". Opposite-direction objects only: "+opposite+" / "+provisional);
        System.out.println("Explicit server routes: "+SpecialLadders.values().length+
                ". Classified landing tiles: "+classified+". Matching source and classified landing: "+qualified+
                ". Unmatched source objects: "+unmatched+". Plane changes: "+planeChange+". Distant scenes: "+far);
        String summary=String.format(Locale.ROOT,
            "{\"stagedContacts\":%d,\"uniquePlacements\":%d,\"regions\":%d,\"regionPlanePairs\":%d,\"sourceAndServerLandingMatches\":%d,\"possibleOppositeObjects\":%d,\"serverTableEntries\":%d,\"classifiedLandingTiles\":%d,\"matchedSourceWithClassifiedLanding\":%d,\"unmatchedSources\":%d,\"planeChanges\":%d,\"distantScenes\":%d,\"playChecks\":0}",
            size,records.size(),regions.size(),planes.size(),confirmed,opposite,SpecialLadders.values().length,
            classified,qualified,unmatched,planeChange,far);
        Files.writeString(out.resolve("route-summary.json"),summary+"\n");
    }
}
