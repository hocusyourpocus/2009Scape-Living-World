import core.game.global.action.SpecialLadders;
import core.game.system.config.XteaParser;
import core.game.world.map.Location;
import core.tools.StringUtils;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import rt4.MapCoverage;

/** Inventory evidence only. Never calls a game action, starts a server, or modifies its files. */
public final class MapAudit {
    static final class Link {
        int x,z,p,id;
        String object,option;
        Link(int x,int z,int p,int id,String object,String option) {
            this.x=x;this.z=z;this.p=p;this.id=id;this.object=object;this.option=option;
        }
        String key() { return x+","+z+","+p; }
    }
    static final List<Link> links = new ArrayList<>();
    static final java.util.Map<String,Link> climbs = new HashMap<>();
    static String clean(String name) {
        if (name == null) return "";
        return name.replace(',',' ').replace('\n',' ').replace('\r',' ');
    }
    static String transit(String[] options) {
        if (options == null) return null;
        for (String option:options) {
            if (option==null) continue;
            String name = option.toLowerCase(Locale.ROOT);
            if (name.contains("climb") || name.contains("teleport") || name.contains("travel")
                    || name.contains("squeeze") || name.contains("cross") || name.contains("jump")
                    || name.contains("sail") || name.contains("dive") || name.contains("crawl")
                    || name.contains("board") || name.contains("swing") || name.contains("descend")
                    || name.contains("ascend") || name.equals("enter") || name.equals("exit")
                    || name.equals("leave") || name.equals("pass") || name.equals("pass-through")) return name;
        }
        return null;
    }
    public static void main(String[] args) throws Throwable {
        Path out=Path.of(args[1]);
        Files.createDirectories(out);
        V4AtlasBuild.init(Path.of(args[0]));
        int nativeMaps=NativeCoverage.load();
        var index=V4AtlasBuild.maps.getInformation();
        Set<Integer> hashes=new HashSet<>();
        for (int i:index.getContainersIndexes()) hashes.add(index.getContainers()[i].getNameHash());
        int terrain=0, scenes=0, fail=0, absent=0, occupied=0, terrainFail=0;
        int count=0, special=0, match=0;
        try(PrintWriter f=new PrintWriter(Files.newBufferedWriter(out.resolve("floors.csv")))) {
            f.println("region,baseX,baseZ,plane,classifiedTiles,candidates,nativeAtCentre,scenery,coverage,playVerification");
            for(int rx=0;rx<=255;rx++)for(int rz=0;rz<=255;rz++) {
                if (!hashes.contains(StringUtils.getNameHash("m"+rx+"_"+rz))) continue;
                int id=256*rx+rz;
                terrain++;
                int[] cells=new int[4], marks=new int[4];
                boolean goodTerrain=true;
                try {
                    ByteBuffer b=V4AtlasBuild.open(rx,rz,false);
                    for (int p=0;p<4;p++)for(int j=0;j<4096;j++)
                        if(V4AtlasBuild.terrain(b,false)!=0)cells[p]++;
                } catch(IOException|RuntimeException e) {
                    System.out.println("Terrain "+id+" "+e);
                    goodTerrain=false; terrainFail++;
                }
                String loc;
                boolean configured=XteaParser.Companion.getREGION_XTEA().containsKey(id);
                if (!configured) absent++;
                {
                    int start=links.size();
                    try {
                        V4AtlasBuild.readLocs(V4AtlasBuild.open(rx,rz,true),rx,rz,(object,x,z,p,shape,angle,def)->{
                            String option=transit(def.getOptions());
                            if(option==null)return;
                            Link link=new Link(x,z,p,object,clean(def.getName()),clean(option));
                            links.add(link); marks[p]++;
                        });
                        loc=configured?"read":"read with game defaults"; scenes++;
                    } catch(IOException|RuntimeException e) {
                        links.subList(start,links.size()).clear();
                        Arrays.fill(marks,0);loc="unreadable";fail++;
                    }
                }
                for(int p=0;p<4;p++) {
                    boolean nativeAtCentre=p==0&&MapCoverage.containing(rx*64+32,rz*64+32)!=null;
                    boolean taverley=p==0&&rx>=44&&rx<=46&&rz>=151&&rz<=153&&(rx!=46||rz!=151);
                    if (cells[p]>0)occupied++;
                    String status=!goodTerrain?"unreadable":cells[p]==0?"no classified terrain":
                        nativeAtCentre?"native at centre":taverley?"partial Taverley / local":"local only if loaded";
                    f.println(id+","+(rx*64)+","+(rz*64)+","+p+","+(goodTerrain?cells[p]:-1)+","+marks[p]+","+nativeAtCentre+","+loc+","+status+",not run");
                    count++;
                }
            }
        }
        for(Link l:links)if(l.option.startsWith("climb"))climbs.put(l.key(),l);
        try(PrintWriter f=new PrintWriter(Files.newBufferedWriter(out.resolve("links.csv")))) {
            f.println("x,z,plane,sceneryID,object,option,destinationX,destinationZ,destinationPlane,evidence,access,testRoute,playVerification");
            for(Link l:links) {
                Location source=Location.create(l.x,l.z,l.p);
                Location dest=SpecialLadders.getDestination(source);
                String dst=",,",evidence="unknown destination";
                if (dest!=null&&l.option.startsWith("climb")) {
                    dst=dest.getX()+","+dest.getY()+","+dest.getZ(); evidence="SpecialLadders table";special++;
                } else if(l.option.equals("climb-up")||l.option.equals("climb-down")) {
                    int dir=l.option.equals("climb-up")?1:-1;
                    Link a=climbs.get(l.x+","+l.z+","+(l.p+dir));
                    Link b=climbs.get(l.x+","+(l.z-6400*dir)+","+l.p);
                    String opposite=dir==1?"climb-down":"climb-up";
                    Link pair=a!=null&&a.option.equals(opposite)?a:b;
                    if(pair!=null&&pair.option.equals(opposite)){
                        dst=pair.key();evidence="candidate reciprocal objects only";match++;
                    }
                }
                f.println(l.key()+","+l.id+","+l.object+","+l.option+","+dst+","+evidence+",unknown,approach object and use listed option with permissions checked,not run");
            }
        }
        int explicit=0;
        try(PrintWriter f=new PrintWriter(Files.newBufferedWriter(out.resolve("server-ladders.csv")))) {
            f.println("entry,sourceX,sourceZ,sourcePlane,destinationX,destinationZ,destinationPlane,evidence,playVerification");
            var source=SpecialLadders.class.getDeclaredField("ladderLoc");
            source.setAccessible(true);
            for(SpecialLadders value:SpecialLadders.values()) {
                Location p=(Location)source.get(value);
                if(p==null) continue;
                Location d=SpecialLadders.getDestination(p);
                String landing=d==null?",,":d.getX()+","+d.getY()+","+d.getZ();
                f.println(value.name()+","+p.getX()+","+p.getY()+","+p.getZ()+","+landing+",SpecialLadders table,not run");
                explicit++;
            }
        }
        int scripted=0;
        try(ZipFile jar=new ZipFile(args[2]);PrintWriter f=new PrintWriter(Files.newBufferedWriter(out.resolve("script-review.csv")))) {
            f.println("class,scope,status");
            var entries=jar.entries();
            while(entries.hasMoreElements()){
                String name=entries.nextElement().getName();
                if ((!name.startsWith("core/game/")&&!name.startsWith("content/"))||!name.endsWith(".class")||name.contains("$"))continue;
                String s=name.toLowerCase(Locale.ROOT);
                if(s.contains("teleport")||s.contains("portal")||s.contains("instance")||s.contains("ladder")
                        ||s.contains("shortcut")||s.contains("stair")||s.contains("passage")||s.contains("dungeon")
                        ||s.contains("entrance")||s.contains("trapdoor")||s.contains("transport")) {
                    scripted++;
                    f.println(name.substring(0,name.length()-6).replace('/','.')+",class-name candidate,requires script review");
                }
            }
        }
        String summary=String.format(Locale.ROOT,
            "{\"nativeMapGroups\":%d,\"terrainRegions\":%d,\"terrainUnreadable\":%d,\"regionPlanes\":%d,\"planesWithClassifiedTiles\":%d,\"sceneryRead\":%d,\"sceneryUnreadable\":%d,\"noLocalMetadata\":%d,\"candidateObjectActions\":%d,\"serverTableMatches\":%d,\"unverifiedReciprocalPairsDirected\":%d,\"scriptReviewCandidates\":%d,\"verifiedByPlayFloors\":0,\"verifiedByPlayTransitions\":0,\"accessibleTotalsKnown\":false}",
            nativeMaps,terrain,terrainFail,count,occupied,scenes,fail,absent,links.size(),special,match,scripted);
        summary=summary.substring(0,summary.length()-1)+",\"serverLadderEntries\":"+explicit+"}";
        Files.writeString(out.resolve("coverage.json"),summary+"\n");
        System.out.println(summary);
    }
}
