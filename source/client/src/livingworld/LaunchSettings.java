package livingworld;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.math.BigDecimal;
import com.google.gson.*;

/** Runs before AWT/Applet class initialization. Does not control the operating system's DPI. */
public final class LaunchSettings {
    private LaunchSettings(){}
    public static String scaleValue(JsonElement value) {
        if(value==null||value.isJsonNull()||!value.isJsonPrimitive())return null;
        try {
            if(!value.getAsJsonPrimitive().isNumber())return null;
            BigDecimal n=value.getAsBigDecimal();
            // The old configuration defaults to 1. Preserve automatic host scaling in that case.
            if(n.compareTo(BigDecimal.ONE)<=0||n.compareTo(new BigDecimal("3"))>0)return null;
            return n.stripTrailingZeros().toPlainString();
        }catch(RuntimeException e){return null;}
    }
    public static String configPath(String[] args) {
        String path="config.json";
        for(int i=0;i<args.length;i++)if("--config".equals(args[i])&&i+1<args.length)path=args[++i];
        return path;
    }
    public static String[] gameArgs(String[] args){
        java.util.List<String> result=new java.util.ArrayList<>();
        for(int i=0;i<args.length;i++){
            if("--config".equals(args[i])&&i+1<args.length)i++;
            else result.add(args[i]);
        }
        return result.toArray(new String[0]);
    }
    public static boolean apply(String path) {
        if(System.getProperty("sun.java2d.uiScale")!=null)return false;
        try {
            String version=System.getProperty("java.specification.version","1.8");
            if(version.startsWith("1."))return false;
            try(Reader r=Files.newBufferedReader(Paths.get(path),StandardCharsets.UTF_8)){
                JsonObject config=new Gson().fromJson(r,JsonObject.class);
                String scale=config==null?null:scaleValue(config.get("ui_scale"));
                if(scale==null)return false;
                System.setProperty("sun.java2d.uiScale",scale);
                System.out.println("[Client display] Requested JVM UI scale "+scale+"; actual graphics-device DPI is sampled after canvas creation.");
                return true;
            }
        }catch(Exception e){return false;}
    }
}
