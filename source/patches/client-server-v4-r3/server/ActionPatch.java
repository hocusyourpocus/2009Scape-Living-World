import java.util.*;
import jdk.internal.org.objectweb.asm.*;

/** Keep the original question, option order and confirmation body. Bind each to its opening target. */
final class ActionPatch implements Opcodes {
    static final String GUARD="lw4/server/ActionGuard";
    static final String WRITES="lw4/server/SafeWrites", IO="core/net/IoSession";
    static final String ROOM="content/global/skill/construction/RemovalDialogue";
    static final String DECOR="content/global/skill/construction/BuildOptionPlugin$RemoveDialogue";
    static final String PET="content/global/skill/summoning/familiar/DismissDialoguePlugin";
    static final String D="Lcore/game/dialogue/DialoguePlugin;", O="Ljava/lang/Object;";
    static final Map<String,Set<String>> ACCEPTED=Map.of(
        IO,Set.of("o2gtZnqZPauR37dWTa1otyyarVAgekzE+tBEj5s0/gY="),
        ROOM,Set.of("rsj8mfSjTtkBiEJJtUoZUjHYoseYZtLN+1TUOb8nK0M="),
        DECOR,Set.of("0qcCr4GQiEHaSwQB9F3ViSYPn3z+MlBTIdGU15PTQDk="),
        PET,Set.of("QGHnp037pEs9Ajb4JTW8k0bULqcoTWMQk1+KPrPjzhQ=")
    );
    /** Both native methods ignored a failed timed lock, then unlocked a lock owned by a different thread. */
    static byte[] writer(ClassReader in){
        ClassWriter out=new ClassWriter(in,ClassWriter.COMPUTE_MAXS);
        Set<String> changed=new HashSet<>();
        in.accept(new ClassVisitor(ASM6,out){
            @Override public MethodVisitor visitMethod(int a,String name,String desc,String signature,String[] exceptions){
                MethodVisitor m=super.visitMethod(a,name,desc,signature,exceptions);
                boolean enqueue=name.equals("queue")&&desc.equals("(Ljava/nio/ByteBuffer;)V");
                if(!enqueue&&!(name.equals("write")&&desc.equals("()V")))return m;
                changed.add(name);
                m.visitCode();
                m.visitVarInsn(ALOAD,0);
                m.visitVarInsn(ALOAD,0);
                m.visitFieldInsn(GETFIELD,IO,"writingQueue","Ljava/util/List;");
                if(enqueue)m.visitVarInsn(ALOAD,1);
                m.visitMethodInsn(INVOKESTATIC,WRITES,name,"(L"+IO+";Ljava/util/List;"+desc.substring(1),false);
                m.visitInsn(RETURN);
                m.visitMaxs(0,0);
                m.visitEnd();
                return null;
            }
        },0);
        if(changed.size()!=2)throw new IllegalArgumentException("Missing IoSession writer");
        return out.toByteArray();
    }
    static byte[] patch(byte[] bytes) {
        ClassReader in=new ClassReader(bytes);
        if(IO.equals(in.getClassName()))return writer(in);
        ClassWriter out=new ClassWriter(in,ClassWriter.COMPUTE_MAXS);
        String type=in.getClassName();
        int[] sites={0,0};
        in.accept(new ClassVisitor(ASM6,out){
            @Override public void visitEnd(){
                super.visitField(ACC_PRIVATE|ACC_SYNTHETIC,"lw4Guard",O,null,null).visitEnd();
                super.visitEnd();
            }
            @Override public MethodVisitor visitMethod(int a,String name,String desc,String signature,String[] exceptions){
                MethodVisitor original=super.visitMethod(a,name,desc,signature,exceptions);
                boolean open=name.equals("open")&&desc.equals("([Ljava/lang/Object;)Z");
                boolean handle=name.equals("handle")&&desc.equals("(II)Z");
                if(!open&&!handle)return original;
                return new MethodVisitor(ASM6,original){
                    void field(String name,String descriptor){
                        mv.visitVarInsn(ALOAD,0);
                        mv.visitFieldInsn(GETFIELD,type,name,descriptor);
                    }
                    @Override public void visitCode(){
                        super.visitCode();
                        if(handle){
                            sites[1]++;
                            field("lw4Guard",O);
                            mv.visitVarInsn(ALOAD,0);
                            mv.visitVarInsn(ILOAD,2);
                            mv.visitMethodInsn(INVOKESTATIC,GUARD,"allow","("+O+D+"I)Z",false);
                            Label proceed=new Label();
                            mv.visitJumpInsn(IFNE,proceed);
                            mv.visitInsn(ICONST_1);
                            mv.visitInsn(IRETURN);
                            mv.visitLabel(proceed);
                            mv.visitFrame(F_SAME,0,null,0,null);
                        }
                    }
                    @Override public void visitInsn(int op){
                        if(open&&op==IRETURN){
                            sites[0]++;
                            mv.visitInsn(DUP);
                            mv.visitVarInsn(ALOAD,0);
                            mv.visitInsn(SWAP);
                            mv.visitVarInsn(ALOAD,0);
                            if(ROOM.equals(type)){
                                field("room","Lcontent/global/skill/construction/Room;");
                                field("plane","I");
                                field("pos","[I");
                            }else{
                                if(DECOR.equals(type))field("object","Lcore/game/node/scenery/Scenery;");
                                else mv.visitInsn(ACONST_NULL);
                                mv.visitInsn(ICONST_M1);
                                mv.visitInsn(ACONST_NULL);
                            }
                            mv.visitMethodInsn(INVOKESTATIC,GUARD,"capture","(Z"+D+O+"I[I)"+O,false);
                            mv.visitFieldInsn(PUTFIELD,type,"lw4Guard",O);
                        }
                        super.visitInsn(op);
                    }
                };
            }
        },0);
        if(sites[0]<1||sites[1]!=1)throw new IllegalArgumentException("Unrecognized dialogue "+type);
        return out.toByteArray();
    }
}
