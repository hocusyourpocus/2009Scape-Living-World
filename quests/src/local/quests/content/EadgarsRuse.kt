package local.quests.content

import content.data.Quests
import content.global.skill.cooking.CookingRewrite
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.Pathfinder
import local.quests.*

object EadgarsRuse : LwQuest(Quests.EADGARS_RUSE, 1, 49) {
    override val key = "eadgar"
    override val start = "I can start this quest by speaking to !!Sanfew?? upstairs in the herbalist's shop in !!Taverley??."
    override val log = listOf(
        10 to "Sanfew needs !!goutweed??, which only the trolls have. !!Eadgar??, who lives in a cave at the top of !!Trollheim??, may know how to get some.",
        20 to "Eadgar says I should ask the !!troll cooks?? in the Troll Stronghold about goutweed.",
        30 to "!!Burntmeat?? will tell me where the goutweed is if I bring him a tasty human for his stew. !!Eadgar?? might have an idea.",
        40 to "Eadgar has a plan, and it needs a !!parrot?? from the zoo in !!Ardougne??.",
        50 to "Eadgar is going to build a !!fake man??. The parrot has to learn to sound human, and he needs materials.",
        60 to "Now Eadgar needs a !!troll potion??: dry a troll thistle over a fire, grind it, and add it to an unfinished ranarr potion.",
        70 to "The potion is ready. I should fetch the !!parrot?? from the rack by the prison and take it to Eadgar.",
        80 to "Eadgar has made the fake man. I should deliver it to !!Burntmeat??.",
        90 to "The last goutweed is in the !!storeroom?? below the kitchen. The key is in a drawer with a false bottom. I should take some goutweed to !!Sanfew??.",
        100 to "Sanfew has his goutweed, and the trolls think they have had a human for dinner."
    )
    private const val SANFEW = 454
    private const val EADGAR = 1113
    private const val BURNTMEAT = 1151
    private const val TEGID = 1213
    private const val PETE = 1216
    private const val GOUTWEED = 3261
    private const val THISTLE = 3262
    private const val DRIED = 3263
    private const val GROUND = 3264
    private const val POTION = 3265
    private const val PARROT = 3266
    private const val ROBE = 3267
    private const val FAKE = 3268
    private const val KEY = 3269
    private const val ALCO = 3270
    private const val LOGS = 1511
    private const val GRAIN = 1947
    private const val CHICKEN = 2138
    private const val PINEAPPLE = 2116
    private const val VODKA = 2015
    private const val RANARR = 99
    private const val PESTLE = 233
    private val herbs = (199..219 step 2).toList()

    override fun extra(p: Player): List<String> = if (at(p) != 50) emptyList() else listOfNotNull(
        if (has(p, "hidden")) null else if (p.owns(PARROT)) "I must hide the parrot under the !!rack?? near the prison cells in the Troll Stronghold."
            else "I need another parrot from the zoo.",
        if (p.holds(ROBE)) null else "Something dirty to wear. Druids are not known for their laundry.",
        if (p.holds(GRAIN, 10)) null else "Ten sheaves of wheat for the stuffing.",
        if (p.holds(CHICKEN, 5)) null else "Five raw chickens for the taste.",
        if (p.holds(LOGS)) null else "Some logs for the frame."
    )
    override fun reward(r: Reward) {
        r.xp(Skills.HERBLORE, 11000)
        r.text("The Trollheim Teleport spell")
        r.text("Sanfew will trade herbs for goutweed")
        r.icon(GOUTWEED)
    }
    /** Knows where the storeroom key is hidden. */
    private fun knows(p: Player) = at(p) >= 90 || getStage(p) >= 100

    private fun sanfew(p: Player, n: NPC) = talk(p, n) {
        npc("Hello again, young 'un. What is it this time?")
        when {
            at(p) == 90 && p.holds(GOUTWEED) -> when (ask("I've got your goutweed.", "Nothing. I was just passing.")) {
                1 -> {
                    npc("So this is it! Smaller than I'd pictured. And did the trolls simply hand it over?")
                    me("In a manner of speaking. They're under the impression that they've eaten somebody.")
                    npc("I shall ask no more questions. This will finish the purification at last, and you have more than earned a lesson in return.")
                    if (p.take(GOUTWEED)) complete(p)
                }
            }
            at(p) == 50 && !p.owns(ROBE) -> when (ask("I need some dirty clothes for Eadgar.", "Nothing. I was just passing.")) {
                1 -> {
                    npc("For Eadgar? I thought the man WAS dirty clothes. Try Tegid. He's down by the lake with the week's washing, and he's never in a hurry.")
                }
            }
            at(p) == 0 -> when (ask("Is there any more work I could do for the circle?", "Actually, I don't need to speak to you.")) {
                1 -> {
                    npc("There is, as it happens. Our ritual still lacks one herb, and I can't get it for love or money. It's called goutweed.")
                    npc("It used to grow wild all over the mountains. These days the only ones who have any are the trolls.")
                    me("And trolls don't keep a shop.")
                    npc("No. But there's a fellow named Eadgar who lives among them, right at the top of Trollheim. Mad as a sack of frogs, but he knows their ways. Will you go and ask him?")
                    if (ask("All right, I'll do it.", "No thanks, I've met trolls.") == 1 && checkStart(p)) {
                        to(p, 10)
                        npc("Splendid. His cave is just below the summit. And mind the stew.")
                    } else npc("A pity. Come back if you change your mind.")
                }
                2 -> npc("Then we've both saved some time.")
            }
            at(p) in 10..99 -> {
                me("I'm still working on that goutweed.")
                npc("Eadgar is the man to ask. Top of Trollheim, in the cave. Follow the smell.")
            }
            else -> when (ask("Would you like some more goutweed?", "Is there any more work I could do?", "Actually, I don't need to speak to you.")) {
                1 -> {
                    val many = amountInInventory(p, GOUTWEED)
                    if (many == 0) return@talk npc("I would, but you don't seem to have any. I'll swap you a herb for every bit you bring me.")
                    for (i in 1..many) if (p.take(GOUTWEED)) p.give(herbs.random())
                    npc("Marvellous. Here you are, a herb for each. I couldn't tell you which ones. I've mislaid my spectacles.")
                }
                2 -> npc("Not at present. I'll be sure to call on you.")
                3 -> npc("Then we've both saved some time.")
            }
        }
    }

    private suspend fun Talk.chat() {
        npc("Come in, come in! Will you have some stew? It's goat. Mostly it's goat.")
        when (ask("Do you know where I can find goutweed?", "Why do you live up here with the trolls?", "What have you got to offer me?")) {
            1 -> {
                npc("Goutweed? The cooks down in the stronghold used to put it in everything. If anybody has any left, it'll be them.")
                npc("Ask in the kitchen. They're quite friendly, for creatures that want to eat you.")
                if (at(p) == 10) to(p, 20)
            }
            2 -> {
                npc("They locked me up once, you know, and somebody let me out. I came home and thought, where else would I go? The neighbours are quiet in the daytime.")
                npc("And there are the goats! Lovely animals, goats. Good listeners. Good with carrots, too.")
            }
            3 -> {
                npc("Stew! One bowl for one lot of logs. The fire eats more than I do.")
                if (ask("It's a deal.", "I've just eaten, thank you.") == 1) {
                    if (p.swap(LOGS, 2003)) npc("There. If anything in it moves, chew faster.")
                    else npc("No logs, no fire. No fire, no stew. That's science, that is.")
                }
            }
        }
    }

    private fun lacking(p: Player) = listOfNotNull(
        "dirty clothes".takeIf { !p.holds(ROBE) }, "ten sheaves of wheat".takeIf { !p.holds(GRAIN, 10) },
        "five raw chickens".takeIf { !p.holds(CHICKEN, 5) }, "logs".takeIf { !p.holds(LOGS) })

    private suspend fun Talk.needs() {
        while (true) when (ask("What should he look like?", "How will he talk?", "What should he smell of?", "What should he taste of?", "I'll get on with it.")) {
            1 -> npc("Like a scarecrow, at first. Bring logs for the bones and ten sheaves of wheat for the insides. Trolls don't look closely.")
            2 -> npc("That's what the parrot's for. Hide it somewhere near the prison, in the stronghold. It'll hear nothing but humans begging for their lives. There's a rack there with plenty of room beneath.")
            3 -> npc("Of human! That means clothes that have been lived in. The dirtier the better. Your druid friends might oblige.")
            4 -> npc("Chicken. Everything tastes of chicken. Five raw ones should fill him out.")
            else -> return
        }
    }

    private fun eadgar(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            30 -> {
                me("The cook will tell me about the goutweed, but only if I bring him a human for his stew.")
                npc("Oh, that's a shame. You seemed nice.")
                me("I'm not volunteering!")
                npc("No, no. Then he'll have to have a human who isn't one. Let me think. It has to look right, and smell right, and taste right, and it has to scream.")
                npc("A parrot! That's what we want. There are some at the zoo in Ardougne. Bring me one, and don't let it fly off.")
                to(p, 40)
            }
            40 -> {
                if (!p.holds(PARROT)) return@talk npc("Have you got the parrot? The zoo's in Ardougne, a long way down and to the south-west. You'll hear them before you see them.")
                me("I have a parrot. It isn't feeling very well.")
                npc("Is it drunk? Even better! They learn faster. Now, here's the plan. We build a man. We give him a voice. The cook gets his dinner, you get your weed, and nobody gets eaten.")
                to(p, 50)
                needs()
            }
            50 -> {
                if (!has(p, "hidden")) {
                    if (!p.owns(PARROT)) return@talk npc("You've lost the parrot? You'll have to go back to the zoo for another. We can't have a man with no voice.")
                    npc("Have you hidden the parrot yet? Under the rack, by the prison cells. It needs time to listen.")
                    return@talk needs()
                }
                me("The parrot's in the prison, learning to scream.")
                val short = lacking(p)
                if (short.isNotEmpty()) {
                    npc("Good, good. Now let's see what you've brought me. I still want ${if (short.size == 1) short[0] else short.dropLast(1).joinToString(", ") + " and " + short.last()}.")
                    return@talk needs()
                }
                npc("Clothes, wheat, chickens, logs. Phew! Those clothes are perfect. My eyes are watering.")
                if (lacking(p).isNotEmpty()) return@talk
                p.take(ROBE); p.take(GRAIN, 10); p.take(CHICKEN, 5); p.take(LOGS)
                to(p, 60)
                npc("One more thing. In case the cook has doubts, we'll soak the lot in troll potion. It makes trolls want to believe you. I had the recipe from my grandmother. She was very popular with trolls.")
                recipe()
            }
            60 -> {
                if (!p.holds(POTION)) return@talk recipe()
                me("Is this the troll potion?")
                npc("Let me smell it. Oh! Oh, yes. Now I want to believe things.")
                if (!p.take(POTION)) return@talk
                to(p, 70)
                npc("I'll start on the stuffing. You run down and fetch the parrot. It must be fluent by now.")
            }
            70 -> {
                if (!has(p, "fetched")) return@talk npc("The parrot's still under the rack by the prison. Go and get it, before it learns to pick locks.")
                if (!p.room()) return@talk
                if (p.take(PARROT)) me("Here's the parrot. It has a lot to say.")
                else {
                    me("I had the parrot, but it got away.")
                    npc("Was it shouting 'help'? I caught it going past the window. I thought it was a customer.")
                }
                npc("In he goes. There! Isn't he handsome?")
                p.give(FAKE)
                to(p, 80)
                item(FAKE, "The fake man shrieks that he is too young to be soup.")
                npc("Take him to the cook, quickly, while he's fresh.")
            }
            80 -> if (p.owns(FAKE)) npc("Haven't you delivered him yet? He won't keep, you know. He's half chicken.")
                else if (p.room()) {
                    npc("You LOST him? He couldn't even walk! It's a good thing I made a spare. I was going to teach him chess.")
                    p.give(FAKE)
                }
            90 -> {
                npc("Did it work? Did he like our friend?")
                me("He loved him. I know where the goutweed is, too.")
                npc("Ha! Poor fellow. I'd grown quite fond of him.")
            }
            else -> chat()
        }
    }
    private suspend fun Talk.recipe() {
        npc("Troll thistle is what we need. It grows near the top of the mountain, just outside. Dry it over a fire, and not my fire. Then grind it to powder and stir it into an unfinished ranarr potion.")
    }

    private fun cook(p: Player, n: NPC) = talk(p, n) {
        mood = Face.OLD_NORMAL
        when {
            at(p) == 20 -> {
                npc("Ooh, dinner walk in by itself! Burntmeat like when dinner do that.")
                me("Wait! I'd be no good. I'm all gristle.")
                npc("Hmm. Human do look chewy. What it want?")
                me("I'm looking for some goutweed.")
                npc("Burntmeat know where goutweed is. Burntmeat not tell for nothing. All the time it goat, goat, goat. Burntmeat want put TASTY human in stew.")
                npc("You bring tasty human, Burntmeat tell you. Not bring, Burntmeat see how long gristle take to boil.")
                to(p, 30)
                me("I'll, er, see who's free.")
            }
            at(p) in 30..79 || at(p) == 80 && !p.holds(FAKE) -> {
                npc("Where tasty human? Water getting hot.")
                me("I'm working on it!")
            }
            at(p) == 80 -> {
                me("One human, as ordered.")
                npc("It look funny. It got straw coming out of ear.")
                me("He's a farmer.")
                npc("It smell like human. Pooh! It smell like ten human! And it shout. Burntmeat like when they shout.")
                if (!p.take(FAKE)) return@talk
                p.give(2146)
                to(p, 90)
                item(2146, "Burntmeat drops the fake man in the pot, stirs it twice, and hands you a piece.")
                npc("Mmm. Taste like chicken. You good human. You keep not being dinner.")
                weed()
            }
            at(p) == 90 -> {
                npc("Best stew ever. All trolls ask who it was.")
                weed()
            }
            done(p) -> npc("Burntmeat dream about that stew. If human have brother, bring him too.")
            else -> npc("Human not allowed in kitchen. Only allowed in pot.")
        }
    }
    private suspend fun Talk.weed() {
        if (ask("So where can I find goutweed?", "I'll leave you to your dinner.") != 1) return
        npc("Trolls eat it all, long time ago. Only little bit left. It in storeroom, down steps, with guards. Guards not let anybody have any. Not even Burntmeat!")
        npc("Key in kitchen drawer. It got pretend bottom. Clever, eh? Burntmeat only forget where it is every day.")
    }

    private fun tegid(p: Player, n: NPC) = talk(p, n) {
        if (at(p) != 50 || p.owns(ROBE)) {
            me("That's a lot of washing.")
            npc("You would think that people who worship balance would own a balanced number of socks.")
            return@talk
        }
        me("Sanfew said you might have a dirty robe that I could borrow.")
        npc("Borrow one? I'm trying to get rid of dirty robes. If I give one to you it'll still be dirty, and then I'll have to wash it anyway. No.")
        when (ask("I suppose that's fair enough.", "Sanfew won't be happy if his ritual fails.", "Give me one or I'll chop down your trees!")) {
            1 -> npc("Thank you. Mind the puddle.")
            2 -> {
                npc("It's for the ritual? You might have said! I'm not explaining that to Sanfew. Here, take one.")
                robe()
            }
            3 -> {
                npc("You wouldn't! That willow has done nothing to anybody! All right, all right, take one. Leave the willow alone.")
                robe()
            }
        }
    }
    private suspend fun Talk.robe() {
        if (!p.room()) return
        p.give(ROBE)
        item(ROBE, "Tegid passes you a robe, at arm's length.")
    }

    private fun pete(p: Player, n: NPC) = talk(p, n) {
        npc("Hello! Come to see the birds?")
        when (ask("It's a very fine aviary.", "When did you add it?", "What do you feed them?")) {
            1 -> npc("Isn't it? I painted the perches myself. They've since painted them again.")
            2 -> npc("Quite recently. It nearly ended in disaster. Some joker put vodka in their water, and they drank the lot. They were falling off the perches for days.")
            3 -> npc("Fruit and seed. Pineapple chunks are the great favourite. They'd do anything for a bit of pineapple.")
        }
    }

    private fun hatch(p: Player, used: Int): Boolean {
        if (at(p) !in 40..70) return p.tell("The parrots look at you, and then at your hands. You have no reason to disturb them.")
        return when (used) {
            VODKA -> p.tell("The parrots take one sniff and shuffle along the perch. They won't drink it neat again.")
            PINEAPPLE -> p.tell("A parrot hops over and eats the pineapple. You make a grab for it, but it's far too quick for you.")
            else -> {
                if (p.owns(PARROT)) return p.think("One drunken parrot is enough.")
                if (at(p) == 50 && has(p, "hidden") || at(p) == 60 || at(p) == 70 && has(p, "fetched")) return p.think("I already have a parrot in training.")
                if (!p.take(ALCO)) return true
                scene(p) {
                    say("A parrot gulps down the chunks, sways, and topples off its perch into your arms.")
                    p.give(PARROT)
                    npc(PETE, "Hey! What's the matter with that bird?")
                    me("It looks poorly. I'll take it straight to the vet.")
                    npc(PETE, "Oh, would you? That's very kind.")
                }
            }
        }
    }

    private val squawks = listOf("Lemme out! Lemme out! Squawk!", "I'm all skin and bone! Awk! Eat the other one!", "I want my mum! Squawk!", "Not the pot! Not the pot!")
    private fun rack(p: Player, parrot: Boolean): Boolean {
        when {
            at(p) == 50 && !has(p, "hidden") -> {
                if (!parrot) return p.tell("There's a good deal of room underneath, but nothing in it.")
                if (!p.take(PARROT)) return true
                flag(p, "hidden", 1)
                return p.tell("You tuck the parrot out of sight beneath the rack. From the cells comes the sound of somebody pleading for mercy.")
            }
            at(p) in 50..60 -> return scene(p) { say("A voice comes from under the rack: '${squawks.random()}'"); me("It's coming along, but it isn't ready yet.") }
            at(p) == 70 && !has(p, "fetched") -> {
                if (!p.room()) return true
                flag(p, "fetched", 1)
                p.give(PARROT)
                return scene(p) {
                    say("'Oi! Mind your great big feet! Awk!'")
                    me("I think you've heard quite enough. Come on, back to Eadgar.")
                }
            }
        }
        return false
    }

    // ---- The storeroom. Guards who see somebody in front of them send the thief packing. ----
    private val out = at(2869, 10083)
    private fun inside(l: Location) = l.z == 0 && l.x in 2850..2864 && l.y in 10074..10092
    private val watchers = HashMap<NPC, Location>()
    private val facing = HashMap<NPC, Direction>()
    private val sneaks = HashSet<Player>()

    private fun sees(g: NPC, p: Player): Boolean {
        val dx = p.location.x - g.location.x; val dy = p.location.y - g.location.y
        val d = facing[g] ?: g.direction
        val ahead = dx * d.stepX + dy * d.stepY
        val aside = Math.abs(dx * d.stepY - dy * d.stepX)
        return ahead in 1..4 && aside <= 1 && Pathfinder.find(g, p, false, Pathfinder.PROJECTILE).isSuccessful
    }
    private fun patrol() {
        for (g in watchers.keys.toList()) {
            val was = watchers[g]!!
            if (was != g.location) Direction.getDirection(was, g.location)?.let { facing[g] = it }
            watchers[g] = g.location
        }
        val here = sneaks.toList()
        for (p in here) {
            if (!p.isActive || !inside(p.location)) { sneaks.remove(p); continue }
            val g = watchers.keys.firstOrNull { it.isActive && sees(it, p) } ?: continue
            g.sendChat("Oi! Thief!")
            thrown(p, (0..6).random())
        }
        later(1) { patrol() }
    }
    private fun thrown(p: Player, hurt: Int) {
        sneaks.remove(p)
        p.walkingQueue.reset()
        p.pulseManager.clear()
        closeDialogue(p)
        if (hurt > 0) impact(p, minOf(hurt, maxOf(0, p.skills.lifepoints - 1)))
        p.go(out.x, out.y)
        p.msg("A guard spots you, and you are thrown out of the storeroom.")
    }
    /** Starts watching somebody who has just walked into the storeroom. */
    private fun follow(p: Player) {
        later(1) {
            if (!p.isActive || p.location.z != 0 || p.location.x !in 2849..2870 || p.location.y !in 10073..10093) return@later
            if (inside(p.location)) sneaks.add(p)
            follow(p)
        }
    }
    override fun onLogin(p: Player) { if (inside(p.location)) p.location = out }

    override fun hooks(on: Hooks) {
        place(EADGAR, 2890, 10086, 0, roam = 2)
        place(TEGID, 2910, 3417, roam = 1)
        later(5) {
            for (n in core.game.world.repository.Repository.npcs) if (n != null && n.id in 1142..1149 && inside(n.location)) watchers[n] = n.location
            patrol()
        }
        on.npc(SANFEW) { p, n -> if (at(p) == 0 && getStage(p) < 100 && !canStart(p)) false else sanfew(p, n) }
        on.npc(EADGAR) { p, n -> eadgar(p, n) }
        on.npc(BURNTMEAT) { p, n -> cook(p, n) }
        on.npc(TEGID) { p, n -> tegid(p, n) }
        on.npc(PETE) { p, n -> pete(p, n) }
        on.useOnNpc(intArrayOf(FAKE), intArrayOf(BURNTMEAT)) { p, _, n -> cook(p, n) }
        on.useOnNpc(intArrayOf(PARROT, POTION), intArrayOf(EADGAR)) { p, _, n -> eadgar(p, n) }
        on.obj(28761, opt = "search") { p, _ ->
            if (at(p) == 50) p.tell("The basket is full of dirty robes, and Tegid is watching you closely.")
            else p.tell("It's full of dirty robes. You wish you hadn't looked.")
        }
        on.useOnItem(PINEAPPLE, VODKA) { p, _, _ ->
            if (at(p) !in 40..70) return@useOnItem false
            if (p.take(PINEAPPLE) && p.take(VODKA)) { p.give(ALCO); p.msg("You soak the pineapple chunks in the vodka.") }
            true
        }
        on.useOnObj(intArrayOf(PINEAPPLE, VODKA, ALCO), intArrayOf(4043)) { p, i, _ -> hatch(p, i.id) }
        on.item(PARROT, opt = "drop") { p, _ ->
            p.take(PARROT)
            p.tell("The parrot flaps away in something like a straight line.")
        }
        on.obj(3821, opt = "search") { p, o -> if (o.location != at(2828, 10096)) false else rack(p, false) || p.tell("You find nothing of interest.") }
        on.useOnObj(intArrayOf(PARROT), intArrayOf(3821)) { p, _, o -> o.location == at(2828, 10096) && rack(p, true) }

        on.npc(1214, opt = "pick") { p, _ ->
            if (at(p) < 60 || done(p)) return@npc p.think("It's a very ugly thistle. I'll leave it alone.")
            if (!p.room()) return@npc true
            animate(p, 827)
            p.give(THISTLE)
            p.msg("You pick a troll thistle, and regret not wearing gloves.")
            true
        }
        on.useOnObj(intArrayOf(THISTLE), CookingRewrite.COOKING_OBJs.distinct().toIntArray()) { p, _, _ ->
            animate(p, 897)
            if (p.swap(THISTLE, DRIED)) p.msg("You dry the thistle over the heat.")
            true
        }
        on.useOnItem(THISTLE, PESTLE) { p, _, _ -> p.tell("The thistle is too sappy to grind. It needs drying first.") }
        on.useOnItem(THISTLE, RANARR) { p, _, _ -> p.tell("The thistle needs to be dried first.") }
        on.useOnItem(DRIED, RANARR) { p, _, _ -> p.tell("The dried thistle won't go through the neck of the vial. It needs grinding.") }
        on.useOnItem(DRIED, PESTLE) { p, _, _ ->
            animate(p, 364)
            if (p.swap(DRIED, GROUND)) p.msg("You grind the thistle to a fine powder.")
            true
        }
        on.useOnItem(GROUND, RANARR) { p, _, _ ->
            if (p.now(Skills.HERBLORE) < 31) return@useOnItem p.tell("You need a Herblore level of 31 to mix this.")
            animate(p, 363)
            if (p.take(GROUND) && p.swap(RANARR, POTION)) p.msg("You stir in the powder. The potion begins to smell of troll.")
            true
        }

        on.obj(3816, opt = "open") { _, o -> swapFor(o, 3817, 100); true }
        on.obj(3817, opt = "close") { _, o -> swapFor(o, 3816, -1); true }
        on.obj(3817, opt = "search") { p, _ ->
            when {
                !knows(p) -> p.tell("You find a few bones and something that was once a spoon.")
                p.owns(KEY) -> p.tell("There's nothing else under the false bottom.")
                !p.room() -> true
                else -> { p.give(KEY); p.shows(KEY, "You lift out the false bottom of the drawer and find a key.") }
            }
        }
        on.useOnObj(intArrayOf(KEY), intArrayOf(3810)) { p, _, _ -> door(p) }
        on.obj(3810, opt = "open") { p, _ -> door(p) }
        on.obj(3822, opt = "search") { p, _ ->
            if (!knows(p)) return@obj p.tell("The crate is full of some sort of weed.")
            if (!p.room()) return@obj true
            p.give(GOUTWEED)
            p.lock(3)
            p.msg("You grab a handful of goutweed.")
            sneaks.remove(p)
            scene(p) {
                wait(1)
                npc(1150, "Huh? What that? Who there?", Face.OLD_NORMAL)
                thrown(p, 0)
            }
        }
    }
    private fun door(p: Player): Boolean {
        if (p.location.y >= 10085) { p.go(2869, 10084); return true }
        if (!p.holds(KEY)) return p.tell("The storeroom door is locked.")
        p.go(2869, 10085)
        p.msg("You unlock the door and slip inside.")
        follow(p)
        return true
    }
}
