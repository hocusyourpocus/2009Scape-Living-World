package livingworld;
import java.text.NumberFormat;
import java.util.Locale;

/** Pure helpers used by compatible binary overlays. */
public final class ClientTiming {
    private ClientTiming() {}
    private static final long START_NANOS=System.nanoTime();
    private static final long START_MILLIS=System.currentTimeMillis();
    public static long elapsedMillis() { return START_MILLIS+(System.nanoTime()-START_NANOS)/1_000_000L; }
    public static long totalXp(int[] levels) {
        long sum=0;
        for(int xp:levels) if(xp>=0) sum+=xp;
        return sum;
    }
    public static String formatXp(String numeric) {
        try { return NumberFormat.getIntegerInstance(Locale.US).format(Long.parseLong(numeric)); }
        catch(NumberFormatException e) { return numeric; }
    }
    public static double movement(double remainder,long delta) {
        // Cap large stalls to keep the animation readable; 1 pixel per 20ms.
        return remainder + Math.max(0, Math.min(delta, 250L))/20.0;
    }
}
