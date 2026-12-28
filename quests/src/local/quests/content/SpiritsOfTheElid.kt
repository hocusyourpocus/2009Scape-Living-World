package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.IntType
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import local.quests.*

/** Spirits of the Elid: a dry fountain, a locked cave under a waterfall, and a genie who collects souls. */
object SpiritsOfTheElid : LwQuest(Quests.SPIRITS_OF_THE_ELID, 2, 115) {
    override val key = "elid"
    override val start = "I can start this quest by speaking to !!Awusah the Mayor?? in !!Nardah??, in the Kharidian Desert."
    override val log = listOf(
        10 to "Nardah's fountain has run dry, and the mayor blames a curse. I agreed to look into it. !!Ghaslor the Elder??, in the north of the town, knows the old stories.",
        20 to "Ghaslor told me of the !!spirits of the River Elid??, who live in a cave behind a waterfall to the north. His !!ballad?? describes how the priests used to visit them.",
        40 to "The spirits hold back the water because a !!statuette?? of Elidinis was thrown out of its shrine. I should ask !!Awusah?? what became of it.",
        50 to "The statuette was thrown into a !!crevice?? in the desert west of Nardah. I will need a !!rope?? and a !!light source?? to look for it.",
        60 to "A !!genie?? has the statuette. He will trade it for the !!sole?? of the mayor. A knife and a pair of Awusah's shoes should do it.",
        70 to "I have the statuette. I should put it back on its !!plinth?? in Nardah's shrine.",
        100 to "I returned the statuette to the shrine, and the water flows in Nardah again.")

    private const val AWUSAH = 3040; private const val GHASLOR = 3029; private const val SHIRATTI = 3044; private const val GENIE = 3022
    private const val NIRRIE = 3023; private const val TIRRIE = 3024; private const val HALLAK = 3025
    private const val BLACK = 3026; private const val WHITE = 3027; private const val GREY = 3028
    private const val STATUETTE = 6785; private const val TOP = 6786; private const val LEGS = 6787
    private const val TORN_TOP = 6788; private const val TORN_LEGS = 6789; private const val SHOES = 6790; private const val SOLE = 6791
    private const val KEY = 6792; private const val BALLAD = 6793; private const val ROPE = 954
    private const val STAB = 0; private const val SLASH = 1; private const val CRUSH = 2
    private val LIGHTS = intArrayOf(33, 32, 594, 4531, 4534, 4524, 4539, 4550, 4702, 5013, 9065)

    private fun flowing(p: Player) = done(p) || at(p) == 0 && Legacy.is_(p)
    private fun sync(p: Player) = setVarbit(p, 1444, if (flowing(p)) 60 else 0)
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) {
        later(3) { if (p.isActive) { sync(p); setVarbit(p, 1449, flag(p, "east")); setVarbit(p, 1450, flag(p, "south")); setVarbit(p, 1451, flag(p, "north")) } }
    }

    override fun extra(p: Player): List<String> = if (at(p) != 20) emptyList() else listOf(
        if (p.owns(TOP) && p.owns(LEGS)) "I have mended the priest's robes." else "The ballad speaks of the priest's !!robes??. Old clothes may still be stored in Nardah's shrine.",
        if (p.owns(KEY)) "I have the ancestral key." else "The !!key?? to the cave lies on a table in the shrine, out of arm's reach.",
        "I must wear both robes, and use the key on the door in the cave. The water has to run through three channels beyond it.")

    override fun reward(r: Reward) {
        r.xp(Skills.PRAYER, 8000); r.xp(Skills.THIEVING, 1000); r.xp(Skills.MAGIC, 1000)
        r.text("Use of Nardah's fountain and shrine"); r.text("The Robe of Elidinis"); r.icon(STATUETTE)
    }

    override fun hooks(on: Hooks) {
        spawnItem(KEY, 3432, 2928)
        spawnItem(SHOES, 3437, 2914)
        place(NIRRIE, 3368, 9588); place(TIRRIE, 3369, 9588); place(HALLAK, 3370, 9588)

        on.npc(AWUSAH) { p, n -> awusah(p, n) }
        on.npc(GHASLOR) { p, n -> ghaslor(p, n) }
        on.npc(SHIRATTI) { p, n -> shiratti(p, n) }
        on.npc(GENIE) { p, n -> genie(p, n) }
        on.npc(NIRRIE, TIRRIE, HALLAK) { p, n -> spirits(p, n) }
        on.item(BALLAD, opt = "read") { p, _ -> scene(p) {
            say("The ink has faded, but Ghaslor has gone over the words again:")
            say("In linen fine the servant came, both robe and skirt he wore, and with his fathers' key in hand he stood before the door.")
            say("Three sleepers rose to bar his way, of black and grey and white. By point, by edge, by weight they fell, for each he chose aright.")
            say("With nimble hand, with iron pick, with arrow or with art, he let the waters run once more, and met the river's heart.")
        } }
        on.useOnNpc(ids(SOLE), ids(GENIE)) { p, _, n -> genie(p, n) }
        on.useOnNpc(ids(946), ids(AWUSAH)) { p, _, n -> if (at(p) != 60) false else talk(p, n) { npc("Put that knife away! Whatever you want with my shoes, you will not have it while I am standing in them.") } }

        // ---- the shrine ----
        on.obj(10382, opt = "open") { p, o -> if (at(p) !in 10..39) false else { p.lock(1); swapFor(o, 10385, 100); p.msg("You open the cupboard."); true } }
        on.obj(10384, opt = "open") { p, o -> if (at(p) !in 10..39) false else { p.lock(1); swapFor(o, 10386, 100); p.msg("You open the cupboard."); true } }
        on.obj(10385, 10386, 10387, opt = "search") { p, _ ->
            when {
                at(p) < 20 -> p.tell("There are some old rags in here. They are no use to you at the moment.")
                (p.owns(TOP) || p.owns(TORN_TOP)) && (p.owns(LEGS) || p.owns(TORN_LEGS)) -> p.tell("There is nothing else of interest in the cupboard.")
                !p.room(2) -> true
                else -> {
                    if (!p.owns(TOP) && !p.owns(TORN_TOP)) p.give(TORN_TOP)
                    if (!p.owns(LEGS) && !p.owns(TORN_LEGS)) p.give(TORN_LEGS)
                    p.shows(TORN_TOP, "Folded at the back you find the two halves of a priest's robe, badly torn.")
                }
            }
        }
        for ((torn, whole) in listOf(TORN_TOP to TOP, TORN_LEGS to LEGS)) for (tool in intArrayOf(1733, 1734)) on.useOnItem(tool, torn) { p, _, _ ->
            if (!p.holds(1733)) p.msg("You need a needle to mend the robe.")
            else if (!p.holds(1734)) p.msg("You need some thread to mend the robe.")
            else if (p.take(1734) && p.swap(torn, whole)) { animate(p, 1249); p.msg("You stitch the torn robe back together.") }
            true
        }
        on.ground(KEY) { p, _ -> p.tell("The key lies on a table on the far side of a barred opening. You can see it, but you can't reach it.") }
        on.ground(SHOES) { p, _ ->
            if (at(p) != 60) p.tell("They must belong to the mayor. You have no use for somebody else's shoes.")
            else if (p.owns(SHOES) || p.owns(SOLE)) p.tell("You already have what you need from the mayor's shoes.")
            else false
        }
        on.useOnObj(ids(STATUETTE), ids(10389, 10438)) { p, _, _ ->
            if (at(p) >= 70 && p.take(STATUETTE)) scene(p) {
                p.msg("You set the statuette of Elidinis back on its plinth.")
                anim(827, 3)
                say("For a moment nothing happens. Then, somewhere under the floor, you hear water.")
                say("Outside, the fountain coughs, splutters, and begins to flow.")
                complete(p)
            }
            true
        }
        on.obj(10439, 10389, opt = "pray-at") { p, _ ->
            if (!flowing(p)) p.tell("There is nothing on the plinth to pray to.")
            else {
                animate(p, 645); p.skills.rechargePrayerPoints(); p.skills.lifepoints = maxOf(p.skills.lifepoints, p.skills.maximumLifepoints)
                p.settings.updateRunEnergy(-100.0); p.settings.setSpecialEnergy(100); curePoison(p)
                for (i in 0 until 24) if (i != Skills.PRAYER && i != Skills.HITPOINTS && p.skills.getLevel(i) < p.skills.getStaticLevel(i)) p.skills.setLevel(i, p.skills.getStaticLevel(i))
                p.msg("You pray to Elidinis and feel completely refreshed."); true
            }
        }
        on.useOnObj(ids(1925, 229, 1935, 1923, 1825, 1827, 1829, 1831), ids(10388, 10437)) { p, _, _ ->
            if (flowing(p)) false else p.tell("The fountain is bone dry. There is nothing here but dust.")
        }

        // ---- the waterfall cave ----
        on.useOnObj(ids(ROPE), ids(6382)) { p, _, _ ->
            if (at(p) < 20) p.tell("You could climb up there, but you see no reason to.")
            else scene(p) { p.msg("You throw the rope over the root and pull yourself up behind the waterfall."); anim(828, 2); p.go(3349, 9536) }
        }
        on.reach(6382) { _, _ -> at(3372, 3129) }
        on.obj(10417, opt = "leave") { p, _ -> p.go(3372, 3129); true }
        on.obj(10427, 10429, opt = "open") { p, _ -> gate(p) }
        on.useOnObj(ids(KEY), ids(10427, 10429)) { p, _, _ -> gate(p) }
        on.reach(10427, 10429) { p, o -> at(o.location.x, if (p.location.y <= 9544) 9544 else 9545) }

        room(on, 10420, "south", WHITE, STAB) { p -> if (p.location.y >= 9543) at(3365, 9541) else at(3365, 9543) }
        room(on, 10421, "east", GREY, SLASH) { p -> if (p.location.x <= 3373) at(3375, 9547) else at(3373, 9547) }
        room(on, 10419, "north", BLACK, CRUSH) { p -> if (p.location.x <= 3371) at(3373, 9556) else at(3371, 9556) }

        on.obj(10399, 10407, opt = "clear") { p, _ -> clear(p, "south", 1450, Skills.THIEVING, 881, "Your fingers work into the crack and pull the blockage loose.") }
        on.obj(10396, 10405, opt = "clear") { p, _ ->
            val tool = pickaxe(p)
            if (tool == null) p.tell("Rubble has set hard in this channel. You would need a pickaxe to break it up.")
            else clear(p, "east", 1449, Skills.MINING, tool.animation.id, "You break up the rubble and the water carries it away.")
        }
        val shoot = (841..861 step 2).toList() + listOf(837, 9174, 9176, 9177, 9179, 9181, 9183, 9185, 11235, 4212, 4734) + (839..853).toList() + (863..876).toList() + (806..811).toList() + (882..893).toList() + listOf(556, 555, 557, 554, 558, 562, 560, 565)
        on.useOnObj(shoot.distinct().toIntArray(), ids(10393, 10409)) { p, item, _ ->
            if (p.level(Skills.RANGE) < 37) p.tell("You need a Ranged level of 37 to hit the target.")
            else clear(p, "north", 1451, Skills.RANGE, if (item.id in 554..565) 711 else 426, "You strike the target across the channel. The plate drops, and water pours through.")
        }
        on.obj(10423, 10425, opt = "open") { p, o ->
            if (p.location.y <= 9558 && !(has(p, "east") && has(p, "south") && has(p, "north")))
                p.tell("The door will not move. Three dry channels lead away from it, to the south, the east and the north-east.")
            else hop(p, o.location.x, if (p.location.y <= 9558) 9559 else 9557, 819)
        }
        on.reach(10423, 10425) { p, o -> at(o.location.x, if (p.location.y <= 9558) 9557 else 9559) }

        // ---- the genie ----
        on.useOnObj(ids(ROPE), ids(10416)) { p, _, _ -> crevice(p) }
        on.obj(10416, opt = "climb-down") { p, _ -> crevice(p) }
        on.obj(10434, opt = "climb") { p, _ -> climb(p, 3372, 2905, 0, true) }
        on.obj(10431, opt = "open") { p, _ -> hop(p, 3371, if (p.location.y <= 9312) 9313 else 9311, 819) }
        on.reach(10431) { p, _ -> at(3371, if (p.location.y <= 9312) 9311 else 9313) }
        on.useOnItem(946, SHOES) { p, _, _ ->
            if (p.location.withinDistance(Location.create(3443, 2914, 0), 6) && p.location.x >= 3439) p.tell("Awusah would see you. Better to do this somewhere he can't watch.")
            else { if (p.swap(SHOES, SOLE)) { p.msg("You cut the sole away from one of the shoes."); p.shows(SOLE, "The sole of Awusah the Mayor.") }; true }
        }
    }

    private fun gate(p: Player): Boolean {
        val x = if (p.location.x <= 3353) 3353 else 3354
        return when {
            p.location.y >= 9545 -> hop(p, x, 9543, 819)
            !p.holds(KEY) -> p.tell("The door is locked. The lock is old, and shaped for a very particular key.")
            !p.wearing(TOP) || !p.wearing(LEGS) -> p.tell("The key turns, but the door stays shut. A carving shows a priest in a full set of robes standing here.")
            else -> { p.msg("The key turns, and the door swings open for you."); hop(p, x, 9545, 819) }
        }
    }

    /** One of the three side rooms: a golem guards its door until it has been beaten. */
    private fun room(on: Hooks, door: Int, name: String, golem: Int, weak: Int, through: (Player) -> Location) {
        on.reach(door) { p, _ -> back(p, door) }
        on.obj(door, opt = "open") { p, _ ->
            if (has(p, "beat-$name") || has(p, name)) { val t = through(p); hop(p, t.x, t.y, 819) }
            else if (p.fighting()) { p.msg("The golem is standing in your way."); true }
            else {
                p.msg("The stone beside the door shifts, stands up, and blocks your way!")
                val f = Foe(golem, p.location.transform(-1, 0, 0).let { if (free(it)) it else p.location }, p) { flag(p, "beat-$name", 1); p.msg("The golem falls apart. The way through the door is clear.") }
                f.begin()
                for (i in 5..7) f.properties.bonuses[i] = if (i - 5 == weak) 0 else 90
                true
            }
        }
    }
    private fun free(l: Location) = core.game.world.map.RegionManager.isTeleportPermitted(l) && !core.game.world.map.RegionManager.isClipped(l)
    private fun back(p: Player, door: Int): Location = when (door) {
        10420 -> at(3365, if (p.location.y >= 9543) 9543 else 9541)
        10421 -> at(if (p.location.x <= 3373) 3373 else 3375, 9547)
        else -> at(if (p.location.x <= 3371) 3371 else 3373, 9556)
    }

    private fun clear(p: Player, name: String, bit: Int, skill: Int, anim: Int, text: String): Boolean {
        if (has(p, name)) { p.msg("Water is already running through this channel."); return true }
        if (p.level(skill) < 37) return p.tell("You need a ${Skills.SKILL_NAME[skill]} level of 37 to clear this channel.")
        return scene(p) { anim(anim, 4); resetAnimator(p); flag(p, name, 1); setVarbit(p, bit, 1); say(text) }
    }

    private fun crevice(p: Player): Boolean {
        if (at(p) < 50) return p.tell("A deep crack in the rock. You can't think of a reason to go down there.")
        if (!has(p, "rope") && !p.take(ROPE)) return p.tell("It is a long way down. You would need a rope.")
        if (LIGHTS.none { p.holds(it) || p.wearing(it) }) { if (!has(p, "rope")) p.give(ROPE); return p.tell("It is pitch dark down there. You should bring a light source.") }
        if (!has(p, "rope")) { flag(p, "rope", 1); p.msg("You tie the rope to a rock and let it down into the dark.") }
        return climb(p, 3373, 9304, 0)
    }

    // ---- conversations ----
    private fun awusah(p: Player, n: NPC) = talk(p, n) {
        when {
            done(p) -> npc("The fountain is full, and the children are playing in it. I have told them to stop. They have not. It is wonderful.")
            at(p) == 0 -> {
                npc("Welcome to Nardah, such as it is. We would offer you water, but there is none.")
                when (ask("I am an adventurer. Is there anything I can do to help?", "I'm just having a look around.", "I'm on my way to Menaphos.")) {
                    2 -> npc("There is not much to see. A few shops, a shrine nobody uses, and a fountain with nothing in it.")
                    3 -> npc("Then you will be disappointed. The gates are shut, and there is talk of plague along the river.")
                    1 -> {
                        npc("Perhaps there is. Our fountain ran dry some time ago. The pipes are sound and the river is full, but not a drop arrives.")
                        npc("I believe we have been cursed. An old priest of the shrine passed through before it happened, and he was not pleased with us.")
                        if (!checkStart(p)) return@talk
                        while (true) when (ask("How long has the water been gone?", "Perhaps I could look into it for you.", "That sounds like your problem.")) {
                            1 -> npc("Long enough that a cart of water costs more than a camel.")
                            2 -> break
                            3 -> { npc("It is. I had hoped it might be somebody else's for a change."); return@talk }
                        }
                        npc("Would you? You would really find out what has happened to our water?")
                        if (ask("Yes, I will.", "No, sorry.") == 2) { npc("Then drink sparingly on your way out."); return@talk }
                        to(p, 10)
                        npc("Bless you. Begin with Ghaslor, in the north of the town. He is the oldest of us, and remembers things the rest of us chose to forget.")
                    }
                }
            }
            at(p) == 40 -> {
                me("The river spirits stopped the water. They say a statuette of Elidinis was taken out of the shrine and thrown away.")
                npc("The statuette? Ah. Yes. That ugly little thing. We were tidying. Nobody prayed there any more, and it was only gathering dust.")
                val c = ask("Where did you throw it?", "I'll go and look for it, then.")
                to(p, 50)
                if (c == 1) npc("Into a crevice in the desert, west of the town. It goes down a long way. You would need a rope, and a light to see by.")
                else npc("You are too kind to us. It went into the crevice west of the town. It is dark down there, and deep.")
            }
            at(p) >= 50 -> {
                npc("Have you found the statuette?")
                if (at(p) >= 70) { me("Yes, I have it here somewhere."); npc("Then put it back in the shrine, please, before anything else dries up.") }
                else { me("Not yet."); npc("It went into the crevice to the west. Mind your step.") }
                if (at(p) == 60) { me("Could I borrow your shoes?"); npc("My shoes? Certainly not. I am wearing one pair, and the other is airing outside the door.") }
            }
            else -> {
                npc("How is the search going?")
                when (ask("I'm working on it.", "What was I supposed to be doing again?", "I haven't had time.")) {
                    1 -> npc("Please work quickly. We are rationing the camels.")
                    2 -> npc("Finding out why our fountain is dry. I still suspect that priest. Ghaslor may know more, if you can keep him on the subject.")
                    3 -> npc("Then find some. People are starting to leave, and I cannot say I blame them.")
                }
            }
        }
    }

    private fun ghaslor(p: Player, n: NPC): Boolean {
        if (at(p) == 0) return false
        return talk(p, n) {
            if (done(p)) { npc("I can hear the fountain from my chair again. My father used to say that was the sound of a town that remembered its manners."); return@talk }
            npc("Come in, come in. Sit, if you can find somewhere.")
            if (at(p) == 10) {
                if (ask("I'm trying to find out about the curse on this town.", "How are you keeping?") == 2) { npc("Old, thank you. The young ones think it is catching."); return@talk }
                npc("Curse! It is no curse. It is bad manners. We used to honour the spirits of the river, and then we stopped.")
                if (ask("What are river spirits?", "I see. Thank you.") == 1) {
                    npc("Servants of the goddess Elidinis. They live in a cave behind a waterfall, where the river comes out of the cliffs to the north. They send the water where it is wanted.")
                    npc("Our priests used to visit them. There were robes for it, and a key, and three stone guardians that had to be answered in the right way.")
                } else npc("Not so fast. You will need to know where to go.")
                if (!p.owns(BALLAD) && freeSlots(p) == 0) { npc("I have something to give you, but your hands are full. Come back when you can carry it."); return@talk }
                if (!p.owns(BALLAD)) p.give(BALLAD)
                to(p, 20)
                item(BALLAD, "Ghaslor gives you an old ballad.")
                npc("It is all in there, if you read it properly. The robes will still be in the shrine. Nobody in this town ever throws out clothes.")
            } else {
                if (!p.owns(BALLAD) && p.room()) { p.give(BALLAD); npc("You lost it? I made a copy. I have a great deal of time.") }
                npc("Wear the robes, carry the key, and follow the river north to the waterfall. A rope would save you a wetting.")
            }
        }
    }

    private fun shiratti(p: Player, n: NPC): Boolean {
        if (at(p) == 0 && !Legacy.is_(p)) return talk(p, n) { npc("This is the shrine of Elidinis. Look, by all means. Do not touch.") }
        if (at(p) !in 10..69) return if (done(p)) talk(p, n) { npc("She is home again. Pray here whenever you are weary, and she will restore you.") } else false
        return talk(p, n) {
            npc("Good day. This is a holy place, whatever the mayor may think.")
            when (ask("What do you know about the curse?", "Good day to you.", "What is this building?", "What is that key on the table for?")) {
                1 -> npc("People here forgot how to be grateful. If that is a curse, they laid it on themselves.")
                2 -> npc("And to you. Please keep your hands to yourself while you are here.")
                3 -> npc("The shrine of Elidinis, lady of the river. There was a statuette on that plinth once. It has been moved, and I was not consulted.")
                4 -> npc("It opens the chambers of the river spirits. It stays where it is, behind those bars, and nobody is to lay a hand on it.")
            }
        }
    }

    private fun spirits(p: Player, n: NPC) = talk(p, n) {
        if (done(p)) { npc(NIRRIE, "The water goes..."); npc(TIRRIE, "...where it is..."); npc(HALLAK, "...wanted. Tell them we are glad."); return@talk }
        if (at(p) >= 40) {
            npc(HALLAK, "You have come back.")
            when (ask("I want Nardah's water back.", "It's nice and cool in here.", "What do the people of Nardah have to do?")) {
                1 -> npc(HALLAK, "And we want the statuette of our lady back on its plinth. One will follow the other.")
                2 -> npc(HALLAK, "All coolness is hers. Praise Elidinis.")
                3 -> npc(HALLAK, "Return her statuette to the shrine. It was thrown out like a broken pot. We ask for nothing else.")
            }
            return@talk
        }
        npc(NIRRIE, "Somebody has passed..."); npc(TIRRIE, "...the guardians, and opened..."); npc(HALLAK, "...the channels. Speak, visitor.")
        while (true) when (ask("How do you finish each other's sentences?", "Give Nardah its water back!", "It wasn't easy to get in here.", "I've come on behalf of the people of Nardah.", "What are you?")) {
            1 -> { npc(NIRRIE, "We are three voices..."); npc(TIRRIE, "...and one..."); npc(HALLAK, "...river."); return@talk }
            2 -> {
                npc(HALLAK, "We do not answer to shouting.")
                if (ask("I demand that you release the water!", "I'm sorry. Let me start again.") == 1) { npc(HALLAK, "Then demand it of the desert, and see what it gives you."); return@talk }
            }
            3 -> npc(TIRRIE, "It is not meant to be. A person who can open three channels in three ways may be worth hearing.")
            5 -> { npc(NIRRIE, "When Elidinis wept for this dry land, three of her tears fell in the same place."); npc(TIRRIE, "We have looked after the river ever since.") }
            4 -> {
                npc(HALLAK, "Nardah. We remember Nardah. Its first people came to the river with songs, and we sent the water under the sand to them.")
                npc(NIRRIE, "Then they threw our lady's statuette out of her own shrine.")
                if (ask("Can they do anything to get the fountain working again?", "I'll tell them you said so.") == 1) npc(TIRRIE, "They can put her back. When the statuette stands on its plinth, the water will flow.")
                else npc(TIRRIE, "Tell them this too. When she stands on her plinth again, the water will flow.")
                to(p, 40)
                npc(HALLAK, "Ask the one who gives orders in that town. He will know where it went.")
                return@talk
            }
        }
    }

    private fun genie(p: Player, n: NPC): Boolean {
        if (at(p) < 50) return if (done(p)) talk(p, n) { npc("Oh, it's you. I've framed it, you know. The sole. It's hanging over the crates.") } else talk(p, n) { npc("Whatever you're selling, I live in a hole.") }
        return talk(p, n) {
            when (if (done(p)) 100 else at(p)) {
                100 -> npc("Oh, it's you. I've framed it, you know. The sole. It's hanging over the crates.")
                50 -> {
                    npc("Boo! A visitor! I had a whole speech prepared for this, and now I've forgotten it.")
                    when (ask("I'm looking for a statuette that was thrown down here.", "Can you grant me a wish?", "Why do you sit here in the dark?", "I'm just looking around.")) {
                        1 -> {
                            npc("Little thing, river goddess, nice workmanship? It hit me on the head. I consider it mine.")
                            if (ask("Could we make a deal?", "I could just take it.") == 2) { npc("You could try. I'm mostly smoke."); return@talk }
                            npc("I do like deals. That mayor threw it, so that mayor should pay. Bring me the sole of Awusah, and the statuette is yours.")
                            while (true) when (ask("Isn't that a bit harsh?", "How would I remove somebody's soul?", "All right, it's a deal.", "I won't do that.")) {
                                1 -> npc("Harsh? He dropped a goddess on my head. I call it reasonable.")
                                2 -> npc("With a knife, usually. A quick cut all the way round. He may not even notice, if you pick your moment.")
                                3 -> { to(p, 60); npc("Marvellous! One sole. Left or right, I'm not fussy."); return@talk }
                                4 -> { npc("Then no statuette. I'm in no hurry. I've been down here four hundred years."); return@talk }
                            }
                        }
                        2 -> npc("No. I don't do wishes. I do lurking, and a little light menace.")
                        3 -> npc("Because it's atmospheric. You jumped, didn't you? A little? I saw you jump.")
                        4 -> npc("Then look around, and tell everybody upstairs how terrifying it was. Promise? Good.")
                    }
                }
                60 -> {
                    if (p.holds(SOLE)) {
                        npc("Is that it? Is that really the mayor's?")
                        me("The sole of Awusah. As agreed.")
                        if (p.swap(SOLE, STATUETTE)) to(p, 70)
                        item(STATUETTE, "The genie takes the shoe leather and gives you the statuette.")
                        npc("Lovely stitching. What did you think I wanted? Go on, take your goddess home.")
                    } else {
                        npc("No sole, no statuette. How is it going?")
                        when (ask("How do I remove a soul, again?", "I'm still working on it.", "This isn't easy, you know.")) {
                            1 -> npc("A knife. Round the edge. Honestly, any cobbler could tell you.")
                            2 -> npc("Take your time. I have plenty.")
                            3 -> npc("He has two of them. How hard can it be?")
                        }
                    }
                }
                else -> {
                    if (!p.owns(STATUETTE)) { if (p.room()) { p.give(STATUETTE); npc("You dropped this. On my head. Again.") } }
                    else npc("Off you go. That plinth won't fill itself.")
                }
            }
        }
    }
}
