package local.quests.content

import content.data.Quests
import core.game.interaction.InterfaceListeners
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object ThroneOfMiscellania : LwQuest(Quests.THRONE_OF_MISCELLANIA, 1, 121) {
    override val key = "throne"
    override val start = "Take the ship from Rellekka and visit King Vargas upstairs in the western castle on Miscellania."
    override val log = listOf(
        10 to "Vargas needs a regent. I should ask Queen Sigrid in Etceteria about peace.",
        20 to "Sigrid wants independence recognised. I must tell Vargas.",
        30 to "Vargas objects to the anthem. I should tell Sigrid.",
        40 to "I need a new anthem. Prince Brand lives south of the throne room.",
        50 to "Ghrim can help improve Brand's anthem.",
        60 to "I should bring the revised anthem to Sigrid.",
        70 to "Vargas must sign the treaty.",
        80 to "Derrik in the north can forge a giant nib from iron. Fit it to ordinary logs and return to Vargas.",
        90 to "Peace is settled. Once engaged and popular I must speak to Vargas.",
        100 to "I govern Miscellania with Advisor Ghrim.")

    private const val BRAND = 1371
    private const val ASTRID = 1372
    private const val DRAFT = 3894
    private const val SONG = 3895
    private const val TREATY = 3896
    private const val NIB = 3897
    private const val PEN = 3898
    private fun heir(p: Player) = if (p.appearance.isMale) ASTRID else BRAND
    private fun support(p: Player) = 250 + flag(p, "work")
    private fun ready(p: Player) = at(p) == 90 && has(p, "engaged") && support(p) >= 750
    override fun extra(p: Player) = if (!begun(p)) emptyList() else listOf(
        if (has(p, "engaged")) "We are engaged." else "I should court " +
            if (heir(p) == ASTRID) "Astrid in the north room." else "Brand in the south room.",
        "Approval is ${support(p) / 10}%. I need 75%. Ghrim can advise me.")

    override fun reward(r: Reward) {
        flag(r.p, "coffer", 10000)
        r.icon(3901)
        r.text("Management of Miscellania")
        r.text("10,000 coins in the royal coffers")
    }

    override fun hooks(on: Hooks) {
        place(BRAND, 2502, 3853, 1)
        place(ASTRID, 2502, 3867, 1)
        doors(on)
        court(on)
        work(on)
        on.npc(1373) { p, n -> !done(p) && talk(p, n) {
            val initial = at(p)
            when (initial) {
                0 -> if (checkStart(p)) {
                    npc("I used to seal orders with my thumb. Since the curse, my thumb covers the whole order. Will you rule in my stead?")
                    if (ask("I'll take the job.", "Keep the seal for now.") == 1) {
                        to(p, 10)
                        npc("Then settle our quarrel with Etceteria, marry into my family and earn my people's trust. Consult Ghrim.")
                    }
                }
                20 -> {
                    me("Sigrid wants you to recognise her kingdom.")
                    to(p, 30)
                    npc("Gladly, once their anthem stops calling my mother a beached whale.")
                }
                70 -> if (p.holds(TREATY)) {
                    to(p, 80)
                    npc("There goes another quill. Ask Derrik for an iron nib big enough to fit a log. Keep the treaty dry.")
                } else npc("Ask Sigrid for another copy.")
                80 -> when {
                    !p.holds(TREATY) -> npc("Fetch a fresh copy from Sigrid.")
                    !p.holds(PEN) -> npc("Fit Derrik's nib to a log for me.")
                    else -> {
                        p.take(PEN)
                        p.take(TREATY)
                        to(p, 90)
                        npc("Signed! Tell the watch to let the eastern boats land.")
                    }
                }
            }
            if (ready(p)) {
                npc("Ten islanders volunteered for your first work party. That's nine more than I got. The seal is yours!")
                complete(p)
            } else if (at(p) == 90) {
                npc(if (!has(p, "engaged")) "Have you asked for a hand in marriage yet?" else "Help our workers until three in four support you.")
            } else if (at(p) == initial && initial in listOf(10, 30, 40, 50, 60)) npc("Ghrim has the details of our dispute.")
        } }
        on.npc(1359) { p, n -> begun(p) && talk(p, n) {
            when (at(p)) {
                10 -> {
                    to(p, 20)
                    npc("Last winter Vargas sent me a tax bill. Tell him Etceteria is a sovereign kingdom!")
                }
                30 -> {
                    to(p, 40)
                    npc("That verse survived four wars. Find a bard who can replace the whole anthem and I'll retire it.")
                }
                60 -> if (p.swap(SONG, TREATY)) {
                    to(p, 70)
                    npc("Even the fishermen can sing that. Take my treaty to Vargas for his signature.")
                } else npc("I still need a song. Ask Brand for a copy.")
                70, 80 -> if (!p.owns(TREATY) && p.room()) {
                    p.give(TREATY)
                    npc("Here is a duplicate. Mind the wax.")
                } else npc("Vargas must sign the treaty.")
                else -> npc("The next move belongs to the western court.")
            }
        } }
        on.npc(1375) { p, n -> (begun(p) || done(p)) && talk(p, n) {
            if (done(p)) return@talk manage()
            val issues = mutableListOf<String>()
            issues += "What does a regent do?"
            if (at(p) == 60 && p.holds(SONG)) issues[0] = "Is the anthem ready?"
            if (at(p) < 90) issues += "How can I settle the border dispute?"
            if (!has(p, "engaged")) issues += "How do I win a royal heart?"
            issues += "How popular am I?"
            issues += "I'll be going."
            if (has(p, "engaged") && at(p) < 90) issues.removeAt(0)
            val choice = ask(*issues.toTypedArray())
            when {
                choice == issues.size -> return@talk
                choice == issues.size - 1 -> npc("Approval stands at ${support(p) / 10}%. Mine coal, cut maples, rake crops or fish for our people.")
                at(p) < 90 && choice == (if (has(p, "engaged")) 1 else 2) -> if (at(p) in 50..60 && p.swap(DRAFT, SONG)) {
                    to(p, 60)
                    npc("I've cut the seventeen verses about herring. Take this to the queen.")
                } else npc(log.last { it.first <= at(p) }.second)
                choice == 1 -> npc(if (p.holds(SONG)) "Yes. Take it to Sigrid." else "You will pay our workers and decide what they gather.")
                else -> npc("Listen first. Astrid likes dancing and archery. Brand likes applause and cake. Both love flowers. Blow a kiss before offering a ring.")
            }
        } }
        on.npc(1376) { p, n -> at(p) == 80 && talk(p, n) {
            when (ask("May I work at the anvil?", "Can you forge a nib fit for a giant?", "Never mind.")) {
                1 -> npc("Of course. Leave the tongs where you found them.")
                2 -> when {
                    p.owns(NIB) || p.owns(PEN) -> npc("You have my work already.")
                    p.swap(2351, NIB) -> npc("There. Drive the spike into the end of a log.")
                    else -> npc("Bring one iron bar.")
                }
            }
        } }
        on.useOnItem(NIB, 1511) { p, _, _ ->
            at(p) == 80 && p.holdsAll(NIB, 1511) && p.take(NIB) && p.swap(1511, PEN) &&
                p.shows(PEN, "The log splits just enough to hold the nib.")
        }
    }

    // Three conversations per round, separated by gifts and gestures.
    private class Exchange(val line: String, val best: Int, vararg val answers: String)
    private val astrid = listOf(
        Exchange("I practise with a bow before breakfast.", 2, "At that hour?", "I'd love to see you shoot.", "Try a sling."),
        Exchange("What does a bow eat? String beans!", 3, "Bows don't eat.", "I know that one.", "Ha! I'm stealing that one!"),
        Exchange("Has Ghrim been looking after you?", 2, "He's rather dry.", "He's saved me several blunders.", "We've hardly spoken."),
        Exchange("We could hold a midsummer tournament.", 2, "Too much work.", "I'll put up a prize.", "It might rain."),
        Exchange("A seal once stole my quiver.", 3, "Ha! A likely tale.", "Serves you right.", "How did you get it back?"),
        Exchange("I could live on smoked haddock.", 1, "Save a plate for me.", "I prefer beef.", "Think of the smell."),
        Exchange("How do you like my island?", 1, "I could put down roots here.", "It's rather dull.", "It's tiny."),
        Exchange("My brother wants to be a bard.", 1, "His voice is magnificent.", "Has he tried fishing?", "Hide the lute."),
        Exchange("I scarcely get to travel.", 3, "You're lucky.", "Just take a boat.", "The court keeps you busy."))
    private val brand = listOf(
        Exchange("One gull, one sail, one empty chair. I set a place for you each tide and leave the candle there.", 2, "Where's the ship?", "My heart's still racing.", "Is that all?"),
        Exchange("Nobody understands my poems.", 2, "Neither do I.", "I know exactly what you mean.", "Try shorter words."),
        Exchange("Do you think I could be a bard?", 2, "I've heard worse.", "You already are one.", "Stick to ruling."),
        Exchange("I write at dawn.", 1, "It puts light in your verse.", "How odd.", "Sleep is better."),
        Exchange("Our hero rowed for seven winters. At last he spied the lantern on his own front step.", 1, "Tell me about his welcome.", "Seven?", "That's a long saga."),
        Exchange("The sea deserves its own song.", 1, "I'll sing the chorus.", "Perhaps.", "It's noisy enough."),
        Exchange("I wrote a duet for us.", 3, "I sing alone.", "I'm busy.", "What a tender gift."),
        Exchange("Do you write verse?", 2, "Far better than yours.", "I wish I had your gift.", "Poetry bores me."),
        Exchange("Will you stay for the encore?", 1, "For as long as you sing.", "Only a minute.", "I've heard enough."))
    private fun court(on: Hooks) {
        on.npc(BRAND, ASTRID) { p, n ->
            if (!begun(p)) return@npc false
            if (n.id == BRAND && at(p) in 40..60 && !p.owns(DRAFT) && !p.owns(SONG))
                return@npc talk(p, n) {
                    if (p.room()) {
                        p.give(DRAFT)
                        to(p, 50)
                        npc("An anthem? Take this one. The fiddler will need a ladder for the high notes.")
                    }
                }
            if (n.id != heir(p) || has(p, "engaged")) return@npc false
            talk(p, n) {
                val a = n.id == ASTRID
                val s = flag(p, "heart")
                val index = when (s) {
                    in 0..2 -> s
                    in 5..7 -> s - 2
                    in 9..11 -> s - 3
                    else -> -1
                }
                if (index < 0) return@talk npc(when (s) {
                    3 -> if (a) "That vase looks lonely." else "How about a round of applause?"
                    4 -> if (a) "Show me a dance from home." else "I love fresh flowers."
                    8 -> if (a) "My bow snapped yesterday." else "I'd love a whole cake."
                    12 -> "Come closer, darling."
                    else -> "I wonder what size ring would fit me?"
                })
                val exchange = (if (a) astrid else brand)[index]
                npc(exchange.line)
                if (ask(*exchange.answers) == exchange.best) flag(p, "heart", s + 1)
                else npc("Perhaps another time.")
            }
        }
        val flowers = (2460..2476 step 2).toList()
        val bows = (839..861 step 2).toList()
        val rings = (1635..1645 step 2).toList() + (2550..2572 step 2).toList() + 6575
        val cakes = (1891..1901 step 2).toList()
        on.useOnNpc((flowers + bows + rings + cakes).toIntArray(), ids(BRAND, ASTRID)) { p, i, n ->
            if (!begun(p) || heir(p) != n.id || has(p, "engaged")) return@useOnNpc false
            val a = n.id == ASTRID
            val s = flag(p, "heart")
            val valid = when (s) {
                (if (a) 3 else 4) -> i.id in flowers
                8 -> if (a) i.id in bows else i.id in cakes
                13 -> i.id in rings
                else -> false
            }
            talk(p, n) {
                if (!valid) return@talk npc("Let's get to know one another a little better first.")
                if (ask("Give it as a gift.", "Keep it.", speak = false) == 1 && p.take(i.id)) {
                    flag(p, "heart", s + 1)
                    if (s == 13) {
                        flag(p, "engaged", n.id)
                        me("Will you marry me?")
                        npc("Yes! Let's tell Father before the servants do.")
                    } else npc("Oh, you remembered!")
                }
            }
        }
        for (id in ids(9, 14, 19, 22)) {
            val old = InterfaceListeners.get(464, id) ?: InterfaceListeners.get(464) ?: continue
            InterfaceListeners.add(464, id) { p, c, op, b, slot, item ->
                val free = !p.locks.isLocked("emote")
                val result = old(p, c, op, b, slot, item)
                val a = heir(p) == ASTRID
                val s = flag(p, "heart")
                if (free && p.locks.isLocked("emote") && begun(p) && p.location.z == 1 &&
                    p.location.x in 2499..2504 && (if (a) p.location.y in 3866..3871 else p.location.y in 3849..3854) &&
                    (s == 12 && b == 19 || a && s == 4 && b == 14 || !a && s == 3 && b in ids(9, 22))) {
                    flag(p, "heart", s + 1)
                    p.msg("You catch a delighted smile.")
                }
                result
            }
        }
    }

    private fun work(on: Hooks) {
        fun help(p: Player, skill: Int, level: Int, tool: Boolean, amount: Int): Boolean {
            if (!begun(p) && !done(p)) return false
            if (p.level(skill) < level || !tool) return p.tell("You need level $level ${Skills.SKILL_NAME[skill]} and the right tool.")
            flag(p, "work", minOf(750, flag(p, "work") + amount))
            p.msg("You contribute to the island stores. Approval is now ${support(p) / 10}%.")
            return true
        }
        on.obj(29215, 29216, 29217, opt = "mine") { p, o ->
            o.location.x in 2526..2529 && o.location.y in 3890..3895 &&
                help(p, Skills.MINING, 30, pickaxe(p) != null, 8)
        }
        on.obj(1307, 4674, opt = "chop down") { p, o ->
            o.location.x in 2541..2555 && o.location.y in 3861..3876 &&
                help(p, Skills.WOODCUTTING, 45, hatchet(p) != null, 6)
        }
        on.npc(1378) { p, n -> begun(p) && talk(p, n) {
            npc("Fresh from the garden. Fifteen coins for a bunch.")
            if (ask("I'll buy some.", "Just looking.") == 1) {
                if (!p.holds(995, 15)) npc("Count those coins again.")
                else if ((p.inventory.getAmount(995) == 15 || p.room()) && p.take(995, 15)) {
                    p.give(2460)
                    flag(p, "work", minOf(750, flag(p, "work") + 4))
                    npc("I'll put the money towards our winter stores.")
                }
            }
        } }
        on.npc(1399, opt = "cage") { p, _ -> help(p, Skills.FISHING, 40, p.holds(301), 8) }
        on.npc(1399, 1405, opt = "harpoon") { p, _ ->
            help(p, Skills.FISHING, 35, p.holds(311) || p.holds(10129) || p.wearing(10129), 8)
        }
        on.useOnObj(ids(5341), (15075..15084).toList().toIntArray()) { p, _, _ ->
            help(p, Skills.FARMING, 10, p.holds(5341), 1)
        }
    }

    private fun doors(on: Hooks) {
        on.reach(4672) { p, o ->
            val y = if (o.location.y == 3857) 3856 else 3863
            at(2506, if (p.location.y <= y) y else y + 1, 1)
        }
        on.obj(4672, opt = "open") { p, o ->
            val y = if (o.location.y == 3857) 3856 else 3863
            val dest = if (p.location.y <= y) y + 1 else y
            scene(p) {
                if (dest in 3857..3863 && !has(p, "admitted") && !Legacy.is_(p)) {
                    npc(1374, "The king asked for a hero. Whom shall I announce?")
                    if (!checkStart(p)) return@scene
                    me("A member of the Heroes' Guild.")
                    flag(p, "admitted", 1)
                    npc(1374, "Good. He wore a trench in the carpet waiting for you.")
                }
                p.go(2506, dest, 1)
            }
        }
    }

    private suspend fun Talk.manage() {
        val gold = flag(p, "coffer")
        npc("We hold $gold coins. Approval is ${support(p) / 10}%.")
        when (ask("Withdraw all.", "Deposit all up to 5 million.", "Assign workers.", "Collect supplies.", "Leave.")) {
            1 -> if (gold > 0 && (p.holds(995) || p.room()) && p.inventory.getAmount(995) <= Int.MAX_VALUE - gold) {
                flag(p, "coffer", 0)
                p.give(995, gold)
            }
            2 -> {
                val amount = minOf(5000000 - gold, p.inventory.getAmount(995))
                if (amount > 0 && p.take(995, amount)) {
                    flag(p, "coffer", gold + amount)
                    flag(p, "day", day())
                }
            }
            3 -> {
                val task = ask("Coal", "Maple logs", "Flax", "Fish", "Herbs", speak = false)
                flag(p, "job", task)
                flag(p, "day", day())
                npc("All ten will start today. Come back tomorrow.")
            }
            4 -> {
                val task = flag(p, "job")
                if (task == 0) return npc("Choose a job first.")
                val days = day() - flag(p, "day")
                if (days <= 0) return npc("Today's shift is still under way.")
                val cost = ids(0, 92, 56, 40, 56, 826)[task]
                var left = gold
                var units = 0
                repeat(days) {
                    val pay = minOf(50000, left / 10)
                    units += pay * support(p) / 1000 / cost
                    left -= pay
                }
                if (units == 0) return npc("We need more wages.")
                if (p.room()) {
                    flag(p, "coffer", left)
                    flag(p, "day", day())
                    p.give(ids(0, 454, 1518, 1780, 378, 200)[task], units)
                }
            }
        }
    }

    private fun day() = (System.currentTimeMillis() / 86400000L).toInt()
}
