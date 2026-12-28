package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

/** Mountain Daughter: a camp in the mountains, a voice in the lake, and a thing in a cave. */
object MountainDaughter : LwQuest(Quests.MOUNTAIN_DAUGHTER, 2, 89) {
    override val key = "md"
    override val start = "I can start this quest by speaking to !!Hamal the Chieftain?? in the !!Mountain Camp?? east of !!Rellekka??. The path up is blocked by rocks, so a !!rope?? will help."
    override val log = listOf(
        10 to "Hamal's daughter !!Asleif?? is missing. I said I would search for her. Her favourite place was the !!lake?? north-west of the camp.",
        20 to "Asleif's spirit spoke to me from the !!shining pool??. She asked me to make peace between the camp and Rellekka, to find her people food for the winter, and to have her body laid to rest.",
        40 to "There is a safe peace, and a crop for the winter. Now I must find Asleif's body. A path leads north of the lake to a !!cave?? behind dead trees.",
        60 to "Hamal asked me to bury Asleif on the !!island?? in the lake, and to build a cairn from !!five muddy rocks?? found around the camp.",
        70 to "I have buried Asleif. The mound needs a cairn of !!five muddy rocks??.",
        100 to "I laid Asleif to rest and brought peace to the Mountain Camp.")

    private const val HAMAL = 1807; private const val RAGNAR = 1808; private const val SVIDI = 1809; private const val JOKUL = 1810
    private const val KENDAL = 1812; private const val KENDAL_FIGHT = 1813; private const val BRUNDT = 1294; private const val ASLEIF = "Asleif"
    private const val MUD = 4490; private const val POLE = 4494; private const val PLANK = 960; private const val ROPE = 954
    private const val ROCK = 4487; private const val GUARANTEE = 4484; private const val PEARL = 4485; private const val SEED = 4486
    private const val CORPSE = 4488; private const val NECKLACE = 4489; private const val MUDDY = 4492; private const val BEARHEAD = 4502
    private val STAVES = intArrayOf(POLE, 1379, 1381, 1383, 1385, 1387, 1389, 1391, 1393, 1395, 1397, 1399, 772)

    // peace: 1 told why, 2 met Svidi, 3 Brundt wants the rock, 4 have guarantee, 5 Svidi sent, 6 settled with Hamal
    // food: 1 Hamal asked, 2 Jokul told of the pearl, 3 seed planted
    private fun peace(p: Player) = flag(p, "peace")
    private fun food(p: Player) = flag(p, "food")
    private fun check(p: Player) { if (peace(p) >= 6 && food(p) >= 3 && at(p) < 40) to(p, 40) }
    private fun mound(p: Player) = setVarbit(p, 273, if (at(p) >= 100) 2 else if (at(p) >= 70) 1 else 0)
    override fun onStage(p: Player, stage: Int) = mound(p)
    override fun onLogin(p: Player) = later(3) { if (p.isActive) mound(p) }.let { }

    override fun extra(p: Player): List<String> {
        if (at(p) !in 20..39) return emptyList()
        return listOf(when (peace(p)) {
            0 -> "I should ask !!Hamal?? about the people of Rellekka."
            1 -> "Hamal sent !!Svidi?? to talk peace. He never arrived. The woods between Rellekka and the camp are the place to look."
            2 -> "Svidi will not enter Rellekka without a promise of safety. !!Brundt the Chieftain?? could give one."
            3 -> "Brundt wants half of the !!Ancient Rock?? from the camp's southern tent. I will need a !!pickaxe??."
            4 -> "I should give the !!safety guarantee?? to !!Svidi??."
            5 -> "Svidi has gone to Rellekka. I should tell !!Hamal??."
            else -> "The camp and Rellekka are at peace."
        }, when (food(p)) {
            0 -> "I should ask !!Hamal?? about his food supplies."
            1 -> "!!Jokul?? the goat herder, near the camp's animals, may know of a crop that grows up here."
            2 -> "A !!white pearl?? fruit grows on thorny bushes on !!White Wolf Mountain??. I need its seed, and gloves to pick it."
            else -> "The camp has a crop for the winter."
        })
    }

    override fun reward(r: Reward) {
        r.xp(Skills.PRAYER, 2000); r.xp(Skills.ATTACK, 1000)
        r.item(BEARHEAD, 1, "The Bearhead"); r.text("Access to the Mountain Camp")
    }

    override fun hooks(on: Hooks) {
        place(SVIDI, 2717, 3666, roam = 3)
        place(KENDAL, 2788, 10085)
        for ((x, y) in listOf(2798 to 3671, 2808 to 3676, 2786 to 3666, 2793 to 3658, 2810 to 3668)) spawnItem(MUDDY, x, y)
        spawnItem(POLE, 2813, 3682)

        // ---- the way in ----
        on.useOnObj(ids(ROPE), ids(5842)) { p, _, _ ->
            if (p.level(Skills.AGILITY) < 10) p.msg("You need an Agility level of 10 to climb the boulder.")
            else if (inside(p)) p.msg("You can simply push past the boulder from this side.")
            else scene(p) { p.msg("You loop the rope over the boulder and haul yourself across."); anim(828, 2); p.go(2766, 3663); say("You climb over the boulder and down towards the camp.") }
            true
        }
        on.obj(5842, opt = "push") { p, _ ->
            if (inside(p)) scene(p) { p.msg("You squeeze past the boulder."); wait(1); p.go(2764, 3666) }
            else p.tell("The boulder will not move from this side. If I had a rope I might be able to climb over it.")
            true
        }
        on.obj(5847, opt = "climb-over") { p, _ ->
            when {
                p.location.y > 3658 -> hop(p, 2761, 3657)
                at(p) < 100 && !Legacy.is_(p) -> scene(p) { npc(1805, "Stop right there! No stranger climbs into our camp past me. Go home, lowlander.") }
                p.level(Skills.AGILITY) < 20 -> p.tell("You need an Agility level of 20 to climb the rockslide.")
                else -> hop(p, 2761, 3660)
            }
            true
        }
        on.obj(5891, 5893, opt = "go-through") { p, o ->
            scene(p) { wait(1); p.go(o.location.x, if (p.location.y >= 3666) 3664 else 3667) }
        }
        on.npc(1805) { p, n -> talk(p, n) {
            if (done(p)) npc("The chieftain says you are welcome here. Mind the loose stones.")
            else { npc("This path is closed. Our camp has no use for strangers."); me("Is there no other way up?"); npc("Not one I would tell you about. The boulder up there has kept better climbers than you out.") }
        } }

        // ---- the lake ----
        on.obj(5883, opt = "dig-up") { p, _ -> dig(p) }
        on.obj(5885, 5886, opt = "dig-below") { p, _ -> dig(p) }
        on.useOnObj(ids(MUD), ids(5848)) { p, _, _ ->
            if (has(p, "tree")) p.msg("The trunk already has enough mud on it to grip.")
            else if (p.take(MUD)) { flag(p, "tree", 1); p.msg("You smear the mud over the trunk. It should be easier to grip now.") }
            true
        }
        on.obj(5848, opt = "climb") { p, _ ->
            when {
                !has(p, "tree") -> p.tell("The bark is worn too smooth to climb. Something sticky on the trunk would give you a grip.")
                p.level(Skills.AGILITY) < 20 -> p.tell("You need an Agility level of 20 to climb this tree.")
                p.location.y >= 3682 -> scene(p) { anim(828, 2); p.go(2771, 3678) }
                else -> scene(p) { p.msg("You climb the tree and drop down on the far side."); anim(828, 2); p.go(2772, 3684) }
            }
            true
        }
        val vault: (Player) -> Boolean = { p ->
            if (p.location.y >= 3690) hop(p, 2773, 3686, 819)
            else if (STAVES.any { p.holds(it) || p.wearing(it) }) { p.msg("You plant the pole and vault over the rocks."); hop(p, 2773, 3691, 819) }
            else p.tell("The gap is too wide to jump. A pole or a staff would let you vault it.")
        }
        on.reach(5848) { p, _ -> if (p.location.y >= 3682) at(2772, 3684) else at(2771, 3678) }
        on.reach(5849) { p, _ -> at(2773, if (p.location.y >= 3690) 3691 else 3686) }
        on.reach(5850, 5851, 5852, 5853) { p, _ -> at(if (p.location.x >= 2776) 2778 else 2774, 3691) }
        on.obj(5849, opt = "jump-across") { p, _ -> vault(p) }
        on.useOnObj(STAVES, ids(5849)) { p, _, _ -> vault(p) }
        val cross: (Player) -> Boolean = { p ->
            if (p.location.x >= 2776) hop(p, 2774, 3691, 819)
            else if (p.holds(PLANK)) { p.msg("You lay the plank over the stones, cross, and pull it after you."); hop(p, 2778, 3691, 819) }
            else p.tell("The stones are too slippery and too far apart. A plank laid over them would help.")
        }
        on.obj(5850, 5851, opt = "jump-across") { p, _ -> cross(p) }
        on.useOnObj(ids(PLANK), ids(5850, 5851, 5852, 5853)) { p, _, _ -> cross(p) }
        on.obj(5897, 5855, opt = "listen-to") { p, _ -> pool(p) }

        // ---- the people ----
        on.npc(HAMAL) { p, n -> hamal(p, n) }
        on.npc(SVIDI) { p, n -> svidi(p, n) }
        on.npc(JOKUL) { p, n -> jokul(p, n) }
        on.npc(RAGNAR) { p, n -> ragnar(p, n) }
        on.npc(BRUNDT) { p, n -> if (at(p) in 20..99 && peace(p) in 2..4) brundt(p, n) else false }
        on.npc(1814, 1815, 1816, 1817, 1818) { p, n -> talk(p, n) {
            if (done(p)) npc("You did right by the chieftain's girl. You can warm yourself at our fire.")
            else npc("We do not talk to lowlanders. If you have business here, take it to Hamal.")
        } }

        // ---- peace ----
        on.obj(5895, 5896, opt = "mine") { p, _ -> chip(p) }
        on.useOnObj(ids(1265, 1267, 1269, 1271, 1273, 1275, 15259), ids(5895, 5896)) { p, _, _ -> chip(p) }
        on.useOnNpc(ids(GUARANTEE), ids(SVIDI)) { p, _, n -> svidi(p, n) }
        on.useOnNpc(ids(ROCK), ids(BRUNDT)) { p, _, n -> brundt(p, n) }

        // ---- food ----
        on.obj(5856, opt = "pick-from") { p, _ ->
            if (at(p) < 20 || food(p) < 2) p.tell("A single pale fruit hangs among the thorns. You have no need of it.")
            else if (food(p) >= 3 || p.owns(PEARL) || p.owns(SEED)) p.tell("You already have what you need from these bushes.")
            else if (p.equipment.get(9) == null) {
                impact(p, 1); p.tell("The thorns tear at your bare hands. You will need gloves to reach the fruit.")
            } else if (p.room()) { animate(p, 2282); p.give(PEARL); p.shows(PEARL, "Your gloves keep the thorns off as you pick a white pearl fruit.") }
            true
        }
        on.item(PEARL, opt = "eat") { p, _ -> if (p.swap(PEARL, SEED)) { animate(p, 829); p.shows(SEED, "You eat the sweet fruit. A hard white seed is left in your hand.") }; true }
        on.useOnNpc(ids(SEED), ids(HAMAL)) { p, _, n -> hamal(p, n) }

        // ---- the cave ----
        on.obj(5902, 5903, 5904, opt = "chop down") { p, o ->
            if (hatchet(p) == null) { p.msg("You need an axe you can use to chop down this tree."); return@obj true }
            val tool = hatchet(p)!!
            scene(p) { p.msg("You swing your axe at the dead tree."); animate(p, tool.animation); wait(4); resetAnimator(p); if (o.isActive) swapFor(o, 5905, 100); p.msg("The brittle trunk snaps, leaving a low stump.") }
        }
        on.obj(5905, opt = "step-over") { p, o ->
            hop(p, if (p.location.x <= o.location.x) o.location.x + 1 else o.location.x - 1, 3703, 839, 60)
        }
        on.obj(5857, opt = "enter") { p, _ ->
            if (at(p) < 20) p.tell("Something large is breathing in there. You have no reason to disturb it.")
            else { p.go(2807, 10104); true }
        }
        on.obj(5858, 5859, opt = "exit") { p, _ -> p.go(2808, 3703); true }
        on.npc(KENDAL) { p, n -> kendal(p, n) }
        on.npc(KENDAL, opt = "attack") { p, n -> kendal(p, n) }

        // ---- the burial ----
        on.item(CORPSE, opt = "bury") { p, _ -> bury(p) }
        on.useOnObj(ids(MUDDY), ids(5861, 5862)) { p, _, _ -> cairn(p) }
        on.useOnObj(ids(CORPSE), ids(5861, 5862)) { p, _, _ -> bury(p) }
    }

    private fun inside(p: Player) = p.location.x >= 2766 && p.location.y <= 3664 || p.location.x >= 2768
    private fun island(p: Player) = p.location.x in 2777..2787 && p.location.y in 3690..3697

    private fun dig(p: Player): Boolean {
        if (p.holds(MUD)) p.msg("You already have a handful of mud.")
        else if (p.room()) { animate(p, 827); p.give(MUD); p.msg("You scoop up a handful of thick, sticky mud.") }
        return true
    }

    private fun pool(p: Player): Boolean {
        val spirit = "<col=0000AA>The voice in the water</col>: "
        if (!begun(p) && !done(p)) return p.tell("The water shines faintly. For a moment you thought you heard a voice.")
        if (!island(p) && at(p) < 20) return p.tell("A faint voice seems to come from the middle of the lake. You would hear it better from the island.")
        return scene(p) {
            suspend fun her(t: String) = say(spirit + t)
            if (done(p)) { her("Thank you. My father's people are safe, and I can sleep."); return@scene }
            when (at(p)) {
                10 -> {
                    her("You can hear me? So many of them walk past, and none of them ever stops to listen.")
                    when (ask("Is somebody there?", "Hello! Who are you?", "I must be imagining things.")) {
                        1 -> her("Yes. I am here, in the water, and in the wind above it.")
                        3 -> { her("Please, do not go. You are not imagining me."); return@scene }
                    }
                    her("My name was Asleif. I was the daughter of Hamal, who leads the camp. I am not lost any more, and I am not coming home.")
                    me("Hamal is still searching for you.")
                    her("I know. He cannot rest, and so I cannot rest. There are things I should have done for them while I lived.")
                    if (ask("How did you die?", "So what exactly do you want from me?") == 1) {
                        her("A thing on the mountain took me. It calls itself a god. I will not speak of it more than that.")
                        me("Then what do you want from me?")
                    }
                    her("Three things. My people quarrel with their cousins in Rellekka. End it. They will starve this winter unless they find a crop that grows up here. Find it. And my body lies where it should not. Bring it to this island.")
                    if (ask("That sounds like something I can do.", "That is far too much to ask of me.") == 2) { her("Then go, and be happy. I will wait for another."); return@scene }
                    her("Speak to my father first. He knows of the quarrel, and he knows how empty the stores are.")
                    to(p, 20)
                    if (ask("I'll get right on it.", "I may need some time.") == 1) her("Bless you, traveller.") else her("I have nothing but time.")
                }
                else -> {
                    her("You came back.")
                    if (peace(p) < 6) her("My father's people and Rellekka are still at odds. Ask him about it.") else her("The old quarrel is over. I felt it end.")
                    if (food(p) < 3) her("The stores are still empty. Ask my father about them.") else her("They have planted something new. They will live.")
                    if (at(p) < 70) her("My body is in a cave north of here, past the dead trees, with the creature that took me.") else her("Please, cover my grave with stones, so that nothing digs there.")
                }
            }
        }
    }

    private fun hamal(p: Player, n: core.game.node.entity.npc.NPC) = talk(p, n) {
        val viking = p.questRepository.isComplete(Quests.THE_FREMENNIK_TRIALS)
        when {
            done(p) -> { npc("My daughter sleeps in peace because of you. Whatever this camp has is yours."); me("I'm glad I could help.") }
            at(p) == 0 -> {
                npc("Another lowlander. What do you want in my camp? Say it quickly.")
                val opts = arrayOf("Why is everyone so hostile?", "So what are you doing up here?", "I'll leave you in peace.")
                var c = if (viking) ask("I am a Fremennik, by trial and by name.", *opts) else ask(*opts) + 1
                if (c == 1) { npc("By the name the Rellekkans gave you, no doubt. That buys you nothing here."); c = ask(*opts) + 1 }
                if (c == 4) { npc("Wise."); return@talk }
                if (c == 2) {
                    npc("We have been cheated, chased and forgotten, in that order. Strangers bring trouble, and we have enough of our own.")
                    c = ask("So what are you doing up here?", "I'll leave you in peace.") + 2
                    if (c == 4) { npc("Wise."); return@talk }
                }
                npc("Living, as our fathers did. We follow the herds and take nothing we do not need. It was a good life until my daughter disappeared.")
                me("Your daughter?")
                npc("Asleif. She went walking by the lake, as she did every day, and she did not come back. My people have looked everywhere. They think she is dead. I do not.")
                if (!checkStart(p)) return@talk
                if (ask("I will search for her!", "I'm sorry for your loss.") == 1) {
                    to(p, 10)
                    npc("You would do that? Then I spoke too harshly. She loved the lake north-west of here, and the little island in the middle of it. Begin there.")
                    npc("It is not easy to reach. There is mud by the roots south of my tent, and we keep a few poles by the goats. You will also want a plank.")
                } else npc("I do not want your pity.")
            }
            at(p) == 10 -> { npc("Have you found my daughter?"); me("Not yet."); npc("Look by the lake, north-west of the camp. She was always there.") }
            at(p) in 20..39 -> {
                npc("You were at the lake. Did you find any sign of Asleif?")
                when (ask("I heard her voice in the water.", "About the people of Rellekka...", "About your food supplies...", "I'm still looking.")) {
                    1 -> npc("Do not mock me, outlander. Asleif is alive, and she is lost, and you said you would find her.")
                    2 -> rellekka()
                    3 -> stores()
                    4 -> npc("Then look faster. The nights are getting colder.")
                }
            }
            at(p) == 40 -> {
                if (p.holds(CORPSE)) corpse()
                else {
                    npc("We have peace and we will have bread, but I still have no daughter.")
                    me("I think she may be in the north, beyond the lake.")
                    npc("The dead trees? Nobody goes there. That is where the Kendal lives, the god of this mountain.")
                    if (ask("I'll go and see it for myself.", "But he's not a god!") == 2) npc("Say that to his face, if you dare.") else npc("Take an axe for the trees, and take care.")
                }
            }
            at(p) in 60..99 -> {
                if (at(p) == 60 && !p.owns(CORPSE)) { npc("You left her behind? Here. Carry her with respect."); if (p.room()) p.give(CORPSE) }
                npc("Bury her on the island, and raise a cairn over her. Five of the muddy rocks that lie about the camp should be enough. Ragnar may want to send something with her.")
                me("I will see to it.")
            }
        }
    }
    private suspend fun Talk.rellekka() {
        if (peace(p) >= 6) { npc("That quarrel is over, thanks to you."); return }
        if (peace(p) == 5) {
            me("Svidi has gone to Rellekka with a promise of safety from Brundt. They are ready to talk.")
            npc("Brundt promised that? Perhaps I have been the stubborn one. Very well. If their chieftain can hold out a hand, so can I.")
            flag(p, "peace", 6); check(p)
            npc("There will be no more raids, and no more stolen goats.")
            return
        }
        npc("What about them? They live behind walls and call it courage.")
        when (ask("Why do you hate them so much?", "Never mind.")) {
            1 -> {
                npc("We were one people once. They wanted houses and trade, and we wanted the old ways. When we left, we took our share of the Ancient Rock, and they called us thieves for it.")
                me("Would you make peace with them?")
                npc("I sent young Svidi to speak to them weeks ago. He has not returned. I expect they have him in a cell.")
                if (peace(p) == 0) flag(p, "peace", 1)
                me("I'll see if I can find him.")
                npc("Look in the woods between here and Rellekka, if you want to waste your time.")
            }
            2 -> npc("Good.")
        }
    }
    private suspend fun Talk.stores() {
        when {
            food(p) >= 3 -> npc("The seed is in the ground. If it grows as you say, we will not be hungry again.")
            p.holds(SEED) -> {
                me("I found a plant that grows in the snow, on White Wolf Mountain. Its fruit is good to eat, and this is its seed.")
                item(SEED, "You hand over the white pearl seed.")
                if (p.take(SEED)) { flag(p, "food", 3); check(p) }
                npc("So hard, and so small. If it can live on that mountain, it can live on this one. You have done more for us than our own scouts.")
            }
            else -> {
                npc("They are nearly gone. Nothing we plant lives through the frost, and the goats are thin. We need something that grows in cold ground.")
                if (food(p) == 0) flag(p, "food", 1)
                when (ask("Never mind.", "Does anybody here know about plants?")) {
                    1 -> npc("If you hear of such a plant, tell me. Jokul knows what the goats will eat, if that is any help.")
                    2 -> npc("Jokul, who keeps the goats, north of my tent. He has walked more of these mountains than any of us.")
                }
            }
        }
    }
    private suspend fun Talk.corpse() {
        npc("What is that you are carrying?")
        me("I'm sorry, Hamal. I found Asleif. The Kendal had her.")
        npc("My girl. My little girl. Then the god of the mountain wanted her, and I should not have searched.")
        if (ask("But he's not a god!", "I'm sorry.") == 1) npc("Not a god?") else npc("Did the god speak to you?")
        me("He was a man in a bearskin. I killed him, and he died like any man.")
        npc("A man. All these years we left gifts for a man in a bearskin. Then she must not lie in his cave. She loved the island. Will you bury her there, with a cairn over her? I do not think I can.")
        if (ask("I will.", "You should do it yourself.") == 2) npc("I cannot. Please. My hands will not stop shaking.")
        to(p, 60)
        npc("Thank you. Use five of the muddy rocks from around the camp for the cairn. And speak to Ragnar by the lake. He was to marry her.")
    }

    private fun svidi(p: Player, n: core.game.node.entity.npc.NPC) = talk(p, n) {
        when {
            at(p) < 20 || peace(p) == 0 -> { npc("Shh! I'm not here. You haven't seen me."); me("Who haven't I seen?"); npc("Exactly.") }
            peace(p) >= 5 -> npc("I'm on my way. I only stopped to tie my boot. Truly.")
            p.holds(GUARANTEE) -> {
                me("I have a promise from Brundt himself. Nobody will harm you.")
                item(GUARANTEE, "You give Svidi the safety guarantee.")
                if (p.take(GUARANTEE)) flag(p, "peace", 5)
                npc("His own mark. So he does want to talk. Then I have no excuse left, have I? Tell Hamal I'm going in.")
            }
            else -> {
                npc("You're from the camp? Please don't tell Hamal I'm hiding in the trees.")
                me("He thinks you are locked in a cell in Rellekka.")
                npc("I will be, if I walk in there. They are bigger than me, and they have axes.")
                when (ask("You are a coward, Svidi.", "Can't I persuade you to go in there somehow?", "Stay here, then.")) {
                    1 -> npc("Yes, and a living one.")
                    2 -> {
                        npc("Only if their chieftain promised I would come out again. In writing. A real guarantee, with his mark on it.")
                        if (peace(p) < 2) flag(p, "peace", 2)
                        me("I'll ask Brundt.")
                    }
                    3 -> npc("I intend to.")
                }
            }
        }
    }

    private fun brundt(p: Player, n: core.game.node.entity.npc.NPC): Boolean = talk(p, n) {
        val moon = p.played(Quests.LUNAR_DIPLOMACY) > 0
        npc("Welcome, outlander. What brings you to me?")
        val c = if (moon) ask("Ask about the Moon Clan.", "Ask about the mountain camp.", "Nothing. Goodbye.") - 1 else ask("Ask about the mountain camp.", "Nothing. Goodbye.")
        if (c == 0) { npc("Now is not the time. The camp is on my mind."); return@talk }
        if (c == 2) return@talk
        when {
            peace(p) == 4 -> {
                if (p.owns(GUARANTEE)) npc("You have my promise already. Take it to the boy.")
                else { npc("You lost my promise? Then here is another. Do not make me carve a third."); if (p.room()) p.give(GUARANTEE) }
            }
            p.holds(ROCK) -> {
                me("I have brought you half of the Ancient Rock.")
                item(ROCK, "You give Brundt the piece of rock.")
                if (p.take(ROCK)) { flag(p, "peace", 4); p.give(GUARANTEE) }
                npc("So it was not lost. Half for them and half for us, as it should have been from the start. This is my promise that their man will not be harmed.")
                item(GUARANTEE, "Brundt gives you a safety guarantee.")
            }
            peace(p) == 3 -> npc("Bring me half of the Ancient Rock, and their man will have my promise of safety.")
            else -> {
                npc("Hamal's people? They left us in my grandfather's time, and took the Ancient Rock when they went. That stone was the heart of this village.")
                if (ask("Did it contain vast magical powers?", "It's only a rock.") == 1) npc("No. It was a rock. But every chieftain for ten generations had stood on it, and that is a kind of power.")
                else npc("So is a crown only metal. Every chieftain for ten generations had stood on that rock.")
                me("Hamal's messenger is afraid to come here. He wants a promise that he will be safe.")
                npc("Then let them show good faith. I do not ask for all of the rock. Bring me half of it, and he will have my promise.")
                flag(p, "peace", 3)
            }
        }
    }

    private fun chip(p: Player): Boolean {
        val tool = pickaxe(p)
        if (at(p) !in 20..99 || peace(p) != 3) return p.tell("The rock is worn smooth by many years of feet. It seems important to these people.")
        if (p.owns(ROCK)) return p.tell("You already have half of the rock. Taking more would be greedy.")
        if (tool == null) return p.tell("You need a pickaxe you can use to split the rock.")
        if (!p.room()) return true
        return scene(p) { animate(p, tool.animation); wait(4); resetAnimator(p); p.give(ROCK); item(ROCK, "You split the Ancient Rock cleanly and take one half.") }
    }

    private fun jokul(p: Player, n: core.game.node.entity.npc.NPC) = talk(p, n) {
        when {
            done(p) -> npc("The pearls are coming up. The goats tried to eat the first one, so I know they are good.")
            at(p) < 20 || food(p) == 0 -> npc("Mind the goats. They bite, and I don't stop them.")
            food(p) >= 3 -> npc("A seed from White Wolf Mountain! I never thought anybody would bring one back.")
            else -> {
                me("Hamal says you know the mountains. Is there anything that would grow up here in winter?")
                npc("Not here. But when I was a boy my father took me south, to White Wolf Mountain, and there was a thorn bush with one white fruit on it, growing straight out of the snow.")
                npc("White pearl, he called it. Sweet as honey, with a seed like a stone. It grew near the top, close to where the gnomes land their gliders now.")
                if (food(p) < 2) flag(p, "food", 2)
                me("Then I'll bring back a seed.")
                npc("Wear gloves. I still have the scars.")
            }
        }
    }

    private fun ragnar(p: Player, n: core.game.node.entity.npc.NPC) = talk(p, n) {
        when {
            done(p) -> npc("I row out to her sometimes. It is quiet there. Thank you.")
            at(p) in 60..99 -> {
                if (p.owns(NECKLACE) || has(p, "buried_necklace")) { npc("Please, leave the necklace with her when you bury her."); return@talk }
                npc("Hamal told me. I had hoped, right up until today.")
                me("I'm going to bury her on the island.")
                npc("Then take this. It was hers. I was keeping it until she came back. Lay it with her.")
                if (p.room()) { p.give(NECKLACE); item(NECKLACE, "Ragnar gives you Asleif's necklace.") }
            }
            begun(p) -> { npc("I come to the lake every day. We were going to be married in the spring."); me("I'm doing all I can."); npc("If you climb the tree there, you can get nearer to the island. She used to do it, laughing at me the whole way.") }
            else -> npc("Leave me alone. I'm waiting for somebody.")
        }
    }

    private fun kendal(p: Player, n: core.game.node.entity.npc.NPC): Boolean {
        if (p.fighting()) return true
        if (at(p) >= 60 || p.owns(CORPSE)) return p.tell("The thing in the bearskin keeps well away from you.")
        if (at(p) < 20) return p.tell("You have no quarrel with this creature.")
        return talk(p, n) {
            npc("WHO WALKS INTO THE HOME OF THE KENDAL?")
            val a = ask("It's just me, no one special.", "Your worst nightmare!", "Nobody. I'm leaving.")
            if (a == 3) { npc("RUN, LITTLE ONE."); return@talk }
            npc(if (a == 1) "NO ONE SPECIAL? THEN YOU WILL NOT BE MISSED. HAVE THEY SENT YOU TO ME, AS THEY SHOULD?" else "THE KENDAL DOES NOT DREAM. HAVE THEY SENT YOU TO ME, AS THEY SHOULD?")
            if (ask("Yes, I bring greetings.", "You mean a sacrifice?") == 1) me("You mean a sacrifice, don't you?")
            npc("THE KENDAL IS THE GOD OF THIS MOUNTAIN. THE PEOPLE GIVE ME WHAT I ASK, AND I LET THEM LIVE.")
            when (ask("I am honoured, great Kendal.", "What do you ask for?", "You look like a man in a bearsuit!")) {
                1 -> { npc("YES. NOW GO, AND BRING MEAT."); return@talk }
                2 -> { npc("MEAT. AND SILENCE."); me("You look like a man in a bearsuit.") }
            }
            npc("I... THE KENDAL IS A BEAR. AND A GOD. WHAT YOU SEE IS MY OWN SKIN.")
            me("There is a body on the ground behind you.")
            if (ask("I'll be going now.", "Can I see that corpse?") == 1) { npc("GOOD."); return@talk }
            npc("SHE CAME TO MY CAVE AND SAW TOO MUCH. SHE IS MINE.")
            if (ask("Keep her, then.", "I humbly request to be given the remains.") == 1) { npc("I WILL."); return@talk }
            npc("NO. YOU WILL TELL THEM. NOBODY MUST KNOW. NOBODY.")
            if (ask("I will kill you myself!", "I won't tell a soul.") == 2) npc("LIAR!")
            Foe(KENDAL_FIGHT, at(2788, 10087), p, hp = 85, levels = 55) { f ->
                drop(p, CORPSE, f.location.x, f.location.y)
                p.msg("The Kendal falls. The body of a young woman lies where he stood guard.")
            }.begin()
        }
    }

    private fun bury(p: Player): Boolean {
        if (at(p) < 60) return p.tell("I should show Hamal what I have found first.")
        if (!island(p)) return p.tell("Hamal wanted her buried on the island in the lake.")
        if (at(p) >= 70) return true
        return scene(p) {
            if (!p.holds(NECKLACE)) say("You feel that something of hers should be buried with her. Ragnar, by the tall tree, may have it.").also { return@scene }
            animate(p, 827); wait(3)
            if (p.take(CORPSE)) { p.take(NECKLACE); flag(p, "buried_necklace", 1); to(p, 70) }
            say("You lay Asleif in the ground with her necklace. The grave needs a cairn of five muddy rocks.")
        }
    }
    private fun cairn(p: Player): Boolean {
        if (at(p) != 70) return false
        if (!p.holds(MUDDY, 5)) return p.tell("You need five muddy rocks to build a cairn.")
        return scene(p) {
            animate(p, 827); wait(3)
            if (!p.take(MUDDY, 5)) return@scene
            setVarbit(p, 273, 2)
            say("You stack the rocks over the mound. The light on the water grows brighter, and then gentler.")
            say("<col=0000AA>The voice in the water</col>: You have given my father his people back, and given me my rest. Take the Kendal's head. Let it remind you that he was only ever a man.")
            complete(p)
        }
    }
}
