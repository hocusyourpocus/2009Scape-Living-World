package rt4;
import java.nio.file.*;
public final class Restart{
 public static void main(String[] args)throws Exception{
  int n=Integer.parseInt(args[0]);Path f=V4.device.file;
  if(n==1){
   V4.device.put("speed","75");V4.device.put("scale","broken");V4.device.save();
   V4.profile(V4Prefs.profile("local1","a"));V4.put("skill.pin","10");V4.put("pouch","1");
   V4.profile(V4Prefs.profile("local1","b"));V4.put("skill.pin","5");
   V4.profile(V4Prefs.profile("local2","a"));V4.put("skill.pin","8");
  }else{
   if(V4.speed!=75||V4.want!=100)throw new AssertionError("profile recovery");
   for(String key:new String[]{"local1a10","local1b5","local2a8","local1a10"}){
    V4.profile(V4Prefs.profile(key.substring(0,6),key.substring(6,7)));
    if(!V4.pref("skill.pin","").equals(key.substring(7))||V4.expanded!=key.endsWith("10"))throw new AssertionError("scope");
   }
   V4.setScale(100);
   if(n==2)Files.writeString(f,"version=1\ncount=3\nspeed=85\n");
  }
  System.out.println("PASS isolated JVM "+n+" character and device preference lifecycle");
 }
}
