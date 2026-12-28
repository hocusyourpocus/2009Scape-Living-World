package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.FairytaleOne

object TFairytaleOne : QuestTest(FairytaleOne) {
    override suspend fun T.play() {
        val k = FairytaleOne
        tele(3077, 3255); talk(3299, 3); talk(3299, 2, 2); talk(3299, 1, 2); stage(k, 0); talk(3299, 2, 1, 1); stage(k, 10); talk(3299)
        tele(3056, 3308); talk(2323, 1); talk(2323, 1); talk(2323, 2, 4)
        tele(3226, 3312); talk(2333, 1); tele(3181, 3360); talk(2335, 1); relog(); stage(k, 10)
        tele(3229, 3454); talk(2341, 1); stage(k, 10); tele(3196, 3232); talk(2342, 1); stage(k, 20)
        tele(3077, 3255); talk(3299); stage(k, 30); talk(3299)
        tele(2388, 4469); talk(3303); stage(k, 30)
        tele(2447, 4429); talk(3306); talk(3304, 1, 3, 4, 2, 5); stage(k, 40)
        tele(2388, 4469); talk(3303); stage(k, 50); has(7411); item(7411, "Read"); say()
        item(7411, "Destroy"); try { say(1) } catch (e: Fail) {}; close(); p.inventory.remove(core.game.node.item.Item(7411)); talk(3303); has(7411)
        tele(2906, 3334, 2); talk(3308); stage(k, 60); hasNot(7411); talk(3308)
        tele(3001, 3266); talk(2713, 2); stage(k, 70); talk(2713)
        give(952); tele(3106, 3382); item(952, "Dig"); say(); has(7408)
        tele(3001, 3266); talk(2713); stage(k, 80); hasNot(7408); talk(2713, 2, 1); talk(2713, 2, 2)
        relog(); stage(k, 80)
        if (!oldHand) { tele(2400, 4379); obj(11999, 2399, 4379, "Squeeze-through"); say(); at(2400, 4379, d = 1) }
        tele(3441, 9739, 1); npc(1051); say(); give(552); equip(552); talk(1051); stage(k, 80)
        val need = (0..2).map { intArrayOf(239, 2974, 2972, 2970, 1462, 261, 259, 243, 247, 3138, 1633, 3000, 6034, 1532, 534, 1617, 5001, 403, 407, 973, 25, 223, 3379, 1987, 1619, 3125, 2162, 231, 2120)[k.flag(p, "want$it") - 1] }
        ok(need.toSet().size == 3, "three different offerings"); for (i in need) give(i)
        talk(1051); stage(k, 80); give(5329); talk(1051); stage(k, 90); has(7409); hasNot(5329); for (i in need) hasNot(i)
        tele(2400, 4379); if (!oldHand) { obj(11999, 2399, 4379, "Squeeze-through"); say() }; talk(3318); if (!oldHand) at(2400, 4379, d = 2)
        obj(11999, 2399, 4379, "Squeeze-through"); wait(2); at(2396, 4379)
        tele(2376, 4386); until("the Tanglefoot appears") { p.fighting() }
        equip(7409); kill(); stage(k, 95); has(7410)
        p.inventory.remove(core.game.node.item.Item(7410)); wait(4); has(7410)
        relog(); stage(k, 95); at(2401, 4379)
        tele(2388, 4469); talk(3303)
        val a = p.skills.getExperience(Skills.FARMING); val before = p.questRepository.points
        tele(2447, 4429); talk(3304); finished(k); points(before, 2); hasNot(7410); ok(p.skills.getExperience(Skills.FARMING) - a == 3500.0, "3500 Farming XP")
        talk(3304, 5); tele(3077, 3255); talk(3299)
    }
}
