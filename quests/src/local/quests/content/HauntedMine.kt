package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.InterfaceListeners
import core.game.node.entity.Entity
import core.game.world.map.RegionManager
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object HauntedMine : LwQuest(Quests.HAUNTED_MINE, 2, 72) {
    override val key = "mine"
    override val start = "A !!Zealot?? is keeping watch by the abandoned mine south of Mort'ton. Bring a chisel and enough food for a fight."
    override val log = listOf(
        10 to "The Zealot wants a crystal from beneath the Salve. I should ask about another entrance and get hold of his key.",
        20 to "The rails lead west through the hill. I need a light that will survive a soaking.",
        30 to "The fungus shrivels in daylight. Can I send some by rail to the other side of the mine?",
        40 to "My cart reached the northern siding. I should retrace my steps to the upper tunnels and take the northern ladders.",
        50 to "The north cart brought the fungus through. The lift lies beyond the eastern tracks. The Zealot's key might fit its valve.",
        60 to "The lift dropped me into a flooded gallery. I'll look for a key down the eastern stairs.",
        70 to "Treus Dayth is gone. I can take the key and try the doors down the western stairs.",
        100 to "I cut a shard of salve crystal. A ball of wool will let me wear it."
    )
    private const val LIGHT = 4075
    private const val KEY = 4077
    private const val ZEALOT = 4078
    private const val SHARD = 4082
    private fun cart(id: Int, x: Int, y: Int, endX: Int, endY: Int, foe: Foe? = null) {
        val cart = place(id, x, y, roam = 30)
        cart.configureMovementPath(at(endX, endY), at(x, y))
        fun roll() {
            if (foe?.dead == true) { cart.clear(); return }
            if (!cart.isActive) return
            for (p in RegionManager.getLocalPlayers(cart, 1)) {
                if (p.location == cart.location && (foe == null || p === foe.owner)) {
                    impact(p, if (foe == null) 2 else 7)
                    animate(p, 1441)
                }
            }
            later(1) { roll() }
        }
        later(1) { roll() }
    }

    private val cranes = mutableListOf<NPC>()

    private class Ambush(val disguise: Int, x: Int, y: Int) : NPC(disguise, at(x, y)) {
        override fun tick() {
            super.tick()
            if (id != 1538 || !isActive || (1..10).random() != 1) return
            val victim = RegionManager.getLocalPlayers(this, 2).firstOrNull { !it.inCombat() } ?: return
            transform(1539)
            attack(victim)
        }

        override fun finalizeDeath(killer: Entity?) {
            super.finalizeDeath(killer)
            transform(disguise)
        }
    }

    private fun hazards(on: Hooks) {
        for ((x, y) in listOf(2801 to 4513, 2801 to 4493, 2795 to 4579, 2812 to 4572))
            spawnItem(1265, x, y)
        for ((x, y) in listOf(2804 to 4525, 2772 to 4516, 2773 to 4515, 2801 to 4580, 2802 to 4580,
                2800 to 4573, 2807 to 4572, 2810 to 4573, 2813 to 4571, 2811 to 4567))
            Ambush(1538, x, y).init()
        for ((x, y) in listOf(2716 to 4443, 2719 to 4442, 2724 to 4442, 2729 to 4447, 2728 to 4445,
                2735 to 4435, 2738 to 4439, 2713 to 4438, 2792 to 4597, 2785 to 4594, 2783 to 4591,
                2774 to 4592, 2770 to 4591, 2769 to 4593))
            Ambush(1015, x, y).init()
        on.npc(1015, opt = "take") { p, n ->
            if (n !is Ambush) return@npc false
            n.transform(1536)
            n.attack(p)
            true
        }
    }

    override fun reward(r: Reward) {
        r.icon(SHARD)
        r.text("Access to Tarn's Lair")
        r.xp(Skills.STRENGTH, 22000)
        r.text("Access to salve crystals")
        r.text("Ability to make salve amulets")
    }

    private suspend fun Talk.interview() {
        if (done(p)) {
            npc("You've got that look about you. The look of someone who's seen the bottom of a very deep hole.")
            if (ask("I've made a salve amulet!", "What does the amulet do?") == 2) {
                npc("It steadies your hand against the undead. Even a dead man can be made to fear the Salve.")
            } else if (has(p, "returned")) npc("Then my pilgrimage was worth every blister.")
            else {
                npc("Impossible. The lift takes a key, and mine is right here in my... oh.")
                when (ask("I used a different route.", "You mean MY key?", "Believe what you like.")) {
                    2 -> if (!p.holds(ZEALOT)) npc("Find it and bring it back, please.")
                    else if (ask("Here, have it back.", "I still need it.") == 1 && p.take(ZEALOT)) {
                        flag(p, "returned", 1)
                        npc("Thank you. Now to sew up this pocket.")
                    }
                    else -> npc("I shall have to investigate for myself.")
                }
            }
            return
        }
        val way = "Is there another way inside?"
        val relic = "What use is a lost relic?"
        val deaths = "Why kill all the miners?"
        val bye = "I'd best be off."
        val gate = "Where's the other entrance?"
        val borrow = "Could I have the loan of that key?"
        val star = "Is that great big star your idea of disguise?"
        val history = "Tell me the story again."
        val loan = if (has(p, "knew")) arrayOf(borrow) else emptyArray()
        var topic = history
        if (begun(p)) topic = listOf(history, gate, *loan, relic, deaths).let { it[ask(*it.toTypedArray()) - 1] }
        else {
            npc("Stop there. Before I turn my back on you, whose colours do you wear?")
            when (ask("Saradomin's blue.", "Zamorak's red.", "The green of Guthix.", "I dress to suit the weather.")) {
                1 -> {
                    npc("Then what brings a fellow believer into this swamp?")
                    if (ask("I'm looking for a challenge.", "That was a fib.", "What brings you here?") == 2) {
                        npc("A poor start to a friendship. Try again when you've found the truth.")
                        return
                    }
                }
                2 -> {
                    npc("Then keep your hands off my holy errand!")
                    if (ask("What errand?", "Gladly. Farewell.") == 1) npc("As if I'd tell you!")
                    return
                }
                3 -> {
                    npc("Balance is a fine thing on a tightrope. Here we need purpose.")
                    if (ask("What purpose?", "I'll choose my own.") == 2) return
                }
                4 -> {
                    npc("Then let a man of faith get on with his work.")
                    if (ask("I'll leave you to it.", "What work?") == 1) return
                }
            }
            npc("I've come on a pilgrimage. It seems I've reached the part where the road gives out.")
            if (ask("What are you looking for?", "Good luck with that.") == 2 || !checkStart(p)) return
        }
        while (true) {
            val menu = when (topic) {
                history -> {
                    to(p, 10)
                    npc("The river Salve bars the dead from crossing west. Deep below its bed, the miners found crystals with that same blessing.")
                    npc("One was cut for an amulet. Then Lord Drakan sealed the mine and had the workers put to death. The amulet vanished.")
                    listOf(way, relic, deaths, bye)
                }
                deaths -> {
                    npc("Would you let a hundred men walk out carrying weapons that could end your reign? Drakan wouldn't. He left Treus Dayth to stand guard, even in death.")
                    listOf(way, relic, bye)
                }
                relic -> {
                    npc("If one stone held the blessing, why not another? Cut a sliver and thread wool through it.")
                    listOf(way, deaths, bye)
                }
                way -> {
                    flag(p, "knew", 1)
                    npc("The ore carts had an entrance of their own. I've a key for the machinery below. All I need now is a discreet way in.")
                    listOf(gate, star, borrow, relic, deaths)
                }
                gate -> {
                    npc("South of here, over the cart. Follow the rails west, even where they come out into daylight.")
                    listOfNotNull(borrow.takeIf { has(p, "knew") }, relic, deaths, bye)
                }
                star -> {
                    npc("I have the whole order behind me!")
                    when (ask("Does that help?", "I see nobody.", "Then lend me the key.", "What if you're wrong?", "You're mad. Goodbye.")) {
                        3 -> { topic = borrow; continue }
                        else -> { npc("Faith needs no witnesses."); return }
                    }
                }
                borrow -> {
                    npc("And have you drown in the lift? Certainly not.")
                    if (ask("I'll look after it.", "Keep it, then.") == 1) {
                        npc("It's you I'm worried about.")
                        ask("You'd fare better?", "Name your price.", "Please, please, please?", "Keep it, then.")
                        npc("My answer stands. My key stays in my pocket.")
                    }
                    return
                }
                else -> return
            }
            topic = menu[ask(*menu.toTypedArray()) - 1]
        }
    }

    override fun hooks(on: Hooks) {
        hazards(on)
        // The chisel tiles in the newer map are clipped here. Use the adjacent floor.
        spawnItem(1755, 2801, 4500)
        spawnItem(1755, 2804, 4491)
        cart(1545, 2727, 4491, 2727, 4514)
        cart(1546, 2696, 4498, 2711, 4498)
        cart(1547, 2715, 4517, 2715, 4529)
        cart(1548, 2739, 4528, 2739, 4531)
        for ((x, y) in listOf(2793 to 4458, 2782 to 4458, 2787 to 4451, 2787 to 4446))
            cranes += place(1542, x, y)
        place(1528, 3443, 3256)
        place(1543, 2788, 4455)
        on.npc(1528) { p, n -> talk(p, n) { interview() } }
        on.npc(1528, opt = "pickpocket") { p, _ ->
            when {
                !has(p, "knew") || has(p, "returned") -> p.msg("His pockets seem to be full of damp prayer books.")
                p.owns(ZEALOT) -> p.msg("You already have his key.")
                p.room() -> { animate(p, 881); p.give(ZEALOT); p.msg("A little brass key slips free.") }
            }
            true
        }
        passages(on)
        railway(on)
        depths(on)
    }

    private fun passages(on: Hooks) {
        on.obj(20527, 20979, opt = "enter") { p, _ ->
            if (done(p) || Legacy.is_(p)) p.go(3166, 4547)
            true
        }
        on.obj(20814, opt = "enter") { p, _ -> p.go(3424, 9660); true }
        on.reach(4918) { p, _ -> at(if (p.location.x < 3445) 3444 else 3446, 3236) }
        on.obj(4918, opt = "climb-over") { p, _ ->
            if (p.location.x > 3445 && p.now(Skills.AGILITY) < 15) p.tell("You need 15 Agility to get over the cart.")
            else hop(p, if (p.location.x < 3445) 3446 else 3444, 3236, 839)
        }
        on.obj(4913, 4914, 4915, 4920, 4921, 20524, opt = "crawl-down|crawl-through") { p, o ->
            val dest = when (o.id) {
                4913 -> at(3436, 9637)
                4914 -> at(3405, 9631)
                4915 -> at(3409, 9623)
                4920 -> at(3441, 3232)
                4921 -> at(3429, 3233)
                else -> at(3428, 3225)
            }
            if (begun(p)) to(p, 20)
            animate(p, 844)
            teleport(p, dest)
        }
        on.obj(4919, opt = "walk-down") { p, _ -> p.go(2792, 4592); true }
        on.obj(4923, opt = "walk-up") { p, _ -> p.go(3453, 3242); true }
        fun ladder(id: Int, x: Int, dx: Int, dy: Int) {
            val up = id % 2 == 0
            on.obj(id, opt = if (up) "climb-up" else "climb-down") { p, o ->
                o.location.x == x && climb(p, dx, dy, 0, up)
            }
        }
        ladder(4965, 3413, 2774, 4577)
        ladder(4966, 2773, 3412, 9633)
        ladder(4965, 3422, 2783, 4569)
        ladder(4966, 2782, 3422, 9624)
        ladder(4969, 2797, 2733, 4536)
        ladder(4970, 2733, 2797, 4600)
        ladder(4969, 2798, 2733, 4503)
        ladder(4970, 2734, 2797, 4567)
        ladder(4967, 2725, 2790, 4486)
        ladder(4968, 2789, 2726, 4486)
        ladder(4967, 2710, 2775, 4540)
        ladder(4968, 2774, 2711, 4540)
        ladder(4967, 2732, 2797, 4529)
        ladder(4968, 2796, 2733, 4529)
        ladder(4967, 2696, 2760, 4498)
        ladder(4968, 2760, 2697, 4497)
    }

    private fun watch(p: Player) {
        if (!p.isActive || !p.holds(LIGHT)) return
        val l = p.location
        if (l.x in 3395..3448 && l.y in 9609..9664 || l.x in 2688..2815 && l.y in 4416..4607)
            later(1) { watch(p) }
        else {
            while (p.swap(LIGHT, 592)) Unit
            p.msg("In the open air the fungus flakes away to ash.")
        }
    }

    private fun lamp(p: Player) {
        val first = !p.holds(LIGHT)
        p.give(LIGHT)
        if (first) watch(p)
    }

    override fun onStage(p: Player, stage: Int) {
        if (stage == 10) points(p)
        setVarp(p, 382, when {
            done(p) || Legacy.is_(p) -> 11
            stage >= 70 -> 8
            stage >= 60 -> 7
            stage >= 20 -> 3
            stage > 0 -> 1
            else -> 0
        })
    }

    override fun onLogin(p: Player) {
        later(3) {
            if (p.isActive) {
                onStage(p, at(p))
                watch(p)
                points(p)
                setVarbit(p, 2060, if (at(p) >= 60) 1 else 0)
            }
        }
    }

    // Bits in cache order B A C D E I J K. F through H are fixed.
    private fun points(p: Player) {
        if (!has(p, "laid")) {
            flag(p, "rails", (0..255).random())
            flag(p, "laid", 1)
        }
        for (i in 0..7) setVarbit(p, 2385 + i, (flag(p, "rails") shr i) and 1)
    }

    private fun railway(on: Hooks) {
        on.obj(4932, 4933, opt = "pick") { p, _ ->
            if (p.room()) {
                lamp(p)
                if (begun(p)) to(p, 30)
                p.msg("The glow persists even after you pick it.")
            }
            true
        }
        on.item(LIGHT, opt = "drop") { p, _ ->
            if (p.take(LIGHT)) drop(p, 592, p.location.x, p.location.y, p.location.z)
            true
        }
        on.useOnObj(ids(LIGHT), ids(4974)) { p, _, o ->
            if (o.location.y != 4506 || has(p, "cart")) p.msg("There's no room in this cart.")
            else if (p.take(LIGHT)) {
                flag(p, "cart", 1)
                p.msg("A pale light leaks through the floorboards of the cart.")
            }
            true
        }
        on.obj(4974, opt = "search") { p, o ->
            val north = o.location.y == 4537
            if (flag(p, "cart") != (if (north) 2 else 1)) p.tell("Just a few lumps of coal.")
            else scene(p) {
                if (ask("Take the glowing fungus.", "Leave it here.", speak = false) == 1 && p.room()) {
                    lamp(p)
                    flag(p, "cart", 0)
                    if (north && begun(p)) to(p, 50)
                }
            }
        }
        on.obj(4950, 4951, 4952, 4953, 4954, 4955, 4956, 4957, opt = "pull") { p, o ->
            if (!has(p, "laid")) points(p)
            flag(p, "rails", flag(p, "rails") xor (1 shl (o.id - 4950)))
            points(p)
            p.msg("Somewhere down the line a pair of rails clanks into place.")
            true
        }
        on.obj(4949, opt = "check") { p, _ ->
            points(p)
            openInterface(p, 144)
            true
        }
        InterfaceListeners.add(144, 147) { p, _, _, _, _, _ ->
            if (p.near(2769, 4522, 2)) dispatch(p)
            true
        }
    }

    private fun dispatch(p: Player) {
        val bits = flag(p, "rails")
        closeInterface(p)
        when {
            flag(p, "cart") == 2 -> p.msg("Your cargo is waiting at the north siding.")
            bits and 127 == 51 -> {
                if (flag(p, "cart") == 1) {
                    flag(p, "cart", 2)
                    if (begun(p)) to(p, 40)
                }
                p.msg("The cart rolls to a stop beside the northern ladder.")
            }
            bits and 27 == 17 -> p.msg("The cart loops back to the loading bay.")
            else -> {
                flag(p, "cart", 0)
                p.msg("A crash, a splash, then silence. The load is lost.")
            }
        }
    }

    private fun depths(on: Hooks) {
        on.useOnObj(ids(ZEALOT), ids(4924)) { p, _, _ ->
            flag(p, "valve", 1)
            p.msg("The key frees the valve. Give it a turn.")
            true
        }
        on.obj(4924, opt = "turn") { p, _ ->
            when {
                !has(p, "valve") -> p.msg("A lock holds the wheel fast.")
                getVarbit(p, 2060) == 0 -> {
                    setVarbit(p, 2060, 1)
                    p.msg("Water surges into the pipes. Something is coming! Hurry to the lift.")
                    val ghost = place(1551, 2802, 4516)
                    forceWalk(ghost, at(2807, 4496), "smart")
                    later(45) {
                        ghost.clear()
                        if (p.isActive && at(p) < 60) {
                            setVarbit(p, 2060, 0)
                            if (p.near(2807, 4496, 25)) p.msg("A ghost spins the valve shut.")
                        }
                    }
                }
            }
            true
        }
        on.obj(4937, 4938, 4940, opt = "go-down") { p, _ ->
            if (getVarbit(p, 2060) == 0 && at(p) < 60 && !Legacy.is_(p)) p.msg("The machinery is dry.")
            else {
                if (begun(p)) to(p, 60)
                p.go(2725, 4452)
                impact(p, 1)
                p.msg("The cage plunges underwater. You kick free and scramble ashore.")
            }
            true
        }
        on.reach(4942) { _, _ -> at(2725, 4452) }
        on.obj(4942, opt = "go-up") { p, _ -> p.go(2807, 4493); true }
        on.reach(4971) { _, o -> if (o.location.x < 2720) at(2691, 4437) else at(2745, 4436) }
        on.obj(4971, opt = "walk-down") { p, o ->
            val west = o.location.x < 2720
            if (p.holds(LIGHT)) p.go(if (west) 2758 else 2811, 4453)
            else {
                p.msg("Pitch black! You'll need a light that survives the flooded lift.")
                if (west) p.go(2712, 4593) else p.go(2730, 4563)
            }
            true
        }
        on.obj(4972, 4973, opt = "walk-up") { p, o ->
            p.go(if (o.location.x in ids(2709, 2755)) 2691 else 2750, 4437)
            true
        }
        on.reach(4962) { p, _ -> at(if (p.location.x < 2799) 2798 else 2799, 4453) }
        on.obj(4962, opt = "open") { p, _ ->
            p.go(if (p.location.x < 2799) 2799 else 2798, 4453)
            true
        }
        on.npc(1543, opt = "take") { p, _ ->
            when {
                p.holds(KEY) || p.fighting() -> Unit
                at(p) >= 70 || Legacy.is_(p) && !begun(p) -> if (p.room()) p.give(KEY)
                at(p) == 60 -> fight(p)
                else -> p.msg("An unseen hand bats yours away.")
            }
            true
        }
        on.obj(4963, 4964, opt = "open") { p, o ->
            val x = o.location.x
            when {
                !p.holds(KEY) && !(o.location.y == 4450 && p.location.y < 4450) -> p.msg("The lock has a crystal inset.")
                o.location.y == 4450 -> p.go(x, if (p.location.y < 4450) 4450 else 4449)
                x == 2789 -> p.go(if (p.location.x < x) x else x - 1, o.location.y)
                else -> p.go(if (p.location.x > x) x else x + 1, o.location.y)
            }
            true
        }
        on.obj(4926, 4927, 4928, opt = "cut") { p, _ -> cut(p) }
        on.useOnObj(ids(1755), ids(4926, 4927, 4928)) { p, _, _ -> cut(p) }
        on.useOnItem(SHARD, 1759) { p, _, _ ->
            if (p.holdsAll(SHARD, 1759) && p.take(1759)) p.swap(SHARD, 4081)
            true
        }
    }

    private fun cut(p: Player): Boolean {
        when {
            at(p) < 70 && !Legacy.is_(p) -> p.msg("A chill runs down your arm.")
            p.now(Skills.CRAFTING) < 35 -> p.msg("You need 35 Crafting to cut this crystal.")
            !p.holds(1755) -> p.msg("You need a chisel.")
            p.room() -> {
                animate(p, 827)
                p.give(SHARD)
                if (at(p) == 70) complete(p)
            }
        }
        return true
    }

    private fun fight(p: Player) {
        p.msg("A spectral hand closes round the key. The machinery judders to life.")
        val foe = Foe(1540, at(2784, 4457), p, hp = 100, levels = 70) {
            if (p.isActive && p.skills.lifepoints > 0 && p.near(2788, 4455, 14)) {
                to(p, 70)
                p.msg("The machinery falls silent. The key lies unguarded.")
            }
        }.begin()
        foe.skills.setStaticLevel(Skills.DEFENCE, 100)
        foe.skills.setLevel(Skills.DEFENCE, 100)
        cart(1544, 2781, 4462, 2795, 4462, foe)
        cart(1544, 2785, 4456, 2782, 4456, foe)
        cart(1544, 2791, 4456, 2794, 4456, foe)
        for (x in ids(2783, 2785, 2791, 2793))
            cart(1544, x, if (x == 2785 || x == 2791) 4447 else 4446, x, if (x < 2790) 4453 else 4454, foe)
        fun volley() {
            if (foe.dead) return
            if (!p.isActive || p.location.x >= 2799 || !p.near(2788, 4455, 15)) {
                foe.end()
                return
            }
            for (crane in cranes) if (p.near(crane.location.x + 1, crane.location.y + 1, 2)) {
                animate(crane, 1452)
                impact(p, (1..10).random())
            }
            spawnProjectile(foe, p, 309)
            impact(p, (1..8).random())
            teleport(foe, listOf(at(2782, 4461), at(2793, 4457), at(2787, 4445), at(2790, 4454)).random())
            later(10) { volley() }
        }
        later(10) { volley() }
    }
}
