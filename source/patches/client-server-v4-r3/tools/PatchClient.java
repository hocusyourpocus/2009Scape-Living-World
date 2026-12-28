import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.security.MessageDigest;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

/** Offline transformer for the supported V3 client. Never changes the input. */
public final class PatchClient {
 static final String V="rt4/V4", T=V+"Text", M=V+"Menu", S=V+"Skills";
 static final String BASE="5ab31e770e65e22776ba5329398737a69e754d0fab5a220c30f1d9533d1930e7";
 static String sha(Path p)throws Exception{StringBuilder s=new StringBuilder(); for(byte b:MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p)))s.append(String.format("%02x",b&255));return s.toString();}
 static MethodInsnNode call(String owner,String name,String desc){return new MethodInsnNode(INVOKESTATIC,owner,name,desc,false);}
 static VarInsnNode a(int n){return new VarInsnNode(ALOAD,n);}
 static VarInsnNode i(int n){return new VarInsnNode(ILOAD,n);}
 static InsnList args(AbstractInsnNode... ns){InsnList x=new InsnList();for(AbstractInsnNode n:ns)x.add(n);return x;}
 static void guard(MethodNode m,AbstractInsnNode... ns){InsnList x=args(ns);LabelNode l=new LabelNode();x.add(new JumpInsnNode(IFEQ,l));x.add(new InsnNode(RETURN));x.add(l);m.instructions.insert(x);}
 static void hook(MethodNode m,String n,String d){guard(m,a(1),call(V,n,"(Ljava/awt/event/"+d+";)Z"));}
 static final Set<String> types=new HashSet<>(Arrays.asList("rt4/InterfaceList","rt4/Mouse","rt4/Keyboard","rt4/JavaMouseWheel","rt4/LoginManager","rt4/Chat","rt4/Protocol","rt4/ScriptRunner","rt4/Cs1ScriptRunner","rt4/GameShell","rt4/DisplayMode","rt4/GlRenderer","rt4/BufferedImageFrameBuffer","rt4/ImageProducerFrameBuffer","plugin/PluginRepository","plugin/api/API"));
 static final Set<String> applied=new TreeSet<>();
 static boolean lastRead(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n!=null&&n.getOpcode()==ICONST_2;}
 static byte[] edit(byte[] in){
  ClassNode c=new ClassNode();new ClassReader(in).accept(c,ClassReader.EXPAND_FRAMES);
  final String k=c.name.substring(c.name.lastIndexOf('/')+1);
  for(MethodNode m:c.methods){
   String f=k+"."+m.name;InsnList x=m.instructions;
   AbstractInsnNode[] old=x.toArray();
   // Window mode 2 can mean software resize. Remember actual GL state before quit().
   int hadGL=-1;
   if(f.equals("DisplayMode.setWindowMode")&&m.desc.equals("(ZIZIII)V")){
    hadGL=m.maxLocals++;
    x.insert(args(new FieldInsnNode(GETSTATIC,"rt4/GlRenderer","enabled","Z"),new VarInsnNode(ISTORE,hadGL)));
   }
   if(f.equals("ScriptRunner.run")&&m.desc.equals("(ILrt4/HookRequest;)V")){x.insert(args(a(1),call("rt4/V4Bank","before","(Lrt4/HookRequest;)V")));for(AbstractInsnNode r:old)if(r.getOpcode()==RETURN)x.insertBefore(r,args(a(1),call("rt4/V4Bank","after","(Lrt4/HookRequest;)V"),a(1),call("rt4/V4Tabs","after","(Lrt4/HookRequest;)V")));}
   switch(f){
    case "Mouse.mousePressed":hook(m,"mouse","MouseEvent");break;
    case "Keyboard.keyPressed":hook(m,"key","KeyEvent");break;
    case "Keyboard.keyTyped":hook(m,"typed","KeyEvent");break;
    case "JavaMouseWheel.mouseWheelMoved":hook(m,"wheel","MouseWheelEvent");break;
    case "GameShell.focusLost":x.insert(call(V,"blur","()V"));break;
    case "LoginManager.method1841":x.insert(call(V,"start","()V"));break;
    case "PluginRepository.OnLogout":x.insert(call(V,"reset","()V"));break;
    case "PluginRepository.OnLogin":x.insert(call(V,"login","()V"));break;
    case "Protocol.method843":guard(m,call(M,"process","()Z"));break;
    case "Chat.add":if(m.desc.startsWith("(II"))guard(m,i(1),a(2),a(4),call(V,"packet","(ILrt4/JagString;Lrt4/JagString;)Z"));break;
    case "API.UpdateCameraPitch":case "API.UpdateCameraYaw":
     guard(m,new VarInsnNode(DLOAD,0),new InsnNode(f.endsWith("Yaw")?ICONST_1:ICONST_0),call(V,"rotate","(DZ)Z"));break;
    case "API.UpdateCameraZoom":guard(m,i(0),call(V,"zoom","(I)Z"));break;
    case "Cs1ScriptRunner.renderComponent":x.insert(args(a(3),call(T,"layout","([Lrt4/Component;)V")));break;
    case "ScriptRunner.drawOverheads":x.insert(args(i(2),i(0),i(1),i(4),call(T,"view","(IIII)V")));break;
   }
   if((k.equals("BufferedImageFrameBuffer")||k.equals("ImageProducerFrameBuffer"))&&(m.name.equals("draw")||m.name.equals("drawAt"))){
    int g=m.name.equals("draw")?1:4;
    x.insert(args(a(g),call(V,"graphics","(Ljava/awt/Graphics;)Ljava/awt/Graphics;"),new VarInsnNode(ASTORE,g)));
    for(AbstractInsnNode n:old)if(n.getOpcode()==RETURN)x.insertBefore(n,args(a(g),new MethodInsnNode(INVOKEVIRTUAL,"java/awt/Graphics","dispose","()V",false)));
   }
   boolean speech=false,tracked=false;
   for(AbstractInsnNode n:old){
    if(n.getOpcode()==RETURN){
     if(f.equals("LoginManager.method1841"))x.insertBefore(n,call(V,"render","()V"));
     if(f.equals("ScriptRunner.method3901"))x.insertBefore(n,call(M,"snapshot","()V"));
     if(f.equals("PluginRepository.OnMiniMenuCreate"))x.insertBefore(n,call(S,"menu","()V"));
    }
    if(n instanceof FieldInsnNode){
     FieldInsnNode b=(FieldInsnNode)n;
     if(f.equals("LoginManager.loop")&&b.getOpcode()==PUTSTATIC&&b.owner.equals("rt4/Protocol")&&b.name.equals("length"))x.insert(n,call("rt4/V4Region","header","()V"));
     if(f.equals("ScriptRunner.drawOverheads")&&b.owner.equals("rt4/OverheadChat")&&b.name.equals("messages")&&n.getPrevious()!=null&&n.getOpcode()==GETSTATIC){if(tracked)speech=true;tracked=true;}
     if((f.equals("GameShell.method3662")||f.equals("DisplayMode.setWindowMode"))&&b.getOpcode()==PUTSTATIC&&b.name.equals("canvasHeight")){
      boolean fixed=n.getPrevious().getOpcode()==SIPUSH;
      x.insert(n,args(new InsnNode(fixed?ICONST_0:ICONST_1),call(V,"resize","(Z)V")));
     }
     if(k.equals("GameShell")&&b.getOpcode()==PUTSTATIC&&b.name.equals("canvasScale"))x.insertBefore(n,call(V,"dpi","(D)D"));
     if(f.equals("GlRenderer.init")&&b.getOpcode()==PUTSTATIC&&(b.name.equals("canvasWidth")||b.name.equals("canvasHeight")))x.insertBefore(n,call(V,"logical","(I)I"));
    }
    if(f.equals("Cs1ScriptRunner.renderComponent")&&n instanceof VarInsnNode&&n.getOpcode()==ISTORE&&((VarInsnNode)n).var==14)x.insert(n,args(a(10),i(14),i(12),call(V,"widget","(Lrt4/Component;II)V")));
    if(!(n instanceof MethodInsnNode))continue;
    MethodInsnNode b=(MethodInsnNode)n;String t=b.owner+"."+b.name;
    if(hadGL>=0&&t.equals("rt4/GlRenderer.createAndDestroyContext")){
     x.insertBefore(n,i(hadGL));
     x.set(n,call("rt4/V4Scene","releaseContext","(Ljava/awt/Canvas;Z)V"));
    }
    if(f.equals("Cs1ScriptRunner.renderComponent")&&t.equals("rt4/ScriptRunner.method4326"))x.set(n,call("rt4/V4Scene","draw",b.desc));
    if((k.equals("BufferedImageFrameBuffer")||k.equals("ImageProducerFrameBuffer"))&&t.equals("java/awt/Graphics.drawImage")&&b.desc.equals("(Ljava/awt/Image;IILjava/awt/image/ImageObserver;)Z"))x.set(n,call("rt4/V4Scene","blit","(Ljava/awt/Graphics;Ljava/awt/Image;IILjava/awt/image/ImageObserver;)Z"));
    if(f.equals("ScriptRunner.run")&&t.equals("rt4/VarpDomain.getVarbit"))x.set(n,call("rt4/V4Bank","readVarbit",b.desc));
    if((k.equals("Cs1ScriptRunner")||k.equals("InterfaceList"))&&t.equals("rt4/InterfaceList.method947"))x.set(n,call("rt4/V4Map","hidden",b.desc));
    if(f.equals("LoginManager.loop")&&t.equals("rt4/BufferedSocket.read")&&lastRead(n))x.insert(n,call("rt4/V4Region","checkLogin","()V"));
    if(f.equals("Protocol.readPacketInternal")&&t.equals("rt4/Protocol.readRebuildPacket"))x.insertBefore(n,args(new InsnNode(DUP),call("rt4/V4Region","checkUpdate","(Z)V")));
    if(k.equals("Mouse")&&(t.equals("java/awt/event/MouseEvent.getX")||t.equals("java/awt/event/MouseEvent.getY")))x.insert(n,call(V,"logical","(I)I"));
    if((k.equals("GameShell")||k.equals("DisplayMode"))&&t.equals("java/awt/Canvas.setSize"))x.set(n,call(V,"canvas","(Ljava/awt/Canvas;II)V"));
    if(f.equals("Cs1ScriptRunner.renderComponent")){
     if(t.equals("rt4/WorldMap.method2225"))x.set(n,call(V,"map",b.desc));
     if(t.equals("rt4/MiniMap.render"))x.set(n,call(V,"mini",b.desc));
     if(t.equals("rt4/Font.drawInterfaceText")){x.insertBefore(n,a(10));x.set(n,call(T,"draw","(Lrt4/Font;Lrt4/JagString;IIIIIIIIILrt4/Component;)I"));}
    }
    if(f.equals("LoginManager.method1841")&&(t.equals("rt4/MiniMenu.drawA")||t.equals("rt4/MiniMenu.drawB")))x.set(n,call(M,b.name,b.desc));
    if(f.equals("ScriptRunner.drawOverheads")&&speech&&t.equals("rt4/Font.renderCenter"))x.set(n,call(T,"say","(Lrt4/Font;Lrt4/JagString;IIII)V"));
   }
  }
  ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_FRAMES|ClassWriter.COMPUTE_MAXS){protected String getCommonSuperClass(String a,String b){try{ClassLoader cl=PatchClient.class.getClassLoader();Class<?> x=Class.forName(a.replace('/','.'),false,cl),y=Class.forName(b.replace('/','.'),false,cl);if(x.isAssignableFrom(y))return a;if(y.isAssignableFrom(x))return b;if(x.isInterface()||y.isInterface())return "java/lang/Object";while(!x.isAssignableFrom(y))x=x.getSuperclass();return x.getName().replace('.','/');}catch(Exception e){throw new IllegalStateException(e);}}};c.accept(out);applied.add(c.name);return out.toByteArray();
 }
 static void entry(ZipOutputStream z,String n,byte[] d)throws Exception{ZipEntry e=new ZipEntry(n);e.setTime(1620000000000L);z.putNextEntry(e);z.write(d);z.closeEntry();}
 public static void main(String[] a)throws Exception{
  Path base=Path.of(a[0]),dst=Path.of(a[1]),hooks=Path.of(a[2]);if(!sha(base).equals(BASE))throw new IOException("Requires original Living World V3 client.jar");
  try(ZipFile z=new ZipFile(base.toFile());ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(dst,StandardOpenOption.CREATE_NEW))){
   boolean descriptor=false;Enumeration<? extends ZipEntry> it=z.entries();
   while(it.hasMoreElements()){ZipEntry e=it.nextElement();String n=e.getName();if(n.equals("META-INF/versions/9/module-info.class")){if(descriptor)continue;descriptor=true;}byte[] b;try(InputStream r=z.getInputStream(e)){b=r.readAllBytes();}
    if(n.endsWith(".class")&&types.contains(n.substring(0,n.length()-6)))b=edit(b);entry(out,n,b);}
   if(!types.equals(applied))throw new IOException("Unsupported base class list "+applied);
   try(var files=Files.walk(hooks)){for(Path p:(Iterable<Path>)files.sorted()::iterator){String n=hooks.relativize(p).toString().replace('\\','/');if(n.startsWith("rt4/V4")&&n.endsWith(".class"))entry(out,n,Files.readAllBytes(p));}}
   if(a.length>3)entry(out,"rt4/v4-atlas.bin",Files.readAllBytes(Path.of(a[3])));
  }
  System.out.println("Client transformed "+applied.size()+" classes. V3 launcher menu and component left intact.");
 }
}
