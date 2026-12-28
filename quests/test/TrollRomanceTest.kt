package lwqtest

import core.game.node.entity.skill.Skills
import local.quests.content.TrollRomance

object TTrollRomance : QuestTest(TrollRomance) {
    override suspend fun T.play() {
        val k = TrollRomance
        tele(2829, 10066, 1); talk(1553, 2); talk(1553, 1, 1); stage(k, 0)
        talk(1553, 1, 3); stage(k, 10)
        tele(2828, 10100, 1); talk(1554, 1); talk(1554, 3); stage(k, 10)
        talk(1555, 1); talk(1555, 2)
        talk(1554, 2, 2); talk(1554, 2, 1); stage(k, 20)
        tele(2829, 10066, 1); talk(1553); stage(k, 30); talk(1553)
        tele(2820, 3555); talk(1071, 5); stage(k, 30); talk(1071, 4, 1); talk(1071, 4, 2); stage(k, 40)
        npc(1071); say(2, 5)
        tele(2919, 3574); talk(1082, 1, 1); talk(1082, 1, 2, 2); talk(1082, 1, 2, 1)
        talk(1082, 1); stage(k, 40)
        give(2351); give(1517); give(954)
        talk(1082, 1, 1, 2, 3, 4); stage(k, 50); has(4083); hasNot(1517); hasNot(2351); hasNot(954)
        give(1939); give(30); mix(1939, 30); hasNot(4085); say(); give(1887); mix(1939, 30); has(4085); has(1925)
        mix(4085, 4083); has(4084); has(1887)
        relog(); stage(k, 50)
        tele(2822, 3744); obj(5007, 2820, 3743, "Enter"); wait(2); at(2803, 10187)
        tele(2772, 10231); obj(33185, 2772, 10233, "Enter"); wait(2); at(2778, 3869)
        walk(2773, 3837, 90); obj(5015, 2772, 3835, "Slide"); said("riding"); say(); at(2773, 3837, d = 2)
        item(4084, "Ride"); ok(core.api.inEquipment(p, 4084), "riding the sled")
        obj(5015, 2772, 3835, "Slide"); wait(19); close(); at(2788, 3793)
        obj(5016, 2788, 3795, "Slide"); say()
        walk(2780, 3786.let { 3783 }, 90); obj(5006, "Pick"); wait(3); has(4086)
        obj(5015, 2785, 3771, "Slide"); wait(19); close(); at(2797, 3731)
        obj(5012, 2795, 3717, "Enter"); wait(2)
        tele(2828, 10100, 1); useNpc(4086, 1554); say(); has(4086)
        tele(2829, 10066, 1); talk(1553); stage(k, 60); hasNot(4086); talk(1553)
        tele(2828, 10098, 1); talk(1555, 3); talk(1555, 2); wait(2); at(2913, 3608, d = 6)
        kill(); say(); stage(k, 70)
        relog(); stage(k, 70)
        val a = p.skills.getExperience(Skills.AGILITY)
        tele(2829, 10066, 1); talk(1553); finished(k); has(1617); has(1619, 2); has(1621, 4)
        ok(p.skills.getExperience(Skills.AGILITY) - a == 8000.0, "8000 Agility XP")
        talk(1553); tele(2828, 10100, 1); talk(1554); talk(1555)
    }
}
