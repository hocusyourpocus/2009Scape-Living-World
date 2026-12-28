package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object TrollRomance : LwQuest(Quests.TROLL_ROMANCE, 2, 126) {
    override val key = "romance"
    override val start = "I can start this quest by speaking to !!Ug?? in the !!Troll Stronghold??."
    override val log = listOf(
        10 to "Ug pines for !!Aga??. I should find out how she feels about him.",
        20 to "Aga is waiting for !!Arrg?? to bring her a Trollweiss flower. I should tell Ug.",
        30 to "!!Tenzing?? the Sherpa may know where Trollweiss grows.",
        40 to "!!Dunstan?? in Burthorpe can build a sled. He needs a yew or maple log, an iron bar and a rope.",
        50 to "The sled needs wax: mix swamp tar with a bucket of wax in a cake tin. Then cross the ice cave north of Trollheim, ride down the slope and pick a !!Trollweiss??.",
        60 to "Ug is afraid of !!Arrg??. I need to deal with him.",
        70 to "Arrg is beaten. !!Ug?? will want to know.",
        100 to "Ug gave Aga her flower, and she seems to know his name now."
    )
    private const val UG = 1553
    private const val AGA = 1554
    private const val ARRG = 1555
    private const val TENZING = 1071
    private const val DUNSTAN = 1082
    private const val SLED = 4083
    private const val RIDEABLE = 4084
    private const val WAX = 4085
    private const val FLOWER = 4086
    private const val TIN = 1887
    private const val TAR = 1939
    private const val BEESWAX = 30
    private const val ROPE = 954
    private const val IRON = 2351
    private val timber = intArrayOf(1517, 1515)

    override fun extra(p: Player) = if (at(p) != 50) emptyList() else listOfNotNull(
        if (!p.owns(SLED) && !p.owns(RIDEABLE)) "Dunstan can make another sled if I bring the materials." else null,
        if (p.owns(FLOWER)) "I have the flower and should take it to Ug." else null
    )

    override fun reward(r: Reward) {
        r.xp(Skills.AGILITY, 8000)
        r.xp(Skills.STRENGTH, 4000)
        r.item(1617, 1, "An uncut diamond")
        r.item(1619, 2, "Two uncut rubies")
        r.item(1621, 4, "Four uncut emeralds")
        r.text("The Trollweiss slopes")
        r.icon(FLOWER)
    }

    private fun ug(p: Player, n: NPC) = talk(p, n) {
        mood = Face.OLD_SAD
        when (at(p)) {
            0 -> {
                npc("Hhhnnn... sniff... go 'way. Ug busy leaking.")
                if (ask("What's the matter, big fella?", "Ha! A troll in tears!") == 2)
                    return@talk npc("Ug leak on YOU in minute. Go 'way!", Face.OLD_ANGRY1)
                npc("It Aga. Aga got lovely big arms. Lovely flat head. Ug look at Aga and tummy go funny, and Ug not even eat anyone yet.")
                npc("But Aga like Arrg. Arrg strongest troll there is. Arrg squash Ug flat if Ug say hello to Aga.")
                when (ask("You'll get over it.", "Have you tried telling her?", "Could I do anything to help?")) {
                    1 -> return@talk npc("Ug not get over it. It too tall.")
                    2 -> return@talk npc("Ug try. Ug say 'hhhrrg' and fall down stairs.")
                }
                if (!checkStart(p)) return@talk
                to(p, 10)
                npc("Little human help Ug? Go see Aga up in north end. Find out if Aga ever think 'bout Ug. Not tell her Ug ask!")
            }
            10 -> npc("Human seen Aga yet? She up north end, being lovely.")
            20 -> {
                me("I spoke to Aga. She's waiting for Arrg to bring her a flower called Trollweiss.")
                npc("Trollweiss! Prettiest smell in whole world. It grow where no troll can walk. Ug finished. Ug doomed.")
                me("Arrg hasn't got one either. What if you gave it to her first?")
                npc("Then she look at Ug! But Ug not know where it grow.")
                me("Leave that part to me. There must be somebody who knows these mountains.")
                to(p, 30)
                npc("Human kind. When Ug hungry, Ug eat human last.")
            }
            30, 40 -> npc("Human got Trollweiss? No? Then Ug go on leaking.")
            50 -> {
                if (!p.holds(FLOWER)) return@talk npc("Human got Trollweiss? No? Then Ug go on leaking.")
                me("One Trollweiss, slightly windswept.")
                npc("Ohhh. It stink so beautiful!", Face.OLD_HAPPY)
                npc("But... Arrg see Ug give flower. Arrg pull Ug legs off. Ug need legs for kneeling down.")
                if (!p.take(FLOWER)) return@talk
                to(p, 60)
                me("So you need Arrg taken care of as well.")
                npc("Ug not want to ask. But yes.")
            }
            60 -> npc("Arrg still up there. Ug hear him stomping. Ug stay here till stomping stop.")
            70 -> {
                me("Arrg won't be giving you any more trouble.")
                npc("Little human beat ARRG? Ug not believe! Ug believe! Ug go see Aga right now!", Face.OLD_HAPPY)
                npc("Here, have pretty rocks. Ug was saving for snack.")
                if (p.room(3)) complete(p)
            }
            else -> npc("Aga say Ug have nice ears. NICE EARS! Ug never wash them again. Ug never wash them before, too.", Face.OLD_HAPPY)
        }
    }

    private fun aga(p: Player, n: NPC) = talk(p, n) {
        mood = Face.OLD_NORMAL
        when {
            at(p) in 10..20 -> {
                npc("What human want? Aga busy waiting.")
                when (ask("You're, er, a very large lady.", "Is there a special troll in your life?", "I should be going.")) {
                    1 -> npc("Aga know. Aga eat plenty goat. Human got nice manners for dinner.")
                    2 -> {
                        npc("Arrg! He biggest and loudest. He say he bring Aga a Trollweiss, and then Aga be his.")
                        npc("That long time ago. Aga still waiting. Maybe Arrg lost.")
                        to(p, 20)
                        if (ask("I won't keep you, then.", "What do you make of Ug?") == 2)
                            npc("What an Ug? Is it food?")
                    }
                }
            }
            at(p) in 30..99 -> {
                npc("Human back. Human seen Arrg with flower?")
                if (ask("I should be going.", "What do you make of Ug?") == 2) npc("Ug... Ug... No. Not ring bell. Unless it bell noise.")
            }
            done(p) -> npc("Ug bring Aga flower. It smell of dead goat. Aga so happy!", Face.OLD_HAPPY)
            else -> npc("Aga waiting. Human go wait somewhere else.")
        }
    }

    private fun fight(p: Player) {
        if (p.fighting()) return
        p.go(2913, 3608)
        Foe(1556, at(2913, 3615), p, 150, 90, onDeath = {
            to(p, 70)
            scene(p) {
                mood = Face.OLD_SAD
                npc(1556, "Stop! Stop hitting! Arrg give up! Aga not worth this many lumps!")
                me("Then leave Ug and Aga alone.")
                npc(1556, "Yes, yes. Arrg got four other girlfriends anyway.")
            }
        }).begin()
    }

    private fun arrg(p: Player, n: NPC) = talk(p, n) {
        mood = Face.OLD_ANGRY1
        when {
            at(p) == 60 -> {
                npc("Tiny human again. What it want?")
                when (ask("I'm here to finish you, Arrg.", "Aga can do better than you.", "I should be going.")) {
                    1 -> npc("Har har har! Good! Arrg bored. We do it in arena, where there room for bits.")
                    2 -> {
                        npc("Arrg not understand girls. They want flower. They want talking. It make Arrg head hurt.")
                        me("Perhaps you'd like to settle this outside?")
                        npc("Hitting! Arrg understand hitting! Come to arena!")
                    }
                    else -> return@talk
                }
                fight(p)
            }
            at(p) in 10..59 -> {
                npc("Arrg strongest! What tiny human want?")
                when (ask("How did you get to be so strong?", "What about Aga's flower?", "I should be going.")) {
                    1 -> npc("Eat lots of tiny humans who ask questions.")
                    2 -> {
                        npc("Flower for which one? Arrg promise lots of girls lots of flowers.")
                        me("The Trollweiss. For Aga.")
                        npc("Oh, that. Arrg not know where it grow. Arrg just say it to make her stop talking.")
                    }
                }
            }
            at(p) >= 70 -> npc("Arrg not want more hitting. Arrg got headache.", Face.OLD_SAD)
            else -> npc("Go 'way before Arrg get peckish.")
        }
    }

    private fun tenzing(p: Player, n: NPC): Boolean {
        if (at(p) !in 30..50) return false
        return talk(p, n) {
            npc("Welcome back, traveller. What brings you up here?")
            when (ask("I want to buy some climbing boots.", "What is it that a Sherpa does?", "How did you learn of the secret way?",
                "Do you know where Trollweiss grows?", "Nothing, thanks.")) {
                4 -> {
                    npc("A rare one. It clings to a single ledge on the far side of the ice trolls' country, north of Trollheim.")
                    npc("A cave runs through from the north-west of the stronghold. Beyond it the snow is so deep and steep that nobody walks it. You would sink, or you would slide.")
                    npc("If sliding cannot be avoided, I would slide on purpose. Take a sled.")
                    if (at(p) == 30) to(p, 40)
                    when (ask("Sleds are for children! Isn't that dangerous?", "Where would I get a sled?", "Thank you. I'll be on my way.")) {
                        1 -> npc("Of course it is dangerous. You wish to steal a flower from under the noses of ice trolls. The sled is the sensible part.")
                        2 -> npc("I have no tools for it here. Dunstan, the smith in Burthorpe, builds a good solid frame. Ask him what he needs.")
                    }
                }
                5 -> npc("Then mind the ice on your way down.")
                else -> usual(p, n)
            }
        }
    }

    private suspend fun Talk.sledHelp() {
        while (true) when (ask("Where do I get the wax?", "Where can I find swamp tar?", "Is there anything else I need?", "Thanks, goodbye.")) {
            1 -> npc("Bees, usually. Wear something thick and smoke them out of the hive first. A bucket will hold the wax.")
            2 -> npc("The swamp south of Lumbridge is full of it. Follow your nose.")
            3 -> npc("Something to mix it in. An old cake tin does nicely. Not one you're fond of.")
            else -> return
        }
    }
    private suspend fun Talk.build() {
        val log = timber.firstOrNull { p.holds(it) }
        if (log == null || !p.holdsAll(IRON, ROPE)) {
            npc("I can't build a sled out of good wishes. I need one yew or maple log, an iron bar for the runners and a rope to steer with.")
            return
        }
        if (!p.take(log) || !p.take(IRON) || !p.take(ROPE)) return
        p.give(SLED)
        to(p, 50)
        item(SLED, "Dunstan shapes the timber, fits the runners and knots the rope. He hands you a sled.")
        npc("There. It won't run on bare iron, mind. Mix some wax with swamp tar and rub it into the runners before you ride.")
        sledHelp()
    }
    private fun dunstan(p: Player, n: NPC): Boolean {
        if (at(p) !in 40..50) return false
        return talk(p, n) {
            npc("Hello again! What can I do for you?")
            when (ask("I'd like to talk about a quest.", "I'd like to talk about something else.", "Nothing, thanks.")) {
                1 -> {
                    if (at(p) == 50) {
                        if (p.owns(SLED) || p.owns(RIDEABLE)) {
                            npc("How's the sled? Remember to wax those runners.")
                            sledHelp()
                        } else {
                            me("I've lost the sled.")
                            npc("Lost it? It's as big as you are! Well, bring me the parts and I'll make another.")
                            build()
                        }
                        return@talk
                    }
                    if (has(p, "asked")) return@talk build()
                    if (ask("How is your son these days?", "I need a sled.") == 1)
                        return@talk npc("Busy, and proud of it. He writes when he remembers. Thank you for asking.")
                    npc("A sled? You? Aren't you a bit big to be playing in the snow?")
                    if (ask("You're never too old to go sledding!", "You're right. Forget it.") == 2) return@talk
                    flag(p, "asked", 1)
                    npc("Ha! True enough. I'd have one myself if my knees allowed.")
                    npc("Bring me one yew or maple log, an iron bar for the runners and a rope to steer with, and I'll knock one together.")
                }
                2 -> usual(p, n)
            }
        }
    }

    /** Runs the sled down the long slope, then sets the rider down at the bottom. */
    private fun slide(p: Player, x: Int, y: Int): Boolean {
        if (!p.wearing(RIDEABLE)) {
            return p.tell(if (p.holds(RIDEABLE)) "You need to be riding the sled first." else if (p.holds(SLED)) "The runners are bare iron. They need waxing before this sled will go anywhere."
            else "It's far too steep to walk down. You need a sled.")
        }
        if (p.now(Skills.AGILITY) < 28) return p.tell("You need 28 Agility to steer a sled down here.")
        return scene(p) {
            wait(1)
            p.go(2580, 5434)
            wait(2)
            forceMove(p, at(2580, 5434), at(2580, 5392), 0, 180, core.game.world.map.Direction.SOUTH, 1468)
            wait(9)
            p.go(x, y)
            wait(1)
            // Better riders keep their balance more often. A spill bruises, but never kills.
            if ((0 until 100).random() >= 40 + p.now(Skills.AGILITY) / 2) {
                if (p.skills.lifepoints > 6) impact(p, (1..4).random())
                me("Ow. I think I found a rock.", Face.SAD)
            } else p.msg("You coast to a stop at the foot of the slope.")
        }
    }

    override fun hooks(on: Hooks) {
        on.npc(UG) { p, n -> ug(p, n) }
        on.npc(AGA) { p, n -> aga(p, n) }
        on.npc(ARRG) { p, n -> arrg(p, n) }
        on.npc(TENZING) { p, n -> tenzing(p, n) }
        on.npc(DUNSTAN) { p, n -> dunstan(p, n) }
        on.useOnNpc(ids(FLOWER), ids(UG)) { p, _, n -> ug(p, n) }
        on.useOnNpc(ids(FLOWER), ids(AGA)) { p, _, _ ->
            if (at(p) !in 50..99) false else p.think("If I give it to her, she'll be after me instead of Ug. Better not.")
        }
        on.useOnItem(TAR, BEESWAX) { p, _, _ ->
            if (!p.holds(TIN)) p.tell("You need a cake tin to mix these in.")
            else {
                if (p.take(TAR) && p.take(BEESWAX) && p.take(TIN)) {
                    p.give(1925)
                    p.give(WAX)
                    p.msg("You stir the tar into the wax. It smells like a road.")
                }
                true
            }
        }
        for (part in intArrayOf(TAR, BEESWAX)) on.useOnItem(part, TIN) { p, _, _ ->
            if (!p.holdsAll(TAR, BEESWAX)) p.tell("Sled wax takes swamp tar and a bucket of wax.")
            else {
                if (p.take(TAR) && p.take(BEESWAX) && p.take(TIN)) {
                    p.give(1925)
                    p.give(WAX)
                    p.msg("You stir the tar into the wax. It smells like a road.")
                }
                true
            }
        }
        on.item(RIDEABLE, opt = "ride") { p, i ->
            core.game.global.action.EquipHandler().handleEquip(p, i)
            true
        }
        on.useOnItem(WAX, SLED) { p, _, _ ->
            if (p.take(WAX) && p.take(SLED)) {
                p.give(RIDEABLE)
                p.give(TIN)
                p.msg("You work the wax into the runners until they shine.")
            }
            true
        }
        on.obj(5006, opt = "pick") { p, _ ->
            if (at(p) < 50) p.think("Such a delicate flower. I'll leave it be.")
            else {
                if (p.room()) {
                    animate(p, 827)
                    p.give(FLOWER)
                    p.msg("You pick a Trollweiss. The smell makes your eyes water.")
                }
                true
            }
        }
        on.obj(5015, opt = "slide") { p, o -> if (o.location.y > 3800) slide(p, 2788, 3793) else slide(p, 2797, 3731) }
        on.obj(5016, opt = "slide") { p, _ -> p.tell("The snow is too steep and loose to climb back up.") }
    }
}
