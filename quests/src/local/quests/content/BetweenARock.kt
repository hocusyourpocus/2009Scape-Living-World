package local.quests.content

import content.data.Quests
import content.global.skill.crafting.jewellery.JewelleryCrafting
import core.api.*
import core.game.event.*
import core.game.interaction.InterfaceListeners
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.spell.DefaultCombatSpell
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.repository.Repository
import local.quests.*

object BetweenARock : LwQuest(Quests.BETWEEN_A_ROCK, 2, 33) {
    override val key = "rock"
    override val start = "Take the ferry across the river in the mines east of Rellekka. Follow the bridges to !!Dondakan?? and his cannon."
    override val log = listOf(
        10 to "Ask the !!Dwarven Engineer?? at the west palace anvil in Keldagrim about the rock.",
        20 to "Find !!Rolad?? in the eastern hut above the Dwarven Mine on Ice Mountain.",
        30 to "Recover three pages downstairs. Try scorpions, mine carts and mining copper, tin, clay or iron.",
        40 to "Read !!Dwarven lore?? from cover to cover.",
        50 to "Report the story of the Arzinian to Dondakan.",
        60 to "Show Dondakan a metal that the rock might admit.",
        70 to "Cast a !!gold bar?? at a furnace with an ammo mould. Give Dondakan the shot.",
        80 to "Assemble the plans from Dondakan, the palace engineer, Rolad's book and Khorvak in the White Wolf Mountain tunnel pub.",
        90 to "Hammer three gold bars into a helmet at an anvil. Wear it for launch. Mine six gold ores inside, or fifteen to weaken the spirit. Cross the fire and address the inner flames.",
        95 to "Tell Dondakan the mine is safe.",
        100 to "The Arzinian is beaten. I can return to mine gold in my helmet.")

    private const val DON = 1837
    private const val BOOK = 4568
    private const val HELM = 4567
    private const val BAR = 2357
    private const val BALL = 4579
    private const val ORE = 444
    private val sheets = ids(4574, 4575, 4576, 4577)

    override fun reward(r: Reward) {
        for (s in ids(Skills.DEFENCE, Skills.MINING, Skills.SMITHING)) r.xp(s, 5000)
        r.item(1275)
        r.text("Keep your gold helmet")
        r.text("Access to the Arzinian Mine")
    }

    override fun onLogin(p: Player) {
        p.hook(NPCKillEvent::class.java, object : EventHook<NPCKillEvent> {
            override fun process(entity: Entity, event: NPCKillEvent) {
                if (event.npc.id == 107) page(p, 4569)
            }
        })
        p.hook(ResourceProducedEvent::class.java, object : EventHook<ResourceProducedEvent> {
            override fun process(entity: Entity, event: ResourceProducedEvent) {
                if (event.itemId in ids(434, 436, 438, 440)) page(p, 4571)
            }
        })
    }

    private fun page(p: Player, id: Int) {
        if (at(p) == 30 && p.location.x in 2990..3065 && p.location.y in 9760..9855 &&
            !p.owns(id) && p.room()) {
            p.give(id)
            p.msg("A torn page! The writing matches Rolad's notes.")
        }
    }

    override fun hooks(on: Hooks) {
        later(1) {
            // The release placed the silent cutscene version beside the gun.
            Repository.npcs.filterNotNull().firstOrNull { it.id == 1839 }?.transform(DON)
                ?: place(DON, 2825, 10167)
        }
        place(1840, 2868, 10202)
        place(1842, 2862, 9876)
        on.npc(DON) { p, n -> talk(p, n) { gunner() } }
        on.obj(5975, opt = "fire") { p, _ ->
            p.tell("Dondakan keeps the fuse in his pocket.")
        }
        on.useOnNpc(ids(BAR, ORE, BALL), ids(DON)) { p, i, n ->
            when {
                i.id == BALL && at(p) == 70 && !has(p, "shot") -> talk(p, n) { trial() }
                i.id != BALL && at(p) == 60 -> talk(p, n) {
                    me("The spirit collects gold. Why break the door if we can pay the toll?")
                    to(p, 70)
                    npc("A bribe at cannon speed! Cast me a ball at a furnace. One gold bar and an ammo mould.")
                }
                else -> false
            }
        }
        on.npc(1840) { p, n -> talk(p, n) {
            when (at(p)) {
                10, 20 -> {
                    npc("Dondakan's sent another sample? The last one was a dented ball with a bill for the dent.")
                    to(p, 20)
                    npc("Try Rolad on Ice Mountain. East hut, above the old mine. He reads stone better than I read print.")
                }
                80 -> sheet(4576, "My drawing allows two feet of leg room. You seem to have considerably more leg.")
                else -> npc("Every gun leaves my bench with a warning. Every gun comes back without it.")
            }
        } }
        on.npc(1841) { p, n -> if (at(p) !in 20..89) false else talk(p, n) {
            when {
                at(p) == 20 -> {
                    npc("The stone that swallowed a demon? I have a volume on that. Give me a moment.")
                    wait(2)
                    to(p, 30)
                    npc("Three pages short! A scorpion ran off with one downstairs. Try the carts for another. I buried the last with some low-grade ore.")
                }
                at(p) == 30 -> {
                    if (!p.holdsAll(4569, 4570, 4571)) return@talk npc("I need all three leaves to stitch the spine.")
                    npc("I'll lend you the book. Will you bring it back?")
                    ask("You have my word.", "You have my word. (Cross fingers.)")
                    if (p.holdsAll(4569, 4570, 4571)) {
                        for (i in 4569..4571) p.take(i)
                        p.give(BOOK)
                        to(p, 40)
                        item(BOOK, "Rolad knots the thread and hands you the book.")
                    }
                }
                !p.owns(BOOK) && p.room() -> { p.give(BOOK); npc("Take my working copy. Ignore the soup stains.") }
                else -> npc("There's more in that binding than meets the eye.")
            }
        } }
        on.obj(6045, opt = "search") { p, _ ->
            if (at(p) != 30) false else { page(p, 4570); true }
        }
        on.item(BOOK, opt = "read") { p, _ -> scene(p) {
            say("A ledger from Bordanzan lists a curious expense. Every week the miners paid a tithe in gold to something under the mountain.")
            say("One winter they sealed the collector inside a stone. Even now it takes payment. Gold goes in. Nothing comes out.")
            if (at(p) == 40) to(p, 50)
            say("In the margin someone has drawn a cannon pointing at a purse.")
            if (at(p) == 80 && !p.owns(4574) && ask("Peel back the lining.", "Leave it intact.") == 1)
                sheet(4574, "A plan unfolds from the back cover.")
        } }
        on.npc(1842) { p, n -> if (at(p) != 80) false else talk(p, n) {
            npc("A passenger conversion? I drew one on a beer mat. Buy me a stout and I'll turn it over.")
            if (ask("I've bought my last round.", "One stout, coming up.") == 1)
                sheet(4577, "Fair enough. I was going to have to lift my glass eventually.")
            else npc("There's a spare on the table.")
        } }
        on.useOnNpc(ids(1913), ids(1842)) { p, _, n ->
            if (at(p) != 80 || p.owns(4577)) false else talk(p, n) {
                if (p.swap(1913, 4577)) npc("Here's the mat. Mind the wet corner.")
            }
        }
        workshop(on)
        mine(on)
    }


    private suspend fun Talk.sheet(id: Int, line: String) {
        if (p.owns(id)) say("You already have this drawing.")
        else if (p.room()) { p.give(id); say(line) }
    }

    private suspend fun Talk.gunner() {
        when (at(p)) {
            0 -> {
                if (p.questRepository.isComplete(quest) && p.wearing(HELM) &&
                    ask("Let me back into the mine.", "Tell me about the rock.") == 1) return launch(p)
                if (!checkStart(p)) return
                npc("Stand behind the chalk line. Last Tuesday's shot hasn't come down yet.")
                when (ask("Whose gun is this?", "Why shell a lump of stone?", "What a racket!", "I'll stand much further back.")) {
                    1 -> npc("Mine. The mountain owns most of the ammunition by now.")
                    3 -> return npc("Pardon? You will have to speak up.")
                    4 -> return
                }
                npc("Eleven years of shooting and the only crack is in my hearing.")
                if (ask("What's on the other side?", "Good luck with year twelve.") == 2) return
                npc("Gold! My compass needle bends towards it. Find out what that stone is made of and we'll split the proceeds.")
                if (ask("Count me in.", "I value my ears.") == 1) {
                    to(p, 10)
                    npc("Start with the engineer by the west palace anvil in Keldagrim.")
                }
            }
            in 10..49 -> when (ask("What do you think is in there?", "Remind me of the job.", "I should get going.")) {
                1 -> npc("Enough gold to pay for all that powder, I hope.")
                2 -> npc("Find out why that stone turns back every shot. Ask the palace engineer.")
                else -> return
            }
            50 -> {
                me("There's a spirit sealed in there. It hoards gold.")
                say("Dondakan kicks the rock. His boot rings like a dinner bell.")
                to(p, 60)
                npc("Granite shattered. Runite bounced. Show me something this stone would welcome.")
            }
            60 -> npc("Try showing me a sample.")
            70 -> if (has(p, "shot")) proposal() else npc("Use the finished shot on me. I'll do the aiming.")
            80 -> sheet(4575, "You'll need all four drawings and a helmet hammered from three gold bars.")
            95 -> {
                me("The collector's gone. You can work the seam.")
                npc("Then here's the first tool of our partnership. Keep the hat. It fits you better than it fits the gun.")
                if (p.room()) complete(p)
            }
            else -> {
                if (p.now(Skills.DEFENCE) < 30) return npc("You need 30 Defence for the trip.")
                if (!p.wearing(HELM)) return npc("Put on a gold helmet. Three bars, an anvil and a hammer if you need another.")
                if (!done(p) && !has(p, "fitted") && !p.holds(4578)) {
                    if (!p.owns(4578)) sheet(4578, "I kept a tracing of the finished plan.")
                    return npc("Bring me the assembled plan.")
                }
                if (!done(p) && (p.holds(ORE) || p.holds(BAR))) return npc("Bank your loose gold first. It'll go through without you.")
                if (ask("Light the fuse!", "I think I'm ready.", "Let me check my kit.") == 3) return
                if (!done(p) && !has(p, "fitted")) {
                    if (!p.take(4578)) return
                    flag(p, "fitted", 1)
                }
                say("Your boots catch on the muzzle. A well-placed shove frees them. There's a flash of white.")
                if (p.wearing(HELM)) launch(p)
            }
        }
    }

    private suspend fun Talk.trial() {
        if (ask("I'm certain. Try the gold.", "Wait, that's my savings.") != 1) return
        if (!p.take(BALL)) return
        flag(p, "shot", 1)
        say("The shot sinks into the wall without a sound. Dondakan measures your shoulders with a length of string.")
        proposal()
    }

    private suspend fun Talk.proposal() {
        if (ask("Am I the next round?", "What are you measuring?") == 2) npc("The new bore. Hold still.")
        npc("A gold helmet would get your head through. The rest ought to follow.")
        if (ask("Find another volunteer.", "All right, fire me through.", "Give me a moment.") == 2) {
            to(p, 80)
            sheet(4575, "Dondakan hands you a drawing of a very wide barrel.")
            npc("Find the other plans in Rolad's book, at the palace and with Khorvak under White Wolf Mountain. Hammer three gold bars into a helmet.")
        }
    }

    private fun workshop(on: Hooks) {
        val furnaces = ids(4304, 6189, 11010, 11666, 12100, 12809, 18497, 21303, 26814, 30021, 30510, 36956, 37651)
        on.useOnObj(ids(BAR), furnaces) { p, _, _ ->
            if (at(p) != 70 || has(p, "shot") || !p.holds(4)) false
            else if (p.now(Skills.SMITHING) < 50) p.tell("You need 50 Smithing.")
            else scene(p) {
                if (ask("Cast a gold cannonball.", "Make jewellery.", speak = false) == 2)
                    JewelleryCrafting.open(p)
                else if (p.holds(4) && p.swap(BAR, BALL)) p.msg("The mould opens to reveal a gleaming sphere.")
            }
        }
        on.useOnObj(ids(BAR), ids(2782, 2783, 4306, 6150, 22725, 26822, 37622, 39458, 40200)) { p, _, _ ->
            if (at(p) < 80 && !p.questRepository.isComplete(quest)) false
            else if (!p.holds(2347) || !p.holds(BAR, 3) || p.now(Skills.SMITHING) < 50)
                p.tell("A gold helmet needs a hammer, three bars and 50 Smithing.")
            else scene(p) {
                if (ask("Forge the helmet.", "Save the bars.", speak = false) == 1 && p.holds(2347) && p.take(BAR, 3)) {
                    p.give(HELM)
                    p.msg("You beat the gold into a deep, thick helmet.")
                }
            }
        }
        on.item(*sheets, opt = "assemble") { p, _ ->
            if (at(p) != 80 || !p.holdsAll(*sheets)) p.tell("The drawing needs three overlays and a base.")
            else {
                val plan = Plan()
                p.setAttribute("rock:plan", plan)
                openInterface(p, 113)
                openSingleTab(p, 114)
                plan.draw(p)
                true
            }
        }
        InterfaceListeners.addCloseListener(113) { p, _ ->
            p.removeAttribute("rock:plan")
            closeTabInterface(p)
            true
        }
        InterfaceListeners.add(113, 10) { p, _, _, _, _, _ -> closeInterface(p); true }
        InterfaceListeners.add(114) { p, _, _, b, _, _ ->
            val plan = p.getAttribute<Plan?>("rock:plan")
            if (plan != null && p.interfaceManager.opened?.id == 113 && at(p) == 80 && p.holdsAll(*sheets) && plan.move(p, b)) {
                closeInterface(p)
                sheets.forEach { p.take(it) }
                p.give(4578)
                to(p, 90)
                p.msg("The passenger fits neatly inside the barrel.")
            }
            true
        }
    }

    // The cache stores each overlay at its aligned position. Move its parent by the offset.
    private class Plan {
        val x = ids(-2, 1, -1)
        val y = ids(1, -2, -1)
        val turn = ids(3, 2, 1)
        val show = BooleanArray(3) { true }
        val select = BooleanArray(3) { it == 0 }

        fun draw(p: Player) {
            for (i in 0..2) {
                setComponentVisibility(p, 113, 2+i, !show[i])
                setComponentVisibility(p, 113, 6+i, true)
                p.packetDispatch.sendRepositionOnInterface(113, 2+i, x[i]*12, y[i]*12)
                p.packetDispatch.sendAngleOnInterface(113, 12+i, ids(345,339,332)[i],
                    ids(520,521,574)[i], (ids(6,2043,2039)[i]+512*turn[i])%2048)
                setInterfaceText(p, "Sheet ${i+1} " + (if (show[i]) "+" else "-") + (if (select[i]) " *" else ""), 114, 20+i)
            }
        }

        fun move(p: Player, b: Int): Boolean {
            if (b in 24..26) select[b-24] = !select[b-24]
            if (b in 27..29) show[b-27] = !show[b-27]
            for (i in 0..2) if (select[i]) when (b) {
                30 -> turn[i] = (turn[i]+1)%4
                31 -> y[i] = maxOf(-6, y[i]-1)
                32 -> x[i] = minOf(6, x[i]+1)
                33 -> x[i] = maxOf(-6, x[i]-1)
                34 -> y[i] = minOf(6, y[i]+1)
            }
            draw(p)
            return (0..2).all { x[it] == 0 && y[it] == 0 && turn[it] == 0 }
        }
    }

    private fun launch(p: Player) {
        val room = Room(p, 9293, at(2825, 10166))
        room.enter(2344, 4956)
        p.setAttribute("rock:mine", room)
        if (!p.questRepository.isComplete(quest)) p.msg("Eight minutes of air! Mine at least six ores. Fifteen will weaken the guardian.")
        fun watch(left: Int) {
            later(2) {
                if (!p.isActive || p.cell() !== room) return@later
                val here = p.location.withinDistance(room.loc(2336, 4960), 32)
                if (!here || !p.wearing(HELM) || left <= 0 && !p.questRepository.isComplete(quest)) {
                    p.getAttribute<Foe?>("lwq:foe")?.end()
                    p.removeAttribute("rock:mine")
                    room.leave(if (here) room.exit else p.location)
                } else watch(left-2)
            }
        }
        watch(798)
    }

    private fun mine(on: Hooks) {
        fun inside(p: Player) = p.cell() != null && p.cell() === p.getAttribute<Room?>("rock:mine")
        on.obj(5989, 5990, 5991, 34976, 34977, 2098, 2099, opt = "mine") { p, _ ->
            if (!inside(p)) return@obj false
            val tool = pickaxe(p)
            if (tool == null || p.now(Skills.MINING) < 40) p.msg("You need a usable pickaxe and 40 Mining.")
            else if (p.room()) {
                animate(p, tool.animation)
                p.lock(3)
                later(3) {
                    if (p.isActive) resetAnimator(p)
                    if (p.isActive && inside(p) && p.wearing(HELM) && p.room()) {
                        p.give(ORE)
                        rewardXP(p, Skills.MINING, 65.0)
                    }
                }
            }
            true
        }
        on.obj(5977, 5978, opt = "jump-through") { p, wall ->
            if (!inside(p)) false else {
                val room = p.cell()!!
                val x = wall.location.x
                val y = wall.location.y
                val dest = when {
                    x >= room.loc(2367, 4959).x -> return@obj p.tell("The inner fire drives you back.")
                    y >= room.loc(2356, 4974).y -> room.loc(2356,
                        if (p.location.y >= room.loc(2356, 4975).y) 4973 else 4976)
                    else -> at(if (p.location.x < x) x+1 else x-1, y)
                }
                hop(p, dest.x, dest.y)
            }
        }
        on.obj(5979, 5980, opt = "talk-to|jump-through") { p, _ ->
            if (!inside(p) || at(p) != 90 || p.fighting()) false
            else scene(p) {
                npc(1859, "Each grain you carry was a year of tribute. Put it back, little debtor.")
                if (!p.holds(ORE, 6)) return@scene say("The fire knits itself together. Take at least six ores to break its hold.")
                val room = p.cell() ?: return@scene
                val weak = p.holds(ORE, 15)
                val melee = maxOf(p.level(Skills.ATTACK), p.level(Skills.STRENGTH))
                val style = when (maxOf(melee, p.level(Skills.MAGIC), p.level(Skills.RANGE))) {
                    melee -> CombatStyle.MAGIC
                    p.level(Skills.MAGIC) -> CombatStyle.RANGE
                    else -> CombatStyle.MELEE
                }
                val id = when (style) {
                    CombatStyle.MAGIC -> 1857
                    CombatStyle.RANGE -> 1854
                    else -> 1851
                }
                val avatar = Foe(if (weak) id+1 else id, room.loc(2358, 4959), p,
                    if (weak) 70 else 110, if (weak) 60 else 95, style,
                    weakTo = { _, _ -> p.holds(ORE, 6) && p.wearing(HELM) },
                    refuse = "You need six ores to wound the avatar.") {
                    if (p.isActive && p.cell() === room && p.wearing(HELM) && p.holds(ORE, 6)) {
                        to(p, 95)
                        p.removeAttribute("rock:mine")
                        room.leave()
                    }
                }.begin(false)
                if (style == CombatStyle.MAGIC) avatar.properties.autocastSpell = DefaultCombatSpell(avatar)
                avatar.attack(p)
            }
        }
        on.npc(1846, opt = "deliver-gold") { p, _ ->
            if (!p.questRepository.isComplete(quest)) return@npc false
            val n = p.inventory.getAmount(ORE)
            val rate = if (p.wearing(6465)) 10 else 5
            val net = n - (n+rate-1)/rate
            if (net <= 0) p.msg("Bring at least two gold ores.")
            else if (p.take(ORE, n)) {
                if (p.bank.add(Item(ORE, net))) p.msg("The boatman banks $net ores and keeps ${n-net}.")
                else p.give(ORE, n)
            }
            true
        }
    }
}
