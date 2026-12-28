import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;
import java.net.*;
import jdk.internal.org.objectweb.asm.*;

/** Offline Java 11 installer. Validate every edited class, then copy to a NEW file.
 * Never extracts a server, boots a server, signs it or starts a class initializer.
 */
public final class PatchServer implements Opcodes {
    static final String COMMAND = "core/game/system/command/CommandSystem";
    static final String PLAYER = "core/game/node/entity/player/Player";
    static final String SHOP = "core/game/shops/Shop";
    static final String ENTITY = "core/game/node/entity/Entity";
    static final String BANK = "content/global/handlers/iface/bank/BankInterface";
    static final String X = "content/global/handlers/iface/bank/BankUtils$transferX$1";
    static final String DROP = "core/game/global/action/DropListener$Companion";
    static final String QUEUE = DROP + "$handleDropAction$1";
    static final String CHAT = "core/game/world/update/flag/context/ChatMessage";
    static final String PROCESSOR = "core/net/packet/PacketProcessor";
    static final String HOOK = "lw4/server/ServerV4";
    static final String P = "L"+PLAYER+";", E = "L"+ENTITY+";", S = "Ljava/lang/String;";
    static final String O = "Ljava/lang/Object;", I = "Lcore/game/node/item/Item;";
    static final String N = "Lcore/game/node/Node;", D = "Lcore/game/dialogue/DialogueAction;";
    static final String F = "Lkotlin/jvm/functions/Function0;", V = "("+P+")V";
    static final String API = "core/api/ContentAPIKt";
    static final String PACKET = "(Lcore/net/packet/in/Packet;)";
    static final String[] HOOKS = {"","$Session","$Request","$Transfer","$Target"};
    static List<String> additions() {
        List<String> classes=new ArrayList<>();
        for(String suffix:HOOKS)classes.add(HOOK+suffix);
        Collections.addAll(classes,PopulationPatch.FILES);
        classes.add(ActionPatch.GUARD);
        classes.add(ActionPatch.WRITES);
        return classes;
    }
    static final Map<String,String> DIGESTS = Map.ofEntries(
        Map.entry(SHOP,"uPDMiPtPCf3bj3HMwG4B+lb8VcX25BwACpof0G4tolU="),
        Map.entry(COMMAND,"opRlfrofqDJ7PiMgjABVfRzUmFsZOPgZoE0gWyVsyvc="),
        Map.entry(PLAYER,"35HboL0WYVwksujmdjPJBvEbmBqBEK1/nj177YrrZG0="),
        Map.entry(ENTITY,"85aKJ4mIucC6q95IKAT3TEvq5Sc3kyR2tFLLQbZcFdw="),
        Map.entry(BANK,"7NBbo8c/0454A2rAcS/8J6FYOV+MltfHw5XnPMUob7g="),
        Map.entry(X,"5hdfnU0142mAQe9lGGAQ7z+WONybMHqQ+2yTB9aOHow="),
        Map.entry(DROP,"WPuZ7+MFDP5WUJ0tfLgzqtsGLp+i7cnhlQLO1JmeZyE="),
        Map.entry(QUEUE,"PPQClMHFKfrbwLi04JrJ/FdCEaEo5C8QDZGwqpcFauA="),
        Map.entry(CHAT,"vm5vWgqZmhsMLNeVUCnOPpZ+jcdxpGLQ1TgNcbY0jb0="),
        Map.entry(PROCESSOR,"65CZBHwyETehU+FLoUCrypO3zL3+HfTtn+5MiNaVGdY="),
        Map.entry("core/game/system/MoneyPouch","QqC9CcP+EpLdMdjUJK9AqzwcFaIGB9Y5E5RmK3/ko+o="),
        Map.entry("core/game/container/impl/BankContainer","UTviFfWbZu+mpZAZzkPFa0SXQFYvz22V9SRVVBpRIKo=")
    );
    static final Set<String> REQUIRED = Set.of("command","logout","tick","speech","chatLength",
        "handleBankMenu","handleInventoryMenu","optedIn","snapshot","transfer","confirmDrop","option",
        "guardDestroy","reply","queued","stale","escape","residentShop");
    static void call(MethodVisitor mv,String name,String desc) {
        mv.visitMethodInsn(INVOKESTATIC,HOOK,name,desc,false);
    }
    static void same(MethodVisitor mv,Label target) {
        mv.visitLabel(target);
        mv.visitFrame(F_SAME,0,null,0,null);
    }
    static void field(MethodVisitor mv,String owner,String field,String desc) {
        mv.visitVarInsn(ALOAD,0);
        mv.visitFieldInsn(GETFIELD,owner,field,desc);
    }
    static void guarded(MethodVisitor mv,boolean bool) {
        Label normal=new Label();
        mv.visitJumpInsn(IFEQ,normal);
        if(bool) mv.visitInsn(ICONST_1);
        mv.visitInsn(bool ? IRETURN : RETURN);
        same(mv,normal);
    }

    static byte[] patch(byte[] source, Set<String> sites) {
        ClassReader reader=new ClassReader(source);
        String type=reader.getClassName();
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(ASM6,writer){
            @Override public void visitEnd(){
                if(type.equals(X)||type.equals(QUEUE))
                    super.visitField(ACC_PRIVATE | ACC_FINAL | ACC_SYNTHETIC, "lw4Target", O, null, null).visitEnd();
                if(type.equals(BANK)){
                    MethodVisitor helper=super.visitMethod(ACC_PRIVATE|ACC_SYNTHETIC,"lw4TransferSearch",V,null,null);
                    helper.visitCode();
                    helper.visitVarInsn(ALOAD,1);
                    call(helper,"optedIn","("+P+")Z");
                    guarded(helper,false);
                    helper.visitVarInsn(ALOAD,0);
                    helper.visitVarInsn(ALOAD,1);
                    helper.visitMethodInsn(INVOKESPECIAL,BANK,"resetSearch",V,false);
                    helper.visitInsn(RETURN);
                    helper.visitMaxs(0,0); helper.visitEnd();
                    sites.add("optedIn");
                }
                super.visitEnd();
            }
            @Override public MethodVisitor visitMethod(int access,String name,String desc,String signature,String[] exceptions) {
                MethodVisitor base=super.visitMethod(access,name,desc,signature,exceptions);
                String method=name+desc;
                boolean menu=type.equals(BANK)&&(name.equals("handleBankMenu")||name.equals("handleInventoryMenu"))
                    && desc.equals("("+P+"Lcore/game/component/Component;IIII)Z");
                boolean drop=type.equals(DROP)&&method.equals("handleDropAction("+P+N+")Z");
                boolean tick=type.equals(ENTITY)&&method.equals("tick()V");
                boolean shop=type.equals(SHOP)&&method.equals("openDirect21"+V);
                boolean escape=type.equals(PROCESSOR)&&method.equals("processCloseIface(Lcore/net/packet/in/Packet$CloseIface;)V");
                boolean snapshot=type.equals(X)&&method.equals("<init>(Z"+P+"I"+F+")V");
                boolean queued=type.equals(QUEUE)&&method.equals("<init>("+P+I+")V");
                boolean chat=type.equals(CHAT)&&method.equals("<init>("+P+S+"II)V");
                boolean speech=type.equals(ENTITY)&&method.equals("sendChat("+S+")Z");
                boolean logout=type.equals(PLAYER)&&(method.equals("clear()V")||method.equals("finishClear()V"));
                boolean command=type.equals(COMMAND)&&method.equals("parse("+P+S+")Z");
                boolean transfer=type.equals(X)&&method.equals("invoke("+O+")V");
                boolean stale=type.equals(QUEUE)&&method.equals("invoke(I)Ljava/lang/Boolean;");
                boolean reply=type.equals(PROCESSOR)&&method.equals("closeForReply27"+PACKET+"Z");
                if(!(menu||drop||tick||shop||escape||snapshot||queued||chat||speech||logout||command||transfer||stale||reply)) return base;

                return new MethodVisitor(ASM6,base){
                    void hook(String methodName,String descriptor){
                        sites.add(methodName);
                        call(mv,methodName,descriptor);
                    }
                    @Override public void visitCode(){
                        super.visitCode();
                        if(command||drop){
                            mv.visitVarInsn(ALOAD,1); mv.visitVarInsn(ALOAD,2);
                            hook(command?"command":"confirmDrop","("+P+(command?S:N)+")Z");
                            guarded(mv,true);
                        } else if(escape){
                            mv.visitVarInsn(ALOAD,1);
                            hook("escape",PACKET+"V");
                        } else if(logout||reply){
                            mv.visitVarInsn(ALOAD,0);
                            hook(logout?"logout":"reply",logout?V:PACKET+"V");
                        } else if(transfer){
                            field(mv,X,"$player",P); field(mv,X,"$slot","I"); field(mv,X,"$withdraw","Z");
                            field(mv,X,"lw4Target",O); mv.visitVarInsn(ALOAD,1); field(mv,X,"$after",F);
                            hook("transfer","("+P+"IZ"+O+O+F+")Z");
                            guarded(mv,false);
                        } else if(stale){
                            field(mv,QUEUE,"$player",P); field(mv,QUEUE,"lw4Target",O);
                            hook("stale","("+P+O+")Z");
                            Label normal=new Label(); mv.visitJumpInsn(IFEQ,normal);
                            field(mv,QUEUE,"$player",P);
                            mv.visitMethodInsn(INVOKESTATIC,API,"stopExecuting","("+E+")Z",false);
                            mv.visitMethodInsn(INVOKESTATIC,"java/lang/Boolean","valueOf","(Z)Ljava/lang/Boolean;",false);
                            mv.visitInsn(ARETURN);
                            same(mv,normal);
                        } else if(speech||chat){
                            if(chat)mv.visitVarInsn(ALOAD,2);
                            mv.visitVarInsn(ALOAD,chat?1:0); mv.visitVarInsn(ALOAD,chat?2:1);
                            hook("speech","("+E+S+")"+S);
                            if(chat){
                                mv.visitInsn(DUP); mv.visitVarInsn(ASTORE,2);
                                mv.visitVarInsn(ILOAD,4);
                                hook("chatLength","("+S+S+"I)I");
                                mv.visitVarInsn(ISTORE,4);
                            }else mv.visitVarInsn(ASTORE,1);
                        }
                    }
                    @Override public void visitInsn(int opcode){
                        if(opcode==RETURN && shop){
                            mv.visitVarInsn(ALOAD,1);
                            hook("residentShop",V);
                        }else if(opcode==RETURN && (snapshot||queued)){
                            mv.visitVarInsn(ALOAD,0);
                            {
                                if(snapshot){
                                    mv.visitVarInsn(ALOAD,2); mv.visitVarInsn(ILOAD,3); mv.visitVarInsn(ILOAD,1);
                                    hook("snapshot","("+P+"IZ)"+O);
                                } else {
                                    mv.visitVarInsn(ALOAD,1); mv.visitVarInsn(ALOAD,2);
                                    hook("queued","("+P+I+")"+O);
                                }
                                mv.visitFieldInsn(PUTFIELD,type,"lw4Target",O);
                            }
                        }
                        super.visitInsn(opcode);
                    }
                    @Override public void visitMethodInsn(int code,String owner,String target,String descriptor,boolean iface){
                        if(tick && owner.equals("core/game/world/update/UpdateMasks") && target.equals("prepare")
                                && descriptor.equals("("+E+")V")){
                            // The original prepare() closes registration. Deliver this tick's gesture before it.
                            mv.visitInsn(DUP);
                            hook("tick",descriptor);
                            super.visitMethodInsn(code,owner,target,descriptor,iface);
                        } else if(menu && owner.equals(BANK) && target.equals("resetSearch") && descriptor.equals(V)){
                            sites.add(name);
                            super.visitMethodInsn(code,owner,"lw4TransferSearch",descriptor,iface);
                        } else if(drop && owner.equals(API) && target.equals("getUsedOption") && descriptor.equals("("+P+")"+S)){
                            hook("option",descriptor);
                        } else if(drop && owner.equals(API) && target.equals("addDialogueAction") && descriptor.equals("("+P+D+")V")){
                            mv.visitVarInsn(ALOAD,4);
                            hook("guardDestroy","("+P+D+I+")V");
                        } else super.visitMethodInsn(code,owner,target,descriptor,iface);
                    }
                };
            }
        },0);
        return writer.toByteArray();
    }

    static Map<String,byte[]> prepare(JarFile jar,Path hooks) throws Exception {
        if(jar.stream().anyMatch(e->e.getName().startsWith("lw4/server/")||
            e.getName().matches("(?i)META-INF/[^/]+\\.(SF|RSA|DSA|EC)")))
            throw new IOException("Already patched or signed server");
        Map<String,byte[]> changed=new LinkedHashMap<>();
        Set<String> sites=new TreeSet<>();
        MessageDigest sha=MessageDigest.getInstance("SHA-256");
        for(String type:DIGESTS.keySet()){
            String file=type+".class";
            JarEntry entry=jar.getJarEntry(file);
            if(entry==null) throw new IOException("Missing "+type);
            byte[] source;
            try(InputStream is=jar.getInputStream(entry)){source=is.readAllBytes();}
            if(!Base64.getEncoder().encodeToString(sha.digest(source)).equals(DIGESTS.get(type)))
                throw new IOException("Unsupported revision of "+type);
            if(type.endsWith("/MoneyPouch")||type.endsWith("/BankContainer"))continue;
            changed.put(file,patch(source,sites));
        }
        if(!REQUIRED.equals(sites))throw new IOException("Unexpected hook coverage: "+sites);
        Map<String,Set<String>> extensions=new LinkedHashMap<>(PopulationPatch.ACCEPTED);
        extensions.putAll(ActionPatch.ACCEPTED);
        for(var sourceEntry:extensions.entrySet()){
            String name=sourceEntry.getKey()+".class";
            JarEntry entry=jar.getJarEntry(name);
            if(entry==null)throw new IOException("Missing "+name);
            byte[] data;
            try(InputStream in=jar.getInputStream(entry)){data=in.readAllBytes();}
            if(!sourceEntry.getValue().contains(Base64.getEncoder().encodeToString(sha.digest(data))))
                throw new IOException("Unsupported revision of "+name);
            changed.put(name,ActionPatch.ACCEPTED.containsKey(sourceEntry.getKey())?ActionPatch.patch(data):PopulationPatch.patch(data));
        }
        for(String name:additions()) {
            byte[] source=Files.readAllBytes(hooks.resolve(name+".class"));
            if(!name.equals(new ClassReader(source).getClassName()))throw new IOException("Wrong hook "+name);
            changed.put(name+".class",source);
        }
        System.out.println("Validated "+(DIGESTS.size()+extensions.size())+" source classes and "+sites.size()+" UI hooks plus native dialogue guards and resident admission");
        return changed;
    }
    static void verify(Path file,Set<String> changes) throws Exception {
        try(URLClassLoader loader=new URLClassLoader(new URL[]{file.toUri().toURL()},ClassLoader.getPlatformClassLoader())){
            for(String cls:changes){
                Class<?> type=Class.forName(cls.substring(0,cls.length()-6).replace('/','.'),false,loader);
                type.getDeclaredConstructors();
                type.getDeclaredMethods();
            }
        }
    }
    static void copy(JarFile original,Path file,Map<String,byte[]> changes)throws Exception {
        try(JarOutputStream out=new JarOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))){
            out.setLevel(3);
            for(Enumeration<JarEntry> entries=original.entries();entries.hasMoreElements();) {
                JarEntry previous=entries.nextElement();
                JarEntry next=new JarEntry(previous.getName());
                next.setTime(previous.getTime());
                out.putNextEntry(next);
                byte[] data=changes.get(previous.getName());
                if(data!=null)out.write(data);
                else try(InputStream in=original.getInputStream(previous)){in.transferTo(out);}
                out.closeEntry();
            }
            for(String addition:additions()){
                String name=addition+".class";
                JarEntry entry=new JarEntry(name);
                entry.setTime(946684800000L);
                out.putNextEntry(entry); out.write(changes.get(name)); out.closeEntry();
            }
        }
    }
    public static void main(String[] args) throws Exception{
        if(args.length!=3)throw new IllegalArgumentException("PatchServer <input.jar> <new.jar> <hooks-dir>");
        Path input=Path.of(args[0]), output=Path.of(args[1]).toAbsolutePath(), hooks=Path.of(args[2]);
        if(Files.exists(output,LinkOption.NOFOLLOW_LINKS)) throw new IOException("Output already exists");
        try(JarFile jar=new JarFile(input.toFile())){
            Map<String,byte[]> changes=prepare(jar,hooks);
            Path staging=Files.createTempFile(output.getParent(),"lw4-server-", ".jar");
            try{
                copy(jar,staging,changes);
                verify(staging,changes.keySet());
                Files.move(staging,output);
                System.out.println("Verified and wrote "+changes.size()+" changed or added classes");
            }finally{ Files.deleteIfExists(staging); }
        }
    }
}
