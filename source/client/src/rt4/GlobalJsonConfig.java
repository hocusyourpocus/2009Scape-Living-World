package rt4;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.awt.DisplayMode;
import java.awt.GraphicsEnvironment;

/** Validated configuration for the single-player edition. Existing field ABI retained. */
public class GlobalJsonConfig {
    public static GlobalJsonConfig instance;
    String ip_management = "localhost";
    String ip_address = "localhost";
    int world = 1;
    int server_port = 43594;
    int game_port = 43595;
    int wl_port = 43595;
    int js5_port = 43595;
    boolean mouseWheelZoom = GlobalConfig.MOUSEWHEEL_ZOOM;
    public String pluginsFolder = "plugins";
    public int fps = 60;
    public boolean allowRemote = false;
    public boolean safeMode = false;
    public boolean diagnosticsOverlay = false;
    public boolean rememberWindowSize = false;
    public int idleFps = 0;
    public int windowWidth = 1024;
    public int windowHeight = 768;
    public java.util.Set<String> disabledPlugins = java.util.Collections.emptySet();

    public boolean pluginEnabled(String folder) {
        return !safeMode && !disabledPlugins.contains(folder.toLowerCase(java.util.Locale.ROOT));
    }

    private static int integer(JsonObject object, String key, int fallback, int min, int max) {
        JsonElement value = object.get(key);
        if (value == null || value.isJsonNull()) return fallback;
        try {
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException();
            int result = new java.math.BigDecimal(value.getAsString()).intValueExact();
            if (result < min || result > max) throw new IllegalArgumentException();
            return result;
        } catch (RuntimeException e) {
            System.err.println("[Client configuration] Invalid " + key + "; using " + fallback);
            return fallback;
        }
    }
    private static String string(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        if (value == null || value.isJsonNull()) return fallback;
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            String s = value.getAsString().trim();
            if (!s.isEmpty()) return s;
        }
        System.err.println("[Client configuration] Invalid " + key + "; using default.");
        return fallback;
    }
    private static boolean bool(JsonObject obj, String key, boolean fallback) {
        JsonElement v = obj.get(key);
        if (v == null || v.isJsonNull()) return fallback;
        if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isBoolean()) return v.getAsBoolean();
        System.err.println("[Client configuration] Invalid " + key + "; using default.");
        return fallback;
    }
    private static boolean loopback(String host) {
        return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) ||
            "::1".equals(host) || "0:0:0:0:0:0:0:1".equals(host);
    }
    private static String endpoint(JsonObject o, String key, boolean allowRemote) {
        String host = string(o, key, "localhost");
        if (!allowRemote && !loopback(host)) {
            System.err.println("[Client configuration] Non-loopback " + key + " rejected; using localhost.");
            return "localhost";
        }
        if (host.length() > 253 || host.matches(".*[\\s/\\\\?#@].*")) {
            System.err.println("[Client configuration] Invalid hostname; using localhost.");
            return "localhost";
        }
        return host;
    }
    public static void load(String path) {
        GlobalJsonConfig cfg = new GlobalJsonConfig();
        try (Reader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            JsonObject o = new Gson().fromJson(reader, JsonObject.class);
            if (o == null) throw new IllegalArgumentException("Empty configuration");
            cfg.allowRemote = bool(o, "allowRemote", false);
            cfg.ip_management = endpoint(o, "ip_management", cfg.allowRemote);
            cfg.ip_address = endpoint(o, "ip_address", cfg.allowRemote);
            cfg.world = integer(o, "world", 1, 1, 65534);
            cfg.server_port = integer(o, "server_port", 43594, 1, 65535);
            if ((long) cfg.server_port + cfg.world > 65535) {
                System.err.println("[Client configuration] World and game port overflow legacy range; using world 1 and game port 43594.");
                cfg.world = 1;
                cfg.server_port = 43594;
            }
            int defaultServicePort = cfg.server_port + cfg.world;
            cfg.game_port = integer(o, "game_port", defaultServicePort, 1, 65535);
            cfg.wl_port = integer(o, "wl_port", defaultServicePort, 1, 65535);
            cfg.js5_port = integer(o, "js5_port", defaultServicePort, 1, 65535);
            cfg.fps = integer(o, "fps", 60, 0, 360);
            if (cfg.fps != 0 && cfg.fps < 15) cfg.fps = 60;
            cfg.safeMode = bool(o, "safeMode", false) || Boolean.getBoolean("clientSafeMode");
            cfg.diagnosticsOverlay = bool(o, "diagnosticsOverlay", false);
            cfg.rememberWindowSize = bool(o, "rememberWindowSize", false);
            cfg.idleFps = integer(o, "idleFps", 0, 0, 360);
            if (cfg.idleFps != 0 && cfg.idleFps < 5) cfg.idleFps = 0;
            cfg.windowWidth = integer(o, "windowWidth", 1024, 765, 4096);
            cfg.windowHeight = integer(o, "windowHeight", 768, 503, 2160);
            JsonElement disabled = o.get("disabledPlugins");
            if (disabled != null && disabled.isJsonArray()) {
                java.util.Set<String> names = new java.util.HashSet<>();
                for (JsonElement item : disabled.getAsJsonArray()) {
                    if (names.size() >= 256) break;
                    if (item.isJsonPrimitive() && item.getAsJsonPrimitive().isString() &&
                        item.getAsString().matches("[A-Za-z0-9_$]{1,80}"))
                        names.add(item.getAsString().toLowerCase(java.util.Locale.ROOT));
                }
                cfg.disabledPlugins = java.util.Collections.unmodifiableSet(names);
            }
            cfg.mouseWheelZoom = bool(o, "mouseWheelZoom", cfg.mouseWheelZoom);
            cfg.pluginsFolder = string(o, "pluginsFolder", cfg.pluginsFolder);

        } catch (Exception e) {
            System.err.println("[Client configuration] Missing or unusable configuration; using local single-player defaults.");
            cfg = new GlobalJsonConfig();
        }
        if (Boolean.getBoolean("clientSafeMode")) cfg.safeMode = true;
        instance = cfg;
        livingworld.DisplaySupport.restoreWindowPreference(cfg);
        if (!cfg.allowRemote) GlobalConfig.DEFAULT_HOSTNAME = "localhost";
    }
    public static int resolveFps(String override, int configured, int refresh) {
        int target = configured;
        if (override != null) {
            try {
                int parsed = Integer.parseInt(override.trim());
                if (parsed != 0 && (parsed < 15 || parsed > 360)) throw new NumberFormatException();
                target = parsed;
            } catch (NumberFormatException e) {
                System.err.println("[Client configuration] Invalid clientFps override; using configured FPS.");
            }
        }
        if (target == 0) target = refresh;
        return target >= 15 && target <= 360 ? target : 60;
    }
    public static int targetFps() {
        int configured = instance == null ? 60 : instance.fps;
        int refresh = 60;
        try {
            if (!GraphicsEnvironment.isHeadless()) {
                DisplayMode mode = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDisplayMode();
                refresh = mode.getRefreshRate();
            }
        } catch (RuntimeException ignored) { /* fallback */ }
        return resolveFps(System.getProperty("clientFps"), configured, refresh);
    }
    public static int sanitizeFps(int fps) {
        return fps >= 15 && fps <= 360 ? fps : 60;
    }
    public static String loginProfile() {
        GlobalJsonConfig cfg = instance;
        return cfg == null ? "localhost:43594:1" :
            cfg.ip_address.toLowerCase(java.util.Locale.ROOT) + ":" + (cfg.game_port==cfg.server_port+cfg.world?cfg.server_port:cfg.game_port) + ":" + cfg.world;
    }
}
