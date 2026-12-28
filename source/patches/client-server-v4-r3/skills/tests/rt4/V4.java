package rt4;
import java.util.HashMap;
/** Isolated account fixture. Never shipped in the V4 client. */
public final class V4 {
    static boolean active=true;
    static boolean mapVisible;
    static int clamp(int n,int lo,int hi){return Math.max(lo,Math.min(n,hi));}
    static String profile="worldA:playerA:";
    static void profile(String key){profile=key+":";}
    static final HashMap<String,String> prefs=new HashMap<>();
    public static String pref(String key,String fallback){return prefs.getOrDefault(profile+key,fallback);}
    public static void put(String key,String value){prefs.put(profile+key,value);}
}
