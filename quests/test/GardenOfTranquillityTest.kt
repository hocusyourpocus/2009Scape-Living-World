package lwqtest

import content.global.skill.farming.FarmingPatch
import content.global.skill.farming.FarmingPatch.*
import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.GardenOfTranquillity

object TGardenOfTranquillity : QuestTest(GardenOfTranquillity) {
    override suspend fun T.play() {
        val k = GardenOfTranquillity
        tele(3230, 3493)
        walk(3230, 3485)
        talk(2581, 1)
        stage(k, 10)
        has(6479)
        item(6479, "Read")
        say()
        give(4202)
        equip(4202)
        tele(3088, 3250)
        obj(1530, 3088, 3251, "Open")
        talk(3820, 1, 1, 2, 1, 1, 2, 1, 2)
        stage(k, 10)
        talk(3820, 1, 2, 1, 2, 3, 1, 3, 1)
        equip(6465)
        relog()
        stage(k, 20)
        give(5341)
        give(5343)
        give(952)
        suspend fun grow(plot: FarmingPatch, base: Int, seed: Int, n: Int) {
            give(seed, n)
            use(5341, base)
            wait(20)
            use(seed, base)
            wait(8)
            hasNot(seed)
            val patch = plot.getPatchFor(p)
            // Advance the native farming clock without waiting forty real minutes.
            repeat(10) {
                if (!patch.isGrown()) {
                    patch.nextGrowth = 0L
                    patch.update()
                    patch.isDiseased = false
                }
            }
            ok(patch.isGrown(), "crop matured")
        }
        tele(3600, 3524)
        talk(2326, 1,2,2,2,2,2,2,2,1)
        talk(2326)
        hasNot(6458)
        grow(PORT_PHAS_ALLOTMENT_NW, 8556, 5319, 3)
        talk(2326)
        has(6458, 3)
        has(6459, 3)
        tele(2663, 3375)
        talk(2325, 1,2,2,2,2,2,1)
        grow(ARDOUGNE_ALLOTMENT_N, 8554, 5324, 3)
        talk(2325)
        has(6460, 4)
        tele(3056, 3307)
        talk(2323, 1,2,3,2,2,1)
        grow(S_FALADOR_FLOWER_C, 7847, 5096, 1)
        obj(7847, "Pick")
        wait(6)
        has(6010)
        talk(2323)
        has(6457, 4)
        tele(2806, 3464)
        talk(2324, 1,2,2,2)
        give(5329)
        give(5325)
        give(5354)
        give(5340)
        tele(3006, 3497)
        use(5329, 9263)
        mix(6461, 5354)
        mix(6462, 5340)
        has(6463)
        tele(3052, 3503)
        talk(2588, 2)
        give(1635)
        equip(1635)
        walk(3083, 3499, 100)
        use(6465, 26945)
        say()
        hasNot(6465)
        walk(3052, 3503, 100)
        talk(2588)
        for ((i, seed) in listOf(9260 to 6454, 9261 to 6455, 9262 to 6453)) {
            obj(i, "Take-seed")
            has(seed, 4)
        }
        walk(3083, 3499, 100)
        give(307)
        use(307, 26945)
        equip(6465)
        for (id in ids(6055, 1635, 307, 5325, 5329, 5339)) while (p.holds(id)) p.take(id)
        suspend fun pub() {
            tele(2907, 3545)
            if (objs(2907, 3544, 0).any { it.id == 1533 }) obj(1533, 2907, 3544, "Open")
            walk(2915, 3537)
            if (objs(2916, 3537, 0).any { it.id == 1533 }) obj(1533, 2916, 3537, "Open")
            walk(2917, 3537)
        }
        pub()
        talk(2580, 2, 1)
        give(6036, 2)
        use(6036, 9254)
        talk(2580)
        tele(2934, 3439)
        talk(2339, 1, 1)
        give(1436)
        give(2347)
        give(233)
        mix(2347, 1436)
        mix(233, 6466)
        mix(6467, 6036)
        pub()
        use(6468, 9254)
        talk(2580)
        has(6456, 4)
        tele(3230, 3493)
        talk(2581, 1)
        has(6478)

        suspend fun haul(sara: Boolean) {
            val id = if (sara) 2582 else 2583
            suspend fun roll(dx: Int, dy: Int, steps: Int) {
                val a = findNpc(id).location
                walk(a.x - dx, a.y - dy)
                var left = steps
                while (left > 0) {
                    npc(id, if (left >= 4) "Big-push" else "Push")
                    wait(2)
                    left -= if (left >= 4) 4 else 1
                }
            }
            if (sara) {
                tele(2964, 3381)
                use(6478, 9250)
                say()
                walk(2965, 3383)
                npc(id, "Pull")
                wait(2)
                roll(0, 1, 9)
            } else {
                tele(3230, 3218)
                use(6478, 36755)
                say()
                roll(1, 0, 4)
                roll(0, 1, 7)
                roll(1, 0, 7)
            }
            at(3213, 3500)
            roll(1, 0, 12)
            roll(0, -1, 5)
            roll(1, 0, 4)
            roll(0, -1, 7)
            if (sara) {
                roll(0, -1, 3)
                roll(1, 0, 1)
                walk(3231, 3484)
                npc(id, "Pull")
                wait(2)
                roll(0, -1, 5)
            } else roll(1, 0, 2)
            npc(id, "Place")
            has(6478)
        }
        haul(false)
        haul(true)
        until("shoot to root", 330) { p.holds(6464) }
        give(6032, 2)
        for ((base, seed) in listOf(9209 to 6464, 9175 to 6454, 9174 to 6453, 9176 to 6455,
            9165 to 6457, 9223 to 6460, 9197 to 6458, 9198 to 6459, 9232 to 6456)) {
            use(if (base in 9197..9198) 6032 else 5341, base)
            use(seed, base)
            hasNot(seed)
            while (p.holds(6055)) p.take(6055)
        }
        relog()
        until("palace garden in bloom", 2100) { k.extra(p).isEmpty() }
        talk(2581)
        stage(k, 40)
        walk(3230, 3493)
        walk(3224, 3498)
        walk(3203, 3501)
        walk(3199, 3481)
        walk(3200, 3458)
        walk(3211, 3457)
        walk(3217, 3472)
        obj(15536, 3218, 3472, "Open")
        val xp = p.skills.getExperience(Skills.FARMING)
        val points = p.questRepository.points
        talk(648, 1,2,2)
        finished(k)
        ok(p.questRepository.points == points + 2, "two quest points")
        ok(p.skills.getExperience(Skills.FARMING) >= xp + 5000, "Farming reward")
        has(6470)
        has(5283)
        has(5312)
        has(5291, 5)
        obj(9209, "Pick-fruit")
        has(6469)
        item(6469, "Eat")
        hasNot(6469)
    }
}
