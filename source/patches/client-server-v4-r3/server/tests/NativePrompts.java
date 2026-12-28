package rt4;
import java.util.*;
/** Compare decoded stock warning widgets, in memory, with either client JAR on the classpath. */
public final class NativePrompts {
    static void run(String folder)throws Exception{
        try(V4SkillCache fonts=new V4SkillCache(folder,13);V4SkillCache sprites=new V4SkillCache(folder,8);
            V4SkillCache interfaces=new V4SkillCache(folder,3)){
            InterfaceList.init(fonts.js,sprites.js,interfaces.js,null);
            client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
            for(int id:new int[]{94,228}){
                Component[] parts=interfaces.components(id);
                if(parts==null||parts.length<4)throw new AssertionError("missing dialogue "+id);
                for(int i=0;i<parts.length;i++){
                    Component c=parts[i];
                    if(c==null)continue;
                    System.out.printf(Locale.ROOT,"%d.%d type=%d bounds=(%d,%d %dx%d) hidden=%s font=%d color=%06x hover=%06x active=%06x text=[%s]%n",
                        id,i,c.type,c.baseX,c.baseY,c.baseWidth,c.baseHeight,c.hidden,c.font,c.color,c.overColor,c.activeColor,c.text);
                }
            }
        }
    }
    public static void main(String[] args){
        System.setSecurityManager(new SecurityManager(){
            public void checkPermission(java.security.Permission p){
                if(p instanceof java.net.SocketPermission||p instanceof java.io.FilePermission&&!p.getActions().equals("read"))
                    throw new SecurityException("offline only "+p);
            }
        });
        try{run(args[0]);System.exit(0);}catch(Throwable t){t.printStackTrace(System.out);System.exit(1);}
    }
}
