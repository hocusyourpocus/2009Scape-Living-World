package rt4;

import java.lang.reflect.Method;
import java.nio.file.Path;

/** Starts the client's map code on the installed cache without a window or a connection. */
final class Fixture {
    static void start(Path game) throws Throwable {
        core.ServerConstants.Companion.setCONFIG_PATH(game.resolve("data/configs")+"/");
        core.cache.Cache.init(game.resolve("data/cache").toString());
        new core.game.system.config.XteaParser().load();
        core.cache.def.impl.SceneryDefinition.parse();
        Class<?> older=Class.forName("RunMapTests");
        Method components=older.getDeclaredMethod("setupComponents"),font=older.getDeclaredMethod("font",String.class);
        components.setAccessible(true);font.setAccessible(true);
        Fonts.b12Full=(SoftwareFont)font.invoke(null,"b12_full");
        Fonts.p11Full=(SoftwareFont)font.invoke(null,"p11_full");
        components.invoke(null);
        CandidateScenes.init(game);
        // An invisible overlay has no colour. Unset, it would be painted white.
        for(int i=0;i<WorldMap.overlayColors.length;i++)if(WorldMap.overlayColors[i]==-1)WorldMap.overlayColors[i]=0;
        // The older fixture only needed a floor mask. Give each floor its real colour.
        for(int id=1;id<CandidateScenes.floorColours.length;id++) {
            FluType f;
            try { f=FluTypeList.get(id-1); } catch(RuntimeException absent) { continue; }
            if(f==null || f.chroma==0)continue;
            int hsl=ColorUtils.method1309(f.lightness,f.saturation,f.weightedHue*256/f.chroma);
            CandidateScenes.floorColours[id]=Math.max(1,Rasteriser.palette[ColorUtils.multiplyLightnessSafe(96,hsl)]);
        }
    }
}
