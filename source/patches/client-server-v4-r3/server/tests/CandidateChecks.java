import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Check the installer candidate allowlist without invoking or loading any JAR code. */
public final class CandidateChecks {
    static void check(boolean valid,String name){
        if(!valid)throw new AssertionError(name);
        System.out.println("OK "+name);
    }
    public static void main(String[] args)throws Exception {
        Path folder=Path.of(args[0]),scratch=Path.of(args[1]);
        for(String name:List.of("enabled","disabled","control"))
            check(V4Candidates.accepts(folder.resolve(name+".jar")),name+" accepted");
        for(int i=2;i<args.length;i++){
            Path extra=Path.of(args[i]);
            check(V4Candidates.accepts(extra),extra.getFileName()+" accepted");
        }
        Path copy=Files.createTempFile(scratch,"cohort-",".jar");
        try{
            for(boolean alter:List.of(false,true)){
                try(ZipFile source=new ZipFile(folder.resolve("enabled.jar").toFile());
                    ZipOutputStream out=new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(copy)))){
                    out.setLevel(0);
                    var entries=Collections.list(source.entries());
                    Collections.reverse(entries);
                    for(ZipEntry entry:entries){
                        ZipEntry next=new ZipEntry(entry.getName());
                        next.setTime(946684800000L);
                        out.putNextEntry(next);
                        try(InputStream in=source.getInputStream(entry)){
                            if(alter && entry.getName().equals("local/livingworld/Autonomy11.js"))out.write(in.read()^1);
                            in.transferTo(out);
                        }
                        out.closeEntry();
                    }
                }
                check(V4Candidates.accepts(copy)!=alter,alter?"one-byte controller change rejected":
                        "same entries with new times, compression and order accepted");
            }
            Files.writeString(copy,"invalid");
            check(!V4Candidates.accepts(copy),"invalid archive rejected");
        }finally{ Files.deleteIfExists(copy); }
    }
}
