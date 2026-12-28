import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;

/** Standalone fixture checks for the offline patcher. Does not load the game. */
public final class InstallerChecks {
    static void check(boolean condition,String text){
        if(!condition)throw new AssertionError(text);
        System.out.println("OK "+text);
    }
    static void rejected(Path source,Path output,Path hooks,String error)throws Exception{
        try{
            PatchServer.main(new String[]{source.toString(),output.toString(),hooks.toString()});
            throw new AssertionError("Expected refusal "+error);
        }catch(IOException expected){
            check(expected.getMessage().contains(error),error);
        }
    }
    public static void main(String[] args)throws Exception {
        Path source=Path.of(args[0]),patched=Path.of(args[1]),hooks=Path.of(args[2]);
        Path directory=Files.createTempDirectory(patched.toAbsolutePath().getParent(),"offline-installer-");
        Path destination=directory.resolve("never-written.jar"), wrong=directory.resolve("wrong.jar");
        try{
            int changed=0, same=0;
            try(JarFile a=new JarFile(source.toFile());JarFile b=new JarFile(patched.toFile())){
                for(Enumeration<JarEntry> entries=a.entries();entries.hasMoreElements();){
                    JarEntry before=entries.nextElement();
                    String name=before.getName();
                    JarEntry after=b.getJarEntry(name);
                    if(after==null)throw new AssertionError("Missing entry "+name);
                    try(InputStream old=a.getInputStream(before); InputStream fresh=b.getInputStream(after)){
                        if(Arrays.equals(old.readAllBytes(),fresh.readAllBytes()))same++;
                        else{
                            if(!name.endsWith(".class")||(!PatchServer.DIGESTS.containsKey(name.substring(0,name.length()-6))
                                && !PopulationPatch.ACCEPTED.containsKey(name.substring(0,name.length()-6))
                                && !ActionPatch.ACCEPTED.containsKey(name.substring(0,name.length()-6))))
                                throw new AssertionError("Unexpected change "+name);
                            changed++;
                        }
                    }
                }
                check(changed==20 && same+changed==a.size(),same+" original entries byte-identical, 20 edited classes");
                check(b.size()==a.size()+PatchServer.additions().size(),"10 added hook classes");
                for(String addition: PatchServer.additions()){
                    String name=addition+".class";
                    try(InputStream input=b.getInputStream(b.getJarEntry(name))){
                        if(!Arrays.equals(input.readAllBytes(),Files.readAllBytes(hooks.resolve(name))))
                            throw new AssertionError("Hook mismatch "+name);
                    }
                }
            }
            rejected(patched,destination,hooks,"Already patched");
            rejected(source,patched,hooks,"Output already exists");
            try(JarOutputStream stream=new JarOutputStream(Files.newOutputStream(wrong))){
                for(String type:PatchServer.DIGESTS.keySet()){
                    stream.putNextEntry(new JarEntry(type+".class"));stream.write(0);stream.closeEntry();
                }
            }
            rejected(wrong,destination,hooks,"Unsupported revision");
            check(!Files.exists(destination),"failed installations produce no output");
        } finally {
            Files.deleteIfExists(wrong);
            Files.deleteIfExists(directory);
        }
    }
}
