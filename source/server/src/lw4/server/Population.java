package lw4.server;

import core.game.node.entity.player.Player;
import core.game.world.GameSettings;
import core.game.world.GameWorld;
import core.game.world.repository.NodeList;
import core.game.world.repository.Repository;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;

/** One admission policy per world JVM. Reads only this server's settings and roster. */
public final class Population {
    private static final boolean UNIFIED =
        Population.class.getResource("/core/game/bots/CognitivePulseMap.class") != null;
    private static Timer timer;

    private Population() {}

    static int cap(boolean enabled, int configured) {
        return enabled ? Math.max(0, configured) : 0;
    }

    public static int limit() {
        GameSettings settings = GameWorld.getSettings();
        return settings == null ? 0 : cap(settings.getEnable_bots(), settings.getMax_adv_bots());
    }

    static boolean available(NodeList<Player> players, int cap, int requested) {
        if (cap <= 0 || requested < 1 || requested > cap) return false;
        synchronized (players) {
            // Slot 0 is a sentinel. A user in a real player slot never spends a bot allowance.
            if (players.length() - 1 - players.size() < requested) return false;
            if (players.size() <= cap - requested) return true;
            int remaining = cap - requested;
            for (Player actor : players) {
                if (actor != null && actor.isArtificial() && --remaining < 0) return false;
            }
            return true;
        }
    }

    public static boolean room(int requested) {
        int cap = limit();
        return cap > 0 && available(Repository.getPlayers(), cap, requested);
    }

    // Use the native "already has helpers" branch so the rest of the event
    // continues even if the world does not have room for the whole crew.
    public static boolean skipCrew(boolean alreadyPresent, int size) {
        return alreadyPresent || UNIFIED || !room(size);
    }

    // AIPlayer used to ignore a failed NodeList.add and continue initialization.
    // Serialize the count with the add, including in-flight actors before init().
    public static boolean admit(NodeList<Player> players, Player actor) {
        return admit(players, actor, limit());
    }

    static boolean admit(NodeList<Player> players, Player actor, int cap) {
        synchronized (players) {
            if (!actor.isArtificial()) return players.add(actor);
            if (!available(players, cap, 1) || !players.add(actor)) throw new Limit();
            return true;
        }
    }

    static final class Limit extends RuntimeException {
        private static final long serialVersionUID = 1L;
        Limit() { super("No free artificial player slot", null, false, false); }
    }

    /** 1.4 already supplies unified residents. Do not compete with it using legacy crews. */
    public static boolean nativeEnabled(GameSettings settings) {
        return !UNIFIED && settings != null && settings.getEnable_bots()
            && settings.getMax_adv_bots() > 0 && room(1);
    }

    public static int lastIndex(GameSettings settings) {
        if (!nativeEnabled(settings)) return -1;
        return Math.min(settings.getMax_adv_bots(), Repository.getPlayers().length()-1) - 1;
    }

    private static void runIfFree(Runnable action) {
        if (!room(1)) return;
        try { action.run(); }
        catch (Limit full) { /* another producer took the final slot */ }
    }

    public static void start(ExecutorService executor, Runnable action) {
        try { executor.execute(() -> runIfFree(action)); }
        finally { executor.shutdown(); }
    }

    // The original loop allocated a new non-daemon thread per adventurer.
    public static synchronized Timer timer() {
        if (timer == null) timer = new Timer("World resident arrivals", true);
        return timer;
    }

    public static void schedule(Timer scheduler, TimerTask task, long delay) {
        scheduler.schedule(new Arrival(task), delay);
    }

    static final class Arrival extends TimerTask {
        private final TimerTask task;
        Arrival(TimerTask task) { this.task = task; }
        public void run() { runIfFree(task); }
    }
}
