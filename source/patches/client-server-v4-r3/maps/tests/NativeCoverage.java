import core.cache.Cache;
import core.cache.CacheFileManager;
import java.nio.file.*;
import rt4.*;

public final class NativeCoverage {
    public static int load() {
        MapList.aClass69_120.clear();
        for (int i = 0; i < Cache.getIndexes().length; i++) {
            CacheFileManager a = Cache.getIndexes()[i];
            if (a == null || i != 23) continue;
            int archive = a.getArchiveId("details");
            if (archive < 0) continue;
            int[] ids = a.getFileIds(archive);
            for (int id : ids) {
                rt4.Map m = rt4.Map.create(new rt4.Buffer(a.getFileData(archive,id)));
                MapList.aClass69_120.addTail(m);
            }
            return ids.length;
        }
        throw new IllegalStateException("No native world map index");
    }
    public static void main(String[] args) throws Throwable {
        Cache.init(Path.of(args[0]).resolve("data/cache").toString());
        System.out.println("Native maps loaded: " + load());
        for (int[] point : new int[][]{{2884,3397},{2884,9797},{2884,9798},{2841,9824},{2842,3424},{3198,3200},{3200,3200},{3222,3218}}) {
            rt4.Map m = MapCoverage.containing(point[0],point[1]);
            System.out.println(java.util.Arrays.toString(point) + " " + (m == null ? "No coverage" : m.group.toString()));
        }
    }
}
