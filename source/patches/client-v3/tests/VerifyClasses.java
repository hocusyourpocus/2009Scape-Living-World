import java.util.*;
import java.util.zip.*;
public class VerifyClasses {
 public static void main(String[] args)throws Exception{
   int n=0,failed=0;
   try(ZipFile z=new ZipFile(args[0])){
     Enumeration<? extends ZipEntry> entries=z.entries();
     while(entries.hasMoreElements()){
       String name=entries.nextElement().getName();
       if((name.startsWith("rt4/")||name.startsWith("plugin/")||name.startsWith("livingworld/"))&&name.endsWith(".class")){
         try {Class<?> cls=Class.forName(name.substring(0,name.length()-6).replace('/','.'),false,VerifyClasses.class.getClassLoader());cls.getDeclaredMethods();n++;}
         catch(Throwable e){System.err.println("VERIFY FAIL "+name+" "+e);failed++;}
       }
     }
   }
   java.nio.file.Path root=java.nio.file.Paths.get(args[1]);
   try(java.util.stream.Stream<java.nio.file.Path> paths=java.nio.file.Files.walk(root)){
     for(java.nio.file.Path path:(Iterable<java.nio.file.Path>)paths.filter(p->p.toString().endsWith(".class"))::iterator){
       String name=root.relativize(path).toString().replace(java.io.File.separatorChar,'.');
       Class.forName(name.substring(0,name.length()-6),false,VerifyClasses.class.getClassLoader()).getDeclaredMethods();n++;
     }
   }
   System.out.println("CLASS LOAD/VERIFY "+n+" passed, "+failed+" failed");
   if(failed>0)System.exit(1);
 }
}
