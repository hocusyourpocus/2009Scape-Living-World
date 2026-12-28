package local.quests.content

import content.data.Quests
import content.global.skill.farming.FarmingPatch.*
import content.global.skill.farming.Plantable.*
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.RegionManager
import local.quests.*

object GardenOfTranquillity : LwQuest(Quests.GARDEN_OF_TRANQUILITY, 2, 65) {
    override val key = "garden"
    override val start = "Find !!Ellamaria?? in the garden on the east side of Varrock Palace."
    override val log = listOf(
        10 to "Ellamaria wants to surprise Roald. Take the ring of Charos to the Wise Old Man in Draynor.",
        20 to "Wear the awakened ring to win over the growers. Check the list and report to Ellamaria when everything blooms.",
        40 to "Persuade Roald to come outside.",
        100 to "The king has a quiet corner of his own.")
    override fun reward(r: Reward) {
        r.xp(Skills.FARMING, 5000)
        r.item(6470)
        r.item(5283)
        r.item(5312)
        r.item(5291, 5)
        r.text("Fruit from the white tree")
    }

    private const val RING = 6465
    private const val QUEEN = 2581
    private fun working(p: Player) = at(p) == 20
    private fun Player.offer(id: Int, count: Int = 1) {
        if (!owns(id) && room()) give(id, count)
    }

    private suspend fun Talk.charm(vararg lines: String): Boolean {
        if (!p.wearing(RING)) {
            me("I could use a little help from my ring here.")
            return false
        }
        for (line in lines) {
            npc(line.substringBefore('|'))
            val reply = "[Charm] " + line.substringAfter('|').removePrefix("*")
            val pass = if ("|*" in line) ask("Forget it.", "Hurry up.", reply) == 3
                       else ask("I've heard enough.", reply) == 2
            if (!pass) return false
        }
        return true
    }

    private fun quiz(p: Player, n: NPC) = talk(p, n) {
        if (ask("The queen sent me for a lesson.", "Some other time.") != 1) return@talk
        if (!p.holds(4202) && !p.wearing(4202) && !p.owns(RING)) {
            npc("Bring Charos's ring. Try the doctor's pockets at Fenkenstrain's castle.")
            return@talk
        }
        npc("Charos knew when to humour a fool. Let's see if you do. What would you do in each case?")
        val questions = listOf(
            "Two goblins want different colours for their armour." to arrayOf("Let them fight.", "Bring dyes and find common ground.", "Choose for them."),
            "A tipsy dwarf shares his kebab. You're full." to arrayOf("Thank him and keep it.", "Refuse it.", "Sell it back."),
            "How are you finding farm work?" to arrayOf("Passable.", "I dream of turnips. I love it!", "Quite pleasant."),
            "A dwarf needs a cannonball with legs. He's brought a gold helmet." to arrayOf("Fire the dwarf.", "Hide.", "Helmet on. In I go!"),
            "In the Wilderness, PKMaster0036 asks who rules the battlefield." to arrayOf("You stand alone, champion.", "My granny.", "Me. Draw your sword!"),
            "Ellamaria demands a ridiculous errand for no pay." to arrayOf("Go away!", "At once!", "Try a polite request first."),
            "Draynor bank was robbed. The guard asks who looks shifty." to arrayOf("Nobody. That old gent looks honest.", "You do.", "I'll keep an eye out."))
        var score = 0
        for ((i, q) in questions.withIndex()) {
            npc(q.first)
            if (ask(*q.second) == "2123131"[i].digitToInt()) score++
        }
        if (score < 4) {
            npc("You'd start a row in an empty chapel. Think it over and try again.")
            return@talk
        }
        if (!p.owns(RING)) {
            if (p.wearing(4202)) {
                if (!p.room() || !p.equipment.remove(core.game.node.item.Item(4202))) return@talk
                p.give(RING)
            } else if (!p.swap(4202, RING)) return@talk
        }
        to(p, 20)
        npc("Feel that warmth? Wear it when you need a sympathetic ear.")
    }

    private fun growers(on: Hooks) {
        on.npc(2326, 2325, 2323, 2324) { p, n ->
            val id = n.id
            val job = "job$id"
            val seeds = when (id) {
                2326 -> ids(6458, 6459)
                2325 -> ids(6460)
                2323 -> ids(6457)
                else -> ids()
            }
            if (!working(p) || !p.wearing(RING) && !has(p, job)) return@npc false
            if (flag(p, job) == 2 && seeds.all { p.owns(it) || planted(p, it) }) return@npc false
            talk(p, n) {
                if (!has(p, job)) {
                    val request = when (id) {
                        2326 -> "Could I have some orchids?"
                        2325 -> "Any snowdrops to spare?"
                        2323 -> "I'm after delphiniums."
                        else -> "Where could I find a white tree?"
                    }
                    when (ask(request, "Can you tend crops?", "Any advice?", "Do you sell tools?", "I'll let you work.")) {
                        2 -> { npc("Use my payment option to arrange care."); return@talk }
                        3 -> { npc("Compost first, then sow. Check for disease often."); return@talk }
                        4 -> { npc("Try the farming supply shop."); return@talk }
                        5 -> return@talk
                    }
                    val task = when (id) {
                        2326 -> {
                            if (!charm("I'm busy worrying.|Perhaps I can share the load.",
                                "It's my onions.|The pride of the coast, I hear.",
                                "They used to be.|What changed?",
                                "A whole bed failed.|Even good hands have bad seasons.",
                                "Everyone will laugh.|I won't breathe a word.",
                                "I can't face another sowing.|Lend me a row.",
                                "You'd risk the rot?|For your orchids, gladly.")) return@talk
                            "Grow onions here and show me before you lift them."
                        }
                        2325 -> {
                            if (!charm("Don't tread there!|You've had a hard morning.",
                                "Cabbages again.|An art few master.",
                                "Mine split.|Maybe a fresh pair of hands?",
                                "You know vegetables?|I can prove it.",
                                "What's your stake?|My labour for your snowdrops.")) return@talk
                            "Raise cabbages here. Leave them in the soil for me."
                        }
                        2323 -> {
                            if (!charm("Those take skill.|That's why I sought an expert.",
                                "What do you know of flowers?|*Enough to know yours are exceptional.",
                                "I prefer marigolds.|Gold suits this light.",
                                "Can you grow them?|Give me a chance to show you.")) return@talk
                            "Grow marigolds here and bring me the flowers."
                        }
                        else -> {
                            if (charm("They're gone.|You sound almost certain.",
                                "One might survive.|A cutting could save the line.",
                                "You'd raise it?|With the care you'd give it.")) {
                                flag(p, job, 2)
                                npc("On Ice Mountain, near the north end. Snip a shoot, pot it in soil and water it.")
                            }
                            return@talk
                        }
                    }
                    npc(task)
                    if (ask("It's a deal.", "No thanks.", "[Charm] Spare me the work?") == 1) {
                        flag(p, job, 1)
                        npc("I'll keep the seeds aside.")
                    }
                    return@talk
                }
                if (flag(p, job) == 1) {
                    val onion = id == 2326
                    val plots = if (onion) listOf(PORT_PHAS_ALLOTMENT_NW, PORT_PHAS_ALLOTMENT_SE)
                                else listOf(ARDOUGNE_ALLOTMENT_N, ARDOUGNE_ALLOTMENT_S)
                    if (id == 2323) {
                        if (!has(p, "picked") || !p.holds(6010)) {
                            npc("Pick your marigolds from this flower bed first.")
                            return@talk
                        }
                    } else if (plots.map { it.getPatchFor(p) }.none {
                        it.isGrown() && !it.isDead && it.plantable == (if (onion) ONION_SEED else CABBAGE_SEED)
                    }) {
                        npc("Let the crop ripen here first.")
                        return@talk
                    }
                    if (!p.room(seeds.size)) return@talk
                    if (id == 2323 && !p.take(6010)) return@talk
                    flag(p, job, 2)
                }
                for (s in seeds) if (!planted(p, s)) p.offer(s, if (id == 2326) 3 else 4)
                npc("Here you are. Save a spot for them in the sun.")
            }
        }
        on.obj(7847, 7871, opt = "pick") { p, o ->
            if (flag(p, "job2323") == 1 && freeSlots(p) > 0 && o.location.x in 3054..3055 &&
                S_FALADOR_FLOWER_C.getPatchFor(p).plantable == MARIGOLD_SEED) flag(p, "picked", 1)
            false
        }
    }

    override fun hooks(on: Hooks) {
        place(QUEEN, 3230, 3484)
        place(2588, 3052, 3504)
        on.npc(1668, 1669, 1670, opt = "pickpocket") { p, _ ->
            if (at(p) < 20) return@npc false
            when {
                has(p, "well") -> p.msg("Your ring is in Edgeville well.")
                p.owns(RING) -> p.msg("You already have the doctor's ring.")
                else -> p.offer(RING)
            }
            true
        }
        on.npc(3820, 2253) { p, n ->
            when {
                at(p) == 10 -> quiz(p, n)
                at(p) >= 20 && !p.owns(RING) && !has(p, "well") && p.holds(4202) ->
                    p.swap(4202, RING) && p.tell("The old man wakes the ring with a tap.")
                else -> false
            }
        }
        growers(on)
        tree(on)
        roses(on)
        vines(on)
        statues(on)
        palace(on)
        garden(on)
    }

    private fun roses(on: Hooks) {
        on.npc(2588) { p, n ->
            if (!working(p) || has(p, "trust")) return@npc false
            talk(p, n) {
                if (has(p, "well")) {
                    flag(p, "trust", 1)
                    npc("Much better. You may collect four seeds of each colour.")
                } else if (has(p, "warned") || charm("Please keep to the path.|Your roses put stained glass to shame.")) {
                    flag(p, "warned", 1)
                    npc("That honeyed voice! Cast the ring into Edgeville well before you touch my roses.")
                }
            }
        }
        on.useOnObj(ids(RING), ids(26945)) { p, _, _ ->
            if (!working(p) || !has(p, "warned") || has(p, "trust")) return@useOnObj false
            if (p.take(RING)) flag(p, "well", 1)
            p.tell("A glint of gold catches on a root just above the water.")
        }
        on.useOnObj(ids(307, 309), ids(26945)) { p, _, _ ->
            if (!has(p, "well")) return@useOnObj false
            if (p.room()) {
                flag(p, "well", 0)
                p.offer(RING)
                p.msg("You hook the ring and reel it in.")
            }
            true
        }
        on.obj(9260, 30806, 9261, 9262, opt = "take-seed") { p, o ->
            if (!working(p)) return@obj false
            val seed = when (o.id) { 9261 -> 6455; 9262 -> 6453; else -> 6454 }
            if (has(p, "well") && !has(p, "trust")) {
                flag(p, "trust", 1)
                p.msg("Brother Althric nods his approval.")
            }
            if (!has(p, "trust")) p.msg("Ask Brother Althric before picking his roses.")
            else if (!planted(p, seed)) p.offer(seed, 4)
            true
        }
    }

    private fun tree(on: Hooks) {
        on.useOnObj(ids(5329, 7409), ids(9263)) { p, _, _ ->
            if (!has(p, "job2324")) return@useOnObj false
            if (!planted(p, 6464) && (6461..6464).none { p.owns(it) }) p.offer(6461)
            true
        }
        on.useOnItem(6461, 5354) { p, _, _ ->
            if (!working(p)) return@useOnItem false
            if (!p.holds(5325)) p.msg("Use a gardening trowel to bed the shoot.")
            else if (p.take(6461)) p.swap(5354, 6462)
            true
        }
        for (can in 5333..5340) on.useOnItem(6462, can) { p, _, _ ->
            if (!working(p)) return@useOnItem false
            if (p.swap(6462, 6463)) {
                p.swap(can, if (can == 5333) 5331 else can - 1)
                flag(p, "root", 3)
                p.msg("Give the shoot three minutes to root.")
            }
            true
        }
    }

    private fun vines(on: Hooks) {
        on.npc(2580) { p, n ->
            if (!working(p) || planted(p, 6456)) return@npc false
            talk(p, n) {
                when (flag(p, "vine")) {
                    0 -> if (charm("Keep your hands off my vines!|Let me treat them before it's too late.")) {
                        npc("Save the crop and I'll give you seed.")
                        if (ask("Agreed.", "Too risky.") == 1) flag(p, "vine", 1)
                    }
                    1 -> npc("Try a bottle of plant cure on the grapes.")
                    2, 3 -> {
                        flag(p, "vine", 3)
                        npc("Still spotted? Ask Alain at the Taverley tree patch. He knows his mixtures.")
                    }
                    4 -> {
                        p.offer(6456, 4)
                        npc("Look at those new leaves! Take these with my thanks.")
                    }
                }
            }
        }
        on.npc(2339) { p, n ->
            if (flag(p, "vine") != 3 || has(p, "recipe")) return@npc false
            talk(p, n) {
                if (ask("Can I strengthen plant cure?", "Goodbye.") != 1) return@talk
                npc("Nothing I can sell you.")
                if (ask("Any advice, then?", "[Charm] Give me your best stock.") == 1) {
                    flag(p, "recipe", 1)
                    npc("Chip rune essence with a hammer or chisel. Grind the shards in a mortar and stir the dust into plant cure.")
                } else npc("Save your tricks for the weeds.")
            }
        }
        for (tool in ids(2347, 1755)) for (essence in ids(1436, 7936))
            on.useOnItem(essence, tool) { p, _, _ -> begun(p) && p.swap(essence, 6466) }
        on.useOnItem(6466, 233) { p, _, _ -> begun(p) && p.swap(6466, 6467) }
        on.useOnItem(6467, 6036) { p, _, _ ->
            has(p, "recipe") && p.take(6467) && p.swap(6036, 6468)
        }
        on.useOnObj(ids(6036, 6468), ids(9254, 9256)) { p, i, _ ->
            val step = if (i.id == 6036) 1 else 3
            if (!working(p)) return@useOnObj false
            if (flag(p, "vine") == step && p.swap(i.id, 229)) {
                flag(p, "vine", step + 1)
                setVarbit(p, 988, step + 1)
                p.msg(if (step == 1) "The spots spread. Tell Bernald." else "The blight recedes.")
            }
            true
        }
    }

    private fun statues(on: Hooks) {
        on.useOnObj(ids(6478), ids(9250, 9243, 36755, 36751)) { p, _, o ->
            val sara = o.location.x == 2965
            val bit = if (sara) 963 else 964
            if (!working(p) || has(p, "$bit") || p.getAttribute<NPC?>("gardenCart") != null) return@useOnObj false
            if (!sara && o.location.x != 3231) return@useOnObj false
            scene(p) {
                if (sara && !has(p, "guards")) {
                    npc(2586, "Bob, did the statue always have wheels?")
                    npc(2587, "They said they'd improve public transport.")
                    flag(p, "guards", 1)
                }
                if (!p.take(6478)) return@scene
                val cart = if (sara) place(2582, 2965, 3382) else place(2583, 3231, 3218)
                p.setAttribute("gardenCart", cart)
                setVarbit(p, bit, 1)
                fun checkCart() {
                    if (!cart.isActive) return
                    if (!p.isActive || !cart.location.withinDistance(p.location, 30)) {
                        cart.clear()
                        p.removeAttribute("gardenCart")
                        if (p.isActive) setVarbit(p, bit, 0)
                    } else later(10) { checkCart() }
                }
                checkCart()
                say(if (sara) "Roll north through the gate." else "Get the king across the bridge to the east.")
            }
        }
        for (op in listOf("push", "big-push", "pull", "place")) on.npc(2582, 2583, opt = op) { p, n ->
            if (p.getAttribute<NPC?>("gardenCart") !== n) {
                p.msg("Someone else is moving that statue.")
                return@npc true
            }
            val sara = n.id == 2582
            val bit = if (sara) 963 else 964
            val a = n.location
            if (op == "place") {
                val near = if (sara) a.x in 3228..3231 && a.y in 3478..3480
                           else a.x in 3232..3233 && a.y in 3486..3488
                if (!near) return@npc p.tell("Move closer to the " + (if (sara) "southern" else "eastern") + " plinth.")
                if (p.room()) {
                    n.clear()
                    p.removeAttribute("gardenCart")
                    flag(p, "$bit", 2)
                    setVarbit(p, bit, 2)
                    p.give(6478)
                    p.msg("The statue settles into its socket.")
                }
                return@npc true
            }
            val sign = if (op == "pull") -1 else 1
            val dx = (a.x - p.location.x) * sign
            val dy = (a.y - p.location.y) * sign
            if (kotlin.math.abs(dx) + kotlin.math.abs(dy) != 1) return@npc p.tell("Stand squarely beside the trolley.")
            val mask = when { dx > 0 -> 0x1280180; dx < 0 -> 0x1280108; dy > 0 -> 0x1280120; else -> 0x1280102 }
            var dest = a
            for (i in 1..(if (op == "big-push") 4 else 1)) {
                val next = dest.transform(dx, dy, 0)
                if (RegionManager.getClippingFlag(next) and mask != 0) break
                if (a.y > 3450) {
                    if (next.x !in 3202..3234 || next.y !in 3471..3505) break
                } else {
                    if (sara && (next.x !in 2959..2971 || next.y < 3366)) break
                    if (!sara && (next.y !in 3201..3236 || next.x < 3225)) break
                    if (sara && next.y >= 3392 || !sara && next.x in 3242..3251 && next.y in 3225..3226) {
                        teleport(n, at(3214, 3500))
                        p.go(3213, 3500)
                        p.msg("The road levels out. You wheel the statue to the palace.")
                        return@npc true
                    }
                }
                dest = next
            }
            val behind = dest.transform(-dx * sign, -dy * sign, 0)
            if (dest == a || RegionManager.getClippingFlag(behind) and mask != 0) p.msg("The wheels catch.")
            else {
                animate(p, 2572)
                teleport(n, dest)
                teleport(p, behind)
            }
            true
        }
    }

    // Base scenery, first clear form, seed and source, in varbit order.
    private class Bed(val base: Int, val clear: Int, val seed: Int, val hint: String) {
        val pot = clear == 9203
        val tree = seed == 6464
        val ripe = if (tree) 8 else 7
        val ids = if (pot) ids(base, 9203, 9204) else ids(base, clear, clear+1, clear+2, clear+3)
    }
    private val beds = listOf(
        Bed(9175, 9185, 6454, "Red roses from the monastery"),
        Bed(9174, 9181, 6453, "White roses from the monastery"),
        Bed(9176, 9177, 6455, "Pink roses from the monastery"),
        Bed(9165, 9166, 6457, "Delphiniums from Elstan near Falador"),
        Bed(9223, 9224, 6460, "Snowdrops from Kragen near Ardougne"),
        Bed(9197, 9203, 6458, "Pink orchids from Lyra near Port Phasmatys"),
        Bed(9209, 9210, 6464, "White tree with Dantaera's help in Catherby"),
        Bed(9198, 9203, 6459, "Yellow orchids from Lyra near Port Phasmatys"),
        Bed(9232, 9233, 6456, "Vines from Bernald behind Burthorpe pub"))
    private fun state(p: Player, b: Bed) = flag(p, "bed${b.seed}")
    private fun planted(p: Player, id: Int) = flag(p, "bed$id") >= 4
    private fun set(p: Player, b: Bed, value: Int) {
        flag(p, "bed${b.seed}", value)
        setVarbit(p, 979 + beds.indexOf(b), value)
    }
    override fun extra(p: Player): List<String> {
        if (at(p) !in 10..20) return emptyList()
        return beds.mapNotNull { b ->
            when (state(p, b)) {
                in 0..3 -> b.hint
                in 4 until b.ripe -> "Growing - " + b.hint.substringBefore(" from")
                else -> null
            }
        } + listOfNotNull(if (!has(p, "963")) "Saradomin from Falador" else null,
            if (!has(p, "964")) "A king from Lumbridge" else null)
    }

    private fun minute(p: Player) {
        if (flag(p, "root") > 0 && p.holds(6463)) {
            val left = flag(p, "root") - 1
            flag(p, "root", left)
            if (left == 0) p.swap(6463, 6464)
        }
        for (b in beds) {
            val v = state(p, b)
            if (v in 4 until b.ripe || done(p) && b.tree && v < 12) {
                val timer = "growth${b.seed}"
                val t = flag(p, timer) + 1
                flag(p, timer, t % 5)
                if (t == 5) set(p, b, v + 1)
            }
        }
    }
    private fun clock(p: Player) {
        if (p.getAttribute<Boolean>("gardenClock") == true) return
        // Grow through logout too, capped at the longest remaining growth cycle.
        val now = (System.currentTimeMillis() / 60000).toInt()
        val last = flag(p, "minute")
        if (last > 0) repeat((now - last).coerceIn(0, 20)) { minute(p) }
        flag(p, "minute", now)
        p.setAttribute("gardenClock", true)
        fun tick() {
            later(100) {
                if (p.isActive) {
                    minute(p)
                    flag(p, "minute", (System.currentTimeMillis() / 60000).toInt())
                    tick()
                }
            }
        }
        tick()
    }
    override fun onStage(p: Player, stage: Int) {
        if (stage == 20) clock(p)
        if (stage == 100) set(p, beds[6], 12)
    }
    override fun onLogin(p: Player) {
        if (at(p) < 20) return
        later(3) {
            if (p.isActive) {
                for (bit in 963..964) setVarbit(p, bit, flag(p, "$bit"))
                setVarbit(p, 988, flag(p, "vine"))
                for (b in beds) set(p, b, state(p, b))
                clock(p)
            }
        }
    }

    private fun garden(on: Hooks) {
        for (b in beds) {
            fun matches(x: Int) = x in 3225..3233 && (!b.pot || x == if (b.seed == 6458) 3229 else 3231)
            on.obj(*b.ids, opt = "inspect") { p, o ->
                matches(o.location.x) && p.tell(b.hint + if (b.pot) ". Fill with compost before planting." else ". Clear with a rake first.")
            }
            val tools = if (b.pot) ids(6032, 6034) else ids(5341)
            on.useOnObj(tools, b.ids) { p, i, o ->
                if (!working(p) || !matches(o.location.x)) return@useOnObj false
                if (state(p, b) == 0) {
                    if (b.pot) {
                        if (p.swap(i.id, 1925)) {
                            set(p, b, 1)
                            rewardXP(p, Skills.FARMING, if (i.id == 6034) 26.0 else 18.5)
                        }
                    } else {
                        animate(p, 2273)
                        set(p, b, 3)
                        p.give(6055, 3)
                        rewardXP(p, Skills.FARMING, 12.0)
                    }
                }
                true
            }
            on.useOnObj(ids(b.seed), b.ids) { p, _, o ->
                if (!working(p) || !matches(o.location.x)) return@useOnObj false
                when {
                    state(p, b) == 0 -> p.msg(if (b.pot) "Add compost first." else "Rake the bed first.")
                    planted(p, b.seed) -> p.msg("Already planted.")
                    !p.holds(if (b.tree) 952 else 5343) -> p.msg(if (b.tree) "Bring a spade." else "Bring a seed dibber.")
                    p.take(b.seed, if (b.tree) 1 else if (b.pot) 3 else 4) -> {
                        set(p, b, 4)
                        if (b.tree) p.give(5350)
                        p.msg("Planted. The palace staff will keep it watered.")
                    }
                }
                true
            }
        }
        on.obj(9209, 9219, 9220, 9221, 9222, opt = "pick-fruit") { p, _ ->
            val tree = beds[6]
            if (!done(p) || state(p, tree) <= 8) return@obj false
            if (p.room()) {
                set(p, tree, state(p, tree) - 1)
                p.give(6469)
                p.skills.addExperience(Skills.FARMING, 12.0)
            }
            true
        }
        on.item(6469, opt = "eat") { p, _ ->
            if (p.take(6469)) p.settings.updateRunEnergy(-17.0)
            true
        }
    }

    private fun palace(on: Hooks) {
        on.item(6479, opt = "read") { p, _ ->
            scene(p) { for (line in extra(p).chunked(3)) say(line.joinToString(". ")) }
        }
        on.npc(QUEEN) { p, n -> talk(p, n) {
            when {
                done(p) -> {
                    npc("The council now meets under the tree. Meetings are shorter when it rains.")
                    if (ask("What is the potion for?", "May I farm here?") == 1)
                        npc("A dose upgrades a whole bin of compost.")
                    else npc("Leave the beds to us. The white fruit is yours.")
                }
                at(p) == 0 -> {
                    npc("Roald spends his days signing papers. Yesterday he signed his lunch. Will you help me make him a garden?")
                    if (!checkStart(p) || ask("I'll lend a hand.", "I'm allergic to royalty.") != 1 || !p.room()) return@talk
                    p.give(6479)
                    to(p, 10)
                    npc("Here is my list. Take Charos's ring to the Wise Old Man in Draynor. You'll need a persuasive tongue.")
                }
                extra(p).isEmpty() -> {
                    to(p, 40)
                    npc("Just one thing missing. Bring Roald here. Keep the surprise to yourself!")
                }
                else -> {
                    val opts = arrayOf("How do I move the statues?", "What remains?", "Do the beds need water?")
                    val pick = if (p.owns(6479)) ask(*opts) else ask("Another list, please.", *opts) - 1
                    when (pick) {
                        0 -> p.offer(6479)
                        3 -> npc("Our staff will water them. Bring compost for both orchid pots.")
                        1 -> {
                            if (p.getAttribute<NPC?>("gardenCart") == null) p.offer(6478)
                            npc("Use my trolley. Roll the king east across Lumbridge bridge and Saradomin north out of Falador. Put the king on the east plinth and the god on the south.")
                        }
                        2 -> npc(extra(p).joinToString(". "))
                    }
                }
            }
        } }
        on.npc(648) { p, n ->
            if (at(p) != 40 || !p.wearing(RING)) return@npc false
            talk(p, n) {
                if (ask("Come for a short walk?", "I'll leave you to it.") != 1 ||
                    !charm("Is that how you address a king?|My apologies, Your Majesty.",
                        "I have warrants to seal.|The queen requests a moment of your time.")) return@talk
                if (!p.room(4)) return@talk
                p.go(3230, 3485)
                wait(3)
                npc(QUEEN, "Happy anniversary! A little peace and quiet, just for you.")
                npc("You remembered the white tree. My father used to split the first fruit with me.")
                npc(QUEEN, "Then save half for me. And put that seal away.")
                complete(p)
            }
        }
    }
}
