import java.io.*;
import java.util.jar.*;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.nashorn.api.tree.Parser;

/** Read and parse the actual script operands. Never evaluate either script or start a world. */
@SuppressWarnings("removal")
public final class ResidentScriptChecks implements Opcodes {
    static String program(JarFile jar, String type)throws Exception {
        StringBuilder data=new StringBuilder();
        try(InputStream source=jar.getInputStream(jar.getJarEntry(type+".class"))){
            new ClassReader(source).accept(new ClassVisitor(ASM6){
                @Override public MethodVisitor visitMethod(int a,String name,String d,String signature,String[] ex){
                    if(!name.equals("register")||!d.equals("()V"))return null;
                    return new MethodVisitor(ASM6){
                        boolean reading;
                        @Override public void visitMethodInsn(int op,String owner,String method,String descriptor,boolean iface){
                            if(method.equals("getEngineByName"))reading=true;
                            if(method.equals("eval"))reading=false;
                        }
                        @Override public void visitLdcInsn(Object value) {
                            if(reading&&value instanceof String)data.append((String)value);
                        }
                    };
                }
            },ClassReader.SKIP_FRAMES);
        }
        return data.toString();
    }
    static void check(boolean assertion,String label) {
        if(!assertion)throw new AssertionError(label);
        System.out.println("OK "+label);
    }
    static void guardedEvent(JarFile jar,String type,String method,Set<Integer> expected)throws Exception{
        Set<Integer> skipped=new TreeSet<>();
        try(InputStream source=jar.getInputStream(jar.getJarEntry(type+".class"))){
            new ClassReader(source).accept(new ClassVisitor(ASM6){
                @Override public MethodVisitor visitMethod(int access,String name,String desc,String signature,String[] exceptions){
                    if(!method.equals(name))return null;
                    return new MethodVisitor(ASM6){
                        int size,guard;
                        Label end;
                        boolean spawns;
                        @Override public void visitIntInsn(int op,int value){if(op==BIPUSH)size=value;}
                        @Override public void visitMethodInsn(int op,String owner,String method,String desc,boolean iface){
                            if(owner.equals(PopulationPatch.HOOK)&&method.equals("skipCrew"))guard=size;
                            if(end!=null&&(method.equals("new")||method.startsWith("createPestControlTestBot")))spawns=true;
                        }
                        @Override public void visitJumpInsn(int op,Label target){
                            if(guard>0&&end==null&&op==IFNE)end=target;
                        }
                        @Override public void visitLabel(Label label){
                            if(label==end){
                                if(spawns)skipped.add(guard);
                                guard=0;end=null;spawns=false;
                            }
                        }
                    };
                }
            },ClassReader.SKIP_FRAMES);
        }
        check(skipped.equals(expected),type+" gate jumps past helper creation "+expected);
    }
    public static void main(String[] args)throws Exception{
        Parser parser=Parser.create();
        try(JarFile before=new JarFile(args[0]);JarFile after=new JarFile(args[1])){
            guardedEvent(after,PopulationPatch.STAR,"fire",Set.of(3));
            guardedEvent(after,PopulationPatch.PEST,"handle",Set.of(36,51));
            for(String type:List.of(PopulationPatch.ECON,PopulationPatch.SKIRMISH)){
                boolean match=type.equals(PopulationPatch.SKIRMISH);
                String old=program(before,type), updated=program(after,type);
                String label=match?"skirmish":"economy";
                check(!old.isEmpty()&&updated.equals(PopulationPatch.script(old,match)),label+" complete script assembly");
                check(parser.parse(label+".js",updated,null)!=null,label+" syntax");
                int count=updated.split("lw4.server.Population",-1).length-1;
                check(count==(match?3:14),label+" admission gates "+count);
                if(!match)check(updated.contains("new ScriptAPI(r.b).sendChat(String(t));")
                    && !updated.contains("new ScriptAPI(r.b).sendChat(String(t).slice("),
                    "complete economy reply passed to ScriptAPI");
            }
            String path="local/livingworld/Autonomy11.js";
            try(InputStream original=before.getInputStream(before.getJarEntry(path));
                InputStream result=after.getInputStream(after.getJarEntry(path))){
                check(Arrays.equals(original.readAllBytes(),result.readAllBytes()),"unchanged resident controller and switch");
            }
        }
    }
}
