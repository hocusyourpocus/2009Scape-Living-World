package local.quests

import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.build.DynamicRegion

// ---- items ----
fun Player.holds(id: Int, n: Int = 1) = inInventory(this, id, n)
fun Player.holdsAll(vararg v: Int) = v.all { holds(it) }
fun Player.wearing(id: Int) = inEquipment(this, id)
/** Carried, worn or banked. */
fun Player.owns(id: Int) = holds(id) || wearing(id) || inBank(this, id)
fun Player.take(id: Int, n: Int = 1): Boolean = holds(id, n) && removeItem(this, Item(id, n))
/** Gives an item, or leaves it at the player's feet when there is no room. */
fun Player.give(id: Int, n: Int = 1) = addItemOrDrop(this, id, n)
fun Player.swap(from: Int, to: Int): Boolean { if (!take(from)) return false; give(to); return true }
fun Player.level(skill: Int) = getStatLevel(this, skill)
fun Player.now(skill: Int) = getDynLevel(this, skill)
fun Player.msg(t: String) = sendMessage(t)
fun Player.tell(t: String): Boolean { scene(this) { say(t) }; return true }
fun Player.think(t: String): Boolean { scene(this) { me(t) }; return true }
fun Player.shows(id: Int, t: String): Boolean { scene(this) { item(id, t) }; return true }
fun Player.near(x: Int, y: Int, d: Int = 1) = location.withinDistance(Location.create(x, y, location.z), d)
fun Player.go(x: Int, y: Int, z: Int = 0) = teleport(this, Location.create(x, y, z))
fun Player.room(n: Int = 1): Boolean = (freeSlots(this) >= n).also { if (!it) msg("You don't have enough space in your inventory.") }
fun at(x: Int, y: Int, z: Int = 0): Location = Location.create(x, y, z)

// ---- world ----
/** A character that stands in the world permanently, for quest roles the base world never placed. */
fun place(id: Int, x: Int, y: Int, z: Int = 0, dir: Direction = Direction.SOUTH, roam: Int = 0): NPC {
    val n = NPC.create(id, Location.create(x, y, z), dir)
    n.isWalks = roam > 0
    n.isNeverWalks = roam == 0
    if (roam > 0) n.walkRadius = roam
    n.init()
    n.isAggressive = false // people in quests talk first
    return n
}
/** A ground item that only this player can see. */
fun drop(p: Player, id: Int, x: Int, y: Int, z: Int = 0): GroundItem = produceGroundItem(p, id, 1, Location.create(x, y, z))
fun later(ticks: Int, f: () -> Unit) = GameWorld.Pulser.submit(object : Pulse(maxOf(1, ticks)) {
    override fun pulse(): Boolean { f(); return true }
})
fun swapFor(o: Scenery, to: Int, ticks: Int) = replaceScenery(o, to, ticks)
/** Ladder, stairs or trapdoor use. */
fun climb(p: Player, x: Int, y: Int, z: Int, up: Boolean = false): Boolean {
    p.lock(3); animate(p, if (up) 828 else 827)
    later(1) { teleport(p, Location.create(x, y, z)) }
    return true
}
fun hop(p: Player, x: Int, y: Int, anim: Int = 1603, ticks: Int = 40): Boolean {
    forceMove(p, p.location, Location.create(x, y, p.location.z), 10, ticks, null, anim); return true
}

/** An opponent that belongs to one player. It cannot be attacked by, or attack, anybody else. */
open class Foe(id: Int, at: Location, val owner: Player, val hp: Int = 0, val levels: Int = 0,
               val style: CombatStyle = CombatStyle.MELEE, val maxHit: Int = 0,
               val weakTo: ((CombatStyle, BattleState?) -> Boolean)? = null, val refuse: String = "Your attack has no effect.",
               val onDeath: (Foe) -> Unit = {}) : NPC(id, at) {
    var dead = false
    fun begin(attack: Boolean = true): Foe {
        isRespawn = false
        init()
        if (levels > 0) for (s in intArrayOf(Skills.ATTACK, Skills.STRENGTH, Skills.DEFENCE, Skills.RANGE, Skills.MAGIC)) {
            skills.setStaticLevel(s, levels); skills.setLevel(s, levels)
        }
        if (hp > 0) { skills.setStaticLevel(Skills.HITPOINTS, hp); skills.setLevel(Skills.HITPOINTS, hp); skills.lifepoints = hp }
        isWalks = true
        walkRadius = 12
        properties.combatPulse.style = style
        setAttribute("no-spawn-return", true)
        owner.setAttribute("lwq:foe", this)
        if (attack) attack(owner)
        return this
    }
    override fun isAttackable(e: Entity, s: CombatStyle, message: Boolean): Boolean {
        if (e !== owner) { if (message && e is Player) e.sendMessage("This is not your fight."); return false }
        return super.isAttackable(e, s, message)
    }
    override fun canAttack(e: Entity) = e === owner
    override fun checkImpact(state: BattleState) {
        super.checkImpact(state)
        val w = weakTo
        if (w != null && state.attacker === owner && !w(state.style ?: CombatStyle.MELEE, state)) {
            if (state.estimatedHit > 0) state.estimatedHit = 0
            if (state.secondaryHit > 0) state.secondaryHit = 0
            owner.sendMessage(refuse)
        }
    }
    override fun tick() {
        if (!dead && (!owner.isActive || owner.skills.lifepoints <= 0 || !owner.location.withinDistance(location, 40))) { end(); return }
        super.tick()
    }
    override fun finalizeDeath(killer: Entity?) {
        dead = true
        super.finalizeDeath(killer)
        end()
        onDeath(this)
    }
    fun end() { dead = true; if (owner.getAttribute<Any?>("lwq:foe") === this) owner.removeAttribute("lwq:foe"); clear() }
}
fun Player.fighting(): Boolean = getAttribute<Foe?>("lwq:foe")?.let { !it.dead && it.isActive } ?: false

/** A private copy of a map area. Leaving, dying or logging out returns the player to [exit]. */
class Room(val p: Player, region: Int, val exit: Location) {
    val area: DynamicRegion = DynamicRegion.create(region)
    val base: Location = area.baseLocation
    private val sx = (region shr 8) shl 6
    private val sy = (region and 255) shl 6
    fun loc(x: Int, y: Int, z: Int = 0): Location = base.transform(x - sx, y - sy, z)
    fun enter(x: Int, y: Int, z: Int = 0) {
        p.setAttribute("/save:original-loc", exit)
        p.setAttribute("lwq:room", this)
        teleport(p, loc(x, y, z))
        registerLogoutListener(p, "lwq:room") { it.location = exit; it.removeAttribute("original-loc") }
    }
    fun leave(to: Location = exit) {
        p.removeAttribute("original-loc"); p.removeAttribute("lwq:room")
        clearLogoutListener(p, "lwq:room")
        teleport(p, to)
    }
}
fun Player.cell(): Room? = getAttribute("lwq:room")
/** An item that keeps reappearing in the world for anyone, like the game's own item spawns. */
fun spawnItem(id: Int, x: Int, y: Int, z: Int = 0, respawn: Int = 50) {
    core.game.system.config.GroundSpawnLoader.GroundSpawn(respawn, Item(id), Location.create(x, y, z)).init()
}
fun hatchet(p: Player) = content.data.skill.SkillingTool.getHatchet(p)
fun pickaxe(p: Player) = content.data.skill.SkillingTool.getPickaxe(p)
/** The stage this player has really played to, ignoring completion that was only granted to them. */
fun Player.played(q: content.data.Quests): Int = when (val k = core.game.node.entity.player.link.quest.QuestRepository.getQuests()[q]) {
    null -> 0
    is LwQuest -> k.at(this)
    is local.quest.AutoCompletedQuest -> 0
    else -> k.getStage(this)
}
/** Opens the skill chooser used by lamps and books. The choice is refused below [min]. */
fun pickSkill(p: Player, min: Int, chosen: (Int) -> Unit): Boolean {
    p.setAttribute("caller") { s: Int, x: Player ->
        if (getStatLevel(x, s) < min) x.sendMessage("You need at least level $min in ${Skills.SKILL_NAME[s]} for this.") else chosen(s)
    }
    openInterface(p, 134)
    return true
}
/** An experience lamp: rubbing it spends it on one skill. */
fun lamp(on: Hooks, id: Int, xp: Int, min: Int, opt: String = "rub") = on.item(id, opt = opt) { p, _ ->
    pickSkill(p, min) { s -> if (p.take(id)) rewardXP(p, s, xp.toDouble()) }
}
private val CATS = (761..779).toSet() + setOf(3503, 3504, 3505, 8214, 8216, 8217)
/** The character id of the cat or kitten following this player, or null. */
fun Player.cat(): Int? = familiarManager.familiar?.id?.takeIf { it in CATS }
/** True when the player can understand cats. */
fun Player.catspeak() = wearing(4677) || wearing(6544)
