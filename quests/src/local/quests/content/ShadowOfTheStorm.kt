package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.InterfaceListeners
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.spell.DefaultCombatSpell
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import local.quests.*

object ShadowOfTheStorm : LwQuest(Quests.SHADOW_OF_THE_STORM, 1, 111) {
    override val key = "storm"
    override val start = "I can start this quest by speaking to !!Father Reen??, south of the bank in !!Al Kharid??. I should be ready to fight a !!level 100?? demon."
    override val log = listOf(
        10 to "Somebody means to summon the demon !!Agrith Naar??. I should take !!Silverlight?? to !!Father Badden?? in the ruins of !!Uzer??.",
        20 to "I have to get in with the summoners. !!Evil Dave?? guards their portal under the ruins, and wants to see somebody evil.",
        30 to "I'm in. !!Denath?? leads them, and I should talk to him.",
        40 to "I need a !!demonic sigil??, and I need to know why !!Josef?? ran away. The others in the throne room may help.",
        50 to "Josef took a book when he ran. The !!clay golem?? in the ruins might have seen what happened to him.",
        60 to "Josef hid the book in one of the four !!kilns?? around Uzer. I should bring it to !!Matthew??.",
        80 to "The words Denath taught us are back to front. !!Denath?? is waiting for me to lead the ritual, and I need a sigil.",
        90 to "Denath was Agrith Naar, and he has escaped. We need !!eight people?? to bring him back and finish him.",
        95 to "There are eight of us. When I have a sigil and the blackened Silverlight I should speak to !!Matthew??.",
        98 to "Agrith Naar is dead, and his blood has changed my sword.",
        100 to "Agrith Naar is dead, and Silverlight has become Darklight."
    )
    override fun extra(p: Player): List<String> = when (at(p)) {
        20 -> listOf("I must wear at least three black things, and hide the shine of Silverlight.")
        40 -> listOfNotNull(if (!p.owns(MOULD) && !p.owns(SIGIL)) "Somebody has a mould for the sigils. I need a silver bar to use with it." else null)
        90 -> listOfNotNull(
            "With me are Matthew, Jennifer and Patrick.",
            if (!has(p, "dave")) "Evil Dave ran for it, but he can't have gone far." else null,
            if (!has(p, "badden")) "Father Badden would need a sigil." else null,
            if (!has(p, "reen")) "Father Reen would need a sigil." else null,
            if (!has(p, "golem")) "The clay golem might count as a person, if it could pass the portal." else null
        )
        else -> emptyList()
    }

    private const val REEN = 2899
    private const val BADDEN = 2902
    private const val DENATH = 2904
    private const val ERIC = 2906
    private const val DAVE = 2910
    private const val MATTHEW = 2911
    private const val JENNIFER = 2913
    private const val TANYA = 2915
    private const val PATRICK = 2917
    private const val DEMON = 2919
    private const val GOLEM = 2927
    private val outsideGolem = intArrayOf(1907, 1908, 1909, 1910)
    private const val SILVERLIGHT = 2402
    private const val DYED = 6745
    private const val DARKLIGHT = 6746
    private const val MOULD = 6747
    private const val SIGIL = 6748
    private const val TOME = 6749
    private const val INK = 4622
    private const val MUSHROOM_PATCH = 6311
    private const val VIAL = 229
    private const val SILVER_BAR = 2355
    private const val IMPLEMENT = 4619
    private const val HALL = 14157
    private val words = listOf("Caldar", "Nahudu", "Agrith-Naar", "Camerinthum", "Tarren")

    override fun reward(r: Reward) {
        val s = combat.getOrNull(flag(r.p, "skill") - 1) ?: Skills.STRENGTH
        r.icon(DARKLIGHT)
        r.xp(s, 10000)
        r.text("Darklight")
    }
    private val combat = listOf(Skills.ATTACK, Skills.STRENGTH, Skills.DEFENCE, Skills.HITPOINTS, Skills.RANGE, Skills.MAGIC)

    // ---- the incantation ----
    /** The order Denath teaches, different for every character, stored as five digits. */
    private fun order(p: Player): List<Int> {
        if (!has(p, "words")) flag(p, "words", (1..5).shuffled().fold(0) { n, d -> n * 10 + d })
        return flag(p, "words").toString().map { it - '1' }
    }
    private fun spoken(o: List<Int>) = o.joinToString("... ") { words[it] } + "."
    /** The player says the five words one at a time. */
    private suspend fun Talk.chant(): List<Int> {
        val said = ArrayList<Int>()
        repeat(5) { said += ask(*words.toTypedArray(), title = "Say the ${listOf("first", "second", "third", "fourth", "last")[it]} word", speak = false) - 1 }
        animate(p, 1818)
        me(spoken(said))
        return said
    }

    // ---- who can be seen where ----
    private fun s(p: Player) = at(p)
    private fun cast(id: Int, x: Int, y: Int, dir: Direction = Direction.SOUTH, seen: (Player) -> Boolean) {
        val n = object : NPC(id, at(x, y)) { override fun isHidden(player: Player) = !seen(player) || super.isHidden(player) }
        n.direction = dir
        n.isNeverWalks = true
        n.init()
        n.isAggressive = false
    }
    private fun sync(p: Player) {
        val s = s(p)
        // 60 opens the kilns up for searching; 90 shows Eric where the roof came down on him.
        setVarbit(p, 1372, when { s in 50..69 -> 60; s in 90..99 -> 90; else -> 0 })
    }
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) {
        later(3) { if (p.isActive) { sync(p); if (s(p) == 98) ending(p) } }
    }
    private fun underground(p: Player) = p.location.x in 2700..2740 && p.location.y in 4875..4920
    private fun hall(p: Player) = p.location.x in 3536..3568 && p.location.y in 4940..4985

    // ---- the priests ----
    private fun reen(p: Player, n: NPC) = talk(p, n) {
        val s = s(p)
        when {
            s == 0 -> {
                npc("You there! You have the look of somebody who has fought a demon and walked away from it. Are you ${p.username.replaceFirstChar { it.uppercase() }}?")
                when (ask("That's me. What's the matter?", "No, you've got the wrong person.", title = "Start this quest?")) {
                    1 -> {
                        if (!checkStart(p)) return@talk npc("Hm. Forgive me, I took you for somebody with more experience of demons. I must keep looking.")
                        npc("Thank Saradomin. There's a man called Denath out in the ruins of Uzer. He's gathering dark wizards together to call up a demon named Agrith Naar.")
                        npc("We can't stop the summoning, but a demon that's been summoned can be killed. That needs you, and it needs Silverlight.")
                        to(p, 10)
                        silver(p)
                        npc("My colleague Father Badden is at the ruins already, keeping an eye on them. Go east across the desert and find him.")
                    }
                    else -> npc("Oh. Well, if you see them, tell them it's urgent. Terribly urgent.")
                }
            }
            s == 10 || s == 20 -> { silver(p); npc("Father Badden is in the ruins of Uzer, to the east. Please hurry.") }
            s in 30..89 -> npc("You're in among them? Saradomin protect you. Keep that sword hidden until you need it.")
            s in 90..94 && !has(p, "reen") -> {
                npc("Is it over? Did you kill it?")
                me("Not exactly. Denath was the demon, and he's got away. We need eight people for the ritual to call him back. I need you to be one of them.")
                npc("Take part in a demonic ritual? Me? You can't be serious!", Face.ANGRY)
                when (ask("Isn't this what you asked me to do?", "If you don't, those wizards will die.", "Don't be so simple-minded.")) {
                    1 -> npc("I asked YOU to do it. That's quite different. Although... I suppose it isn't, is it?")
                    2 -> npc("They brought it on themselves. But that isn't what I'm supposed to say, is it? Very well.")
                    else -> npc("Simple-minded! I... hm. I've sent you into that place and I won't set foot in it myself. You may have a point.")
                }
                if (!p.take(SIGIL)) return@talk npc("I shall need one of those sigils, I suppose? Bring me one, and I'll go.")
                flag(p, "reen", 1)
                item(SIGIL, "You give Father Reen a demonic sigil. He holds it by one corner.")
                npc("I shall be washing my hands for a week. I'll see you in the throne room.")
                gathered(p)
            }
            else -> npc("A demon walked, and now it doesn't. That's a good day's work for anyone.")
        }
    }
    /** Makes sure the player has a sword to do this with. */
    private suspend fun Talk.silver(p: Player) {
        if (p.owns(SILVERLIGHT) || p.owns(DYED) || p.owns(DARKLIGHT)) return
        me("I don't have Silverlight any more.")
        p.give(SILVERLIGHT)
        item(SILVERLIGHT, "Father Reen unwraps a sword from an altar cloth and hands it to you.")
        npc("It found its way to us. Things like that do. Please don't lose it a second time.")
    }

    private fun badden(p: Player, n: NPC) = talk(p, n) {
        val s = s(p)
        when {
            s < 10 -> npc("I'd not linger here if I were you. These ruins are a bad place just now.")
            s == 10 -> {
                npc("Who are you? What are you doing here?")
                if (ask("Father Reen sent me.", "I'm just passing through.") == 2) return@talk npc("Then pass. Quickly.")
                npc("At last! I was afraid nobody would come. You have the sword?")
                if (!p.owns(SILVERLIGHT) && !p.owns(DYED) && !p.owns(DARKLIGHT)) return@talk npc("You don't? Then go back to Reen and get it. There's no use facing a demon without it.")
                while (true) when (ask("Tell me about Agrith Naar.", "Who is Denath?", "What do you want me to do?")) {
                    1 -> npc("An old and very patient demon. When this city was alive its mages fought him with an army of golems, and the city still lost. Nobody has heard from him since, which is what worries me.")
                    2 -> npc("Nobody knows. He turned up here one day and started collecting unhappy wizards. He came to Uzer because there's a portal under the ruins, opened by some interfering adventurer, and beyond it is the demon's own throne room.")
                    else -> {
                        npc("Join them. Get inside, find out how the ritual works, and be standing there with Silverlight when the demon appears.")
                        when (ask("How can I do that?", "I could never join a demonic ritual!")) {
                            1 -> npc("I've no idea. I'm a priest! They have a young man guarding the portal, down the stairs. You'll have to convince him that you're one of them.")
                            2 -> npc("You'd be there to stop it. I'm sure that makes it all right. There's a young man guarding the portal, down the stairs. Convince him that you're one of them.")
                        }
                        to(p, 20)
                        return@talk
                    }
                }
            }
            s < 50 -> npc("Be careful in there. They have a boy at the bottom of the stairs who thinks he's wicked. He's not the one I'm afraid of.")
            s in 50..69 -> {
                me("Did you see a wizard running through here last night?")
                npc("I sleep in a tent and I sleep badly. I dreamed about fire. When I woke up I could smell burning. The golem never sleeps; try asking that.")
            }
            s in 70..89 -> npc("Back to front? Then I have been worrying about the wrong thing. Go on. I'll pray for you, for whatever it's worth in there.")
            s in 90..94 && !has(p, "badden") -> {
                me("Denath was Agrith Naar all along. We've sent him home, and now we have to call him back to kill him. It takes eight people, and I'm short of a few.")
                npc("Then you had better count me in. I've been sitting out here being useless for long enough. Don't I need one of those sigils?")
                if (!p.take(SIGIL)) return@talk me("You do. I'll come back with one.")
                flag(p, "badden", 1)
                item(SIGIL, "You give Father Badden a demonic sigil.")
                npc("Horrible little thing. I'll go down now, before I can think about it.")
                gathered(p)
            }
            else -> npc("I shall sleep properly tonight. Thank you.")
        }
    }

    // ---- the golem ----
    private fun golem(p: Player, n: NPC): Boolean {
        val s = s(p)
        if (s !in 10..99) return false
        if (hall(p)) return talk(p, n) { npc("Strength... failing. Function of speech retained. That will be sufficient.") }
        return talk(p, n) {
            if (s in 90..94 && !has(p, "golem")) {
                if (has(p, "opened")) {
                    npc("Restriction removed. I am able to enter the portal. The demon was my purpose. I will assist.")
                    flag(p, "golem", 1)
                    say("The golem walks towards the stairs, very slightly faster than usual.")
                    return@talk gathered(p)
                }
                me("We need eight people to summon the demon and kill it for good. Will you be one of them?")
                npc("The demon must be defeated. But golems are unable to enter the portal.")
                me("Why not?")
                npc("Unknown. The instruction is part of me.")
                me("Then I could take the instruction out.")
                return@talk npc("That is acceptable. My head opens. You have the means.")
            }
            if (s in 50..69) {
                me("Did you see anything last night?")
                npc("Two persons. The first person ran from the stairs, carrying a book. He put the book into a kiln. The second person came after him and made fire. The first person stopped functioning.")
                me("Denath killed him. Which kiln was it?")
                npc("Unknown. There are four kilns in this city and all of them are broken. I do not look at broken things if I can avoid it.")
                return@talk to(p, 60)
            }
            when (ask("Why doesn't Father Badden like you?", "Do you know anything about the dark wizards?")) {
                1 -> npc("He says that only his god should make living things. I was made by a potter. I do not think that this was my fault.")
                2 -> npc("They go down the stairs and they do not come up. I feel dread. I was not aware that I could feel dread.")
            }
        }
    }
    private fun open(p: Player): Boolean {
        if (s(p) !in 90..94 || has(p, "golem")) return false
        if (has(p, "opened")) return p.tell("You've already taken out the scroll that kept the golem away from the portal.")
        flag(p, "opened", 1)
        return p.shows(IMPLEMENT, "You turn the implement and the golem's skull swings open. Among the scrolls inside is one forbidding it to use the portal. You take it out.")
    }

    // ---- Evil Dave ----
    private val black = setOf(426, 428, 546, 548, 581, 1017, 1019, 6106, 6107, 6108, 6109, 6110, 6111, 10607, 10634, DARKLIGHT) + (4099..4107 step 2)
    private fun evil(p: Player) = p.equipment.toArray().filterNotNull().count { i ->
        val name = i.name.lowercase()
        i.id in black || name.startsWith("black ") && listOf("(t)", "(g)", "(h").none { it in name } && "ele'" !in name
    }
    private fun dave(p: Player, n: NPC): Boolean {
        val s = s(p)
        if (!underground(p) && !hall(p) && p.cell() == null || s !in 10..99) return false
        return talk(p, n) {
            if (s < 30) {
                npc("Halt! None shall pass! Not unless they're evil, anyway.")
                val o = listOfNotNull("Let me through that portal.", "Where did you get those robes?", if (s >= 20) "I want to join your group." else null, "Oh, nothing.")
                when (ask(*o.toTypedArray()).let { if (s < 20 && it == 3) 4 else it }) {
                    1 -> npc("No way! That's our portal. I'm evil and I say no.")
                    2 -> npc("Wicked, aren't they? One of the wizards dyed them for me. He mashed up some of the black mushrooms that grow round here. You could do anything with it. Swords, even.")
                    3 -> {
                        npc("You've got to be evil to join. Are you evil?")
                        if (ask("I'm evil.", "Never mind. I'm not evil.") == 2) return@talk npc("Then go away. You're cramping my style.")
                        if (evil(p) < 3) return@talk npc("You don't look evil. Evil people wear black. Come back when you've got at least three black things on.")
                        if (p.holds(SILVERLIGHT) || p.wearing(SILVERLIGHT)) return@talk npc("What's that shiny sword? That's a hero's sword, that is! You're not evil at all!", Face.ANGRY)
                        if (!p.holds(DYED) && !p.wearing(DYED)) return@talk npc("Good outfit. But every proper villain carries a black sword. Get a black sword, and then we'll talk.")
                        npc("Whoa. Black clothes, and a black sword. That is so evil. Come on, I'll introduce you to Denath.")
                        to(p, 30)
                        p.go(3552, 4951)
                        wait(1)
                        denathIntro(p)
                    }
                    else -> npc("Yeah, you'd better say nothing.")
                }
                return@talk
            }
            if (s >= 90 && !has(p, "dave")) {
                npc("I'm not going back in there! Did you see what happened to Eric? The roof came down on him!", Face.AFRAID)
                while (true) when (ask("What happened to you all?", "You have to come back to the throne room.", "I thought you were evil.")) {
                    1 -> npc("Eric and Tanya and me, we just ran for it. Then there were these ghosts, and Tanya was laughing at them, and then she wasn't. And then the roof. I want to go home. My mum doesn't even know I'm here.", Face.SAD)
                    2 -> {
                        npc("No way. That was real evil. I only like the other sort.")
                        me("If we don't finish him, Agrith Naar will come back on his own. Then where will you hide?")
                        npc("Oh. Under my bed won't do, will it? All right. I'll come. Here, I picked up Eric's sigil. I didn't want to leave it with him.")
                        flag(p, "dave", 1)
                        p.give(SIGIL)
                        item(SIGIL, "Evil Dave gives you Eric's sigil and runs for the portal before he can change his mind.")
                        return@talk gathered(p)
                    }
                    else -> npc("I am! I'm dead evil! ...It's a lot easier when nobody's being squashed.")
                }
            }
            if (s >= 90) return@talk npc("Can we get this over with? I've gone right off being evil.")
            npc("This is brilliant, isn't it? A real demon! We're all going to be so evil!")
            chatter("Yeah! I can't wait!", "Do you know where the sigil mould is?", "What happened to Josef?", p, "Nice! Hey, somebody's had all the gems out of that throne. That's pretty evil.", "Matthew's got it, I think. He looks after that sort of thing.", "He left last night. Denath says he was a coward. I heard running, and then a bang.")
        }
    }
    private suspend fun Talk.chatter(a: String, b: String, c: String, p: Player, x: String, y: String, z: String) {
        val o = listOfNotNull(a, if (s(p) == 40) b else null, if (s(p) == 40) c else null)
        when (ask(*o.toTypedArray())) { 1 -> npc(x); 2 -> npc(y); else -> npc(z) }
    }

    // ---- the throne room ----
    private suspend fun Talk.denathIntro(p: Player) {
        npc(DAVE, "Denath! I've found somebody evil!")
        npc(DENATH, "So I see. Welcome. We lost a member last night, and the ritual needs eight. When it is done, Agrith Naar will grant each of us a wish.")
        denathMenu(p)
    }
    private suspend fun Talk.denathMenu(p: Player) {
        while (true) when (ask("Isn't this wrong?", "How do you know it will work?", "Why did Josef run away?", "What do I have to do?")) {
            1 -> npc(DENATH, "Right and wrong are fences for the weak. You climbed over them on your way in. Don't look back now.")
            2 -> npc(DENATH, "I have bound the demon with spells of my own. He'll do exactly what I would do in his place.")
            3 -> npc(DENATH, "He was a coward. He won't be troubling us again.")
            else -> {
                npc(DENATH, "You must learn the words. Listen carefully, for the order matters: ${spoken(order(p))}")
                npc(DENATH, "You'll also need a demonic sigil, made out of silver. One of the others has the mould. Come back when you have it.")
                to(p, 40)
                return
            }
        }
    }
    private fun denath(p: Player, n: NPC) = talk(p, n) {
        when (s(p)) {
            30 -> { npc("Ah, our new recruit."); denathMenu(p) }
            in 40..79 -> {
                npc("Practise the incantation, and make sure you have a sigil.")
                if (ask("I've forgotten the words.", "I'll keep practising.") == 1) npc("Forgotten them? Write it on your arm if you must! ${spoken(order(p))}", Face.ANGRY)
            }
            80 -> {
                npc("We're all here at last. You shall have the honour of leading the incantation. Are you ready?")
                if (ask("I'm ready.", "Not yet. What were the words again?") == 2) return@talk npc("${spoken(order(p))} Don't make me say it again.")
                if (!p.holds(SIGIL)) return@talk npc("Where is your sigil? The ritual is nothing without it. Make one, and hurry.")
                npc("Then take your place in the circle, and speak.")
                val said = chant()
                if (said != order(p)) return@talk npc("Nothing. That was wrong! Think, and do it again.", Face.ANGRY)
                sendGraphics(110, at(3552, 4958))
                say("One after another, the others repeat your words. The air in the middle of the circle begins to turn.")
                npc("Yes! I can feel it! The way is... no. No! Not THAT way! What have you done?", Face.ANGRY)
                say("Denath is dragged backwards into the light. For a moment his shadow on the wall has horns. Then he's gone, and his sigil lies on the floor.")
                to(p, 90)
                drop(p, SIGIL, 3552, 4957)
                npc(TANYA, "He... he's... I'm leaving!", Face.AFRAID)
                npc(DAVE, "Me too!", Face.AFRAID)
                say("Tanya, Eric and Evil Dave run for the portal.")
                explain(p)
            }
        }
    }
    private suspend fun Talk.explain(p: Player) {
        npc(MATTHEW, "The book was right. Denath WAS Agrith Naar. A mage called Ellemar trapped him here in a man's shape when the city fell. He wasn't trying to summon a demon. He was trying to get home, and we've just sent him.")
        me("Then he's free. He could come back whenever he likes, with his full strength.")
        npc(MATTHEW, "Unless we call him first, while he's still weak, and you kill him. The words have to go the other way this time, the way they are in the book. But it takes eight people, all with sigils, and there are only four of us left.")
        npc(MATTHEW, "Take the sigil he dropped. See who you can find outside. Anybody. We can't be choosy.")
    }
    private fun matthew(p: Player, n: NPC) = talk(p, n) {
        val s = s(p)
        when {
            s < 40 -> npc("You should talk to Denath before anyone else. He likes to be first.")
            s == 40 || s == 50 -> {
                npc("Oh, hello. You're the new one.")
                when (ask("Am I Josef's replacement?", "Do you have the sigil mould?", "What happened to Josef?")) {
                    1 -> npc("I suppose you are. I wish somebody would tell us things. Denath says one thing to me and another to Jennifer, and he smiles the whole time.")
                    2 -> npc("Jennifer has it. She said she'd look after it.")
                    3 -> {
                        npc("Keep your voice down. Denath says he ran away, and he did run. But I saw him take a book from beside the throne first. He looked terrified. And Denath went after him.")
                        npc("I'd dearly like to know what's in that book. If you can find out where he went, bring it to me and not to Denath. Something outside might have seen him.")
                        to(p, 50)
                    }
                }
            }
            s in 60..69 -> {
                npc("Did you find Josef's book?")
                if (!p.holds(TOME)) return@talk me("Not yet.")
                me("It was in a kiln. Denath caught up with him.")
                item(TOME, "Matthew turns the pages, slowly at first and then very quickly.")
                npc("This is the incantation. It's the same five words, but Denath's taught it to us BACKWARDS. Said the right way round it summons a demon. The wrong way round, it must send one home. Why would he want that?")
                me("Because he's the one who wants to go home?")
                to(p, 80)
                if (p.holds(DYED) || p.wearing(DYED)) npc("If you're right, we need to see it. You have that sword. Let him have his ritual, exactly the way he taught us, and be ready.")
                else npc("If you're right, somebody will need to fight him. Fetch that black sword of yours. I'll keep him talking until you're back.")
            }
            s in 70..80 -> npc("Say it the way Denath taught us. Let's see what he really wants. He's waiting for you.")
            s == 90 -> {
                npc("Four of us, and we need eight. Have you had any luck?")
                if (ask("I'm still looking.", "Tell me again what happened.") == 2) explain(p)
                else {
                    if (!p.owns(SIGIL)) npc("If you've run out of sigils, make some more. Jennifer still has the mould.")
                    npc("There were priests out there, weren't there? And something made of clay? And Evil Dave can't have run far. He never does.")
                }
            }
            s == 95 -> {
                npc("Eight of us. I never thought you'd do it. Are you ready to begin?")
                if (ask("I'm ready.", "Give me a moment.") == 2) return@talk npc("Take it. We won't get another.")
                if (!p.holds(SIGIL)) return@talk npc("You need a sigil yourself. Jennifer has the mould, if you have to make one.")
                if (!p.holds(DYED) && !p.wearing(DYED)) return@talk npc("Where's your sword? Nothing else will finish him.")
                if (p.familiarManager.hasFamiliar()) return@talk npc("Your friend there had better wait outside. We need exactly eight.")
                npc("Everyone, take your places! Remember, the right way round this time. The way it is in the book.")
                ritual(p)
            }
            else -> npc("He's really gone.")
        }
    }
    private fun ritual(p: Player) {
        val r = Room(p, HALL, at(3552, 4950))
        r.enter(3552, 4956)
        later(2) {
            if (p.cell() !== r) return@later
            val people = listOf(MATTHEW to (3550 to 4960), JENNIFER to (3553 to 4962), PATRICK to (3550 to 4962), DAVE to (3546 to 4958), REEN to (3557 to 4958), BADDEN to (3557 to 4957), GOLEM to (3546 to 4957))
                .map { (id, l) -> extra(r, p, id, r.loc(l.first, l.second)) }
            p.setAttribute("storm:people", people)
            call(p, r)
        }
    }
    private fun extra(r: Room, p: Player, id: Int, l: Location): NPC {
        val n = object : NPC(id, l) { override fun tick() { if (!p.isActive || p.cell() !== r) clear() else super.tick() } }
        n.isNeverWalks = true; n.isRespawn = false; n.init(); n.isAggressive = false
        return n
    }
    private fun call(p: Player, r: Room): Boolean = scene(p) {
        while (chant() != order(p).reversed()) npc(MATTHEW, "That wasn't it! It's Denath's words back to front. The last one first. Again!")
        say("Seven voices follow yours. Something enormous takes hold of the edge of the world and pulls itself up.")
        summon(p, r)
        npc(MATTHEW, "It worked! It's really hi-", Face.AFRAID)
        p.getAttribute<List<NPC>?>("storm:people")?.firstOrNull { it.id == MATTHEW }?.let { sendGraphics(76, it.location); it.clear() }
        say("The demon turns, and Matthew is gone in a burst of flame.")
        npc(DEMON, "WHO CALLED ME BACK?", Face.OLD_ANGRY1)
        me("I did.")
        p.getAttribute<Foe?>("lwq:foe")?.let { fight(p, it) }
    }
    private fun summon(p: Player, r: Room) {
        lateinit var f: Foe
        f = Foe(DEMON, r.loc(3551, 4958), p, 100, 82, CombatStyle.MELEE, weakTo = { _, st ->
            // Only the sword that was made for this can end it.
            val hit = (st?.estimatedHit ?: 0).coerceAtLeast(0) + (st?.secondaryHit ?: 0).coerceAtLeast(0)
            val last = hit >= f.skills.lifepoints
            if (last && !p.wearing(DYED)) { f.skills.lifepoints = maxOf(12, f.skills.lifepoints); false } else true
        }, refuse = "The demon's wounds close up again. Only Silverlight can finish it!") {
            if (p.isActive && p.cell() === r && s(p) == 95) { to(p, 98); blade(p); later(2) { ending(p) } }
        }
        f.begin(false)
        f.isWalks = false
        f.isNeverWalks = true
        f.properties.autocastSpell = DefaultCombatSpell(f)
    }
    /** He claws at anyone in reach, and burns those who stand off or pray against it. */
    private fun fight(p: Player, f: Foe) {
        f.attack(p)
        GameWorld.Pulser.submit(object : Pulse(3) {
            override fun pulse(): Boolean {
                if (f.dead || !f.isActive || !p.isActive || !p.fighting()) return true
                val close = p.location.x in f.location.x - 1..f.location.x + 3 && p.location.y in f.location.y - 1..f.location.y + 3
                val want = if (!close || p.prayer.get(PrayerType.PROTECT_FROM_MELEE)) CombatStyle.MAGIC else CombatStyle.MELEE
                if (f.properties.combatPulse.style != want) f.properties.combatPulse.style = want
                if (!close && p.prayer.get(PrayerType.PROTECT_FROM_MAGIC) && !p.locks.isMovementLocked) {
                    p.msg("An unseen hand drags you back to the demon!")
                    p.pulseManager.clear(); p.walkingQueue.reset()
                    p.teleport(f.location.transform(1, -1, 0))
                }
                if (!f.properties.combatPulse.isAttacking) f.attack(p)
                return false
            }
        })
    }
    private fun blade(p: Player) {
        if (p.wearing(DYED)) { p.equipment.replace(Item(DARKLIGHT), 3) } else if (p.take(DYED)) p.give(DARKLIGHT)
    }
    /** Offers the experience and finishes the quest. Asked again at login if the player leaves before choosing. */
    private fun ending(p: Player): Boolean = scene(p) {
        if (s(p) != 98) return@scene
        item(DARKLIGHT, "The demon's blood runs up the blade and sinks into the metal. Silverlight has turned dark, and it feels heavier with every heartbeat.")
        val names = listOf("Attack", "Strength", "Defence", "Hitpoints", "Ranged", "Magic")
        var pick = ask(*names.take(4).toTypedArray(), "More...", title = "What did the battle teach you?", speak = false)
        while (pick == 5) {
            val q = ask(names[4], names[5], "Back...", title = "What did the battle teach you?", speak = false)
            pick = if (q == 3) ask(*names.take(4).toTypedArray(), "More...", title = "What did the battle teach you?", speak = false) else 10 + q
        }
        flag(p, "skill", if (pick > 10) pick - 6 else pick)
        p.cell()?.leave()
        complete(p)
    }

    private fun jennifer(p: Player, n: NPC) = talk(p, n) {
        val s = s(p)
        if (s >= 90 && s < 100) {
            if (!p.owns(MOULD) && ask("Do you still have the mould?", "Hold on. We'll finish this.") == 1) return@talk mould(p)
            return@talk npc("I understood nothing. I see that now.")
        }
        if (s >= 100) return@talk npc("I think I should like to go and live somewhere with grass.")
        npc("You don't understand, do you?")
        val o = listOfNotNull("What?", if (s in 40..80) "Do you have the sigil mould?" else null, if (s in 40..80) "What happened to Josef?" else null)
        when (ask(*o.toTypedArray())) {
            1 -> {
                npc("You see? You don't understand.")
                while (ask("What don't I understand?", "I'll leave you to it.") == 1) npc("If you understood, you wouldn't have to ask.")
            }
            2 -> mould(p)
            else -> npc("He didn't understand!", Face.ANGRY)
        }
    }
    private suspend fun Talk.mould(p: Player) {
        if (p.owns(MOULD)) return npc("I gave it to you already. Do try to understand.")
        if (!p.room()) return npc("Your hands are full. Come back when they're empty.")
        p.give(MOULD)
        item(MOULD, "Jennifer gives you the mould for the demonic sigils.")
        npc("Put a silver bar in it, in any furnace. Even you can understand that.")
    }
    private fun simple(p: Player, n: NPC) = talk(p, n) {
        val s = s(p)
        when (n.id) {
            PATRICK -> {
                if (s >= 100) return@talk npc("No wishes, no dragon longsword, and no gems. At least I'm alive, I suppose. It isn't the same.")
                if (s >= 90) return@talk npc("If this works, does anyone still get to be rich?")
                npc("When this is over we'll all be rich!")
                chatter2(p, "Yes! We'll all be rich!", "Wouldn't it feel better to earn it?", "Do you have the sigil mould?", "What happened to Josef?",
                    "I'm going to have a dragon longsword, and a house with a room just to keep it in. Do you know what the gems in that throne must have been worth?",
                    "I've tried earning it. It takes ages.", "What would I want with that? You can't sell it.", "He ran off, Denath says. More for the rest of us.")
            }
            ERIC -> {
                npc("They'll all be sorry, you know. Every one of them.")
                chatter("Who will?", "Do you have the sigil mould?", "What happened to Josef?", p,
                    "Everybody! People will step out of my way in the street. They'll say 'Good morning, Eric', and they'll mean it.",
                    "I gave it to Matthew. He said thank you. Nobody ever says thank you.", "He left. I don't think he liked me very much.")
            }
            TANYA -> {
                npc("Soon I shall have it all!")
                val first = s(p) != 40
                chatter("Have what?", "Do you have the sigil mould?", "What happened to Josef?", p,
                    "The world! All of it! They'll kneel in rows! Hahahahaha!", "A mould? Do I look like somebody who carries things about?", "That worm! When I rule the world I'll have him found, and I'll have him squashed.")
                if (first) npc(PATRICK, "Tanya, you're doing the laugh again.")
            }
        }
    }
    private suspend fun Talk.chatter2(p: Player, a: String, a2: String, b: String, c: String, x: String, x2: String, y: String, z: String) {
        val o = listOfNotNull(a, a2, if (s(p) == 40) b else null, if (s(p) == 40) c else null)
        npc(listOf(x, x2, y, z)[ask(*o.toTypedArray()) - 1])
    }
    private fun gathered(p: Player) {
        if (s(p) != 90 || listOf("dave", "badden", "reen", "golem").any { !has(p, it) }) return
        to(p, 95)
        p.msg("That makes eight. Matthew is waiting in the throne room.")
    }

    // ---- the kilns ----
    private fun kiln(p: Player, x: Int): Boolean {
        val k = when (x) { 3467 -> 1; 3478 -> 2; 3472 -> 3; else -> 4 }
        if (!has(p, "kiln")) flag(p, "kiln", (1..4).random())
        if (s(p) < 60) return p.think("There are four of these. I'd like to know what I'm looking for before I put my arm in one.")
        if (k != flag(p, "kiln")) return p.tell("You reach into the kiln and find some ash, a broken pot and a surprised beetle.")
        if (p.owns(TOME)) return p.tell("There's nothing else in this kiln.")
        if (!p.room()) return true
        p.give(TOME)
        return p.shows(TOME, "Behind some broken bricks you find a heavy black book.")
    }
    private fun read(p: Player): Boolean = scene(p) {
        say("Most of the book is a history of the war at Uzer. It tells of a demon called Agrith Naar, and of the mage Ellemar, who used the last of his strength on a spell to bind the demon in the shape of a man.")
        say("Near the end is an incantation of summoning: ${spoken(order(p).reversed())}")
        if (s(p) in 60..79) me("Those are the words Denath taught me, but they're the wrong way round. Matthew needs to see this.")
    }
    private fun ink(p: Player, from: Int, to: Int, text: String): Boolean {
        if (!p.holds(INK) || !p.take(from)) return true
        p.take(INK); p.give(to); p.give(VIAL)
        return p.shows(to, text)
    }

    /** The furnace screen shows the sigil, but the game never let anybody cast one. */
    private val furnaces = intArrayOf(2966, 3044, 3294, 4304, 6189, 11009, 11010, 11666, 12100, 12809, 18497, 18525, 18526, 21879, 22721,
        26814, 28433, 28434, 30021, 30510, 36956, 37651, 21303)
    private fun cast(p: Player): Boolean {
        closeInterface(p)
        if (!p.holds(MOULD)) { p.msg("You need a demonic sigil mould to make this item."); return true }
        if (!p.holds(SILVER_BAR)) { p.msg("You need a silver bar to make this item."); return true }
        if (p.now(Skills.CRAFTING) < 30) { p.msg("You need a Crafting level of 30 to make this."); return true }
        animate(p, 3243)
        if (p.swap(SILVER_BAR, SIGIL)) { rewardXP(p, Skills.CRAFTING, 50.0); p.msg("You cast a demonic sigil.") }
        return true
    }

    override fun hooks(on: Hooks) {
        InterfaceListeners.add(438, 59) { p, _, _, _, _, _ -> cast(p) }
        on.useOnObj(ids(MOULD), furnaces) { p, _, _ -> cast(p) }
        cast(REEN, 3270, 3158) { !(s(it) in 90..99 && has(it, "reen")) }
        cast(BADDEN, 3493, 3087) { !(s(it) in 90..99 && has(it, "badden")) }
        cast(DAVE, 2722, 4909) { s(it) in 10..29 }
        cast(DAVE, 2722, 4892) { s(it) in 90..99 && !has(it, "dave") }
        cast(DAVE, 3549, 4958, Direction.EAST) { s(it) in 30..89 || s(it) in 90..99 && has(it, "dave") }
        cast(DENATH, 3552, 4958) { s(it) in 30..89 }
        cast(MATTHEW, 3552, 4954, Direction.NORTH) { s(it) in 30..97 }
        cast(JENNIFER, 3555, 4958, Direction.WEST) { s(it) >= 30 }
        cast(PATRICK, 3553, 4962) { s(it) >= 30 }
        cast(ERIC, 3550, 4962) { s(it) in 30..89 }
        cast(TANYA, 3556, 4961, Direction.WEST) { s(it) in 30..89 }
        cast(REEN, 3557, 4957, Direction.WEST) { s(it) in 90..99 && has(it, "reen") }
        cast(BADDEN, 3557, 4959, Direction.WEST) { s(it) in 90..99 && has(it, "badden") }
        cast(GOLEM, 3546, 4957, Direction.EAST) { s(it) in 90..99 && has(it, "golem") }

        on.npc(REEN) { p, n -> if (hall(p)) talk(p, n) { npc("I am thinking about Saradomin, very hard. Please get on with it.") } else reen(p, n) }
        on.npc(BADDEN) { p, n -> if (hall(p)) talk(p, n) { npc("So this is what a demon's throne room looks like. I had imagined it cleaner.") } else badden(p, n) }
        on.npc(DAVE) { p, n -> dave(p, n) }
        on.npc(DENATH) { p, n -> denath(p, n) }
        on.npc(MATTHEW) { p, n -> matthew(p, n) }
        on.npc(JENNIFER) { p, n -> jennifer(p, n) }
        on.npc(PATRICK, ERIC, TANYA) { p, n -> simple(p, n) }
        on.npc(*outsideGolem, GOLEM) { p, n -> golem(p, n) }
        on.useOnNpc(ids(IMPLEMENT), outsideGolem) { p, _, _ -> open(p) }

        // The portal under the ruins.
        on.obj(6310, 6364, opt = "enter") { p, _ ->
            if (s(p) in 10..29) scene(p) { npc(DAVE, "Oi! That's private! You've got to be evil to go in there.", Face.ANGRY) } else false
        }
        on.obj(6282, opt = "enter") { p, _ ->
            if (p.cell() != null) return@obj p.think("There's no way out of here until this is finished.")
            if (s(p) != 90 || has(p, "tanya")) return@obj false
            flag(p, "tanya", 1)
            p.go(2722, 4911)
            drop(p, SIGIL, 2722, 4907)
            scene(p) {
                npc(TANYA, "Get back! I'm going to rule the world! You can't touch me! You can't-", Face.AFRAID)
                say("Pale shapes close in round Tanya, and when they drift apart there is nothing there but her sigil. Further on, part of the roof has come down on Eric.")
            }
        }
        on.obj(10242, 10243, 10244, 10245, 10246, 10247, 10248, opt = "look-in") { p, o -> kiln(p, o.location.x) }

        on.item(TOME, opt = "read") { p, _ -> read(p) }
        on.item(SIGIL, opt = "chant") { p, _ ->
            if (!has(p, "words")) p.think("I don't know any words to say to it.")
            else { p.sendChat(spoken(order(p))); p.msg("Those are the words in the order Denath taught them. Nothing happens here."); true }
        }

        // Black mushroom juice hides the shine of Silverlight, and dyes desert clothes.
        val sword = "You wipe the black juice along the blade until all the shine has gone."
        on.useOnItem(INK, SILVERLIGHT) { p, _, _ -> if (s(p) in 10..99) ink(p, SILVERLIGHT, DYED, sword) else false }
        on.useOnObj(ids(SILVERLIGHT), ids(MUSHROOM_PATCH)) { p, _, _ -> if (s(p) in 10..99 && p.swap(SILVERLIGHT, DYED)) p.shows(DYED, sword) else false }
        on.useOnItem(INK, 1833) { p, _, _ -> ink(p, 1833, 6750, "You dye the desert shirt black.") }
        on.useOnItem(INK, 1835) { p, _, _ -> ink(p, 1835, 6752, "You dye the desert robe black.") }
    }
}
