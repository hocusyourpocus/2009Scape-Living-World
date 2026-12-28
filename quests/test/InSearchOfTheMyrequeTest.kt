package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.InSearchOfTheMyreque

object TInSearchOfTheMyreque : QuestTest(InSearchOfTheMyreque) {
    override suspend fun T.play() {
        val k = InSearchOfTheMyreque
        tele(3496, 3465)
        obj(5055, "Open"); if (oldHand) { wait(3); tele(3496, 3465) } else say(); stage(k, 0)
        walk(3502, 3474)
        talk(1577, 2, 2, 4); stage(k, 5)
        tele(3522, 3285)
        talk(1567); stage(k, 5)
        val steel = ids(1295, 1281, 1281, 1207, 1424, 1339)
        for (id in steel) give(id)
        give(960, 6); give(1539, 75); give(2347); give(995, 20)
        talk(1567, 2, 2, 3, 3); stage(k, 15)
        give(2958, 5)
        talk(1567, 1); stage(k, 20); has(960, 3)
        obj(6969, "Board"); say(1); wait(3); at(3500, 3380); has(995, 10)
        walk(3502, 3401); walk(3502, 3425)
        obj(5005, 3502, 3426, "Climb up"); wait(4); at(3502, 3427)
        for (y in 3428..3430) {
            obj(5002, 3502, y, "Repair"); wait(4); at(3502, y)
            if (y == 3428) { relog(); stage(k, 25); has(1539, 50) }
        }
        if (!oldHand) { hasNot(960); hasNot(1539) }; has(2347)
        obj(5005, 3502, 3431, "Climb down"); wait(4); at(3503, 3431)
        talk(1568, 1, 5, 5, 5); stage(k, 52); wait(3); at(3522, 3285)
        obj(6969, "Board ( Pay 10 )"); wait(3); at(3500, 3380); hasNot(995)
        walk(3502, 3401); walk(3502, 3425)
        obj(5005, 3502, 3426, "Climb up"); wait(4)
        obj(5002, 3502, 3430, "Walk-here"); wait(4); at(3502, 3430)
        obj(5005, 3502, 3431, "Climb down"); wait(4); at(3503, 3431)
        val answers = mapOf("fewest winters" to 2, "family rules" to 2, "commands" to 3,
            "woman fights" to 1, "scholar" to 4, "rows the boat" to 3)
        npc(1568); say(1, partial = true)
        repeat(3) {
            val lines = synchronized(msgs) { msgs.takeLast(25) }
            val prompt = lines.last { line -> answers.keys.any { it in line } }
            val answer = answers.entries.single { it.key in prompt }.value
            say(answer, partial = it < 2)
        }
        stage(k, 55)
        obj(30265, "Open"); wait(3); at(3500, 9812)
        walk(3491, 9824)
        obj(5050, "Squeeze-past"); wait(3); at(3505, 9832, 2)
        talk(1569, 5); talk(1569); stage(k, 65); has(1281, 2)
        for (id in 1570..1574) talk(id, 5)
        talk(1569); wait(5); stage(k, 80)
        for (id in steel) hasNot(id)
        ok(p.fighting(), "ambush started")
        obj(5046, 3505, 9831, "Enter"); wait(4); at(3491, 9824)
        ok(!p.fighting(), "hound cleared")
        obj(5046, 3492, 9823, "Enter"); wait(5); kill(); stage(k, 85)
        repeat(2) { take(1619) }; has(1619, 2)
        repeat(4) { take(532) }; has(532, 4)
        talk(1569, 3, 4); stage(k, 90)
        obj(5046, 3505, 9831, "Enter"); wait(3); at(3491, 9824)
        walk(3480, 9836); obj(5052, "Search"); wait(3); at(3480, 9837)
        obj(5054, "Climb-up"); wait(4); at(3496, 3465)
        walk(3502, 3474)
        val skills = ids(Skills.ATTACK, Skills.DEFENCE, Skills.STRENGTH, Skills.HITPOINTS, Skills.CRAFTING)
        val before = skills.associateWith { p.skills.getExperience(it) }
        val points = p.questRepository.points
        talk(1576); finished(k)
        said("Congratulations! Quest complete!")
        points(points, 2)
        for ((s, xp) in before) {
            val gain = p.skills.getExperience(s) - xp
            ok(gain == 600.0, "skill $s gained $gain")
        }
        obj(5055, "Open"); wait(4); at(3477, 9845)
        obj(5052, "Search"); wait(3); at(3480, 9836)
        walk(3491, 9824); walk(3500, 9812)
        obj(30261, "Open"); wait(3); at(3509, 3448)
        walk(3503, 3431); obj(5005, 3502, 3431, "Climb up"); wait(4)
        obj(5002, 3502, 3427, "Walk-here"); wait(4); at(3502, 3427)
        obj(5005, 3502, 3426, "Climb down"); wait(4); at(3502, 3425)
        walk(3502, 3401); walk(3500, 3380)
        obj(6970, "Board"); wait(3); at(3522, 3285)
    }
}
