package livingworld;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import rt4.*;
import plugin.PluginRepository;
import plugin.api.*;

/** Local only. No player names, chat, account data, endpoints or exception messages. */
public final class ClientDiagnostics {
    private ClientDiagnostics(){}
    private static final long[] ring=new long[240], sorted=new long[240];
    private static int count,index;
    private static long sum,lastSample,sessionStart=System.nanoTime();
    private static double fps,p50,p95,p99;
    private static String frameText="FPS unavailable | awaiting frames";
    private static final int[] baseline=new int[25];
    private static final long[] gains=new long[25];
    private static Boolean overlayOverride;
    private static final FontColor WHITE=new FontColor(0xFFFFFF);
    static {Arrays.fill(baseline,-1);}
    public static double recordFrame(long ns) {
        if(ns<=0||ns>30_000_000_000L)return fps;
        if(count==ring.length)sum-=ring[index];else count++;
        ring[index]=ns;sum+=ns;index=(index+1)%ring.length;
        long now=System.nanoTime();
        if(lastSample==0||now-lastSample>=1_000_000_000L){refresh();lastSample=now;}
        return fps;
    }
    public static void refresh() {
        if(count==0)return;
        fps=count*1_000_000_000.0/sum;
        System.arraycopy(ring,0,sorted,0,count);
        Arrays.sort(sorted,0,count);
        p50=percentile(0.50);p95=percentile(.95);p99=percentile(.99);
        frameText=String.format(Locale.ROOT,"FPS %.1f | frame ms p50 %.1f p95 %.1f p99 %.1f",fps,p50,p95,p99);
    }
    private static double percentile(double q){return sorted[Math.max(0,(int)Math.ceil(q*count)-1)]/1_000_000.0;}
    public static double fps(){return fps;}
    public static double p95(){return p95;}
    public static double p99(){return p99;}
    public static void resetXp(){Arrays.fill(baseline,-1);Arrays.fill(gains,0);sessionStart=System.nanoTime();}
    public static void xp(int skill,int xp){
        if(skill<0||skill>=baseline.length||xp<0)return;
        int old=baseline[skill];
        baseline[skill]=xp;
        if(old<0)return;
        if(xp<old)gains[skill]=0;
        else gains[skill]+=(long)xp-old;
    }
    public static long sessionXp(){long sum=0;for(long gain:gains)sum+=gain;return sum;}
    public static long xpPerHour(){double hours=(System.nanoTime()-sessionStart)/3_600_000_000_000.0;return hours<1.0/60?0:Math.round(sessionXp()/hours);}
    public static String frameSummary(){
        return frameText;
    }
    public static String entitySummary(){return "Tracked players "+PlayerList.size+" | NPCs "+NpcList.size;}
    public static String heapSummary(){
        Runtime r=Runtime.getRuntime();return "Heap "+((r.totalMemory()-r.freeMemory())>>20)+"/"+(r.maxMemory()>>20)+" MiB";
    }
    public static String report(){
        refresh();
        String cpu="unavailable";
        try {
            java.lang.management.OperatingSystemMXBean bean=java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            if(bean instanceof com.sun.management.OperatingSystemMXBean) {
                double load=((com.sun.management.OperatingSystemMXBean)bean).getProcessCpuLoad();
                if(load>=0)cpu=String.format(Locale.ROOT,"%.1f%%",100*load);
            }
        }catch(RuntimeException|LinkageError ignored){}
        return "Living World client diagnostics V2\n"+frameSummary()+"\n"+entitySummary()+" (local tracked entities, not bot totals)\n"+LocalStatus.summary()+"\n"+
            heapSummary()+" | JVM process CPU "+cpu+"\nDisplay "+GameShell.canvasWidth+"x"+GameShell.canvasHeight+
            " | DPI "+GameShell.canvasScale+" | HD "+GlRenderer.enabled+"\nPlugins "+PluginRepository.loadedCount()+
            " | errors "+PluginRepository.failureCount()+" | disabled hooks "+PluginRepository.quarantinedCount()+
            " | map failures "+WorldMapSafety.failures()+"\nJava "+System.getProperty("java.version")+" | OS "+System.getProperty("os.name")+"\n";
    }
    public static synchronized void recordError(String category,Throwable e){
        try {
            StringBuilder b=new StringBuilder().append(java.time.Instant.now()).append(" ").append(category);
            if(e!=null){
                b.append(" ").append(e.getClass().getName());
                StackTraceElement[] trace=e.getStackTrace();
                for(int k=0;k<Math.min(8,trace.length);k++)b.append("\n  ").append(trace[k].getClassName()).append(".").append(trace[k].getMethodName()).append(":").append(trace[k].getLineNumber());
            }
            b.append("\n");
            Path path=Paths.get("livingworld-client-errors.log");
            if(Files.exists(path)&&Files.size(path)>256*1024)Files.move(path,Paths.get("livingworld-client-errors.previous.log"),StandardCopyOption.REPLACE_EXISTING);
            Files.write(path,b.toString().getBytes(StandardCharsets.UTF_8),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(IOException|RuntimeException ignored){}
    }
    private static boolean overlay(){
        return overlayOverride!=null?overlayOverride:GlobalJsonConfig.instance!=null&&GlobalJsonConfig.instance.diagnosticsOverlay;
    }
    public static void draw(){
        if(!overlay()||client.gameState!=30||Fonts.p11Full==null||GameShell.canvasWidth<320)return;
        try {
            API.FillRect(6,24,310,44,0,160);
            API.DrawText(FontType.SMALL,WHITE,TextModifier.LEFT,frameSummary(),12,37);
            API.DrawText(FontType.SMALL,WHITE,TextModifier.LEFT,entitySummary(),12,50);
            API.DrawText(FontType.SMALL,WHITE,TextModifier.LEFT,heapSummary(),12,63);
        }catch(RuntimeException|LinkageError e){overlayOverride=false;recordError("overlay",e);}
    }
    public static boolean command(JagString command){
        if(command==null)return false;
        String[] a=command.toString().trim().toLowerCase(Locale.ROOT).split("\\s+");
        String c=a[0];
        if(!Arrays.asList("::lwstatus","::lwdiag","::lwoverlay","::lwxp","::lwprice","::lwpricesreload","::lwmap","::lwserverstatus").contains(c))return false;
        try {
            if(c.equals("::lwstatus")) {API.SendMessage(frameSummary());API.SendMessage(entitySummary());API.SendMessage(heapSummary());}
            else if(c.equals("::lwdiag")) {
                Files.write(Paths.get("livingworld-client-diagnostics.txt"),report().getBytes(StandardCharsets.UTF_8));
                API.SendMessage("Local diagnostics written to livingworld-client-diagnostics.txt");
            }else if(c.equals("::lwoverlay")){overlayOverride=!overlay();API.SendMessage("Local diagnostics overlay "+(overlay()?"enabled":"disabled"));}
            else if(c.equals("::lwxp"))API.SendMessage("Observed session XP: "+sessionXp()+" | XP/h: "+(xpPerHour()==0?"not yet available":xpPerHour()));
            else if(c.equals("::lwmap"))API.SendMessage(rt4.MapCoverage.status());
            else if(c.equals("::lwserverstatus"))API.SendMessage(LocalStatus.summary());
            else if(c.equals("::lwpricesreload"))API.SendMessage("Local price feed: "+(LocalPrices.reload()?"loaded":"unavailable"));
            else {
                long price=a.length==2?LocalPrices.price(Integer.parseInt(a[1])):-1;
                API.SendMessage(price>=0?"Local feed unit price: "+price+" coins":"Local item price unavailable");
            }
        }catch(IOException|RuntimeException e){recordError("localCommand",e);}
        return true;
    }
}
