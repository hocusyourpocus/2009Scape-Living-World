import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

/** Narrow, checked transformations for the exact archived client build. */
public final class OverlayPatcher {
    static final String CFG="rt4/GlobalJsonConfig", TIMING="livingworld/ClientTiming", XP="XPDropPlugin/plugin",
        GAIN="XPDropPlugin/plugin$XPGain", ARRAY="java/util/ArrayList";
    static void check(boolean ok,String what) { if(!ok) throw new IllegalStateException(what); }
    static ClassNode read(byte[] bytes) { ClassNode n=new ClassNode();new ClassReader(bytes).accept(n,0);return n; }
    static byte[] write(ClassNode n) {
        ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_FRAMES|ClassWriter.COMPUTE_MAXS) { @Override protected ClassLoader getClassLoader() { return OverlayPatcher.class.getClassLoader(); } };
        n.accept(w); return w.toByteArray();
    }
    static MethodNode method(ClassNode n,String name,String desc) {
        for(MethodNode m:n.methods) if(m.name.equals(name)&&m.desc.equals(desc)) return m;
        throw new IllegalStateException("Missing "+n.name+"."+name+desc);
    }
    static AbstractInsnNode next(AbstractInsnNode n) {
        do {n=n.getNext();} while(n!=null && n.getOpcode()<0);return n;
    }
    static AbstractInsnNode prev(AbstractInsnNode n) {
        do {n=n.getPrevious();} while(n!=null && n.getOpcode()<0);return n;
    }
    static InsnList list(AbstractInsnNode... ns){InsnList l=new InsnList();for(AbstractInsnNode n:ns)l.add(n);return l;}
    static VarInsnNode a(int i){return new VarInsnNode(ALOAD,i);}
    static VarInsnNode i(int i){return new VarInsnNode(ILOAD,i);}
    static InsnNode op(int x){return new InsnNode(x);}
    static FieldInsnNode field(int op,String owner,String name,String desc){return new FieldInsnNode(op,owner,name,desc);}
    static MethodInsnNode call(int op,String owner,String name,String desc){return new MethodInsnNode(op,owner,name,desc,false);}
    static void body(MethodNode m,InsnList l) { m.instructions.clear();m.instructions.add(l);m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null; }
    static void patchClient(ClassNode n){
        MethodNode m=method(n,"js5Connect","()V"); int count=0;
        for(AbstractInsnNode x:m.instructions.toArray()) {
            if(x instanceof FieldInsnNode) {
                FieldInsnNode f=(FieldInsnNode)x;
                if(f.getOpcode()==GETFIELD&&f.owner.equals(CFG)&&f.name.equals("server_port")) {
                    AbstractInsnNode b=next(f), c=next(b);
                    if(b instanceof FieldInsnNode && ((FieldInsnNode)b).name.equals("worldListId") && c.getOpcode()==IADD) {
                        f.name="js5_port";m.instructions.remove(b);m.instructions.remove(c);count++;
                    }
                }
            }
        }
        check(count==1,"JS5 port pattern mismatch");
        int blocked=0;
        for(AbstractInsnNode x:m.instructions.toArray()) if(x instanceof MethodInsnNode) {
            MethodInsnNode c=(MethodInsnNode)x;
            if(c.owner.equals("rt4/BufferedSocket")&&c.name.equals("available")&&c.desc.equals("()I")) {
                AbstractInsnNode socket=prev(c),branch2=prev(socket),five=prev(branch2),second=prev(five),branch1=prev(second),first=prev(branch1);
                check(first instanceof FieldInsnNode && ((FieldInsnNode)first).name.equals("gameState") &&
                    branch1.getOpcode()==IFEQ && second instanceof FieldInsnNode && ((FieldInsnNode)second).name.equals("gameState") &&
                    five.getOpcode()==ICONST_5 && branch2.getOpcode()==IF_ICMPEQ,"JS5 blocking pattern mismatch");
                for(AbstractInsnNode q:Arrays.asList(first,branch1,second,five,branch2))m.instructions.remove(q);
                blocked++;
            }
        }
        check(blocked==1,"JS5 nonblocking edit count mismatch");
    }
    static void patchWorldList(ClassNode n) {
        MethodNode m=method(n,"fetch","()I");
        JumpInsnNode stateBranch=null; MethodInsnNode write=null;
        for(AbstractInsnNode x:m.instructions.toArray()) {
            if(x instanceof JumpInsnNode && x.getOpcode()==IF_ICMPNE) {
                AbstractInsnNode b=prev(x),a=prev(b);
                if(a instanceof FieldInsnNode && ((FieldInsnNode)a).name.equals("step") && b.getOpcode()==ICONST_1) {
                    check(stateBranch==null,"WorldList step pattern duplicated");stateBranch=(JumpInsnNode)x;
                }
            }
            if(x instanceof MethodInsnNode) {
                MethodInsnNode c=(MethodInsnNode)x;
                if(c.owner.equals("rt4/BufferedSocket")&&c.name.equals("write")&&c.desc.equals("([BI)V")) {check(write==null,"WorldList write duplicated");write=c;}
            }
        }
        check(stateBranch!=null&&write!=null,"WorldList state/write pattern missing");
        LabelNode step2=stateBranch.label,checkResponse=new LabelNode(),available=new LabelNode();
        stateBranch.label=checkResponse;
        m.instructions.insert(write,list(op(ICONST_4),field(PUTSTATIC,n.name,"step","I"),checkResponse,
            field(GETSTATIC,n.name,"step","I"),op(ICONST_4),new JumpInsnNode(IF_ICMPNE,step2),
            field(GETSTATIC,"rt4/Protocol","socket","Lrt4/BufferedSocket;"),call(INVOKEVIRTUAL,"rt4/BufferedSocket","available","()I"),
            new JumpInsnNode(IFGT,available),op(ICONST_M1),op(IRETURN),available));
    }
    static void patchShell(ClassNode n) {
        MethodNode m=method(n,"configureTargetFPS","()V");
        body(m,list(call(INVOKESTATIC,CFG,"targetFps","()I"),call(INVOKESTATIC,n.name,"setFpsTarget","(I)V"),op(RETURN)));
        MethodNode f=method(n,"setFpsTarget","(I)V");
        f.instructions.insert(list(i(0),call(INVOKESTATIC,CFG,"sanitizeFps","(I)I"),new VarInsnNode(ISTORE,0)));
    }
    static final String DISPLAY="livingworld/DisplaySupport",DIAG="livingworld/ClientDiagnostics",MAP="rt4/WorldMapSafety";
    static void patchShellV2(ClassNode n) {
        patchShell(n);
        body(method(n,"getCurrentDevice","()Ljava/awt/GraphicsDevice;"),list(call(INVOKESTATIC,DISPLAY,"currentDevice","()Ljava/awt/GraphicsDevice;"),op(ARETURN)));
        MethodNode redraw=method(n,"mainRedrawWrapper","()V");
        AbstractInsnNode start=null;
        for(AbstractInsnNode x:redraw.instructions.toArray()) if(x instanceof FieldInsnNode && ((FieldInsnNode)x).name.equals("partialRedraws")){start=x;break;}
        check(start!=null,"Redraw sampling block missing");
        // Preserve the label targeted by the former sampling condition, removing only the obsolete block.
        for(AbstractInsnNode x:redraw.instructions.toArray()) {if(x==start)break;redraw.instructions.remove(x);}
        redraw.instructions.insertBefore(start,list(field(GETSTATIC,n.name,"renderDelta","J"),call(INVOKESTATIC,DIAG,"recordFrame","(J)D"),field(PUTSTATIC,n.name,"framesPerSecond","D")));
        redraw.localVariables=null;
        int transform=0;
        for(AbstractInsnNode x:redraw.instructions.toArray()) if(x instanceof MethodInsnNode && ((MethodInsnNode)x).name.equals("getCurrentDevice")){
            AbstractInsnNode b=next(x),c=next(b),d=next(c);
            check(b instanceof MethodInsnNode && ((MethodInsnNode)b).name.equals("getDefaultConfiguration") &&
                c instanceof MethodInsnNode && ((MethodInsnNode)c).name.equals("getDefaultTransform") &&
                d instanceof MethodInsnNode && ((MethodInsnNode)d).name.equals("getScaleX"),"DPI sequence");
            redraw.instructions.set(x,call(INVOKESTATIC,DISPLAY,"dpiScale","()D"));
            redraw.instructions.remove(b);redraw.instructions.remove(c);redraw.instructions.remove(d);transform++;
        }
        check(transform==1,"DPI edit count");
        MethodNode launch=method(n,"startApplication","(ILjava/lang/String;)V");
        int sizes=0;
        for(AbstractInsnNode x:launch.instructions.toArray()) if(x instanceof FieldInsnNode && x.getOpcode()==PUTSTATIC) {
            String f=((FieldInsnNode)x).name;
            if(f.equals("frameWidth")||f.equals("frameHeight")) {
                AbstractInsnNode value=prev(x);
                check(value instanceof IntInsnNode && ((IntInsnNode)value).operand==(f.equals("frameWidth")?1024:768),"Window size pattern");
                launch.instructions.set(value,call(INVOKESTATIC,DISPLAY,f.equals("frameWidth")?"initialWidth":"initialHeight","()I"));sizes++;
            }
        }
        check(sizes==2,"Window sizing count");
        method(n,"shutdown","(Z)V").instructions.insert(call(INVOKESTATIC,DISPLAY,"saveWindowPreference","()V"));
        MethodNode resize=method(n,"method3662","()V");
        int resizeCount=0;
        for(AbstractInsnNode x:resize.instructions.toArray()) if(x instanceof MethodInsnNode && ((MethodInsnNode)x).owner.equals("rt4/DisplayMode") && ((MethodInsnNode)x).name.equals("getWindowMode")){
            resize.instructions.insertBefore(x,call(INVOKESTATIC,DISPLAY,"sanitizeRuntimeDimensions","()V"));resizeCount++;
        }
        check(resizeCount==1,"runtime resize guard");
        MethodNode add=method(n,"addCanvas","()V");int dpiInit=0;
        for(AbstractInsnNode ins:add.instructions.toArray())if(ins.getOpcode()==RETURN){
            add.instructions.insertBefore(ins,list(call(INVOKESTATIC,DISPLAY,"dpiScale","()D"),field(PUTSTATIC,n.name,"canvasScale","D")));dpiInit++;
        }
        check(dpiInit==1,"initial canvas DPI edit count");
        MethodNode run=method(n,"run","()V");
        int rates=0,sleeps=0;
        for(AbstractInsnNode x:run.instructions.toArray()){
            if(x instanceof FieldInsnNode && x.getOpcode()==GETSTATIC && ((FieldInsnNode)x).name.equals("VARIABLE_RENDER_RATE_NS")){
                run.instructions.insert(x,call(INVOKESTATIC,DISPLAY,"renderInterval","(J)J"));rates++;
            }
            if(x instanceof MethodInsnNode && ((MethodInsnNode)x).owner.equals("rt4/ThreadUtils") && ((MethodInsnNode)x).name.equals("sleep")){
                AbstractInsnNode load=prev(x),store=prev(load),div=prev(store),constant=prev(div),priorLoad=prev(constant);
                check(load.getOpcode()==LLOAD&&store.getOpcode()==LSTORE&&div.getOpcode()==LDIV&&constant instanceof LdcInsnNode&&((LdcInsnNode)constant).cst.equals(1000000L)&&priorLoad.getOpcode()==LLOAD,"Pacing sleep pattern");
                // Wait using ns, refresh the two elapsed clocks after the sleep.
                for(AbstractInsnNode q:Arrays.asList(store,div,constant,priorLoad))run.instructions.remove(q);
                run.instructions.set(x,call(INVOKESTATIC,DISPLAY,"sleepNanos","(J)V"));
                AbstractInsnNode sleep=next(load);
                // Original currentTime=local 8, lastUpdate=2 and lastDraw=4; verify from preceding code below.
                run.instructions.insert(sleep,list(call(INVOKESTATIC,"java/lang/System","nanoTime","()J"),new VarInsnNode(LSTORE,8),
                    new VarInsnNode(LLOAD,8),new VarInsnNode(LLOAD,2),op(LSUB),field(PUTSTATIC,n.name,"updateDelta","J"),
                    new VarInsnNode(LLOAD,8),new VarInsnNode(LLOAD,4),op(LSUB),field(PUTSTATIC,n.name,"renderDelta","J")));
                sleeps++;
            }
        }
        check(rates==2&&sleeps==1,"Engine interval/sleep edits");
    }
    static void patchCheat(ClassNode n) {
        LabelNode continueOriginal=new LabelNode();
        method(n,"execute","(Lrt4/JagString;)V").instructions.insert(list(a(0),call(INVOKESTATIC,DIAG,"command","(Lrt4/JagString;)Z"),
            new JumpInsnNode(IFEQ,continueOriginal),op(RETURN),continueOriginal));
    }
    static void patchTrace(ClassNode n) {
        body(method(n,"report","(Ljava/lang/String;Ljava/lang/Throwable;)V"),list(new LdcInsnNode("client"),a(1),
            call(INVOKESTATIC,DIAG,"recordError","(Ljava/lang/String;Ljava/lang/Throwable;)V"),op(RETURN)));
    }
    static void patchMapRender(ClassNode n,String name,int w,int h) {
        MethodNode original=method(n,name,"(IIII)V");
        String privateName="lw$"+name;
        original.name=privateName;original.access=(original.access&~ACC_PUBLIC)|ACC_PRIVATE;
        MethodNode wrapper=new MethodNode(ACC_PUBLIC|ACC_STATIC,name,"(IIII)V",null,null);
        LabelNode proceed=new LabelNode(),begin=new LabelNode(),end=new LabelNode(),caught=new LabelNode();
        String target=MAP+"$Target";
        wrapper.instructions.add(list(i(w),i(h),call(INVOKESTATIC,MAP,"allow","(II)Z"),new JumpInsnNode(IFNE,proceed),op(RETURN),proceed,
            new TypeInsnNode(NEW,target),op(DUP),call(INVOKESPECIAL,target,"<init>","()V"),new VarInsnNode(ASTORE,4),begin,
            i(0),i(1),i(2),i(3),call(INVOKESTATIC,n.name,privateName,"(IIII)V"),end,op(RETURN),caught,
            new VarInsnNode(ASTORE,5),a(4),a(5),call(INVOKESTATIC,MAP,"failed","(L"+target+";Ljava/lang/RuntimeException;)V"),op(RETURN)));
        wrapper.tryCatchBlocks.add(new TryCatchBlockNode(begin,end,caught,"java/lang/RuntimeException"));
        n.methods.add(wrapper);
        if(n.name.equals("rt4/WorldMap")){
            MethodNode clear=method(n,"clear","(Z)V");
            for(AbstractInsnNode x:clear.instructions.toArray())if(x.getOpcode()==RETURN)clear.instructions.insertBefore(x,call(INVOKESTATIC,MAP,"reset","()V"));
        }
    }
    static void patchClientV3(ClassNode n) {
        patchClient(n);
        MethodNode main=method(n,"main","([Ljava/lang/String;)V");
        int removed=0,filtered=0;
        for(AbstractInsnNode x:main.instructions.toArray()){
            if(x instanceof MethodInsnNode && ((MethodInsnNode)x).owner.equals("java/awt/Frame")&&((MethodInsnNode)x).name.equals("setSize")&&((MethodInsnNode)x).desc.equals("(II)V")){
                AbstractInsnNode h=prev(x),w=prev(h),f=prev(w);
                check(h instanceof IntInsnNode&&((IntInsnNode)h).operand==768&&w instanceof IntInsnNode&&((IntInsnNode)w).operand==1024&&f instanceof FieldInsnNode&&((FieldInsnNode)f).name.equals("frame"),"Legacy window override pattern");
                for(AbstractInsnNode q:Arrays.asList(f,w,h,x))main.instructions.remove(q);removed++;
            }
            if(x.getOpcode()==ARRAYLENGTH){
                AbstractInsnNode a=prev(x),four=next(x),branch=next(four);
                if(a instanceof VarInsnNode&&((VarInsnNode)a).var==0&&four.getOpcode()==ICONST_4&&branch.getOpcode()==IF_ICMPEQ){
                    main.instructions.insertBefore(a,list(a(0),call(INVOKESTATIC,"livingworld/LaunchSettings","gameArgs","([Ljava/lang/String;)[Ljava/lang/String;"),new VarInsnNode(ASTORE,0)));filtered++;
                }
            }
        }
        check(removed==1&&filtered==1,"Startup override/config args edit count");
    }
    // Split initial socket greeting from socket creation so the UI/game tick never blocks waiting for a response.
    static void splitGreeting(ClassNode n,MethodNode m,String state,int pending,boolean gameEndpoint,boolean managementEndpoint) {
        JumpInsnNode step2=null; MethodInsnNode write=null;
        int host=0,port=0;
        for(AbstractInsnNode x:m.instructions.toArray()){
            if(x instanceof JumpInsnNode&&x.getOpcode()==IF_ICMPNE){
                AbstractInsnNode b=prev(x),a=prev(b);
                if(a instanceof FieldInsnNode&&((FieldInsnNode)a).name.equals(state)&&b.getOpcode()==ICONST_2){
                    check(step2==null,"Duplicate greeting step 2");step2=(JumpInsnNode)x;
                }
            }
            if(x instanceof MethodInsnNode){
                MethodInsnNode c=(MethodInsnNode)x;
                if(c.owner.equals("rt4/BufferedSocket")&&c.name.equals("write")&&c.desc.equals("([BI)V")&&write==null)write=c;
                if(c.owner.equals("rt4/SignLink")&&c.name.equals("openSocket")&&managementEndpoint){
                    // Use configured management service, including after retry.
                    AbstractInsnNode portField=prev(c),hostField=prev(portField),link=prev(hostField);
                    check(link instanceof FieldInsnNode&&hostField instanceof FieldInsnNode&&portField instanceof FieldInsnNode,"Management endpoint pattern");
                    m.instructions.insertBefore(link,call(INVOKESTATIC,"rt4/ConnectionSettings","management","()V"));managementEndpoint=false;
                }
            }
            if(gameEndpoint&&x instanceof FieldInsnNode){
                FieldInsnNode f=(FieldInsnNode)x;
                if(f.owner.equals(CFG)&&f.name.equals("ip_management")&&f.getOpcode()==GETFIELD){f.name="ip_address";host++;}
                if(f.owner.equals(CFG)&&f.name.equals("server_port")&&f.getOpcode()==GETFIELD){
                    AbstractInsnNode world=next(f),add=next(world);
                    check(world instanceof FieldInsnNode&&((FieldInsnNode)world).name.equals("worldListId")&&add.getOpcode()==IADD,"Login port pattern");
                    f.name="game_port";m.instructions.remove(world);m.instructions.remove(add);port++;
                }
            }
        }
        check(step2!=null&&write!=null,"Missing greeting pattern");
        if(gameEndpoint)check(host==1&&port==1,"Login endpoint edit count");
        check(!managementEndpoint,"Management socket not found");
        LabelNode step3=step2.label,greeting=new LabelNode(),available=new LabelNode();
        step2.label=greeting;
        m.instructions.insert(write,list(new IntInsnNode(BIPUSH,pending),field(PUTSTATIC,n.name,state,"I"),greeting,
            field(GETSTATIC,n.name,state,"I"),new IntInsnNode(BIPUSH,pending),new JumpInsnNode(IF_ICMPNE,step3),
            field(GETSTATIC,"rt4/Protocol","socket","Lrt4/BufferedSocket;"),call(INVOKEVIRTUAL,"rt4/BufferedSocket","available","()I"),
            new JumpInsnNode(IFGT,available),op(RETURN),available));
    }
    static void patchLogin(ClassNode n) {
        splitGreeting(n,method(n,"loop","()V"),"step",11,true,false);
        splitGreeting(n,method(n,"loopAuto","()V"),"anInt4937",4,false,true);
    }
    static void patchCreate(ClassNode n){
        MethodNode m=method(n,"loop","()V");
        splitGreeting(n,m,"step",4,false,false);
        int calls=0;
        for(AbstractInsnNode x:m.instructions.toArray())if(x instanceof MethodInsnNode&&((MethodInsnNode)x).owner.equals("rt4/SignLink")&&((MethodInsnNode)x).name.equals("openSocket")){
            AbstractInsnNode p=prev(x),h=prev(p),l=prev(h);
            check(p instanceof FieldInsnNode&&h instanceof FieldInsnNode&&l instanceof FieldInsnNode,"Create endpoint pattern");
            m.instructions.insertBefore(l,call(INVOKESTATIC,"rt4/ConnectionSettings","game","()V"));calls++;
        }
        check(calls==1,"Create endpoint edit count");
    }
    static void patchMapList(ClassNode n){
        for(String name:Arrays.asList("method1855","method4332")){
            MethodNode m=method(n,name,name.equals("method1855")?"(I)Z":"(I)V");
            LabelNode ready=new LabelNode();
            if(name.equals("method1855"))m.instructions.insert(list(field(GETSTATIC,n.name,"aBooleanArray130","[Z"),new JumpInsnNode(IFNONNULL,ready),op(ICONST_0),op(IRETURN),ready));
            else m.instructions.insert(list(field(GETSTATIC,n.name,"aBooleanArray130","[Z"),new JumpInsnNode(IFNONNULL,ready),op(RETURN),ready));
        }
    }
    static void patchTimer(ClassNode n) {
        int found=0,clocks=0;
        for(MethodNode m:n.methods) for(AbstractInsnNode x:m.instructions.toArray()) {
            if(x instanceof MethodInsnNode) {
                MethodInsnNode c=(MethodInsnNode)x;
                if(c.owner.equals("java/lang/System")&&c.name.equals("currentTimeMillis")) {
                    c.owner=TIMING;c.name="elapsedMillis";clocks++;
                }
                if(c.owner.equals("java/util/concurrent/TimeUnit")&&c.name.equals("toHours")) {
                    AbstractInsnNode conv=next(c),b=next(conv),r=next(b);
                    check(conv.getOpcode()==L2I && b instanceof IntInsnNode && ((IntInsnNode)b).operand==24 && r.getOpcode()==IREM,"Timer pattern mismatch");
                    m.instructions.remove(b);m.instructions.remove(r);found++;
                }
            }
        }
        check(found==1 && clocks>=2,"Timer edit count mismatch");
        n.fields.add(new FieldNode(ACC_PRIVATE,"lwSessionActive","Z",null,null));
        MethodNode login=new MethodNode(ACC_PUBLIC,"OnLogin","()V",null,null);
        LabelNode done=new LabelNode();
        body(login,list(a(0),field(GETFIELD,n.name,"lwSessionActive","Z"),new JumpInsnNode(IFNE,done),
            a(0),call(INVOKESTATIC,TIMING,"elapsedMillis","()J"),field(PUTFIELD,n.name,"initTime","J"),
            a(0),op(ICONST_1),field(PUTFIELD,n.name,"lwSessionActive","Z"),done,op(RETURN)));
        n.methods.add(login);
        MethodNode logout=new MethodNode(ACC_PUBLIC,"OnLogout","()V",null,null);
        body(logout,list(a(0),op(ICONST_0),field(PUTFIELD,n.name,"lwSessionActive","Z"),
            a(0),op(ACONST_NULL),field(PUTFIELD,n.name,"component","Lrt4/Component;"),op(RETURN)));
        n.methods.add(logout);
        MethodNode reload=new MethodNode(ACC_PUBLIC,"OnPluginsReloaded","()Z",null,null);
        body(reload,list(op(ICONST_1),op(IRETURN)));n.methods.add(reload);
    }
    static void patchMenu(ClassNode n) {
        MethodNode m=method(n,"DrawMiniMenu","(Lplugin/api/MiniMenuEntry;)V");LabelNode ok=new LabelNode();
        m.instructions.insert(list(a(1),call(INVOKESTATIC,"livingworld/MenuSafety","shouldProcess","(Lplugin/api/MiniMenuEntry;)Z"),new JumpInsnNode(IFNE,ok),op(RETURN),ok));
    }
    static void patchXp(ClassNode n) {
        int fields=0;
        for(FieldNode f:n.fields) if(f.name.equals("totalXp")&&f.desc.equals("I")){f.desc="J";fields++;}
        check(fields==1,"XP aggregate field mismatch");
        n.fields.add(new FieldNode(ACC_PRIVATE,"lwMotionRemainder","D",null,null));
        n.fields.add(new FieldNode(ACC_PRIVATE,"lwFrameMovement","I",null,null));
        MethodNode init=method(n,"<init>","()V");
        int filled=0;
        for(AbstractInsnNode x:init.instructions.toArray()) if(x instanceof FieldInsnNode && ((FieldInsnNode)x).name.equals("lastXp")&&x.getOpcode()==PUTFIELD) {
            init.instructions.insert(x,list(a(0),field(GETFIELD,XP,"lastXp","[I"),op(ICONST_M1),call(INVOKESTATIC,"java/util/Arrays","fill","([II)V")));filled++;
        }
        check(filled==1,"XP array initialization mismatch");
        // New skill baseline: -1 means not yet observed; 0 is a valid level.
        MethodNode update=method(n,"OnXPUpdate","(II)V");
        LabelNode end=new LabelNode(),positive=new LabelNode(),noReset=new LabelNode(),tail=new LabelNode(),posDone=new LabelNode();
        body(update,list(
            i(1),new JumpInsnNode(IFLT,end),i(1),a(0),field(GETFIELD,XP,"lastXp","[I"),op(ARRAYLENGTH),new JumpInsnNode(IF_ICMPGE,end),
            i(2),new JumpInsnNode(IFLT,end),
            a(0),field(GETFIELD,XP,"lastXp","[I"),i(1),op(IALOAD),new VarInsnNode(ISTORE,3),
            i(3),i(2),new JumpInsnNode(IF_ICMPEQ,end),
            a(0),field(GETFIELD,XP,"lastXp","[I"),i(1),i(2),op(IASTORE),
            a(0),a(0),field(GETFIELD,XP,"lastXp","[I"),call(INVOKESTATIC,TIMING,"totalXp","([I)J"),field(PUTFIELD,XP,"totalXp","J"),
            i(3),new JumpInsnNode(IFLT,end),i(2),i(3),new JumpInsnNode(IF_ICMPGT,positive),
            // A downward resync invalidates animation queue, not authoritative XP.
            a(0),field(GETFIELD,XP,"activeGains","L"+ARRAY+";"),call(INVOKEVIRTUAL,ARRAY,"clear","()V"),new JumpInsnNode(GOTO,end),
            positive,a(0),field(GETFIELD,XP,"activeGains","L"+ARRAY+";"),call(INVOKEVIRTUAL,ARRAY,"isEmpty","()Z"),new JumpInsnNode(IFEQ,tail),
            a(0),field(GETFIELD,XP,"drawStart","I"),a(0),field(GETFIELD,XP,"drawPadding","I"),op(ISUB),new JumpInsnNode(GOTO,posDone),
            tail,a(0),field(GETFIELD,XP,"activeGains","L"+ARRAY+";"),a(0),field(GETFIELD,XP,"activeGains","L"+ARRAY+";"),
            call(INVOKEVIRTUAL,ARRAY,"size","()I"),op(ICONST_1),op(ISUB),call(INVOKEVIRTUAL,ARRAY,"get","(I)Ljava/lang/Object;"),
            new TypeInsnNode(CHECKCAST,GAIN),call(INVOKEVIRTUAL,GAIN,"getCurrentPos","()I"),
            posDone,new VarInsnNode(ISTORE,4),
            a(0),field(GETFIELD,XP,"activeGains","L"+ARRAY+";"),new TypeInsnNode(NEW,GAIN),op(DUP),i(1),i(2),i(3),op(ISUB),
            i(4),a(0),field(GETFIELD,XP,"drawPadding","I"),op(IADD),call(INVOKESPECIAL,GAIN,"<init>","(III)V"),call(INVOKEVIRTUAL,ARRAY,"add","(Ljava/lang/Object;)Z"),op(POP),
            a(0),call(INVOKESTATIC,TIMING,"elapsedMillis","()J"),field(PUTFIELD,XP,"lastGain","J"),end,op(RETURN)
        ));
        MethodNode logout=method(n,"OnLogout","()V");
        body(logout,list(a(0),op(LCONST_0),field(PUTFIELD,XP,"lastGain","J"),
            a(0),field(GETFIELD,XP,"lastXp","[I"),op(ICONST_M1),call(INVOKESTATIC,"java/util/Arrays","fill","([II)V"),
            a(0),op(LCONST_0),field(PUTFIELD,XP,"totalXp","J"),a(0),op(DCONST_0),field(PUTFIELD,XP,"lwMotionRemainder","D"),
            a(0),field(GETFIELD,XP,"activeGains","L"+ARRAY+";"),call(INVOKEVIRTUAL,ARRAY,"clear","()V"),op(RETURN)));
        MethodNode draw=method(n,"Draw","(J)V");
        int removed=0,movement=0,clock=0;
        for(AbstractInsnNode x:draw.instructions.toArray()) {
            if(x instanceof MethodInsnNode) {
                MethodInsnNode c=(MethodInsnNode)x;
                if(c.owner.equals("java/lang/System")&&c.name.equals("currentTimeMillis")){c.owner=TIMING;c.name="elapsedMillis";clock++;}
                if(c.owner.equals("java/lang/Math")&&c.name.equals("ceil")) {
                    AbstractInsnNode start=prev(c),endConvert=next(c);
                    check(start.getOpcode()==DLOAD && endConvert.getOpcode()==D2I,"XP ceil pattern mismatch");
                    draw.instructions.insertBefore(start,list(a(0),field(GETFIELD,XP,"lwFrameMovement","I")));
                    draw.instructions.remove(start);draw.instructions.remove(c);draw.instructions.remove(endConvert);movement++;
                }
            }
            if(x instanceof FieldInsnNode && ((FieldInsnNode)x).name.equals("totalXp") && x.getOpcode()==GETFIELD) {
                AbstractInsnNode first=prev(prev(x)),last=next(next(next(next(x))));
                check(first.getOpcode()==ALOAD && last instanceof FieldInsnNode && ((FieldInsnNode)last).name.equals("totalXp") && last.getOpcode()==PUTFIELD,"XP obsolete accumulator pattern mismatch");
                AbstractInsnNode y=first;
                while(true){AbstractInsnNode z=y.getNext();draw.instructions.remove(y);if(y==last)break;y=z;}
                removed++;
            }
        }
        check(removed==1&&movement==1&&clock==1,"XP draw patch mismatch");
        // Compute one movement step per frame, retaining fractional pixels.
        draw.instructions.insert(list(a(0),a(0),field(GETFIELD,XP,"lwMotionRemainder","D"),new VarInsnNode(LLOAD,1),
            call(INVOKESTATIC,TIMING,"movement","(DJ)D"),field(PUTFIELD,XP,"lwMotionRemainder","D"),
            a(0),a(0),field(GETFIELD,XP,"lwMotionRemainder","D"),op(D2I),field(PUTFIELD,XP,"lwFrameMovement","I"),
            a(0),a(0),field(GETFIELD,XP,"lwMotionRemainder","D"),a(0),field(GETFIELD,XP,"lwFrameMovement","I"),op(I2D),op(DSUB),field(PUTFIELD,XP,"lwMotionRemainder","D")));
        MethodNode box=method(n,"drawTotalXPBox","()V");
        int format=0;
        for(AbstractInsnNode x:box.instructions.toArray()) if(x instanceof FieldInsnNode && ((FieldInsnNode)x).name.equals("totalXp")) {
            ((FieldInsnNode)x).desc="J";
            AbstractInsnNode y=next(x);
            check(y instanceof MethodInsnNode && ((MethodInsnNode)y).desc.equals("(I)Ljava/lang/String;"),"XP display pattern mismatch");
            ((MethodInsnNode)y).desc="(J)Ljava/lang/String;";format++;
        }
        check(format==1,"XP display count mismatch");
        body(method(n,"addCommas","(Ljava/lang/String;)Ljava/lang/String;"),list(a(1),call(INVOKESTATIC,TIMING,"formatXp","(Ljava/lang/String;)Ljava/lang/String;"),op(ARETURN)));
    }
    static void output(Path output,ClassNode n) throws Exception {
        Path p=output.resolve(n.name+".class");Files.createDirectories(p.getParent());Files.write(p,write(n));System.out.println("Transformed "+n.name);
    }
    public static void main(String[] args) throws Exception {
        Path plugins=Paths.get(args[1]), core=Paths.get(args[2]), ext=Paths.get(args[3]);
        try(ZipFile z=new ZipFile(args[0])) {
            for(String c:Arrays.asList("rt4/client","rt4/GameShell","rt4/WorldList","rt4/Cheat","rt4/TracingException","rt4/WorldMap","rt4/Cs1ScriptRunner","rt4/LoginManager","rt4/CreateManager","rt4/MapList")){
                ClassNode n=read(z.getInputStream(z.getEntry(c+".class")).readAllBytes());
                if(c.endsWith("client"))patchClientV3(n);else if(c.endsWith("WorldList"))patchWorldList(n);else if(c.endsWith("GameShell"))patchShellV2(n);
                else if(c.endsWith("Cheat"))patchCheat(n);else if(c.endsWith("TracingException"))patchTrace(n);
                else if(c.endsWith("WorldMap"))patchMapRender(n,"method2225",3,2);
                else if(c.endsWith("LoginManager"))patchLogin(n);else if(c.endsWith("CreateManager"))patchCreate(n);
                else if(c.endsWith("MapList"))patchMapList(n);else patchMapRender(n,"method4",2,1);output(core,n);
            }
        }
        for(String p:Arrays.asList("LoginTimer","MiniMenuQOL","XPDropPlugin")){
            ClassNode n=read(Files.readAllBytes(plugins.resolve(p+"/plugin.class")));
            switch(p){case "LoginTimer":patchTimer(n);break;case "MiniMenuQOL":patchMenu(n);break;case "XPDropPlugin":patchXp(n);break;}
            output(ext,n);
        }
    }
}
