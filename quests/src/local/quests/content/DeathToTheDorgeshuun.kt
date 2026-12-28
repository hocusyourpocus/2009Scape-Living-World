package local.quests.content

import content.data.Quests
import content.global.skill.crafting.lightsources.LightSources
import content.region.misthalin.lumbridge.quest.tearsofguthix.TearsOfGuthixMinigame as Tears
import core.api.*
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object DeathToTheDorgeshuun : LwQuest(Quests.DEATH_TO_THE_DORGESHUUN, 1, 42) {
    override val key = "dorg"
    override val start = "Take a light through the hole in Lumbridge cellar. Ask Mistag in the mines about the council."
    override val log = listOf(
        10 to "Bring two complete H.A.M. outfits to Zanik in Lumbridge cellar.",
        20 to "Show Zanik around Lumbridge. If separated, meet in the cellar.",
        30 to "Wear H.A.M. robes and question Johanhus southeast of the stage.",
        35 to "Look for a hatch south of the stage. Distract the guards and listen at the north doors.",
        40 to "Pick the cell lock. Search south of the hideout entrance.",
        50 to "Carry Zanik to Juna beyond the swamp caves. Free both hands.",
        60 to "Meet Zanik in the cellar. Take robes to the chicken farm by the water wheel.",
        70 to "Smuggle Zanik down the farm hatch in a crate. Fight west of the ladder.",
        80 to "Smash the drill in the western chamber.",
        90 to "Follow the southern tunnel back to the mines.",
        100 to "The mines are safe. Zanik has quite a report for the council."
    )
    private val suit = ids(4298,4300,4302,4304,4306,4308,4310)
    private val stops = listOf("cook","duke","Hans","townsperson","Bob","priest","guide","shop","goblin")
    private fun lit(p: Player) = LightSources.values().any { p.holds(it.litID) || p.wearing(it.litID) }
    private fun free(p: Player) = getItemFromEquipment(p, EquipmentSlot.WEAPON) == null &&
        getItemFromEquipment(p, EquipmentSlot.SHIELD) == null
    private fun missingStops(p: Player) = stops.filterNot { has(p,it) }
    override fun extra(p: Player) = when (at(p)) {
        20 -> listOf("Still to see: " + missingStops(p).joinToString().ifEmpty { "Ask about her mark." })
        else -> emptyList()
    }
    override fun reward(r: Reward) {
        r.icon(8880)
        r.xp(Skills.THIEVING,2000)
        r.xp(Skills.RANGE,2000)
        r.text("H.A.M. storerooms and water wheel tunnel")
        r.text("Dorgesh-Kaan access")
        r.text("Bone dagger and crossbow specials")
        if (!lit(r.p)) r.item(594)
    }
    private fun sync(p: Player) {
        val s = at(p)
        val access = getStage(p) >= 100
        setVarbit(p,2258,when { access -> 13; s >= 60 -> 8; s >= 50 -> 7; else -> 0 })
        setVarbit(p,2270,when { has(p,"lock") -> 2; s == 35 -> 1; access -> 2; else -> 0 })
        setVarbit(p,2271,if (s in 40..50 && !p.owns(8870)) 1 else 0)
    }
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) { later(3) { if (p.isActive) sync(p) } }

    private fun mate(p: Player) = p.getAttribute<NPC?>("dorg:mate")
    private fun part(p: Player) {
        mate(p)?.clear()
        p.removeAttribute("dorg:mate")
    }
    private fun join(p: Player) {
        part(p)
        val l = p.location
        val z = object : NPC(if (at(p)==20) 4339 else 4340,l) {
            override fun isHidden(player: Player) = player !== p || super.isHidden(player)
        }
        z.isNeverWalks = true
        z.init()
        p.setAttribute("dorg:mate",z)
        var last = l
        fun tick() {
            if (mate(p) !== z) return
            val here = p.location
            if (!p.isActive || p.skills.lifepoints <= 0 || done(p)) { part(p); return }
            if (here != last) {
                // Keep her through the cellar ladder and the H.A.M. hatch.
                if (kotlin.math.abs(here.x-last.x)>18 ||
                    kotlin.math.abs(here.y-last.y)>18 && !p.near(3209,3216,5) &&
                    !p.near(3209,9616,5) && !p.near(3149,9652,5) && !p.near(3165,3251,5)) {
                    part(p)
                    p.msg("Zanik has returned to Lumbridge cellar.")
                    return
                }
                z.properties.teleportLocation = if (here.withinDistance(last,2)) last else here
                last = here
            }
            if (at(p) == 20 && !has(p,"goblin") && p.near(3249,3237,12) &&
                findLocalNPCs(here,5).any { it.name == "Goblin" }) {
                flag(p,"goblin",1)
                p.msg("Zanik trades greetings with a goblin. They count on their fingers in exactly the same way.")
            }
            later(1) { tick() }
        }
        tick()
    }
    override fun hooks(on: Hooks) {
        val scout = object : NPC(4337,at(3212,9616)) {
            override fun isHidden(player: Player) = at(player) !in 10..35 && at(player) !in 60..90 ||
                mate(player)!=null || super.isHidden(player)
        }
        scout.isNeverWalks = true
        scout.init()
        on.obj(32952,32953,opt="open") { p,_ ->
            if (getStage(p)<100) false else { p.go(2747,5374); true }
        }
        on.obj(22945,opt="open") { p,_ -> p.go(3317,9603); true }
        place(1709,3172,9620)
        on.npc(2084) { p,n ->
            if (at(p)!=0 || !p.questRepository.isComplete(Quests.THE_LOST_TRIBE)) false else talk(p,n) {
                npc("A miner brought me a pink scrap of cloth. The council wants a favour from you.")
                when (ask("What does the council need?", "What was on the cloth?", "Another day.", "Lead me out of the mine.")) {
                    2 -> { npc("A stitched hand. H.A.M. wear it."); return@talk }
                    3 -> return@talk
                    4 -> { p.go(3232,9610); return@talk }
                }
                npc("Guide our scout above ground. We need to learn what H.A.M. intends before another tunnel falls.")
                if (ask("I'll guide the scout.", "I can't take that risk.") == 1 && checkStart(p)) {
                    start(p)
                    npc("Zanik will wait in the castle cellar. Find two disguises, right down to the badges and boots.")
                }
            }
        }
        on.npc(4337) { p,n ->
            if (at(p) !in 10..35 && at(p) !in 60..90) false else talk(p,n) {
                if (p.familiarManager.hasFamiliar()) { npc("Could your other companion wait here?"); return@talk }
                if (at(p) == 10) {
                    npc("Mistag drew me a picture. Is that you, ${p.name}?")
                    if (ask("Yes, that's me.", "You want someone else.") != 1) return@talk
                    npc("Did you find a uniform for each of us?")
                    if (ask("Both sets are here.", "I'm still looking.") != 1) return@talk
                    if (!suit.all { p.holds(it,if (p.wearing(it)) 1 else 2) }) {
                        npc("Count seven pieces each. Hood, shirt, robe, cloak, badge, gloves and boots."); return@talk
                    }
                    suit.forEach { p.take(it) }
                    to(p,20)
                } else if (ask("Come along.", "Wait down here.") != 1) return@talk
                join(p)
                npc(if (at(p) == 20) "I have a list of people to meet. Do you think the sky will mind if I stare?" else "I'll keep close.")
            }
        }
        on.npc(4339,4340) { p,n ->
            if (mate(p) !== n) false else talk(p,n) {
                when (ask("What are we looking for?", "Ready to leave town?", "How did you get that mark?")) {
                    1 -> npc(log.last { it.first <= at(p) }.second)
                    2 -> if (missingStops(p).isNotEmpty()) npc("I'd still like to meet the ${missingStops(p).first()}.")
                         else if (at(p) == 20 && ask("Tell me about your mark first.", "Later.") == 1) mark()
                    3 -> if (at(p) == 20 && missingStops(p).isEmpty()) mark() else npc("Let's finish our business here first.")
                }
            }
        }
        fun visit(i: Int, vararg who: Int, body: suspend Talk.() -> Unit) {
            on.npc(*who) { p,n ->
                if (at(p) != 20 || mate(p) == null || has(p,stops[i]) || !p.near(3223,3220,35)) false
                else talk(p,n) { body(); flag(p,stops[i],1) }
            }
        }
        visit(0,278) { npc("A visitor! Do you eat eggs?"); npc(4339,"Only if I know what laid them.") }
        visit(1,741) {
            when (ask("How fares the castle?", "Are the mines trading?", "Any news of H.A.M.?")) {
                1 -> npc("Still standing, despite the cook's pastry.")
                2 -> npc("Our first ore delivery arrived yesterday.")
                3 -> npc("Sigmund vanished. His friends still gather west of town.")
            }
            npc("Tell your council my signature on the treaty stands.")
        }
        visit(2,0) { npc("I've walked round this castle for years. Never thought to look underneath.") }
        visit(3,1,2,3,4,5,6) { npc("Is your friend lost?"); npc(4339,"Only when I look up. Where does your roof end?") }
        visit(4,519) {
            npc("Keep that goblin away from my axes!")
            if (ask("We're leaving, Zanik.", "She has money too.") == 2) npc("Keep it.")
        }
        visit(5,456) {
            npc("Welcome. What brings you to church?")
            when (ask("Who built it?", "Who do you worship?", "Can goblins pray?", "Just visiting.")) {
                1 -> npc("Many hands laid these stones.")
                2 -> npc("We honour Saradomin.")
                3 -> npc("Of course. A prayer needs no particular ears.")
            }
            npc(4339,"We have no priests below. Who checks his answers?")
        }
        visit(6,2244) { npc("The river runs south."); npc(4339,"And you're sure it won't run out?") }
        visit(7,520,521) {
            npc("Your friend bought a spoon. Anything for you?")
            if (ask("What else is there?", "That'll do.") == 1) npc("Try trading with me for the full list.")
        }
        on.npc(3777) { p,n ->
            if (at(p)!=20 || mate(p)==null || has(p,"doom")) false else talk(p,n) {
                npc("Beware the dangers ahead!")
                ask("It's his job, Zanik.", "Which dangers?")
                flag(p,"doom",1)
            }
        }
        hideout(on)
        rescue(on)
        farm(on)
    }
    private suspend fun Talk.mark() {
        npc("I once followed a light creature to a chasm. Juna let me drink from the weeping walls.")
        npc("The water burned a little here. Juna said Guthix had work for me. I wish he'd left directions.")
        to(p,30)
        npc("Time for our pink clothes. Let's find their leader.")
    }
    private fun hideout(on: Hooks) {
        stealth(on)
        on.npc(1709) { p,n ->
            if (at(p) != 30 || mate(p) == null) false
            else if (!suit.all(p::wearing)) p.tell("Finish dressing before you approach him.")
            else talk(p,n) {
                npc("Two new faces. Have you heard our speaker?")
                when (ask("Who founded this group?", "What do you teach?", "Where do I sign up?", "Any plans for the cave goblins?")) {
                    1 -> npc("I called the first meeting myself.")
                    2 -> npc("That humans should stand together.")
                    3 -> npc("Speak to the members by the stage.")
                    4 -> {
                        npc("The duke signed a treaty. I will not authorise an attack. Even Sigmund knows that.")
                        when (ask("Why trust them?", "Where is Sigmund?", "I'm glad to hear it.")) {
                            1 -> npc("I trust the duke.")
                            2 -> npc("He missed our meeting again.")
                            3 -> {
                                to(p,35)
                                npc(4340,"His boots are dusty. I saw the same pale dust by the brazier south of the stage. A hidden hatch?")
                            }
                        }
                    }
                }
            }
        }
        on.obj(15766,15755,opt="open|pick-lock") { p,_ ->
            if (at(p)!=35) false else {
                if (p.now(Skills.THIEVING)<23) p.msg("You need 23 Thieving.")
                else { flag(p,"lock",1); sync(p); p.msg("The catch slips free.") }
                true
            }
        }
        on.obj(15766,15756,opt="climb-down") { p,_ ->
            when {
                at(p)==35 && mate(p)!=null && suit.all(p::wearing) -> { sneak(p); true }
                getStage(p)>=100 -> climb(p,2568,5185,0)
                else -> p.tell("You need your disguise and your scout.")
            }
        }
        on.obj(15747,opt="climb-up") { p,_ ->
            if (p.cell()!=null && at(p)==35) { p.cell()!!.leave(); join(p); true }
            else climb(p,3166,9623,0,true)
        }
        on.obj(1530,opt="pick-lock|open") { p,o ->
            if (o.location != at(3174,9641) || p.location.y<9641 || at(p) !in 35..50) false
            else {
                p.msg("You work the lock loose with the buckle of your belt.")
                p.go(3174,9640)
                if (at(p)==35) join(p)
                true
            }
        }
    }

    // Each attempt gets its own patrol, firing positions and doors.
    private class Patrol(val p: Player, val room: Room) {
        var count = 0
        var cracks = 0
        var east = true
        var post = 0
        val guards = mutableListOf<NPC>()
        fun pos(x: Int,y: Int) = room.loc(x,y)
        fun guard(id: Int,x: Int,y: Int) {
            val l = pos(x,y)
            guards += place(id,l.x,l.y)
        }
        fun shoot() {
            guards[count++].clear()
            post = 0
            p.msg("A bolt whistles past. Guard $count falls.")
        }
    }
    private fun patrol(p: Player) = p.getAttribute<Patrol?>("dorg:patrol")
    private fun jail(p: Player, heard: Boolean) {
        part(p)
        p.cell()?.leave(at(3174,9643))
        if (heard) to(p,40)
        p.msg(if (heard) "You wake alone in a cell. Pick the lock and look outside." else "Spotted! Escape and try the hatch again.")
    }
    private fun sneak(p: Player) {
        part(p)
        val r = Room(p,10321,at(3166,9623))
        val a = Patrol(p,r)
        p.setAttribute("dorg:patrol",a)
        r.enter(2568,5185)
        a.guard(4301,2571,5189)
        a.guard(4302,2566,5197)
        a.guard(4303,2570,5195)
        a.guard(4304,2577,5199)
        a.guard(4305,2572,5201)
        addScenery(15757,a.pos(2571,5203),type=10)
        addScenery(15758,a.pos(2572,5203),type=10)
        val z = place(4341,a.pos(2569,5185).x,a.pos(2569,5185).y)
        p.setAttribute("dorg:mate",z)
        var last = a.pos(2568,5185)
        var ticks = 0
        fun watch() {
            val l = p.location
            if (!p.isActive || p.cell() !== r || !l.withinDistance(last,32) || p.skills.lifepoints<=0) {
                a.guards.drop(a.count).forEach { it.clear() }
                if (mate(p) === z) part(p)
                if (patrol(p) === a) p.removeAttribute("dorg:patrol")
                if (p.isActive && p.cell() === r) r.leave()
                return
            }
            val x = l.x-r.base.x+2560
            val y = l.y-r.base.y+5184
            if (a.post==0 && last!=l) z.properties.teleportLocation = last
            last = l
            if (a.count<3 && ticks++ % 4==0) {
                val step = (ticks/4)%16
                a.east = step<8
                a.guards[2].properties.teleportLocation = a.pos(2568+minOf(step,16-step),5195)
            }
            when {
                a.count<2 && y>=5195 && a.cracks<2 -> jail(p,false)
                a.count<3 && x>=2575 && y>=5189 -> jail(p,false)
                a.count==3 && x==2577 -> if (a.post==1 && y==5189) a.shoot() else jail(p,false)
                a.count<5 && y>=5201 -> if (a.count==4 && (x==2566 && a.post==3 || x==2577 && a.post==2)) a.shoot() else jail(p,false)
            }
            later(1) { watch() }
        }
        later(3) { watch() }
        p.msg("Walk west past the first guard and get his attention.")
    }
    private fun stealth(on: Hooks) {
        on.npc(4301,4302) { p,n ->
            val a = patrol(p) ?: return@npc false
            if (n.id==4301 && a.count==0 && p.location.x<a.pos(2571,5189).x ||
                n.id==4302 && a.count==1 && a.cracks==2) {
                a.shoot()
                p.msg(if (a.count==1) "Try the cracks in the walls." else "Signal Zanik as the patrol walks east.")
            } else jail(p,false)
            true
        }
        on.obj(15731,opt="squeeze-through") { p,o ->
            val a = patrol(p) ?: return@obj false
            val south = o.location.y==a.pos(2569,5190).y
            when {
                p.now(Skills.AGILITY)<23 -> p.msg("You need 23 Agility.")
                a.count==0 -> p.msg("The guard is watching.")
                south -> { a.cracks=1; val l=a.pos(2569,5191); p.go(l.x,l.y) }
                a.cracks==1 && a.east -> { a.cracks=2; val l=a.pos(2569,5195); p.go(l.x,l.y) }
                else -> p.msg("Wait until the patrol heads east.")
            }
            true
        }
        on.npc(4341) { p,n ->
            val a = patrol(p) ?: return@npc false
            talk(p,n) {
                when (a.count) {
                    2 -> if (ask("Fire!", "Hold your shot.")==1) {
                        if (a.east) a.shoot() else npc("He's facing us. Wait for him to walk east.")
                    }
                    3,4 -> if (ask("Stay with me.", "Hold this position.")==1) a.post=0 else {
                        val l=p.location
                        a.post=when {
                            a.count==3 && l.withinDistance(a.pos(2576,5195),1) -> 1
                            a.count==4 && l.withinDistance(a.pos(2566,5200),1) -> 2
                            a.count==4 && l.withinDistance(a.pos(2577,5200),1) -> 3
                            else -> 0
                        }
                        npc(when (a.post) {
                            1 -> "Double back. Show yourself at the southeast corner."
                            2,3 -> "Approach from the opposite side."
                            else -> "I need a clear shot from the end of the passage."
                        })
                    }
                    else -> npc(if (a.count==5) "Listen at the north doors." else "Get behind him and make him turn.")
                }
            }
        }
        on.obj(15757,15758,opt="listen-at") { p,_ ->
            if (patrol(p)?.count!=5) false else scene(p) {
                npc(4328,"Harness the wheel to the drill. Once we break through, the river will empty straight into their mines.")
                npc(4341,"The farm! We have to warn them.")
                say("A boot scrapes behind you. The world goes black.")
                jail(p,true)
            }
        }
    }
    private fun rescue(on: Hooks) {
        on.item(8870,opt="drop") { p,_ ->
            if (at(p)==50) later(2) { if (p.isActive) sync(p) }
            false
        }
        on.obj(6912,opt="squeeze-through") { p,o ->
            if (at(p)==50 && o.location.y==9603 && !lit(p)) p.tell("Light a lantern before entering the caves.")
            else false
        }
        on.obj(15712,15711,opt="inspect") { p,_ ->
            if (at(p) !in 40..50 || p.owns(8870)) false
            else if (!p.room()) true else {
                p.give(8870)
                to(p,50)
                sync(p)
                p.shows(8870,"No breath. Only the mark still shines. Perhaps Juna can help.")
            }
        }
        on.obj(6657,31302,31303,opt="talk-to") { p,_ ->
            if (at(p)!=50 || !p.holds(8870)) false else scene(p) {
                npc(2023,"I can still see her path ahead of her. Will you gather twenty blue tears to call her back?")
                if (ask("Give me the bowl.", "I need a moment.")==1) {
                    if (!free(p)) say("You need both hands free.")
                    else collect(p)
                }
            }
        }
    }
    // Use the live moving streams, but finish before the weekly reward script runs.
    private fun collect(p: Player) {
        Tears.startGame(p)
        fun check() {
            if (!p.isActive) return
            val full = getAttribute(p,Tears.attributeTearsCollected,0)>=20
            if (!full && p.location.z==2 && p.near(3256,9517,8)) {
                p.setAttribute(Tears.attributeTicksRemaining,maxOf(10,p.questRepository.points))
                later(1) { check() }
                return
            }
            p.removeAttribute(Tears.attributeTicksRemaining)
            p.removeAttribute(Tears.attributeTearsCollected)
            p.removeAttribute(Tears.attributeIsCollecting)
            if (p.interfaceManager.singleTab?.id==4) p.interfaceManager.closeSingleTab()
            p.interfaceManager.restoreTabs()
            removeItem(p,4704,Container.EQUIPMENT)
            if (full) {
                p.go(3251,9516,2)
                if (p.take(8870)) {
                    to(p,60)
                    later(3) { if (p.isActive) scene(p) {
                        say("The last drop rolls along the mark. Zanik sneezes.")
                        npc(4339,"I remember the wheel. Sigmund means to drown the mines! Meet me back in the cellar.")
                    } }
                }
            }
        }
        later(1) { check() }
    }
    private fun farm(on: Hooks) {
        on.obj(15704,opt="search") { p,o ->
            if (at(p) !in 60..70 || o.location.y !in 3279..3280 || mate(p)==null) false
            else scene(p) {
                npc(4340,"The man at the hatch counts people. What doesn't he count?")
                if (ask("What's your idea?", "Let's wait.")!=1) return@scene
                npc(4340,"Deliver one crate. I'll curl up inside.")
                if (ask("Climb in.", "Too risky.")!=1) return@scene
                when {
                    p.owns(8871) -> say("Retrieve the packed crate first.")
                    !free(p) -> say("You'll need both hands.")
                    p.room() -> {
                        part(p)
                        p.give(8871)
                        to(p,70)
                        item(8871,"A muffled voice asks you to keep the lid uppermost.")
                    }
                }
            }
        }
        on.obj(15765,15753,opt="go-down") { p,_ ->
            when {
                at(p) in 80..90 -> climb(p,2023,5087,0)
                at(p)==70 -> when {
                    !suit.all(p::wearing) -> p.tell("Only uniformed members can deliver supplies.")
                    !p.take(8871) && !removeItem(p,8871,Container.EQUIPMENT) -> p.tell("Bring the crate with your scout.")
                    else -> {
                        climb(p,2023,5087,0)
                        later(4) { if (p.isActive && p.near(2023,5087,3)) {
                            join(p)
                            p.msg("Zanik slips out. Follow the noise west.")
                            ambush(p)
                        } }
                        true
                    }
                }
                getStage(p)>=100 -> climb(p,3239,9695,0)
                else -> false
            }
        }
        on.obj(15746,opt="climb-up") { p,_ ->
            if (p.near(2024,5087,4)) {
                p.getAttribute<Foe?>("lwq:foe")?.takeIf { it.id==4336 || it.id==4332 }?.end()
                part(p)
            }
            climb(p,3230,3285,0,true)
        }
        on.obj(15713,opt="smash") { p,_ ->
            if (at(p)==90) p.tell("The shaft is broken. Leave through the south tunnel.")
            else if (at(p)!=80) p.tell("Deal with the drill crew first.")
            else {
                to(p,90)
                p.tell("You drive a wedge into the gears. The shaft snaps. Take the south tunnel before the crew returns.")
            }
        }
        addScenery(15748,at(2030,5056),type=10)
        on.obj(15748,15763,15764,15750,opt="squeeze-through") { p,o ->
            when {
                o.location==at(2030,5056) && at(p)==90 -> scene(p) {
                    part(p)
                    p.go(3313,9612)
                    wait(3)
                    npc(2084,"The drill went quiet. Then we heard two pairs of boots. I've never been so happy to hear a human coming.")
                    npc(4339,"The council will want a report. May I borrow some paper? And a very long table?")
                    complete(p)
                }
                getStage(p)>=100 && o.location.x==3245 -> { p.go(3245,if (o.location.y==9649) 9662 else 9648); true }
                else -> false
            }
        }
        on.npc(2085,2086) { p,n ->
            if (getStage(p)<100) false else talk(p,n) {
                when (ask("What do you do here?", "Guide me to the mines.", "Take me to the water wheel tunnel.")) {
                    1 -> npc("I lead travellers around the traps. The arrows make poor signposts.")
                    2 -> p.go(3319,9616)
                    3 -> p.go(3245,9648)
                }
            }
        }
        val guide = object : NPC(4314,at(3245,9663)) {
            override fun isHidden(player: Player) = getStage(player)<100 || super.isHidden(player)
        }
        guide.isNeverWalks = true
        guide.init()
        on.npc(4314,opt="follow") { p,_ ->
            if (getStage(p)<100) false else { p.go(3313,9612); true }
        }
        on.npc(4314) { p,n ->
            if (getStage(p)<100) false else talk(p,n) {
                npc("Which junction?")
                when (ask("The mines.", "The castle cellar.", "I'll walk.")) {
                    1 -> p.go(3313,9612)
                    2 -> p.go(3232,9610)
                }
            }
        }
    }
    private fun ambush(p: Player) {
        if (!p.isActive || at(p)!=70 || !p.near(2011,5087,16) || mate(p)==null) return
        if (p.location.x>2003 || p.fighting()) { later(2) { ambush(p) }; return }
        fun wave(i: Int) {
            if (!p.isActive || !p.near(2000,5087,14) || at(p)!=70) return
            if (i<3) Foe(4336,at(2000,5087),p,hp=22,levels=18) {
                later(2) { wave(i+1) }
            }.begin()
            else {
                p.msg("Zanik fires. Sigmund shields himself from missiles. Use melee or magic!")
                Foe(4332,at(2000,5087),p,hp=50,levels=40,
                    weakTo={ style,_ -> style!=CombatStyle.RANGE }) {
                    to(p,80)
                    p.msg("Sigmund escapes. Smash the drill!")
                }.begin()
            }
        }
        wave(0)
    }
}
