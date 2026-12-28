import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.script.ScriptEngineManager;
public class BankReplay {
 public static void main(String[] args) throws Throwable {
  GridTest.init(args[0]);
  String script;
  try(InputStream in=BankReplay.class.getClassLoader().getResourceAsStream("local/livingworld/Autonomy11.js")){
   script=new String(in.readAllBytes(), StandardCharsets.UTF_8);
  }
  String[] lines=script.split("\n");
  StringBuilder code=new StringBuilder();
  for(String prefix:Arrays.asList("function dist(a,b){","function ground(l){","var hunterBankPaths126=","var hunterTransitions126=",
    "function hunterBankRoute126(","function hunterWalk126(","function hunterBankTransition126(","function hunterBankFollow126(")){
    String[] chosen=Arrays.stream(lines).filter(s->s.startsWith(prefix)).toArray(String[]::new);
    if(chosen.length!=1)throw new AssertionError(prefix+" count "+chosen.length);
    code.append(chosen[0]).append("\n");
  }
  var js=new ScriptEngineManager().getEngineByName("nashorn");
  js.eval(code.toString());
  js.eval(Files.readString(Path.of("ReplayBank.js")));
 }
}
