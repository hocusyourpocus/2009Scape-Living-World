package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.content.EadgarsRuse

object TEadgarsRuse : QuestTest(EadgarsRuse) {
    override suspend fun T.play() {
        val k = EadgarsRuse
        tele(2898, 3429, 1); talk(454, 2); talk(454, 1, 2); stage(k, 0); talk(454, 1, 1); stage(k, 10); talk(454)
        tele(2845, 10055, 1); talk(1151); stage(k, 10)
        tele(2891, 3671); obj(3759, "Enter"); wait(3); at(2893, 10074, d = 2)
        give(1511); talk(1113, 3, 1); has(2003); hasNot(1511); talk(1113, 2); stage(k, 10); talk(1113, 1); stage(k, 20)
        tele(2845, 10055, 1); talk(1151); stage(k, 30); talk(1151)
        tele(2892, 10084); talk(1113); stage(k, 40); talk(1113)
        tele(2611, 3284); talk(1216, 1); talk(1216, 2); talk(1216, 3)
        give(2015); give(2116)
        walk(2610, 3287)
        use(2015, 4043, 2611, 3287); say(); has(2015); use(2116, 4043, 2611, 3287); say(); has(2116)
        mix(2116, 2015); has(3270); hasNot(2015); hasNot(2116)
        use(3270, 4043, 2611, 3287); say(); has(3266); hasNot(3270)
        tele(2892, 10084); talk(1113, 1, 2, 3, 4, 5); stage(k, 50); talk(1113, 5)
        relog(); stage(k, 50)
        tele(2829, 10098); obj(3821, 2828, 10096, "Search"); say(); use(3266, 3821, 2828, 10096); say(); hasNot(3266)
        obj(3821, 2828, 10096, "Search"); say()
        tele(2892, 10084); talk(1113, 5); stage(k, 50)
        tele(2898, 3429, 1); talk(454, 1)
        tele(2912, 3420); obj(28761, "Search"); say(); talk(1213, 1); hasNot(3267); talk(1213, 3); has(3267); talk(1213)
        give(1947, 10); give(2138, 5)
        tele(2892, 10084); talk(1113, 5); stage(k, 50); give(1511); talk(1113); stage(k, 60); hasNot(3267); hasNot(1947); hasNot(2138); hasNot(1511); talk(1113)
        obj(32738, "Exit"); wait(3); at(2892, 3671, d = 2)
        npc(1214, "Pick"); wait(1); has(3262)
        give(99); give(233); mix(3262, 99); say(); hasNot(3265); mix(3262, 233); say(); has(3262)
        give(590); give(1511); walk(2888, 3670); val x = p.location.x; mix(590, 1511); until("fire lit") { core.game.world.map.RegionManager.getObject(0, x, 3670) != null }; wait(2)
        use(3262, core.game.world.map.RegionManager.getObject(0, x, 3670)!!.id, x, 3670); wait(1); has(3263)
        mix(3263, 99); say(); mix(3263, 233); has(3264); mix(3264, 99); has(3265); hasNot(99)
        tele(2892, 10084); talk(1113); stage(k, 70); hasNot(3265); talk(1113)
        tele(2829, 10098); obj(3821, 2828, 10096, "Search"); say(); has(3266)
        item(3266, "Drop"); say(); hasNot(3266)
        tele(2892, 10084); talk(1113); stage(k, 80); has(3268); talk(1113)
        tele(2845, 10055, 1); talk(1151, 2); stage(k, 90); has(2146); hasNot(3268); talk(1151, 1)
        tele(2853, 10050, 1); obj(3816, 2852, 10049, "Open"); wait(1); obj(3817, 2852, 10049, "Search"); say(); has(3269)
        obj(3817, 2852, 10049, "Search"); say()
        obj(3789, 2852, 10061, "Climb-down"); wait(4)
        var tries = 0; var caught = 0
        suspend fun raid() {
            val want = p.inventory.getAmount(3261) + 1
            for (n in 1..60) {
                tries++
                if (p.location.y < 10085) { obj(3810, 2869, 10085, "Open"); wait(2) }
                if (core.game.world.map.RegionManager.getObject(0, 2861, 10092)?.id == 3776) { obj(3776, 2861, 10092, "Open"); wait(1) }
                p.settings.updateRunEnergy(-100.0); p.skills.heal(20)
                // Clicks the crate and keeps going until thrown out, like a determined player.
                try { obj(3822, 2856, 10074, "Search") } catch (e: Fail) {}
                for (i in 1..40) { wait(1); if (isTalking() || p.location.y < 10085 && p.location.x > 2865) break }
                try { if (isTalking()) say() } catch (e: Fail) {} // a second guard can cut the conversation short
                wait(1)
                if (p.inventory.getAmount(3261) >= want) return
                caught++
            }
        }
        raid(); has(3261); note("storeroom: $tries tries, caught $caught"); relog(); stage(k, 90)
        tele(2892, 10084); talk(1113)
        val a = p.skills.getExperience(Skills.HERBLORE); val before = p.questRepository.points
        tele(2898, 3429, 1); talk(454, 1); finished(k); hasNot(3261); points(before, 1)
        ok(p.skills.getExperience(Skills.HERBLORE) - a == 11000.0, "11000 Herblore XP")
        give(3261, 2); talk(454, 1); hasNot(3261); talk(454, 2); talk(454, 3)
        tele(2845, 10055, 1); talk(1151); tele(2892, 10084); talk(1113, 2)
    }
}
