package local.quests.content

import content.data.GodBook
import content.data.Quests
import content.region.kandarin.barcrawl.BarcrawlManager
import core.api.*
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object HorrorFromTheDeep : LwQuest(Quests.HORROR_FROM_THE_DEEP, 2, 76) {
    override val key = "horror"
    override val start = "Find !!Larrissa?? outside the lighthouse north of the Barbarian Outpost. Finish the Barcrawl and bring 35 Agility for the course."
    override val log = listOf(
        10 to "Gunnjorn has the spare key at the Barbarian Outpost. Mend both ends of the eastern bridge with a hammer, two planks and sixty steel nails, then see Larrissa.",
        20 to "Enter the tower and find out why the light went out.",
        30 to "Search the upstairs bookcase for instructions and repair the lamp on the roof.",
        40 to "The beam is sweeping the bay again. Search the cellar for a way through the carved wall.",
        50 to "The seal has lifted. Look for Jossik down the ladder beyond the eastern door.",
        60 to "One dagannoth is dead. Check on Jossik before leaving.",
        100 to "Jossik survived. He can help me open the rusty casket upstairs.")
    private const val KEY = 3848
    private const val CHEST = 3849
    private val offerings = listOf(ids(554), ids(555), ids(557), ids(556),
        ids(1277, 1279, 1281, 1285, 1287, 1289),
        (882..893).toList().toIntArray() + (5616..5627).toList().toIntArray() + ids(11212,11227,11228,11229))
    // Each model is followed by its filled variant in the cache.
    private val models = ids(4513,4520,4511,4509,4516,4518)
    private val children = ids(2,5,4,3,7,6)

    override fun reward(r: Reward) {
        for (s in ids(Skills.RANGE, Skills.MAGIC, Skills.STRENGTH)) r.xp(s, 4662)
        r.icon(CHEST)
        if (r.p.room()) r.item(CHEST) else r.text("Collect your casket from Jossik")
        r.text("Lighthouse dungeon access")
    }

    override fun hooks(on: Hooks) {
        on.npc(1336, 1337) { p, n ->
            if (n.id == 1337 && at(p) < 20) return@npc false
            talk(p, n) {
                when (at(p)) {
                    0 -> {
                        npc("Please, can you spare me a moment? Every minute I stand here costs a ship a mile.")
                        if (ask("What's wrong?", "I'm in a hurry.") == 2) return@talk
                        npc("Jossik keeps this light. He'd sooner miss our wedding than miss dusk. Last night the bay went black.")
                        if (ask("What do you need me to do?", "I'd best move on.") == 2) return@talk
                        npc("Fetch the spare key from my cousin and mend the bridge east of here. I'm afraid to leave in case Jossik calls.")
                        if (ask("Count me in.", "That's too much for me.") == 2 || !checkStart(p)) return@talk
                        val crawl = BarcrawlManager.getInstance(p)
                        if (!crawl.isFinished || crawl.isStarted) {
                            npc("The guards won't let you near him until you've finished their Barcrawl.")
                            return@talk
                        }
                        to(p, 10)
                        val cousin = "Where do I find him?"
                        val bridge = "What will the bridge need?"
                        val leave = "I'd better get started."
                        val a = ask(cousin, bridge, leave)
                        if (a == 3) return@talk
                        var i = a
                        while (true) {
                            if (i == 1) npc("Gunnjorn runs the agility course at the Barbarian Outpost, south across the basalt.")
                            else npc("Take a hammer. A plank and thirty steel nails at each end should hold.")
                            if (ask(if (i == 1) bridge else cousin, leave) == 2) break
                            i = 3-i
                        }
                    }
                    10 -> when {
                        !has(p,"4615") || !has(p,"4616") -> npc("Please shore up both ends of the bridge east of here. One plank and thirty steel nails each.")
                        !p.holds(KEY) && p.owns(KEY) -> npc("Bring the key back from your bank and we can get inside.")
                        !p.take(KEY) -> npc("My cousin Gunnjorn keeps our spare key at the Barbarian agility course.")
                        else -> {
                            to(p,20)
                            npc("There! The lock still turns. I'll check his quarters. You take the stairs to the lamp.")
                        }
                    }
                    20, 30 -> npc("The shutters are in splinters. Look for the manual on the shelf before you try the lamp.")
                    40, 50, 60 -> npc("I heard tapping under the floor. Three taps, a pause, then three again. That's our knock!")
                    else -> npc("He wants to set a second light in the window. That one's for me.")
                }
            }
        }
        on.npc(607) { p,n ->
            if (at(p) != 10 || p.owns(KEY)) return@npc false
            talk(p,n) {
                when (ask("About the lighthouse...", "Explain the course.", "That wall after the log...", "Never mind.")) {
                    1 -> {
                        npc("Larrissa sent you? She made me swear I'd keep this dry. It's been in my boot for six years.")
                        if (p.room()) { p.give(KEY); item(KEY,"A little salt falls out with the key.") }
                    }
                    2 -> npc("Start on the rope and follow the fences round. The pipe needs 35 Agility.")
                    3 -> npc("Climb over it after the log. Keep your weight low.")
                }
            }
        }
        for (id in ids(4615,4616)) {
            val west = id == 4615
            on.reach(id) { _,_ -> at(if (west) 2595 else 2599,3608) }
            on.useOnObj(ids(960),ids(id)) { p,_,_ ->
                if (at(p) != 10) return@useOnObj false
                if (has(p,"$id")) return@useOnObj p.tell("These boards are sound.")
                if (!p.holds(2347) || !p.holds(1539,30)) return@useOnObj p.tell("You'll need a hammer and thirty steel nails.")
                if (p.take(960)) {
                    p.take(1539,30)
                    flag(p,"$id",1)
                    p.msg("You nail the plank across the split timbers.")
                }
                true
            }
            on.obj(id,opt="cross") { p,_ ->
                // An intact bridge is safe to walk. The gap can also be jumped before repairs.
                val fixed = at(p) >= 20 || has(p,"4615") && has(p,"4616") || p.questRepository.isComplete(quest)
                hop(p,if (west) 2599 else 2595,3608,anim=if (fixed) 1603 else 769)
            }
        }
        tower(on)
        cellar(on)
        books(on)
    }

    // The cache has separate damaged and restored towers, with matching stair IDs.
    private fun stairs(p: Player, damaged: Boolean, up: Boolean): Boolean {
        val z = p.location.z + if (up) 1 else -1
        return if (z == 2) {
            if (damaged) climb(p,2442,4599,z,true) else climb(p,2506,3639,z,true)
        } else if (damaged) climb(p,2444,4600,z,up) else climb(p,2508,3640,z,up)
    }

    private fun tower(on: Hooks) {
        on.obj(4577,opt="walk-through") { p,o ->
            when {
                o.location.x == 2445 || p.location.y >= 3636 && p.near(2509,3636,1) -> p.go(2509,3635)
                at(p) in 20..99 -> { to(p,30); p.go(2445,4596) }
                p.questRepository.isComplete(quest) -> p.go(2509,3636)
                else -> return@obj p.tell("The lock is stiff with salt. Ask Larrissa about a key.")
            }
            true
        }
        for (up in listOf(true,false)) {
            on.obj(if (up) 4568 else 4570,4569,opt=if (up) "climb-up" else "climb-down") { p,o ->
                stairs(p,o.location.x == 2442,up)
            }
        }
        on.obj(4569,opt="climb") { p,o ->
            scene(p) {
                stairs(p,o.location.x == 2442,ask("Go up","Go down",speak=false) == 1)
            }
        }
        on.useOnObj(ids(1939,590,1775),ids(4588)) { p,i,_ ->
            if (at(p) != 30) return@useOnObj p.tell("The lamp needs no more work.")
            val step = flag(p,"lamp")
            if (i.id != ids(1939,590,1775)[step])
                return@useOnObj p.tell(listOf("The reservoir is dry.","The wick needs a spark.","The wind blows through the cracked lens.")[step])
            if (i.id != 590 && !p.take(i.id)) return@useOnObj true
            flag(p,"lamp",step+1)
            if (step == 2) to(p,40)
            p.tell(listOf("The wick draws up the tar.","A blue flame catches.","The glass sets. A bar of light slides out over the sea.")[step])
        }
        on.obj(4383,opt="climb") { p,o ->
            when {
                o.location.x == 2509 && p.questRepository.isComplete(quest) -> climb(p,2519,9995,1)
                at(p) in 40..99 -> climb(p,2519,4619,1)
                else -> p.tell("It's too dark to see the rungs. Light the beacon first.")
            }
        }
        on.obj(4412,opt="climb") { p,_ ->
            if (done(p) || p.location.y > 9000) climb(p,2510,3644,0,true)
            else climb(p,2446,4604,0,true)
        }
    }

    private fun books(on: Hooks) {
        val shelf = ids(3847,3846,3845)
        on.obj(4617,opt="search") { p,_ ->
            scene(p) {
                val pick = ask("Lamp manual","Old diary","Jossik's journal","All three",speak=false)
                val want = shelf.filterIndexed { i,id -> (pick == 4 || i+1 == pick) && !p.holds(id) }
                if (p.room(want.size)) {
                    want.forEach { p.give(it) }
                    say("Salt has glued most of the pages together.")
                }
            }
        }
        on.item(*shelf,opt="read") { p,i ->
            p.tell(when (i.id) {
                3847 -> "Fill the bowl with swamp tar. Strike a spark with a tinderbox. Run molten glass along any cracks while the lens is hot."
                3846 -> "They bricked it up with six gifts inside. Four little stones for the elements, a straight blade and a shaft with feathers."
                else -> "I put a cup to the cellar wall. Something on the far side put its teeth to it."
            })
        }
        on.npc(1334) { p,n ->
            if (!done(p) || has(p,"book") || !p.holds(CHEST) && p.owns(CHEST)) return@npc false
            talk(p,n) {
                if (!p.holds(CHEST)) {
                    if (!p.room()) return@talk
                    p.give(CHEST)
                    npc("I fished this out of the shallows. Recognise the dent?")
                }
                npc("Rub a bit of chalk across the lid. Whose name can you make out?")
                var last = 0
                while (true) {
                    val pick = ask("Saradomin","Zamorak","Guthix")
                    if (last == pick) break
                    last = pick
                    npc("Hold it up to the lamp and read it once more.")
                }
                val book = listOf(GodBook.HOLY_BOOK,GodBook.UNHOLY_BOOK,GodBook.BOOK_OF_BALANCE)[last-1]
                if (!has(p,"book") && p.swap(CHEST,book.damagedBook.id)) {
                    p.globalData.godBook = book.ordinal
                    flag(p,"book",1)
                    item(book.damagedBook.id,"The clasp springs loose. Four pages have washed away.")
                }
            }
        }
    }

    private fun cellar(on: Hooks) {
        on.obj(4543,4544,opt="study") { p,_ ->
            openInterface(p,142)
            for (i in models.indices) {
                val filled = p.location.y > 9000 || has(p,"slot$i")
                p.packetDispatch.sendModelOnInterface(models[i] + (if (filled) 1 else 0),142,children[i],0)
            }
            true
        }
        for ((slot,items) in offerings.withIndex()) {
            on.useOnObj(items,ids(4543,4544)) { p,i,o ->
                if (o.location.y != 4627 || at(p) != 40) return@useOnObj false
                val name = "slot$slot"
                if (has(p,name)) return@useOnObj p.tell("The carving is full.")
                scene(p) {
                    say("The stone will swallow the ${getItemName(i.id)} for good.")
                    if (ask("Press it in.","Keep it.") == 1 && !has(p,name) && p.take(i.id)) {
                        flag(p,name,1)
                        if (models.indices.all { has(p,"slot$it") }) {
                            to(p,50)
                            say("Six bolts slide back. A draught stirs the dust by the eastern door.")
                        }
                    }
                }
            }
        }
        on.obj(4545,4546,opt="open") { p,o ->
            val y = o.location.y
            val leaving = p.location.y >= y
            val unlocked = if (y == 4627) at(p) >= 50 else p.questRepository.isComplete(quest)
            val pass = if (leaving) o.id == 4546 else o.id == 4545 && unlocked
            if (!pass)
                return@obj p.tell("The slab won't budge.")
            p.go(o.location.x,if (leaving) y-1 else y,1)
            true
        }
        on.obj(4485,opt="climb") { p,o ->
            if (o.location.y > 9000) climb(p,2515,10008,0)
            else if (at(p) in 50..99) climb(p,2515,4632,0)
            else p.tell("The tide has covered the lower rungs.")
        }
        on.obj(4413,opt="climb") { p,o ->
            if (o.location.y > 9000) return@obj climb(p,2515,10005,1,true)
            p.getAttribute<Foe?>("lwq:foe")?.end()
            climb(p,2515,4629,1,true)
        }
        on.npc(1335) { p,n ->
            if (at(p) !in 50..60) return@npc false
            if (p.fighting()) return@npc true
            talk(p,n) {
                if (at(p) == 50) {
                    npc("Mind my leg! I thought it was a seal when I came down. Then it took a bite out of the ladder.")
                    me("Larrissa's upstairs. Lean on me.")
                    npc("Wait. See those bubbles coming back towards us?")
                    Foe(1347,at(2512,4636),p,hp=120,levels=70) {
                        to(p,60)
                        p.msg("Jossik is trying to catch your eye.")
                    }.begin()
                } else {
                    npc("That was the little one. See how her scales change? The carvings tell you what can pierce each colour.")
                    npc("Wind for white, water for blue, earth for brown and fire for red. Shoot at green. Strike at orange.")
                    mother(p)
                }
            }
        }
    }

    private fun mother(p: Player) {
        val spells = listOf(ids(1,10,24,45),ids(4,14,27,48),ids(8,20,38,55),ids(6,17,33,52))
        val colours = listOf("white","blue","red","brown","green","orange")
        object : Foe(1351,at(2512,4636),p,hp=128,levels=60,style=CombatStyle.RANGE,onDeath={
            if (p.isActive && at(p)==60) {
                p.go(2515,4625,1)
                complete(p)
            }
        }) {
            var ticks = 0
            var form = 0
            override fun tick() {
                // Use the jaws in reach, and spikes against a distant target.
                val dx = p.location.x - location.x
                val dy = p.location.y - location.y
                properties.combatPulse.style = if (dx in -1..3 && dy in -1..3 && ticks % 8 < 4)
                    CombatStyle.MELEE else CombatStyle.RANGE
                super.tick()
                if (dead || skills.lifepoints <= 0 || ++ticks % 30 != 0) return
                form = (form+1)%6
                transformWithHpCarryover(1351+form)
                p.msg("Her scales turn ${colours[form]}.")
                attack(p)
            }
            override fun checkImpact(state: BattleState) {
                super.checkImpact(state)
                if (state.attacker !== p) return
                val style = state.style ?: p.properties.combatPulse.style
                val hit = when (form) {
                    5 -> style == CombatStyle.MELEE
                    4 -> style == CombatStyle.RANGE
                    else -> style == CombatStyle.MAGIC && (state.spell?.spellId ?: -1) in spells[form]
                }
                if (hit) state.estimatedHit = state.maximumHit else {
                    state.neutralizeHits()
                    p.msg("The blow glances off her ${colours[form]} scales.")
                }
            }
        }.begin()
    }
}
