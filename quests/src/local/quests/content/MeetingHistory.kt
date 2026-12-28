package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import local.quests.*

object MeetingHistory : LwQuest(Quests.MEETING_HISTORY, 1, 155) {
    override val key = "meeting"
    override val start = "I can start this quest by speaking to !!Jorral?? at the outpost north-west of West Ardougne."
    override val log = listOf(
        10 to "Jorral thinks the !!enchanted key?? does more than find treasure. Its trail ends by some flowers west of the sheep pen, north of East Ardougne. I must carry nothing but the key.",
        20 to "The key took me to another time! I should tell !!Jorral??.",
        30 to "Rubbing different parts of the key leads to different times. I should get to know !!Jack??, !!Roger?? and !!Laura??, as children and as adults.",
        40 to "I've heard all three stories. I should report to !!Jorral??.",
        100 to "The first people of Gielinor came through a portal, and I helped them settle in."
    )
    private const val JORRAL = 2932
    private const val KEY = 13591
    private const val NOTES = 13569
    private const val TOME = 13593
    private const val CHILD_JACK = 8015
    private const val JACK = 8002
    private const val SARAH = 8003
    private const val BABY = 8016
    private const val LAURA = 8004
    private const val OLD_LAURA = 8005
    private const val ROGER = 8018
    private const val OLD_ROGER = 8006
    private const val SNOWY = 8017
    private const val MAX = 8009
    private const val HALUNED = 8014
    private const val GUTHIX = 8008
    private const val BOWL = 13570
    private const val MILK = 13571
    private const val GUAM = 13572
    private const val HONEY = 13573
    private const val MILK_HONEY = 13574
    private const val MEDICINE = 13575
    private const val MAP = 13576
    private const val PAPYRUS = 13577
    private const val CHARCOAL = 13578
    private const val SPADE = 13579
    private const val POT = 13580
    private const val PESTLE = 13587
    private const val GROUND = 13588
    private const val BROOCH = 13592
    private val brought = (13570..13589).toSet() + BROOCH
    private val spot = at(2590, 3370)
    private val early = at(3288, 5282)
    private val later_ = at(3352, 5218)
    private val fruit = listOf("nothing", "pear", "mango", "quince", "lemon", "avocado", "plum")
    /** Patch scenery in the earlier time, the variable behind it, the tree that thrives there and what grows there at first. */
    private class Patch(val obj: Int, val varbit: Int, val right: Int, val first: Int)
    private val patches = listOf(
        Patch(38153, 5083, 5, 3), Patch(38155, 5082, 4, 6), Patch(38157, 5080, 2, 1),
        Patch(38159, 5079, 1, 5), Patch(38161, 5084, 6, 2), Patch(38163, 5081, 3, 4)
    )

    /* Progress in each family member's story. jack: 1 met as a boy, 2 believes me, 3 trees right, 4 told.
       roger: 1 heard the baby, 2 knows the cure, 3 cured, 4 told. laura: 1 wants a map, 2 has it, 3 misses brooch, 4 buried, 5 dug up, 6 told. */
    override fun extra(p: Player): List<String> = if (at(p) != 30) emptyList() else listOf(
        "!!Jack??: " + when (flag(p, "jack")) {
            0 -> "meet him as a boy, in the earlier time."; 1 -> "convince the grown man that I know him."
            2 -> if (right(p)) "ask Sarah and Jack how the trees did." else "move the seedlings until all six trees survive."
            3 -> "ask the grown Jack about magic."; else -> "I've heard his story." },
        "!!Roger??: " + when (flag(p, "roger")) {
            0 -> "speak to him in the earlier time."; 1 -> "ask the grown Sarah what she had as a baby."
            2 -> "make medicine from milk, honey and ground guam, and give it to baby Sarah."; 3 -> "talk to Roger now that Sarah is asleep."; else -> "I've heard his story." },
        "!!Laura??: " + when (flag(p, "laura")) {
            0 -> "speak to her in the later time."; 1 -> "draw her a map with charcoal and papyrus in the earlier time."; 2 -> "see her in the later time."
            3 -> "hide her brooch in the earlier time, where it will still be found later."; 4 -> "dig up the brooch in the later time."; 5 -> "return the brooch to her."; else -> "I've heard her story." }
    )

    override fun reward(r: Reward) {
        r.item(TOME, 1, "An old tome (2,500 XP)")
        r.text("The enchanted key's other uses")
    }

    private fun era(l: Location) = if (l.y !in 5180..5310) 0 else if (l.x in 3268..3325) 1 else if (l.x in 3330..3390) 2 else 0
    private fun right(p: Player) = patches.all { flag(p, "p${it.obj}") == it.right }
    private fun sync(p: Player) { for (x in patches) setVarbit(p, x.varbit, flag(p, "p${x.obj}")) }
    override fun onStage(p: Player, stage: Int) {
        if (stage == 10) for (x in patches) flag(p, "p${x.obj}", x.first)
        sync(p)
    }
    override fun onLogin(p: Player) { later(3) { if (p.isActive) sync(p) } }
    private fun advance(p: Player, who: String, to: Int) {
        flag(p, who, maxOf(to, flag(p, who)))
        if (at(p) == 30 && flag(p, "jack") >= 4 && flag(p, "roger") >= 4 && flag(p, "laura") >= 6) to(p, 40)
    }

    // ---- the key ----
    private fun travel(p: Player, to: Int) {
        val from = era(p.location)
        if (to == from) { p.msg("You are already there."); return }
        if (from == 0) {
            if (p.familiarManager.hasFamiliar()) { p.msg("The key won't take your follower."); return }
            val extra = p.inventory.toArray().filterNotNull().any { it.id != KEY && it.id != NOTES }
            if (extra || p.equipment.toArray().any { it != null }) { p.msg("The key grows heavy in your hand. You can take nothing with you but the key itself."); return }
            if (p.take(NOTES)) p.msg("Jorral's notes crumble to dust.")
        }
        p.lock(4)
        visualize(p, 9603, 1684)
        later(3) {
            if (to == 0) for (i in p.inventory.toArray().filterNotNull()) if (i.id in brought) p.inventory.remove(i)
            p.go(if (to == 0) spot.x else if (to == 1) early.x else later_.x, if (to == 0) spot.y else if (to == 1) early.y else later_.y)
        }
    }
    private fun rub(p: Player): Boolean {
        if (at(p) < 10) return false
        val e = era(p.location)
        if (e == 0) {
            if (!p.near(spot.x, spot.y, 3)) return false
            if (at(p) < 30) { travel(p, 1); return true }
        } else if (at(p) < 30) { travel(p, 0); return true }
        return scene(p) {
            val pick = ask("The past, long ago.", "The past, some years later.", "The present.", title = "Which part of the key will you rub?", speak = false)
            travel(p, if (pick == 3) 0 else pick)
        }
    }
    private fun feel(p: Player): Boolean {
        if (at(p) !in 10..99) return false
        if (era(p.location) != 0) return p.tell("The key hums, as though it were pleased with itself.")
        if (p.location.z != 0 || p.location.y > 6400) return p.tell("The key lies still. It wants to be out under the sky.")
        val d = maxOf(kotlin.math.abs(p.location.x - spot.x), kotlin.math.abs(p.location.y - spot.y))
        return p.tell("The key is " + when { d <= 3 -> "steaming! This is the place."; d < 12 -> "burning hot."; d < 30 -> "hot."; d < 70 -> "warm."; d < 150 -> "cold."; d < 400 -> "very cold."; else -> "freezing." })
    }

    // ---- the present ----
    private fun jorral(p: Player, n: NPC): Boolean = talk(p, n) {
        npc("Hello there! Come in, come in. History doesn't bite. Not usually.")
        when (at(p)) {
            0 -> {
                if (ask("What is this place?", "Is there anything else I can help with?") == 1) return@talk usual(p, n)
                npc("As it happens, yes. That enchanted key you found for the outpost. I've been reading about it, and I don't believe it was made for finding treasure at all.")
                npc("If I'm right, its strongest pull comes from north of East Ardougne. I'd go myself, but somebody has to mind the displays.")
                if (ask("Not just now.", "I'll look into it for you.") == 1 || !checkStart(p)) return@talk
                if (!p.owns(KEY) || !p.holds(NOTES)) if (!p.room(2)) return@talk
                if (!p.owns(KEY)) p.give(KEY)
                p.give(NOTES)
                to(p, 10)
                npc("Splendid! Here are my notes. Feel the key as you go and it will warm up when you're close. When it steams, rub it.")
                npc("It is particular, mind you. Carry the key and nothing else. I can send whatever you're holding to the bank.")
                if (ask("Yes please, bank my things.", "No, I'll see to it myself.") == 1) stow(p)
            }
            10 -> {
                if (!p.owns(KEY) && p.room()) { p.give(KEY); npc("Lost it? Luckily it seems to find its own way back here. Do take care of it.") }
                npc("Follow the key to where it's hottest and rub it there. Take nothing else with you.")
                if (ask("Would you bank my things for me?", "I'll be off, then.") == 1) stow(p)
            }
            20 -> {
                me("Jorral, it's not a treasure finder. It took me somewhere else. Some... when else.")
                npc("Somewhen?")
                me("There was a woman called Laura. She'd never heard of Ardougne. She said they'd only just arrived, and that there wasn't anybody else here.")
                npc("Nobody else in the whole of... Good heavens. The First Age. You've met some of the first people ever to set foot in Gielinor!")
                npc("Look at the key. The teeth, the shaft, the bow: they're separately made. I'd wager each part you rub leads to a different time.")
                npc("Go back. Get to know the family. How did they arrive? How did they live? Everything we have from then is guesswork!")
                to(p, 30)
            }
            30 -> {
                if (!p.owns(KEY) && p.room()) p.give(KEY)
                npc("Have you heard all their stories? Jack's, Roger's and Laura's? Then off you go! They've been waiting several thousand years.")
            }
            40 -> {
                me("I've got it all. Guthix opened a portal from their world to ours. They were some of the first to walk through it.")
                me("Jack was the first of them to work out what the runes were for. He was seven. They called the place after them.")
                npc("RuneScape! Of course! And the gods?")
                me("They only knew Guthix. They'd never heard of Saradomin or Zamorak.")
                npc("This will turn the Varrock Museum on its head! My friend, you've made history. You may actually have MADE some of it.", Face.HAPPY)
                if (!p.room()) return@talk
                npc("Take this old tome. I've read it so often that I could recite it in my sleep. My neighbours say that I do.")
                complete(p)
            }
            else -> {
                if (!p.owns(KEY) && p.room()) p.give(KEY)
                usual(p, n)
            }
        }
    }
    private fun stow(p: Player) {
        for (c in listOf(p.inventory, p.equipment)) for (i in c.toArray().filterNotNull()) {
            if (i.id == KEY || i.id == NOTES) continue
            if (i.definition.isUnnoted.not() && i.noteChange == -1) continue
            if (p.bank.hasSpaceFor(i) && c.remove(i)) p.bank.add(i)
        }
        p.appearance.sync()
        p.msg("Jorral sends your belongings to the bank.")
    }

    // ---- the earlier time ----
    private fun laura(p: Player, n: NPC) = talk(p, n) {
        val l = flag(p, "laura")
        when {
            at(p) < 20 -> {
                npc("Oh! A visitor! We don't get those. Which way did you come?")
                me("From Ardougne. It's just south of here. Isn't it?")
                npc("I don't know that name. There's nobody south of here, or anywhere else, that we've found. We've hardly unpacked.")
                me("What do you call this land?")
                npc("Guthix calls it Gielinor. You must be from the other side as well. Are you all right? You've gone pale.")
                me("I think I need to go and speak to a friend.")
                to(p, 20)
            }
            at(p) < 30 -> npc("Are you still here? Do sit down before you fall down.")
            l == 1 && p.holds(MAP) -> {
                me("I've drawn you a map of these lands.")
                if (!p.take(MAP)) return@talk
                advance(p, "laura", 2)
                npc("All that? Mountains, and a desert, and all that sea! Oh, I shall be plotting journeys for years. Thank you!", Face.HAPPY)
            }
            l == 1 -> npc("I wonder what's over that hill. I wonder what's over the hill after that. If only somebody would write it all down.")
            l == 3 -> npc("My brooch? It's safe by my bed, and I'll thank you not to go poking about in there.")
            l == 4 -> npc("I can't find my brooch anywhere. And someone's been at my nice pile of soil. I shall never get this shed done!")
            else -> npc("I'm putting up a shed. Roger said I couldn't. That's why I'm putting up a shed.")
        }
    }
    private fun childJack(p: Player, n: NPC) = talk(p, n) {
        if (at(p) < 30) return@talk npc("I'm not allowed to talk to strangers. You're VERY strange.")
        when (flag(p, "jack")) {
            0 -> {
                npc("I'm busy. I'm being a druid.")
                me("What does a druid do?")
                npc("Magic! Look, I've got stones. A man called Misalionar gave me them. He goes about with Guthix. There's fire and air and water and earth, and they do things if you think hard.")
                me("Did he teach you?")
                npc("No, I worked it out! I was cold, so I wanted a fire, and then there was one. It got my eyebrows.")
                npc("I'm seven. When I'm big I'll be Jack the Druid. I'm going to wish for cakes. Chocolate ones, every day.")
                me("What would you wash them down with?")
                npc("Strawberry milk. I'm not telling you anything else. It's all secret.")
                advance(p, "jack", 1)
            }
            1 -> npc("Remember: seven, stones from Misalionar, chocolate cakes and strawberry milk. And I'm Jack the Druid. It's a SECRET.")
            2 -> npc("Yuck. Mum's planted fruit trees. I'm never eating any of it. If they all fell over I wouldn't even cry.")
            else -> npc("Why do you keep moving Mum's trees? Are you a tree druid?")
        }
    }
    private fun roger(p: Player, n: NPC) = talk(p, n) {
        if (at(p) < 30) return@talk npc("Whoever you are, you've woken the baby. Out!", Face.ANGRY)
        when (flag(p, "roger")) {
            0 -> {
                npc("Shh, Sarah, shh. She won't settle. She's been like this ever since we arrived.", Face.SAD)
                me("Is she ill?")
                npc("I don't know. Nobody does. We left all the doctors on the other side. I'd talk to you all day long if she'd only sleep.", Face.SAD)
                advance(p, "roger", 1)
            }
            1 -> npc("Shh. Shh. If only she could tell us what was wrong.", Face.SAD)
            2 -> npc("Medicine? If you think it'll help, I'll try anything. Give it to her yourself. My hands won't stop shaking.", Face.SAD)
            3 -> rogerStory()
            else -> if (ask("How are you?", "Tell me your story again.") == 1) npc("Rested! I'd forgotten what it was like. I keep talking to people. I don't seem to be able to stop.") else rogerStory()
        }
    }
    private suspend fun Talk.rogerStory() {
        npc("She's asleep. She's really asleep! Sit down. What do you want to know?", Face.HAPPY)
        me("How did you come to be here?")
        npc("Through the portal. Where we lived there were too many people and not enough of anything. One day there was a light standing in the field.")
        say("Roger describes the light, and a tall figure in green waiting beside it.")
        npc(GUTHIX, "This world has slept a long time. It is ready to be lived in. Come through, if you wish, and tread softly.")
        npc("So we walked through. Us and a few others. Not one person had ever stood on this grass before. Snowy went first. Snowy always goes first.")
        advance(p, "roger", 4)
        npc("There were others watching from the trees, mind. Tall fellow, pointed ears. He said something about reporting us, and vanished.")
    }

    // ---- the later time ----
    private fun jack(p: Player, n: NPC) = talk(p, n) {
        when (flag(p, "jack")) {
            0 -> npc("I don't know you, and I've work to do. Good day.")
            1 -> {
                npc("I don't know you, and I've work to do.")
                when (ask("Weren't you going to be a druid?", "I could read your mind.", "Sorry to have bothered you.")) {
                    1 -> return@talk npc("Lots of children want to be druids. Good day.")
                    3 -> return@talk
                }
                npc("Ha! Go on, then. What did I call myself when I was little?")
                val answers = listOf(
                    Triple(1, arrayOf("Jack the Druid.", "Jack the Giant.", "Jack of all Trades."), "Lucky guess. Which stones did I have to begin with?"),
                    Triple(2, arrayOf("Law, nature, cosmic and death.", "Air, water, earth and fire.", "Mind, body, chaos and blood."), "Hm. Who gave me them?"),
                    Triple(3, arrayOf("Your father.", "Guthix himself.", "Misalionar."), "How... And how old was I then?"),
                    Triple(2, arrayOf("Five.", "Seven.", "Ten."), "How did I learn to use them?"),
                    Triple(3, arrayOf("Out of a book.", "Misalionar showed you.", "You were cold and wanted a fire."), "I never told anyone about the eyebrows! What was I going to wish for?"),
                    Triple(1, arrayOf("Chocolate cakes.", "A pony.", "Real wings."), "And what do I think magic is for?"),
                    Triple(1, arrayOf("Helping people.", "Winning battles.", "Getting rich."), "One more. My favourite flavour of milk?"),
                    Triple(3, arrayOf("Chocolate.", "Banana.", "Strawberry."), "")
                )
                for ((right, options, next) in answers) {
                    if (ask(*options) != right) return@talk npc("Wrong! You're no mind reader. Go and bother someone else.")
                    if (next.isNotEmpty()) npc(next)
                }
                npc("That's impossible. Nobody knew that. You really can do it!", Face.AMAZED)
                npc("I'll tell you my story gladly, but do me a turn first. Mum planted six fruit trees here when I was small, and every one of them died. I said I hated fruit. The truth is I never got to taste any.")
                npc("If you can look into minds, perhaps you can look into that. I think she put them in the wrong places. Ask Sarah. She knows plants.")
                advance(p, "jack", 2)
            }
            2 -> {
                if (!right(p)) return@talk npc("Those poor trees. I believe they were just put in the wrong patches.")
                me("Take a look at your mother's trees.")
                npc("What about them? They've always been... Hang on. There were dead trees there. Weren't there? I remember them dead, and I remember eating the plums.")
                advance(p, "jack", 3)
                jackStory()
            }
            3 -> jackStory()
            else -> if (ask("How are you?", "Tell me your story again.") == 1) npc("Never better. I'm naming my spells now. 'Fire Strike'. It's what it does.") else jackStory()
        }
    }
    private suspend fun Talk.jackStory() {
        npc("A bargain's a bargain. You want to know about the stones. We call them runes.")
        say("Jack tells you about a night when he was seven, and Guthix came to supper.")
        npc(GUTHIX, "What have you there, little one?")
        npc(CHILD_JACK, "Stones! Watch! ...Ow!")
        npc(GUTHIX, "No man has done that before. Use them to mend and to warm, and the world will bear it. Use them to rule, and it will not.")
        npc("He told the others what I'd done. By the next summer everyone was digging for runes. Somebody called the place RuneScape, for a joke, and it stuck.")
        advance(p, "jack", 4)
    }
    private fun sarah(p: Player, n: NPC) = talk(p, n) {
        if (flag(p, "jack") < 2 && flag(p, "roger") < 1) return@talk npc("Hello! Mind the seed trays. I'm trying to find out which leaves are good for you, and which aren't.")
        when (ask("I'd like to ask about you.", "I'd like to ask about the trees.")) {
            1 -> {
                if (flag(p, "roger") == 0) return@talk npc("Me? I like plants, and I'm getting married. That's about it.")
                me("Were you ill when you were a baby?")
                npc("I still am, in a way. It isn't serious so long as I take my medicine. Milk and honey, with guam leaf ground up in it. Without it I'm in tears all night.")
                if (flag(p, "roger") == 1) advance(p, "roger", 2)
                if (flag(p, "roger") >= 3) npc("Dad says a stranger worked it out, and that I slept that whole night through. He never told me who.")
            }
            2 -> if (right(p)) npc("Aren't they lovely? Whoever set them out knew exactly what they were about. Jack says it was some sort of mind reader.") else {
                npc("Mum put them in just anywhere, I'm afraid. An avocado wants to be close to the water, and a quince doesn't.")
                npc("You can tell a good deal from how they died. Have a look at them. If one of them is alive, that's the spot for it.")
            }
        }
    }
    private fun oldLaura(p: Player, n: NPC) = talk(p, n) {
        when (flag(p, "laura")) {
            0 -> {
                npc("Hello, dear. Do I know you? You have one of those faces.")
                me("I'm interested in the old days. How it all began.")
                npc("I meant to see all of it, you know. I'd have gone everywhere. But I never knew what was out there, so I never set off. If only I'd had a map.")
                advance(p, "laura", 1)
            }
            1 -> npc("All those places. If only I'd had a map when I was young.")
            2 -> {
                npc("Hello, dear! Come and see my map. I've had it since we first came here. I've been to nearly every corner of it!", Face.HAPPY)
                me("Then you must have some stories.")
                npc("I do. But they don't come out right any more. I had a brooch from the old world that I wore on every journey. I'd hold it and remember. I lost it while I was building that shed.")
                advance(p, "laura", 3)
            }
            3 -> npc("I must have looked for that brooch a hundred times. If only it had been kept somewhere safe.")
            4 -> npc("There's always been a hump in the ground beside that shed. The door's open, if you'd like to look round it.")
            5 -> {
                if (!p.holds(BROOCH)) return@talk npc("You were digging? Did you find anything?")
                me("Is this yours?")
                if (!p.take(BROOCH)) return@talk
                advance(p, "laura", 6)
                item(BROOCH, "Laura takes the brooch and holds it tight.")
                lauraStory()
            }
            else -> if (ask("How are you?", "Tell me your story again.") == 1) npc("Very well, dear. Did you know, if you could fold a piece of paper often enough it would reach the moon? I must try it one day.") else lauraStory()
        }
    }
    private suspend fun Talk.lauraStory() {
        npc("It's all coming back. Where we came from was much like here, only full. You couldn't hear yourself think.")
        say("Laura tells you of the first evening, when Guthix sat down among the settlers.")
        npc(GUTHIX, "I am glad of you. But I am tired, and I shall not always be awake. Look after what is here. Keep it in balance.")
        npc("He was the only god we ever heard of. Have you others, where you come from?")
        me("One or two.")
        npc("How crowded.")
        advance(p, "laura", 6)
    }

    private fun search(p: Player, id: Int, what: String): Boolean {
        if (p.holds(id)) p.msg("You've already taken what you need.")
        else if (p.room()) { p.give(id); p.msg("You find $what.") }
        return true
    }

    override fun hooks(on: Hooks) {
        place(LAURA, 3304, 5290)
        place(CHILD_JACK, 3300, 5281, roam = 1)
        place(ROGER, 3294, 5281)
        place(BABY, 3293, 5282)
        place(SNOWY, 3288, 5285, roam = 3)
        place(JACK, 3364, 5217, roam = 1)
        place(SARAH, 3352, 5222, roam = 1)
        place(OLD_LAURA, 3366, 5223)
        place(OLD_ROGER, 3358, 5217)
        place(MAX, 3370, 5205)
        on.npc(JORRAL) { p, n -> jorral(p, n) }
        on.npc(LAURA) { p, n -> laura(p, n) }
        on.npc(CHILD_JACK) { p, n -> childJack(p, n) }
        on.npc(ROGER) { p, n -> roger(p, n) }
        on.npc(BABY) { p, n -> talk(p, n) {
            if (flag(p, "roger") >= 3) npc("Zzzz.") else { npc("Waaaaaaaah!"); npc(ROGER, "Don't tease her!", Face.ANGRY) }
        } }
        on.npc(JACK) { p, n -> jack(p, n) }
        on.npc(SARAH) { p, n -> sarah(p, n) }
        on.npc(OLD_LAURA) { p, n -> oldLaura(p, n) }
        on.npc(OLD_ROGER) { p, n -> talk(p, n) {
            npc(if (flag(p, "roger") >= 3) "I know you! You're the one who got Sarah to sleep. You haven't aged a day! I miss that dog, you know." else "Never slept. Not once. Twenty years. Do I know you? Do I know me?")
        } }
        on.npc(MAX) { p, n -> talk(p, n) { npc("I walk from fire to fire. Every time you help this family there seem to be more of them. Funny, that.") } }
        on.npc(SNOWY, opt = "interact") { p, n -> talk(p, n) {
            when (ask("Talk to the dog.", "Stroke the dog.", "Shoo!", title = "What will you do?", speak = false)) {
                1 -> { me("Who's a good dog?"); npc("Woof!"); }
                2 -> say("Snowy leans on your leg until you nearly fall over.")
                3 -> { sendChat(n, "Woof!"); say("Snowy thinks this is a wonderful game.") }
            }
        } }
        on.item(KEY, opt = "rub") { p, _ -> rub(p) }
        on.item(KEY, opt = "feel") { p, _ -> feel(p) }
        on.item(KEY, opt = "destroy") { p, _ -> if (era(p.location) == 0) false else p.think("Destroy it here and I'll never get home!") }
        on.item(NOTES, opt = "read") { p, _ -> p.tell("The key's pull is strongest by the flowers west of the sheep pen, north of East Ardougne. FEEL it to see how warm it is. RUB it when it steams. Take nothing but the key. - J.") }
        on.obj(38144, 38145, opt = "pass") { p, _ -> p.think("My hand just stops. It seems there's a limit to how much of the past I can visit.") }
        on.obj(38047, opt = "read") { p, _ -> p.tell("Here lies Snowy, aged ten. He went first.") }
        // trees
        for (x in patches) {
            val ids = ids(x.obj, 38019, 38013, 38014, 38015, 38016, 38017, 38018)
            val mine = { o: core.game.node.scenery.Scenery -> o.id == x.obj || o.wrapper?.id == x.obj }
            on.obj(*ids, opt = "inspect") { p, o ->
                if (!mine(o)) return@obj false
                val v = flag(p, "p${x.obj}")
                p.tell(if (v == 0) "An empty patch, ready for planting." else "A little ${fruit[v]} tree is coming up here.")
            }
            on.useOnObj(ids(POT, SPADE), ids) { p, _, o ->
                if (!mine(o)) return@useOnObj false
                val v = flag(p, "p${x.obj}")
                when {
                    flag(p, "jack") < 2 -> p.think("Those are Laura's. I should leave them alone.")
                    v == 0 -> p.tell("There's nothing here to dig up.")
                    !p.take(POT) -> p.tell("You need an empty plant pot to put the seedling in.")
                    else -> { animate(p, 830); p.give(POT + v); flag(p, "p${x.obj}", 0); sync(p); p.msg("You move the ${fruit[v]} seedling into a pot."); true }
                }
            }
            on.useOnObj((13581..13586).toList().toIntArray(), ids) { p, u, o ->
                if (!mine(o)) return@useOnObj false
                if (flag(p, "p${x.obj}") != 0) return@useOnObj p.tell("Something is already growing there.")
                if (p.take(u.id)) { animate(p, 830); p.give(POT); flag(p, "p${x.obj}", u.id - POT); sync(p); p.msg("You plant the ${fruit[u.id - POT]} seedling.") }
                true
            }
        }
        for (v in 1..6) {
            val alive = intArrayOf(38057, 38055, 38061, 38053, 38051, 38059)[v - 1]
            on.obj(alive, opt = "inspect") { p, _ -> p.tell("A fine old ${fruit[v]} tree, heavy with fruit. It must like it here.") }
            on.obj(alive + 1, opt = "inspect") { p, _ -> p.tell("A dead ${fruit[v]} tree. It never took to this spot.") }
        }
        on.obj(38114, opt = "collect") { p, _ ->
            val n = 6 - (POT..13586).sumOf { p.inventory.getAmount(it) }
            if (n <= 0) p.msg("You have as many pots as you need.")
            else {
                p.give(POT, minOf(n, freeSlots(p)).coerceAtLeast(0))
                if (!p.holds(SPADE) && freeSlots(p) > 0) p.give(SPADE)
                p.msg("You take some empty plant pots.")
            }
            true
        }
        // the house
        on.obj(38101, opt = "search") { p, o ->
            if (o.location.x < 3295) return@obj p.tell("There's nothing useful here.")
            scene(p) {
                when (ask("The pestle and mortar.", "The bucket of milk.", "The guam leaf.", "Nothing.", title = "What will you take?", speak = false)) {
                    1 -> search(p, PESTLE, "a pestle and mortar")
                    2 -> search(p, MILK, "a bucket of milk")
                    3 -> search(p, GUAM, "a clean guam leaf")
                }
            }
        }
        on.obj(38105, opt = "search") { p, _ -> scene(p) {
            when (ask("The papyrus.", "The charcoal.", "Nothing.", title = "What will you take?", speak = false)) {
                1 -> search(p, PAPYRUS, "a sheet of papyrus")
                2 -> search(p, CHARCOAL, "a stick of charcoal")
            }
        } }
        on.obj(38106, opt = "search") { p, o -> if (o.location.y > 5285) p.tell("Blankets, all of them small.") else search(p, BOWL, "a bowl") }
        on.obj(38100, opt = "search") { p, o ->
            if (o.location.x != 3295) p.tell("There's nothing of interest in here.")
            else if (flag(p, "laura") < 3) p.think("A brooch. It isn't mine, and I've no reason to touch it.")
            else if (flag(p, "laura") > 3) p.tell("The drawer is empty now.")
            else search(p, BROOCH, "Laura's brooch")
        }
        on.useOnObj(ids(BOWL), ids(38026)) { p, _, _ -> if (p.swap(BOWL, HONEY)) p.msg("You fill the bowl with honey. The bees are too surprised to object."); true }
        on.useOnItem(PESTLE, GUAM) { p, _, _ -> if (p.swap(GUAM, GROUND)) p.msg("You grind the guam to a powder."); true }
        on.useOnItem(MILK, HONEY) { p, _, _ -> if (p.take(MILK) && p.swap(HONEY, MILK_HONEY)) p.msg("You stir the milk into the honey."); true }
        on.useOnItem(GROUND, MILK_HONEY) { p, _, _ -> if (p.take(GROUND) && p.swap(MILK_HONEY, MEDICINE)) p.msg("You stir in the guam. It smells better than it looks."); true }
        on.useOnItem(GROUND, HONEY) { p, _, _ -> p.tell("It's too thick to mix. Milk would thin it.") }
        on.useOnNpc(ids(MEDICINE), ids(BABY)) { p, _, _ ->
            when (flag(p, "roger")) {
                0, 1 -> p.think("I'd better find out what's wrong with her first.")
                2 -> scene(p) {
                    if (!p.take(MEDICINE)) return@scene
                    advance(p, "roger", 3)
                    say("Baby Sarah drinks the medicine, hiccups twice and falls fast asleep.")
                }
                else -> p.think("She's sound asleep already.")
            }
        }
        on.useOnItem(CHARCOAL, PAPYRUS) { p, _, _ ->
            if (p.swap(PAPYRUS, MAP)) p.msg("You sketch everything you can remember of Gielinor.")
            true
        }
        // the brooch
        on.obj(38126, opt = "inspect") { p, _ -> p.tell(if (era(p.location) == 1) "A heap of soil, dug out for the shed." else "A grassy hump beside the shed. It has been here for years.") }
        on.useOnObj(ids(BROOCH), ids(38126)) { p, _, _ ->
            if (era(p.location) != 1 || flag(p, "laura") != 3) return@useOnObj p.tell("There's no need to bury it here.")
            if (p.take(BROOCH)) { animate(p, 830); advance(p, "laura", 4); p.msg("You push the brooch deep into the soil. It should be safe there for a good few years.") }
            true
        }
        on.obj(38048, opt = "search") { _, _ -> false }
        fun dig(p: Player): Boolean {
            if (era(p.location) != 2) return p.tell("There's nothing to find here.")
            if (flag(p, "laura") !in 4..5 || p.holds(BROOCH)) return p.tell("You turn over a little soil, and put it back.")
            if (p.room()) { animate(p, 830); p.give(BROOCH); advance(p, "laura", 5); p.msg("Under the hump you find Laura's brooch.") }
            return true
        }
        on.useOnObj(ids(SPADE), ids(38126)) { p, _, _ -> dig(p) }
        on.item(SPADE, opt = "dig") { p, _ -> if (era(p.location) == 2 && p.near(3366, 5227, 2)) dig(p) else p.tell("You dig, and find soil.") }
        spawnItem(SPADE, 3369, 5225)
        // the book: two chapters of 1,000 experience and one of 500, each for a different skill
        on.item(TOME, opt = "read") { p, _ ->
            val n = flag(p, "chapter")
            pickSkill(p, 25) { s ->
                if (n >= 3 || flag(p, "chapter") != n || !p.holds(TOME)) return@pickSkill
                if ((0 until n).any { flag(p, "read$it") == s + 1 }) { p.msg("You've already read about that. Choose a different skill."); return@pickSkill }
                flag(p, "read$n", s + 1)
                flag(p, "chapter", n + 1)
                rewardXP(p, s, if (n == 2) 500.0 else 1000.0)
                if (n == 2) { p.take(TOME); p.msg("You finish the last chapter, and the old tome falls to pieces.") }
                else p.msg("You finish a chapter. There ${if (n == 0) "are two" else "is one"} left.")
            }
        }
    }
}
