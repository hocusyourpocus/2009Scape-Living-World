package lwqtest

import core.api.getVarbit
import core.game.node.entity.skill.Skills.*
import local.quests.*
import local.quests.content.ElementalWorkshopTwo

object TElementalWorkshopTwo : QuestTest(ElementalWorkshopTwo) {
    override suspend fun T.play() {
        val k = quest
        fun bit(id: Int, expected: Int) =
            ok(getVarbit(p, id) == expected, "varbit $id = $expected (got ${getVarbit(p, id)})")
        suspend fun stairs(id: Int, up: Boolean = false) {
            obj(id, if (up) "Climb-up" else "Climb-down")
            wait(4)
        }
        suspend fun pull(vararg levers: Int) { for (lever in levers) obj(lever, "Pull") }
        suspend fun turn(vararg valves: Int) { for (valve in valves) obj(valve, "Turn") }

        give(2887); give(2347); give(2893, 2)
        tele(3364, 3336)
        obj(17382, "Search"); has(9717)
        item(9717, "Read"); say(); has(9721)
        item(9721, "Read"); say(); stage(k, 3)
        tele(2710, 3494)
        obj(26114, "Open"); wait(5)
        stairs(3415)
        obj(3413, "Open"); bit(2641, 0); stage(k, 3)
        obj(18593, "Search"); has(9722)
        use(9722, 3413); hasNot(9722)
        stairs(3413); stage(k, 5)
        obj(18711, "Take-from"); say(1); has(9718)
        obj(18711, "Take-from"); say(2); has(9719)
        item(9718, "Read"); say()
        item(9719, "Read"); say()
        obj(18616, "Search"); has(9724)
        obj(18619, "Search"); has(9723)
        stairs(18610, true)
        val r = p.cell()!!
        val pipe = r.loc(1953, 5167, 3)
        walk(pipe.x, pipe.y)
        use(9723, 3414); bit(2650, 1)
        val medium = r.loc(1941, 5158, 3)
        obj(18617, medium.x, medium.y, "Search"); has(9725)
        obj(18641, "Open")
        button(262, 24); button(262, 21); bit(2646, 1)
        button(262, 21); bit(2646, 0)
        for (button in listOf(24, 23, 25, 20, 21, 22)) button(262, button)
        bit(2646, 8); bit(2647, 13); bit(2648, 4)
        close()
        val small = r.loc(1957, 5141, 3)
        obj(18618, small.x, small.y, "Search"); has(9726)
        stairs(18611)
        stairs(18598, true)
        use(2893, 3402); say(2); has(9720)
        stairs(3413)
        pull(18622)
        use(9720, 18636); bit(2644, 1)
        pull(18622)
        val pin = p.cell()!!.loc(1959, 5157, 2)
        use(9724, 18722); bit(2655, 3)
        obj(18722, "Take"); has(9724); bit(2655, 0)
        use(9726, 18722); bit(2655, 1)
        use(9725, 3429, pin.x, pin.y); bit(2656, 2)
        use(9724, 18721); bit(2658, 57)
        useNpc(2893, 4913); hasNot(2893); stage(k, 6)
        pull(18622, 18622, 18621, 18622, 18622, 18621, 18622, 18622)
        bit(2643, 2)
        pull(18620, 18640); bit(2643, 3)
        relog(); stage(k, 7)
        at(2720, 9892)
        stairs(3413); bit(2643, 3); bit(2658, 57)
        pull(18620, 18648)
        turn(18649, 18649); pull(18648); bit(2653, 3)
        turn(18646, 18647, 18646, 18647); bit(2653, 6)
        pull(18648); turn(18649, 18649); pull(18648)
        pull(18620, 18663, 18663, 18620)
        npc(4918, "Take-from"); has(9727)
        stairs(18597)
        obj(18698, "Open")
        use(9727, 18725); bit(2662, 1)
        val magic = p.now(MAGIC)
        obj(18690, "Operate"); bit(2662, 2)
        ok(p.now(MAGIC) == magic - 20, "extractor drained 20 Magic")
        obj(18725, "Take-from"); has(9728)
        obj(18698, "Open"); stairs(18599, true); stairs(18598, true)
        val points = p.questRepository.points
        val smith = p.skills.getExperience(SMITHING)
        val craft = p.skills.getExperience(CRAFTING)
        use(9728, 3402); finished(k); has(9733); hasNot(9728)
        ok(p.questRepository.points == points + 1, "one quest point")
        ok(p.skills.getExperience(SMITHING) >= smith + 7530, "smithing and quest XP")
        ok(p.skills.getExperience(CRAFTING) >= craft + 7500, "crafting XP")
    }
}
