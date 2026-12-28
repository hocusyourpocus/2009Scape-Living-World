import java.nio.file.*;
import java.io.IOException;
public final class UpgradeCheck {
 public static void main(String[]args)throws Exception{
  Path dir=Files.createTempDirectory(Path.of("stage"),"verify-lookup-");
  Path world=Files.createDirectory(dir.resolve("selected"));
  Path base=Files.createDirectory(dir.resolve("original"));
  Path wrong=Files.createDirectory(dir.resolve("other"));
  Files.copy(Path.of("stage/192750/installed/client.jar"),world.resolve("client.jar"));
  Files.copy(Path.of("base/client.jar"),base.resolve("client.jar"));
  Files.copy(Path.of("base/client.jar"),wrong.resolve("client.jar"));
  String[] names={"a","local","world","control","b","disabled","latest-enabled","latest-disabled"};
  String[] src={"base/v128.jar",args[0],"base/server.jar","base/integration/control.jar","base/integration/enabled.jar","base/integration/disabled.jar","pop/latest-enabled.jar","pop/latest-disabled.jar"};
  for(int n=0;n<names.length;n++){
   Files.copy(Path.of("pop/ship-"+names[n]+".jar"),world.resolve("server.jar"),StandardCopyOption.REPLACE_EXISTING);
   Files.copy(Path.of(src[n]),base.resolve("server.jar"),StandardCopyOption.REPLACE_EXISTING);
   Files.copy(Path.of(src[(n+1)%names.length]),wrong.resolve("server.jar"),StandardCopyOption.REPLACE_EXISTING);
   if(!PriorV4.binaries(world,base,false).equals(base.toRealPath()))throw new AssertionError(names[n]);
   boolean refused=false;
   try{PriorV4.binaries(world,wrong,false);}catch(IOException expected){refused=expected.getMessage().contains("matching original");}
   if(!refused)throw new AssertionError("Wrong server accepted "+names[n]);
   System.out.println("PASS "+names[n]+" selected "+PatchClient.sha(base.resolve("server.jar"))+" and refused wrong source");
  }
 }
}
