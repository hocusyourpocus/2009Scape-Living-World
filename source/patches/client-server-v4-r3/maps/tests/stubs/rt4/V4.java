package rt4;
// Independent harness. Never compiled into the client.
public final class V4 {
    static final java.util.HashMap<String,String> values = new java.util.HashMap<>();
    public static String pref(String k, String fallback) { return values.getOrDefault(k, fallback); }
    public static void put(String k, String value) { values.put(k, value); }
}
