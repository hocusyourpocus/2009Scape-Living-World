import java.nio.file.Path;
public final class RunMapTests {
    static rt4.SoftwareFont font(String name) {
        var archive=core.cache.Cache.getIndexes();
        int id=archive[8].getArchiveId(name);
        rt4.SpriteLoader.decode(archive[8].getFileData(id,0));
        return rt4.SoftwareFont.method4635(archive[13].getFileData(id,0));
    }
    static void setupComponents() {
        var ui=core.cache.Cache.getIndexes()[3];
        rt4.InterfaceList.components=new rt4.Component[756][];
        rt4.Component[] group=rt4.InterfaceList.components[755]=new rt4.Component[47];
        for(int id:new int[]{0,2,3,4,5,15,25,26,27}) {
            rt4.Component c=group[id]=new rt4.Component();
            c.id=755<<16|id;
            c.decodeIf3(new rt4.Buffer(ui.getFileData(755,id)));
        }
    }
    public static void main(String[] args) throws Throwable {
        core.cache.Cache.init(Path.of(args[0]).resolve("data/cache").toString());
        NativeCoverage.load();
        rt4.Fonts.b12Full=font("b12_full");
        rt4.Fonts.p11Full=font("p11_full");
        setupComponents();
        rt4.MapTest.run();
    }
}
