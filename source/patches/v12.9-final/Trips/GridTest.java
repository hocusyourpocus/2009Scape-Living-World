import core.ServerConstants;
import core.cache.Cache;
import core.cache.def.impl.SceneryDefinition;
import core.game.system.config.XteaParser;
import core.game.world.map.*;
import java.nio.file.*;
import java.util.*;
public class GridTest {
 public static void init(String path) throws Throwable {
  var data=Path.of(path).toAbsolutePath().resolve("data");
  ServerConstants.Companion.setCONFIG_PATH(data.resolve("configs").toString()+"/");
  Cache.init(data.resolve("cache").toString());
  new XteaParser().load();SceneryDefinition.parse();
 }
}
