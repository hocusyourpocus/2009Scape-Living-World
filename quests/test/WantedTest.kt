package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.Wanted

object TWanted : QuestTest(Wanted) {
    override suspend fun T.play() {
        val k = Wanted
        suspend fun castle() {
            walk(2966, 3338, 100)
            if (core.game.world.map.RegionManager.getObject(0, 2965, 3338, 11716) != null)
                obj(11716, 2965, 3338, "Open")
            obj(11729, 2954, 3338, "Climb-up"); wait(4)
            obj(11729, 2960, 3338, "Climb-up"); wait(4)
            note("Amik at ${findNpc(608).location} me ${p.location}"); npc(608)
        }
        suspend fun park() {
            close()
            obj(11731, 2960, 3339, "Climb-down"); wait(4)
            obj(11731, 2955, 3338, "Climb-down"); wait(4)
            walk(2966, 3349); walk(2996, 3372)
        }
        tele(2996, 3372)
        talk(2290, 1, 1, 1, 1)
        castle(); say(3); park()
        talk(2290, 1)
        castle(); say(3); park()
        give(563); give(4155); give(1775)
        talk(2290, 1, 2, 1); has(6635)
        hasNot(563); hasNot(4155); hasNot(1775)
        item(6635, "Destroy"); say(1); hasNot(6635)
        talk(2290, 1); has(6635)
        item(6635, "Scan"); say(); stage(k, 30)
        item(6635, "Contact"); say(1); stage(k, 35)
        tele(2885, 3397)
        obj(20987, "Climb-down"); wait(4)
        walk(2885, 9837); walk(2914, 9848); walk(2937, 9829)
        walk(2947, 9797); walk(2939, 9777); walk(2924, 9750)
        walk(2907, 9725); walk(2907, 9700)
        obj(31814, 2907, 9698, "Open"); walk(2892, 9680)
        talk(200); stage(k, 40)
        npc(178, "Attack")
        until("Daquarius surrenders", 300) { isTalking() }
        say(); stage(k, 45); talk(200); stage(k, 50)
        tele(3105, 3553); talk(2257)
        tele(3254, 3388)
        obj(24381, 3255, 3388, "Open")
        talk(2260, 1); stage(k, 55)
        give(1436, 19); talk(2260, 1); has(1436, 19); stage(k, 55)
        give(1436); talk(2260, 1); hasNot(1436); stage(k, 60)
        tele(3512, 3480); say(); stage(k, 61)
        suspend fun scan(id: Int) {
            item(6635, "Scan"); say(); has(id)
        }
        scan(4593)
        relog(); stage(k, 62); max()
        tele(3305, 3211); scan(1891)
        tele(2665, 3306); scan(1724)
        tele(2464, 3226); scan(4067)
        at(2966, 3349); ok(p.skills.lifepoints in 1..98, "survived flames")
        p.fullRestore()
        tele(2442, 3089); scan(2524)
        tele(3081, 3248); scan(7937); has(7937, 20); kill()
        tele(3253, 3398); npc(553, "Teleport"); say(); kill()
        has(6636); stage(k, 70)
        item(6636, "Drop"); hasNot(6636)
        item(6635, "Contact"); say(1); has(6636)
        val portal = listOf(2885 to 4850, 2889 to 4813, 2932 to 4854, 2933 to 4815)
            .minBy { (x, y) -> p.location.getDistance(local.quests.at(x, y)) }
        obj(2492, portal.first, portal.second, "Use"); wait(4); at(3253, 3401)
        val xp = p.skills.getExperience(Skills.SLAYER)
        val qp = p.questRepository.points
        tele(2996, 3372); castle(); say(); finished(k)
        hasNot(6636); has(7937, 20)
        ok(p.skills.getExperience(Skills.SLAYER) >= xp + 5000, "Slayer reward")
        ok(p.questRepository.points == qp + 1, "one quest point")
        wait(2); said("Novice")
        obj(11731, 2960, 3339, "Climb-down"); wait(4)
        obj(11731, 2955, 3338, "Climb-down"); wait(4)
        walk(2968, 3346)
        obj(11724, 2968, 3347, "Climb-up"); wait(4)
        obj(11734, 2984, 3337, "Climb-up"); wait(4)
        give(995, 1440); talk(605, 1, 1, 1); has(6615); hasNot(995)
    }
}
