package lwqtest

import local.quests.*
import local.quests.content.ThroneOfMiscellania

object TThroneOfMiscellania : QuestTest(ThroneOfMiscellania) {
    override suspend fun T.play() {
        val k = ThroneOfMiscellania
        val prince = System.getProperty("throne.heir") == "brand"
        if (prince) p.appearance.changeGender(core.game.node.entity.player.link.appearance.Gender.FEMALE)
        val heir = if (prince) 1371 else 1372
        val hall = if (prince) 3857 else 3863
        val room = if (prince) 3853 else 3867
        val present = if (prince) 1891 else 841
        suspend fun door(x: Int, y: Int, id: Int = 1512) {
            if (objs(x, y, p.location.z).any { it.id == id }) {
                obj(id, x, y, "Open")
                if (isTalking()) say()
                wait(2)
            }
        }
        suspend fun west() {
            walk(2511, 3860)
            door(2510, 3860)
            door(2505, 3860)
            door(2506, 3851)
            obj(1742, 2505, 3848, "Climb-up")
            wait(4)
            door(2506, 3851)
            door(2506, 3857, 4672)
            walk(2503, 3860)
        }
        suspend fun leave() {
            door(2506, 3857, 4672)
            door(2506, 3851)
            obj(1743, 2505, 3848, "Climb-down")
            wait(4)
            door(2506, 3851)
            door(2505, 3860)
            door(2510, 3860)
            walk(2512, 3860)
        }
        suspend fun queen(stage: Int) {
            leave()
            walk(2540, 3860)
            walk(2560, 3860)
            walk(2591, 3875)
            walk(2607, 3875)
            door(2608, 3875)
            walk(2611, 3866)
            door(2611, 3866)
            obj(1738, 2613, 3867, "Climb-up")
            wait(4)
            door(2615, 3870)
            talk(1359)
            stage(k, stage)
            door(2615, 3870)
            obj(1740, 2614, 3867, "Climb-down")
            wait(4)
            door(2611, 3866)
            walk(2609, 3875)
            door(2608, 3875)
            walk(2591, 3875)
            walk(2560, 3860)
            walk(2540, 3860)
            west()
        }
        for (id in ids(present, 1635, 2351, 1511, 1265)) give(id)
        give(995, 15)
        tele(2577, 3845)
        walk(2560, 3860)
        walk(2540, 3860)
        west()
        talk(1373, 1)
        stage(k, 10)
        leave()
        talk(1378, 1)
        has(2460)
        hasNot(995)
        west()
        door(2506, hall, 4672)
        door(2504, room)
        walk(2503, room)
        useNpc(1635, heir)
        say()
        has(1635)
        suspend fun converse(vararg choices: Int) { for (choice in choices) talk(heir, choice) }
        suspend fun gift(id: Int) { useNpc(id, heir); say(1); hasNot(id) }
        converse(2, if (prince) 2 else 3, 2)
        if (prince) {
            button(464, 22)
            wait(10)
            gift(2460)
            converse(1, 1, 1)
        } else {
            gift(2460)
            button(464, 14)
            wait(10)
            converse(2, 3, 1)
        }
        gift(present)
        if (prince) converse(3, 2, 1) else converse(1, 1, 3)
        button(464, 19)
        wait(10)
        gift(1635)
        door(2504, room)
        door(2506, hall, 4672)
        queen(20)
        talk(1373)
        stage(k, 30)
        queen(40)
        door(2506, 3857, 4672)
        door(2504, 3853)
        walk(2503, 3853)
        talk(1371)
        has(3894)
        door(2504, 3853)
        door(2506, 3857, 4672)
        talk(1375, 1)
        has(3895)
        relog()
        stage(k, 60)
        ok(k.has(p, "engaged"), "engagement saved")
        queen(70)
        has(3896)
        talk(1373)
        stage(k, 80)
        leave()
        walk(2530, 3860)
        walk(2530, 3890)
        walk(2546, 3895)
        door(2547, 3895, 4247)
        talk(1376, 2)
        has(3897)
        hasNot(2351)
        mix(3897, 1511)
        say()
        has(3898)
        door(2547, 3895, 4247)
        walk(2530, 3890)
        repeat(62) { obj(29215, 2529, 3890, "Mine") }
        ok(k.flag(p, "work") == 500, "at least 75% approval")
        walk(2530, 3860)
        west()
        val before = p.questRepository.points
        talk(1373)
        finished(k)
        hasNot(3896)
        hasNot(3898)
        ok(p.questRepository.points == before + 1, "one quest point")
        ok(k.flag(p, "coffer") == 10000, "starting treasury")
        talk(1375, 1)
        has(995, 10000)
        ok(k.flag(p, "coffer") == 0, "funds withdrawn once")
    }
}
