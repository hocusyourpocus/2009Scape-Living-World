import java.lang.reflect.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
public class VerifyABI {
    static String type(Class<?> t){return t.getName();}
    static String args(Class<?>[] a){StringBuilder b=new StringBuilder();for(Class<?> t:a)b.append(type(t)).append(";");return b.toString();}
    static Set<String> members(Class<?> c){
        Set<String> s=new TreeSet<>();
        for(Field f:c.getDeclaredFields())if(!Modifier.isPrivate(f.getModifiers()))s.add("F "+f.getName()+":"+type(f.getType())+":"+Modifier.isStatic(f.getModifiers()));
        for(Method m:c.getDeclaredMethods())if(!Modifier.isPrivate(m.getModifiers()))s.add("M "+m.getName()+"("+args(m.getParameterTypes())+")"+type(m.getReturnType())+":"+Modifier.isStatic(m.getModifiers()));
        for(Constructor<?> m:c.getDeclaredConstructors())if(!Modifier.isPrivate(m.getModifiers()))s.add("C "+args(m.getParameterTypes()));
        return s;
    }
    public static void main(String[] a)throws Exception{
        URLClassLoader old=new URLClassLoader(new URL[]{new File(a[0]).toURI().toURL()},ClassLoader.getPlatformClassLoader());
        URLClassLoader now=new URLClassLoader(new URL[]{new File(a[1]).toURI().toURL()},ClassLoader.getPlatformClassLoader());
        int n=0,c=0;
        try(ZipFile z=new ZipFile(a[0])){
            for(int i=2;i<a.length;i++){
                String name=a[i];if(z.getEntry(name.replace('.','/')+".class")==null)continue;
                Set<String> expected=members(Class.forName(name,false,old));
                Set<String> actual=members(Class.forName(name,false,now));
                n+=expected.size();c++;expected.removeAll(actual);
                if(!expected.isEmpty())throw new AssertionError(name+" missing "+expected);
            }
        }
        System.out.println("ABI "+n+" non-private members preserved across "+c+" replaced core classes");
        old.close();now.close();
    }
}
