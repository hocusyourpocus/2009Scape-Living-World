import core.cache.Cache;
import rt4.CandidateScenes;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import core.game.global.action.SpecialLadders;
import core.game.world.map.Location;
public final class CandidateMapSweep {
    static final class Placement {
        int x,z,p,id,shape,angle;
        String action;
        Placement(int id,int x,int z,int p,int shape,int angle,String option){
            this.id=id;this.x=x;this.z=z;this.p=p;this.shape=shape;this.angle=angle;this.action=option;
        }
    }
    static final List<Placement> placements=new ArrayList<>();
    static String terrainState,sceneryState;
    static int unreadableTerrain,unreadableScenery;
    static void load(int region) {
        int rx=region>>>8,rz=region&255;
        placements.clear();terrainState="read"; sceneryState="read";
        try {CandidateScenes.load(rx,rz,V4AtlasBuild.open(rx,rz,false).array());}
        catch (IOException|RuntimeException e) {
            terrainState=e.getClass().getSimpleName();
            unreadableTerrain++;
            CandidateScenes.load(rx,rz,null);
        }
        try {
            V4AtlasBuild.readLocs(V4AtlasBuild.open(rx,rz,true),rx,rz,(id,x,z,p,shape,angle,d)->{
                if(shape>3&&shape<9||shape>=22){
                    String action=MapAudit.transit(d.getOptions());
                    if(action!=null)placements.add(new Placement(id,x,z,p,shape,angle,action));
                    return;
                }
                if(shape<=3 || d.hasOptions() || MapAudit.transit(d.getOptions())!=null)
                    placements.add(new Placement(id,x,z,p,shape,angle,MapAudit.transit(d.getOptions())));
            });
            for(Placement obj:placements)
                CandidateScenes.object(obj.id,obj.x,obj.z,obj.p,obj.shape,obj.angle);
        } catch(IOException|RuntimeException e) {sceneryState=e.getClass().getSimpleName();unreadableScenery++;placements.clear();}
    }
    static void sweep(Path out)throws IOException {
        SortedSet<Integer> regions=new TreeSet<>();
        Set<Integer> hashes=new HashSet<>();
        var index=V4AtlasBuild.maps.getInformation();
        for(int id:index.getContainersIndexes())hashes.add(index.getContainers()[id].getNameHash());
        for(int x=0;x<256;x++)for(int z=0;z<256;z++)
            if(hashes.contains(core.tools.StringUtils.getNameHash("m"+x+"_"+z)))regions.add(256*x+z);
        int rows=0,markers=0;
        try(var floors=new PrintWriter(Files.newBufferedWriter(out.resolve("candidate-floors.csv")));
            var contacts=new PrintWriter(Files.newBufferedWriter(out.resolve("candidate-entrances.csv")))) {
            floors.println("region,plane,terrainDecode,sceneryDecode,nonemptyFloorIds,hiddenByFlags,visibleLocalTiles,nativeCoordinateCount,taverleyCoordinateCount,minX,minZ,maxX,maxZ,coverageCrc32,sampleX,sampleZ,view,projectedAtSample,localMarks,nonBackgroundFramePixels,classification");
            contacts.println("region,x,z,plane,id,shape,action,representedInScene,atlasEvidence,view,projectedOnTerrain,markerAtCoordinate,hiddenByFlags,playerPixel,nearestVisibleRadius,displayEvidence");
            for(int region:regions) {
                load(region);
                for(int p=0;p<4;p++){
                    String result=CandidateScenes.floorEvidence(p);
                    String[] evidence=result.split(",",-1);
                    String reason=evidence[13].equals("true") ? "projected "+evidence[12]
                            : !terrainState.equals("read") ? "terrain unreadable"
                            : evidence[0].equals("0") ? "no floor IDs"
                            : evidence[0].equals(evidence[1]) ? "all tiles visibility masked"
                            : "no projected sample";
                    floors.println(region+","+p+","+terrainState+","+sceneryState+","+result+","+reason);
                    rows++;
                }
                for(Placement o:placements)if(o.action!=null) {
                    String result=CandidateScenes.objectEvidence(o.x,o.z,o.p,o.id);
                    contacts.println(region+","+o.x+","+o.z+","+o.p+","+o.id+","+o.shape+","+MapAudit.clean(o.action)+","+result);
                    markers++;
                }
                if(rows%1000==0)System.out.println("Floors sampled "+rows+", contacts "+markers);
            }
        }
        System.out.println("Region count "+regions.size()+", region-plane samples "+rows+", action coordinates "+markers);
        System.out.println("Undecodable terrain "+unreadableTerrain+", unreadable scenery "+unreadableScenery);
    }
    static int region(int x,int z){return ((x>>6)<<8)+(z>>6);}
    static String replayPoint(Location point){
        int x=point.getX(),z=point.getY(),p=point.getZ();
        load(region(x,z));
        return CandidateScenes.routePoint(x,z,p,true);
    }
    static void replay(Path out)throws Throwable {
        var source=SpecialLadders.class.getDeclaredField("ladderLoc");
        source.setAccessible(true);
        CandidateScenes.beginReplay();
        int n=0,vertical=0,remote=0,shown=0,both=0;
        try(PrintWriter f=new PrintWriter(Files.newBufferedWriter(out.resolve("candidate-route-replay.csv")))) {
            f.println("serverEntry,fromX,fromZ,fromPlane,toX,toZ,toPlane,planeChange,distant,sourceView,sourceTerrain,sourcePlayerPixel,sourceV4Marker,sourceNearestRadius,landingView,landingTerrain,landingPlayerPixel,landingV4Marker,landingNearestRadius,controls,serverTravel");
            for(SpecialLadders l:SpecialLadders.values()){
                Location from=(Location)source.get(l),to=SpecialLadders.getDestination(from);
                String start=replayPoint(from),finish=replayPoint(to);
                boolean changed=from.getZ()!=to.getZ(),far=Math.abs(from.getX()-to.getX())>104||Math.abs(from.getY()-to.getY())>104;
                if(changed)vertical++;
                if(far)remote++;
                if(finish.split(",")[1].equals("true")){shown++;if(start.split(",")[1].equals("true"))both++;}
                n++;
                f.println(l.name()+","+from.getX()+","+from.getY()+","+from.getZ()+","+to.getX()+","+to.getY()+","+to.getZ()+","+
                    changed+","+far+","+start+","+finish+",passed,not exercised");
            }
        }
        System.out.println("E03/E04 actual server table entries replayed "+n+", plane changes "+vertical+", distant scenes "+remote);
        System.out.println("E03/E04 supported landing projection "+shown+", supported at both recorded coordinates "+both);
        CandidateScenes.beginReplay();
        load(region(2960,3338));CandidateScenes.inspectFloor();
        load(region(3118,9643));CandidateScenes.inspectDistant(3118,9643,2960,3338);
        CandidateScenes.beginReplay();
        load(region(2884,9798));CandidateScenes.instanceCheck(2884,9798,0,false);
        load(region(3118,9643));CandidateScenes.instanceCheck(3118,9643,0,true);
        CandidateScenes.interruptionChecks(V4AtlasBuild.open(45,153,false).array());
        CandidateScenes.finalCheck();
    }
    public static void main(String[] args) throws Throwable {
        Path candidate=Path.of(args[0]);
        V4AtlasBuild.init(candidate);
        rt4.Fonts.p11Full=RunMapTests.font("p11_full");
        rt4.Fonts.b12Full=RunMapTests.font("b12_full");
        RunMapTests.setupComponents();
        CandidateScenes.init(candidate);
        sweep(Path.of(args[1]));
        replay(Path.of(args[1]));
    }
}
