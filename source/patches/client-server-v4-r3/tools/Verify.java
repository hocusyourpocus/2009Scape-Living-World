import java.util.zip.*;
import java.nio.file.*;
public class Verify{
 public static void main(String[] args)throws Exception{
  int n=0;
  try(ZipFile z=new ZipFile(Path.of(((java.net.JarURLConnection)Verify.class.getClassLoader().getResource("rt4/V4.class").openConnection()).getJarFileURL().toURI()).toFile())){
   var it=z.entries();
   while(it.hasMoreElements()){
    String s=it.nextElement().getName();
    if((s.startsWith("rt4/")||s.startsWith("plugin/")||s.startsWith("livingworld/"))&&s.endsWith(".class")){
     Class.forName(s.substring(0,s.length()-6).replace('/','.'),false,Verify.class.getClassLoader()).getDeclaredMethods();n++;
    }
   }
  }
  System.out.println("Linked "+n+" client classes.");if(n<200)throw new IllegalStateException();
 }
}
