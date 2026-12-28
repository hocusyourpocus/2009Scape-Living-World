package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.MeetingHistory

object TMeetingHistory : QuestTest(MeetingHistory) {
    override suspend fun T.play() {
        val k = MeetingHistory
        give(1277); equip(1277); give(995, 100)
        tele(2437, 3346); talk(2932, 2, 1); stage(k, 0); talk(2932, 2, 2, 2); stage(k, 10); has(13591); has(13569)
        item(13569, "Read"); say(); item(13591, "Feel"); say(); said("cold")
        tele(2590, 3370); item(13591, "Feel"); say(); said("steaming")
        item(13591, "Rub"); said("nothing with you"); at(2590, 3370)
        tele(2437, 3346); talk(2932, 1); hasNot(995); ok(!p.wearing(1277), "belongings banked"); has(13591)
        tele(2590, 3370); item(13591, "Rub"); wait(5); at(3288, 5282); hasNot(13569)
        suspend fun door(x: Int, y: Int) { if (core.game.world.map.RegionManager.getObject(0, x, y)?.id == 38124) { obj(38124, x, y, "Open"); wait(2) } }
        talk(8015); door(3290, 5284); talk(8018); talk(8016); talk(8004); stage(k, 20); npc(8017, "Interact"); say(1)
        obj(38144, 3271, 5280, "Pass"); say()
        item(13591, "Rub"); wait(5); at(2590, 3370)
        tele(2437, 3346); talk(2932); stage(k, 30)
        tele(2590, 3370); item(13591, "Rub"); say(1); wait(5); at(3288, 5282)
        suspend fun go(n: Int) { item(13591, "Rub"); say(n); wait(5); if (n == 1) { at(3288, 5282); door(3290, 5284) } else if (n == 2) { at(3352, 5218); door(3354, 5220) } }
        // Jack
        talk(8015); go(2); talk(8002, 1); talk(8002, 2, 2); talk(8002, 2, 1, 2, 3, 2, 3, 1, 1, 3); ok(k.flag(p, "jack") == 2, "Jack believes"); talk(8003, 2)
        obj(38152, 3349, 5212, "Inspect"); say(); said("dead")
        go(1); obj(38114, "Collect"); has(13580, 6); has(13579)
        val spots = listOf(Triple(38153, 3285, 5276) to 5, Triple(38155, 3281, 5276) to 4, Triple(38157, 3281, 5281) to 2, Triple(38159, 3281, 5286) to 1, Triple(38161, 3281, 5291) to 6, Triple(38163, 3285, 5291) to 3)
        for ((s, _) in spots) { obj(s.first, s.second, s.third, "Inspect"); say(); use(13580, s.first, s.second, s.third); wait(1) }
        hasNot(13580); relog(); stage(k, 30)
        for ((s, v) in spots) { use(13580 + v, s.first, s.second, s.third); wait(1) }
        has(13580, 6); go(2); obj(38152, 3349, 5212, "Inspect"); say(); said("heavy with fruit"); talk(8003, 2); talk(8002); ok(k.flag(p, "jack") == 4, "Jack's story heard"); talk(8002, 1)
        // Roger
        go(1); talk(8018); go(2); talk(8003, 1); go(1); clearInvExcept(13591)
        walk(3296, 5281); obj(38101, 3297, 5279, "Search"); say(1); obj(38101, 3297, 5279, "Search"); say(2); obj(38101, 3297, 5279, "Search"); say(3)
        obj(38106, 3293, 5277, "Search"); has(13570); mix(13587, 13572); has(13588)
        walk(3288, 5281); use(13570, 38026, 3284, 5280); has(13573); mix(13571, 13573); mix(13588, 13574); has(13575)
        useNpc(13575, 8016); say(); hasNot(13575); talk(8018); ok(k.flag(p, "roger") == 4, "Roger's story heard"); talk(8018, 2); talk(8016)
        // Laura
        go(2); talk(8005); go(1); obj(38105, 3297, 5277, "Search"); say(1); obj(38105, 3297, 5277, "Search"); say(2); mix(13578, 13577); has(13576)
        talk(8004); hasNot(13576); go(2); talk(8005); go(1); obj(38100, 3291, 5290, "Search"); say(); obj(38100, 3295, 5291, "Search"); has(13592)
        use(13592, 38126, 3302, 5291); hasNot(13592); go(2); stage(k, 30)
        walk(3370, 5222); obj(38124, 3370, 5224, "Open"); wait(1); p.inventory.remove(core.game.node.item.Item(13579)); take(13579, 3369, 5225); has(13579)
        use(13579, 38126, 3366, 5227); has(13592); talk(8005); stage(k, 40); talk(8006); talk(8009)
        go(3); at(2590, 3370); hasNot(13579)
        tele(2437, 3346); talk(2932); finished(k); has(13593)
        val a = p.skills.getExperience(Skills.CRAFTING); val b = p.skills.getExperience(Skills.MINING)
        item(13593, "Read"); button(134, 39); button(134, 2); close(); item(13593, "Read"); button(134, 39); button(134, 2); close()
        ok(p.skills.getExperience(Skills.CRAFTING) - a == 1000.0, "a skill can only be chosen once")
        item(13593, "Read"); button(134, 41); button(134, 2); close(); item(13593, "Read"); button(134, 42); button(134, 2); close()
        ok(p.skills.getExperience(Skills.MINING) - b == 1000.0, "second chapter"); hasNot(13593)
    }
}
