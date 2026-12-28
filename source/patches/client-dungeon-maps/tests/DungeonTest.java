package rt4;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import static rt4.V4Dungeons.name;
import static rt4.V4Map.*;

/** Checks the bundled chart and the map controls against the packed client. */
public final class DungeonTest {
    static int checks;
    static void check(String label,boolean ok) {
        if(!ok)throw new AssertionError(label+": mode "+mode+" at "+px+","+pz+","+plane);
        System.out.println("PASS "+label);checks++;
    }
    static void stand(int x,int z,int p) {
        CandidateScenes.continuous=true;
        CandidateScenes.load(x>>6,z>>6,DungeonAtlasBuild.open("m"+(x>>6)+"_"+(z>>6),null));
        CandidateScenes.position(x,z,p);
        CandidateScenes.drawNow();
    }
    static boolean rejected(byte[] bytes) {
        try { V4Dungeons.parse(bytes);return false; } catch(IOException e) { return true; }
    }
    static void everyArea() {
        V4Dungeons.Chart c=V4Dungeons.load();
        long tiles=0,visited=0,slowest=0;int areas=0,large=0,widest=0;String big="";
        List<HashMap<Integer,BitSet>> done=new ArrayList<>();
        for(int p=0;p<4;p++)done.add(new HashMap<>());
        List<Integer> keys=new ArrayList<>(c.sheets.keySet());Collections.sort(keys);
        for(int key:keys) {
            int p=key>>>16,rx=(key>>8)&255,rz=key&255;
            for(int i=0;i<4096;i++) {
                int x=rx*64+(i&63),z=rz*64+(i>>6);
                if(c.at(x,z,p)==0)continue;
                tiles++;
                if(V4Dungeons.has(done.get(p),x,z))continue;
                long start=System.nanoTime();
                V4Dungeons.Area a=V4Dungeons.find(c,x,z,p);
                if(a==null)throw new AssertionError("Area too wide at "+x+","+z+","+p);
                Layer layer=V4Dungeons.draw(c,a,p);
                slowest=Math.max(slowest,System.nanoTime()-start);
                areas++;
                int n=0;
                for(var e:a.tiles.entrySet()) {
                    n+=e.getValue().cardinality();
                    BitSet seen=done.get(p).computeIfAbsent(e.getKey(),k->new BitSet());
                    if(seen.intersects(e.getValue()))throw new AssertionError("Areas overlap");
                    seen.or(e.getValue());
                }
                visited+=n;if(n>=200)large++;
                if(Math.max(layer.w,layer.h)>widest){widest=Math.max(layer.w,layer.h);big=layer.w+"x"+layer.h+" at "+x+","+z+","+p;}
            }
        }
        System.out.println("Areas "+areas+", at least 200 tiles "+large+", widest "+big+", slowest "+slowest/1000000+" ms");
        check("Every charted tile belongs to exactly one area",tiles==visited);
    }
    /** Every bundled name shows where it is anchored, and every way out can be previewed. */
    static void namesAndExits() {
        V4Dungeons.Chart c=V4Dungeons.load();
        for(var e:c.names.entrySet()) {
            int at=e.getKey(),x=(at>>>14)&16383,z=at&16383;
            V4Dungeons.area=V4Dungeons.find(c,x,z,at>>>28);
            if(!e.getValue().equals(name(x,z)))throw new AssertionError("Name at "+x+","+z);
        }
        V4Dungeons.area=null;
        check("All "+c.names.size()+" names show at their own place",c.names.size()>=80);
        int off=0;
        for(int to:c.exits.values())if(MapCoverage.containing((to>>>14)&16383,to&16383)==null)off++;
        check("All "+c.exits.size()+" ways out land on the surface map",off==0&&c.exits.size()>=180);
    }
    static void captured(String name) throws IOException {
        if(!Boolean.getBoolean("map.capture"))return;
        var image=new java.awt.image.BufferedImage(765,503,1);
        image.setRGB(0,0,765,503,CandidateScenes.framePixels,0,765);
        javax.imageio.ImageIO.write(image,"png",new java.io.File(name+".png"));
    }
    public static void main(String[] args) throws Throwable {
        Fixture.start(Path.of(args[0]).toAbsolutePath());
        reset();
        everyArea();
        namesAndExits();
        stand(3097,9868,0);
        Layer whole=current();
        check("Edgeville Dungeon opens as a whole area",mode==LOCAL&&whole.whole&&whole.covers(px,pz));
        check("Far side of the same dungeon is drawn",whole.covers(3237,9858)&&whole.covers(3132,9912));
        check("Player is centred",CandidateScenes.playerPixel(px,pz)&&cx==px&&cz==pz);
        check("Unrelated caves are left out",!whole.covers(3054,9840));
        check("Ladder to the surface is marked",whole.marks.stream().anyMatch(m->m.type==1&&m.x==3097&&m.z==9867));
        check("Nearest exit leads to Edgeville",surfaceX==3097&&surfaceZ==3469&&controls()==6);
        check("The place is named",name(px,pz).equals("Edgeville Dungeon")&&name(3237,9858).equals("Varrock Sewers"));
        captured("edgeville");
        click(buttonX(5)+3,top+10,1);CandidateScenes.drawNow();
        check("Surface button previews that exit",browsingSurface&&cx==3097&&cz==3469&&!CandidateScenes.playerPixel(px,pz));
        captured("surface");
        click(buttonX(5)+3,top+10,1);CandidateScenes.drawNow();
        check("Return goes back to the dungeon",!browsingSurface&&current()==whole);
        stand(3110,9890,0);
        check("Walking keeps the same map and follows",current()==whole&&cx==px&&cz==pz);
        click(buttonX(4)+3,top+10,1);CandidateScenes.drawNow();
        check("An empty floor above stays empty",floor==1&&(current()==null||!current().covers(px,pz)));
        click(midX(),midY(),2);CandidateScenes.drawNow();
        check("Right-click returns to the player",floor==0&&current()==whole);
        stand(3168,9572,0);
        check("A different cave gets its own map",current().whole&&current()!=whole&&!current().covers(3097,9868));
        stand(2713,9564,0);
        check("Brimhaven Dungeon is named and has its way out",name(px,pz).equals("Brimhaven Dungeon")&&surfaceX==2745&&surfaceZ==3152);
        stand(2882,5310,2);
        check("Upper-floor dungeon opens on its own floor",mode==LOCAL&&plane==2&&floor==2&&current().whole&&current().covers(px,pz));
        check("Upper-floor dungeon is named",name(px,pz).equals("God Wars Dungeon"));
        captured("godwars");
        stand(1760,5185,0);
        check("The mole lair leaves out its unrelated neighbours",name(px,pz).equals("Falador Mole Lair")
            &&current().whole&&current().x==1728&&current().z==5120&&current().w==64&&current().h==128);
        captured("mole");
        stand(2884,9797,0);
        check("Taverley keeps its own chart",mode==TAVERLEY);
        stand(3207,3222,1);
        check("Upstairs on the surface is unchanged",mode==LOCAL&&!current().whole);
        stand(3222,3218,0);
        check("Surface still uses the native map",mode==NATIVE);
        stand(3097,9868,0);
        SceneGraph.dynamicMapRegion=true;CandidateScenes.drawNow();
        check("Instances never use the chart",instance&&current()!=null&&!current().whole);
        SceneGraph.dynamicMapRegion=false;
        MiniMap.state=2;CandidateScenes.drawNow();
        check("A blocked minimap still blocks the map",mode==UNAVAILABLE);
        MiniMap.state=0;CandidateScenes.drawNow();
        check("The map returns after a block",current()!=null&&current().whole);
        reset();
        check("Logout clears the area",V4Dungeons.area==null&&current()==null);
        byte[] file=V4Dungeons.class.getResourceAsStream("/rt4/v4-dungeons.bin").readAllBytes();
        byte[] broken=file.clone();broken[broken.length/2]^=1;
        check("Damaged chart is rejected",rejected(broken));
        check("Cut-off chart is rejected",rejected(Arrays.copyOf(file,file.length/2))&&rejected(new byte[5]));
        broken=file.clone();broken[3]^=1;
        check("Unknown chart version is rejected",rejected(broken));
        V4Dungeons.chart=null;V4Dungeons.tried=true;
        stand(3097,9868,0);
        check("Without a chart the nearby tiles still show",mode==LOCAL&&current()!=null&&!current().whole);
        System.out.println("Dungeon map checks passed: "+checks);
    }
}
