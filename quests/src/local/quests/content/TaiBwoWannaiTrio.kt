package local.quests.content

import content.data.Quests
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills.*
import core.game.requirement.*
import local.quests.*

object TaiBwoWannaiTrio : LwQuest(Quests.TAI_BWO_WANNAI_TRIO, 2, 117) {
    override val key = "tbwt"
    override val start = "Find Timfraku upstairs in the north-west of Tai Bwo Wannai."
    override val requirements = listOf(QuestReq(QuestRequirements.POTION),
        SkillReq(AGILITY, 15), SkillReq(COOKING, 30), SkillReq(FISHING, 5))
    override val log = listOf(
        10 to "Timfraku wants his sons to know the village is safe.",
        90 to "All three brothers agreed to return. Tell Timfraku.",
        100 to "The family is together again."
    )
    private val sons = listOf("Tiadeche", "Tinsay", "Tamayu")
    private val food = listOf("rum with sliced banana", "seaweed in monkey skin", "marinated burnt jogre bones")
    override fun extra(p: Player) = when (at(p)) {
        10 -> listOfNotNull(
            if (has(p,"Tiadeche")) null else if (has(p,"catch")) "Bring Tiadeche a manual from Tinsay."
            else "Ask Lubufu south of Brimhaven about fishing. Tiadeche is on the north-east coast.",
            if (has(p,"Tinsay")) null else "Tinsay on Cairn Isle needs ${food[flag(p,"meal")]}.",
            if (has(p,"Tamayu")) null else "Find Tamayu by the mine south-east of the village. He needs a poisoned spear and four agility doses."
        )
        100 -> sons.filterNot { has(p,"gift$it") }.map { "Visit $it in the southern huts." }
        else -> emptyList()
    }
    private fun home(p: Player, name: String) {
        flag(p,name,1)
        if (sons.all { has(p,it) }) to(p,90)
    }
    override fun reward(r: Reward) {
        r.item(995,2000)
        r.text("Visit the brothers for training")
    }
    private suspend fun Talk.chief() {
        if (at(p) == 90) {
            npc("Three pairs of muddy feet on my clean floor. I could kiss every toe!")
            if (ask("Glad I could help.", "I'll come back later.") == 1 && (p.holds(995) || p.room())) complete(p)
        } else if (begun(p)) npc("I set four places every night. How many will I need tonight?")
        else if (checkStart(p)) {
            npc("Who's climbing my ladder?")
            when (ask("A trader.", "A lost traveller.", "Someone who follows the road.")) {
                1 -> npc("The stalls are south of here.")
                2 -> npc("Brimhaven lies north.")
                3 -> if (ask("Is this an inn?", "Can I rest here?", "I bring news from Trufitus.") == 3) {
                    me("The gods have answered him. Your people can come home.")
                    npc("So far I've got a roof, a table and three empty chairs.")
                    when (ask("Where is everyone?", "Who lives here?", "What's still to come?")) {
                        1 -> npc("Scattered all over the island.")
                        2 -> npc("My family, when I can get them under one roof.")
                    }
                    npc("My sons! Tiadeche fishes on the far north-east shore. Tamayu hunts near the mine. Tinsay tends the cairns on the western isle. Will you fetch them?")
                    if (ask("I'll find them.", "I can't stay.") == 1) {
                        to(p,10)
                        npc("Tell them their father saved them each a seat.")
                    }
                }
            }
        }
    }
    private suspend fun Talk.fisher() {
        when (flag(p,"lesson")) {
            0 -> {
                npc("Mind my lines! Walk round the other way.")
                if (ask("I'm staying here.", "Sorry, I'll move.") == 1) {
                    flag(p,"lesson",1)
                    npc("Stubborn. Good quality in a fisherman.")
                }
            }
            1 -> {
                if (ask("Tell me about yourself.", "How's the water?") != 1) return
                if (ask("Do you live here?", "Where's the pier?", "What's your trade?") != 3) return
                npc("I catch karambwan. Walking to the lake for bait gets harder every year.")
                if (ask("How far is it?", "How many years have you seen?") != 2) return
                npc("Enough to wear the path down a foot.")
                if (ask("Try a cart.", "Take a rest.", "Could I gather bait?") != 3) return
                npc("I still have two good legs!")
                if (ask("Give those legs a holiday.", "As you wish.") == 1) {
                    flag(p,"lesson",2)
                    npc("Net twenty raw karambwanji in the lake south of the village.")
                }
            }
            2 -> {
                var count = flag(p,"bait")
                while (count < 20 && p.take(3150)) count++
                flag(p,"bait",count)
                if (count == 20) flag(p,"lesson",3)
                npc("That's $count of the twenty. Keep the rest for your own line.")
            }
            3 -> {
                if (ask("Any bites?", "Need more bait?", "What gear catches karambwan?") != 3) return
                npc("A narrow pot with a fish inside. The octopus won't let go.")
                if (ask("Do they bite?", "Where does the catch go?") != 2) return
                npc("To market. One day I'll need a successor. Would you learn?")
                if (ask("Teach me!", "Perhaps later.") == 1 && p.room()) {
                    p.give(3157)
                    flag(p,"lesson",4)
                    npc("Load one raw karambwanji into the vessel. Try the eastern shore.")
                }
            }
            else -> {
                if (ask("How's business?", "Remind me about bait.", "I lost my vessel.") != 3)
                    return npc("One raw karambwanji per pot. That's my secret.")
                ask("It broke.", "A gull stole it.", "The tide took it.")
                if (p.holds(3157) || p.holds(3159)) return npc("There's one in your pack already.")
                if (p.room()) {
                    p.give(3157)
                    npc("Tie this one to your wrist.")
                }
            }
        }
    }
    private suspend fun Talk.hunt() {
        if (has(p,"Tamayu")) return npc("I'll skin a monkey for you if you bring the body.")
        if (!has(p,"met")) {
            flag(p,"met",1)
            return npc("I promised to bring down the Shaikahan. I can't go back with an empty spear.")
        }
        val seen = has(p,"seen")
        when (ask("What beast is this?", "What do you need?",
            if (seen) "Let me watch another hunt." else "How long will the hunt take?")) {
            1 -> return npc("A great cat. Its whiskers brush my shoulder before I hear it.")
            2 -> return npc("Four doses of agility potion and an iron or better spear tipped with karambwan poison.")
        }
        if (!seen) {
            npc("Judge for yourself. Would you like to watch?")
            if (ask("I'll come.", "Good luck.") != 1) return
        }
        say("You crouch behind a fallen palm. A spotted flank slips past, close enough to touch.")
        flag(p,"seen",1)
        if (flag(p,"doses") < 4) say("Tamayu lunges. The cat is already yards away.")
        else if (!has(p,"spear")) say("Tamayu draws blood, but the cat tears free and vanishes.")
        else {
            say("Tamayu matches the cat stride for stride. One thrust and the poison takes hold.")
            home(p,"Tamayu")
            return npc("Father shall have the first telling. You can correct the bits I exaggerate.")
        }
        npc("I need a poisoned spear and four doses of agility potion. I've got ${flag(p,"doses")} doses.")
    }
    private suspend fun Talk.priest() {
        if (has(p,"Tinsay")) return npc("I'll draw a pattern if you show me a fishing vessel.")
        if (!has(p,"asked")) {
            npc("The village statue needs mending. Will you fetch me three things for the work?")
            if (ask("What comes first?", "I'm busy.") != 1) return
            flag(p,"asked",1)
        }
        var i = flag(p,"meal")
        while (i < food.size && p.take(ids(3164,3168,3130)[i])) {
            flag(p,"meal",++i)
            if (i == 3) home(p,"Tinsay")
            npc(listOf("Ah! The banana takes the sting out.", "The wrapper is the best bit.",
                "That should keep me on my feet all day. I'll go home and mend the statue.")[i-1])
        }
        if (i < 3) npc("Next I need ${food[i]}. " + listOf("Slice it with a knife.",
            "Tamayu knows how to skin a monkey.", "Grind raw karambwanji, coat the charred bones and cook them.")[i])
    }
    private suspend fun Talk.gift(i: Int) {
        val name = "gift${sons[i]}"
        if (has(p,name)) return npc("Pull up a chair. Father always sets an extra place now.")
        if (i == 2 && !p.room()) return
        flag(p,name,1)
        when (i) {
            0 -> { rewardXP(p,FISHING,5000.0); npc("Watch the line. A twist means eight arms are pulling.") }
            1 -> { rewardXP(p,COOKING,5000.0); npc("Now for the trick of cooking karambwan all the way through.") }
            2 -> {
                rewardXP(p,ATTACK,2500.0)
                rewardXP(p,STRENGTH,2500.0)
                p.give(3175)
                npc("A rune spear for my hunting partner. Keep your weight on the front foot.")
            }
        }
    }
    override fun hooks(on: Hooks) = with(on) {
        // The cache wrappers have unpositioned children that break item-on-NPC movement.
        later(1) {
            core.game.world.repository.Repository.npcs.filterNotNull()
                .filter { it.id in 2483..2488 }.forEach { it.clear() }
        }
        place(1163,2912,3117)
        place(1165,2768,2980)
        place(1167,2845,3036)
        place(1166,2790,3055)
        place(1168,2800,3057)
        npc(1162) { p,n -> !done(p) && talk(p,n) { chief() } }
        npc(1171) { p,n -> begun(p) && talk(p,n) { fisher() } }
        npc(1167) { p,n -> begun(p) && talk(p,n) { hunt() } }
        npc(1165) { p,n -> begun(p) && talk(p,n) { priest() } }
        npc(1163) { p,n -> begun(p) && talk(p,n) {
            flag(p,"metFish",1)
            npc(when {
                has(p,"Tiadeche") -> "See you at the village!"
                has(p,"catch") -> "Tinsay can sketch a pattern from a second vessel. Bring me his manual."
                else -> "I can't go home until I catch a karambwan. Lubufu makes a clever trap. Can you bait one?"
            })
        } }
        useOnNpc(ids(3159,3161),ids(1163)) { p,a,n ->
            begun(p) && talk(p,n) {
                if (!has(p,"metFish")) npc("Let's introduce ourselves first.")
                else if (!has(p,"catch") && a.id == 3159) {
                    if (ask("Try my baited vessel?", "I'll keep it.") == 1 && p.swap(3159,3142)) {
                        flag(p,"catch",1)
                        npc("It's full! Keep the catch. Show Tinsay another pot and ask him to draw me a pattern.")
                    }
                } else if (a.id == 3161 && has(p,"catch") && !has(p,"Tiadeche") && p.take(3161)) {
                    home(p,"Tiadeche")
                    npc("Even the thickness of the clay is marked. I can make these at home!")
                } else npc("Hang on to that.")
            }
        }
        useOnNpc(ids(3157,3159),ids(1165)) { p,a,n ->
            begun(p) && talk(p,n) {
                if (!has(p,"Tinsay") || !has(p,"catch")) npc("Let's finish our work here first.")
                else if (!has(p,"Tiadeche") && !p.holds(3161) && p.swap(a.id,3161))
                    npc("One pattern for my brother. I'll keep the model here.")
            }
        }
        useOnNpc(ids(3164,3168,3130),ids(1165)) { p,_,n -> begun(p) && talk(p,n) { priest() } }
        useOnNpc(ids(3032,3034,3036,3038,3166,3171,3172,3173,3174,3175,3176),ids(1167)) { p,a,n ->
            begun(p) && talk(p,n) {
                when {
                    has(p,"Tamayu") && a.id == 3166 && p.room() && p.swap(3166,3167) -> {
                        p.give(3183)
                        npc("One clean hide. Don't forget the bones.")
                    }
                    has(p,"Tamayu") -> npc("The hunt is over.")
                    a.id == 3166 -> npc("After the hunt, friend.")
                    !has(p,"seen") -> npc("Watch me hunt first.")
                    a.id >= 3171 && !has(p,"spear") && p.take(a.id) -> {
                        flag(p,"spear",1)
                        npc("Careful with that point!")
                    }
                    a.id < 3100 && flag(p,"doses") < 4 && p.take(a.id) -> {
                        flag(p,"doses",flag(p,"doses") + (3040-a.id)/2)
                        npc("That makes ${flag(p,"doses")} doses.")
                    }
                    else -> npc("I have enough of those.")
                }
            }
        }
        ids(1164,1166,1168).forEachIndexed { i,id ->
            npc(id) { p,n -> done(p) && talk(p,n) { gift(i) } }
        }
        npc(1164,1168,opt="trade") { p,n ->
            if (!p.questRepository.isComplete(quest)) p.tell("The stall is closed.")
            else if (n.id == 1168) openNpcShop(p,1167) else false
        }
        npc(1177,1178,opt="fish") { p,_ ->
            if (flag(p,"lesson") != 4 || !p.holds(3159)) false
            else if (p.now(FISHING) < 65) p.tell("You need 65 Fishing to land a karambwan yourself.")
            else if (!p.room()) true
            else scene(p) {
                anim(1193,5)
                if (p.room() && p.swap(3159,3157)) {
                    p.give(3142)
                    rewardXP(p,FISHING,105.0)
                    p.msg("A karambwan clings to the bait.")
                }
            }
        }
        recipes(this)
    }
    private fun recipes(on: Hooks) = with(on) {
        fun mix(tool: Int, base: Int, result: Int, keep: Boolean = false) {
            useOnItem(tool,base) { p,_,_ ->
                if ((!begun(p) && base != 3157 && result !in 3171..3176) || !p.holdsAll(tool,base)) false
                else {
                    if (!keep) p.take(tool)
                    p.swap(base,result)
                    p.msg("You make ${getItemName(result)}.")
                    true
                }
            }
        }
        mix(946,1963,3162,true)
        mix(3162,431,3164)
        mix(3150,3157,3159)
        mix(233,3146,3152,true)
        for (i in 1..6) mix(3152,1237+2*i,3170+i)
        mix(401,3167,3168)
        mix(233,3150,3155,true)
        mix(3155,3127,3128)
        useOnItem(590,3125) { p,_,_ ->
            if (!begun(p)) false
            else if (p.now(FIREMAKING) < 30) p.tell("You need 30 Firemaking or a furnace.")
            else {
                val here = p.location
                if (p.take(3125)) {
                    p.msg("The bones smoulder on the ground.")
                    later(5) { drop(p,3127,here.x,here.y,here.z) }
                }
                true
            }
        }
        useOnObj(ids(3125),ids(4304,6189,11010,11666,12100,12809,18497,26814,30021,30510)) { p,_,_ ->
            begun(p) && p.swap(3125,3127)
        }
        useOnObj(ids(3142,3128),content.global.skill.cooking.CookingRewrite.COOKING_OBJs.distinct().toIntArray()) { p,a,_ ->
            if (!begun(p)) false
            else if (a.id == 3142 && has(p,"spear") && p.questRepository.isComplete(quest)) false
            else if (p.now(COOKING) < 30) p.tell("You need 30 Cooking.")
            else p.swap(a.id,if (a.id == 3142) 3146 else 3130)
        }
    }
}
