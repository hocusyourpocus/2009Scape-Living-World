package local.quests

import core.api.*
import core.game.interaction.*
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Location

typealias Act = (Player, Node) -> Boolean
typealias Use = (Player, Node, Node) -> Boolean

/**
 * Adds quest interactions in front of whatever the game already does.
 * A quest handler returns true when it dealt with the click; otherwise the original behaviour runs.
 */
class Hooks {
    companion object {
        private fun <T> map(name: String): HashMap<String, T> {
            val f = InteractionListeners::class.java.getDeclaredField(name)
            f.isAccessible = true
            @Suppress("UNCHECKED_CAST") return f.get(InteractionListeners) as HashMap<String, T>
        }
        private val acts by lazy { map<Act>("listeners") }
        private val uses by lazy { map<Use>("useWithListeners") }
        private val anyUses by lazy { map<Use>("useAnyWithListeners") }
        private val scripts by lazy { map<InteractionListener.InteractionMetadata>("interactions") }
        private val mine = HashMap<String, ArrayList<Act>>()
        private val mineUse = HashMap<String, ArrayList<Use>>()
        private val mineAny = HashMap<String, ArrayList<Use>>()
        val count get() = mine.size + mineUse.size + mineAny.size

        private fun original(p: Player, n: Node, key: String, type: IntType, opt: String, old: Act?) {
            val m = old ?: acts["${type.ordinal}:$opt"]
            if (m != null) { m(p, n); return }
            val s = scripts["${type.ordinal}:${n.id}:$opt"] ?: scripts["${type.ordinal}:$opt"]
            if (s != null) {
                p.scripts.setInteractionScript(n, Interaction(s.handler, s.distance, s.persist))
                return
            }
            val option = n.interaction?.options?.firstOrNull { it != null && it.name.equals(opt, true) }
            when (n) {
                is Scenery -> if (PluginInteractionManager.handle(p, n)) return
                is NPC -> if (option != null && PluginInteractionManager.handle(p, n, option)) return
                is Item -> if (option != null && PluginInteractionManager.handle(p, n, option)) return
            }
            if (option == null || option.handler == null) { p.sendMessage("Nothing interesting happens."); return }
            // The player has already walked to the target, so the handler can run directly.
            try { if (!option.handler.handle(p, n, opt)) p.sendMessage("Nothing interesting happens.") }
            catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun act(type: IntType, ids: IntArray, opts: List<String>, h: Act) {
        for (id in ids) for (o in opts) {
            val opt = o.lowercase()
            val key = "$id:${type.ordinal}:$opt"
            val list = mine.getOrPut(key) {
                val old = acts[key]
                val l = ArrayList<Act>()
                acts[key] = { p, n ->
                    if (p.isArtificial || !l.any { guard(p) { it(p, n) } }) original(p, n, key, type, opt, old)
                    true
                }
                l
            }
            list += h
        }
    }
    private inline fun guard(p: Player, f: () -> Boolean): Boolean = try { f() } catch (e: Exception) {
        e.printStackTrace(); log(this::class.java, core.tools.Log.ERR, "Quest interaction failed: $e"); true
    }

    fun npc(vararg ids: Int, opt: String = "talk-to", h: (Player, NPC) -> Boolean) =
        act(IntType.NPC, ids, opt.split("|")) { p, n -> h(p, n as NPC) }
    fun obj(vararg ids: Int, opt: String, h: (Player, Scenery) -> Boolean) =
        act(IntType.SCENERY, ids, opt.split("|")) { p, n -> h(p, n as Scenery) }
    fun item(vararg ids: Int, opt: String, h: (Player, Item) -> Boolean) =
        act(IntType.ITEM, ids, opt.split("|")) { p, n -> h(p, n as Item) }
    fun ground(vararg ids: Int, opt: String = "take", h: (Player, Item) -> Boolean) =
        act(IntType.GROUNDITEM, ids, opt.split("|")) { p, n -> h(p, n as Item) }

    private fun use(type: IntType, used: Int, with: Int, h: Use) {
        val key = "$used:$with:${type.ordinal}"
        val list = mineUse.getOrPut(key) {
            val old = uses[key] ?: (if (type == IntType.ITEM) uses["$with:$used:${type.ordinal}"]?.let { f -> { p: Player, a: Node, b: Node -> f(p, b, a) } } else null)
                ?: anyUses["$with:${type.ordinal}"]
            val l = ArrayList<Use>()
            uses[key] = { p, u, w ->
                if (p.isArtificial || !l.any { guard(p) { it(p, u, w) } }) {
                    if (old != null) old(p, u, w)
                    else UseWithHandler.run(core.game.node.item.Item::class.java.cast(u).let { core.game.interaction.NodeUsageEvent(p, 0, it, w) })
                }
                true
            }
            l
        }
        list += h
    }
    fun useOnNpc(items: IntArray, npcs: IntArray, h: (Player, Item, NPC) -> Boolean) {
        for (i in items) for (n in npcs) use(IntType.NPC, i, n) { p, u, w -> h(p, u as Item, w as NPC) }
    }
    fun useOnObj(items: IntArray, objs: IntArray, h: (Player, Item, Scenery) -> Boolean) {
        for (i in items) for (o in objs) use(IntType.SCENERY, i, o) { p, u, w -> h(p, u as Item, w as Scenery) }
    }
    fun useOnItem(a: Int, b: Int, h: (Player, Item, Item) -> Boolean) =
        use(IntType.ITEM, a, b) { p, u, w -> h(p, u as Item, w as Item) }

    /** Where the player stands to use something that cannot be walked right up to. */
    fun reach(vararg ids: Int, type: IntType = IntType.SCENERY, at: (Player, Node) -> Location) {
        for (id in ids) InteractionListeners.addDestOverride(type.ordinal, id) { e, n -> if (e is Player) at(e, n) else n.location }
        // Using an item on something looks its position up under a separate name.
        InteractionListeners.addDestOverrides(type.ordinal, ids, arrayOf("use")) { e, n -> if (e is Player) at(e, n) else n.location }
    }
}

fun ids(vararg v: Int) = v
