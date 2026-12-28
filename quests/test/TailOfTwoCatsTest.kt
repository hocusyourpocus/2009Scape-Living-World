package lwqtest

import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import local.quests.*
import local.quests.content.TailOfTwoCats

object TTailOfTwoCats : QuestTest(TailOfTwoCats) {
    override suspend fun T.play() {
        val k = TailOfTwoCats
        tele(2920, 3558); talk(2655); stage(k, 0); said("cat")
        give(4677); equip(4677); give(1561)
        p.familiarManager.summon(Item(1561), true); wait(2); ok(p.cat() != null, "cat is following")
        talk(2655, 2); stage(k, 0); talk(2655, 1); stage(k, 10); talk(2655)
        tele(2931, 3565); talk(1090); stage(k, 10); give(560, 5); talk(1090); stage(k, 20); has(6544); hasNot(560); equip(6544)
        item(6544.let { it }.let { 6544 }.let { if (p.holds(it)) it else { give(it); it } }, "Open"); say(); said("south")
        p.inventory.remove(Item(6544))
        tele(2826, 3440); talk(2635); stage(k, 30); talk(2638); talk(2635)
        tele(3151, 3410); talk(780, 1); stage(k, 40); talk(780, 1)
        tele(3208, 3495); talk(2660, 3); talk(2660, 1); stage(k, 50); talk(2660, 1)
        tele(2826, 3440); talk(2635); stage(k, 60)
        relog(); stage(k, 60); if (p.cat() == null) { give(1561); p.familiarManager.summon(Item(1561), true); wait(2) }
        tele(3300, 2795); talk(1990, 1, 1, 1); stage(k, 70); has(6545); wait(2); at(2920, 3559, d = 2)
        item(6545, "Read"); say(); talk(2655)
        obj(9443, 2917, 3559, "Search"); has(6546); item(6546, "Read"); say()
        obj(9438, 2917, 3556, "Make")
        give(1511); give(590); use(590, 9442, 2919, 3557); use(1511, 9442, 2919, 3557); hasNot(1511); use(590, 9442, 2919, 3557)
        give(1897); give(1927); use(1897, 9435, 2920, 3556); use(1927, 9435, 2920, 3556); has(1925); hasNot(1897); obj(9435, 2920, 3556, "Inspect"); say()
        give(1735); repeat(4) { useNpc(1735, 2655); wait(1) }; stage(k, 70)
        tele(2920, 3564); give(5341); give(5343); give(5318, 4)
        use(5318, 9399, 2919, 3564); has(5318, 4); repeat(3) { use(5341, 9399, 2919, 3564); wait(2) }
        use(5318, 9399, 2919, 3564); hasNot(5318); stage(k, 70)
        ok(core.api.getVarbit(p, 1033) == 4, "potatoes planted")
        k.flag(p, "sown", k.flag(p, "sown") - 11); wait(52); ok(core.api.getVarbit(p, 1033) == 6, "potatoes growing")
        k.flag(p, "sown", k.flag(p, "sown") - 11); wait(52); stage(k, 80)
        tele(2920, 3558); talk(2655); stage(k, 90); talk(2655)
        tele(3195, 3403); talk(638, 2, 1); stage(k, 92); has(6547); talk(638, 2)
        tele(2920, 3558); talk(2655); equip(6547); talk(2655); said("white")
        give(1833); equip(1833); give(1835); equip(1835); give(1277); equip(1277); talk(2655); stage(k, 92)
        p.equipment.remove(Item(1277)); talk(2655); stage(k, 92); give(227); talk(2655); stage(k, 94); hasNot(227); talk(2655)
        tele(2826, 3440); talk(2635); stage(k, 96)
        tele(2920, 3558); talk(2655); finished(k); has(6542)
        item(6542, "Open"); has(6543, 2); has(6541)
        val x = p.skills.getExperience(Skills.CRAFTING)
        item(6543, "Rub"); button(134, 39); button(134, 2); has(6543, 1); ok(p.skills.getExperience(Skills.CRAFTING) - x == 2500.0, "2500 lamp XP"); close()
    }
}
