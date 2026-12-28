package livingworld;
import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
/** Optional, read-only, explicitly exported server status. No client inference of bot identity. */
public final class LocalStatus {
    private LocalStatus(){}
    static final String MISSING="Server bot totals unavailable (no fresh local status export).";
    private static long nonnegative(JsonObject o,String name,long max){
        JsonElement v=o.get(name);
        if(v==null||!v.isJsonPrimitive()||!v.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException();
        long n=v.getAsBigDecimal().longValueExact();
        if(n<0||n>max)throw new IllegalArgumentException();
        return n;
    }
    public static String read(Path p,long now){
        try{
            if(!Files.isRegularFile(p)||Files.size(p)>65536L)return MISSING;
            try(Reader r=Files.newBufferedReader(p,StandardCharsets.UTF_8)){
                JsonObject o=new Gson().fromJson(r,JsonObject.class);
                if(nonnegative(o,"version",1)!=1)return MISSING;
                long stamped=nonnegative(o,"generatedAtEpochMillis",Long.MAX_VALUE);
                if(stamped<now-120_000L||stamped>now+5_000L)return MISSING;
                long total=nonnegative(o,"totalBots",1_000_000),active=nonnegative(o,"activeBots",total);
                String result="Local server export: "+active+" active / "+total+" total bots";
                if(o.has("tickWorkMs"))result+=" | tick work "+nonnegative(o,"tickWorkMs",60_000)+" ms";
                return result;
            }
        }catch(IOException|RuntimeException e){return MISSING;}
    }
    public static String summary(){return read(Paths.get("livingworld-local-status.json"),System.currentTimeMillis());}
}
