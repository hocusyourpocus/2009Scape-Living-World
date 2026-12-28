package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import local.quests.*

object GhostsAhoy : LwQuest(Quests.GHOSTS_AHOY, 2, 67) {
    override val key = "ghosts"
    override val start = "Wear a ghostspeak amulet and visit Velorina east of the north gate of Port Phasmatys."
    override val log = listOf(
        10 to "Ask Necrovarus at the Ectofuntus to release the ghosts.",
        20 to "Report his refusal to Velorina.",
        30 to "Visit the old crone east of the Slayer Tower with nettle tea and milk.",
        40 to "Find the Book of Haricanto, a translation manual and mystical robes for the crone.",
        80 to "Wear the enchanted amulet and command Necrovarus.",
        90 to "Tell Velorina the ghosts can leave.",
        100 to "The people of Port Phasmatys can choose their fate."
    )
    override fun reward(r: Reward) {
        r.xp(Skills.PRAYER, 2400)
        r.item(4251)
        r.text("Free entry to Port Phasmatys")
    }

    override fun extra(p: Player): List<String> {
        if (!collecting(p)) return emptyList()
        return listOfNotNull(
            if (p.owns(4248)) null else if (p.owns(4277)) "Dig on Dragontooth Island. Start west of the statue."
            else "Match the model to the wreck's flag. Search the cabin, hold and rocks for map scraps.",
            if (p.owns(4249)) null else "Ask Ak-Haranu on the docks about a manual. Robin owes me ${25 * flag(p, "wins")} coins.",
            when {
                p.owns(4247) -> null
                has(p, "burnt") -> "Search the coffin upstairs at the Ectofuntus."
                p.owns(4283) -> "Show Necrovarus ten signatures. I have ${flag(p, "names")}."
                else -> "Look for work at the inn and speak to Gravingas."
            }
        )
    }

    private fun collecting(p: Player) = at(p) == 40
    private fun understands(p: Player) = p.wearing(552) || p.wearing(4250)
    private fun grant(p: Player, id: Int) {
        if (!p.owns(id) && p.room()) p.give(id)
    }

    override fun hooks(on: Hooks) {
        wreck(on)
        port(on)
        temple(on)
        on.npc(1683) { p, n ->
            if (!understands(p)) p.tell("A thin wail escapes her lips. Wear a ghostspeak amulet.")
            else if (done(p)) false
            else talk(p, n) {
                when (at(p)) {
                    0 -> if (checkStart(p)) {
                        if (Legacy.is_(p) && !p.owns(4251) && !p.owns(4252) &&
                            ask("Tell me about the town.", "Replace my ectophial, please.") == 2) {
                            grant(p, 4251)
                            return@talk
                        }
                        npc("I have packed my bags every morning for two hundred years.")
                        if (ask("What's keeping you here?", "I'll leave you to it.") != 1) return@talk
                        npc("Necrovarus built a shield against the tax collectors. We fed it bones until it took ours. Now even death can't get us past it.")
                        if (ask("That's a terrible price.", "Sounds like a fair bargain.") != 1) return@talk
                        npc("He might listen to a living voice. Will you speak for us?")
                        if (ask("I'll go.", "I'd sooner stay out of it.") == 1) {
                            to(p, 10)
                            npc("Look for the green light beyond the north gate.")
                        }
                    }
                    20 -> {
                        npc("One pupil walked away before he sealed the town. She knew his magic.")
                        if (ask("Where did she go?", "I'll try him again.") == 1) {
                            to(p, 30)
                            npc("Look along the shore east of the Slayer Tower. She loved nettle tea.")
                        }
                    }
                    90 -> if (p.room()) {
                        me("The road is open. Where will you go?")
                        npc("Home. Just once I'd like to put down my bags and know I'm there.")
                        complete(p)
                    }
                    else -> npc("My bags are still by the door.")
                }
            }
        }
        on.npc(1695) { p, n ->
            if (at(p) !in 30..80) false
            else talk(p, n) {
                if (ask("I need help with Necrovarus.", "Just passing through.") != 1) return@talk
                if (at(p) == 30) {
                    if (!p.take(4246)) {
                        npc("My throat's like old rope. Nettle tea in my porcelain cup with a splash of milk, please.")
                        if (!p.owns(4245)) grant(p, 4244)
                        return@talk
                    }
                    to(p, 40)
                    npc("Velorina is dead? I should have stayed and stopped my teacher. A single command can bind him. Bring his robes, Haricanto's book from the wreck and a manual to read it. Try the eastern trader on the docks.")
                }
                if ((p.holds(552) || p.wearing(552)) && (at(p) == 80 || p.holdsAll(4247, 4248, 4249))) {
                    if (collecting(p)) for (i in 4247..4249) p.take(i)
                    if (p.holds(552)) p.swap(552, 4250)
                    else p.equipment.replace(Item(4250), p.equipment.getSlot(Item(552)))
                    to(p, 80)
                    npc("Put it on. Choose your words with care. The stone will carry just one order.")
                } else if (at(p) == 80 || p.holdsAll(4247, 4248, 4249)) {
                    npc("Put a ghostspeak amulet in your pack for me.")
                } else if (!has(p, "son") && !p.owns(4254) && !p.owns(4253) &&
                    ask("May I do you a kindness?", "I'll get those things.") == 1 && p.room()) {
                    p.give(4253)
                    npc("My son ran away at twelve to be a cabin boy on that wreck. Mend his toy with silk, knife, needle and thread. Match the colours of his flag. He'd know it anywhere.")
                } else npc("The wreck lies west of the temple. Look for the rest in town.")
            }
        }
    }

    private val parts = arrayOf("Upper half", "Lower half", "Skull")
    private val rocks = listOf(3604 to 3550, 3602 to 3550, 3599 to 3552, 3597 to 3552,
        3595 to 3554, 3595 to 3556, 3597 to 3559, 3597 to 3561, 3599 to 3564, 3601 to 3564)

    private fun repair(p: Player): Boolean {
        if (!p.holdsAll(946, 950, 1733, 1734)) return p.tell("You need silk, a knife, a needle and thread.")
        if (p.swap(4253, 4254)) {
            p.take(950)
            p.take(1734)
            for (i in parts.indices) flag(p, "paint$i", 0)
        }
        return p.tell("You stitch a little silk flag and trim the trailing threads.")
    }

    private fun wind(p: Player) {
        if (!p.isActive) return
        if (p.location.z != 2 || !p.near(3619, 3543, 6)) {
            if (p.interfaceManager.overlay?.id == 10) closeOverlay(p)
            return
        }
        if (p.interfaceManager.overlay == null) openOverlay(p, 10)
        if (p.interfaceManager.overlay?.id == 10) {
            setInterfaceText(p, if (GameWorld.ticks % 10 >= 6) "high" else "low", 10, 2)
            later(1) { wind(p) }
        }
    }

    override fun onLogin(p: Player) {
        if (collecting(p)) later(3) { wind(p) }
    }

    private fun wreck(on: Hooks) {
        place(1696, 3617, 3544, 1)
        for (id in ids(5265, 5266)) {
            val up = id == 5265
            on.obj(id, opt = if (up) "climb-up" else "climb-down") { p, o ->
                val l = o.location
                if (l.x == 3615 && up) {
                    later(3) { wind(p) }
                    climb(p, 3617, if (l.y == 3541) 3542 else 3544, 2, true)
                }
                else climb(p, l.x - 1, if (l.y == 3545) 3544 else 3542, l.z + if (up) 1 else -1, up)
            }
        }
        on.item(4253, opt = "repair") { p, _ -> repair(p) }
        for (tool in ids(1733, 1734, 950, 946)) on.useOnItem(tool, 4253) { p, _, _ -> repair(p) }
        on.obj(5274, opt = "search") { p, _ ->
            if (!collecting(p)) false
            else if (GameWorld.ticks % 10 >= 6) p.tell("High wind twists the flag into a rope. Try again shortly.")
            else {
                val i = flag(p, "part")
                if (!has(p, "colour$i")) flag(p, "colour$i", 1763 + 2 * (0..5).random())
                flag(p, "part", (i + 1) % 3)
                p.tell("The wind drops. ${parts[i]} matches ${getItemName(flag(p, "colour$i"))}.")
            }
        }
        for (d in 1763..1773 step 2) on.useOnItem(d, 4254) { p, _, _ ->
            scene(p) {
                val i = ask(*parts, speak = false) - 1
                if (p.holds(4254) && p.take(d)) flag(p, "paint$i", d)
            }
        }
        on.item(4254, opt = "inspect") { p, _ ->
            p.tell(parts.indices.joinToString(". ") {
                parts[it] + " - " + if (has(p, "paint$it")) getItemName(flag(p, "paint$it")) else "plain"
            })
        }
        on.npc(1696) { p, n ->
            collecting(p) && talk(p, n) {
                when (ask("Whose ship was this?", "What happened here?", "Do you recognise this model?")) {
                    1 -> npc("I shipped as cabin boy. The captain is still at his post.")
                    2 -> npc("The rocks took us in fog. I've kept watch ever since.")
                    else -> if (has(p, "son") || p.holds(4254) && parts.indices.all {
                        has(p, "colour$it") && flag(p, "colour$it") == flag(p, "paint$it")
                    }) {
                        if (!has(p, "son")) p.take(4254)
                        flag(p, "son", 1)
                        grant(p, 4273)
                        npc("Mother even got the stitching right. Take my cabin key. The chart in there is yours.")
                    } else npc("Mine flew the very same colours as the mast above us.")
                }
            }
        }
        // The bridge flag lowers the outer plank and all five pairs of rocks to plane zero.
        on.reach(5285) { _, _ -> at(3605, 3545, 1) }
        on.reach(5286) { _, _ -> at(3605, 3548) }
        on.obj(5285, 5286, opt = "cross") { p, o ->
            if (o.id == 5285) p.go(3605, 3548) else p.go(3605, 3545, 1)
            true
        }
        on.reach(5269) { _, o ->
            val i = rocks.indexOf(o.location.x to o.location.y)
            val (x, y) = rocks[i xor 1]
            at(x, y)
        }
        on.obj(5269, opt = "jump-to") { p, o ->
            if (p.now(Skills.AGILITY) < 25) p.tell("You need 25 Agility for this jump.")
            else {
                p.settings.updateRunEnergy(5.0)
                hop(p, o.location.x, o.location.y)
            }
        }
        on.useOnObj(ids(4273), ids(5270, 5272)) { p, _, o ->
            if (o.location != at(3619, 3545, 1)) false else cabin(p)
        }
        on.obj(5270, 5272, 5273, opt = "open|search") { p, o ->
            val l = o.location
            when {
                !collecting(p) -> false
                l == at(3619, 3545, 1) -> cabin(p)
                l.x == 3606 && o.id == 5272 -> { swapFor(o, 5273, 30); true }
                l.x == 3606 -> scrap(p, 4276)
                l.z != 0 -> p.tell("Only wet straw remains.")
                else -> {
                    if (!has(p, "chest")) flag(p, "chest", listOf(3615, 3618, 3619, 3620, 3621).random())
                    when {
                        l.x != flag(p, "chest") -> p.tell("Only wet straw remains.")
                        has(p, "lobster") -> scrap(p, 4275)
                        p.fighting() -> true
                        else -> {
                            val foe = Foe(1693, p.location, p, hp = 30, levels = 25) { flag(p, "lobster", 1) }.begin()
                            later(200) { if (!foe.dead) foe.end() }
                            true
                        }
                    }
                }
            }
        }
        for (a in 4274..4275) for (b in a+1..4276) on.useOnItem(a, b) { p, _, _ ->
            if (!p.holdsAll(4274, 4275, 4276)) p.tell("A third piece is missing.")
            else {
                for (i in 4274..4276) p.take(i)
                p.give(4277)
                true
            }
        }
        on.item(4277, opt = "read") { p, _ -> openInterface(p, 8); true }
        on.item(4277, opt = "follow") { p, _ ->
            if (!p.near(3800, 3548, 26)) p.tell("Start west of the statue on Dragontooth Island.")
            else scene(p) {
                val d = ask("North", "East", "South", "West", speak = false) - 1
                val steps = input("How many steps?", true).toString().toIntOrNull() ?: return@scene
                if (steps in 1..30 && p.near(3800, 3548, 26))
                    forceWalk(p, p.location.transform(ids(0,1,0,-1)[d] * steps, ids(1,0,-1,0)[d] * steps, 0), "smart")
            }
        }
        on.item(952, opt = "dig") { p, _ ->
            if (!collecting(p) || !p.near(3803, 3530, 0) || !p.holds(4277)) false
            else {
                animate(p, 830)
                grant(p, 4248)
                true
            }
        }
    }

    private fun cabin(p: Player): Boolean {
        if (!p.holds(4273)) return p.tell("The captain kept this one locked.")
        return scrap(p, 4274)
    }

    private fun scrap(p: Player, id: Int): Boolean {
        if (!p.owns(4277)) grant(p, id)
        return true
    }

    private fun temple(on: Hooks) {
        // The zone charges before ordinary listeners. Schedule our own approach for this gate only.
        InteractionListeners.instantClasses.add(javaClass.name)
        InteractionListeners.add(5259, IntType.SCENERY.ordinal, arrayOf("pass", "pay-toll(2-ecto)")) { p, o ->
            if (!p.locks.isMovementLocked) p.pulseManager.run(object : MovementPulse(p, o) {
                override fun pulse(): Boolean {
                    val north = o.location.x == 3659
                    val inside = if (north) p.location.y < 3508 else p.location.x > 3652
                    if (!inside && at(p) < 90 && !p.questRepository.isComplete(quest) && !p.take(4278, 2))
                        return p.tell("Entry costs two ecto-tokens.")
                    if (north) p.go(3659, if (inside) 3509 else 3506)
                    else p.go(if (inside) 3651 else 3654, 3485)
                    return true
                }
            })
            true
        }
        on.obj(5244, opt = "open") { p, o ->
            when (o.location) {
                at(3461, 3555) -> p.go(3461, if (p.location.y >= 3556) 3554 else 3557)
                at(3670, 3497) -> p.go(if (p.location.x > 3670) 3669 else 3671, 3497)
                at(3615, 3543, 1) -> p.go(if (p.location.x > 3615) 3614 else 3616, 3543, 1)
                at(3656, 3514, 1) -> return@obj vault(p)
                else -> return@obj false
            }
            true
        }
        on.useOnObj(ids(4272), ids(5244)) { p, _, o -> o.location == at(3656, 3514, 1) && vault(p) }
        on.obj(37454, opt = "climb-up") { p, _ -> climb(p, 3665, 3521, 1, true) }
        on.obj(5281, opt = "climb-down") { p, _ -> climb(p, 3665, 3518, 0) }
        on.obj(5278, 5279, opt = "open|search") { p, o ->
            if (!collecting(p) || !has(p, "vault")) false
            else {
                if (o.id == 5278) swapFor(o, 5279, 30)
                else grant(p, 4247)
                true
            }
        }
        on.useOnNpc(ids(4283), ids(1684)) { p, _, _ -> petition(p) }
        on.npc(1684) { p, n ->
            when {
                !understands(p) -> false
                at(p) == 10 -> talk(p, n) {
                    me("The dead want to leave. Will you let them?")
                    to(p, 20)
                    npc("And who will keep my fountain running? You? Be gone.")
                }
                collecting(p) && (p.holds(4283) || has(p, "burnt")) -> petition(p)
                at(p) == 80 && p.wearing(4250) -> talk(p, n) {
                    npc("That light! Speak, and I must obey.")
                    while (true) when (ask("Give every spirit the choice to leave.", "Tell me a joke.", "Act like a chicken.")) {
                        1 -> break
                        2 -> npc("What do you call a haunted ship with no crew? A skeleton staff shortage.")
                        3 -> npc("Cluck. I hope the disciples missed that.")
                    }
                    p.equipment.replace(Item(552), p.equipment.getSlot(Item(4250)))
                    to(p, 90)
                    npc("So be it. The gates will take no more toll from you.")
                }
                else -> false
            }
        }
    }

    private fun vault(p: Player): Boolean {
        if (p.location.x >= 3656) p.go(3655, 3514, 1)
        else {
            if (!has(p, "vault") && !p.take(4272)) return p.tell("There's a bone-shaped keyhole.")
            flag(p, "vault", 1)
            p.go(3657, 3514, 1)
        }
        return true
    }

    private fun petition(p: Player): Boolean {
        if (!collecting(p) || !understands(p)) return false
        if (!has(p, "burnt")) {
            if (flag(p, "names") < 10 || !p.swap(4283, 592)) return p.tell("You need ten signatures.")
            flag(p, "burnt", 1)
        }
        if (!p.owns(4272) && !has(p, "vault")) drop(p, 4272, p.location.x, p.location.y)
        return p.tell("Necrovarus burns the list. Something rattles on the floor.")
    }

    private fun port(on: Hooks) {
        place(1705, 3790, 3559)
        on.npc(1704) { p, n ->
            understands(p) && talk(p, n) {
                npc("Dragontooth Island? Twenty-five tokens, return included.")
                val choices = mutableListOf("Take me there.", "I'll stay here.")
                if (p.wearing(6465)) choices.add("Ten ought to cover it. (Charm)")
                val choice = ask(*choices.toTypedArray())
                if (choice != 2) {
                    if (p.take(4278, if (choice == 3) 10 else 25)) p.go(3791, 3559)
                    else npc("Come back with the fare.")
                }
            }
        }
        on.npc(1705) { p, _ -> p.go(3702, 3487); true }
        on.npc(1688) { p, n ->
            collecting(p) && !p.owns(4249) && talk(p, n) {
                when {
                    p.swap(4236, 4249) -> npc("His own signature! Here, this volume will help you read the eastern script.")
                    has(p, "manual") -> grant(p, 4249)
                    else -> {
                        npc("My translation manual for an oak longbow signed by Robin. He's at the inn.")
                        if (ask("I'll fetch one.", "Too dear for me.") == 1) flag(p, "deal", 1)
                    }
                }
                if (p.holds(4249)) flag(p, "manual", 1)
            }
        }
        InterfaceListeners.add(9) { p, _, _, button, _, _ ->
            val game = p.getAttribute<Round?>("ghosts:round")
            if (game != null && p.interfaceManager.opened?.id == 9 && button in ids(33, 35))
                game.play(p, button == 35)
            true
        }
        on.npc(1694) { p, n ->
            collecting(p) && has(p, "deal") && !has(p, "manual") && !p.owns(4236) && talk(p, n) {
                if (!p.holds(845)) npc("Bring an oak longbow if you want it signed.")
                else {
                    if (flag(p, "wins") >= 4) sign(p)
                    else if (!p.holds(995, 25)) npc("You need 25 coins to play.")
                    else {
                        npc("Rune-Draw! High score wins. Death loses. Your stake is 25 coins.")
                        p.setAttribute("ghosts:round", Round())
                        openInterface(p, 9)
                        setInterfaceText(p, "0", 9, 6)
                        setInterfaceText(p, "0", 9, 7)
                    }
                }
            }
        }
        on.npc(1700) { p, n ->
            collecting(p) && understands(p) && !p.owns(4284) && !p.owns(4285) && talk(p, n) {
                when (ask("A pint, please.", "Heard any rumours?", "Why so many ghosts?", "Any work going?", "Goodbye.")) {
                    1 -> npc("The taps are dry. So are the customers.")
                    2 -> npc("Robin's better with a bow than a bet.")
                    3 -> npc("The fountain holds us here.")
                    4 -> if (ask("I'll take the job.", "Perhaps later.", title = "Deliver a clean sheet to Robin?") == 1) grant(p, 4284)
                }
            }
        }
        on.useOnItem(4286, 4284) { p, _, _ ->
            if (p.swap(4284, 4285)) p.swap(4286, 1925)
            true
        }
        on.npc(1685) { p, n ->
            collecting(p) && understands(p) && !has(p, "burnt") && talk(p, n) {
                if (p.holds(4283)) npc(if (flag(p, "names") == 10) "Take that to Necrovarus!" else "Wear a slimy sheet and ask around.")
                else if (ask("I'll help the protest.", "Leave me out of it.") == 1) {
                    grant(p, 4283)
                    npc("Get ten names. Dress like one of us or they'll be too afraid to sign.")
                }
            }
        }
        on.item(4283, opt = "count") { p, _ -> p.tell("Signatures collected: ${flag(p, "names")}/10.") }
        on.npc(1697) { p, n ->
            collecting(p) && p.holds(4283) && understands(p) && talk(p, n) {
                when {
                    !p.wearing(4285) -> npc("You look rather alive to me.")
                    flag(p, "names") >= 10 -> npc("There's nowhere left to write.")
                    p.getAttribute<Int>("ghosts:last", -1) == n.index -> npc("Try my neighbours first.")
                    else -> {
                        p.setAttribute("ghosts:last", n.index)
                        when ((1..6).random()) {
                            1 -> return@talk npc("I daren't. My brother works at the temple.")
                            2 -> {
                                if (ask("I'll pay.", "I'll ask elsewhere.", title = "One token for my signature?") != 1) return@talk
                                if (!p.take(4278)) return@talk npc("Your pockets are as empty as mine.")
                            }
                        }
                        flag(p, "names", flag(p, "names") + 1)
                        npc("I'll sign for my household. Mind the ink.")
                    }
                }
            }
        }
    }

    private fun sign(p: Player) {
        if (p.swap(845, 4236)) p.msg("Robin signs your bow to settle his hundred-coin debt.")
    }

    private class Round {
        // Index zero is death. The other indices are the point values.
        val runes = ids(560, 556, 558, 555, 557, 554, 559, 564, 562, 561)
        val bag = (0..9).shuffled().toMutableList()
        var you = 0
        var robin = 0

        fun play(p: Player, hold: Boolean) {
            if (!hold) {
                val draw = bag.removeAt(0)
                if (draw == 0) return finish(p, false)
                p.msg("You draw a ${getItemName(runes[draw])}.")
                you += draw
                setInterfaceText(p, "$you", 9, 6)
            }
            do {
                if (hold && robin >= you) return finish(p, false)
                val draw = bag.removeAt(0)
                if (draw == 0) return finish(p, true)
                p.msg("Robin draws a ${getItemName(runes[draw])}.")
                robin += draw
                setInterfaceText(p, "$robin", 9, 7)
            } while (hold)
        }

        private fun finish(p: Player, won: Boolean) {
            p.removeAttribute("ghosts:round")
            closeInterface(p)
            if (won) {
                val wins = flag(p, "wins") + 1
                flag(p, "wins", wins)
                p.msg("Robin draws death. He now owes you ${wins * 25} coins.")
                if (wins >= 4) sign(p)
            } else {
                p.take(995, 25)
                p.msg("Robin takes your 25 coins.")
            }
        }
    }
}
