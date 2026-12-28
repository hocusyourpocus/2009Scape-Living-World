import java.util.zip.ZipFile;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import javax.script.*;
import java.util.*;
public class RouteProbe {
 public static void main(String[] args) throws Throwable {
  GridTest.init(args[0]);
  ScriptEngine js=new ScriptEngineManager().getEngineByName("nashorn");
  try(ZipFile z=new ZipFile(args[1])){
   String script=new String(z.getInputStream(z.getEntry("local/livingworld/Autonomy11.js")).readAllBytes(),StandardCharsets.UTF_8);
   for(String f:new String[]{"function dist(a,b){","function ground(l){"}){
    js.eval(Arrays.stream(script.split("\n")).filter(s->s.startsWith(f)).findFirst().get());
   }
   int i=script.indexOf("function allowTrail16(");
   boolean fixed=i>0;
   if(!fixed)i=script.indexOf("function studyWalk17(v,dest){");
   int deaths=script.indexOf("function deathCount16(");
   if(deaths>=0){
    js.eval(script.substring(deaths,script.indexOf("function studyPulse16(v){",deaths)));
    js.eval(Files.readString(Path.of("DeathCheck.js")));
   }
   js.eval(script.substring(i,script.indexOf("function originalStudyWalk17(",i)));
   js.eval(script.substring(script.indexOf("function studyPulse16(v){"),script.indexOf("function rGoal16(")));
   js.put("fixed",fixed);
   js.eval(Files.readString(Path.of("RouteProbe.js")));
  }
 }
}
