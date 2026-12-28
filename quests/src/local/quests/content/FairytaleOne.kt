package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object FairytaleOne : LwQuest(Quests.FAIRYTALE_I_GROWING_PAINS, 2, 56) {
    override val key = "fairy1"
    override val start = "I can start this quest by speaking to !!Martin the Master Gardener?? in the !!Draynor?? market."
    override val log = listOf(
        10 to "Crops are failing everywhere. I should ask !!five gardeners?? of the Group of Advanced Gardeners what they think is wrong.",
        20 to "I have five theories. I should take them to !!Martin??.",
        30 to "Fairies may look after the crops. I should ask in !!Zanaris??, which I can enter through the shed in Lumbridge Swamp with a dramen staff.",
        40 to "The Fairy Queen is ill. !!Fairy Nuff??, north of the bank in Zanaris, is looking after her.",
        50 to "I should take the list of symptoms to !!Zandar Horfyre?? at the top of the Dark Wizards' Tower, west of Falador.",
        60 to "Zandar says !!Malignius Mortifer??, near Port Sarim, may know how to fight a !!Tanglefoot??.",
        70 to "Malignius wants a !!skull?? from the grave behind the haunted manor north of Draynor. I'll need a spade.",
        80 to "Only enchanted secateurs can hurt a Tanglefoot. I should take secateurs and three offerings to the !!Nature Spirit?? in his grotto in Mort Myre.",
        90 to "I have magic secateurs. The Tanglefoot's lair is through the gap near the !!Cosmic Altar?? in Zanaris.",
        95 to "I killed the Tanglefoot and found the !!Queen's secateurs??. I should take them to the !!Fairy Godfather??.",
        100 to "The Fairy Godfather has the Queen's secateurs, and says that she will soon recover."
    )
    private const val MARTIN = 3299
    private const val NUFF = 3303
    private const val GODFATHER = 3304
    private const val LOUIE = 3305
    private const val ROCCO = 3306
    private const val ZANDAR = 3308
    private const val MALIGNIUS = 2713
    private const val SPIRIT = 1051
    private const val SKULL = 7408
    private const val MAGIC = 7409
    private const val QUEENS = 7410
    private const val LIST = 7411
    private const val SECATEURS = 5329
    private const val GHOSTSPEAK = 552
    private val gardeners = (2323..2327).toList() + (2330..2344)
    private val offerings = intArrayOf(239, 2974, 2972, 2970, 1462, 261, 259, 243, 247, 3138, 1633, 3000, 6034, 1532, 534, 1617, 5001,
        403, 407, 973, 25, 223, 3379, 1987, 1619, 3125, 2162, 231, 2120)

    private fun wanted(p: Player) = (0..2).map { offerings[flag(p, "want$it").coerceIn(1, offerings.size) - 1] }
    override fun extra(p: Player): List<String> = when (at(p)) {
        10 -> listOf("Gardeners asked: ${flag(p, "asked")} of 5.")
        80 -> listOf(if (p.owns(SECATEURS)) "I have secateurs." else "I need ordinary secateurs, which farming shops sell.") +
            wanted(p).map { "Offering: !!${getItemName(it)}??" + if (p.holds(it)) " (I have this)" else "" }
        else -> emptyList()
    }
    override fun reward(r: Reward) {
        r.xp(Skills.FARMING, 3500)
        r.xp(Skills.ATTACK, 2000)
        r.xp(Skills.MAGIC, 1000)
        r.text("Magic secateurs")
        r.icon(MAGIC)
    }
    private fun sync(p: Player) = setVarbit(p, 1803, minOf(90, at(p) / 10 * 10))
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) { later(3) { if (p.isActive) sync(p) }; if (lair(p)) p.location = at(2401, 4379) }

    private fun martin(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            0 -> {
                npc("Look at these! Yesterday they were cabbages. Now they're a sort of soup.")
                npc("It's the same all over. Harvests down, good plants rotting in good soil. Every gardener I know has the same story.")
                when (ask("Is there anything I can do to help?", "What's that banner you're standing under?", "Oh dear. Good luck with that.")) {
                    1 -> offer()
                    2 -> {
                        npc("That's the banner of the Group of Advanced Gardeners. The G.A.G.! We're the finest growers in the land, or we were until our land stopped growing.")
                        npc("I don't suppose you'd help us? There's a little money in the kitty.")
                        if (ask("I'd be glad to help.", "I'm not much of a gardener.") == 1) offer() else npc("Nor am I, on present evidence.")
                    }
                    3 -> npc("Thank you. I shall just have to keep at it alone.")
                }
            }
            10 -> {
                npc("Have you asked the other gardeners yet?")
                me("Not enough of them. I've heard from ${flag(p, "asked")}.")
                npc("Please hurry. I want five opinions, at least. By next week I may have nothing left to garden.")
            }
            20 -> {
                me("I've spoken to five of your members, and they've given me five different answers.")
                npc("That's gardeners for you. Well, let's have them.")
                me("The first one blames a shortage of rain.")
                npc("It can't be that. We water every patch by hand. Rain is for amateurs.")
                me("Insects?")
                npc("I spray for insects every week. I haven't seen a greenfly since spring, and neither have they.")
                me("One of them thinks it's adventurers, digging things up and planting whatever they please.")
                npc("Adventurers? No, no. I've nothing against them. They pay us to mind their crops. They're the best thing that ever happened to us.")
                me("Then there's the seasons. Late summers and early winters.")
                npc("I've noticed that too, but it's a week here and there. It wouldn't do all this. What was the last one?")
                me("Er... fairies.")
                npc("Fairies?")
                me("It seems they look after the weather and the seasons. If something is wrong with them...")
                npc("You know, my old gran used to leave a saucer out for them, and she grew marrows the size of a cow. How would one find a fairy?")
                npc("There was a band of adventurers in Lumbridge Swamp who were looking for a fairy city. If anybody can find it, it'll be somebody like you.")
                to(p, 30)
            }
            in 30..99 -> npc("Have you found any fairies? No? Try the swamp south of Lumbridge. I'll put out a saucer, just in case.")
            else -> npc("My cabbages are standing up again! I don't know what you did, but the marrows send their regards.")
        }
    }
    private suspend fun Talk.offer() {
        npc("Then ask around! There are members of the group at farming patches all over the world. Speak to five of them and find out what they think is causing this.")
        if (ask("Leave it to me.", "That sounds like a lot of walking.") == 1 && checkStart(p)) {
            to(p, 10)
            npc("Bless you. I'll stay here and comfort the turnips.")
        }
    }

    private fun gardener(p: Player, n: NPC): Boolean {
        if (at(p) != 10) return false
        return talk(p, n) {
            if (ask("Are you a member of the Group of Advanced Gardeners?", "I'd like to talk about farming.") == 2) return@talk usual(p, n)
            if (has(p, "met${n.id}")) return@talk npc("I am, and I've already told you all I know about it.")
            val i = flag(p, "asked")
            npc(listOf("I am, for all the good it does me. Half my crop is dead on its feet.", "A paid-up member! Though I've nothing to show for it this year.",
                "That's right. Have you come about the trouble?", "I am indeed. Is this about the harvest?", "I am. You've come to ask what's wrong, haven't you?")[i % 5])
            me("What do you think is causing it?")
            npc(listOf("Rain! There isn't enough of it. In my day it rained sideways from breakfast until supper.",
                "Insects, if you ask me. Little crawling ones. You can't see them, and that's how you know they're clever.",
                "I'll tell you what it is. It's adventurers! They dig up a good patch, put in one of those dreadful spiky things, and vanish for a month.",
                "Have you noticed the seasons? Summer turns up late and winter turns up early. The poor plants don't know whether to flower or shiver.",
                "You'll laugh. My grandfather always said that it's fairies who look after the weather and the seasons. If the crops are failing, I'd say something is amiss with the fairies.")[i % 5])
            if (i == 2) me("Those patches are for everybody, you know.")
            if (at(p) != 10 || has(p, "met${n.id}")) return@talk
            flag(p, "met${n.id}", 1)
            flag(p, "asked", i + 1)
            if (i + 1 >= 5) {
                to(p, 20)
                me("I think I'd better tell Martin what I've heard. Most of it, anyway.")
            } else p.msg("You have heard ${i + 1} of the 5 opinions that Martin asked for.")
        }
    }

    private fun godfather(p: Player, n: NPC) = talk(p, n) {
        if (at(p) in 90..99 && p.holds(QUEENS)) {
            me("The Tanglefoot is dead, and I've got these back.")
            npc("Well, well. You got her secateurs. I didn't figure you for the type.")
            npc("Give 'em here, kid. I'll see that they get to the healer. The Queen'll be on her feet in no time. You got my word on that, and my word is worth plenty.")
            if (p.take(QUEENS)) complete(p)
            return@talk
        }
        npc(if (done(p)) "It's the gardener. The family don't forget a favour, kid." else "You got some business here, kid?")
        while (true) when (ask("Who are you?", "Where's the Fairy Queen?", "What's going on here?", "Where's the throne?", "That's all, thanks.")) {
            1 -> npc("Me? I'm the Fairy Godfather. I'm looking after things. That ain't confusing, so quit looking confused.")
            2 -> {
                npc("She's taking a little nap. She had words with a Tanglefoot, over by the Cosmic Altar. It didn't agree with her.")
                npc("Fairy Nuff's taking care of her, north of the bank. You wanna help, go see her. And don't go making trouble. I got enough of that.")
                if (at(p) == 30) to(p, 40)
            }
            3 -> npc("Going on? Nothing's going on. It's a nice, quiet town. We like it that way. Don't we, boys?")
            4 -> npc("What throne? I got my chair right here. Hers must have gone out for repairs.")
            else -> return@talk
        }
    }

    private fun nuff(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            in 0..30 -> npc("I'm sorry, but I can't stop to talk. I have a very sick patient.")
            40 -> {
                npc("I'm sorry, but I can't stop to talk. I have a very sick patient.")
                me("The Godfather said I should come and see you. I want to help the Queen.")
                npc("He did? How unlike him. Well, I need all the help I can get. She has been asleep ever since the fight. Her life is coming undone, one thread at a time.")
                npc("I've put her under a spell that slows time down. That holds off the end, but it's no cure. I've written down everything I can see.")
                if (!p.room()) return@talk
                p.give(LIST)
                to(p, 50)
                item(LIST, "Fairy Nuff hands you a list of the Queen's symptoms.")
                npc("Take that to Zandar Horfyre, in the Dark Wizards' Tower west of Falador. He's not a nice man, but he understands this kind of magic, and he owes me his life.")
            }
            50 -> if (p.owns(LIST)) npc("Please take that list to Zandar. She hasn't much time.")
                else if (p.room()) { p.give(LIST); npc("You've lost it? It's lucky that I always keep a copy. Do hurry.") }
            in 60..94 -> npc("Zandar would only say that if he were sure. Please be careful. I can't look after two of you.")
            95 -> {
                me("I've killed the Tanglefoot, and here are the Queen's secateurs!")
                npc("Oh, you wonderful human! Take them to the Godfather. He's in charge now, and it ought to go through him.")
                npc("Do come back when the Queen is well. I know that she'll want to thank you.")
            }
            else -> npc("She's still asleep, poor thing. I'm sure it's only a matter of time, now.")
        }
    }

    private fun zandar(p: Player, n: NPC) = talk(p, n) {
        if (at(p) !in 50..60) return@talk npc(if (at(p) > 60) "Tell the healer that my debt is paid. Goodbye." else "How did you get in here? Get out, before I turn the stairs into something with teeth.")
        npc("How did you get in here? Get out, before I turn the stairs into something with teeth.")
        me("Fairy Nuff sent me.")
        npc("Nuff? Hm. I was dying in a ditch, once, and she would not let me. It was extremely irritating. Speak.")
        me("The Fairy Queen has fought a Tanglefoot, and she won't wake up.")
        if (at(p) == 60) return@talk npc("I told you. Ask Malignius Mortifer. He lurks near Port Sarim, with his apprentices.")
        if (!p.holds(LIST)) return@talk npc("I don't diagnose by rumour. Bring me a proper list of the symptoms.")
        npc("Give me that. Cold hands. Fading wings. Hm. She's lost nearly all of her life essence. In a fairy, that's magic and nothing else. The creature has it now.")
        me("How do I get it back?")
        npc("You'd have to kill the thing, and I've never tried. Malignius Mortifer may have. He's a necromancer, near Port Sarim. There is nothing so vile that he hasn't poked it with a stick.")
        if (p.take(LIST)) to(p, 60)
    }

    private fun malignius(p: Player, n: NPC): Boolean {
        if (at(p) !in 60..90) return false
        return talk(p, n) {
            if (at(p) == 70) {
                if (!p.holds(SKULL)) return@talk npc("Where is my skull? The grave behind the haunted manor, to the north-east. Dig, and be respectful. Or don't.")
                me("Here's your skull.")
                npc("Ahhh. Look at that jaw! He must have been a talker. I shall enjoy our conversations.")
                if (!p.take(SKULL)) return@talk
                if (!has(p, "want0")) offerings.indices.shuffled().take(3).forEachIndexed { i, v -> flag(p, "want$i", v + 1) }
                to(p, 80)
                killing()
                ritual()
                return@talk
            }
            when (ask("Who are you?", if (at(p) == 60) "I need to know how to fight a Tanglefoot." else "Tell me again about the Tanglefoot.")) {
                1 -> usual(p, n)
                2 -> if (at(p) == 60) {
                    npc("A Tanglefoot! You're braver than you look, or stupider. I know how it's done. But my knowledge has a price.")
                    npc("There's a haunted manor to the north-east, and a grave in the grounds behind it. Bring me the skull. Mine has stopped speaking to me.")
                    to(p, 70)
                } else when (ask("How do I kill it?", "What do I need for the ceremony?")) {
                    1 -> killing()
                    2 -> ritual()
                }
            }
        }
    }
    private suspend fun Talk.killing() {
        npc("Steel, arrows, fire, all useless. A Tanglefoot is a plant, and it fears what every plant fears. It fears pruning! Only enchanted secateurs will cut it.")
    }
    private suspend fun Talk.ritual() {
        val w = wanted(p).map { getItemName(it).lowercase() }
        npc("You want a spirit of nature to do the enchanting, and spirits like gifts. Bring secateurs, and these three things: ${w[0]}, ${w[1]} and ${w[2]}. Then ask him for the ceremony.")
        npc("There's such a spirit in Mort Myre swamp, in a grotto. Take something to help you understand him.")
    }

    private fun spirit(p: Player, n: NPC): Boolean {
        if (at(p) !in 80..95) return false
        if (!p.wearing(GHOSTSPEAK) && !p.wearing(4250)) return p.tell("The spirit makes a sound like wind in dry reeds. You can't understand a word.")
        if (at(p) > 80 && p.owns(MAGIC)) return false
        return talk(p, n) {
            me("I need secateurs that will cut a Tanglefoot. I was told to ask you for a ceremony.")
            npc("A Tanglefoot? A sorry thing. It's a plant that has forgotten how to be still. I can help, if you have brought what is needful.")
            val need = wanted(p) + SECATEURS
            if (!p.holdsAll(*need.toIntArray())) {
                npc("You haven't. I want secateurs, and the three gifts from the wild. Come back when you have all of them in your hands.")
                return@talk
            }
            need.forEach { p.take(it) }
            p.give(MAGIC)
            if (at(p) == 80) to(p, 90)
            item(MAGIC, "The offerings crumble into green light, and the light runs along the blades.")
            npc("Now they'll cut what ought to be cut, and spare what ought to be spared. You'll find that crops are grateful for them, too. Go, and be quick.")
        }
    }

    // ---- The lair, west of the Cosmic Altar ----
    private fun lair(p: Player) = p.location.z == 0 && p.location.x in 2368..2397 && p.location.y in 4356..4397 && !(p.location.x > 2397)
    private fun gap(p: Player): Boolean {
        if (lair(p)) { p.go(2401, 4379); return true }
        if (at(p) < 90 && getStage(p) < 100) return p.tell("The gap is choked with thorny vines. You would need a very good reason, and very good secateurs.")
        if (at(p) in 90..94 && !has(p, "allowed")) return p.tell("The Gatekeeper steps in front of you. You should talk to him first.")
        p.go(2396, 4379)
        p.msg("You squeeze between the vines.")
        watch(p)
        return true
    }
    private fun watch(p: Player) {
        later(2) {
            if (!p.isActive || !lair(p)) return@later
            if (p.near(2375, 4391, 7) && !p.fighting()) {
                if (at(p) == 90) {
                    p.msg("The roots heave themselves out of the ground!")
                    Foe(3313, at(2375, 4392), p, 102, 75, maxHit = 13, weakTo = { _, _ -> p.wearing(MAGIC) },
                        refuse = "The Tanglefoot doesn't even notice. You need to use magic secateurs.") {
                        to(p, 95)
                        if (p.room()) p.give(QUEENS)
                        p.msg("As the Tanglefoot withers, you see the Queen's secateurs among its roots.")
                    }.begin()
                } else if (at(p) == 95 && !p.owns(QUEENS) && p.room()) {
                    p.give(QUEENS)
                    p.msg("You find the Queen's secateurs among the dead roots.")
                }
            }
            watch(p)
        }
    }
    private fun keeper(p: Player, n: NPC) = talk(p, n) {
        when {
            at(p) == 90 && !has(p, "allowed") -> {
                me("Shouldn't you be at the market gate?")
                npc("I should. The Godfather said to stand here instead, so here I am. Nobody goes in. There's a Tanglefoot in there!")
                me("I know. I've come to prune it.")
                npc("With THOSE? They're glowing! Oh, very well. In you go, through the vines. If you're not back by supper I'll tell somebody.")
                flag(p, "allowed", 1)
            }
            at(p) < 90 -> npc("Nobody's allowed in. It isn't safe. It isn't very safe out here, come to that.")
            else -> npc("The big one's gone, but it left a lot of little ones behind. Watch your ankles.")
        }
    }

    override fun hooks(on: Hooks) {
        // The Queen is not on her throne while she is ill.
        later(1) {
            core.game.world.repository.Repository.npcs.filterNotNull().filter { it.id == 4437 && it.location == at(2447, 4429) }.forEach { it.clear() }
            object : NPC(4437, at(2447, 4429)) { override fun isHidden(player: Player) = begun(player) }.also { it.isNeverWalks = true; it.init() }
        }
        place(GODFATHER, 2447, 4431)
        place(LOUIE, 2445, 4431)
        place(ROCCO, 2449, 4431)
        place(NUFF, 2386, 4471, roam = 1)
        for ((x, y) in listOf(2394 to 4372, 2391 to 4376, 2378 to 4377, 2376 to 4384, 2392 to 4367, 2388 to 4371))
            NPC.create(if (x % 2 == 0) 3319 else 3320, at(x, y)).also { it.isWalks = true; it.walkRadius = 4; it.isAggressive = true; it.init() }
        on.npc(MARTIN) { p, n -> martin(p, n) }
        on.npc(*gardeners.toIntArray()) { p, n -> gardener(p, n) }
        on.npc(GODFATHER) { p, n -> godfather(p, n) }
        on.npc(ROCCO, LOUIE) { p, n -> talk(p, n) { npc(if (at(p) in 30..99) "The boss is a busy fairy. Say what you gotta say and beat it." else "Beat it, kid. The boss don't talk to tourists.") } }
        on.npc(NUFF) { p, n -> nuff(p, n) }
        on.npc(ZANDAR) { p, n -> zandar(p, n) }
        on.npc(MALIGNIUS) { p, n -> malignius(p, n) }
        on.npc(SPIRIT) { p, n -> spirit(p, n) }
        on.useOnNpc((offerings + SECATEURS), intArrayOf(SPIRIT)) { p, _, n -> spirit(p, n) }
        on.npc(3318, 3321) { p, n -> keeper(p, n) }
        on.item(LIST, opt = "read") { p, _ ->
            p.tell("Patient: H.M. the Fairy Queen. Asleep, and will not wake. Hands cold. Wings fading. Heartbeat slow, and slower every day. Hums sometimes. Out of tune.")
        }
        on.item(952, opt = "dig") { p, _ ->
            if (at(p) != 70 || p.location.z != 0 || !p.near(3106, 3383) || p.owns(SKULL) || !p.room()) false
            else {
                animate(p, 830)
                p.give(SKULL)
                p.shows(SKULL, "You dig down to the coffin, apologise, and take the skull.")
            }
        }
        on.obj(12004, 11999, 12041, opt = "squeeze-through") { p, _ -> gap(p) }
    }
}
