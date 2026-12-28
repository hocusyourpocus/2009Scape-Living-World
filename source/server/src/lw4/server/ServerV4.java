package lw4.server;

import core.api.ContentAPIKt;
import core.cache.def.impl.AnimationDefinition;
import core.game.component.Component;
import core.game.container.Container;
import core.game.dialogue.DialogueAction;
import core.game.global.action.DropListener;
import core.game.node.Node;
import core.game.node.entity.Entity;
import core.game.node.entity.impl.Animator;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.system.MoneyPouch;
import core.game.world.map.Location;
import core.game.world.GameWorld;
import core.game.world.update.flag.EntityFlag;
import core.game.world.update.flag.PlayerFlags530;
import core.game.dialogue.DialoguePlugin;
import core.game.world.update.flag.context.Animation;
import core.net.packet.in.Packet;
import content.global.skill.summoning.pet.Pets;
import kotlin.jvm.functions.Function0;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/** Optional owner UI for the Living World 530 server. No extra packet types. */
public final class ServerV4 {
    static final String SESSION = "lw4:session";
    static final String SHOP_EVENT = "lw4:shop-event";
    static final int ANIMATION_SLOT = new PlayerFlags530.Animate().getOrdinal();
    static final String LAST_X = "/save:lw-v4-last-withdraw";
    static final long MAP_LEASE = TimeUnit.SECONDS.toNanos(30);
    static final long REQUEST_LEASE = TimeUnit.SECONDS.toNanos(60);
    static final int BANK = 762, SHOP = 620;
    static final int NONE = 0, MAP = 1, BROWSING = 2;
    static final int THINK = 857, NOD = 855;
    private ServerV4() {}

    static final class Session {
        String previous;
        long lastHello;
        volatile long mapExpires;
        volatile boolean viewingMap;
        int activity;
        Animation pose;
        int shopTick;
        Location shopOrigin;
        Request pending;
        Request confirmed;
    }

    static Session session(Player player) {
        if (player == null || player.isArtificial()) return null;
        Object value = player.getAttribute(SESSION);
        return value instanceof Session ? (Session)value : null;
    }

    public static boolean optedIn(Player player) {
        return session(player) != null;
    }

    /** Consumes only our three exact commands. No console, parsing or remote balance changes. */
    public static boolean command(Player player, String message) {
        if (message == null) return false;
        String name = message.startsWith("::") ? message.substring(2) : message;
        if (!"lwv4hello".equals(name) && !"lwv4map".equals(name) && !"lwv4idle".equals(name)) return false;
        if (player == null || player.isArtificial() || !player.isActive()) return true;
        Session state = session(player);
        if ("lwv4hello".equals(name)) {
            long now = System.nanoTime();
            if (state != null) {
                if (now - state.lastHello > TimeUnit.SECONDS.toNanos(4)) {
                    state.lastHello = now;
                    state.previous = null;
                    sync(player, state);
                }
                return true;
            }
            state = new Session();
            state.lastHello = now;
            player.setAttribute(SESSION, state);
            int saved = amount(player.getAttribute(LAST_X));
            if (saved > 0) player.getBank().updateLastAmountX(saved);
            sync(player, state);
        } else if (state != null) {
            state.mapExpires = System.nanoTime() + MAP_LEASE;
            state.viewingMap = "lwv4map".equals(name);
        }
        return true;
    }

    public static void logout(Player player) {
        if (player != null && player.isArtificial()) {
            Object event = player.getAttribute(SHOP_EVENT);
            if (event instanceof Session) finishResident(player, (Session)event);
            return;
        }
        Session state = session(player);
        if (state == null) return;
        cancelWarning(player, state);
        state.confirmed = null;
        player.removeAttribute(SESSION);
        stopOwnPose(player, state);
    }

    static String packet(int gp, String status, boolean auto) {
        if ("PIN".equals(status)) return "LWV4|P|-1|PIN|0";
        if (gp < 0 || !("OK".equals(status) || "LOCK".equals(status))) return "LWV4|P|-1|OFF|0";
        return "LWV4|P|" + gp + "|" + status + "|" + (auto ? '1' : '0');
    }

    static String balance(Player player) {
        // All ordinary income, purchase and transfer paths stay with MoneyPouch.
        // Read its own balance (never 'available', which includes loose coins).
        synchronized (MoneyPouch.class) {
            if (MoneyPouch.handler == null) return packet(-1, "OFF", false);
            if (!player.getBankPinManager().isUnlocked()) return packet(-1, "PIN", false);
            boolean ok = MoneyPouch.enabled(player) && !player.getLocks().isInteractionLocked();
            int gp = MoneyPouch.balance(player);
            boolean auto = MoneyPouch.auto(player);
            // V12.8 returns zero on an invalid save as well as an empty purse.
            // Its auto() also reports false for every blocked user, even if enabled.
            if (!ok) {
                Object raw = player.getAttribute("money-pouch27");
                if (raw instanceof String && !((String)raw).isEmpty()) {
                    Object decoded = org.json.simple.JSONValue.parse((String)raw);
                    if (!(decoded instanceof java.util.Map)) return packet(-1, "OFF", false);
                    java.util.Map<?,?> saved = (java.util.Map<?,?>)decoded;
                    if (!Long.valueOf(1).equals(saved.get("v")) || !Long.valueOf(gp).equals(saved.get("gp"))
                        || !(saved.get("collect") instanceof Boolean) || !(saved.get("log") instanceof java.util.List))
                        return packet(-1, "OFF", false);
                    auto = Boolean.TRUE.equals(saved.get("collect"));
                }
            }
            return packet(gp, ok ? "OK" : "LOCK", auto);
        }
    }

    static void sync(Player player, Session state) {
        String message;
        try { message = balance(player); }
        catch (RuntimeException unavailable) { message = packet(-1, "OFF", false); }
        if (!message.equals(state.previous)) {
            player.sendMessage(message);
            state.previous = message;
        }
    }

    /** Register visual changes after movement and timers, before prepare closes this tick's masks. */
    public static void tick(Entity entity) {
        if (entity instanceof Player) tick((Player)entity);
    }

    /** A native shop did open. Some resident transactions close it again within the same script call. */
    public static void residentShop(Player p) {
        if (!p.isArtificial() || !p.isActive() || p.getAttribute(SHOP_EVENT) != null
                || !p.getInterfaceManager().hasMainComponent(SHOP) || p.getAttribute("shop-cont") == null
                || p.getLocation() == null || !canPose(p) || p.getAnimator().isAnimating()) return;
        Session event = new Session();
        event.shopTick = GameWorld.getTicks();
        event.shopOrigin = Location.create(p.getLocation());
        p.setAttribute(SHOP_EVENT, event); // Transient marker only, never a negotiated UI session.
    }

    static void finishResident(Player p, Session event) {
        p.removeAttribute(SHOP_EVENT);
        if (event.pose == null) return;
        p.getUpdateMasks().unregisterSynced(ANIMATION_SLOT);
        if (p.isActive() && !p.getAnimator().isAnimating() && !p.getUpdateMasks().isUpdating())
            p.getUpdateMasks().register(EntityFlag.Animate, Animator.RESET_A);
        event.pose = null;
    }

    static void residentTick(Player p, Session event) {
        int elapsed = GameWorld.getTicks() - event.shopTick;
        if (elapsed < 0 || elapsed > (event.pose == null ? 1 : 2) || !p.isActive()
                || !event.shopOrigin.equals(p.getLocation()) || !canPose(p) || p.getAnimator().isAnimating()) {
            finishResident(p, event);
            return;
        }
        if (event.pose != null) return;
        AnimationDefinition def = AnimationDefinition.forId(NOD);
        if (def == null || def.durations == null || def.durations.length == 0) {
            finishResident(p, event);
            return;
        }
        // Visual mask only. Never start a bot action, animation clock, movement, lock, or pulse.
        Animation nod = new Animation(NOD, Animator.Priority.LOW);
        if (p.getUpdateMasks().register(EntityFlag.Animate, nod, true)) event.pose = nod;
        else finishResident(p, event);
    }

    public static void tick(Player player) {
        if (player != null && player.isArtificial()) {
            Object event = player.getAttribute(SHOP_EVENT);
            if (event instanceof Session) residentTick(player, (Session)event);
            return;
        }
        Session state = session(player);
        if (state == null || !player.isActive()) return;
        sync(player, state);
        if (state.pending != null && !state.pending.current(player, state)) cancelWarning(player, state);
        activity(player, state);
    }

    static boolean canPose(Player p) {
        return !p.inCombat() && !p.getProperties().getCombatPulse().isAttacking()
            && !p.getProperties().getCombatPulse().isInCombat() && p.getImpactHandler().getImpactQueue().isEmpty()
            && !Boolean.TRUE.equals(p.getAttribute("state:death"))
            && p.getSkills().getLifepoints() > 0 && !p.getLocks().isInteractionLocked()
            && !p.getWalkingQueue().hasPath() && !p.getWalkingQueue().isMoving()
            && !p.getProperties().isTeleporting() && p.getProperties().getTeleportLocation() == null
            && !p.getPulseManager().hasPulseRunning() && ContentAPIKt.getCutscene(p) == null;
    }

    static void stopOwnPose(Player p, Session state) {
        Animation old = state.pose;
        state.pose = null;
        if (old != null) p.getUpdateMasks().unregisterSynced(ANIMATION_SLOT);
        if (old != null && p.getAnimator().getAnimation() == old && p.getAnimator().isAnimating())
            p.getAnimator().stop();
    }

    static int intent(boolean map, long expires, long now, boolean shop) {
        return map && expires - now > 0 ? MAP : shop ? BROWSING : NONE;
    }

    static void activity(Player p, Session state) {
        int next = intent(state.viewingMap, state.mapExpires, System.nanoTime(),
            p.getInterfaceManager().hasMainComponent(SHOP) && p.getAttribute("shop-cont") != null);
        boolean starting = state.activity != next;
        if (starting) {
            stopOwnPose(p, state);
            state.activity = next;
        }
        if (next == NONE || (!starting && state.pose == null)) return;
        if (!canPose(p)) {
            stopOwnPose(p, state);
            return; // re-open to resume after any interruption
        }
        if (!starting) {
            if (p.getAnimator().getAnimation() != state.pose || !p.getAnimator().isAnimating())
                stopOwnPose(p, state);
            return;
        }
        if (p.getAnimator().isAnimating()) return;
        // The stock 530 cache has a thinking gesture and a nod, no new prop assets required.
        int id = next == MAP ? THINK : NOD;
        AnimationDefinition definition = AnimationDefinition.forId(id);
        if (definition == null || definition.durations == null || definition.durations.length == 0) return;
        Animation pose = new Animation(id, Animator.Priority.LOW);
        if (p.animate(pose)) {
            state.pose = pose;
            // Native masks coalesce by ordinal. Existing peers receive a single frame and later peers
            // receive the live gesture through writeSynced until preemption, expiry, close or logout.
            p.getUpdateMasks().register(EntityFlag.Animate, pose, true);
        }
    }

    static int amount(Object input) {
        if (!(input instanceof Number || input instanceof String)) return 0;
        String text = input.toString();
        if (text.isEmpty() || text.length() > 10) return 0;
        long total = 0;
        for (int i = 0; i < text.length(); i++) {
            int digit = text.charAt(i) - '0';
            if (digit < 0 || digit > 9) return 0;
            total = total * 10 + digit;
        }
        return total <= Integer.MAX_VALUE ? (int)total : 0;
    }

    static class Target {
        final int slot, id, quantity, charge;
        final Item item;
        final long deadline = System.nanoTime() + REQUEST_LEASE;
        final AtomicBoolean used = new AtomicBoolean();
        Target(int slot, Item item) {
            this.slot = slot;
            this.item = item;
            id = item == null ? -1 : item.getId();
            quantity = item == null ? 0 : item.getAmount();
            charge = item == null ? -1 : item.getCharge();
        }
        boolean unchanged(Container inventory) {
            return item != null && slot >= 0 && slot < inventory.capacity() && item == inventory.get(slot)
                && item.getId() == id && item.getAmount() == quantity && item.getCharge() == charge
                && deadline - System.nanoTime() > 0;
        }
    }

    static final class Transfer extends Target {
        final Session session;
        final Component bank;
        Transfer(Session session, Component bank, int slot, Item item) {
            super(slot, item);
            this.session = session;
            this.bank = bank;
        }
    }

    /** Capture the exact stack and bank view when the native X dialogue opens. */
    public static Object snapshot(Player p, int slot, boolean withdraw) {
        Session state = session(p);
        if (state == null || !p.getInterfaceManager().hasMainComponent(BANK)) return null;
        Container source = withdraw ? p.getBank() : p.getInventory();
        Item item = slot >= 0 && slot < source.capacity() ? source.get(slot) : null;
        return new Transfer(state, p.getInterfaceManager().getOpened(), slot, item);
    }

    public static boolean transfer(Player p, int slot, boolean withdraw, Object snapshot, Object input, Function0<?> after) {
        if (!(snapshot instanceof Transfer)) return false; // original path for old clients and deposit boxes
        Transfer request = (Transfer)snapshot;
        if (!request.used.compareAndSet(false, true)) return true;
        int n = amount(input);
        if (n <= 0 || !p.isActive() || request.session != session(p) || request.slot != slot
            || !p.getBankPinManager().isUnlocked() || !p.getInterfaceManager().hasMainComponent(BANK)
            || request.bank != p.getInterfaceManager().getOpened()
            || !request.unchanged(withdraw ? p.getBank() : p.getInventory())) return true;
        if (withdraw) {
            int before = p.getBank().getAmount(request.id);
            p.getBank().takeItem(slot, n);
            if (p.getBank().getAmount(request.id) < before) {
                p.getBank().updateLastAmountX(n);
                p.setAttribute(LAST_X, n);
            }
        } else p.getBank().addItem(slot, n);
        if (after != null) after.invoke();
        return true;
    }

    static final class Request extends Target {
        final Session issuingSession;
        final Component dialog;
        final Location position;
        DialogueAction guarded;
        boolean armed;
        Request(Player p, Item item) {
            super(item.getSlot(), item);
            issuingSession = session(p);
            dialog = p.getInterfaceManager().getChatbox();
            position = Location.create(p.getLocation());
        }
        boolean current(Player p, Session state) {
            return state.pending == this && p.isActive() && p.getLocation().equals(position)
                && dialog != null && p.getInterfaceManager().getChatbox() == dialog
                && unchanged(p.getInventory());
        }
    }

    static boolean risky(long stackValue) { return stackValue >= 100_000L; }

    /** Keep original destroy/dissolve wording. Guard only their affirmative action. */
    public static void guardDestroy(Player p, DialogueAction original, Item item) {
        Session state = session(p);
        if (state == null) ContentAPIKt.addDialogueAction(p, original);
        else protect(p, state, item, original, false);
    }

    static void cancelWarning(Player p, Session state) {
        Request request = state.pending;
        state.pending = null;
        if (request != null) p.getDialogueInterpreter().getActions().remove(request.guarded);
    }

    static void protect(Player p, Session state, Item item, DialogueAction action, boolean drop) {
        cancelWarning(p, state);
        Request request = new Request(p, item);
        state.pending = request;
        request.guarded = (actor, button) -> {
            if (actor != p || state != session(p) || !request.used.compareAndSet(false, true)) return;
            boolean valid = button == 3 && request.armed && request == state.pending && p.isActive()
                && request.unchanged(p.getInventory()) && request.position.equals(p.getLocation())
                && !p.getLocks().isInteractionLocked();
            if (state.pending == request) state.pending = null;
            if (!valid) return;
            if (drop) state.confirmed = request;
            try { action.handle(actor, button); }
            finally { state.confirmed = null; }
        };
        ContentAPIKt.addDialogueAction(p, request.guarded);
    }

    // PacketProcessor closes the box before calling DialogueAction.handle.
    // Identify the live component and the matching action before that native close.
    public static void escape(Packet packet) {
        if (!(packet instanceof Packet.CloseIface)) return;
        Player p = ((Packet.CloseIface)packet).getPlayer();
        Session state = session(p);
        if (state == null) return;
        if (state.pending != null) {
            Component modal = state.pending.dialog;
            cancelWarning(p, state);
            if (modal != null && modal == p.getInterfaceManager().getChatbox()) p.getInterfaceManager().closeChatbox();
        }
        DialoguePlugin current = p.getDialogueInterpreter().getDialogue();
        if (current != null) {
            String name = current.getClass().getName();
            if (name.equals("content.global.skill.construction.RemovalDialogue")
                    || name.equals("content.global.skill.construction.BuildOptionPlugin$RemoveDialogue")
                    || name.equals("content.global.skill.summoning.familiar.DismissDialoguePlugin")) current.end();
        }
    }

    public static void reply(Packet packet) {
        if (!(packet instanceof Packet.ContinueOption)) return;
        Packet.ContinueOption option = (Packet.ContinueOption)packet;
        Player p = option.getPlayer();
        Session state = session(p);
        if (state == null || state.pending == null) return;
        Request request = state.pending;
        java.util.List<DialogueAction> actions = p.getDialogueInterpreter().getActions();
        request.armed = option.getIface() == 94 && option.getChild() == 3
            && !actions.isEmpty() && actions.get(0) == request.guarded && request.current(p, state);
    }

    public static Object queued(Player p, Item item) {
        Session state = session(p);
        return state == null || state.confirmed == null || state.confirmed.item != item ? null : state.confirmed;
    }

    public static boolean stale(Player p, Object target) {
        if (!(target instanceof Request)) return false;
        Request request = (Request)target;
        return request.issuingSession != session(p) || !p.isActive() || !request.position.equals(p.getLocation())
            || p.getLocks().isInteractionLocked() || p.getLocks().getEquipmentLock() != null
            || request.item.getSlot() != request.slot || !request.unchanged(p.getInventory());
    }

    public static String option(Player p) {
        Session state = session(p);
        return state != null && state.confirmed != null ? "drop" : ContentAPIKt.getUsedOption(p);
    }

    public static boolean confirmDrop(Player p, Node node) {
        Session state = session(p);
        if (state == null || !(node instanceof Item)) return false;
        Item item = (Item)node;
        if (state.confirmed != null) return item != state.confirmed.item;
        if (!"drop".equals(ContentAPIKt.getUsedOption(p)) || Pets.forId(item.getId()) != null
            || !risky(item.getValue())) return false;
        if (!p.isActive() || p.getLocks().isInteractionLocked() || p.getLocks().getEquipmentLock() != null)
            return true;
        p.getDialogueInterpreter().sendDestroyItem(item.getId(), item.getName());
        p.getPacketDispatch().sendString("Are you sure you want to drop this item?", 94, 7);
        p.getPacketDispatch().sendString(item.getName() + (item.getAmount() > 1 ? " x " + item.getAmount() : ""), 94, 8);
        // Re-enter the native handler including grave/lock checks and queued ownership checks.
        protect(p, state, item, (actor, button) -> DropListener.Companion.drop(actor, item), true);
        return true;
    }

    // Public bot messages are built once by the server, before observer fan-out.
    // Leave real players, system messages, private messages, and NPC script text alone.
    private static final Pattern FILLER = Pattern.compile(
        "(?i)\\b(?:to be honest|as a matter of fact|at the moment|actually|basically|personally|really|currently)\\b,?\\s*");
    private static final Pattern SPACE = Pattern.compile("\\s+");
    static String concise(String text) {
        if (text == null || text.length() <= 80) return text;
        String clean = SPACE.matcher(text).replaceAll(" ").trim();
        if (clean.length() <= 80) return clean;
        String simple = FILLER.matcher(clean).replaceAll("").trim();
        if (!simple.isEmpty() && simple.length() <= 80) return simple;
        for (int i = 0; i < Math.min(80, simple.length()); i++) {
            if (".!?".indexOf(simple.charAt(i)) >= 0 && i > 1
                && (i + 1 == simple.length() || simple.charAt(i + 1) == ' '))
                return simple.substring(0, i + 1);
        }
        // Never split a name, quote an incomplete price or fabricate a trade offer.
        if (clean.endsWith("?")) return "Can we talk about that in a moment?";
        return "It's a long story. I'll keep it brief.";
    }

    public static String speech(Entity actor, String text) {
        return actor instanceof Player && ((Player)actor).isArtificial() ? concise(text) : text;
    }
    public static int chatLength(String before, String after, int original) {
        return before == after ? original : after.length();
    }
}
