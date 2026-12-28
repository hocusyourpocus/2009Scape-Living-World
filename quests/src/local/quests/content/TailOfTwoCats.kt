package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import local.quests.*

object TailOfTwoCats : LwQuest(Quests.A_TAIL_OF_TWO_CATS, 2, 118) {
    override val key = "twocats"
    override val start = "I can start this quest by speaking to !!Unferth?? in his house in north-east !!Burthorpe??. I should bring a cat and wear a !!catspeak amulet??."
    override val log = listOf(
        10 to "Unferth's cat !!Bob?? has gone missing. !!Hild??, the witch next door, can enchant my amulet for five death runes.",
        20 to "I should find !!Bob??. Opening the enchanted amulet shows which way to go.",
        30 to "!!Gertrude??, west of Varrock, raised Bob. She may know where he came from.",
        40 to "!!Reldo??, in the Varrock Palace library, might have something on Robert the Strong.",
        50 to "I should tell !!Bob?? about Robert the Strong.",
        60 to "The !!Sphinx?? in Sophanem may be able to unlock Bob's memories.",
        70 to "Bob asked me to do his !!chores?? while he is away with Neite.",
        80 to "The chores are done. I should see how !!Unferth?? is.",
        90 to "Unferth thinks he is dying. The !!Apothecary?? in Varrock might have a suggestion.",
        100 to "Bob is home, more or less, and Unferth has never felt better."
    )
    /* Stages between 90 and 100: 92 hat received, 94 Unferth "cured", 96 Bob's travels seen. */
    override fun extra(p: Player): List<String> = when (at(p)) {
        70 -> listOfNotNull(
            when (patch(p)) { in 0..2 -> "Rake the potato patch."; 3 -> "Plant four potato seeds in the patch."; in 4..7 -> "Wait for the potatoes to grow."; else -> null },
            if (!has(p, "bed")) "Make the bed." else null,
            when (flag(p, "fire")) { 0 -> "Put logs in the fireplace."; 1 -> "Light the fire."; else -> null },
            if (flag(p, "table") != 3) "Put a chocolate cake and a bucket of milk on the table." else null,
            if (flag(p, "hair") < SHAVED) "Give Unferth a haircut with some shears." else null
        )
        92 -> listOf("I need the hat, white robes, empty hands and a vial of water.")
        94 -> listOf("Unferth is 'cured'. I should find Bob.")
        96 -> listOf("I should tell Unferth that Bob is safe.")
        else -> emptyList()
    }
    private const val UNFERTH = 2655
    private const val HILD = 1090
    private const val BOB = 2635
    private const val NEITE = 2638
    private const val GERTRUDE = 780
    private const val RELDO = 2660
    private const val SPHINX = 1990
    private const val APOTHECARY = 638
    private const val AMULET = 4677
    private const val ENCHANTED = 6544
    private const val CHORES = 6545
    private const val RECIPE = 6546
    private const val DOCTOR = 6547
    private const val NURSE = 6548
    private const val PRESENT = 6542
    private const val LAMP = 6543
    private const val MOUSE = 6541
    private const val DEATH_RUNE = 560
    private const val WATER = 227
    private const val SHAVED = 4
    private const val GROW_MINUTES = 5
    private val bobSpot = at(2826, 3441)
    private val tops = intArrayOf(430, 540, 538, 1833)
    private val bottoms = intArrayOf(540, 538, 1835)

    override fun reward(r: Reward) {
        r.item(PRESENT, 1, "A mysterious present")
        r.text("A doctor's or nurse's hat")
        r.text("A catspeak amulet that finds Bob")
        r.icon(ENCHANTED)
    }

    // ---- the house ----
    private fun now() = (System.currentTimeMillis() / 60000L).toInt()
    /** 0-2 weeds, 3 bare earth, 4-7 growing, 8 ripe. */
    private fun patch(p: Player): Int {
        val v = flag(p, "patch")
        if (v !in 4..7) return v
        return minOf(8, 4 + (now() - flag(p, "sown")).coerceAtLeast(0) / GROW_MINUTES)
    }
    private fun sync(p: Player) {
        setVarbit(p, 1033, patch(p))
        setVarbit(p, 1029, flag(p, "bed"))
        setVarbit(p, 1030, flag(p, "fire"))
        setVarbit(p, 1031, table(flag(p, "table")))
        setVarbit(p, 1032, minOf(SHAVED, flag(p, "hair")))
    }
    /** The table's looks: nothing, milk only, cake only, both. */
    private fun table(v: Int) = when (v) { 1 -> 2; 2 -> 3; 3 -> 4; else -> 0 }
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) { later(3) { if (p.isActive) sync(p) } }

    private fun chore(p: Player) {
        sync(p)
        if (at(p) == 70 && patch(p) >= 8 && has(p, "bed") && flag(p, "fire") == 2 && flag(p, "table") == 3 && flag(p, "hair") >= SHAVED) {
            to(p, 80)
            p.msg(if (p.cat() != null && p.catspeak()) "Your cat purrs: 'That's everything. Go and see how the human is.'" else "That's the last of Bob's chores.")
        }
    }

    /** Most of this quest only works with a cat along and an amulet to understand it. */
    private suspend fun Talk.listening(): Int? {
        val c = p.cat()
        if (c == null) { say("You should have your cat with you for this."); return null }
        if (!p.catspeak()) { npc(c, "Miaow. Miaow?"); say("You need to wear a catspeak amulet to understand your cat."); return null }
        return c
    }

    // ---- conversations ----
    private fun unferth(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            0 -> {
                npc("Bob? Is that you? Oh. No. Only a visitor.", Face.SAD)
                val c = p.cat()
                if (c == null || !p.catspeak()) {
                    npc("You wouldn't understand. You're not a cat person, are you? I can always tell.")
                    return@talk say("You might get further with a cat at your heels and a catspeak amulet round your neck.")
                }
                npc(c, "This one reeks of misery and old fish. Ask what's wrong with him.")
                me("Has something happened?")
                npc("My Bob's gone! My beautiful Bob! He's never away for supper. I've had to open my own tins.", Face.SAD)
                if (ask("I'll help you look for him.", "I'm afraid I can't stop.") == 2) return@talk npc("No. Nobody ever can.", Face.SAD)
                if (!checkStart(p)) return@talk
                to(p, 10)
                npc("You will? Oh, bless you. Hild next door knows magic. Perhaps she can find him.")
                npc(c, "Bob, eh? I've heard of him. Every cat has.")
            }
            10 -> npc("Hild is in the house just north-east of here. Do hurry. It's nearly supper time.")
            in 20..60 -> npc("Any sign of him? He's black and white and very dignified. I've put his cushion out, just in case.", Face.SAD)
            70 -> {
                npc("I'm sure the house used to be tidier than this.")
                val c = listening() ?: return@talk
                npc(c, "Don't let him know you're doing the chores for Bob. He thinks they do themselves.")
            }
            80 -> {
                npc("Ohh. Ooooh. It's you. Don't come too close. I'm not long for this world.", Face.SAD)
                me("You look all right to me. Bit cold about the head, perhaps.")
                npc("It's the Wobbles. Or the Creeping Damp. My elbow has gone all pointy. I need a doctor!", Face.SAD)
                p.cat()?.takeIf { p.catspeak() }?.let { npc(it, "He's as healthy as a horse. He won't believe it from us, though. Try the potion man in Varrock.") }
                to(p, 90)
            }
            90, 92 -> cure()
            94 -> {
                npc("I feel wonderful! I may take up dancing. If only Bob were here to see it.")
                p.cat()?.takeIf { p.catspeak() }?.let { npc(it, "Then we'd better see what's keeping Bob.") }
            }
            96 -> {
                npc("He's back! He strolled in as if nothing had happened, turned round three times and went to sleep on my hat!", Face.HAPPY)
                npc("Now, I found this parcel under the bed. It isn't mine, and Bob keeps nudging it towards the door. I think he means it for you.")
                if (p.room()) complete(p)
            }
            else -> npc("Bob's out again. He's always out. But he does come back for supper, and that's what counts.")
        }
    }
    private suspend fun Talk.cure() {
        npc("Are you a doctor? I specifically need a doctor.", Face.SAD)
        if (at(p) < 92) { me("No, but I'm working on it."); return }
        val hat = p.wearing(DOCTOR) || p.wearing(NURSE)
        val robes = (p.equipment[4]?.id ?: -1) in tops && (p.equipment[7]?.id ?: -1) in bottoms
        val armed = p.equipment[3] != null
        when {
            !hat -> say("Unferth is looking for somebody in a proper medical hat.")
            !robes -> npc("Funny sort of doctor. Doctors wear white. Everybody knows that.")
            armed -> npc("Eek! What kind of doctor carries a thing like that? Put it away!", Face.AFRAID)
            else -> {
                me("Good day. I'm, er, the doctor. I hear you have a pointy elbow.")
                npc("At last! Can anything be done?")
                if (!p.holds(WATER)) { me("Certainly. I've just left it in my other bag."); say("A vial of water ought to look convincing."); return }
                me("This is a very rare and powerful medicine. It has no colour, no taste and no smell. That's how you know it's working.")
                if (!p.take(WATER)) return
                p.give(229)
                item(WATER, "Unferth gulps down the water.")
                to(p, 94)
                npc("My elbow! It's less pointy already! You're a miracle worker!", Face.HAPPY)
                p.cat()?.takeIf { p.catspeak() }?.let { npc(it, "Humans. Let's go and find Bob, before this one asks for a second dose.") }
            }
        }
    }

    private fun hild(p: Player, n: NPC): Boolean {
        if (at(p) != 10 && !(at(p) >= 20 && !p.owns(ENCHANTED))) return false
        return talk(p, n) {
            if (at(p) == 10) {
                me("Unferth's cat has wandered off. He thought you could help find him.")
                npc("Bob? Finding that cat is like finding the wind. But your amulet already listens to cats. I can teach it to listen for one in particular.")
            } else {
                me("I've lost the amulet you enchanted.")
                npc("Then bring me another plain one and we'll do it again.")
            }
            npc("I'll want five death runes for the working, and the amulet itself.")
            if (!p.holds(DEATH_RUNE, 5)) return@talk me("I haven't got five death runes with me. I'll come back.")
            if (p.holds(AMULET)) p.take(AMULET)
            else if (p.wearing(AMULET)) p.equipment.remove(core.game.node.item.Item(AMULET))
            else return@talk me("I haven't got a catspeak amulet with me. I'll come back.")
            p.take(DEATH_RUNE, 5)
            p.give(ENCHANTED)
            if (at(p) == 10) to(p, 20)
            item(ENCHANTED, "Hild mutters over the amulet. Its painted eyes blink, once.")
            npc("Open it and turn the whiskers about. When the eyes shine, that's the way to Bob.")
        }
    }

    private fun locate(p: Player): Boolean {
        val dx = bobSpot.x - p.location.x
        val dy = bobSpot.y - p.location.y
        if (p.location.y > 6400 || p.location.z != 0) return p.tell("The amulet's eyes stay dull. It can't feel Bob from in here.")
        val d = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
        if (d < 12) return p.tell("The amulet's eyes blaze. Bob must be right here!")
        val a = (Math.toDegrees(Math.atan2(dx.toDouble(), dy.toDouble())) + 360) % 360
        val way = arrayOf("north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west")[((a + 22.5) / 45).toInt() % 8]
        val far = when { d < 60 -> "very close"; d < 200 -> "not far off"; d < 500 -> "a fair journey away"; else -> "a long way away" }
        return p.tell("You turn the whiskers until the eyes light up. Bob is to the !!$way??, and $far.".replace("!!", "<col=0000ff>").replace("??", "</col>"))
    }

    private fun bob(p: Player, n: NPC): Boolean = talk(p, n) {
        if (!p.catspeak()) {
            npc("Mrrow.")
            return@talk say("The cat looks at you as if you were slightly out of focus.")
        }
        val c = p.cat()
        when (at(p)) {
            in 0..19 -> npc("I don't believe we've been introduced. Do carry on.")
            20 -> {
                if (c == null) return@talk npc("You're a person. Bring a cat, and we'll have something to talk about.")
                me("Are you Bob? Unferth's worried sick about you.")
                npc("Is he? He has the attention span of a haddock. I shall be home presently. I've been distracted.")
                npc(c, "Distracted by what?")
                npc("By whom. Her name is Neite. Look at the way she sits there, ignoring me. Magnificent.")
                npc(NEITE, "He tells me he's somebody important. He can't tell me who.")
                npc("It's true. I dream of... wings. Fire. A great cat, black as night. But all I know is that a woman called Gertrude brought me up.")
                me("I could ask her where you came from.")
                npc("Would you? I'd like to be somebody. For Neite's sake.")
                to(p, 30)
            }
            30 -> npc("Have you spoken to Gertrude? She lives west of Varrock, behind a wall of kittens.")
            40 -> npc("A library, you say? I'll wait here. Neite nearly looked at me just now.")
            50 -> {
                if (c == null) return@talk npc("You're a person. Bring a cat, and we'll have something to talk about.")
                me("Reldo has a book about a hero called Robert the Strong. He fought dragonkin alongside a panther called Odysseus.")
                npc("Robert... the Strong. Odysseus.")
                npc("No. Nothing. It's like having a word on the tip of one's tongue, and then finding it's only fur.")
                npc(c, "I know somebody who's good with riddles. The Sphinx, down in Sophanem. She could get it out of you.")
                npc("A sphinx? If she can bring me there, I'll listen. Ask her for me.")
                to(p, 60)
            }
            60 -> npc("Have you seen the Sphinx? Sophanem, your cat said. It's in the desert. I'm told there's a great deal of sand to dig in.")
            in 70..92 -> npc("You're looking after Unferth, I trust? Good. We're planning a little trip.")
            94 -> travels()
            96 -> npc("I've had my adventure. Now it's supper time. Tell Unferth I'm on my way.")
            else -> npc("Robert the Strong has a nap at two, and another at four. I may see you in between.")
        }
    }
    private suspend fun Talk.travels() {
        me("Unferth's well again. How was your trip?")
        npc("Eventful! Sit down. I shall describe it, and Neite will correct me.")
        say("Bob closes his eyes. You can almost see it...")
        npc("We began with a magic carpet. We asked for Pollnivneach.")
        npc(NEITE, "You asked for 'anywhere'. We went round Sophanem four times.")
        npc("Then we called on the King Black Dragon. An old acquaintance, as it turns out. We spoke of Robert's day.")
        npc(50, "YOU HAVE SHRUNK, STRONG ONE.", Face.OLD_NORMAL)
        npc("A knight ran in to slay him while we were chatting. It was over before I'd finished my sentence. Very sad. Nice boots.")
        npc(NEITE, "And then the fishing boat. That part was good.")
        npc("We ate a manta ray. Between us. It took two days.")
        npc("But I find I miss the old haddock, and nobody else does my ears properly. I'll go home. Tell Unferth, would you?")
        to(p, 96)
    }

    private fun gertrude(p: Player, n: NPC): Boolean {
        if (at(p) !in 30..40) return false
        return talk(p, n) {
            npc("Hello again, dear! Mind the kittens.")
            if (ask("Do you know who Bob's parents were?", "I wanted to talk about something else.") == 2) return@talk usual(p, n)
            if (at(p) == 40) return@talk npc("I told you all I know, dear. Try Reldo at the palace library. He's the one with the books.")
            npc("Bob? He wasn't one of mine. He was sitting on the step one morning, as if he'd been expecting me to open the door.")
            listening() ?: return@talk
            npc("There was something grand about him, even then. My husband used to say he was Robert the Strong come back again. That's some old story. Reldo at the palace would have it written down.")
            to(p, 40)
            npc(p.cat() ?: 768, "A cat with a legend. I suppose we'd better go and read about it.")
        }
    }

    private fun reldo(p: Player, n: NPC): Boolean {
        if (at(p) !in 40..50) return false
        return talk(p, n) {
            npc("Hello, stranger. Can I help?")
            when (ask("What do you know about Robert the Strong?", "Do you have anything to trade?", "I'll be on my way.")) {
                1 -> {
                    if (at(p) == 50) return@talk npc("I've read you all there is. A hero, a panther and a great many dragonkin.")
                    npc("Now there's a name I haven't looked up in years. One moment.")
                    npc("Here. 'In the Fourth Age there came down from the mountains the dragonkin, who were neither dragon nor man, and against them stood one archer.'")
                    npc("His only companion was a black panther, Odysseus. They went alone into the dragonkin's castle, and the dragonkin troubled nobody afterwards. Neither, I'm sorry to say, did Robert.")
                    listening() ?: return@talk
                    to(p, 50)
                    npc(p.cat() ?: 768, "He vanished, and Bob appeared? I think Bob should hear this.")
                }
                2 -> usual(p, n)
            }
        }
    }

    private fun sphinx(p: Player, n: NPC): Boolean {
        if (at(p) !in 60..79) return false
        return talk(p, n) {
            npc("You return, and your companion with you. What do you seek?")
            if (ask("I need your help. It's about Bob the cat.", "I wanted to talk about something else.") == 2) return@talk usual(p, n)
            if (at(p) >= 70) {
                npc("I've already given it. Are Bob's chores finished? I thought not.")
                if (!p.owns(CHORES) && p.room()) { p.give(CHORES); say("The Sphinx gives you another copy of Bob's list.") }
                return@talk
            }
            listening() ?: return@talk
            npc("A cat who can't remember being a man. That is almost a riddle. Very well. I shall bring Bob here and send him to sleep, and we'll see who wakes.")
            if (ask("I'd like to watch.", "Just tell me what happens.", title = "It may take some time.") == 1) {
                say("The air folds, and Bob is sitting between the Sphinx's paws, looking as though he had always intended to be.")
                npc("Look into my eyes, little one. You are walking down a stair. With every step you are taller.")
                npc(BOB, "I... have hands. How very inconvenient.")
                npc("Where are you?")
                npc(BOB, "In a castle. Everything is too large. They are waiting for us, wings folded. Dragonkin. I have a bow, and Odysseus is at my side.")
                npc(BOB, "We fight them from hall to hall. My arrows go in, and still they come. Then one of them turns on Odysseus...")
                npc(BOB, "He's fallen. My friend has fallen. I do not remember being afraid after that. I only remember that the arrows ran out, and that they were not needed any more.")
                npc("And when it was over?")
                npc(BOB, "I was so tired. I thought: if I live again, let me be something that sleeps in the sun.")
                npc("Wake.")
            } else say("The Sphinx puts Bob into a trance. He remembers being Robert the Strong, who beat the dragonkin and lost his panther, Odysseus, and who wished for a quieter life next time.")
            npc(BOB, "I was Robert the Strong. I shall never hear the end of it from me.")
            npc("Someone else should hear it first.")
            npc(NEITE, "So you were telling the truth. How refreshing.")
            npc(BOB, "Neite! Come travelling with me. There are things I'd like to see from closer to the ground.")
            npc(BOB, "You there. Look after Unferth till I'm back, will you? I've written down what needs doing. He's helpless, poor thing.")
            if (!p.room()) return@talk
            p.give(CHORES)
            to(p, 70)
            item(CHORES, "Bob gives you a list of chores, signed with a paw print.")
            if (ask("Yes, send me to Unferth's house.", "No thanks, I'll walk.", title = "Shall the Sphinx send you to Burthorpe?") == 1) {
                npc("Then close your eyes.")
                p.go(2920, 3559)
            }
        }
    }

    private fun apothecary(p: Player, n: NPC): Boolean {
        if (at(p) !in 90..92) return false
        return talk(p, n) {
            npc("I am the Apothecary. I brew potions. Do you need anything specific?")
            when (ask("Could you make me a potion?", "I need to talk about Unferth.", "I need to talk about something else.")) {
                1, 3 -> usual(p, n)
                2 -> {
                    if (at(p) == 90) {
                        me("He says he's dying. He has a pointy elbow.")
                        npc("Unferth? He's in here twice a month. Last time it was 'loud knees'. There's nothing wrong with the man.")
                        npc("Tell him so and he won't listen. But let him be 'treated' and he'll be up and about in no time. Dress the part: white robes, no weapons, and give him a vial of water. Water never hurt anybody.")
                    } else if (p.owns(DOCTOR) || p.owns(NURSE)) return@talk npc("Have you treated him yet? White robes, empty hands, a vial of water and the hat. He'll do the rest himself.")
                    else me("I've lost the hat you gave me.")
                    npc("I keep a couple of old hats for just this sort of thing. Which would you like?")
                    val hat = if (ask("A doctor's hat, please.", "A nurse's hat, please.") == 1) DOCTOR else NURSE
                    if (!p.room()) return@talk
                    p.give(hat)
                    to(p, 92)
                    item(hat, "The Apothecary gives you a hat that has seen a good many cures.")
                }
            }
        }
    }

    // ---- chores ----
    private fun working(p: Player): Boolean {
        if (at(p) >= 70) return true
        p.msg("It would be rude to interfere with somebody else's house.")
        return false
    }
    override fun hooks(on: Hooks) {
        place(BOB, 2826, 3441, roam = 2)
        place(NEITE, 2828, 3442, roam = 1)
        GameWorld.Pulser.submit(object : Pulse(50) {
            override fun pulse(): Boolean {
                for (p in core.game.world.repository.Repository.players) {
                    if (p == null || p.isArtificial || at(p) != 70 || flag(p, "patch") !in 4..7) continue
                    if (patch(p) >= 8) {
                        flag(p, "patch", 8)
                        p.msg("Unferth's potatoes must be ready by now.")
                    }
                    chore(p)
                }
                return false
            }
        })
        on.npc(UNFERTH, 2656, 2657, 2658, 2659) { p, n -> unferth(p, n) }
        on.npc(HILD) { p, n -> hild(p, n) }
        on.npc(BOB) { p, n -> bob(p, n) }
        on.npc(NEITE) { p, n -> talk(p, n) {
            if (!p.catspeak()) npc("Miaow.") else npc("Bob does the talking. I do the thinking.")
        } }
        on.npc(GERTRUDE) { p, n -> gertrude(p, n) }
        on.npc(RELDO) { p, n -> reldo(p, n) }
        on.npc(SPHINX) { p, n -> sphinx(p, n) }
        on.npc(APOTHECARY) { p, n -> apothecary(p, n) }
        on.item(ENCHANTED, opt = "open") { p, _ -> locate(p) }
        on.item(CHORES, opt = "read") { p, _ -> scene(p) {
            say("TIDY HOUSE: make the bed.<br>WARM HUMAN: logs in the fireplace, then light them.".replace("<br>", " "))
            say("FEED HUMAN: see the recipe in the bookcase. Table, not floor.")
            say("TIDY HUMAN: he sheds. Use shears.")
            say("TEND GARDEN: rake the weeds, sow four potato seeds, and wait.")
        } }
        on.item(RECIPE, opt = "read") { p, _ -> p.tell("UNFERTH'S FAVOURITE SUPPER. One whole chocolate cake. One bucket of milk, poured. Serve at the table. Do not lick.") }
        on.obj(9443, opt = "search") { p, _ ->
            if (at(p) < 70 || p.owns(RECIPE)) p.tell("The shelves are full of books about famous cats.")
            else { if (p.room()) { p.give(RECIPE); p.msg("You find a recipe between two books about cats.") }; true }
        }
        val patches = ids(9399, 9400, 9401, 9402, 9403)
        on.useOnObj(ids(5341), patches) { p, _, _ ->
            if (!working(p)) return@useOnObj true
            val v = flag(p, "patch")
            if (v >= 3) p.msg("The patch doesn't need weeding.")
            else { animate(p, 2273); flag(p, "patch", v + 1); p.msg(if (v == 2) "The patch is clear of weeds." else "You rake up some of the weeds."); chore(p) }
            true
        }
        on.useOnObj(ids(5318), patches) { p, _, _ ->
            if (!working(p)) return@useOnObj true
            val v = flag(p, "patch")
            when {
                v < 3 -> p.msg("The patch needs weeding first.")
                v > 3 -> p.msg("The potatoes are already planted.")
                !p.holds(5343) -> p.msg("You need a seed dibber to plant these.")
                !p.holds(5318, 4) -> p.msg("You need four potato seeds to fill the patch.")
                p.take(5318, 4) -> {
                    animate(p, 2291)
                    flag(p, "patch", 4); flag(p, "sown", now())
                    p.msg("You plant four potato seeds. They should take about twenty minutes to grow.")
                    chore(p)
                }
            }
            true
        }
        on.obj(9437, 9438, opt = "make") { p, _ ->
            if (at(p) < 70) p.think("I'm not making a stranger's bed without a very good reason.")
            else { if (!has(p, "bed")) { animate(p, 827); flag(p, "bed", 1); p.msg("You make the bed and plump up the pillow."); chore(p) }; true }
        }
        val hearth = ids(9439, 9440, 9441, 9442)
        on.useOnObj(ids(1511, 1521, 1519, 1517, 1515, 1513), hearth) { p, u, _ ->
            if (!working(p)) return@useOnObj true
            if (flag(p, "fire") > 0) p.msg("There's enough wood in the fireplace.")
            else if (p.take(u.id)) { animate(p, 827); flag(p, "fire", 1); p.msg("You stack some logs in the fireplace."); chore(p) }
            true
        }
        on.useOnObj(ids(590), hearth) { p, _, _ ->
            if (!working(p)) return@useOnObj true
            when (flag(p, "fire")) {
                0 -> p.msg("There's nothing in the fireplace to burn.")
                1 -> { animate(p, 733); flag(p, "fire", 2); p.msg("The logs catch, and the room begins to warm up."); chore(p) }
                else -> p.msg("The fire's already lit.")
            }
            true
        }
        val tables = ids(9430, 9431, 9432, 9433, 9434, 9435)
        for ((food, bit) in listOf(1927 to 1, 1897 to 2)) on.useOnObj(ids(food), tables) { p, _, _ ->
            if (!working(p)) return@useOnObj true
            val v = flag(p, "table")
            if (v and bit != 0) p.msg("There's already some of that on the table.")
            else if (p.take(food)) {
                animate(p, 827)
                if (food == 1927) p.give(1925)
                flag(p, "table", v or bit)
                p.msg(if (bit == 1) "You pour the milk into a glass and set it on the table." else "You set the cake on the table.")
                chore(p)
            }
            true
        }
        on.obj(*tables, opt = "inspect") { p, _ ->
            p.tell(when (flag(p, "table")) { 0 -> "The table is bare."; 1 -> "There's a glass of milk on the table."; 2 -> "There's a chocolate cake on the table."; else -> "A chocolate cake and a glass of milk. Unferth will be happy." })
        }
        on.useOnNpc(ids(1735, 5603), ids(UNFERTH, 2656, 2657, 2658, 2659)) { p, _, n ->
            if (at(p) != 70) return@useOnNpc p.think("I don't think he'd like that.")
            val v = flag(p, "hair")
            if (v >= SHAVED) p.msg("There's nothing left to cut.")
            else {
                animate(p, 893)
                flag(p, "hair", v + 1)
                sendChat(n, listOf("Is there a draught in here?", "Something tickles.", "I do feel light-headed.", "My hat's got bigger.")[v])
                if (v + 1 == SHAVED) p.msg("Unferth is as smooth as an egg.")
                chore(p)
            }
            true
        }
        on.item(PRESENT, opt = "open") { p, _ ->
            if (p.room(2) && p.take(PRESENT)) {
                p.give(LAMP, 2)
                p.give(MOUSE)
                p.msg("Inside are two antique lamps and a slightly chewed toy mouse.")
            }
            true
        }
        lamp(on, LAMP, 2500, 30)
    }
}
