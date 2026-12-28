package lwqtest

import content.data.Quests
import core.game.node.entity.player.link.quest.QuestRepository
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItemManager
import core.game.world.map.RegionManager
import core.game.world.repository.Repository
import core.net.packet.PacketProcessor
import core.net.packet.`in`.Packet
import local.quests.*
import local.quests.content.ShadesOfMortton

object TShadesOfMortton : QuestTest(ShadesOfMortton) {
    override suspend fun T.play() {
        val k = ShadesOfMortton
        val ritual = QuestRepository.getQuests()[Quests.DRUIDIC_RITUAL]!!
        p.questRepository.questList[ritual.index] = 100
        give(995, 10000); give(2347); give(590); give(1511)
        tele(3482, 3281)
        obj(4062, 3481, 3279, "Search")
        has(3395)
        stage(k, 0)
        item(3395, "Read"); say(); stage(k, 10)
        obj(4064, 3482, 3278, "Search")
        has(203, 2); has(1533)
        take(229); take(229); has(229, 2)
        walk(3493, 3289)
        obj(1530, 3494, 3289, "Open")
        walk(3495, 3289)
        give(592, 2)
        repeat(2) { i ->
            use(229, 4063, 3495, 3288)
            item(203, "Clean")
            if (i == 0) {
                mix(253, 227); wait(4); has(95)
                mix(95, 592)
            } else {
                mix(592, 227); mix(3406, 253)
            }
        }
        has(3410, 2)
        enter(3494, 3289); walk(3493, 3289)
        walk(3488, 3294)
        obj(1530, 3488, 3294, "Open")
        useNpc(3410, 1253); say(4, 1); stage(k, 20)
        talk(1253); stage(k, 20)
        enter(3488, 3294)
        val fought = mutableSetOf<Int>()
        repeat(5) { i ->
            if (i == 2) { relog(); stage(k, 20) }
            walk(3490, 3292)
            val shade = Repository.npcs.filterNotNull()
                .filter { it.index !in fought && it.id == 1240 && it.isActive && it.skills.lifepoints > 0 && it.location.withinDistance(p.location, 24) }
                .minBy { it.location.getDistance(p.location) }
            fought.add(shade.index)
            note("> Attack Loar at ${shade.location}")
            val attack = shade.interaction.options.indexOfFirst { it?.name.equals("attack", true) }
            PacketProcessor.enqueue(Packet.NpcAction(p, attack, shade.index))
            until("Loar kill", 250) { k.flag(p, "kills") == i + 1 }
            wait(4)
            take(3396)
            has(3396, i + 1)
        }
        walk(3488, 3294)
        enter(3488, 3294)
        useNpc(3412, 1253); say(1); stage(k, 30)
        button(620, 0, 0, 3424, 196); has(3424); close()
        enter(3488, 3294); walk(3488, 3294)
        walk(3493, 3289)
        enter(3494, 3289)
        useNpc(3414, 1251); say(); stage(k, 40)
        talk(1251, 1, 2, 5); stage(k, 50)
        enter(3494, 3289); walk(3493, 3289)
        walk(3488, 3294)
        enter(3488, 3294)
        talk(1253, 3, 2, 4, 2)
        button(620, 0, 0, 8837, 124)
        button(620, 0, 1, 3420, 124)
        repeat(5) { button(620, 0, 2, 1941, 124) }
        has(8837, 5); has(3420, 5); has(1941, 25); close()
        enter(3488, 3294); walk(3488, 3294)
        walk(3494, 3304)
        walk(3506, 3313)
        use(590, 4092, 3506, 3316); say(); stage(k, 50)
        repeat(5) { obj(4068, 3505, 3314, "Repair") }
        hasNot(8837); hasNot(3420); hasNot(1941)
        obj(4091, 3506, 3316, "Light")
        use(3424, 4090); has(3432); stage(k, 60)
        use(3410, 4090); has(3417)
        mix(3432, 1511); has(3438); has(3436)
        walk(3494, 3304)
        walk(3466, 3293)
        use(3438, 4093, 3466, 3294)
        use(3396, 4094, 3466, 3294)
        obj(4100, 3466, 3294, "Light"); say(); stage(k, 70)
        val key = GroundItemManager.getItems().first { it.id in 3450..3454 }.id
        take(key)
        walk(3493, 3289)
        enter(3494, 3289)
        val points = p.questRepository.points
        fun xp(skill: Int) = p.skills.getExperience(skill)
        val herb = xp(Skills.HERBLORE)
        val craft = xp(Skills.CRAFTING)
        useNpc(3417, 1251); say(); finished(k)
        ok(p.questRepository.points == points + 3, "three quest points")
        ok(xp(Skills.HERBLORE) >= herb + 2000, "Herblore reward")
        ok(xp(Skills.CRAFTING) >= craft + 2000, "Crafting reward")
        enter(3494, 3289); walk(3493, 3289)
        walk(3482, 3320, 100)
        obj(31294, "Open"); wait(4); at(3493, 9725)
        obj(34947, "Open"); wait(4); at(3484, 3323)
        tele(3196, 3404)
        val before = xp(Skills.HERBLORE)
        useNpc(3395, 638); say(); hasNot(3395)
        ok(xp(Skills.HERBLORE) >= before + 335, "Apothecary bonus")
    }

    private suspend fun T.enter(x: Int, y: Int) {
        if (RegionManager.getObject(0, x, y, 1530) != null)
            obj(1530, x, y, "Open")
    }
}
