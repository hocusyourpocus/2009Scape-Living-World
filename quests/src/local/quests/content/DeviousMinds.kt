package local.quests.content

import content.data.Quests
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.RegionManager
import local.quests.*

object DeviousMinds : LwQuest(Quests.DEVIOUS_MINDS, 1, 45) {
    override val key = "devious"
    override val start = "A !!monk?? waits outside !!Paterdomus??, on the west bank of the Salve. I must also have helped the !!Mage of Zamorak?? enter the Abyss."
    override val log = listOf(
        10 to "Use a !!mithril 2h sword?? on !!Doric's whetstone?? north of Falador. Fit a !!bow string?? to the slender blade and take the bow-sword to the monk.",
        20 to "Put the orb in an empty, sound !!large pouch??. Leave weapons and armour behind. Reach Entrana through the !!Law rift?? in the Abyss and use the pouch on the !!church altar??. The monk can replace a lost orb.",
        30 to "An assassin stole the relic! I should speak to the !!High Priest?? on Entrana.",
        40 to "I must look for the monk outside !!Paterdomus?? and search for clues.",
        50 to "The dead man was someone else. I should tell the !!High Priest?? on Entrana.",
        60 to "Report the theft to !!Sir Tiffy Cashien?? in Falador Park.",
        100 to "The Temple Knights are tracing the assassin. I gave them the design of the bow-sword."
    )

    private const val SWORD = 1315
    private const val STRING = 1777
    private const val BLADE = 6817
    private const val BOW = 6818
    private const val ORB = 6821
    private const val POUCH = 5512
    private const val SEALED = 6819

    private fun forms(p: Player) {
        setVarbit(p, 1467, when (at(p)) { in 0..30 -> 0; in 40..59 -> 1; else -> 2 })
        setVarbit(p, 1466, if (at(p) == 30) 2 else 0)
    }

    override fun onStage(p: Player, stage: Int) = forms(p)
    override fun onLogin(p: Player) { later(3) { if (p.isActive) forms(p) } }

    override fun reward(r: Reward) {
        r.icon(BOW)
        r.xp(Skills.SMITHING, 6500)
        r.xp(Skills.FLETCHING, 5000)
        r.xp(Skills.RUNECRAFTING, 5000)
    }

    override fun hooks(on: Hooks) {
        on.npc(3074, 3075) { p, n -> at(p) <= 20 && monk(p, n) }
        on.useOnNpc(ids(BOW), ids(3074, 3075)) { p, _, n -> at(p) == 10 && monk(p, n) }
        // V12.9 can resolve the wall tools over the wheel on this tile.
        val wheel = at(2953, 3451)
        if (RegionManager.getObject(0, 2953, 3451, 10641)?.id != 10641)
            SceneryBuilder.add(Scenery(10641, wheel, 10, 1))
        on.reach(10641) { _, _ -> at(2952, 3451) }
        on.useOnObj(ids(SWORD), ids(10641)) { p, _, o ->
            if (o.location != wheel) return@useOnObj false
            when {
                at(p) != 10 -> false
                p.now(Skills.SMITHING) < 65 -> p.tell("You need 65 Smithing to keep the blade true.")
                p.owns(BLADE) || p.owns(BOW) -> p.tell("You have already ground a blade.")
                else -> p.swap(SWORD, BLADE) && p.shows(BLADE, "You grind both edges evenly until the blade flexes under your thumb.")
            }
        }
        on.useOnItem(BLADE, STRING) { p, _, _ ->
            when {
                at(p) != 10 -> false
                p.now(Skills.FLETCHING) < 50 -> p.tell("You need 50 Fletching to brace the blade.")
                else -> combine(p, BLADE, STRING, BOW, "You slip the loops over the notches. The sword bends into a shallow arc.")
            }
        }
        on.item(BOW, opt = "wield") { p, _ -> p.think("I'd take my fingers off trying to draw this. I need a lesson first.") }
        on.useOnItem(ORB, 5513) { p, _, _ ->
            at(p) == 20 && p.tell("Light leaks through the seams. Have the Dark Mage repair the pouch first.")
        }
        on.useOnItem(ORB, POUCH) { p, _, _ ->
            val bag = p.pouchManager.pouches.getValue(POUCH)
            when {
                at(p) != 20 -> false
                p.level(Skills.RUNECRAFTING) < 50 -> p.tell("You need 50 Runecrafting to use a large pouch.")
                !bag.container.isEmpty -> p.tell("Empty the essence out first.")
                bag.currentCap < 9 -> p.tell("The pouch needs repairing first.")
                else -> combine(p, ORB, POUCH, SEALED, "The orb settles into the lining. A blue thread of light runs round the seam.")
            }
        }
        on.item(SEALED, opt = "fill|check") { p, _ -> p.tell("The glowing orb fills the pouch.") }
        on.item(SEALED, opt = "empty") { p, _ ->
            if (p.room() && p.swap(SEALED, POUCH)) {
                p.give(ORB)
                flag(p, "rift", 0)
            }
            true
        }
        on.npc(657, 2728, 2729, opt = "talk-to|take-boat") { p, _ ->
            at(p) == 20 && (p.holds(ORB) || p.holds(SEALED)) &&
                p.think("The brothers will see the light through my pack. I'd better use the Abyss.")
        }

        // Keep the server's equipment check, teleport and portal handling.
        on.obj(7135, opt = "exit-through") { p, _ ->
            if (at(p) == 20 && p.holds(ORB)) return@obj p.think("The orb needs a large pouch to survive the crossing.")
            if (at(p) == 20 && p.holds(SEALED) && ItemDefinition.canEnterEntrana(p))
                flag(p, "rift", 1)
            false
        }
        on.useOnObj(ids(SEALED), ids(10638, 409, 10639, 10640)) { p, _, o ->
            if (at(p) != 20 || o.location != at(2853, 3348)) false
            else if (!has(p, "rift")) p.tell("The orb is cold. I need to carry it through the Law rift in the Abyss.")
            else ceremony(p)
        }
        on.npc(216) { p, n ->
            when (at(p)) {
                30 -> talk(p, n) {
                    npc("Where did you get that light? Our wards let him straight through!")
                    me("A monk at Paterdomus sent it as a gift. I made that weapon for him too.")
                    npc("A beacon. You gave him a place to land inside the wards. Find your monk before he sheds his habit.")
                    to(p, 40)
                    me("I'll go back to the Salve.")
                }
                50 -> talk(p, n) {
                    me("I found a body. The man I met must have taken his robes.")
                    npc("Then we have another brother to mourn. The relic was one piece of a much older artefact. Someone may be collecting the pieces.")
                    to(p, 60)
                    npc("Tell Sir Tiffy Cashien in Falador Park. Tell him about the weapon too.")
                }
                else -> false
            }
        }
        on.npc(3076, 3077, opt = "search") { p, _ ->
            at(p) == 40 && scene(p) {
                say("A ring of grass has burnt to ash beneath the body. Powerful magic killed this man.")
                to(p, 50)
                me("He has both ears. The man who hired me was missing half of one. I'd better get back to the High Priest.")
            }
        }
        on.npc(2290) { p, n ->
            at(p) == 60 && talk(p, n) {
                if (ask("Report the theft on Entrana.", "I've come on other business.") == 2) {
                    openDialogue(p, n.id, n)
                    return@talk
                }
                me("An assassin stole part of an artefact from Entrana. I made his weapon and carried in his beacon.")
                npc("Splendid. You've saved us a fortnight working out how he got in. Now, could you draw that weapon?")
                say("You sketch the taper of the blade and mark the two string notches.")
                npc("We'll have the armoury try one. If he orders another, we'll know what to look for.")
                complete(p)
            }
        }
    }

    private fun combine(p: Player, a: Int, b: Int, result: Int, text: String): Boolean {
        if (!p.holdsAll(a, b) || !p.take(a)) return false
        if (!p.swap(b, result)) { p.give(a); return true }
        return p.shows(result, text)
    }

    private fun monk(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            0 -> {
                say("The monk cups a hand behind a badly nicked ear.")
                npc("Do you work mithril? Our brothers guard this pass. By the time an archer draws his sword, the enemy is on him.")
                me("Give him a sword he can shoot with.")
                npc("Precisely! Will you make a trial piece?")
                if (!checkStart(p)) return@talk
                if (getVarp(p, 492) < 4) {
                    npc("First finish your work with the Mage of Zamorak. I'll need someone who knows the Abyss.")
                    return@talk
                }
                if (ask("I'll make one.", "Find another smith.") != 1) return@talk
                to(p, 10)
                npc("Take a mithril two-handed sword to Doric's whetstone north of Falador. Grind it thin enough to bend, then fit a bow string.")
            }
            10 -> {
                npc("Is the weapon ready?")
                val topics = arrayOf("Will you show me how to use it?", "I need a little longer.")
                val choice = if (p.holds(BOW)) ask("Here, take the bow-sword.", *topics) else ask(*topics) + 1
                if (choice == 2) { npc("The design came from overseas. I'm still working out which hand goes where."); return@talk }
                if (choice == 3) { npc("Doric's wheel for the blade, a bow string for the tension. Be quick!"); return@talk }
                if (!p.swap(BOW, ORB)) return@talk
                to(p, 20)
                npc("One last kindness. I can't leave my post for the ceremony on Entrana. Put this gift on the church altar before the brothers see you.")
                delivery()
            }
            20 -> {
                if (!p.owns(ORB) && !p.owns(SEALED)) {
                    if (!p.room()) return@talk
                    p.give(ORB)
                    flag(p, "rift", 0)
                    npc("Take this spare. I had a pair made in case the first cracked.")
                }
                delivery()
            }
        }
    }

    private suspend fun Talk.delivery() {
        npc("Cushion the orb in an empty large essence pouch. Leave your arms and armour behind. Take the Law rift in the Abyss and leave through the portal.")
        me("The mage north of Edgeville is in the Wilderness. That's quite a risk for a surprise.")
        npc("The crossing will cost you the pouch too. I hope you'll think it worthwhile.")
    }

    private fun ceremony(p: Player) = scene(p) {
        say("Two monks approach, carrying a relic on a folded cloth. You ease the pouch onto the altar.")
        if (!p.take(SEALED)) return@scene
        to(p, 30)
        setVarbit(p, 1466, 1)
        item(6820, "The cloth slips. For an instant the gold catches the blue glow of the orb.")
        say("A figure steps out of the light. A bowstring snaps taut. The first monk falls. A flick of the same blade cuts down the second.")
        me("Those notches! That's my sword!")
        forms(p)
        say("The assassin snatches the relic and vanishes. The orb bursts, leaving a smoking circle where the pouch lay.")
    }
}
