package local.quests.content

import content.data.Quests
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import local.quests.*

object InSearchOfTheMyreque : LwQuest(Quests.IN_SEARCH_OF_THE_MYREQUE, 2, 79) {
    override val key = "myreque"
    override val start = "A man called !!Vanstrom Klause?? has been asking for help at the !!Canifis tavern??."
    private val steel = mapOf(1295 to 1, 1281 to 2, 1207 to 1, 1424 to 1, 1339 to 1)
    private val order = "A longsword, two swords, a dagger, a mace and a warhammer, all steel."
    private fun armed(p: Player) = steel.all { (id, count) -> p.holds(id, count) }
    override val log = listOf(
        5 to "I promised Vanstrom a delivery for the Myreque. I'll show !!Cyreg Paddlehorn?? in eastern Mort'ton the weapons.",
        10 to "Cyreg knows the way. I must convince him that silence could cost his friends their lives.",
        15 to "Cyreg needs three planks for his boat. I need five charges in my druid pouch.",
        20 to "I can board the boat for ten coins. I'll pack a hammer, three planks and 75 steel nails.",
        25 to "North of the landing I must climb a tree, mend the bridge and find the sentry.",
        52 to "The sentry wants proof I know the Myreque. Cyreg knows their history. Each new trip costs ten coins.",
        55 to "Curpile unlocked the wooden doors in the hill to the north.",
        60 to "I should look behind the stalagmite on the east side of the tunnel and speak to !!Veliaf??.",
        65 to "Veliaf wants me to meet everyone before I hand him the weapons.",
        80 to "Vanstrom followed me! Sani and Harold are dead. I must kill the skeleton hellhound in the hideout.",
        85 to "The hound is dead. I'll ask Veliaf for a way back to Canifis.",
        90 to "Outside the hideout, I should search the wall at the north end of the tunnel.",
        95 to "A ladder at the far end leads up to the village.",
        97 to "I'll look for Vanstrom in his old seat at the tavern.",
        100 to "A stranger sits there now. I helped the survivors and found a shortcut to Mort'ton."
    )
    override fun extra(p: Player) = buildList {
        if (at(p) in 5..65) steel.forEach { (id, count) ->
            if (!p.holds(id, count)) add("Pack $count x ${getItemName(id)}")
        }
        if (at(p) == 65) members.forEach { (id, info) ->
            if (!has(p, "met$id")) add("Meet ${info.first}.")
        }
    }

    override fun reward(r: Reward) {
        r.icon(1295)
        for (s in ids(Skills.ATTACK, Skills.DEFENCE, Skills.STRENGTH, Skills.HITPOINTS, Skills.CRAFTING)) r.xp(s, 600)
        r.text("Shortcut to Mort'ton")
    }

    private fun access(p: Player) = p.questRepository.isComplete(quest)
    private fun sync(p: Player) {
        setVarp(p, 387, if (done(p)) 101 else at(p))
        setVarbit(p, 396, if (at(p) >= 85) 1 else 0)
        for (i in 1..3) setVarbit(p, 175 + i, if (flag(p, "bridge") >= i || access(p)) 1 else 0)
    }
    override fun onStage(p: Player, stage: Int) = sync(p)
    override fun onLogin(p: Player) { later(3) { if (p.isActive) { sync(p); fight(p) } } }

    override fun hooks(on: Hooks) {
        place(1567, 3521, 3284)
        place(1568, 3507, 3437)
        for (z in listOf(0, 2)) {
            place(1569, 3506, 9838, z)
            place(1572, 3512, 9834, z)
            place(1573, 3513, 9838, z)
            place(1574, 3512, 9842, z)
        }
        place(1570, 3508, 9837, 2)
        place(1571, 3504, 9837, 2)
        on.npc(2020, 1577, 1576) { p, n -> tavern(p, n) }
        on.npc(1567) { p, n -> cyreg(p, n) }
        on.npc(1568) { p, n -> guard(p, n) }
        on.npc(1569) { p, n -> veliaf(p, n) }
        on.npc(1570, 1571, 1572, 1573, 1574) { p, n -> meet(p, n) }
        on.obj(6969, opt = "board") { p, _ -> boat(p, true) }
        on.obj(6969, opt = "board ( pay 10 )") { p, _ -> boat(p, false) }
        on.obj(6970, opt = "board") { p, _ ->
            if (at(p) < 20 && !access(p)) p.tell("The boat is tied up.")
            else { p.go(3522, 3285); true }
        }
        bridge(on)
        tunnels(on)
    }

    // Remove the topic just discussed, retaining the order of the others.
    private suspend fun Talk.topics(vararg pairs: Pair<String, String>, end: String = "I'll be on my way.", act: (Int) -> Unit = {}) {
        var last = -1
        while (true) {
            val rows = pairs.indices.filter { it != last }
            val pick = ask(*rows.map { pairs[it].first }.toTypedArray(), end)
            last = rows.getOrNull(pick - 1) ?: return
            act(last)
            npc(pairs[last].second)
        }
    }

    private fun tavern(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            0 -> {
                npc("See those six empty hooks above the hearth? I keep thinking of six friends who'll be fighting barehanded tonight.")
                val why = "What's put them in danger?"
                val busy = "I've got my own troubles."
                val bye = "Enjoy your drink."
                when (ask("Who are these friends?", why, busy, bye)) {
                    1 -> {
                        npc("The Myreque. They hunt the things that hunt us.")
                        if (ask(why, busy, bye) != 1) return@talk
                    }
                    2 -> Unit
                    else -> return@talk
                }
                npc("The vampyres have cut off their supplies. I could get them steel if I knew where to send it.")
                if (ask(busy, "Let me make the delivery.", bye) != 2 || !checkStart(p)) return@talk
                val tasks = listOf("What's the job?", "Which weapons?", "Where do I take them?")
                val hints = listOf("Buy the steel and put it in their hands.", order, "Try Cyreg on the east bank at Mort'ton.")
                var last = -1
                while (true) {
                    val rows = tasks.indices.filter { it != last }
                    val pick = ask(*rows.map { tasks[it] }.toTypedArray(), "Count me in.", "I've changed my mind.")
                    if (pick > rows.size + 1) return@talk
                    if (pick > rows.size) break
                    last = rows[pick - 1]
                    npc(hints[last])
                }
                to(p, 5)
                npc("$order Show them to Cyreg Paddlehorn by the boat east of Mort'ton. He's very fond of those six.")
            }
            in 1..79 -> npc("$order Has Cyreg shown you the way yet?")
            in 80..96 -> me("I should see this through with Veliaf first.")
            97 -> {
                me("Where's the man who sat here? Fine coat, never touched his beer?")
                npc("He left his money under the mug. Funny thing, the coins were warm and the fire's been out all day.")
                me("Then he's gone. At least four people lived to see him leave.")
                complete(p)
            }
            else -> npc("Still looking for that fellow? I've kept his seat warm.")
        }
    }

    private fun cyreg(p: Player, n: NPC) = talk(p, n) {
        if (at(p) == 0 && !access(p)) { npc("She's taking on water faster than I can bail."); return@talk }
        if (at(p) >= 20 || at(p) == 0) {
            topics("Which way from the boat?" to "Head north. Climb the tree beside the broken span.",
                "Who am I supplying?" to "Veliaf Hurtz leads. Sani Piliu is the only woman. Ivan Strom is youngest. Polmafi Ferdygris was a scholar. Harold and Radigad keep watch.",
                "Who owns this country?" to "The Drakan family. Even the river pays them a toll.",
                "How did you get this job?" to "Inherited the boat. The leak came free.")
            return@talk
        }
        if (!armed(p)) { npc("A delivery? Let's see all six pieces first. $order"); return@talk }
        if (at(p) < 15) {
            to(p, 10)
            npc("Nobody gets a name or a landing out of me.")
            val help = "I only want to help."
            val leave = "I'll leave you to it."
            val rounds = listOf(
                listOf("Please tell me.", "They'll die for want of steel.", "Could I pay you?", help, leave),
                listOf("Give me directions.", "Can they conjure up steel too?", "Name your price.", help, leave),
                listOf("What have they done?", "What would we lose?", "Their deaths will be on your conscience.", help, leave),
                listOf("Some would call them heroes.", "Who's this Drakan family?", "How can you be so heartless?", "Have you given up on them?", leave)
            )
            val replies = listOf("They've got a knack for surviving.", "They've made enemies enough to sink this boat.",
                "Let the Drakans deal with the outlaws. What do I care?", "I care enough to be afraid. All right, I'll risk it.")
            val objections = listOf(
                listOf("I gave my word.", "", "Keep your purse.", "That's what the last spy said."),
                listOf("Still no.", "", "Gold won't buy a secret.", "So did the last spy."),
                listOf("They fight the tithe collectors.", "Our only hope of freedom.", "", "Then go home."),
                listOf("Some would call them bandits.", "The Drakans rule Morytania.", "", "I have a family too.")
            )
            for (i in rounds.indices) {
                var omitted = -1
                while (true) {
                    val rows = rounds[i].indices.filter { it != omitted }
                    val pick = rows[ask(*rows.map { rounds[i][it] }.toTypedArray()) - 1]
                    if (pick == 4) return@talk
                    val reply = objections[i][pick]
                    if (reply.isEmpty()) break
                    npc(reply)
                    omitted = pick
                }
                npc(replies[i])
            }
            to(p, 15)
        }
        if (!p.holds(2958, 5)) { npc("Show me a druid pouch with five charges. Ghasts wait in the reeds."); return@talk }
        if (!p.holds(960, 3)) { npc("Three planks will patch the hull."); return@talk }
        if (ask("Hand over three planks.", "I'll keep my wood.") == 1 && p.take(960, 3)) {
            to(p, 20)
            npc("That'll hold. Bring another three, a hammer and 75 steel nails for the bridge. Ten coins for the ride.")
            npc("I'm Cyreg Paddlehorn, if asked. Veliaf Hurtz commands. Ivan Strom is youngest, Sani Piliu the only woman, Polmafi Ferdygris a former scholar. All of us fear the Drakans.")
        }
    }

    private fun boat(p: Player, confirm: Boolean): Boolean {
        if (at(p) < 20 && !access(p)) return p.tell("Cyreg has tied the boat fast.")
        if (at(p) == 20 && !access(p) && (!p.holds(960, 3) || !p.holds(1539, 75) || !p.holds(2347) || !p.holds(2958, 5)))
            return p.tell("Bring three planks, 75 steel nails, a hammer and five pouch charges.")
        fun sail() {
            if (!p.take(995, 10)) { p.msg("The fare is ten coins."); return }
            if (at(p) == 20) to(p, 25)
            p.go(3500, 3380)
        }
        if (confirm) return scene(p) { if (ask("Pay ten coins for passage.", "Stay ashore.") == 1) sail() }
        sail()
        return true
    }

    private fun bridge(on: Hooks) {
        on.reach(5005) { p, o ->
            if (p.location.y in 3427..3430 && p.location.x == 3502) p.location
            else if (o.location.y == 3426) at(3502, 3425) else at(3503, 3431)
        }
        on.obj(5005, opt = "climb up") { p, o ->
            if (p.now(Skills.AGILITY) < 25) p.tell("You need 25 Agility to climb here.")
            else if (o.location.y == 3426 && p.near(3502, 3425, 0)) climb(p, 3502, 3427, 0, true)
            else if (o.location.y == 3431 && p.near(3503, 3431, 0) && (access(p) || flag(p, "bridge") == 3)) climb(p, 3502, 3430, 0, true)
            else p.tell("There is no secure foothold here.")
        }
        on.obj(5005, opt = "climb down") { p, o ->
            if (o.location.y == 3426 && p.near(3502, 3427, 0)) climb(p, 3502, 3425, 0)
            else if (o.location.y == 3431 && p.near(3502, 3430, 0) && (access(p) || flag(p, "bridge") == 3)) climb(p, 3503, 3431, 0)
            else p.tell("Stand on the last sound board beside the tree.")
        }
        on.reach(5002) { p, _ -> p.location }
        on.obj(5002, opt = "walk-here|repair") { p, o ->
            val i = o.location.y - 3427
            val fixed = if (access(p)) 3 else flag(p, "bridge")
            when {
                p.location.x != 3502 || p.location.y !in 3427..3430 -> p.tell("Climb the tree first.")
                i <= fixed -> hop(p, 3502, o.location.y, 819)
                i != fixed + 1 || at(p) < 25 -> p.tell("Start at the southern end.")
                !p.holdsAll(2347, 960) || !p.holds(1539, 25) -> p.tell("Each gap needs a plank, a hammer and 25 steel nails.")
                else -> {
                    p.take(960); p.take(1539, 25)
                    flag(p, "bridge", i)
                    sync(p)
                    animate(p, 898)
                    p.lock(2)
                    later(2) { if (p.isActive) p.go(3502, o.location.y) }
                    true
                }
            }
        }
    }

    private fun guard(p: Player, n: NPC) = talk(p, n) {
        if (at(p) >= 55) { npc("Through the doors up the hill, friend."); return@talk }
        if (at(p) < 25 || flag(p, "bridge") < 3 && !access(p)) { npc("Back across the bridge with you."); return@talk }
        if (ask("I've brought arms for the Myreque.", "Mind your business.", "No particular reason.", "I'm lost. Which way out?", "I'll go.") != 1) return@talk
        if (!armed(p)) { npc("I count fewer than six. Come back with the rest."); return@talk }
        to(p, 52)
        val names = listOf("Sani Piliu", "Ivan Strom", "Veliaf Hurtz", "Radigad Ponfit")
        val questions = listOf(
            Triple("Who has seen the fewest winters?", names, 2),
            Triple("Which family rules this land?", listOf("Drunken", "Drakan", "Draynor", "Praymore"), 2),
            Triple("Who commands our company here?", names, 3),
            Triple("Which woman fights in our company?", names, 1),
            Triple("Who was a scholar before the war?", names.take(3) + "Polmafi Ferdygris", 4),
            Triple("Name the man who rows the boat.", listOf("Cyreg Padlehorn", "Cyrek Paddlehorn", "Cyreg Paddlehorn", "Cyril Paddlehorn"), 3)
        )
        var score = 0
        for ((question, choices, answer) in questions.shuffled().take(3)) {
            npc(question)
            if (ask(*choices.toTypedArray(), "Pass.") == answer) score++
        }
        if (score == 3) {
            to(p, 55)
            npc("I'll draw the bolt. North up the hill, then look for a gap behind a stalagmite.")
        } else {
            p.go(3522, 3285)
            say("Only $score right. A blow catches you behind the ear. You wake beside Cyreg's boat.")
        }
    }

    private fun tunnels(on: Hooks) {
        on.obj(30265, opt = "open") { p, _ ->
            if (at(p) < 55 && !access(p)) p.tell("A bolt holds the doors shut.")
            else {
                if (at(p) == 55) to(p, 60)
                p.go(3500, 9812)
                true
            }
        }
        on.obj(30261, 30262, opt = "open") { p, _ -> p.go(3509, 3448); true }
        on.obj(5050, opt = "look") { p, _ -> p.tell("Boot marks lead round the stone into a narrow cleft.") }
        on.reach(5050) { _, _ -> at(3491, 9824) }
        on.obj(5050, opt = "squeeze-past") { p, _ -> enter(p) }
        // The stalagmite blocks the tile immediately in front of this entrance.
        // Other caves share the id. Keep any existing approach for those.
        val previous = InteractionListeners.getOverride(IntType.SCENERY.ordinal, 5046)
        on.reach(5046) { p, o ->
            val l = o.location
            if (l == at(3492, 9823)) at(3491, 9824)
            else previous?.invoke(p, o) ?: when (l.x) {
                3459, 3480 -> l.transform(1, 0, 0)
                3467, 3476, 3478 -> l.transform(-1, 0, 0)
                else -> l.transform(0, 1, 0)
            }
        }
        on.obj(5046, opt = "enter") { p, o ->
            when {
                o.location.x == 3492 && o.location.y == 9823 -> enter(p)
                o.location.x == 3505 && o.location.y == 9831 -> {
                    p.getAttribute<Foe?>("lwq:foe")?.takeIf { it.id == 1575 }?.end()
                    p.go(3491, 9824)
                    true
                }
                else -> false
            }
        }
        on.obj(5052, opt = "search") { p, _ ->
            if (at(p) < 90 && !access(p) && p.location.y < 9837) p.tell("You find only damp mortar.")
            else {
                if (at(p) == 90 && p.location.y < 9837) to(p, 95)
                p.go(3480, if (p.location.y < 9837) 9837 else 9836)
                true
            }
        }
        on.obj(5054, opt = "climb-up") { p, _ ->
            if (at(p) == 95) to(p, 97)
            climb(p, 3496, 3465, 0, true)
        }
        on.obj(5055, opt = "open") { p, _ ->
            if (at(p) >= 97 || access(p)) climb(p, 3477, 9845, 0)
            else p.tell("A catch holds it shut from below.")
        }
    }

    private fun enter(p: Player): Boolean {
        if (at(p) < 60 && !access(p)) return p.tell("The gap is guarded.")
        p.go(3505, 9832, if (at(p) in 60..65) 2 else 0)
        later(3) { if (p.isActive && p.near(3506, 9835, 6)) fight(p) }
        return true
    }

    private val members = mapOf(
        1570 to ("Sani Piliu" to "Sani. Put the bundle down gently. I spent half the night getting Ivan to sleep."),
        1571 to ("Harold Evans" to "Harold Evans. Leave the longest blade for me. My reach is about all I have left."),
        1572 to ("Radigad Ponfit" to "Radigad. See that notch in the door? That's where I rest my crossbow on watch."),
        1573 to ("Polmafi Ferdygris" to "Polmafi Ferdygris. I once catalogued books. These days I count bolts and bandages."),
        1574 to ("Ivan Strom" to "I'm Ivan Strom. They think I'm asleep. Would you like me to bless those blades?")
    )
    private fun meet(p: Player, n: NPC) = talk(p, n) {
        if (at(p) < 65) { npc("Veliaf speaks for us."); return@talk }
        if (at(p) >= 80) { npc("We shall have to leave the lamps burning for two tonight."); return@talk }
        val info = members.getValue(n.id)
        flag(p, "met${n.id}", 1)
        npc(info.second)
        val duty = when (n.id) {
            1570 -> "I dress the wounds. Harold undoes my work every other day."
            1571 -> "I'm the first through the door and the last to leave."
            1572 -> "I take the late watch. The rats know me by name."
            1573 -> "I keep the maps up to date. The river keeps moving."
            else -> "I tend to the living and say the last rites for the dead."
        }
        topics("What do you do here?" to duty,
            "What holds the company together?" to "We take turns being brave. Tonight it's my turn.",
            if (n.id == 1572) "What will you do after the war?" to "Sleep through the night."
            else "How fares Morytania?" to "The Drakans bleed another village dry every month.",
            if (n.id == 1570) "Is this your headquarters?" to "It's a stopping place. We have to keep moving."
            else "Any news from outside?" to "Someone heard oars after dark. I hope that was you.")
    }

    private fun veliaf(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            60 -> {
                to(p, 65)
                npc("I'm Veliaf. Before we share out that steel, learn the names of the five people who'll carry it with me.")
                topics("Are you in command?" to "Of this little company, yes.",
                    "Who gives the orders?" to "Each band makes its own decisions if the runners fail.",
                    "How bad is it outside?" to "The blood tithes took the last family on my street.",
                    "What's the next move?" to "We need a safer roof before winter.")
            }
            65 -> {
                if (!members.keys.all { has(p, "met$it") }) { npc("There are still hands you haven't shaken."); return@talk }
                if (!armed(p)) { npc("We'll need the whole consignment. $order"); return@talk }
                me("Six weapons, as promised. Vanstrom Klause sends his regards.")
                npc("Vanstrom? Shut the door!")
                say("Mist spills under the door. A familiar hand reaches out of it.")
                npc(1579, "I could have spent years looking for this door. You found it in a day.")
                say("Two knives whistle through the lamplight. Sani and Harold fall. A heap of bones stirs at their feet.")
                npc(1580, "There's a good hound. Fetch me the other four.")
                if (!armed(p)) return@talk
                steel.forEach { (id, count) -> p.take(id, count) }
                to(p, 80)
                p.go(3507, 9838)
                later(3) { if (p.isActive) fight(p) }
            }
            80 -> fight(p)
            in 85..99 -> {
                npc("Harold always said he wanted a blade long enough to keep death at arm's length. I should have listened.")
                topics("May I enlist?" to "Give us time to bury our own.",
                    "Where will you go?" to "Somewhere with two exits.",
                    "How can I reach Canifis?" to "Leave by the cave. Search the north wall of the tunnel. There's a ladder beyond.",
                    "Will you hunt Vanstrom?" to "For now, I'll settle for keeping Ivan alive.") {
                    if (it == 2) to(p, 90)
                }
            }
            else -> npc("Keep our trail quiet.")
        }
    }

    private fun fight(p: Player) {
        if (at(p) != 80 || p.fighting() || p.location.z != 0 || !p.near(3507, 9838, 9)) return
        val dog = Foe(1575, at(3506, 9835), p, hp = 55) { f ->
            if (at(p) == 80 && p.isActive) {
                to(p, 85)
                repeat(4) { drop(p, 532, f.location.x, f.location.y) }
                repeat(2) { drop(p, 1619, f.location.x, f.location.y) }
            }
        }
        dog.begin()
        for ((skill, value) in mapOf(Skills.ATTACK to 70, Skills.STRENGTH to 110, Skills.DEFENCE to 100)) {
            dog.skills.setStaticLevel(skill, value)
            dog.skills.setLevel(skill, value)
        }
    }
}
