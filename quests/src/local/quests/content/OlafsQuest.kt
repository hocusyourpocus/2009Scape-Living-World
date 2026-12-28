package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object OlafsQuest : LwQuest(Quests.OLAFS_QUEST, 1, 136) {
    override val key = "olaf"
    override val start = "I should look for !!Olaf Hradson?? by the wreck north-east of Rellekka."
    override val log = listOf(
        10 to "Bring Olaf dry wood from the !!windswept tree?? up the eastern hill.",
        20 to "Deliver Olaf's carvings to his family in !!Rellekka??.",
        30 to "Tell Olaf how his gifts went down.",
        40 to "Use the damp planks and a tinderbox on Olaf's embers.",
        50 to "Ask Olaf for Sven's map.",
        60 to "Dig beside the windswept tree. Follow the tunnel east and north to the picture wall.",
        70 to "Find a key on a skeleton and repair the walkway with two barrels and six ropes.",
        80 to "Search the wreck beyond the gate.",
        90 to "Ulfric has fallen. Open the chest again.",
        100 to "I found Sven's hoard and a clue to more wrecks."
    )
    private const val OLAF = 2621
    private const val PLANKS = 11031
    private const val WIFE = 11032
    private const val SON = 11033
    private const val MAP = 11034
    private const val LOGS = 11035
    private const val BARREL = 11045
    private val keys = (11039..11043).toList().toIntArray()
    private val shapes = arrayOf("Cross", "Square", "Triangle", "Hexagon", "Star")

    override fun extra(p: Player) = if (at(p) != 20) emptyList() else listOfNotNull(
        if (!has(p, "ingrid")) "Ingrid is near the well." else null,
        if (!has(p, "volf")) "Volf is by the helmet shop." else null
    )

    override fun reward(r: Reward) {
        r.xp(Skills.DEFENCE, 12000)
        r.item(995, 20000)
        r.item(1603, 4, "Four cut rubies")
        r.item(11036)
        r.text("Access to the brine rat cavern")
    }

    private fun sync(p: Player) {
        setVarbit(p, 3537, if (at(p) in 30..49) 1 else 0)
        for (i in 0..1) setVarbit(p, 3547 + i, flag(p, "gap$i"))
    }

    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) { later(3) { if (p.isActive) sync(p) } }

    private fun olaf(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            0 -> {
                npc("See that mast? I was still waving goodbye when it went over. My grandfather Sven could steer by the stars. I managed to hit the only rock in broad daylight.")
                npc("Ingrid and little Volf expect presents from distant shores. Could you deliver a pair of carvings? I'll pay you with Sven's last treasure map.")
                if (ask("I'll take them.", "I'd best be going.") != 1 || !checkStart(p)) return@talk
                to(p, 10)
                npc("One snag. My timber squelches. Cut me a log from the windswept tree up the hill to the east.")
            }
            10 -> {
                if (!p.holds(LOGS)) return@talk npc("Try the bent tree on the eastern hill. The wind dries it beautifully.")
                if (!p.room() || !p.take(LOGS)) return@talk
                p.give(WIFE)
                p.give(SON)
                to(p, 20)
                npc("The swan is for Ingrid by the well. The ship's for Volf by the helmet shop. Tell them both I made land on the Island of Obscurity.")
                me("Which one's the swan?")
                npc("The one without a sail. I think.")
            }
            20 -> {
                for ((name, id) in listOf("ingrid" to WIFE, "volf" to SON))
                    if (!has(p, name) && !p.owns(id) && p.room()) p.give(id)
                npc("Ingrid draws water at the well. Volf spends his days trying on helmets he hopes to grow into.")
            }
            30, 40 -> {
                if (!p.owns(PLANKS) && p.room()) p.give(PLANKS)
                to(p, 40)
                npc("They liked them? Ha! I'd dance if I could feel my toes. Take these damp planks and get the embers going with a tinderbox.")
            }
            50 -> {
                npc("That's my toes back. Now my stomach's making itself heard. Could you spare a bite?")
                val share = ask("Have something from my pack.", "Our bargain was for the map.") == 1
                val food = p.inventory.toArray().filterNotNull().firstOrNull { i ->
                    i.interaction.options.any { it?.name.equals("eat", true) }
                }
                if (share && food != null) {
                    if (!p.swap(food.id, MAP)) return@talk
                } else {
                    if (!p.room()) return@talk
                    p.give(MAP)
                }
                to(p, 60)
                npc("Here's Sven's chart. He drew it on the back of a bill for repairs. Runs in the family.")
            }
            else -> {
                if (!done(p) && !p.owns(MAP) && p.room()) p.give(MAP)
                npc("I've taken up carving full time. The sea can have the boat.")
            }
        }
    }

    override fun hooks(on: Hooks) {
        spawnItem(952, 2723, 3729)
        on.npc(OLAF) { p, n -> olaf(p, n) }
        on.useOnNpc(ids(LOGS), ids(OLAF)) { p, _, n -> olaf(p, n) }
        on.obj(18137, opt = "chop down") { p, _ ->
            if (at(p) != 10 || p.owns(LOGS)) return@obj false
            if (p.now(Skills.WOODCUTTING) < 50) return@obj p.tell("You need 50 Woodcutting to cut this timber.")
            val axe = hatchet(p) ?: return@obj p.tell("Bring a usable axe.")
            if (p.room()) {
                animate(p, axe.animation)
                p.give(LOGS)
                p.msg("A twist of dry timber comes away in your hands.")
            }
            true
        }
        fun gift(id: Int, name: String, carving: Int, food: Int, line: String) {
            fun deliver(p: Player, n: NPC): Boolean {
                if (at(p) != 20 || has(p, name) || !p.holds(carving)) return false
                return talk(p, n) {
                    me("Olaf sent this all the way from the Island of Obscurity.")
                    if (!p.swap(carving, food)) return@talk
                    flag(p, name, 1)
                    if (has(p, "ingrid") && has(p, "volf")) to(p, 30)
                    npc(line)
                }
            }
            on.npc(id) { p, n -> deliver(p, n) }
            on.useOnNpc(ids(carving), ids(id)) { p, _, n -> deliver(p, n) }
        }
        gift(3696, "ingrid", WIFE, 2309, "I'd know that crooked beak anywhere. He used to carve them on our table. Take a loaf for the road.")
        gift(3695, "volf", SON, 385, "Dad remembered the little holes for the oars! Here, I caught this shark myself.")
        val fires = ids(14172, 14171)
        fun light(p: Player): Boolean {
            if (at(p) != 40) return false
            if (p.now(Skills.FIREMAKING) < 40) return p.tell("You need 40 Firemaking to light this wood.")
            if (!p.holdsAll(590, PLANKS)) return p.tell("I need damp planks and a tinderbox.")
            if (p.take(PLANKS)) {
                to(p, 50)
                p.msg("The planks hiss, then catch.")
            }
            return true
        }
        on.obj(*fires, opt = "use-driftwood") { p, _ -> light(p) }
        on.useOnObj(ids(PLANKS, 590), fires) { p, _, _ -> light(p) }
        on.item(MAP, opt = "read") { p, _ -> p.shows(MAP, "The ink marks the roots of a tree bent by the wind, just east of Olaf's wreck.") }
        on.item(11036, opt = "read") { p, _ -> p.tell("Sven listed several more wrecks. Salt has eaten away the bearings.") }
        on.item(952, opt = "dig") { p, _ ->
            if (p.location.z != 0 || p.location.x !in 2747..2749 || p.location.y !in 3733..3736) false
            else if (at(p) < 60 && !Legacy.is_(p)) p.tell("The roots are packed tight with stones.")
            else { animate(p, 830); p.go(2697, 10119); true }
        }
        cavern(on)
    }

    private fun cavern(on: Hooks) {
        for ((id, x) in listOf(3697 to 2711, 3700 to 2727)) {
            object : NPC(id, at(x, 10144)) {
                override fun handleDrops(p: Player?, killer: Entity?) {
                    super.handleDrops(p, killer)
                    if (p != null && at(p) in 60..99 && keys.none { p.holds(it) })
                        drop(p, keys.random(), location.x, location.y)
                }
            }.apply { isNeverWalks = true; init(); isAggressive = false }
        }
        on.obj(23156, opt = "search") { p, _ ->
            when {
                at(p) < 60 -> false
                at(p) == 60 -> picture(p)
                else -> { p.go(if (p.location.x >= 2707) 2706 else 2707, 10147); true }
            }
        }
        for (x in 2705..2708) for (y in 10158..10159)
            spawnItem(if (x == 2705) BARREL else 954, x, y)

        on.useOnObj(ids(BARREL), ids(23213, 23214, 23257, 23258)) { p, _, o ->
            val i = if (o.location.x == 2722) 0 else 1
            when {
                at(p) < 70 -> return@useOnObj false
                has(p, "gap$i") -> p.msg("That barrel is secure.")
                i == 1 && !has(p, "gap0") -> p.msg("Fix the western gap first.")
                !p.holds(954, 3) -> p.msg("Each barrel needs three lengths of rope.")
                p.holds(BARREL) && p.take(954, 3) -> {
                    p.take(BARREL)
                    flag(p, "gap$i", 1)
                    sync(p)
                    p.msg("You lash a barrel beneath the broken boards.")
                }
            }
            true
        }
        on.obj(23216, opt = "open") { p, _ -> gate(p, keys.firstOrNull { p.holds(it) }) }
        on.useOnObj(keys, ids(23216)) { p, k, _ -> gate(p, k.id) }
        on.obj(14197, opt = "open") { p, _ ->
            when (at(p)) {
                80 -> if (!p.fighting()) {
                    p.msg("A fist punches through the earth by the gravestone!")
                    Foe(3706, at(2743, 10161), p, hp = 60, levels = 80) {
                        if (p.isActive && p.skills.lifepoints > 0) to(p, 90)
                    }.begin()
                }
                90 -> if (p.room(if (p.holds(995)) 5 else 6)) complete(p)
                100 -> p.tell("Only a few grains of sand remain.")
                else -> return@obj false
            }
            true
        }
    }

    private fun picture(p: Player) = scene(p) {
        // Clockwise from north, measured in quarter turns from upright.
        val turns = intArrayOf(2, 1, 2, 3)
        val pairs = listOf(0 to 3, 1 to 3, 2 to 0, 3 to 2)
        say("Four discs carry fragments of a skull and crossed bones. Each lever turns two discs a quarter turn to the left. Bring all four arrows upright.")
        while (true) {
            val arrows = turns.joinToString(" ") { listOf("Up", "Right", "Down", "Left")[it] }
            val pick = ask("North", "East", "South", "West", "Confirm",
                title = "N E S W   $arrows", speak = false)
            if (pick == 5) break
            val (a, b) = pairs[pick - 1]
            for (i in listOf(a, b)) turns[i] = (turns[i] + 3) % 4
        }
        if (turns.all { it == 0 }) {
            to(p, 70)
            say("The skull grins. A latch clicks behind its teeth. Search again to push through.")
        } else say("The discs spin back to their starting positions.")
    }

    private fun gate(p: Player, keyId: Int?): Boolean {
        if (at(p) < 70) return false
        if (p.location.x > 2725) { p.go(2725, 10168); return true }
        if (!has(p, "gap1")) return p.tell("The broken walkway needs two barrel floats.")
        if (at(p) >= 80) { p.go(2726, 10168); return true }
        if (keyId == null) return p.tell("A skeleton may still carry the key.")
        fun fall(): Boolean {
            val chance = 32.47 + p.now(Skills.AGILITY) * 0.86 + flag(p, "falls") * 2.4
            if ((1..6).all { Math.random() * 100 < chance }) return false
            flag(p, "falls", flag(p, "falls") + 1)
            p.msg("Your foot slips. The current sweeps you out to sea.")
            p.go(2729, 3733)
            return true
        }
        if (fall()) return true
        return scene(p) {
            val index = keys.indexOf(keyId)
            item(keyId, "Which lock matches the bow of this key?")
            if (ask(*shapes, speak = false) != index + 1) return@scene say("The key won't turn.")
            if (p.take(keyId) && !fall()) {
                to(p, 80)
                p.go(2726, 10168)
            }
        }
    }
}
