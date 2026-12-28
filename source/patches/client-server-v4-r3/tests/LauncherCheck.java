package lw;
import java.nio.file.*;
import java.util.jar.*;
import java.util.Arrays;
public class LauncherCheck{
 static byte[] get(JarFile f,String name)throws Exception{return f.getInputStream(f.getJarEntry(name)).readAllBytes();}
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]),jar=root.resolve("client.jar");
  if(!SafeFiles.v3(jar)||!Core.supportsShutdown(root.resolve("server.jar"))||!ServerHost.supportedRuntime())throw new AssertionError("Unsupported by launcher");
  try(JarFile f=new JarFile(jar.toFile());JarFile b=new JarFile(args[1])){
   byte[] m=get(f,"rt4/MiniMenu.class"),c=get(f,"rt4/Component.class");
   if(!Arrays.equals(m,get(b,"rt4/MiniMenu.class"))||!Arrays.equals(c,get(b,"rt4/Component.class")))throw new AssertionError();
   ActionPatch.apply(m);ComponentPatch.apply(c);
  }
  System.out.println("PASS Launcher 0.2.8-r2 runtime, client entry, server shutdown API, native action and component patches on unchanged V3 classes");
 }
}
