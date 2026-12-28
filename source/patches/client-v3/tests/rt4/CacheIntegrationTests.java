package rt4;
import java.io.*;
import java.nio.file.*;
import java.util.zip.CRC32;
/** Reads existing user-provided cache using actual client cache/JS5/map code, without a display. */
public class CacheIntegrationTests {
    static class Provider extends Js5ResourceProvider {
        final Js5Index index; final Cache cache;
        Provider(Cache cache,byte[] reference){this.cache=cache;CRC32 crc=new CRC32();crc.update(reference);index=new Js5Index(reference,(int)crc.getValue());}
        public Js5Index fetchIndex(){return index;}
        public void prefetchGroup(int g){}
        public int getPercentageComplete(int g){return 100;}
        public byte[] fetchGroup(int g){return cache.read(g);}
    }
    static BufferedFile file(Path root,String name)throws Exception{
        return new BufferedFile(new FileOnDisk(root.resolve(name).toFile(),"r",Long.MAX_VALUE),5200,0);
    }
    public static void main(String[] a)throws Exception{
        Path root=Paths.get(a[0]);BufferedFile data=file(root,"main_file_cache.dat2"),i255=file(root,"main_file_cache.idx255"),i23=file(root,"main_file_cache.idx23");
        Cache master=new Cache(255,data,i255,100000000),maps=new Cache(23,data,i23,100000000);
        byte[] ref=master.read(23);
        if(ref==null)throw new AssertionError("archive 23 index not present");
        Js5 js5=new Js5(new Provider(maps,ref),false,false);
        MapList.init(new SoftwareSprite[0],js5);
        int n=0,valid=0,underground=0;
        for(Map m=(Map)MapList.aClass69_120.head();m!=null;m=(Map)MapList.aClass69_120.next()){
            n++;if(m.valid)valid++;
            if(m.displayMinZ>=9000||m.displayMaxX>=9000)underground++;
        }
        if(n==0||valid==0)throw new AssertionError("map details did not initialize");
        System.out.println("PASS actual archived map metadata loaded: "+n+" definitions, "+valid+" valid, "+underground+" with underground-range coordinate bounds");
        for(int[] tile:new int[][]{{3222,3218},{2884,3396},{2884,9796},{2880,9800},{2890,9800},{2887,9829}}){
            Map m=MapCoverage.containing(tile[0],tile[1]);
            System.out.println("Coverage test "+tile[0]+","+tile[1]+": "+(m==null?"not covered":"covered"));
        }
        if(MapCoverage.containing(2887,9829)!=null)throw new AssertionError("Unexpected coverage at archived TaverlyDungeonPlugin target");
        System.out.println("PASS actual dungeon target in archived server handler has no matching world map coverage");
    }
}
