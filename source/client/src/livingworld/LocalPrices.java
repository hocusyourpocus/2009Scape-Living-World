package livingworld;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Optional explicit local server export; not a network or game-state authority. */
public final class LocalPrices {
    private LocalPrices(){}
    private static Map<Integer,Long> prices=Collections.emptyMap();
    private static boolean attempted;
    public static boolean reload(){
        attempted=true;
        prices=Collections.emptyMap();
        Path p=Paths.get("livingworld-local-prices.json");
        try {
            if(!Files.isRegularFile(p)||Files.size(p)>2_000_000)return false;
            try(Reader r=Files.newBufferedReader(p,StandardCharsets.UTF_8)){
                JsonObject o=new Gson().fromJson(r,JsonObject.class);
                if(o==null||o.get("version").getAsBigDecimal().intValueExact()!=1||!"coins".equals(o.get("currency").getAsString()))return false;
                Map<Integer,Long> parsed=new HashMap<>();
                for(Map.Entry<String,JsonElement> e:o.getAsJsonObject("prices").entrySet()){
                    int id=Integer.parseInt(e.getKey());
                    if(id<0||id>65535||parsed.size()>=65536||!e.getValue().isJsonPrimitive()||!e.getValue().getAsJsonPrimitive().isNumber())return false;
                    long value=e.getValue().getAsBigDecimal().longValueExact();
                    if(value<0||parsed.put(id,value)!=null)return false;
                }
                prices=Collections.unmodifiableMap(parsed);return true;
            }
        }catch(IOException|RuntimeException e){return false;}
    }
    public static long price(int id){if(!attempted)reload();return prices.getOrDefault(id,-1L);}
}
