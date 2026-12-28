import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

/** Exact edition checking is done by the builder prior to invocation. Emit changed classes only. */
public final class Patch16 {
 static MethodInsnNode call(String owner,String name,String signature){return new MethodInsnNode(INVOKESTATIC,owner,name,signature,false);}
 static MethodInsnNode call(String name,String signature){return call("rt4/Purse16",name,signature);}
 static AbstractInsnNode a(int n){return new VarInsnNode(ALOAD,n);}
 static AbstractInsnNode i(int n){return new VarInsnNode(ILOAD,n);}
 static InsnList args(AbstractInsnNode... nodes){InsnList x=new InsnList();for(AbstractInsnNode n:nodes)x.add(n);return x;}
 static void guard(MethodNode m,InsnList x){
  LabelNode next=new LabelNode();x.add(new JumpInsnNode(IFEQ,next));x.add(new InsnNode(RETURN));x.add(next);m.instructions.insert(x);
 }
 static void replace(MethodNode m,InsnList body){
  m.instructions=body;m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
 }
 public static void main(String[] args)throws Exception{
  String type=args[2];int hits=0;
  List<String> names=new ArrayList<>(Arrays.asList("rt4/Keyboard","rt4/LoginManager","rt4/Chat","plugin/PluginRepository","rt4/client"));
  if(type.equals("V4")){names.add("rt4/V4");names.add("rt4/V4Layer");}
  if(type.equals("server"))names=List.of("lw4/server/ServerV4");
  try(ZipFile source=new ZipFile(args[0])){
   for(String name:names){
    String file=name+".class";ClassNode c=new ClassNode();
    try(var in=source.getInputStream(source.getEntry(file))){new ClassReader(in).accept(c,ClassReader.EXPAND_FRAMES);}
    int start=hits;
    for(MethodNode m:c.methods){
     String method=name+"."+m.name;
     if(method.equals("rt4/Keyboard.keyPressed")){guard(m,args(a(1),call("key","(Ljava/awt/event/KeyEvent;)Z")));hits++;}
     if(method.equals("rt4/LoginManager.method1841")){m.instructions.insert(call("frame","()V"));if(type.equals("V4"))m.instructions.insert(call("rt4/Purse16V4","observe","()V"));hits++;}
     if(method.equals("plugin/PluginRepository.OnLogin")||method.equals("plugin/PluginRepository.OnLogout")){
      m.instructions.insert(call("reset","()V"));if(type.equals("V4"))m.instructions.insert(call("rt4/Purse16V4","clear","()V"));hits++;
     }
     if(method.equals("rt4/client.setGameState")&&m.desc.equals("(I)V")){
      LabelNode next=new LabelNode();
      InsnList b=args(i(0),new IntInsnNode(BIPUSH,30),new JumpInsnNode(IF_ICMPEQ,next),call("reset","()V"));
      if(type.equals("V4"))b.add(call("rt4/Purse16V4","clear","()V"));b.add(next);m.instructions.insert(b);hits++;
     }
     if(method.equals("rt4/Chat.add")&&m.desc.startsWith("(II")){
      guard(m,args(i(1),a(2),a(4),call("packet","(ILrt4/JagString;Lrt4/JagString;)Z")));hits++;
     }
     if(method.equals("rt4/V4.packet")){
      replace(m,args(i(0),a(1),a(2),call("rt4/Purse16V4","packet",m.desc),new InsnNode(IRETURN)));hits++;
     }
     if(method.equals("rt4/V4Layer.shortGP")){
      replace(m,args(new VarInsnNode(LLOAD,0),call("compact",m.desc),new InsnNode(ARETURN)));hits++;
     }
     if(method.equals("lw4/server/ServerV4.balance")){
      replace(m,args(a(0),call("lw4/server/Balance16","balance",m.desc),new InsnNode(ARETURN)));hits++;
     }
     if(method.equals("lw4/server/ServerV4.packet")&&m.desc.startsWith("(I")){
      replace(m,args(i(0),new InsnNode(I2L),a(1),i(2),call("lw4/server/Balance16","packet","(JLjava/lang/String;Z)Ljava/lang/String;"),new InsnNode(ARETURN)));hits++;
     }
    }
    if(hits==start)throw new IllegalStateException("No hook in "+name);
    ClassWriter out=new ClassWriter(type.equals("server")?ClassWriter.COMPUTE_MAXS:(ClassWriter.COMPUTE_FRAMES|ClassWriter.COMPUTE_MAXS));
    c.accept(out);Path dst=Path.of(args[1],file);Files.createDirectories(dst.getParent());Files.write(dst,out.toByteArray());
   }
  }
  if(hits!=(type.equals("V4")?8:type.equals("V3")?6:2))throw new IllegalStateException("Unexpected hook count "+hits);
  System.out.println("Patched "+hits+" ownership and interface sites in "+type);
 }
}
