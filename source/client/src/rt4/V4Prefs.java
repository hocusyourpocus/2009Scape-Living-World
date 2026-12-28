package rt4;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

final class V4Prefs {
 final Properties p=new Properties();
 final Path file, backup;
 private boolean good;
 V4Prefs(Path base,String name) {
  file=base.resolve(name+".properties");backup=base.resolve(name+".last");
  good=load(file);if(!good)load(backup);
 }
 static String profile(String world,String user) {
  return UUID.nameUUIDFromBytes((world+"\n"+user.trim().toLowerCase(Locale.ROOT).replace('_',' ')).getBytes(StandardCharsets.UTF_8)).toString();
 }
 private boolean load(Path f){
  try{if(Files.size(f)>65536)return false; Properties q=new Properties();
   try(InputStream in=Files.newInputStream(f)){q.load(in);}
   if(!"1".equals(q.getProperty("version"))||!String.valueOf(q.size()-2).equals(q.getProperty("count")))return false;
   p.clear();p.putAll(q);return true;
  }catch(IOException|IllegalArgumentException ex){return false;}
 }
 synchronized String get(String k,String d){return p.getProperty(k,d);}
 int num(String k,int d,int lo,int hi){try{int v=Integer.parseInt(get(k,""));return v>=lo&&v<=hi?v:d;}catch(NumberFormatException ex){return d;}}
 synchronized void put(String k,String v){if(v==null)p.remove(k);else p.setProperty(k,v);}
 synchronized boolean save(){
  try{Files.createDirectories(file.getParent());
   p.remove("version");p.remove("count");p.setProperty("count",Integer.toString(p.size()));p.setProperty("version","1");
   Path tmp=Files.createTempFile(file.getParent(),"settings-",".new");
   try{try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"Living World V4");}
    if(good&&Files.exists(file))Files.copy(file,backup,StandardCopyOption.REPLACE_EXISTING);
    try{Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
    catch(AtomicMoveNotSupportedException ex){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    good=true;return true;
   }finally{Files.deleteIfExists(tmp);}
  }catch(IOException|SecurityException ex){return false;}
 }
}
