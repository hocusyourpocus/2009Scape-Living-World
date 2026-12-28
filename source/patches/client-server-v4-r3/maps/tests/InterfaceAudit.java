import core.cache.Cache;
import rt4.Component;
import rt4.Buffer;
import java.nio.file.Path;

public final class InterfaceAudit {
    public static void main(String[] args) throws Throwable {
        Cache.init(Path.of(args[0]).resolve("data/cache").toString());
        var ui=Cache.getIndexes()[3];
        for(int id:ui.getFileIds(755)) {
            byte[] data=ui.getFileData(755,id);
            Component c=new Component();
            c.id=755<<16|id;
            if(data[0]==-1)c.decodeIf3(new Buffer(data));else c.decodeIf1(new Buffer(data));
            System.out.printf("%d:%d parent=%d code=%d xy=%d,%d wh=%d,%d anchor=%d,%d size=%d,%d hidden=%s %s%n",
                    id,c.type,c.overlayer&65535,c.clientCode,c.baseX,c.baseY,c.baseWidth,c.baseHeight,
                    c.xMode,c.yMode,c.dynamicWidthValue,c.dynamicHeightValue,c.hidden,c.text);
        }
    }
}
