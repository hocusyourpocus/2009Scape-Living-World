package lw;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.zip.*;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Test-only harness using the shipping Core, signed manifest parser, world update and restore.
 * No launcher UI, game processes, network requests, production signing keys or existing registries. */
public final class LauncherRegression {
    static final String[] JARS={"client.jar","server.jar"};
    static final String SLOT="data/players/SandboxQA.json";
    static final String BEFORE="{\"progress\":101}", AFTER="{\"progress\":202}", OTHER="{\"progress\":303}";
    static Path scratch,seed,home,feed,base,target;
    static int passed,probes;
    static KeyPair ephemeral;
    static final String CHANNEL="Testing";
    static Map<String,Object> release;

    static class ClosedSocket extends SocketImpl {
        protected void create(boolean stream) throws IOException {probes++; throw new ConnectException("Disconnected test fixture");}
        protected void connect(String host,int port) throws IOException {throw new ConnectException();}
        protected void connect(InetAddress host,int port) throws IOException {throw new ConnectException();}
        protected void connect(SocketAddress host,int timeout) throws IOException {throw new ConnectException();}
        protected void bind(InetAddress host,int port){throw new AssertionError();}
        protected void listen(int i){throw new AssertionError();}
        protected void accept(SocketImpl s){throw new AssertionError();}
        protected int available(){return 0;}
        protected InputStream getInputStream(){throw new AssertionError();}
        protected OutputStream getOutputStream(){throw new AssertionError();}
        protected void close(){}
        protected void sendUrgentData(int i){throw new AssertionError();}
        public void setOption(int i, Object x){throw new AssertionError();}
        public Object getOption(int i){throw new AssertionError();}
    }

    @FunctionalInterface interface Attempt {void run() throws Exception;}
    static void check(String label,boolean result) {
        if(!result)throw new AssertionError(label);
        System.out.println("PASS "+label);passed++;
    }
    static void reject(String label,String expected,Attempt work)throws Exception {
        try {work.run();} catch(IOException|SecurityException|IllegalArgumentException e) {
            if(!String.valueOf(e.getMessage()).toLowerCase(Locale.ROOT).contains(expected.toLowerCase(Locale.ROOT)))throw e;
            check(label+" ["+expected+"]",true);return;
        }
        throw new AssertionError("Unexpected acceptance: "+label);
    }
    static void write(Path root,String rel,String value)throws IOException {
        Path p=root.resolve(rel); Files.createDirectories(p.getParent());Files.writeString(p,value);
    }
    static void prepare()throws Exception {
        Files.createDirectories(seed.resolve("data/cache"));
        for(String j:JARS)Files.copy(base.resolve(j),seed.resolve(j));
        write(seed,"config.json",Json.write(Json.map("server_port",49351,"wl_port",49352,"js5_port",49353,
                "world",1,"ip_address","127.0.0.1","ip_management","127.0.0.1")));
        write(seed,"worldprops/default.conf","[paths]\ndata_path = \"data\"\ncache_path = \"@data/cache\"\n"+
                "store_path = \"@data/serverstore\"\nsave_path = \"@data/players\"\ngrand_exchange_data_path = \"@data/eco\"\n"+
                "[server]\nuse_auth = false\npersist_accounts = false\n");
        write(seed,SLOT,BEFORE);
        write(seed,"data/cache/fixture.txt","test-only cache directory");
        write(seed,"data/eco/fixture.json","{}");
        write(seed,"data/serverstore/fixture.json","{}");
        List<Object> files=new ArrayList<>();
        Map<String,Object> limits=new LinkedHashMap<>();
        try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(feed))) {
            zip.setLevel(Deflater.NO_COMPRESSION);
            for(String j:JARS) {
                Path newer=target.resolve(j);
                String old=SafeFiles.sha(seed.resolve(j)), next=SafeFiles.sha(newer);
                System.out.println(j+" SHA-256 "+next);
                files.add(Json.map("path",j,"old",old,"new",next));
                limits.put(j,old);
                zip.putNextEntry(new ZipEntry(j)); Files.copy(newer,zip);zip.closeEntry();
            }
        }
        release=Json.map("schema",2,"kind","living-world-game","channel",CHANNEL,"repository",Updates.repo(CHANNEL),
                "sequence",2,"from",1,"tag","private-qa-2","asset","local.zip","version","4-QA",
                "notes","Local-only test fixture","sha256",SafeFiles.sha(feed),"saveFormat",1,"migration","none","requires",limits,"files",files);
        var keygen=KeyPairGenerator.getInstance("RSA"); keygen.initialize(2048);ephemeral=keygen.generateKeyPair();
    }
    static Updates.Manifest manifest(String field,Object value,boolean damaged,long installed)throws Exception {
        var row=new LinkedHashMap<>(release);
        if(field!=null)row.put(field,value);
        if("from".equals(field))row.put("sequence",3L);
        byte[] raw=Json.write(row).getBytes(UTF_8);
        Signature signer=Signature.getInstance("SHA256withRSA");
        signer.initSign(ephemeral.getPrivate());signer.update(raw);
        byte[] signature=signer.sign();if(damaged)signature[0]^=1;
        return new Updates.Manifest(raw,signature,ephemeral.getPublic(),CHANNEL,installed);
    }
    static String digest(Path root)throws Exception {
        var sum=MessageDigest.getInstance("SHA-256");
        try(var tree=Files.walk(root)) {
            for(Path p:tree.filter(Files::isRegularFile).sorted().toArray(Path[]::new)){
                sum.update(root.relativize(p).toString().getBytes(UTF_8));
                sum.update(SafeFiles.sha(p).getBytes(UTF_8));
            }
        }
        return Base64.getEncoder().encodeToString(sum.digest());
    }
    static boolean same(Map<String,Object> w,Path jars,String save)throws Exception {
        Path actual=Core.game(Core.path(w));
        for(String j:JARS)if(!SafeFiles.sha(jars.resolve(j)).equals(SafeFiles.sha(actual.resolve(j))))return false;
        return Files.readString(actual.resolve(SLOT)).equals(save);
    }
    static Map<String,Object> find(Core c,String name) {
        for(Object row:c.list("worlds"))if(name.equals(Json.obj(row).get("name")))return Json.obj(row);
        throw new AssertionError("Missing registry entry "+name);
    }
    static void apply(Core c,Map<String,Object>w,Updates.Manifest m,Path file)throws Exception {
        WorldUpdate.install(c,w,List.of(m),List.of(file),2,s->{});
    }
    /** No OS process is started. The real Core#stop controls these scripted statuses. */
    static final class ProcessFixture extends Process {
        boolean running;final int code;
        final ByteArrayOutputStream sent=new ByteArrayOutputStream();
        ProcessFixture(boolean running,int code){this.running=running;this.code=code;}
        public OutputStream getOutputStream(){return sent;}
        public InputStream getInputStream(){return InputStream.nullInputStream();}
        public InputStream getErrorStream(){return InputStream.nullInputStream();}
        public int waitFor(){running=false;return code;}
        public boolean waitFor(long timeout,TimeUnit units){running=false;return true;}
        public int exitValue(){if(running)throw new IllegalThreadStateException();return code;}
        public boolean isAlive(){return running;}
        public void destroy(){throw new AssertionError("Unexpected forced shutdown");}
    }
    static void shutdown(Core core,Map<String,Object> selected,String untouched)throws Exception {
        var backup=core.backup(selected);
        check("G10 supported backup captures last confirmed save",same(backup,target,AFTER));
        core.runningWorld=Core.path(selected);
        core.serverArmed=true;core.managedShutdown=true;
        ProcessFixture server=new ProcessFixture(true,0);
        core.server=server;core.client=new ProcessFixture(true,0);
        core.shutdownResult=scratch.resolve("test-shutdown");
        reject("G10 refuse shutdown while client open","close the game",()->core.stop(500));
        check("G10 open client suppressed server command",server.sent.size()==0);
        core.client=new ProcessFixture(false,0);
        Files.writeString(core.shutdownResult,"native-returned");
        core.stop(500);
        check("G10 launcher issued native STOP once and accepted confirmed result","STOP\n".equals(server.sent.toString(UTF_8))&&!server.isAlive());
        core.stopSent=false;core.server=new ProcessFixture(true,0);Files.delete(core.shutdownResult);
        reject("G10 missing native shutdown response","without a confirmed",()->core.stop(500));
        core.server=new ProcessFixture(false,7);
        write(core.runningWorld,SLOT+".pending","incomplete test session");
        reject("G10 unclean server exit blocks changes","exited with an error",()->core.requireStopped(core.runningWorld));
        var retry=new Core(home);
        check("G10 clean registry reopen preserves last saved progress",same(find(retry,"Restored"),target,AFTER)
                &&same(find(retry,"Chosen"),base,BEFORE));
        var recovered=retry.restore(backup,"Recovered");
        check("G10 restore-as-world recovers checkpoint without incomplete file",
                same(recovered,target,AFTER)&&!Files.exists(Core.path(recovered).resolve(SLOT+".pending"))
                &&Files.exists(core.runningWorld.resolve(SLOT+".pending")));
        check("G10 unrelated world unchanged after recovery checks",untouched.equals(digest(Core.path(find(retry,"Unrelated")))));
    }
    static void freshInstall()throws Exception {
        Path distribution=scratch.resolve("offline"),pkg=distribution.resolve("first-run");
        Files.createDirectories(pkg);
        BaseContent.write(target,pkg.resolve("game.zip"));
        GameBuilder.signedFiles(pkg,"Stable",ephemeral);
        write(pkg,"install.json",Json.write(Json.map("schema",1,"channel","Stable","mode","offline",
            "publicKey",Base64.getEncoder().encodeToString(ephemeral.getPublic().getEncoded()))));
        var settings=FirstRun.read(distribution);
        Core fresh=new Core(scratch.resolve("clean-registry"));
        check("G07 first-run offline mode",settings!=null&&settings.local);
        var registered=settings.install(fresh,"",s->{});
        Path installed=Core.game(Core.path(registered));
        check("G07 signed native fresh install matches selected candidate",
            SafeFiles.sha(installed.resolve("server.jar")).equals(SafeFiles.sha(target.resolve("server.jar"))) &&
            SafeFiles.sha(installed.resolve("client.jar")).equals(SafeFiles.sha(target.resolve("client.jar"))));
        try(var saves=Files.list(installed.resolve("data/players"))) {
            check("G07 clean install starts with empty player storage",saves.findAny().isEmpty()&&fresh.list("worlds").size()==1);
        }
        reject("G07 repeated first run refuses occupied registry","already exists",()->settings.install(fresh,"",s->{}));
    }
    static void test()throws Exception {
        prepare();
        var signed=manifest(null,null,false,1);
        check("G07 ephemeral signed local manifest accepted",signed.accepts(1)&&signed.sequence==2);
        Core c=new Core(home);
        var existing=c.add("Source",seed);
        existing.put("sequence",1L);existing.put("updateChannel",CHANNEL);c.persist();
        var chosen=c.cloneWorld(existing,"Chosen",CHANNEL);
        var other=c.cloneWorld(existing,"Unrelated",CHANNEL);
        write(Core.path(other),SLOT,OTHER);
        check("G07 native managed clone opens with separate data",same(chosen,base,BEFORE)&&same(other,base,OTHER)&&!Core.path(chosen).equals(Core.path(other)));
        String before=digest(Core.path(chosen)),untouched=digest(Core.path(other));
        Path partial=scratch.resolve("partial.zip");Files.write(partial,new byte[]{80,75,3,4});
        reject("G08 interrupted package","checksum",()->apply(c,chosen,signed,partial));
        reject("G08 invalid signature","signature",()->manifest(null,null,true,1));
        reject("G08 incompatible save version","save conversion",()->manifest("saveFormat",2,false,1));
        reject("G08 non-newer sequence","not newer",()->manifest(null,null,false,2));
        reject("G08 incompatible baseline","does not follow",()->apply(c,chosen,manifest("from",2,false,1),feed));
        reject("G08 missing update stage","incomplete",()->WorldUpdate.install(c,chosen,List.of(signed),List.of(),2,s->{}));
        reject("G08 native low-space check","disk space",()->WorldUpdate.requireSpace(33554432L,1L));
        WorldUpdate.requireSpace(33554433L,1L);check("G08 exact reserve plus payload accepted",true);
        String registry=SafeFiles.sha(c.state);
        try {
            WorldUpdate.install(c,chosen,List.of(signed),List.of(feed),2,s->{
                if(s.startsWith("Verifying all files"))throw new java.util.concurrent.CancellationException("Fixture interrupted before switch");
            });
            throw new AssertionError("Update published after cancellation");
        } catch(java.util.concurrent.CancellationException cancelled) {
            check("G08 interrupted stage preserves registry before switch",registry.equals(SafeFiles.sha(c.state)));
        }
        check("G08 failed attempts preserve selected game and save",before.equals(digest(Core.path(chosen))));
        apply(c,chosen,signed,feed);
        var upgraded=find(c,"Chosen");
        check("G07 upgrade switched only requested world and retained save",same(upgraded,target,BEFORE)&&untouched.equals(digest(Core.path(other))));
        Core reopen=new Core(home);
        var current=find(reopen,"Chosen");
        check("G07 registry reopened both worlds",same(current,target,BEFORE)&&same(find(reopen,"Unrelated"),base,OTHER));
        write(Core.path(current),SLOT,AFTER);
        WorldUpdate.rollback(reopen,current);
        var prior=find(reopen,"Chosen");
        check("G09 rollback restores previous version and save",same(prior,base,BEFORE)&&Boolean.TRUE.equals(prior.get("updatePaused")));
        var entries=reopen.list("backups");
        check("G09 rollback archived later progress",!entries.isEmpty());
        Map<String,Object> later=null;
        for(Object record:entries)if(same(Json.obj(record),target,AFTER))later=Json.obj(record);
        check("G09 newer backup contains distinct progress",later!=null);
        var restored=reopen.restore(later,"Restored");
        check("G09 native restore opens independent copy",same(restored,target,AFTER)&&!Core.path(restored).equals(Core.path(prior))&&same(prior,base,BEFORE));
        Core finalCheck=new Core(home);
        check("G09 reloaded registry preserves both branches",same(find(finalCheck,"Restored"),target,AFTER)&&same(find(finalCheck,"Chosen"),base,BEFORE));
        check("G09 unrelated world byte identical",untouched.equals(digest(Core.path(find(finalCheck,"Unrelated")))));
        check("G10 closed-port probes handled offline",probes>0);
        shutdown(finalCheck,find(finalCheck,"Restored"),untouched);
        freshInstall();
    }
    public static void main(String[] args)throws Exception {
        base=Path.of(args[0]).toAbsolutePath().normalize();
        target=Path.of(args[1]).toAbsolutePath().normalize();
        Path cwd=Path.of("").toRealPath();
        if(!cwd.getFileName().toString().equals("launchercheck"))throw new IOException("Use the launchercheck folder");
        Socket.setSocketImplFactory(ClosedSocket::new);
        scratch=Files.createTempDirectory(cwd,"fixture-");
        seed=scratch.resolve("seed");home=scratch.resolve("registry");feed=scratch.resolve("local.zip");
        try {
            test();
            System.out.println("Total passed "+passed);
        } finally {
            if(scratch.getParent().equals(cwd)&&scratch.getFileName().toString().startsWith("fixture-")){
                try(var walk=Files.walk(scratch)){for(Path p:walk.sorted(Comparator.reverseOrder()).toArray(Path[]::new))Files.deleteIfExists(p);}
            }
        }
    }
}
