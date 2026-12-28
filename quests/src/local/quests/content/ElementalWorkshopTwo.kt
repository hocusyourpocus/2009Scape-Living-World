package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.InterfaceListeners
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.node.entity.npc.NPC
import core.game.node.scenery.Scenery
import core.game.world.map.BuildRegionChunk
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills.*
import local.quests.*

object ElementalWorkshopTwo : LwQuest(Quests.ELEMENTAL_WORKSHOP_II, 1, 52) {
    override val key = "ew2"
    override val start = "The Exam Centre south of the Dig Site has a shelf of old metalworking records."
    override val log = listOf(
        1 to "I found a battered volume at the Exam Centre. I should read it.",
        2 to "A scroll slipped out of the binding. Where does it lead?",
        3 to "I should trace the route from the stairs under Seers' Village.",
        4 to "The key from the water machinery might fit the hatch in the central room.",
        5 to "Below the hatch I found a production line. I should check the crates and catwalk for parts and plans.",
        6 to "I need to dip the metal in lava with the crane.",
        7 to "I should press the heated metal, quench it in the tank and dry it in the wind tunnel.",
        8 to "I can collect the primed bar at the crane and take it downstairs through the Mind Door.",
        9 to "The extractor needs a source of magic. I hope that hat fits.",
        10 to "I should take the mind bar, hammer and beaten book to a workbench upstairs.",
        100 to "I forged a helmet from metal charged with my own magic."
    )
    override fun reward(r: Reward) {
        r.icon(9733)
        r.xp(SMITHING, 7500)
        r.xp(CRAFTING, 7500)
        r.text("Making mind shields and helmets")
    }

    override fun onLogin(p: Player) {
        if (has(p, "inside")) {
            if (p.location.regionId == flag(p, "inside")) {
                p.location = at(2720, 9892)
                p.removeAttribute("original-loc")
            }
            flag(p, "inside", 0)
        }
    }

    private fun Player.v(id: Int) = getVarbit(this, id)
    private fun Player.put(id: Int, value: Int) = setVarbit(this, id, value, true)
    override fun onStage(p: Player, stage: Int) = p.put(2639, if (stage == 100) 11 else stage)
    private fun Player.find(id: Int) {
        if (holds(id)) msg("I already have one.") else if (room()) {
            give(id)
            msg("You uncover a " + getItemName(id).lowercase() + ".")
        }
    }

    override fun hooks(on: Hooks) {
        on.obj(17382, opt = "search") { p, _ ->
            if (at(p) == 0 && !checkStart(p)) return@obj true
            p.find(9717)
            if (at(p) == 0 && p.holds(9717)) {
                p.put(2645, 3)
                to(p, 1)
            }
            true
        }
        on.item(9717, opt = "read") { p, _ ->
            if (at(p) == 0) return@item false
            if (at(p) < 4) p.find(9721)
            to(p, 2)
            p.tell("A smith's diary, in a very shaky hand. 'I taught the metal to remember a spell. It cost me the spell. Tomorrow I'll hammer the bar into a bowl to wear over my ears.' A helmet pattern fills the last page.")
        }
        on.item(9721, opt = "read") { p, _ ->
            if (at(p) < 2) return@item false
            p.put(2640, 1)
            to(p, 3)
            p.tell("From the foot of the workshop stairs, count two north, two east, two north, two east, ten north and four west. Feel behind the third pipe.")
        }
        on.obj(18593, 18594, opt = "search") { p, _ ->
            if (at(p) < 3) return@obj false
            if (p.v(2641) == 0) p.find(9722) else p.msg("Only a rusty outline remains.")
            if (p.holds(9722)) to(p, 4)
            true
        }
        on.useOnObj(ids(9722), ids(3413, 18595)) { p, _, _ -> unlock(p) }
        on.obj(3413, 18595, opt = "open") { p, _ -> unlock(p) }
        on.obj(3413, 18596, opt = "climb-down") { p, _ ->
            if (p.v(2641) == 0) return@obj true
            val room = Room(p, 7760, at(2720, 9892))
            pins(room)
            addScenery(Scenery(18645, room.loc(1946, 5155, 2)))
            flag(p, "inside", room.base.regionId)
            room.enter(1955, 5155, 2)
            to(p, 5)
            refresh(p)
            watch(p, room)
            true
        }
        on.obj(18598, opt = "climb-up") { p, _ ->
            clearLogoutListener(p, "ew2-cart")
            cart(p)?.clear()
            p.removeAttribute("ew2-cart")
            flag(p, "inside", 0)
            p.cell()?.leave()
            true
        }
        on.obj(18597, opt = "climb-down") { p, _ -> teleport(p, p.cell()!!.loc(1948, 5158)); true }
        on.obj(18599, opt = "climb-up") { p, _ -> teleport(p, p.cell()!!.loc(1948, 5157, 2)); true }
        on.obj(18610, 18611, opt = "climb-up|climb-down") { p, o ->
            val up = o.id == 18610
            val north = o.location.x > p.cell()!!.base.x + 33
            val x = if (north) 1958 else 1949
            teleport(p, p.cell()!!.loc(x + if (up == north) 1 else -1, if (north) 5159 else 5149, if (up) 3 else 2))
            true
        }
        on.obj(18698, 18700, opt = "open") { p, o ->
            teleport(p, o.location.transform(if (p.location.x < o.location.x) 0 else -1, 0, 0))
            true
        }
        on.obj(18702, 18703, opt = "open") { p, _ -> p.msg("The bolt is on the far side."); true }
        on.obj(18711, opt = "take-from") { p, _ -> scene(p) {
            p.find(9717 + ask("Crane schematic", "Lever schematic", title = "Which plan?", speak = false))
        } }
        on.item(9718, opt = "read") { p, _ ->
            p.tell("The claw is a single piece of elemental metal. Fold it over a workbench edge and hammer the two tips inwards. Fit it with the arm lowered over the track.")
        }
        on.item(9719, opt = "read") { p, _ ->
            p.tell("The west lever lifts and lowers the hook. The east swings it. The cart runs clockwise from the crane to the press, tank and fan. Retract the rack before moving off.")
        }
        on.obj(18616, 18617, 18618, 18619, opt = "search") { p, o ->
            p.find(if (o.id == 18619) 9723 else 9724 + o.id - 18616)
            true
        }
        on.useOnObj(ids(2893, 9728), ids(3402)) { p, i, _ ->
            if (at(p) < 5) false else forge(p, i.id)
        }
        repairs(on)
        machines(on)
        extractor(on)
    }

    private fun unlock(p: Player): Boolean {
        if (at(p) >= 4 && p.v(2641) == 0 && p.take(9722)) {
            p.put(2641, 1)
            p.msg("The key snaps as the hatch swings up.")
        } else p.msg("The hatch is locked.")
        return true
    }

    private fun forge(p: Player, bar: Int) = scene(p) {
        val product = when {
            bar == 9728 && !done(p) -> 9733
            bar == 9728 -> if (ask("Mind shield", "Mind helmet", speak = false) == 1) 9731 else 9733
            done(p) -> listOf(2890, 9720, 9729)[ask("Shield", "Crane claw", "Helmet", speak = false) - 1]
            else -> if (ask("Shield", "Crane claw", speak = false) == 1) 2890 else 9720
        }
        val level = if (bar == 9728) 30 else 20
        when {
            !p.holds(2347) -> say("I'll need a hammer.")
            p.now(SMITHING) < level -> say("This needs level $level Smithing.")
            product == 9720 && !p.holds(9718) -> say("I need the crane drawing for the measurements.")
            product in ids(9733, 9729) && !p.holds(9717) -> say("I left the helmet pattern in the beaten book.")
            product in ids(2890, 9731) && !p.holds(2886) && !p.holds(9715) -> say("I need the workshop's shield pattern.")
            p.swap(bar, product) -> {
                animate(p, 896)
                rewardXP(p, SMITHING, level.toDouble())
                p.msg("You finish the " + getItemName(product).lowercase() + ".")
                if (product == 9733) complete(p)
            }
        }
    }

    // Each pair encodes the sockets at the ends of one pipe sprite on interface 262.
    private val pairs = listOf(14, 25, 36, 45, 46, 56, 15, 16, 12, 13, 24, 26, 23, 34, 35)
    private fun pipes(p: Player) = (2646..2648).map { p.v(it) }
    private fun panel(p: Player, socket: Int = 0) {
        var selected = if (socket == 0) 0 else p.v(4834)
        if (socket != 0) {
            val used = pipes(p).indexOfFirst {
                it > 0 && socket in ids(pairs[it - 1] / 10, pairs[it - 1] % 10)
            }
            when {
                used >= 0 -> { p.put(2646 + used, 0); selected = 0 }
                selected == 0 -> selected = socket
                selected == socket -> selected = 0
                else -> {
                    val pair = minOf(selected, socket) * 10 + maxOf(selected, socket)
                    p.put(2646 + pipes(p).indexOf(0), pairs.indexOf(pair) + 1)
                    selected = 0
                }
            }
        }
        val drawn = pipes(p)
        setVarbit(p, 4834, selected)
        setVarbit(p, 4835, drawn.count { it == 0 })
        for (i in 1..15) setComponentVisibility(p, 262, i + 4, i !in drawn)
    }

    // On this server item-on-scenery looks up a "use" override by target id.
    private fun stand(targets: IntArray, x: Int, y: Int, z: Int, type: IntType = IntType.SCENERY) {
        InteractionListeners.addDestOverrides(type.ordinal, targets, arrayOf("use")) { e, _ ->
            (e as Player).cell()!!.loc(x, y, z)
        }
    }

    // Two pins occupy one square. A normal chunk retains only the floor object.
    private fun pins(room: Room) {
        val chunk = room.area.planes[2].getRegionChunk(4, 4) as BuildRegionChunk
        chunk.store(Scenery(3429, room.loc(1959, 5157, 2), 4, 2))
    }

    private fun repairs(on: Hooks) {
        InterfaceListeners.add(262) { p, _, _, button, _, _ ->
            if (button in 20..25 && p.cell() != null)
                panel(p, listOf(3, 4, 5, 6, 1, 2)[button - 20])
            true
        }
        on.obj(18641, opt = "open") { p, _ -> openInterface(p, 262); panel(p); true }
        stand(ids(3414, 18650), 1953, 5167, 3)
        on.useOnObj(ids(9723), ids(3414, 18650)) { p, _, _ ->
            if (p.v(2650) == 0 && p.take(9723)) {
                p.put(2650, 1)
                p.msg("You tighten the last joint in the supply pipe.")
            }
            true
        }
        // V12.9 item packets identify a tile, so the two western pins
        // share a target. Prefer the matching free socket in either order.
        for ((index, pin) in listOf(18722, 3429, 18721).withIndex()) {
            val bit = 2655 + index
            val child = listOf(18665, 18664, 18666)[index]
            val cog = listOf(18673, 18667, 18670)[index]
            stand(ids(pin, child), 1958, if (index == 2) 5156 else 5157, 2)
            on.reach(pin, child, cog, cog + 1, cog + 2) { p, _ ->
                p.cell()!!.loc(1958, if (index == 2) 5156 else 5157, 2)
            }
            on.useOnObj(ids(9724, 9725, 9726), ids(pin, child)) { p, i, _ ->
                val slot = when {
                    bit == 2657 -> bit
                    p.v(2655) != 0 -> 2656
                    i.id == 9725 && p.v(2656) == 0 -> 2656
                    else -> 2655
                }
                if (p.v(slot) == 0 && p.v(2659) == 0 && p.take(i.id)) p.put(slot, 9727 - i.id)
                true
            }
            on.obj(pin, cog, cog + 1, cog + 2, opt = "take") { p, _ ->
                if (p.v(bit) > 0 && p.v(2659) == 0 && p.room()) {
                    p.give(9727 - p.v(bit))
                    p.put(bit, 0)
                }
                true
            }
        }
        stand(ids(18636), 1954, 5148, 2)
        on.useOnObj(ids(9720), ids(18636)) { p, _, _ ->
            if (p.v(2644) == 0 && p.v(2645) == 2 && p.take(9720)) {
                p.put(2644, 1)
                refresh(p)
                p.msg("The new claw clicks into its socket.")
            }
            true
        }
    }

    // A spell or death may take the player out without using the stairs.
    private fun watch(p: Player, room: Room) {
        later(10) {
            if (p.isActive && p.cell() === room) {
                if (p.location.regionId == room.base.regionId) watch(p, room)
                else {
                    cart(p)?.clear()
                    p.removeAttribute("ew2-cart")
                    clearLogoutListener(p, "ew2-cart")
                    flag(p, "inside", 0)
                    p.removeAttribute("original-loc")
                    p.removeAttribute("lwq:room")
                    clearLogoutListener(p, "lwq:room")
                }
            }
        }
    }

    private fun cart(p: Player) = p.getAttribute<NPC?>("ew2-cart")
    private fun refresh(p: Player) {
        val room = p.cell() ?: return
        fun model(x: Int, y: Int, id: Int) {
            val old = getScenery(room.loc(x, y, 2)) ?: return
            if (old.id != id) replaceScenery(old, id, -1)
        }
        model(1952, 5143, listOf(18638, 18626, 18630, 18634)[p.v(2644)] - p.v(2645))
        model(1953, 5162, 18651 + p.v(2653))
        val tank = room.loc(1951, 5164, 2)
        val water = getScenery(tank)
        if (has(p, "full")) {
            if (water?.id != 18661) addScenery(Scenery(18661, tank))
        } else if (water?.id == 18661) removeScenery(water)
        val pos = p.v(2642)
        val loc = room.loc(listOf(1954, 1946, 1953, 1961)[pos], listOf(5147, 5155, 5162, 5155)[pos], 2)
        val old = cart(p)
        if (p.v(2653) in ids(3, 4, 6, 7)) {
            old?.clear()
            p.removeAttribute("ew2-cart")
            return
        }
        if (old != null && old.isActive && old.location == loc) return
        old?.clear()
        val npc = place(4912, loc.x, loc.y, 2)
        p.setAttribute("ew2-cart", npc)
        registerLogoutListener(p, "ew2-cart") { cart(it)?.clear() }
    }

    private fun machines(on: Hooks) {
        val carts = (4912..4918).toList().toIntArray()
        stand(carts, 1954, 5148, 2, IntType.NPC)
        on.reach(*carts, type = IntType.NPC) { p, _ -> p.cell()!!.loc(1954, 5148, 2) }
        on.useOnNpc(ids(2893), carts) { p, _, n ->
            if (p.v(2645) == 2) {
                p.msg("Raise the crane before loading the cart.")
                return@useOnNpc true
            }
            if (n == cart(p) && p.v(2642) == 0 && p.v(2643) == 0 && p.v(2644) < 2 && p.take(2893)) {
                playAudio(p, 3177)
                p.put(2643, 1)
                to(p, 6)
                p.msg("You wedge the metal between the stops.")
            }
            true
        }
        on.npc(*carts, opt = "take-from") { p, n ->
            if (n == cart(p) && p.v(2642) == 0 && p.room()) {
                val load = p.v(2643)
                if (load == 1 || load == 5) {
                    p.give(if (load == 1) 2893 else 9727)
                    p.put(2643, 0)
                } else p.msg("The metal needs more work.")
            }
            true
        }
        on.obj(18620, 18621, 18622, 18640, 18648, 18663, opt = "pull") { p, o ->
            animate(p, 4909)
            operate(p, o.id)
            true
        }
        on.obj(18646, 18647, 18649, opt = "turn") { p, o -> animate(p, 4861); operate(p, o.id); true }
    }

    private fun operate(p: Player, id: Int) = with(p) {
        val station = v(2642)
        val load = v(2643)
        val claw = v(2644)
        val arm = v(2645)
        val rack = v(2653)
        when (id) {
            18620 -> when {
                station == 2 && rack != 0 || station == 3 && v(2659) != 0 || station == 0 && arm == 2 -> msg("Clear the track and stop the fan first.")
                else -> {
                    put(2642, (station + 1) % 4)
                    msg("The cart rolls to the " + listOf("press", "tank", "fan", "crane")[station] + ".")
                }
            }
            18621 -> if (arm % 2 == 0) msg("Lift the arm before swinging it.") else put(2645, arm xor 2)
            18622 -> {
                put(2645, arm xor 1)
                when {
                    arm == 3 && station == 0 && claw == 1 && load in 1..2 -> {
                        put(2644, load + 1); put(2643, 0)
                    }
                    arm == 3 && station == 0 && claw >= 2 && load == 0 -> {
                        put(2643, claw - 1); put(2644, 1)
                    }
                    arm == 1 && claw == 2 -> {
                        put(2644, 3); to(p, 7); msg("The metal glows like a coal.")
                    }
                }
            }
            18640 -> when {
                pipes(p).toSet() != setOf(4, 8, 13) -> msg("Steam escapes at the junction box.")
                station == 1 && load == 2 -> { put(2643, 3); msg("The press flattens the glowing bar.") }
                else -> msg("The press needs hot metal beneath it.")
            }
            18648 -> when {
                has(p, "full") -> msg("Drain the tank first.")
                rack % 3 == 2 -> msg("Wind the rack in first.")
                else -> {
                    put(2654, 1 - rack % 3)
                    put(2653, if (rack % 3 == 0) rack + 1 else rack - 1)
                }
            }
            18649 -> when {
                station != 2 || v(2654) == 0 -> msg("Line the cart up with the open tank.")
                else -> put(2653, when (rack) {
                    1, 4, 7 -> rack + 1
                    2 -> if (load == 3) 4 else 1
                    else -> 1
                })
            }
            18646, 18647 -> when {
                v(2654) == 1 -> msg("Seal the tank first.")
                v(2650) == 0 -> msg("Water sprays from the catwalk.")
                else -> {
                    val valve = if (id == 18646) 2651 else 2652
                    put(valve, 1 - v(valve))
                    if (v(2651) != v(2652)) {
                        flag(p, "full", v(2651))
                        msg(if (v(2651) == 1) "The water rises." else "The tank empties.")
                        if (rack == 3 && v(2651) == 1) { put(2653, 6); put(2643, 4) }
                    }
                }
            }
            18663 -> if (v(2658) != 57) msg("The gears won't mesh.") else {
                val running = 1 - v(2659)
                put(2659, running); put(2660, running)
                if (running == 1 && station == 3 && load == 4) {
                    put(2643, 5); to(p, 8); msg("The bar dries to a chalky white.")
                }
            }
        }
        refresh(p)
    }

    private fun extractor(on: Hooks) {
        stand(ids(18725, 18693), 1961, 5148, 0)
        on.reach(18725, 18693, 18694, 18695) { p, _ -> p.cell()!!.loc(1961, 5148) }
        on.useOnObj(ids(9727), ids(18725, 18693)) { p, _, _ ->
            if (p.v(2662) == 0 && p.take(9727)) { p.put(2662, 1); to(p, 9) }
            true
        }
        on.obj(18690, opt = "operate") { p, _ ->
            when {
                p.now(MAGIC) < 20 -> p.msg("The hat needs at least 20 Magic.")
                p.v(2662) != 1 -> { visualize(p, 4885, 808); impact(p, 4); p.msg("A spark jumps across your nose!") }
                else -> {
                    visualize(p, 4884, 807)
                    playAudio(p, 3166)
                    adjustLevel(p, MAGIC, -20)
                    p.put(2662, 2)
                    to(p, 10)
                    p.msg("For an instant you can remember the shape of every spell, but none of the words.")
                }
            }
            true
        }
        on.obj(18725, 18694, 18695, opt = "take-from") { p, _ ->
            if (p.v(2662) > 0 && p.room()) {
                p.give(9726 + p.v(2662))
                p.put(2662, 0)
            }
            true
        }
    }
}
