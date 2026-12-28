package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.InterfaceListeners
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.spell.DefaultCombatSpell
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import local.quests.*

object IcthlarinsLittleHelper : LwQuest(Quests.ICTHLARINS_LITTLE_HELPER, 2, 77) {
    override val key = "icthlarin"
    override val start = "I can start this quest by speaking to the !!Wanderer??, who is camped west of the !!Agility Pyramid?? in the desert. I will need a !!cat??."
    override val log = listOf(
        10 to "The !!Wanderer?? will show me a way into !!Sophanem?? for a full !!waterskin?? and a !!tinderbox??. My cat should be out of sight.",
        20 to "I woke up in Sophanem holding a !!canopic jar?? and I don't know how I got it. The !!pyramid door?? in the middle of the city might bring something back.",
        30 to "The Wanderer hypnotised me and had me rob the pyramid! The !!Sphinx?? may help me, if I bring a !!cat??.",
        40 to "The Sphinx gave me a token. I should show it to the !!High Priest?? in the south-west of the city.",
        50 to "I have to put the !!jar?? back in the pyramid. Only a !!cat?? can get the door open.",
        54 to "I remember where the jar came from. I must open the !!west chamber?? and !!drop?? the jar where it stood.",
        60 to "The jar is back in its place. I should tell the !!High Priest??.",
        62 to "Klenter must be buried again. The !!Embalmer?? and the !!Carpenter?? both need help first.",
        70 to "Everything is ready. I should tell the !!High Priest??.",
        72 to "The ceremony is being held in the !!east chamber?? of the pyramid.",
        74 to "I hid an unholy symbol in that chamber! I must open the !!east chamber?? and stop the ceremony.",
        76 to "The Devourer has taken hold of one of the priests. I must !!stop him??.",
        80 to "The priest is himself again. I should speak to the !!High Priest??.",
        90 to "Icthlarin freed me from the Devourer. I should speak to the !!High Priest?? in the city.",
        100 to "Klenter is at rest, and the Devourer has lost her thief."
    )
    override fun extra(p: Player): List<String> = when (at(p)) {
        10 -> listOf(tick(p, WATERSKIN, "a full waterskin"), tick(p, TINDERBOX, "a tinderbox"))
        62 -> listOfNotNull(
            if (!has(p, "salt")) "The Embalmer needs salt." else null,
            if (!has(p, "sap")) "The Embalmer needs a bucket of tree sap." else null,
            if (!has(p, "linen")) "The Embalmer needs some linen." else null,
            if (!has(p, "symbol")) "The Carpenter needs willow logs to make a holy symbol." else null
        )
        else -> emptyList()
    }
    private fun tick(p: Player, id: Int, t: String) = if (p.holds(id)) "<str>I have $t.</str>" else "I still need $t."

    private const val WATERSKIN = 1823
    private const val TINDERBOX = 590
    private const val TOKEN = 4691
    private const val HOLY = 4682
    private const val UNHOLY = 4683
    private const val LINEN = 4684
    private const val SAP = 4687
    private const val SALT_BAG = 4161
    private const val SALT_PILE = 4689
    private const val SALT_WATER = 4693
    private const val BUCKET = 1925
    private const val WILLOW = 1519
    private const val AMULET = 4677
    private const val WANDERER = 2006
    private const val SPHINX = 1990
    private const val HIGH_PRIEST = 1986
    private const val EMBALMER = 1980
    private const val CARPENTER = 1981
    private const val RAETUL = 1982
    private const val SIAMUN = 1983
    private const val JEX = 5279
    private const val KLENTER = 2014
    private const val ICTHLARIN = 2012
    private val people = intArrayOf(RAETUL, SIAMUN, JEX, 1988, 1989, EMBALMER, CARPENTER)
    private const val PUZZLE = 147

    /** The four jars: their gods, the guardian that comes for each, and the shelf it stands on. */
    private class Jar(val item: Int, val god: String, val guardian: Int, val lid: String, val y: Int, val bit: Int)
    private val jars = listOf(
        Jar(4678, "Het", 2007, "a man", 9194, 404),
        Jar(4679, "Crondis", 2010, "a crocodile", 9195, 405),
        Jar(4680, "Scabaras", 2009, "a beetle", 9196, 406),
        Jar(4681, "Apmeken", 2008, "an ape", 9193, 407)
    )
    private val jarIds = jars.map { it.item }.toIntArray()
    private fun jar(p: Player) = jars[(flag(p, "jar") - 1).coerceIn(0, 3)]

    override fun reward(r: Reward) {
        r.item(AMULET, 1, "A catspeak amulet")
        r.xp(Skills.THIEVING, 4500)
        r.xp(Skills.AGILITY, 4000)
        r.xp(Skills.WOODCUTTING, 4000)
        r.text("Access to Sophanem")
    }

    // ---- what each player sees ----
    private fun sync(p: Player) {
        val s = at(p)
        setVarbit(p, 395, if (s >= 20 || getStage(p) >= 100) 1 else 0) // the way through the rocks
        setVarbit(p, 415, if (s < 20) 0 else 1)          // the Wanderer leaves her camp
        shelves(p)
    }
    private fun shelves(p: Player) {
        val missing = at(p) in 20..59 && !has(p, "memory")
        for (j in jars) setVarbit(p, j.bit, if (missing && j === jar(p)) 1 else 0)
    }
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) {
        flag(p, "memory", 0) // a memory does not survive logging out
        later(3) { if (p.isActive) { sync(p); if (inside(p)) watch(p) } }
    }
    /** Somebody only [p] can see. */
    private fun actor(p: Player, id: Int, x: Int, y: Int, z: Int = 0, dir: Direction = Direction.SOUTH): NPC {
        val n = object : NPC(id, at(x, y, z)) {
            override fun isHidden(player: Player) = player !== p || super.isHidden(player)
            override fun tick() { if (!p.isActive || !p.location.withinDistance(location, 40)) clear() else super.tick() }
        }
        n.direction = dir
        n.isNeverWalks = true
        n.init()
        n.isAggressive = false
        n.isRespawn = false
        return n
    }

    // ---- the Wanderer ----
    private fun wanderer(p: Player, n: NPC) = talk(p, n) {
        val s = at(p)
        if (s == 0) {
            me("Good day. You're a long way from anywhere.")
            if (p.cat() == null) {
                npc("Farther than you think. Tell me, traveller, do you keep a cat?")
                when (ask("I do, but I didn't bring it with me.", "No. I can't stand them.", "Why do you want to know?", "I'm busy. I should go.")) {
                    1 -> npc("Then leave it wherever it is. Cats and I have never agreed. They stare.")
                    2 -> npc("Sensible. Then again, you smell of cat to me. Come back when you've decided which of us you're lying to.")
                    3 -> npc("Because I hate them. They get into everything, and they remember everything.")
                    else -> npc("Everyone is, just before the end.")
                }
                return@talk say("There's something about her. Perhaps you should come back with a cat and see what she does.")
            }
            p.familiarManager.familiar?.sendChat("Hiss!")
            npc("Get that animal away from me!", Face.ANGRY)
            me("Easy! It's only a cat. What are you doing out here?")
            npc("Waiting. There's a city beyond those hills with its gates barred. I know another way in, through the rocks. It isn't a thing I show to just anybody.")
            when (ask("I'd like to see that city. What do you want for it?", "I'll leave you to your rocks.", title = "Start this quest?")) {
                1 -> {
                    if (!checkStart(p)) return@talk npc("Hm. No. You wouldn't last a day in there. Come back when you've seen more of the world.")
                    to(p, 10)
                    npc("A full waterskin and a tinderbox. That's all. The nights are cold and I've let my fire go out.")
                    npc("And put that creature where I can't see it.")
                }
                else -> npc("Fool. Off with you, then.", Face.ANGRY)
            }
            return@talk
        }
        if (s >= 20) return@talk npc("Have we met?")
        if (p.cat() != null) return@talk npc("I told you to get rid of that cat. I won't say one word more while it's looking at me.", Face.ANGRY)
        me("About that way into the city.")
        if (!p.holds(WATERSKIN) || !p.holds(TINDERBOX))
            return@talk npc("A full waterskin and a tinderbox. You have " + (if (p.holds(WATERSKIN)) "the water, but nothing to light a fire with." else if (p.holds(TINDERBOX)) "the tinderbox, but that won't stop me dying of thirst." else "neither.") + " Come back when you have both.")
        me("Here. One full waterskin, one tinderbox.")
        if (!p.take(WATERSKIN) || !p.take(TINDERBOX)) return@talk
        npc("Good. Now come closer. You look tired. It's a long walk to be out here on your own. Look at me. Look at my eyes.")
        npc("You are very tired. There is only my voice. You will do exactly what I ask, and afterwards you will not remember that I asked it.")
        me("I will... do... what you...", Face.SLEEPING)
        flag(p, "jar", pick(p))
        to(p, 20)
        p.lock(6)
        openOverlay(p, 115)
        wait(3)
        p.go(3295, 2784)
        p.give(jar(p).item)
        wait(2)
        closeOverlay(p)
        me("Ow, my head. Where am I? And what am I doing with this?", Face.DISGUSTED_HEAD_SHAKE)
        item(jar(p).item, "You're holding a stone jar with a lid shaped like ${jar(p).lid}.")
        me("I was talking to that wanderer, and then... nothing. This must be Sophanem. That pyramid looks familiar. I should take a look at the door.")
    }
    /** The strongest side of the player makes one jar likelier; the others stay possible. */
    private fun pick(p: Player): Int {
        if ((0..99).random() < 40) return (1..4).random()
        val melee = maxOf(p.level(Skills.ATTACK), p.level(Skills.STRENGTH))
        return when (maxOf(melee, p.level(Skills.RANGE), p.level(Skills.MAGIC))) {
            melee -> 1
            p.level(Skills.RANGE) -> 4
            else -> 3
        }
    }

    // ---- people of the city ----
    private fun thief(p: Player) = at(p) in 20..59
    private fun citizen(p: Player, n: NPC): Boolean {
        val s = at(p)
        if (s == 0) return false
        when (n.id) {
            EMBALMER -> if (s >= 60) return embalmer(p, n)
            CARPENTER -> if (s >= 60) return carpenter(p, n)
            RAETUL -> if (s >= 60) return raetul(p, n)
        }
        return talk(p, n) {
            if (s < 60) when (n.id) {
                EMBALMER -> npc("That jar... I packed that jar myself. Get out of my workshop.", Face.ANGRY)
                CARPENTER -> npc("I made that man's coffin. You think I'll talk to somebody who's been in it?", Face.ANGRY)
                RAETUL -> npc("I don't deal in stolen goods, and I don't deal with whoever stole them.", Face.ANGRY)
                1988, 1989 -> npc("Grave robber! The gods see you, even if the guards don't.", Face.ANGRY)
                else -> npc("Don't come near me. We've trouble enough here without you bringing the dead down on us.", Face.ANGRY)
            }
            else when (n.id) {
                1988, 1989 -> npc(if (s >= 80) "You stood between us and the Devourer. We'll remember it." else "The High Priest says you're making amends. I'll believe it when I see it.")
                SIAMUN -> npc("Frogs, locusts, and now the cattle are coming out in blotches. I'm not going out until it stops.")
                else -> npc("They won't open the gates while there's plague in the city. I can't say I blame them.")
            }
        }
    }
    private fun klenter(p: Player, n: NPC): Boolean {
        val s = at(p)
        if (s == 0) return false
        return talk(p, n) {
            if (s >= 90) return@talk npc("Aaaah. Quiet. At last.")
            if (s >= 60) return@talk npc("Closer... nearly whole... let them say the words over me...")
            npc("Thief! You have your fingers round my insides! Give them BACK!", Face.ANGRY)
            if (!p.owns(jar(p).item) && s >= 20) {
                p.give(jar(p).item)
                return@talk item(jar(p).item, "You feel a weight in your pack. The jar has found its way back to you.")
            }
            me("I don't even remember taking them!")
        }
    }
    private fun sphinx(p: Player, n: NPC): Boolean {
        val s = at(p)
        if (s !in 20..79 && !(s in 80..99)) return false
        return talk(p, n) {
            if (s < 30) {
                me("Can you tell me what happened to me?")
                npc("Your memory has a door in it, and somebody has closed it. Doors open when they are touched. Look for the things you touched before.")
                return@talk
            }
            if (s == 30) {
                me("I remember now. That wanderer put me in a trance and sent me into the pyramid. What do I do?")
                val c = p.cat() ?: return@talk npc("I seldom discuss business with anyone who arrives alone. Bring me a cat, and we shall see.")
                npc("Help has a price. I am fond of riddles and I am fond of cats. If you answer my riddle, I'll help you and you may keep your cat. If you're wrong, the cat stays with me.")
                if (ask("I'll take that wager.", "I'm not gambling with my cat!") == 2) return@talk npc("Then you value it, which is to your credit. Goodbye.")
                npc("A husband and wife have six sons. Each of the sons has one sister. How many people are there in the family?")
                val a = ask("Seven.", "Nine.", "Twelve.", "Fourteen.", "I don't know.")
                if (a == 5) return@talk npc("Then come back when you do. I have all the time there is.")
                if (a != 2) { p.familiarManager.familiar?.sendChat("Mew!"); say("Your cat shakes its head and digs its claws into your leg.") }
                npc("Are you sure?")
                if (ask("I'm absolutely certain.", "Not really.") == 2) return@talk npc("Then think about it. Goodbye for now.")
                if (a == 2) {
                    npc("Two parents, six sons, and one sister who belongs to all of them. Nine. Keep your cat.")
                } else {
                    val pet = p.familiarManager.familiar
                    if (pet != null && pet.id == c) lose(p)
                    npc("No. The sons all share the one sister. There are nine. Come here, little one. You'll like it with me.")
                    me("My cat!", Face.SAD)
                }
                npc("Now, to business. What you carry was taken from the tomb of Klenter, and the whole city knows it. They call you a grave robber, and they are right.")
                p.give(TOKEN)
                to(p, 40)
                item(TOKEN, "The Sphinx gives you a token.")
                npc("Show that to the High Priest and he will at least listen to you. He's in the temple in the south-west.")
                return@talk about(p)
            }
            if (s == 40 && !p.owns(TOKEN)) {
                me("I've lost the token you gave me.")
                npc("I expected that. Here is another.")
                p.give(TOKEN)
            } else npc("You're back. Was there something else?")
            about(p)
        }
    }
    private fun lose(p: Player) {
        val m = p.familiarManager
        val pet = m.familiar as? content.global.skill.summoning.pet.Pet
        if (pet != null) m.removeDetails(pet.itemId)
        m.dismiss()
    }
    private suspend fun Talk.about(p: Player) {
        while (true) when (ask("What can you tell me about yourself?", "What's happening in the city?", "I'd better see the High Priest.")) {
            1 -> npc("I was here before the city, and I'll be here after it. The Menaphites have gods for everything: Icthlarin, who guides the dead, and Amascut his sister, who was once as good as he is. I take no sides. I like cats.")
            2 -> npc("Plagues. First the frogs, then the locusts, then the cattle, and now the people. The gates are barred so that it doesn't spread to Menaphos. The priests say the dead are unhappy. You might know something about that.")
            else -> return
        }
    }

    private suspend fun Talk.topics(jar: Boolean) {
        while (true) {
            val o = listOfNotNull(if (jar) "Why does the jar matter so much?" else null, "Tell me about the plagues.", "Tell me about Icthlarin.", "Tell me about the Devourer.", "I'd better be going.")
            when (ask(*o.toTypedArray()) + if (jar) 0 else 1) {
                1 -> { npc("We bury a person whole. Part of Klenter is in that jar, so part of him is in your hands, and the rest of him is walking about the city shouting. He can't rest until it is returned."); return }
                2 -> npc("Frogs and locusts to begin with. We laughed at those. Then the cattle fell sick, and then the children. The gates are sealed and there's not much food left.")
                3 -> npc("He is the guide of the dead. He walks beside us from this world to the next, and he stands between us and what would like to eat us on the way.")
                4 -> npc("Amascut. She was Icthlarin's sister, and she helped him once. Then she grew hungry. She devours the souls he is meant to protect. We don't say her name in here if we can help it.")
                else -> return
            }
        }
    }
    private fun priest(p: Player, n: NPC): Boolean = talk(p, n) {
        val s = at(p)
        when {
            s == 0 -> npc("These are bad days for visitors. Mind the frogs.")
            s < 40 -> npc("You dare come in here with that in your hands? Out! Out, before I have you walled up with him!", Face.ANGRY)
            s == 40 -> {
                npc("You! Give me one reason not to call the guards.", Face.ANGRY)
                if (!p.take(TOKEN)) return@talk me("I... haven't got one on me. The Sphinx said something about a token.")
                item(TOKEN, "You hold out the token. The High Priest turns it over twice before he speaks.")
                npc("The Sphinx vouches for you? Then I'll hear you out.")
                me("Somebody put me in a trance and made me take this jar. I didn't know what I was doing.")
                npc("I've heard worse excuses, but not from anyone carrying one of these. Then you must put it back. The pyramid was sealed against thieves: no hand of ours can open that door now. Only a cat can.")
                npc("Take a cat with you. Return the jar to the chamber in the west, to the very place it came from.")
                to(p, 50)
                topics(true)
            }
            s < 60 -> {
                if (!p.owns(jar(p).item)) {
                    me("I've lost the jar.")
                    npc("Lost it? Klenter hasn't. It was sitting on my altar this morning. Take it, and don't let go of it again.")
                    p.give(jar(p).item)
                }
                npc("The jar is still not where it belongs. Take a cat to the pyramid and put it back.")
                topics(true)
            }
            s == 60 -> {
                me("The jar is back where it came from.")
                npc("I felt it. So did he, I think. It's quieter. But a tomb that's been broken into isn't a tomb any more. Klenter has to be prepared and buried again, with the whole ceremony.")
                npc("We'll have to unseal the pyramid to do it. I don't like that. It'll be open to anything until we've finished, so I want it done quickly.")
                npc("Go and help the Embalmer and the Carpenter. The Embalmer is just south of here. The Carpenter lives on the east side, past the pyramid. When they're ready, we're ready.")
                to(p, 62)
                topics(false)
            }
            s == 62 -> {
                npc("Have you helped the Embalmer and the Carpenter? One is south of this temple. The other is on the east side of the city.")
                topics(false)
            }
            s == 70 -> {
                me("The Embalmer has everything he needs, and I have the holy symbol.")
                if (!p.owns(HOLY)) return@talk npc("Then where is it? Go back to the Carpenter. We can't hold a burial without it.")
                npc("Then we begin at once. We'll be in the chamber on the east side of the pyramid. Bring the symbol and join us. You began this, and you ought to see it finished.")
                to(p, 72)
            }
            s in 71..79 -> npc("What are you doing out here? The ceremony is in the pyramid, in the east chamber!")
            s in 80..89 -> thanks(p)
            s == 90 -> {
                npc("It's done. Klenter is buried, and I've not heard a sound out of him since.")
                me("The Wanderer was the Devourer all along. She'd have made me kill all of you. Icthlarin himself set me free.")
                npc("Then you've stood in better company than I ever have. I was wrong about you, and I'm glad to say so.")
                npc("You've a way with cats. We've kept this amulet for a long time, waiting for somebody it would suit. Wear it, and you'll understand what they're saying. I can't promise you'll like it.")
                if (at(p) == 90) complete(p)
            }
            else -> {
                if (!p.owns(AMULET) && !p.owns(6544)) {
                    me("I'm afraid I've lost that amulet.")
                    npc("Then it's as well that we made two.")
                    p.give(AMULET)
                } else npc("Welcome, friend. The city is mending, a little every day.")
            }
        }
    }
    private suspend fun Talk.thanks(p: Player) {
        npc(HIGH_PRIEST, "He's breathing. He'll be himself again soon. How did you know? What was that thing?")
        me("She was a wanderer, out in the desert. She hypnotised me. She sent me here to steal the jar and to hide an unholy symbol in this chamber, so that she could get in while your seals were broken.")
        npc(HIGH_PRIEST, "That was no wanderer. That was the Devourer, and you turned her away at the door. The holy symbol, please. Let's finish what we came for.")
        p.take(HOLY)
        to(p, 84)
        npc(HIGH_PRIEST, "There. Klenter is at rest. Come and see me in the city, and leave this place to him.")
        if (!inside(p)) flashbackFour(p)
    }

    private fun embalmer(p: Player, n: NPC): Boolean = talk(p, n) {
        val s = at(p)
        if (s == 60) return@talk npc("I hear the jar's back. Talk to the High Priest. I don't start work until he says so.")
        if (s > 62 || embalmed(p)) return@talk npc(if (s >= 100) "Busy, busy. There's always another one." else "You've brought everything I need. Go and see about the Carpenter, and then tell the High Priest.")
        npc("The High Priest sent you? Good. I can't wrap a man in good intentions. I'm short of nearly everything.")
        val got = ArrayList<String>()
        if (!has(p, "salt") && (p.take(SALT_BAG) || p.take(SALT_PILE))) { flag(p, "salt", 1); got += "salt" }
        if (!has(p, "sap") && p.take(SAP)) { flag(p, "sap", 1); got += "sap" }
        if (!has(p, "linen") && p.take(LINEN)) { flag(p, "linen", 1); got += "linen" }
        if (got.isNotEmpty()) {
            me("I've brought you some " + got.joinToString(" and some ") + ".")
            if (embalmed(p)) {
                npc("Salt, sap and linen. That's the lot! I'll have him looking better than he did alive. " + if (has(p, "symbol")) "Tell the High Priest I'm ready." else "Has anyone seen to the Carpenter?")
                return@talk ready(p)
            }
        }
        while (true) {
            val need = listOf("salt" to "Where can I get salt?", "sap" to "Where can I get sap?", "linen" to "Where can I get linen?").filter { !has(p, it.first) }
            npc("I still need " + need.map { mapOf("salt" to "salt", "sap" to "a bucket of tree sap", "linen" to "clean linen")[it.first]!! }.joinToString(" and ") + ".")
            val r = ask(*(need.map { it.second } + "All right, I'll see what I can do.").toTypedArray())
            if (r > need.size) return@talk
            when (need[r - 1].first) {
                "salt" -> npc("There's a lake west of the northern gate that's so salty nothing lives in it. Fill a bucket there and pour it into the suntrap, just east of here. The sun does the rest.")
                "sap" -> npc("Take a knife to one of those pointed evergreen trees, with a bucket under the cut. You won't find one in the desert, I'm afraid.")
                else -> npc("Raetul sells cloth, over in the north-east by the silk stall. Tell him it's for me.")
            }
        }
    }
    private fun embalmed(p: Player) = has(p, "salt") && has(p, "sap") && has(p, "linen")
    private fun ready(p: Player) { if (at(p) == 62 && embalmed(p) && has(p, "symbol")) to(p, 70) }

    private fun carpenter(p: Player, n: NPC): Boolean = talk(p, n) {
        val s = at(p)
        if (s == 60) return@talk npc("The High Priest hasn't given the word yet. I can't start before he does.")
        if (s >= 84) return@talk npc("I do hope that's the last coffin for a while.")
        if (!has(p, "symbol")) {
            npc("You're the one who's helping, are you? The coffin's done. I still need to make the holy symbol for the lid, and I've no wood fit for it. It has to be willow.")
            if (!p.take(WILLOW)) return@talk me("I'll go and find you some willow logs.")
            me("Will this do?")
            npc("That's lovely stuff. Give me a moment.")
            wait(4)
            flag(p, "symbol", 1)
            p.give(HOLY)
            item(HOLY, "The Carpenter hands you a holy symbol, still smelling of sap.")
            npc("Take care of it. " + if (embalmed(p)) "You can tell the High Priest we're ready." else "The Embalmer could still use a hand, I think.")
            return@talk ready(p)
        }
        if (!p.owns(HOLY)) {
            me("I've lost the holy symbol.")
            npc("You've what? I spent all morning on that! Well, I'd some willow left over. Here. Don't come back for a third.", Face.ANGRY)
            return@talk p.give(HOLY)
        }
        npc("You have the symbol. Keep it safe until the ceremony.")
    }
    private fun raetul(p: Player, n: NPC): Boolean = talk(p, n) {
        npc("Cloth! Fine cloth! Hardly any plague on it at all!")
        if (at(p) < 62) return@talk
        me("I need some linen for the Embalmer.")
        npc("Thirty coins a sheet. I know, I know, but nothing's come through that gate in weeks.")
        when (ask("Here's thirty coins.", "That's too much for me.")) {
            1 -> when {
                !p.holds(995, 30) -> me("I don't have that much on me.")
                !p.room() -> Unit
                p.take(995, 30) -> { p.give(LINEN); item(LINEN, "Raetul measures out a sheet of linen.") }
            }
            else -> npc("Then he'll have to be buried in his socks.")
        }
    }

    // ---- the pyramid ----
    private fun inside(p: Player) = p.location.x in 3264..3327 && p.location.y in 9160..9215
    private fun enter(p: Player) {
        p.setAttribute("icth:seen", 0)
        p.go(3276, 9171)
        later(1) { watch(p) }
    }
    private fun outside(p: Player) = p.go(3294, 2782)

    private fun door(p: Player): Boolean {
        val s = at(p)
        if (s == 0 && getStage(p) < 100) return p.tell("The door won't move. There's a picture of a cat carved into it.")
        if (s == 0 || s >= 84) return p.think("That's somebody's tomb. I'll leave it in peace.")
        if (s < 20) return p.tell("The door won't move.")
        if (s == 20) return scene(p) {
            me("This door... I've seen it before. I put my hand on it, just here...")
            say("You remember.")
            enter(p)
            wait(2)
            me("I came down here on my own. I had to reach the chamber on the west side, past the pit. There were traps.")
        }
        if (s in 30..49) return p.think(if (s == 30) "I got in here once, but the door won't move for me now. The Sphinx might know why." else "I should show the Sphinx's token to the High Priest first.")
        if (p.cat() == null) return p.tell("The door won't move. The cat carved into it seems to be looking past you, as if something were missing.")
        if (s in 60..71) return p.think("There's no reason to go back in there yet. I should talk to the High Priest.")
        p.familiarManager.familiar?.sendChat("Miaow!")
        p.msg("Your cat paws at the stone, and the door swings open.")
        enter(p)
        return true
    }

    /** Crushers squeeze anyone beside them; two loose floors drop the unwary back to the entrance, once each. */
    private fun watch(p: Player) {
        if (p.getAttribute("icth:watch", false)) return
        p.setAttribute("icth:watch", true)
        GameWorld.Pulser.submit(object : Pulse(1) {
            override fun pulse(): Boolean {
                if (!p.isActive || !inside(p) || p.skills.lifepoints <= 0) { p.removeAttribute("icth:watch"); return true }
                val l = p.location
                val moving = p.walkingQueue.isMoving
                if (GameWorld.ticks % 4 == 0 && crushers.any { it.first == l.x && it.second != l.y && kotlin.math.abs(it.second - l.y) == 1 }) {
                    impact(p, (1..4).random())
                    p.msg(if (moving) "The wall slams out and catches you as you pass!" else "The wall slams into you. This is no place to stand still!")
                }
                val seen = p.getAttribute("icth:seen", 0)
                for ((i, t) in loose.withIndex()) if (seen and (1 shl i) == 0 && l.y in t.first..t.first + 1 && l.x in t.second) {
                    p.setAttribute("icth:seen", seen or (1 shl i))
                    p.pulseManager.clear(); p.walkingQueue.reset()
                    if (p.locks.isMovementLocked) return false
                    impact(p, 2)
                    p.lock(3); animate(p, 1950)
                    later(2) { if (inside(p)) p.go(3276, 9171) }
                    p.msg("The floor gives way! You slide down a chute and land where you came in.")
                    p.msg("You'll know that loose slab when you see it again.")
                }
                return false
            }
        })
    }
    private val crushers = listOf(3288 to 9171, 3289 to 9171, 3290 to 9170, 3291 to 9170, 3292 to 9171, 3293 to 9171, 3294 to 9170, 3295 to 9170,
        3296 to 9188, 3297 to 9188, 3299 to 9189, 3300 to 9189, 3302 to 9188, 3303 to 9188)
    /** First row of each loose floor and the columns it covers; the other side of the passage is safe. */
    private val loose = listOf(9172 to 3308..3309, 9175 to 3310..3311)

    private fun jump(p: Player): Boolean {
        val s = at(p)
        val y = p.location.y
        val x = if (p.location.x <= 3293) 3291 else 3296
        if (y >= 9198) { hop(p, x, 9193); return true }
        if (y > 9193) return false
        if (p.settings.runEnergy < 20) return p.think("I'm too worn out to jump that. I need to get my breath back.")
        p.settings.updateRunEnergy(20.0)
        if ((0..99).random() < 25 - p.level(Skills.AGILITY) / 3) {
            p.lock(4); animate(p, 2583); p.msg("You don't jump far enough, and tumble down into the dark.")
            later(3) { impact(p, 5); p.go(3298, 9188); p.msg("You crawl out of a crack near the crushers, badly bruised.") }
            return true
        }
        hop(p, x, 9198)
        if (s == 50) later(3) { if (inside(p) && at(p) == 50) flashbackTwo(p) }
        if (s == 72) later(3) { if (inside(p) && at(p) == 72) flashbackThree(p) }
        return true
    }

    private fun flashbackTwo(p: Player) = scene(p) {
        me("The jar. I remember picking up the jar...")
        say("You remember standing in the west chamber. Four jars stand on a shelf along the east wall.")
        flag(p, "memory", 1)
        shelves(p)
        p.go(3283, 9195)
        wait(1)
        me("She told me which one to take. It had a lid shaped like ${jar(p).lid}.")
    }
    private fun shelf(p: Player, j: Jar): Boolean {
        val s = at(p)
        if (!has(p, "memory")) return p.think(if (s < 60) "These don't belong to me. I'm here to bring one back." else "I'm never touching one of those again.")
        if (j !== jar(p)) return p.think("No, it wasn't that one. She told me to take the one with a lid like ${jar(p).lid}.")
        if (p.fighting()) return p.tell("Something is standing between you and the jar.")
        if (!has(p, "beaten")) {
            p.msg("As your fingers touch the jar, something rises up out of the floor!")
            val f = Foe(j.guardian, at(3283, 9194), p, if (j.guardian == 2007) 75 else 68, if (j.guardian == 2007) 62 else 56,
                if (j.guardian == 2010 || j.guardian == 2008) CombatStyle.MAGIC else CombatStyle.MELEE) {
                if (p.isActive && inside(p) && has(p, "memory")) { flag(p, "beaten", 1); p.msg("The apparition of ${j.god} fades away. Nothing is guarding the jar now.") }
            }.begin(false)
            if (f.properties.combatPulse.style == CombatStyle.MAGIC) f.properties.autocastSpell = DefaultCombatSpell(f)
            f.sendChat("Who disturbs the rest of Klenter?")
            f.attack(p)
            return true
        }
        return scene(p) {
            say("You lift the jar from the shelf. It's heavier than it looks.")
            me("And I walked out with it, and jumped the pit, and she was waiting...")
            flag(p, "memory", 0); flag(p, "beaten", 0)
            to(p, 54)
            shelves(p)
            p.go(3291, 9198)
            wait(1)
            me("That's where it belongs, then. Behind that door on the west side.")
        }
    }
    private fun lay(p: Player, id: Int): Boolean {
        val j = jar(p)
        if (at(p) != 54 || id != j.item || !inside(p) || !p.location.withinDistance(at(3285, j.y), 3) || p.location.y > 9198) return false
        if (!p.take(id)) return true
        to(p, 60)
        return p.tell("You set the jar down in the gap on the shelf. Somewhere far above you, a voice stops shouting.")
    }

    // ---- the tile puzzle on the west door ----
    /** Each set bit is a tile showing its dark side. */
    private fun flip(tiles: Int, i: Int): Int {
        var t = tiles
        for (dx in -1..1) for (dy in -1..1) {
            val x = i % 5 + dx; val y = i / 5 + dy
            if (x in 0..4 && y in 0..4) t = t xor (1 shl (y * 5 + x))
        }
        return t
    }
    private fun scrambled() = intArrayOf(0, 6, 12, 18, 22).fold(0) { t, i -> flip(t, i) }
    private fun draw(p: Player) {
        val t = p.getAttribute("icth:tiles", scrambled())
        for (i in 0..24) p.packetDispatch.sendAngleOnInterface(PUZZLE, 5 + i, 328, 0, if (t and (1 shl i) != 0) 1024 else 0)
    }
    private fun tile(p: Player, button: Int) {
        if (button == 30) p.setAttribute("icth:tiles", scrambled())
        else if (button in 5..29) p.setAttribute("icth:tiles", flip(p.getAttribute("icth:tiles", scrambled()), button - 5))
        else return
        draw(p)
        if (p.getAttribute("icth:tiles", -1) != 0) return
        p.removeAttribute("icth:tiles")
        closeInterface(p)
        if (at(p) == 20) {
            scene(p) {
                say("The last tile turns gold and the door grinds open. And with that, the rest of it comes back to you.")
                to(p, 30)
                outside(p)
                p.skills.lifepoints = p.skills.getStaticLevel(Skills.HITPOINTS)
                wait(1)
                me("The wanderer! She put me in a trance, and sent me in there to steal this jar. But why? I should talk to somebody who knows about minds. The Sphinx, perhaps.")
            }
        } else through(p, 3280)
    }
    private fun through(p: Player, x: Int) { p.lock(2); p.go(x, if (p.location.y >= 9200) 9198 else 9200) }

    private fun westDoor(p: Player): Boolean {
        val s = at(p)
        if (p.location.y < 9200) {
            if (has(p, "memory")) return p.think("Not yet. I didn't leave without the jar.")
            through(p, 3280); return true
        }
        if (s >= 60) return p.think("Klenter's jars are all in there now, and they can stay there.")
        p.setAttribute("icth:tiles", scrambled())
        openInterface(p, PUZZLE)
        draw(p)
        return true
    }

    // ---- the ceremony ----
    private fun flashbackThree(p: Player) = scene(p) {
        me("Wait. There was something else. I came to the other chamber too...")
        say("You remember standing in the east chamber, before anybody had been laid to rest there. You have something in your hand that you don't like the feel of.")
        flag(p, "hiding", 1)
        if (!p.holds(UNHOLY)) p.give(UNHOLY)
        p.go(3306, 9197)
        wait(1)
        me("She told me to hide this symbol where the priests wouldn't find it.")
    }
    private fun hide(p: Player, table: Boolean): Boolean {
        if (!has(p, "hiding") || at(p) != 72) return false
        if (table) return p.think("Under the table? No. Somebody would see it as soon as they knelt down.")
        if (!p.holds(UNHOLY)) return p.think("I need to be holding that symbol.")
        return scene(p) {
            p.take(UNHOLY)
            item(UNHOLY, "You slide the unholy symbol down inside the sarcophagus, where nobody will look.")
            flag(p, "hiding", 0)
            to(p, 74)
            p.go(3296, 9198)
            wait(1)
            me("It's still in there! That's what she wanted: something of hers inside the chamber, on the day the seals were broken. I have to stop the ceremony!")
        }
    }
    private fun eastDoor(p: Player): Boolean {
        val s = at(p)
        if (p.location.y < 9200) {
            if (has(p, "hiding")) return p.think("Not until I've hidden the symbol.")
            if (p.fighting()) return p.think("I can't leave them alone with him!")
            if (s in 80..83) return p.think("I should talk to the High Priest before I go.")
            if (s == 84) return flashbackFour(p)
            through(p, 3306); return true
        }
        if (s in 80..83) { through(p, 3306); later(1) { chamber(p) }; return true }
        if (s != 74 && s != 76) return p.tell("The door is shut fast.")
        return scene(p) {
            through(p, 3306)
            wait(1)
            chamber(p)
            if (s == 74) {
                me("Stop! You have to stop the ceremony!")
                npc(HIGH_PRIEST, "It can't be stopped now. The words have been said. What's the matter with you?", Face.ANGRY)
                val w = actor(p, WANDERER, 3304, 9197)
                p.setAttribute("icth:her", w)
                sendGraphics(110, w.location)
                npc(WANDERER, "There you are, my little helper. You did everything I asked.")
                npc(HIGH_PRIEST, "Who is that? How did she get in here?", Face.AFRAID)
                npc(WANDERER, "You've called me the Devourer in your prayers often enough. Thief, one more thing. Kill them. All of them.")
                me("No. I'm not yours any more.")
                npc(WANDERER, "No? A pity. Then I'll borrow one of theirs.", Face.EVIL_LAUGH)
                w.clear()
                to(p, 76)
                npc(HIGH_PRIEST, "She's taken one of us! Please, protect the others!", Face.AFRAID)
            } else npc(HIGH_PRIEST, "He's still possessed! Help us!", Face.AFRAID)
            possessed(p)
        }
    }
    /** Puts the mourners in the chamber for this player. */
    private fun chamber(p: Player) {
        p.getAttribute<List<NPC>?>("icth:mourners")?.forEach { it.clear() }
        p.setAttribute("icth:mourners", listOf(actor(p, HIGH_PRIEST, 3303, 9197, dir = Direction.EAST), actor(p, 1988, 3301, 9194, dir = Direction.EAST), actor(p, 1989, 3309, 9194, dir = Direction.WEST)))
    }
    private fun possessed(p: Player) {
        if (p.fighting()) return
        val f = Foe(1991, at(3307, 9194), p, 90, 65, CombatStyle.MAGIC) { f ->
            if (p.isActive && inside(p) && at(p) == 76) {
                to(p, 80)
                drop(p, listOf(2428, 2432, 3032, 3040).random(), f.location.x, f.location.y)
                p.msg("The priest crumples to the floor, blinks, and asks what he's doing down there.")
            }
        }.begin(false)
        f.properties.autocastSpell = DefaultCombatSpell(f)
        f.attack(p)
    }
    private fun flashbackFour(p: Player): Boolean = scene(p) {
        me("I remember the rest of it now. I was on my way out, that first time, and somebody stopped me.")
        npc(WANDERER, "Bring it to me, my little helper. Quickly.")
        npc(ICTHLARIN, "That is far enough, sister. This one isn't yours, and neither is what they carry.")
        npc(WANDERER, "Still guarding the dead, brother? You should try them. You might develop a taste.", Face.EVIL_LAUGH)
        npc(ICTHLARIN, "Go. And you, mortal: wake up. What you took, you can still put back.")
        to(p, 90)
        outside(p)
        wait(1)
        me("So that's how I came to wake up in the city. I should tell the High Priest.")
    }

    override fun hooks(on: Hooks) {
        // People the base world never placed.
        place(HIGH_PRIEST, 3281, 2769, dir = Direction.NORTH)
        place(1988, 3279, 2772, dir = Direction.EAST)
        place(1989, 3283, 2769, dir = Direction.WEST)
        place(EMBALMER, 3281, 2755, dir = Direction.NORTH)
        place(CARPENTER, 3314, 2772)
        place(RAETUL, 3312, 2782, dir = Direction.WEST)
        place(SIAMUN, 3310, 2788, roam = 2)
        place(JEX, 3298, 2806, roam = 3)
        for ((x, y) in listOf(3310 to 9180, 3307 to 9181)) place(2015, x, y, roam = 4).isAggressive = true

        on.npc(2002, 2005, 2006) { p, n -> wanderer(p, n) }
        on.obj(6581, opt = "enter") { p, _ -> p.think("It smells dreadful in there. I'm not going in.") }
        on.npc(*people) { p, n -> citizen(p, n) }
        on.npc(KLENTER) { p, n -> klenter(p, n) }
        on.npc(SPHINX) { p, n -> sphinx(p, n) }
        on.npc(HIGH_PRIEST) { p, n -> if (inside(p) && at(p) in 80..83) talk(p, n) { thanks(p) } else priest(p, n) }

        // Ways in and out of the city.
        on.obj(6620, opt = "climb-through") { p, _ ->
            if (at(p) >= 20 || getStage(p) >= 100) { p.lock(2); animate(p, 827); later(1) { p.go(3323, 2856) } } else p.msg("You can't get through there.")
            true
        }
        on.obj(6621, 6623, opt = "enter") { p, _ ->
            if (at(p) >= 20 || getStage(p) >= 100) { p.lock(2); animate(p, 827); later(1) { p.go(3320, 2796) } } else p.msg("It's only a rock.")
            true
        }
        on.obj(20391, opt = "open|use-quickly") { p, o ->
            when {
                getStage(p) >= 100 -> false
                at(p) >= 60 -> { core.game.global.action.DoorActionHandler.handleDoor(p, o); true }
                else -> p.tell("The guards on the gate shake their heads. Nobody goes in or out while there's plague in the city.")
            }
        }
        on.reach(6614) { _, _ -> at(3294, 2781) }
        on.obj(6614, opt = "touch|open") { p, _ -> door(p) }

        // Inside the pyramid.
        on.obj(6645, opt = "climb-up") { p, _ ->
            if (at(p) == 20) scene(p) {
                say("If you leave now, you'll lose hold of the memory.")
                if (ask("Leave the pyramid.", "Stay here.", speak = false) == 1) outside(p)
            } else { p.lock(2); animate(p, 828); later(1) { outside(p) }; true }
        }
        on.reach(6632) { p, _ -> at(if (p.location.x <= 3293) 3291 else 3296, if (p.location.y >= 9198) 9198 else 9193) }
        on.obj(6632, opt = "jump-across") { p, _ -> jump(p) }
        on.reach(6643) { p, o -> at(o.location.x, if (p.location.y >= 9200) 9200 else 9198) }
        on.obj(6643, opt = "open") { p, o -> if (o.location.x < 3293) westDoor(p) else eastDoor(p) }
        InterfaceListeners.add(PUZZLE) { p, _, _, b, _, _ ->
            if (b == 32) closeInterface(p) else if (inside(p) && at(p) in 20..59) tile(p, b)
            true
        }
        for ((i, j) in jars.withIndex()) on.obj(6634 + 2 * i, 6635 + 2 * i, opt = "take") { p, _ -> shelf(p, j) }
        on.item(*jarIds, opt = "drop") { p, i -> lay(p, i.id) }
        on.useOnObj(jarIds, IntArray(8) { 6634 + it }) { p, u, _ -> lay(p, u.id) || p.tell("That isn't where it belongs.") }
        on.useOnObj(ids(UNHOLY), ids(6644)) { p, _, _ -> hide(p, true) }
        on.useOnObj(ids(UNHOLY), ids(6630)) { p, _, _ -> hide(p, false) }
        on.obj(6630, opt = "search") { p, _ -> hide(p, false) || p.think("I've robbed enough of the dead for one lifetime.") }
        on.obj(6646, opt = "open") { p, _ -> p.tell("The chest is empty. Somebody else got here first.") }

        // Salt for the Embalmer.
        on.useOnObj(ids(BUCKET), ids(6605)) { p, _, _ -> animate(p, 827); if (p.swap(BUCKET, SALT_WATER)) p.msg("You fill the bucket with very salty water."); true }
        on.useOnObj(ids(SALT_WATER), ids(6606)) { p, _, _ ->
            if (p.room() && p.swap(SALT_WATER, BUCKET)) { p.give(SALT_PILE); p.msg("The water hisses away in the heat, and leaves a pile of salt behind.") }
            true
        }
    }
}
