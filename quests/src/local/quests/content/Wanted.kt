package local.quests.content

import content.data.Quests
import core.api.*
import core.game.event.EventHook
import core.game.event.NPCKillEvent
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object Wanted : LwQuest(Quests.WANTED, 1, 129) {
    override val key = "wanted"
    override val start = "Ask !!Sir Tiffy Cashien?? in Falador Park for a job."
    override val log = listOf(
        10 to "Ask !!Sir Amik Varze?? upstairs in the west tower of Falador Castle for a commission.",
        15 to "Report Sir Amik's offer to !!Sir Tiffy??.",
        20 to "Return to !!Sir Amik??. An emergency could earn me a deputy's commission.",
        25 to "Collect a !!Commorb?? from Tiffy for 10,000 coins or a law rune, enchanted gem and molten glass.",
        30 to "Use !!Contact?? on my Commorb to speak to Savant.",
        35 to "Question !!Lord Daquarius?? in the southwest of the Black Knights' base in Taverley Dungeon.",
        40 to "Defeat a Black Knight in the base to make Daquarius talk.",
        45 to "Question Daquarius again about the fur.",
        50 to "Ask the !!Mage of Zamorak?? at Varrock's chaos altar. If absent, meet him north of Edgeville in the Wilderness first.",
        55 to "Bring the mage twenty loose rune essence or twenty loose pure essence.",
        60 to "Contact Savant in !!Canifis?? near the bank.",
        61 to "Scan near Canifis bank, then follow the objects caught in the spell.",
        67 to "Use a wizard's teleport to the !!rune essence mine?? with my orb.",
        70 to "Bring Solus's hat to !!Sir Amik??. Savant can recover lost evidence by Contact.",
        100 to "I stopped Solus Dellagar. Sir Vyvin now deals with my equipment requests.")

    private const val ORB = 6635
    private const val HAT = 6636
    private const val SAVANT = 2748
    private const val SOLUS = 2747
    private const val LORD = 200
    private const val MINE = 11595

    override fun reward(r: Reward) {
        r.icon(HAT)
        r.xp(Skills.SLAYER, 5000)
        r.text("White Knight armoury access")
        flag(r.p, "rank", 100)
    }

    // Return to the NPC's own dialogue for unrelated business.
    private fun Talk.normal() { openDialogue(p, n!!.id, n) }

    override fun hooks(on: Hooks) {
        place(LORD, 2891, 9680)
        on.npc(2290) { p, n -> if (done(p) || !begun(p) && !canStart(p)) false else tiffy(p, n) }
        on.npc(608) { p, n ->
            if (at(p) !in listOf(10, 15, 20, 70)) false else amik(p, n)
        }
        on.npc(LORD) { p, n ->
            if (at(p) !in 35..45) false else talk(p, n) {
                when {
                    !p.holds(ORB) -> me("I'd better let Savant listen in. Where's my orb?")
                    at(p) == 35 -> {
                        me("Who paid for Dellagar's passage out of here?")
                        npc("I sign the pay sheets for every man in this hall. Your name isn't on them.")
                        to(p, 40)
                        npc(SAVANT, "He knows every man by name. Take one down and see what that loyalty buys.")
                    }
                    at(p) == 40 && !has(p, "yield") -> npc("You won't get a word out of me.")
                    at(p) == 40 -> surrender(p)
                    else -> {
                        me("A fur market, then? Bearskins?")
                        npc("No bears. The fur walked in on two legs and ordered supper.")
                        to(p, 50)
                        npc(SAVANT, "Let's get a bearing from the Zamorakian at the chaos altar in southeast Varrock.")
                    }
                }
            }
        }
        on.npc(2260, 2261) { p, n ->
            if (at(p) !in 50..55 || !p.holds(ORB)) false else talk(p, n) {
                if (ask("I'm tracing Dellagar.", "I have other business.") == 2) normal()
                else if (at(p) == 50) {
                    to(p, 55)
                    npc("My sight has a price. Twenty pieces of essence, all of one kind. Keep the bank out of it.")
                } else if (p.take(1436, 20) || p.take(7936, 20)) {
                    to(p, 60)
                    watch(p)
                    npc("His trail cuts due east through the Salve. Whatever he's running from, it's on this bank.")
                    npc(SAVANT, "Fur, two legs, east of the river. Better get to Canifis.")
                } else npc("I count by weight. Bring all twenty together.")
            }
        }
        on.item(ORB, opt = "destroy") { p, _ ->
            if (!begun(p)) false else scene(p) {
                say("Tiffy can issue a replacement if you break the glass.")
                if (ask("Break the orb.", "Keep it.", speak = false) == 1) p.take(ORB)
            }
        }
        on.item(ORB, opt = "contact") { p, _ -> if (!begun(p)) false else contact(p) }
        on.item(ORB, opt = "playback") { p, _ -> if (!begun(p)) false else records(p) }
        on.item(ORB, opt = "scan") { p, _ -> if (!begun(p)) false else scan(p) }
        on.npc(605) { p, n -> if (getStage(p) < 100) false else armoury(p, n) }
    }

    private fun tiffy(p: Player, n: NPC) = talk(p, n) {
        if (!begun(p)) {
            if (ask("Any field work going?", "Explain the Gaze.", "Armour, please.", "Change my return point.", "Cheerio.") != 1)
                return@talk normal()
            npc("A small oversight. We've admitted you to a secret order whose public branch has never heard of you. Care to put it right?")
            if (ask("Count me in.", "Some other time.") != 1 || !checkStart(p)) return@talk
            to(p, 10)
        }
        if (ask("About Wanted!", "I'd like some armour.", "Change my return point.") != 1) return@talk normal()
        when (at(p)) {
            10 -> {
                npc("Sir Amik can make you a White Knight. Ask for a deputy's commission. Squires spend years polishing the same boot.")
                when (ask("What good is a commission?", "Must I resign?", "Where do I go?")) {
                    1 -> npc("It gives you the authority to act for us without the years of service.")
                    2 -> npc("Only if you take too long over this.")
                    3 -> npc("Two flights up the west tower in Falador Castle.")
                }
            }
            15, 20 -> {
                if (has(p, "squire")) npc("A squire? I'll have the clerk take your name off the duty roster.")
                to(p, 20)
                npc("The alarm bell's gone. Amik needs a deputy now. Hurry back!")
            }
            25 -> {
                npc("Scout only. Savant will guide you through a Commorb.")
                if (ask("Buy one.", "Build one from my supplies.") == 1) {
                    if (ask("Pay 10,000 coins.", "Keep my coins.") != 1 ||
                        ask("Confirm the purchase.", "Cancel it.") != 1) return@talk
                    if ((amountInInventory(p, 995) != 10000 && !p.room()) || !p.take(995, 10000)) return@talk npc("I'll hold it until you have the money and room.")
                } else {
                    npc("A law rune for distance, an enchanted gem for speech and molten glass to hold the pair.")
                    if (ask("Use my supplies.", "Wait.") != 1) return@talk
                    if (!p.holdsAll(563, 4155, 1775)) return@talk npc("Come back with all three.")
                    p.take(563); p.take(4155); p.take(1775)
                }
                p.give(ORB)
                to(p, 30)
                item(ORB, "A voice inside the glass is counting down. Try Contact.")
            }
            else -> if (!p.owns(ORB) && p.room()) {
                p.give(ORB)
                item(ORB, "Tiffy hands you a spare receiver.")
            } else npc("Use Contact on your orb. Check your bank if it's missing.")
        }
    }

    private fun amik(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            10 -> {
                npc("I have a vacancy for a squire. Can you start today?")
                var answer: Int
                do {
                    answer = ask("What are the duties?", "I'll take the post.", "I'll pass for now.")
                    if (answer == 1) npc("Ten years of errands. Eleven if you ask too many questions.")
                } while (answer == 1)
                flag(p, "squire", if (answer == 2) 1 else 0)
                to(p, 15)
                if (answer == 2) npc("Fetch me an Asgarnian ale.")
                else npc("Deputies? Only in a crisis. Tell your sponsor we're enjoying a quiet week.")
            }
            15 -> if (has(p, "squire") && !has(p, "ale") && p.take(1905)) {
                flag(p, "ale", 1)
                npc("Excellent. You'll go far. The next inn is in Taverley.")
            } else normal()
            20 -> {
                npc("Dellagar is back. I need someone outside our ranks to hunt him.")
                while (true) when (ask("Who is Dellagar?", "What's in it for me?", "I'll do it.", "I'm busy.")) {
                    1 -> npc("A mage who once emptied a town in an afternoon. We still have the keys to all those houses.")
                    2 -> npc("Full powers as my deputy.")
                    3 -> {
                        to(p, 25)
                        npc("Then you have my seal. Report to Tiffy for orders.")
                        break
                    }
                    4 -> break
                }
            }
            70 -> if (!p.holds(HAT)) npc("Bring me his hat for the inquiry.")
            else {
                npc("I know that scorched brim. I'll enter you on the roll. See Vyvin for your kit.")
                if (p.take(HAT)) complete(p)
            }
        }
    }

    private suspend fun Talk.surrender(p: Player) {
        npc(LORD, "Stay your hand! He went where the streets are thick with fur.")
        to(p, 45)
        npc(SAVANT, "Fur? Ask him what kind.")
    }

    private val kills = object : EventHook<NPCKillEvent> {
        override fun process(entity: Entity, event: NPCKillEvent) {
            val p = entity as? Player ?: return
            val id = event.npc.id
            if (at(p) == 40 && id == 178 && event.npc.location.withinDistance(at(2906, 9692), 23) && p.holds(ORB)) {
                flag(p, "yield", 1)
                later(2) {
                    if (p.isActive && at(p) == 40 && p.near(2906, 9692, 26)) scene(p) { surrender(p) }
                }
            }
            if (getStage(p) >= 100) {
                val change = when (id) {
                    178, 179, 2698, 6189 -> 1
                    19, 1092, 3348, 3349, 3350 -> -1
                    else -> return
                }
                flag(p, "rank", maxOf(0, rank(p) + change))
                flag(p, "ranked", 1)
            }
        }
    }

    override fun onStage(p: Player, stage: Int) {
        if (stage == 40 || stage == 100) {
            p.unhook(kills)
            p.hook(Event.NPCKilled, kills)
        }
        if (stage == 67) watch(p)
    }

    override fun onLogin(p: Player) {
        if (at(p) == 40 || getStage(p) >= 100) p.hook(Event.NPCKilled, kills)
        if (at(p) == 60 || at(p) == 67) watch(p)
    }

    // Cover every essence teleporter without replacing its ordinary handler.
    private fun watch(p: Player) {
        val stage = at(p)
        later(3) {
            if (!p.isActive || at(p) != stage) return@later
            if (p.holds(ORB) && p.dialogueInterpreter.dialogue == null && !p.locks.isInteractionLocked) {
                if (stage == 60 && p.location.z == 0 && p.near(3496, 3490, 24)) {
                    scene(p) { briefing() }
                    return@later
                }
                if (stage == 67 && p.location.regionId == MINE && !p.fighting()) {
                    finale(p)
                    return@later
                }
            }
            watch(p)
        }
    }

    private suspend fun Talk.briefing() {
        npc(SAVANT, "Hold still. See the second shadow under that lamp? That's a slow teleport. His shadow hasn't caught up with him.")
        to(p, 61)
        npc(SAVANT, "Scan by the bank. I can fish something out of the far end. Work out where it came from and scan there.")
    }

    private fun contact(p: Player) = scene(p) {
        when (ask("My orders", "Who are you?", "Tell me about the order.", "Signing off.", speak = false)) {
            1 -> when {
                at(p) == 30 -> {
                    npc(SAVANT, "Savant here. Solus Dellagar is selling spells to both sides. I'll need two witnesses to fix his position.")
                    to(p, 35)
                    npc(SAVANT, "Find Daquarius in Taverley Dungeon, then the Zamorakian in Varrock. Keep me within earshot.")
                }
                at(p) == 60 && p.near(3496, 3490, 24) -> briefing()
                at(p) == 70 && !p.owns(HAT) && p.room() -> {
                    p.give(HAT)
                    item(HAT, "Savant retrieves the hat from the last trace.")
                }
                at(p) in 62..66 -> npc(SAVANT, "The last trace was ${target(p).hint}. Scan where it belongs.")
                else -> npc(SAVANT, log.last { it.first <= at(p) }.second.replace("!!", "").replace("??", ""))
            }
            2 -> npc(SAVANT, "I'm the one who has to listen when you put this thing in your pocket.")
            3 -> npc(SAVANT, "The Temple Knights look after the things that never make it into the court records.")
        }
    }

    private fun records(p: Player) = scene(p) {
        if (ask("Open this case", "Older cases", speak = false) == 2) return@scene say("The archive is empty.")
        when (ask("Dellagar", "First sighting", "Second sighting", "Other files", "Close", speak = false)) {
            1 -> npc(SAVANT, "Solus Dellagar. A specialist in mass destruction and disappearing before the dust settles.")
            2 -> npc(SAVANT, "A black cloak was seen leaving the Taverley base.")
            3 -> npc(SAVANT, "The same cloak was seen at Varrock's chaos altar.")
            4 -> when (ask("Daquarius", "Research mage", "Close", speak = false)) {
                1 -> npc(SAVANT, "Commander of the Black Knights. Fiercely protective of his men.")
                2 -> npc(SAVANT, "A student of the Abyss. Trades in rune essence.")
            }
        }
    }

    private data class Trace(val id: Int, val x: Int, val y: Int, val hint: String, val radius: Int = 8)
    private val clues = listOf(
        Trace(1963, 2921, 3160, "a plantation banana", 15),
        Trace(948, 2665, 3305, "a bear pelt from a market"),
        Trace(1891, 2665, 3306, "a cake from a market stall"),
        Trace(4067, 2442, 3089, "a Castle Wars ticket"),
        Trace(1021, 3190, 3357, "a champion's blue cape", 3),
        Trace(662, 2465, 3495, "a cream gnome hat"),
        Trace(4166, 3434, 3555, "earmuffs for hunting banshees", 15),
        Trace(4593, 3305, 3211, "a false beard from Ali's stall"),
        Trace(3759, 2661, 3646, "a Fremennik cloak", 23),
        Trace(4517, 3230, 9545, "giant frog legs", 7),
        Trace(288, 2957, 3506, "goblin mail", 15),
        Trace(1909, 2554, 3080, "a pint from the Dragon Inn", 5),
        Trace(1025, 2794, 3155, "a pirate's patch smelling of rum"),
        Trace(25, 2641, 3490, "a red vine worm", 14),
        Trace(5016, 3322, 9609, "a bone spear from the goblin mines"),
        Trace(579, 3108, 3158, "a blue wizard's hat", 4),
        Trace(1724, 2464, 3226, "a symbol from Scorpius's grave"),
        Trace(2524, 3081, 3248, "a toy horse from Diango"))
    private val bank = Trace(0, 3512, 3480, "Canifis bank", 12)

    // Stable per character, including after a restart or loss of a clue.
    private fun target(p: Player): Trace {
        if (at(p) == 61) return bank
        val route = clues.toMutableList()
        java.util.Collections.shuffle(route, java.util.Random(p.name.lowercase().hashCode().toLong()))
        return route[at(p) - 62]
    }

    private fun scan(p: Player): Boolean {
        if (at(p) == 60 && p.near(3496, 3490, 24)) return scene(p) { briefing() }
        if (at(p) == 67 && p.location.regionId == MINE && !p.fighting()) return finale(p)
        if (at(p) !in 61..66 || p.location.z != 0) return p.tell("The glass stays dark.")
        val spot = target(p)
        if (!p.near(spot.x, spot.y, spot.radius)) return p.tell("No trace here. The last lead was ${spot.hint}.")
        return scene(p) {
            val s = at(p)
            npc(SOLUS, when (s) {
                61 -> "Someone's been picking the seams of my spell."
                64 -> "Put your eye to the glass. Look closely at the flame."
                66 -> "I brought you some company. He's been looking for you since Taverley."
                else -> "Too late. You're speaking to an echo."
            })
            if (s != at(p) || !p.room()) return@scene
            to(p, s + 1)
            if (s == 66) {
                p.give(7937, 20)
                item(7937, "Twenty notes for pure essence flutter out of the glass. The mine!")
                if (!p.fighting()) Foe(2777, p.location, p, hp = 42, levels = 30).begin()
            } else {
                val next = target(p)
                p.give(next.id)
                if (s == 64) {
                    impact(p, p.skills.lifepoints * 9 / 10)
                    p.go(2966, 3349)
                    npc(SAVANT, "I pulled you back to Falador. Check your burns before going on.")
                }
                item(next.id, "Savant reels in ${next.hint}.")
            }
        }
    }

    private fun finale(p: Player) = scene(p) {
        say("A file of White Knights closes around Solus. A sheet of ice races along their shields. One by one the shields fall.")
        npc(SOLUS, "I saved enough for an army. I forgot to save enough for one more.")
        npc(SAVANT, "His reserves are gone. Finish it!")
        if (at(p) == 67 && !p.fighting()) {
            Foe(2780, p.location, p, hp = 12, levels = 5) {
                to(p, 70)
                if (p.room()) p.give(HAT) else p.msg("Contact Savant with space for the hat.")
                p.msg("Return to Sir Amik with Solus's hat.")
            }.begin()
        }
    }

    private val tiers = listOf(
        100 to ids(6615, 6625), 200 to ids(6591, 6605), 300 to ids(6621, 6627, 6631),
        500 to ids(6607, 6601, 6603), 800 to ids(6619, 6623, 6629, 6633, 6617),
        1300 to ids(6609, 6589, 6587, 6599, 6611, 6613))
    private val titles = listOf("Unranked", "Novice", "Peon", "Page", "Noble", "Adept", "Master")
    private fun rank(p: Player) = if (has(p, "ranked") || done(p)) flag(p, "rank") else 100
    override fun extra(p: Player) = when (at(p)) {
        100 -> listOf("White Knights: ${titles[tiers.count { rank(p) >= it.first }]} (${rank(p)})")
        in 62..66 -> listOf("My latest clue was ${target(p).hint}.")
        else -> emptyList()
    }

    private fun armoury(p: Player, n: NPC) = talk(p, n) {
        if (ask("White equipment", "Other business", speak = false) == 2) return@talk normal()
        val stock = tiers.filter { it.first <= rank(p) }.flatMap { it.second.toList() }
        if (stock.isEmpty()) return@talk npc("Earn back your standing by fighting Black Knights.")
        for (page in stock.chunked(4)) {
            val i = ask(*(page.map { getItemName(it) } + "Next page").toTypedArray(), speak = false)
            val id = page.getOrNull(i - 1) ?: continue
            val price = core.game.node.item.Item(id).definition.value
            if (ask("Pay $price coins.", "Leave it.") == 1 && p.room()) {
                if (price > 0 && p.take(995, price)) p.give(id) else npc("I need payment in full.")
            }
            break
        }
    }
}
