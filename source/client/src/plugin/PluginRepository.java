package plugin;

import plugin.api.API;
import plugin.api.MiniMenuEntry;
import rt4.GlobalJsonConfig;
import rt4.GameShell;
import rt4.client;
import rt4.Npc;
import rt4.Player;
import rt4.JagString;
import rt4.Component;
import java.awt.Canvas;
import java.awt.event.*;
import java.io.*;
import java.net.URLClassLoader;
import java.net.URL;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;

/** Single-player-compatible fault isolation and settings lifecycle. */
public class PluginRepository {
    static HashMap<PluginInfo, Plugin> loadedPlugins = new LinkedHashMap<>();
    public static HashMap<String,Object> pluginStorage = new StorageMap();
    public static int lastMiniMenu;
    private static volatile Plugin[] snapshot = new Plugin[0];
    private static final Map<Plugin,Listeners> owners = new IdentityHashMap<>();
    private static final List<URLClassLoader> loaders = new ArrayList<>();
    private static final Map<String,Integer> errors = new HashMap<>();
    private static final Map<Plugin,Map<String,Integer>> strikes = new IdentityHashMap<>();
    private static int failureCount, quarantinedCount;
    public static int loadedCount() { return snapshot.length; }
    public static int failureCount() { return failureCount; }
    public static int quarantinedCount() { return quarantinedCount; }

    private static Canvas listenerCanvas;
    private static boolean hookInstalled;
    private static Path storageFile;
    private static boolean storageReadFailed;
    private static final String DIRTY = "_keystoreDirty";

    private static class StorageMap extends HashMap<String,Object> {
        @Override public synchronized Object put(String k,Object v) { return super.put(k,v); }
        @Override public synchronized Object get(Object k) { return super.get(k); }
        @Override public synchronized boolean containsKey(Object k) { return super.containsKey(k); }
        @Override public synchronized Object remove(Object k) { return super.remove(k); }
        @Override public synchronized void putAll(Map<? extends String,? extends Object> m) { super.putAll(m); }
        @Override public synchronized void clear() { super.clear(); }
    }
    private static class Listeners {
        final List<KeyAdapter> keys;
        final List<MouseAdapter> mice;
        final List<MouseWheelListener> wheels;
        Listeners() {
            keys = new ArrayList<>(API.registeredKeyListeners);
            mice = new ArrayList<>(API.registeredMouseListeners);
            wheels = new ArrayList<>(API.registeredWheelListeners);
        }
        Listeners(Listeners before) {
            this();
            keys.removeAll(before.keys);
            mice.removeAll(before.mice);
            wheels.removeAll(before.wheels);
        }
        void detach(Canvas c) {
            if(c != null) {
                for(KeyAdapter l:keys) c.removeKeyListener(l);
                for(MouseAdapter l:mice) { c.removeMouseListener(l); c.removeMouseMotionListener(l); }
                for(MouseWheelListener l:wheels) c.removeMouseWheelListener(l);
            }
            API.registeredKeyListeners.removeAll(keys);
            API.registeredMouseListeners.removeAll(mice);
            API.registeredWheelListeners.removeAll(wheels);
        }
        void attach(Canvas c) {
            for(KeyAdapter l:keys) if(!API.registeredKeyListeners.contains(l)) {
                if(c!=null) c.addKeyListener(l);
                API.registeredKeyListeners.add(l);
            }
            for(MouseAdapter l:mice) if(!API.registeredMouseListeners.contains(l)) {
                if(c!=null) { c.addMouseListener(l); c.addMouseMotionListener(l); }
                API.registeredMouseListeners.add(l);
            }
            for(MouseWheelListener l:wheels) if(!API.registeredWheelListeners.contains(l)) {
                if(c!=null) c.addMouseWheelListener(l);
                API.registeredWheelListeners.add(l);
            }
        }
    }
    private static void refresh() { snapshot = loadedPlugins.values().toArray(new Plugin[0]); }
    public static synchronized void registerPlugin(PluginInfo info,Plugin p) {
        if(info==null || p==null) return;
        loadedPlugins.put(info,p);
        refresh();
    }
    private static void error(String name,String operation,Throwable e) {
        failureCount++;
        String key=name+"/"+operation;
        synchronized(errors) {
            int n=errors.getOrDefault(key,0)+1;
            errors.put(key,n);
            if(n==1 || (n & (n-1))==0) {
                System.err.println("[Client plugin] "+key+" failed ("+n+"): "+e.getClass().getSimpleName());
                if(n==1) {
                    livingworld.ClientDiagnostics.recordError("plugin",e);
                    // Logs intentionally omit exception messages and values; old plugins can expose private data.
                    StackTraceElement[] trace=e.getStackTrace();
                    if(trace.length>0) System.err.println("  at "+trace[0]);
                }
            }
        }
    }
    private static void fire(String hook, Consumer<Plugin> action) {
        for(Plugin p:snapshot) {
            Map<String,Integer> failures=strikes.get(p);
            if(failures!=null && failures.getOrDefault(hook,0)>=8) continue;
            try {
                action.accept(p);
                if(failures!=null) failures.remove(hook);
            } catch(Exception | LinkageError | AssertionError e) {
                error(p.getClass().getName(),hook,e);
                if(failures==null) {
                    failures=new HashMap<>();
                    strikes.put(p,failures);
                }
                int streak=failures.getOrDefault(hook,0)+1;
                failures.put(hook,streak);
                if(streak==8) {
                    quarantinedCount++;
                    System.err.println("[Client plugin] Disabled repeatedly failing hook until reload: "+p.getClass().getName()+"/"+hook);
                }
            }
        }
    }
    public static synchronized void reloadPlugins() {
        Listeners all = new Listeners();
        all.detach(listenerCanvas == null ? GameShell.canvas : listenerCanvas);
        // Some client modes replace the canvas before this callback.
        if(listenerCanvas != GameShell.canvas && GameShell.canvas != null) all.detach(GameShell.canvas);
        Map<PluginInfo,Plugin> retained = new LinkedHashMap<>();
        for(Map.Entry<PluginInfo,Plugin> entry:new LinkedHashMap<>(loadedPlugins).entrySet()) {
            Plugin p=entry.getValue();
            String folder=p.getClass().getPackage()==null?"":p.getClass().getPackage().getName();
            if(GlobalJsonConfig.instance!=null && !GlobalJsonConfig.instance.pluginEnabled(folder)) continue;
            try { if(p.OnPluginsReloaded()) retained.put(entry.getKey(),p); }
            catch(Exception | LinkageError | AssertionError e) { error(p.getClass().getName(),"reload",e); }
        }
        loadedPlugins.clear(); loadedPlugins.putAll(retained);
        strikes.clear(); quarantinedCount=0;
        owners.keySet().retainAll(retained.values());
        listenerCanvas=GameShell.canvas;
        for(Listeners l:owners.values()) l.attach(listenerCanvas);
        refresh();
        SaveStorage();
        closeUnusedLoaders();
        Init();
    }
    private static void closeUnusedLoaders() {
        Iterator<URLClassLoader> iterator=loaders.iterator();
        while(iterator.hasNext()) {
            URLClassLoader loader=iterator.next();
            boolean active=false;
            for(Plugin p:snapshot) if(p.getClass().getClassLoader()==loader) { active=true; break; }
            if(!active) {
                try { loader.close(); } catch(IOException e) { error("repository","closeLoader",e); }
                iterator.remove();
            }
        }
    }
    public static synchronized void Init() {
        if(GlobalJsonConfig.instance==null) return;
        File dir=new File(GlobalJsonConfig.instance.pluginsFolder);
        if(!dir.isDirectory()) {
            System.err.println("[Client plugin] Plugin directory unavailable; skipping plugin load.");
            return;
        }
        Path path=dir.toPath().toAbsolutePath().normalize().resolve("plsto");
        if(!path.equals(storageFile)) {
            storageFile=path;
            loadStorage();
        }
        if(!hookInstalled) {
            Runtime.getRuntime().addShutdownHook(new Thread(PluginRepository::SaveStorage,"client-plugin-storage"));
            hookInstalled=true;
        }
        listenerCanvas=GameShell.canvas;
        if(GlobalJsonConfig.instance.safeMode) return;
        File[] files=dir.listFiles();
        if(files==null) return;
        Arrays.sort(files,Comparator.comparing(File::getName));
        try {
            URLClassLoader loader=new URLClassLoader(new URL[]{dir.toURI().toURL()},PluginRepository.class.getClassLoader());
            loaders.add(loader);
            for(File sub:files) {
                if(!GlobalJsonConfig.instance.pluginEnabled(sub.getName()) || !sub.isDirectory() || sub.getName().equals("META-INF") || !new File(sub,"plugin.class").isFile()) continue;
                Listeners before=new Listeners();
                try {
                    Class<?> clazz=loader.loadClass(sub.getName()+".plugin");
                    File meta=new File(sub,"plugin.properties");
                    PluginInfo info=meta.isFile()?PluginInfo.loadFromFile(meta):PluginInfo.loadFromClass(clazz);
                    if(info==null) { System.err.println("[Client plugin] Invalid metadata: "+sub.getName()); continue; }
                    if(loadedPlugins.containsKey(info)) continue;
                    Plugin p=clazz.asSubclass(Plugin.class).getDeclaredConstructor().newInstance();
                    p._init();
                    owners.put(p,new Listeners(before));
                    registerPlugin(info,p);
                    System.out.println("[Client plugin] Loaded "+sub.getName());
                } catch (Exception | LinkageError | AssertionError e) {
                    new Listeners(before).detach(listenerCanvas);
                    error(sub.getName(),"Init",e);
                }
            }
        } catch(IOException | RuntimeException e) { error("repository","Init",e); }
        closeUnusedLoaders();
    }
    private static class SafeInput extends ObjectInputStream {
        SafeInput(InputStream input) throws IOException { super(input); }
        @Override protected Class<?> resolveClass(ObjectStreamClass d) throws IOException,ClassNotFoundException {
            String n=d.getName();
            if(n.equals("java.util.HashMap") || n.equals("java.util.LinkedHashMap") ||
               n.equals("java.util.ArrayList") || n.equals("java.util.HashSet") || n.equals("java.util.LinkedHashSet") ||
               n.equals("java.lang.String") || n.equals("java.lang.Integer") || n.equals("java.lang.Long") ||
               n.equals("java.lang.Double") || n.equals("java.lang.Float") || n.equals("java.lang.Boolean") ||
               n.equals("java.lang.Short") || n.equals("java.lang.Byte") || n.equals("java.lang.Number") ||
               n.equals("java.lang.Character") || n.matches("\\[[BCDFIJSZ]") || n.equals("[Ljava.lang.String;"))
                return super.resolveClass(d);
            throw new InvalidClassException("Unsupported settings type");
        }
        @Override protected Class<?> resolveProxyClass(String[] names) throws IOException,ClassNotFoundException {
            throw new InvalidClassException("Proxy not permitted in plugin settings");
        }
    }
    private static void loadStorage() {
        storageReadFailed=false;
        synchronized(pluginStorage) {
            pluginStorage.clear();
            if(Files.exists(storageFile)) {
                try {
                    if(Files.size(storageFile)>8*1024*1024) throw new IOException("Settings too large");
                    try(SafeInput in=new SafeInput(Files.newInputStream(storageFile))) {
                        Object data=in.readObject();
                        if(!(data instanceof Map)) throw new IOException("Invalid settings");
                        for(Map.Entry<?,?> e:((Map<?,?>)data).entrySet()) {
                            if(!(e.getKey() instanceof String)) throw new IOException("Invalid key");
                            pluginStorage.put((String)e.getKey(),e.getValue());
                        }
                    }
                } catch (IOException | ClassNotFoundException | RuntimeException e) {
                    storageReadFailed=true;
                    pluginStorage.clear();
                    System.err.println("[Client plugin] Settings could not be read safely. Original file preserved; writes disabled until restart with valid settings.");
                }
            }
            purgePasswords();
        }
        SaveStorage();
    }
    // Remove known cleartext legacy credential entries without ever logging their values.
    private static void purgePasswords() {
        if(pluginStorage.containsKey("login-pass") || pluginStorage.containsKey("login-credentials")) {
            pluginStorage.remove("login-pass");
            pluginStorage.remove("login-credentials");
            pluginStorage.put(DIRTY,true);
        }
    }
    public static synchronized void SaveStorage() {
        if(storageFile==null || storageReadFailed) return;
        synchronized(pluginStorage) {
            purgePasswords();
            if(!pluginStorage.containsKey(DIRTY)) return;
            Path temp=null;
            try {
                HashMap<String,Object> copy=new HashMap<>(pluginStorage);
                copy.remove(DIRTY);
                temp=Files.createTempFile(storageFile.getParent(),".plsto-",".tmp");
                try(FileOutputStream file=new FileOutputStream(temp.toFile());
                    ObjectOutputStream out=new ObjectOutputStream(file)) {
                    out.writeObject(copy); out.flush(); file.getFD().sync();
                }
                // A failed move preserves the original file and dirty flag.
                Files.move(temp,storageFile,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
                pluginStorage.remove(DIRTY);
            } catch(IOException | RuntimeException e) { error("repository","SaveStorage",e); }
            finally { if(temp!=null) try { Files.deleteIfExists(temp); } catch(IOException ignored) {} }
        }
    }
    public static void Update(){fire("Update",Plugin::Update);}
    public static void Draw(){fire("Draw",Plugin::_draw);livingworld.ClientDiagnostics.draw();}
    public static void LateDraw(){fire("LateDraw",Plugin::_lateDraw);}
    public static void NPCOverheadDraw(Npc n,int x,int y){fire("NPCOverheadDraw",p->p.NPCOverheadDraw(n,x,y));}
    public static void PlayerOverheadDraw(Player n,int x,int y){fire("PlayerOverheadDraw",p->p.PlayerOverheadDraw(n,x,y));}
    public static void ProcessCommand(JagString command) {
        if(command==null) return;
        String s=command.toString().trim();
        if(s.isEmpty()) return;
        String[] t=s.split("\\s+");
        String[] a=Arrays.copyOfRange(t,1,t.length);
        fire("ProcessCommand",p->p.ProcessCommand(t[0],a.clone()));
    }
    public static void ComponentDraw(int i,Component c,int x,int y){fire("ComponentDraw",p->p.ComponentDraw(i,c,x,y));}
    public static void OnVarpUpdate(int id,int v){fire("OnVarpUpdate",p->p.OnVarpUpdate(id,v));}
    public static void OnXPUpdate(int s,int xp){livingworld.ClientDiagnostics.xp(s,xp);fire("OnXPUpdate",p->p.OnXPUpdate(s,xp));}
    public static void OnLogout(){livingworld.ClientDiagnostics.resetXp();fire("OnLogout",Plugin::OnLogout);SaveStorage();}
    public static void DrawMiniMenu(MiniMenuEntry e){fire("DrawMiniMenu",p->p.DrawMiniMenu(e));}
    public static void OnMiniMenuCreate(){API.customMiniMenuIndex=0;fire("OnMiniMenuCreate",p->p.OnMiniMenuCreate(API.GetMiniMenuEntries()));}
    public static void OnLogin(){if(client.gameState!=30) fire("OnLogin",Plugin::OnLogin);}
    public static void OnKillingBlowNPC(int id,int x,int z){fire("OnKillingBlowNPC",p->p.OnKillingBlowNPC(id,x,z));}
}
