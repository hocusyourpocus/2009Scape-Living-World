package lwqtest

import core.api.*
import core.game.node.entity.skill.Skills
import core.game.world.map.RegionManager
import local.quests.*
import local.quests.content.DeviousMinds

object TDeviousMinds : QuestTest(DeviousMinds) {
    override suspend fun T.play() {
        val k = DeviousMinds
        give(1315)
        give(1777)
        give(5512)
        tele(3404, 3485)
        talk(3075)
        stage(k, 0)
        setVarp(p, 492, 4, true) // Enter the Abyss miniquest
        talk(3075, 2)
        stage(k, 0)
        talk(3075, 1)
        stage(k, 10)
        talk(3075, 2)
        hasNot(6821)

        tele(2947, 3450)
        obj(1530, 2949, 3450, "Open")
        walk(2952, 3451)
        use(1315, 10641, 2953, 3451)
        say()
        hasNot(1315)
        has(6817)
        mix(1777, 6817)
        say()
        hasNot(1777)
        hasNot(6817)
        has(6818)
        tele(3404, 3485)
        talk(3075, 1)
        hasNot(6818)
        has(6821)
        mix(6821, 5512)
        say()
        item(6819, "Empty")
        has(6821)
        has(5512)
        mix(5512, 6821)
        say()
        hasNot(6821)
        hasNot(5512)
        has(6819)
        relog()
        stage(k, 20)
        has(6819)

        tele(3105, 3519)
        obj(23271, 3105, 3521, "Cross")
        wait(6)
        walk(3105, 3553)
        npc(2259, "Teleport")
        wait(5)
        crossAbyss()
        obj(7135, 3049, 4839, "Exit-through")
        wait(5)
        at(2464, 4819, d = 4)
        obj(2472, 2464, 4817, "Use")
        wait(5)
        at(2857, 3379, d = 4)
        walk(2852, 3348)
        use(6819, 10638, 2853, 3348)
        say()
        stage(k, 30)
        hasNot(6819)
        talk(216)
        stage(k, 40)
        relog()
        stage(k, 40)
        tele(3404, 3485)
        npc(3077, "Search")
        say()
        stage(k, 50)
        tele(3047, 3235)
        npc(657, "Take-boat")
        wait(20)
        obj(2415, 2834, 3333, "Cross")
        wait(5)
        walk(2852, 3348)
        talk(216)
        stage(k, 60)

        tele(2994, 3370)
        val points = p.questRepository.points
        val rewards = mapOf(Skills.SMITHING to 6500, Skills.FLETCHING to 5000, Skills.RUNECRAFTING to 5000)
        val before = rewards.keys.associateWith { p.skills.getExperience(it) }
        talk(2290, 1)
        finished(k)
        ok(p.questRepository.points == points + 1, "one quest point")
        for ((skill, xp) in rewards) {
            val gain = p.skills.getExperience(skill) - before.getValue(skill)
            ok(gain == xp * p.skills.experienceMultiplier, "skill $skill gained $gain for $xp base XP")
        }
    }

    private suspend fun T.crossAbyss() {
        // The mage randomises both the arrival tile and the ring of obstacles.
        val ring = listOf(3041 to 4811, 3026 to 4813, 3018 to 4821, 3018 to 4833,
            3021 to 4842, 3028 to 4849, 3038 to 4853, 3049 to 4849,
            3058 to 4839, 3060 to 4830, 3057 to 4821, 3049 to 4813)
        val options = mapOf(7154 to "Go-through", 7164 to "Squeeze-through", 7168 to "Distract")
        val obstacle = ring.mapIndexedNotNull { i, (x, y) ->
            RegionManager.getObject(0, x, y, 7142 + i)
        }.filter { it.getChild(p).id in options }.minByOrNull { it.location.getDistance(p.location) }
            ?: throw Fail("No usable Abyss obstacle at ${p.location}")
        repeat(8) {
            obj(obstacle.id, obstacle.location.x, obstacle.location.y, options.getValue(obstacle.getChild(p).id))
            wait(8)
            if (p.location.getDistance(local.quests.at(3039, 4832)) < 18) return
        }
        throw Fail("Still outside the inner ring")
    }
}
