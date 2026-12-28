package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneBorders
import local.quests.*

object MythsOfTheWhiteLands : LwQuest(Quests.MYTHS_OF_THE_WHITE_LANDS, 1, 162, 11, 10) {
    override val key = "myths"
    override val start = "Speak to !!Explorer Jack?? west of the Lumbridge general store."
    override val log = listOf(
        10 to "Ask !!Isidor?? upstairs in the Wizards' Tower for a passage to the Land of Snow. The password is Ectosum Glissendo.",
        20 to "Find the stones in the ice caves. Step in any of eight directions to slide. Logging back in resets the current room.",
        30 to "The yeti shook two blocks loose. Push them into the northern gaps, then find a way up from the fifth cave.",
        40 to "Take the high path through the crevices and look for a clue about the yeti.",
        50 to "The yeti is out cold. Collect the stones in its den.",
        60 to "Take the stones outside to the snow imps.",
        70 to "Bring the enchanted stones to !!Explorer Jack?? in Lumbridge.",
        100 to "Jack finally has a specimen from the Land of Snow."
    )
    private const val JACK = 7969
    private const val STONES = 14597
    private const val GEMS = 14598
    override fun reward(r: Reward) {
        r.item(4447, 1, "Antique lamp (500 XP)")
        r.text("Travel to the Land of Snow")
    }

    private suspend fun Talk.questions() {
        val labels = listOf("How do I get there?", "What's my share?", "Do you trust this imp?")
        val topics = labels.indices.toMutableList()
        while (topics.isNotEmpty()) {
            val i = ask(*topics.map { labels[it] }.toTypedArray(), "That's enough for now.") - 1
            if (i == topics.size) return
            when (topics.removeAt(i)) {
                0 -> npc("Find Isidor upstairs in the Wizards' Tower, on the west side. Say Ectosum Glissendo. Mind the second word. My last porter ended up in a pond.")
                1 -> npc("An old lamp for your trouble. If the stones fetch a good price, we'll split the proceeds.")
                else -> npc("He drew me a map on the window. It melted before I could check the scale.")
            }
        }
    }

    private fun jack(p: Player, n: NPC) = talk(p, n) {
        if (ask("Let's discuss the Achievement Diary.", if (at(p) == 0) "Have you any expeditions planned?" else "About the White Lands...") == 1) {
            p.dialogueInterpreter.open(JACK, n)
            return@talk
        }
        when {
            done(p) -> {
                if (!has(p, "paid")) {
                    npc("A gardener bought the lot. Apparently his marrows have taken first prize three years running. Here's your cut.")
                    if (!p.holds(995) && !p.room()) return@talk
                    flag(p, "paid", 1)
                    p.give(995, 5000)
                    item(995, "Jack counts out 5,000 coins.")
                } else npc("I'm keeping my specimens in separate drawers from now on.")
            }
            at(p) == 70 && p.holds(GEMS) -> {
                npc("Those speckles! I've seen something like that on a glacier. What are they?")
                if (ask("Frozen yeti droppings, I'm afraid.", "Rare gems. Keep them somewhere warm.") == 1)
                    npc("That explains the flies in the imp's sketch. Still, a specimen is a specimen.")
                else npc("Above the fireplace, then. They'll catch the light at supper.")
                if (p.take(GEMS)) complete(p)
            }
            at(p) == 0 -> {
                npc("A snow imp sold me a secret for a spoonful of jam. A cave full of precious stones, with ancient lessons cut into the walls! My knees won't take the ice.")
                if (ask("I'll bring back a sample.", "Better find another explorer.") != 1 || !checkStart(p)) return@talk
                to(p, 10)
                questions()
            }
            else -> {
                npc("If you lose your sample, try the den again. The imps live just outside.")
                questions()
            }
        }
    }

    private fun imps(p: Player) = scene(p) {
        npc(8514, "Marius! Look at the bulge in that bag!")
        npc(8513, "Jack kept pestering me for treasure. So I told him where the yeti goes after breakfast.")
        me("After breakfast? Oh. Get these things out of my bag!")
        npc(8512, "Hold still. A little frost to seal in the smell, a little sparkle for Jack. Mind you, the spell wears off indoors.")
        if (p.swap(STONES, GEMS)) {
            to(p, 70)
            item(GEMS, "A crust of glittering ice forms over the stones.")
        }
    }

    private val entrances = listOf(at(1985,5702), at(2001,5702), at(2017,5702), at(2033,5702),
        at(1985,5718), at(2001,5719), at(2017,5719))
    private fun room(l: Location) = (l.x - 1984) / 16 + 4 * ((l.y - 5696) / 16)
    private fun caves(l: Location) = l.x in 1984..2047 && l.y in 5696..5727
    private fun snow(l: Location) = l.x in 2064..2095 && l.y in 5782..5804
    private fun outside(p: Player) {
        p.go(2070,5802)
        p.msg("Click a neighbouring tile to slide. The cave is east, the return portal here.")
    }
    private fun sync(p: Player) {
        setVarbit(p, 5733, if (at(p) >= 40) 21 else 0)
        setVarbit(p, 5735, if (flag(p,"push") >= 10) 1 else 0)
        setVarbit(p, 5736, if (flag(p,"push") >= 4) 1 else 0)
        setVarbit(p, 5737, flag(p,"craft"))
        setVarbit(p, 5738, flag(p,"wood"))
        setVarbit(p, 5741, if (done(p) || p.owns(STONES) || p.owns(GEMS)) 1 else 0)
    }
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) {
        val l = p.location ?: return
        if (caves(l)) p.location = entrances[room(l).coerceAtMost(6)]
        else if (snow(l)) p.location = at(2070,5802)
        if (at(p) > 0) later(3) { if (p.isActive) sync(p) }
    }

    // Each pair is a stopping point of a sliding block. The two tracks end in the bridge.
    private val track = listOf(5 to 5, 3 to 5, 3 to 10, 8 to 10, 8 to 2, 13 to 2,
        13 to 5, 11 to 5, 11 to 13, 5 to 13)
    private fun block(i: Int) = at(2000 + track[i].first, 5712 + track[i].second)
    private fun visible(i: Int, p: Player) = i == flag(p,"push") || i == 4 && flag(p,"push") < 4
    private fun blocks(on: Hooks) {
        for (i in track.indices) {
            val b = object : NPC(8298, block(i)) {
                override fun isHidden(player: Player) = !visible(i, player)
            }
            b.isNeverWalks = true
            b.init()
        }
        on.npc(8298, opt = "push") { p, n ->
            val i = flag(p,"push")
            when {
                !caves(n.location) -> false
                at(p) < 30 -> p.tell("The ice holds the blocks fast.")
                i >= 10 || block(i) != n.location -> p.tell("Try the other block first.")
                else -> {
                    val dest = when (i) { 3 -> at(2008,5726); 9 -> at(2005,5726); else -> block(i+1) }
                    val side = n.location.transform((n.location.x-dest.x).coerceIn(-1,1), (n.location.y-dest.y).coerceIn(-1,1), 0)
                    if (p.location != side) p.tell("Push from the opposite side of the block's clear run.")
                    else {
                        flag(p,"push",i+1)
                        if (i == 9) to(p,40)
                        sync(p)
                        p.msg("The block slides to a stop with a deep thud.")
                        true
                    }
                }
            }
        }
    }

    private val stops = setOf(at(2002,5710), at(2008,5708), at(2008,5698), at(2011,5698), at(2025,5702),
        at(2044,5697), at(2046,5708), at(1996,5719), at(2001,5719), at(2002,5722),
        at(2003,5716), at(2005,5724), at(2006,5717), at(2007,5714), at(2008,5721),
        at(2011,5716), at(2012,5725), at(2013,5713), at(2014,5717), at(2070,5789), at(2076,5795))
    private fun slide(p: Player, from: Location, step: Location) {
        val dx = step.x-from.x
        val dy = step.y-from.y
        val outside = snow(from)
        val r = room(from)
        fun blocked(l: Location): Boolean {
            if (outside) return !snow(l) || RegionManager.getClippingFlag(l) and 0x1280100 != 0
            if (l.x%16 !in 1..14 || l.y%16 !in 1..14) return true
            if (r == 5 && track.indices.any { visible(it,p) && block(it) == l }) return true
            return RegionManager.getClippingFlag(l) and 0x1280100 != 0
        }
        var end = from
        while (true) {
            val next = end.transform(dx,dy,0)
            if (blocked(next)) break
            if (!outside && dx*dy != 0 && (blocked(end.transform(dx,0,0)) || blocked(end.transform(0,dy,0)))) break
            end = next
            if (end in stops) break
        }
        if (end == from) return
        val exit = end.x%16 == 14 && end.y%16 in 6..7
        when {
            outside -> teleport(p,end)
            end == at(2011,5698) -> p.go(2011,5697)
            r == 5 && exit && end.y == 5719 && at(p) < 50 -> {
                to(p,30)
                p.msg("A yeti bellows! The blast throws you back and cracks the ice around two blocks.")
                teleport(p,entrances[5])
            }
            r < 6 && exit && (r < 4 || end.y == 5719) -> teleport(p,entrances[r+1])
            r == 6 && end.x == 2017 && dx < 0 -> teleport(p,entrances[5])
            else -> teleport(p,end)
        }
    }

    private val ice = object : MapZone("White Lands ice", true) {
        override fun move(e: Entity, from: Location, to: Location): Boolean {
            if (e !is Player || from.z != 0 || from == to || at(e) == 0) return true
            if (!snow(from) && !caves(from)) return true
            if (from.x in 2017..2019 && from.y >= 5722) return true
            e.pulseManager.clear()
            slide(e,from,to)
            return false
        }
    }

    private fun mural(on: Hooks, id: Int, key: String, skill: Int, level: Int, xp: Int, clue: String) {
        on.obj(id,if (key == "wood") 41673 else 41676,if (key == "wood") 41674 else 41677, opt = "clear|study") { p, _ ->
            when {
                has(p,key) -> p.tell(clue)
                p.now(skill) < level -> p.tell("You need level $level ${Skills.SKILL_NAME[skill]}.")
                key == "craft" && !p.holdsAll(1755,2347) -> p.tell("Bring a chisel and hammer to chip the ice away.")
                key == "wood" && hatchet(p) == null -> p.tell("You'll need an axe for these roots.")
                else -> {
                    flag(p,key,1)
                    sync(p)
                    rewardXP(p,skill,xp.toDouble())
                    p.tell(clue)
                }
            }
        }
    }

    override fun hooks(on: Hooks) {
        place(8544,3105,3162,1)
        place(8512,2071,5802)
        place(8513,2072,5801)
        place(8514,2069,5802)
        for (id in 8515..8516) {
            val yeti = object : NPC(id, at(2025,5721)) {
                override fun isHidden(player: Player) = (id == 8515) == (at(player) >= 50)
            }
            yeti.isNeverWalks = true
            yeti.init()
        }
        ice.register(ZoneBorders(1984,5696,2047,5727))
        ice.register(ZoneBorders(2064,5782,2095,5804))
        blocks(on)
        on.npc(JACK) { p,n -> jack(p,n) }
        on.useOnNpc(ids(GEMS),ids(JACK)) { p,_,n -> jack(p,n) }
        on.npc(8544) { p,n -> talk(p,n) {
            npc("Mind the chalk circle. I've only just got it pointing north.")
            when (ask("What are you working on?", "Take me to the Land of Snow.", "I'll leave you to it.")) {
                1 -> npc("A portal with a return ticket. Look for its twin in the snow.")
                2 -> if (at(p) == 0) npc("You'll need a passphrase. Ask Explorer Jack in Lumbridge.")
                else {
                    me("Ectosum Glissendo!")
                    to(p,20)
                    outside(p)
                }
            }
        } }
        on.npc(8512,8513,8514) { p,_ ->
            if (begun(p) && p.holds(STONES)) imps(p) else p.tell("Three little heads turn east in perfect unison.")
        }
        on.obj(41681,opt="exit") { p,_ -> p.go(3106,3162,1); true }
        // The cache puts the mouth on the roof layer above the walkable approach.
        if (RegionManager.getObject(0,2094,5795,41665) == null)
            SceneryBuilder.add(Scenery(41665,at(2094,5795)))
        on.obj(41665,opt="squeeze-through") { p,_ ->
            sync(p)
            teleport(p,entrances[0])
            true
        }
        on.obj(41671,opt="exit-cave") { p,_ ->
            outside(p)
            if (begun(p) && p.holds(STONES)) later(2) { if (p.isActive && snow(p.location)) imps(p) }
            true
        }
        on.obj(41671,opt="exit-room") { p,o ->
            val r = room(o.location)
            if (r == 0) outside(p)
            else if (r == 5) p.go(1996,5719)
            else teleport(p,entrances[r-1])
            true
        }
        on.reach(41748,41676,41677) { _,_ -> at(2011,5697) }
        mural(on,41748,"craft",Skills.CRAFTING,30,2000,"The carver used a wedge of ice to split stone along the grain.")
        mural(on,41747,"wood",Skills.WOODCUTTING,80,20000,"Each tree has a notch on the side facing the intended fall.")
        on.obj(41684,opt="climb") { p,_ ->
            when {
                p.location.x < 2044 -> p.go(2044,5697)
                p.now(Skills.AGILITY) < 55 -> return@obj p.tell("You need 55 Agility to scale the roots.")
                else -> p.go(2042,5697)
            }
            true
        }
        on.obj(41675,opt="study") { p,_ ->
            if (p.location.x == 2042 && !has(p,"agile") && p.now(Skills.AGILITY) >= 55) {
                flag(p,"agile",1)
                rewardXP(p,Skills.AGILITY,10000.0)
            }
            p.tell("A procession of climbers tests each foothold before moving on.")
        }
        on.obj(41667,opt="squeeze-through") { p,_ ->
            if (at(p) < 40) p.tell("Two gaps break the ledge. Fill them from below first.")
            else { p.go(2001,5726,1); true }
        }
        on.obj(41668,opt="squeeze-through") { p,_ -> p.go(1998,5726); true }
        on.obj(41670,opt="squeeze-through") { p,_ -> p.go(2017,5726); true }
        on.obj(41669,opt="squeeze-through") { p,_ -> p.go(2014,5726,1); true }
        on.obj(41672,opt="study") { p,_ ->
            flag(p,"horn",1)
            p.tell("A mouse whispers into the narrow end of a horn. At the wide end, a bear falls over backwards.")
        }
        on.obj(41678,41679,opt="shout-in") { p,_ ->
            if (at(p) < 40 || !has(p,"horn")) p.tell("The carving on the wall might explain this contraption.")
            else scene(p) {
                me("WAKE UP!")
                to(p,50)
                say("The roof sheds a sheet of snow. The yeti folds neatly into a heap beneath it.")
            }
        }
        on.reach(41682,41683) { _,_ -> at(2030,5719) }
        on.reach(41684) { p,_ -> at(if (p.location.x < 2044) 2042 else 2044,5697) }
        on.obj(41682,41683,opt="pick-up") { p,_ ->
            if (at(p) in 50..99 && !p.owns(STONES) && !p.owns(GEMS) && p.room()) {
                p.give(STONES)
                to(p,60)
                sync(p)
                p.msg("The stones are oddly light. Slide west to leave.")
            }
            true
        }
    }
}
