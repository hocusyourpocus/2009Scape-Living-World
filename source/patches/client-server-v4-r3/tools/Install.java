import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.*;
import java.util.zip.*;
import javax.swing.*;
import static java.nio.file.StandardCopyOption.*;

public final class Install {
 static final Path HOME=Path.of(System.getenv("LOCALAPPDATA"));
 static final Path ROOT=Path.of("").toAbsolutePath().normalize();
 static final Set<String> SERVERS=Set.of(
 "131dffb594314068875a9f80d2dc96dddeca55ca1ed9956ed6092cf4a2b2324e",
 "56ccd558fa69d5755fb6f12b032df4863c42b995bf997210dfae59a820baf358",
 "c7ede0082a5684cc5b0fc79a8d40d7e41f38f52b1178737657ada6eb7906d3c5");
 static void check(boolean ok,String msg)throws IOException{if(!ok)throw new IOException(msg);}
 static void payload()throws Exception{
  for(String line:Files.readAllLines(ROOT.resolve("files.sha256"))){
   String[] pair=line.split("  ",2);Path p=ROOT.resolve(pair[1]).normalize();
   check(p.startsWith(ROOT)&&PatchClient.sha(p).equals(pair[0]),"Damaged file. Extract the patch again. "+p.getFileName());
  }
 }
 static void run(String name,String base,String... args)throws Exception{
  ArrayList<String> cmd=new ArrayList<>(List.of(Path.of(System.getProperty("java.home"),"bin","java.exe").toString(),
    "-Xmx512m","-XX:ActiveProcessorCount=2","-XX:-UsePerfData","--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED",
    "--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED","-cp",ROOT.resolve("bin")+File.pathSeparator+base,name));
  Collections.addAll(cmd,args);int status=new ProcessBuilder(cmd).inheritIO().start().waitFor();check(status==0,name+" failed. Original game unchanged.");
 }
 static Path choose()throws Exception{
  Path worlds=HOME.resolve("LivingWorldLauncher/data/worlds");
  JFileChooser c=new JFileChooser(worlds.toFile());c.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
  c.setDialogTitle("Select a closed Living World game folder containing client.jar and server.jar");
  return c.showOpenDialog(null)==JFileChooser.APPROVE_OPTION?c.getSelectedFile().toPath():null;
 }
 static void copy(Path root,Path dest,String rel)throws Exception{
  Path in=root.resolve(rel);check(Files.exists(in),"Missing "+rel);
  Files.walkFileTree(in,new SimpleFileVisitor<Path>(){
   Path out(Path p)throws IOException{
    Path f=dest.resolve(root.relativize(p)).normalize();check(f.startsWith(dest)&&p.toRealPath().startsWith(root),"Unsupported link in installation");return f;
   }
   public FileVisitResult preVisitDirectory(Path p,BasicFileAttributes a)throws IOException{
    if(a.isOther()||a.isSymbolicLink())throw new IOException("Linked folder not supported");
    if(root.relativize(p).equals(Path.of("data/logs"))||p.getFileName().toString().equalsIgnoreCase("plsto"))return FileVisitResult.SKIP_SUBTREE;
    Files.createDirectories(out(p));return FileVisitResult.CONTINUE;
   }
   public FileVisitResult visitFile(Path p,BasicFileAttributes a)throws IOException{
    check(a.isRegularFile()&&!a.isSymbolicLink(),"Linked file not supported");
    if(rel.equals("plugins")&&!p.toString().endsWith(".class"))return FileVisitResult.CONTINUE;
    if(p.getFileName().toString().endsWith(".lck"))throw new IOException("A file is locked. Close the selected game first.");
    Path q=out(p);Files.copy(p,q);
    check(Files.size(q)==a.size()&&Files.getLastModifiedTime(p).equals(a.lastModifiedTime()),"The source changed during copying.");
    return FileVisitResult.CONTINUE;
   }
  });
 }
 static void install(Path src,Path dest,Path code)throws Exception{
  Path root=src.toRealPath(),base=dest.toAbsolutePath().normalize();
  check(!Files.exists(base)&&!base.startsWith(root),"Choose a new destination outside the game.");
  check(Files.isRegularFile(root.resolve("config.json"))&&Files.isDirectory(root.resolve("data/cache")),"Choose the game folder with data/cache and config.json.");
  Path client=code.resolve("client.jar"),server=code.resolve("server.jar");
  check(!base.startsWith(code),"Select a new destination outside the source of the V3 binaries.");
  check(PatchClient.sha(client).equals(PatchClient.BASE),"Only the original 8,818,646-byte Living World V3 client is supported.");
  String serverHash=PatchClient.sha(server);
  check(SERVERS.contains(serverHash)||V4Candidates.accepts(server),"Unsupported server.jar. Use a matching unmodified V3 test copy. No files installed.");
  String config=Files.readString(root.resolve("config.json"));
  var host=java.util.regex.Pattern.compile("\"ip_(address|management)\"\\s*:\\s*\"([^\"]+)\"").matcher(config);
  boolean local=false;
  while(host.find()){check(Set.of("localhost","127.0.0.1","::1").contains(host.group(2).toLowerCase(Locale.ROOT)),"Offline localhost installations only.");local|=host.group(1).equals("address");}
  check(local&&!config.matches("(?is).*\"allowRemote\"\\s*:\\s*true.*"),"Requires a local offline configuration.");
  Files.createDirectories(base.getParent());
  check(!base.getParent().toRealPath().startsWith(root)&&!base.getParent().toRealPath().startsWith(code),"Choose a separate destination.");
  check(Files.getFileStore(base.getParent()).getUsableSpace()>600000000L,"At least 600 MB of free space is needed.");
  Path stage=Files.createTempDirectory(base.getParent(),".v4-partial-");
  System.out.println("Preparing private copy in "+stage);
  for(String f:List.of("config.json","data","plugins","worldprops"))copy(root,stage,f);
  if(!code.equals(root)&&Files.isDirectory(root.resolve(".livingworld-v4")))copy(root,stage,".livingworld-v4");
  Files.createDirectories(stage.resolve("data/logs"));
  for(String f:List.of("BasicInputQOL","EscClose","LoginTimer","MiniMenuQOL","RememberMyLogin","XPDropPlugin"))
   check(Files.isRegularFile(stage.resolve("plugins").resolve(f).resolve("plugin.class")),"Missing bundled plug-in "+f);
  Path atlas=stage.resolve("atlas.bin");
  run("V4AtlasBuild",server.toString(),stage.toString(),atlas.toString());
  run("PatchClient",client.toString(),client.toString(),stage.resolve("client.jar").toString(),ROOT.resolve("client").toString(),atlas.toString());
  Files.delete(atlas);
  run("PatchServer",server.toString(),server.toString(),stage.resolve("server.jar").toString(),ROOT.resolve("server").toString());
  run("Verify",stage.resolve("client.jar").toString());
  check(PatchClient.sha(client).equals(PatchClient.BASE)&&PatchClient.sha(server).equals(serverHash),"The original changed. Leave it closed during installation.");
  Files.writeString(stage.resolve("V4-TESTING.txt"),"Local V4 testing build. Use a separate launcher entry.\nSource client "+PatchClient.BASE+"\nSource server "+serverHash+"\nV4 client "+PatchClient.sha(stage.resolve("client.jar"))+"\nV4 server "+PatchClient.sha(stage.resolve("server.jar"))+"\n");
  Files.move(stage,base,ATOMIC_MOVE);
  System.out.println("V4 testing copy ready at "+base);
 }
 public static void main(String[] args){
  try{
   check(Runtime.version().feature()==11,"This patch uses Java 11 bundled with Launcher 0.2.8.");
   payload();
   check(args.length==0||args.length==2||args.length==3,"Expected source, destination and optionally an original V3 folder.");
   Path src=args.length>=2?Path.of(args[0]):choose();if(src==null)return;
   Path dest=args.length>=2?Path.of(args[1]):HOME.resolve("LivingWorld-V4-Testing").resolve("Test-"+System.currentTimeMillis());
   if(args.length==0&&JOptionPane.showConfirmDialog(null,"Create a separate Client V4 testing copy of\n"+src+"\n\nKeep the source closed while copying. The new copy includes its local saves.\nOnly import this copy as a separate world. Keep updates paused.\n\nDestination\n"+dest,"Living World   |   Client V4 testing",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
   Path code=PriorV4.binaries(src.toRealPath(),args.length==3?Path.of(args[2]):null,args.length==0);
   if(code==null)return;
   install(src,dest,code.toRealPath());
   if(args.length==0){
    JTextArea message=new JTextArea("The original installation is unchanged.\nIn the launcher, use Import another installation and select\n"+dest+"\n\nGive it a separate name and pause updates before playing.\nF7 opens Skills. F8 opens Interface. Ctrl+0 resets the scale.");
    message.setEditable(false);JOptionPane.showMessageDialog(null,message,"Living World   |   Testing copy ready",JOptionPane.INFORMATION_MESSAGE);
   }
  }catch(Throwable e){e.printStackTrace();if(args.length==0)JOptionPane.showMessageDialog(null,"Installation stopped. The original is unchanged.\n"+e.getMessage(),"Living World",JOptionPane.ERROR_MESSAGE);System.exit(1);}
 }
}
