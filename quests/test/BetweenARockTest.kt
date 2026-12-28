package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.BetweenARock

object TBetweenARock : QuestTest(BetweenARock) {
    override suspend fun T.play() {
        val k = BetweenARock
        give(995, 100)
        give(2357, 4)
        give(2347)
        give(4)
        give(1275)
        equip(1275)

        suspend fun mine() {
            tele(2730, 3713)
            obj(5008, "Enter"); wait(3)
            obj(5973, "Go-through"); wait(3)
            talk(1843, 1); wait(3)
            walk(2825, 10166, 120)
        }
        suspend fun palace() {
            tele(2892, 10225)
            walk(2861, 10199, 100)
            if (objs(2862, 10199, 0).any { it.id == 34046 })
                obj(34046, 2862, 10199, "Open")
            walk(2869, 10201)
            talk(1840)
        }
        suspend fun hut() {
            walk(3016, 3453)
            if (objs(3016, 3453, 0).any { it.id == 1530 })
                obj(1530, 3016, 3453, "Open")
            walk(3019, 3452)
        }

        mine()
        talk(1837, 2, 1, 1); stage(k, 10)
        walk(2854, 10144); talk(1844, 1); wait(3)
        palace(); stage(k, 20)
        tele(3016, 3454)
        hut(); talk(1841); stage(k, 30)
        walk(3016, 3453)
        obj(30942, "Climb-down"); wait(4)
        obj(6045, "Search"); has(4570)
        relog(); stage(k, 30); has(4570)
        walk(3031, 9825)
        obj(31080, 3030, 9826, "Mine")
        until("page in copper") { p.holds(4571) }
        walk(3038, 9806)
        npc(107, "Attack")
        until("scorpion page", 150) { p.holds(4569) }
        walk(3018, 9849, 120)
        obj(30941, "Climb-up"); wait(4)
        hut(); talk(1841, 2); has(4568)
        for (i in 4569..4571) hasNot(i)
        item(4568, "Read"); say(); stage(k, 50)

        mine()
        talk(1837); useNpc(2357, 1837); say(); stage(k, 70)
        tele(2975, 3369)
        use(2357, 11666); say(1); has(4579)
        mine()
        useNpc(4579, 1837); say(1, 1, 2); has(4575)
        item(4575, "Assemble"); say(); stage(k, 80); hasNot(4578)
        item(4568, "Read"); say(1); has(4574)
        palace(); has(4576)
        use(2357, 6150); say(1); has(4567); hasNot(2357)
        tele(2876, 3483)
        obj(57, "Climb-down"); wait(5)
        walk(2862, 9876); talk(1842, 1); has(4577)
        obj(56, "Climb-up"); wait(4); at(2876, 3482)

        item(4575, "Assemble")
        for (b in ids(30,32,32,31, 24,25,30,30,33,34,34, 25,26,30,30,30,32,34))
            button(114, b)

        stage(k, 90); has(4578)
        for (i in 4574..4577) hasNot(i)
        equip(4567)
        mine()
        talk(1837, 1); wait(4)
        hasNot(4578)
        val room = p.cell() ?: throw Fail("outside rock")
        val vein = room.loc(2345, 4956)
        repeat(15) {
            obj(5989, vein.x, vein.y, "Mine"); wait(4)
            has(444, it+1)
        }
        val fire = room.loc(2347, 4958)
        walk(fire.x-1, fire.y)
        obj(5977, fire.x, fire.y, "Jump-through"); wait(4)
        at(fire.x+1, fire.y)
        val heart = room.loc(2360, 4959)
        walk(heart.x-1, heart.y)
        obj(5979, heart.x, heart.y, "Talk-to"); say()
        ok(findNpc(1858).skills.maximumLifepoints == 70, "fifteen ores weakened the magic avatar")
        kill(); stage(k, 95); at(2825, 10166)
        val points = p.questRepository.points
        val xp = ids(Skills.MINING, Skills.SMITHING, Skills.DEFENCE).associateWith { p.skills.getExperience(it) }
        talk(1837); finished(k)
        ok(p.questRepository.points == points+2, "two quest points")
        for ((s, old) in xp) ok(p.skills.getExperience(s) >= old+5000, "reward for skill $s")
        has(1275)
        ok(p.wearing(4567), "kept helmet")
        walk(2872, 10166, 120)
        npc(1846, "Deliver-gold"); hasNot(444)
        ok(core.api.inBank(p, 444, 12), "banked twelve after the fee")
    }
}
