import java.util.*;
import jdk.internal.org.objectweb.asm.*;

/** Edits the spawn gates in the local JAR. All cognitive scripts and profile resources stay as supplied. */
final class PopulationPatch implements Opcodes {
    static final String HOOK = "lw4/server/Population";
    static final String AI = "core/game/bots/AIPlayer";
    static final String IMM = "core/game/world/ImmerseWorld$Companion";
    static final String ECON = "core/game/system/command/sets/LocalEconomy";
    static final String SKIRMISH = "core/game/system/command/sets/LocalSkirmish";
    static final String STAR = "content/global/activity/shootingstar/ShootingStar";
    static final String PEST = "content/minigame/pestcontrol/PCObjectHandler";
    static final String SETTINGS = "core/game/world/GameSettings";
    static final String LIST = "core/game/world/repository/NodeList";
    static final String PLAYER = "core/game/node/entity/player/Player";
    static final String[] FILES = {HOOK,HOOK+"$Limit",HOOK+"$Arrival"};
    static final String POLICY = "Java.type('lw4.server.Population')";
    static final String NO_SLOT = "if(!"+POLICY+".room(1))return;";
    static final Map<String,Set<String>> ACCEPTED = Map.of(
        STAR,Set.of("Z8SXnkARv5jEvHaEEvZO1XxuwPm4LRics9FXdHZ2z4M="),
        PEST,Set.of("A9JC6u41tsH/hwfx4FKgbA1OnzbWnXkz7Rn9ddm+HuE="),
        AI,Set.of("C4zaOMNAJswAMOY6DWMy701LlYjLs6aGl2ePzB/OzA0="),
        IMM,Set.of("Uuqr5/itag0ILR36/9kYR/nlgNfOvX/NoqQfRzP5Bnc="),
        ECON,Set.of("VikcioeRpeyBmRBTfPQexKpOz0PDoFgnDn0GG4mOLbA=","qNzVjwjBcd8aYIvH8V/gUj5h7uvLnRfJzhpCtA7XAeY=",
                    "lmJDB+JeW3C4o6Y3/zs50CZVXBxBYUcB0QO2JooYlhI="),
        SKIRMISH,Set.of("jpa75mLA4cGoWGLpEuECuAnBFtOlFTbEFex1pdrnmRw=","AUdnN/LS9A4vwoS+7A/xvi6JAVBKp0ow++UBQ6HJGWc=")
    );

    static String change(String source,String anchor,String replacement) {
        int at = source.indexOf(anchor);
        if (at < 0 || source.indexOf(anchor,at+1) >= 0) throw new IllegalArgumentException("Unrecognized resident script near "+anchor);
        return source.substring(0,at)+replacement+source.substring(at+anchor.length());
    }
    static String before(String src,String anchor,String guard) { return change(src,anchor,guard+anchor); }
    static String after(String src,String anchor,String guard) { return change(src,anchor,anchor+guard); }

    static String script(String source, boolean skirmish) {
        if(skirmish){
            source=before(source,"var b=new AI(l);visitors.push",NO_SLOT);
            source=after(source,"function create(team,n,rosters){",
                "if(!"+POLICY+".room(rosters?rosters[0].length+rosters[1].length:n))return null;");
            return before(source,"var b=new m.AI(spot);m.bots.push",
                "if(!"+POLICY+".room(1))throw Error('No available resident slots');");
        }
        // Keep saved profile counts, user requests and the existing pause switch intact.
        // The online goal is clamped only when the live roster is evaluated.
        // Let ServerV4.speech shorten a complete thought before both outgoing masks.
        source=change(source,"new ScriptAPI(r.b).sendChat(String(t).slice(0,78));",
                "new ScriptAPI(r.b).sendChat(String(t));");
        source=change(source,"goal=last.settings.worldTarget,list=last.town",
                "goal=Math.min("+POLICY+".limit(),last.settings.worldTarget),list=last.town");
        source=after(source,"var town=S.town||(S.town=[]),seen=null",";if("+POLICY+".limit()<1)return;");
        source=after(source,"if(unfilled>0){",NO_SLOT);
        source=before(source,"var start=spot(path[0]),b=new AI(start)",NO_SLOT);
        source=before(source,"if(start)GW.setPCnBotsSpawned(true);",
                "if(!"+POLICY+".room(start?35:50)){say('Not enough free resident slots.');return;}");
        source=after(source,"for(var i=0;i<2&&g.left>0;i++){",NO_SLOT);
        for(String anchor:List.of("function spawn2(k,i){","function spawn7(i){","function add5(k,i){","function foe(g,i){"))
            source=after(source,anchor,NO_SLOT);
        source=before(source,"var home=p.getLocation(),team=c.party=",
                "if(!"+POLICY+".room(2)){say('Not enough free resident slots.');return;}");
        source=before(source,"var b=new AI(spot(hub[0]));trader6=",NO_SLOT);
        source=before(source,"var b=new AI(spot(book6.points['3221,3218'][0]))",
                "if(!"+POLICY+".room(1)){say('No available resident slots.');return;}");
        return before(source,"var n=team.length,l=p.getLocation(),b=new AI(l)",
                "if(!"+POLICY+".room(need-team.length))throw Error('No available resident slots');");
    }

    static byte[] patch(byte[] old) {
        ClassReader reader=new ClassReader(old);
        String type=reader.getClassName();
        boolean scriptClass=type.equals(ECON)||type.equals(SKIRMISH);
        StringBuilder raw=new StringBuilder();
        List<Integer> lengths=new ArrayList<>();
        if(scriptClass)reader.accept(new ClassVisitor(ASM6){
            @Override public MethodVisitor visitMethod(int a,String name,String d,String signature,String[] x){
                if(!name.equals("register")||!d.equals("()V"))return null;
                return new MethodVisitor(ASM6){
                    @Override public void visitLdcInsn(Object value){
                        if(value instanceof String && ((String)value).length()>32){
                            lengths.add(((String)value).length()); raw.append(value);
                        }
                    }
                };
            }
        },ClassReader.SKIP_FRAMES);
        String updated=scriptClass?script(raw.toString(),type.equals(SKIRMISH)):"";
        Set<String> seen=new TreeSet<>();
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(ASM6,writer){
            @Override public MethodVisitor visitMethod(int a,String name,String d,String signature,String[] x){
                MethodVisitor base=super.visitMethod(a,name,d,signature,x);
                boolean init=type.equals(AI)&&name.equals("<init>")&&d.equals("(Ljava/lang/String;Lcore/game/world/map/Location;Ljava/lang/String;)V");
                boolean register=scriptClass&&name.equals("register")&&d.equals("()V");
                boolean timer=type.equals(IMM)&&(name.equals("immerseAdventurer")||name.equals("spawnDoubleMoneyBot"));
                boolean spawn=type.equals(IMM)&&name.equals("spawnBots");
                boolean star=type.equals(STAR)&&name.equals("fire")&&d.equals("()V");
                boolean pest=type.equals(PEST)&&name.equals("handle")&&d.equals("(L"+PLAYER+";Lcore/game/node/Node;Ljava/lang/String;)Z");
                if(!init&&!register&&!timer&&!spawn&&!star&&!pest)return base;
                return new MethodVisitor(ASM6,base){
                    boolean skipDup=false;
                    int cursor=0,chunk=0;
                    @Override public void visitLdcInsn(Object value){
                        if(register && value instanceof String && ((String)value).length()>32){
                            int end=cursor+lengths.get(chunk++);
                            if(chunk==lengths.size())end=updated.length();
                            for(int i=cursor;i<end;i+=18000){
                                super.visitLdcInsn(updated.substring(i,Math.min(end,i+18000)));
                                if(i>cursor)super.visitMethodInsn(INVOKEVIRTUAL,"java/lang/String","concat","(Ljava/lang/String;)Ljava/lang/String;",false);
                            }
                            cursor=end;seen.add("registration");
                        }else super.visitLdcInsn(value);
                    }
                    @Override public void visitTypeInsn(int opcode,String owner){
                        if(timer&&opcode==NEW&&owner.equals("java/util/Timer")){skipDup=true;return;}
                        super.visitTypeInsn(opcode,owner);
                    }
                    @Override public void visitInsn(int opcode){
                        if(skipDup){
                            if(opcode!=DUP)throw new IllegalArgumentException("Timer layout changed");
                            skipDup=false;return;
                        }
                        super.visitInsn(opcode);
                    }
                    void call(String target,String descriptor){
                        seen.add(target);
                        super.visitMethodInsn(INVOKESTATIC,HOOK,target,descriptor,false);
                    }
                    void crew(int size) {
                        seen.add("crew"+size);
                        super.visitIntInsn(BIPUSH,size);
                        super.visitMethodInsn(INVOKESTATIC,HOOK,"skipCrew","(ZI)Z",false);
                    }
                    @Override public void visitFieldInsn(int opcode,String owner,String field,String descriptor) {
                        super.visitFieldInsn(opcode,owner,field,descriptor);
                        if(star&&opcode==GETFIELD&&owner.equals(STAR)&&field.equals("isSpawned")&&descriptor.equals("Z"))
                            crew(3);
                    }
                    @Override public void visitMethodInsn(int code,String owner,String target,String desc,boolean iface){
                        if(pest&&owner.equals("core/game/world/GameWorld")&&desc.equals("()Z")
                            &&(target.equals("getPCnBotsSpawned")||target.equals("getPCiBotsSpawned"))){
                            super.visitMethodInsn(code,owner,target,desc,iface);
                            // Native PC loops are inclusive (0..35 and 0..50).
                            crew(target.equals("getPCnBotsSpawned")?36:51);
                        }
                        else if(init&&owner.equals(LIST)&&target.equals("add")&&desc.equals("(Lcore/game/node/Node;)Z"))
                            call("admit","(L"+LIST+";L"+PLAYER+";)Z");
                        else if(spawn&&owner.equals(SETTINGS)&&target.equals("getEnable_bots"))
                            call("nativeEnabled","(L"+SETTINGS+";)Z");
                        else if(spawn&&owner.equals("java/util/concurrent/ExecutorService")&&target.equals("execute"))
                            call("start","(Ljava/util/concurrent/ExecutorService;Ljava/lang/Runnable;)V");
                        else if(timer&&owner.equals(SETTINGS)&&target.equals("getMax_adv_bots"))
                            call("lastIndex","(L"+SETTINGS+";)I");
                        else if(timer&&owner.equals("java/util/Timer")&&target.equals("<init>"))
                            call("timer","()Ljava/util/Timer;");
                        else if(timer&&owner.equals("java/util/Timer")&&target.equals("schedule"))
                            call("schedule","(Ljava/util/Timer;Ljava/util/TimerTask;J)V");
                        else super.visitMethodInsn(code,owner,target,desc,iface);
                    }
                };
            }
        },0);
        Set<String> expected=scriptClass?Set.of("registration"):type.equals(AI)?Set.of("admit"):
            type.equals(STAR)?Set.of("crew3"):type.equals(PEST)?Set.of("crew36","crew51"):
            Set.of("nativeEnabled","start","lastIndex","timer","schedule");
        if(!seen.equals(expected))throw new IllegalArgumentException("Unexpected population hooks "+seen);
        return writer.toByteArray();
    }
}
