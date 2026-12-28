package lwqtest

import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import local.quests.*
import local.quests.content.ShadowOfTheStorm

object TShadowOfTheStorm : QuestTest(ShadowOfTheStorm) {
    private fun T.words() = ShadowOfTheStorm.flag(p, "words").toString().map { it - '0' }.toIntArray()
    override suspend fun T.play() {
        val k = ShadowOfTheStorm
        tele(3271, 3157); talk(2899, 2); stage(k, 0); talk(2899, 1); stage(k, 10); has(2402)
        p.inventory.remove(Item(2402)); talk(2899); has(2402)
        tele(3492, 3087); talk(2902, 2); stage(k, 10); talk(2902, 1, 1, 2, 3, 2); stage(k, 20); talk(2902); talk(1907, 1); talk(1907, 2)
        // Getting past Evil Dave.
        obj(34978, 3492, 3089, "Climb-down"); wait(3); at(2722, 4886); walk(2722, 4908); talk(2910, 1); talk(2910, 2); said("mushrooms"); talk(2910, 4); talk(2910, 3, 2); talk(2910, 3, 1); stage(k, 20); said("three black")
        obj(6364, 2720, 4912, "Enter"); say(); at(2721, 4911, d = 2)
        give(1833); give(1835); give(4622, 1); mix(4622, 1833); say(); has(6750); give(4622); mix(4622, 1835); say(); has(6752); hasNot(4622)
        equip(6750); equip(6752); talk(2910, 3, 1); stage(k, 20); said("three black"); give(1019); equip(1019); talk(2910, 3, 1); stage(k, 20); said("shiny")
        val sword = p.inventory.get(slot(2402)); p.inventory.remove(sword); talk(2910, 3, 1); stage(k, 20); said("black sword"); give(2402)
        give(4622); mix(4622, 2402); say(); has(6745); hasNot(2402); talk(2910, 3, 1, 1, 2, 3, 4); stage(k, 40); at(3552, 4951, d = 1)
        // The others, the mould and what became of Josef.
        talk(2904, 1); talk(2904, 2); talk(2910, 2); talk(2913, 1, 1, 2); talk(2917, 2); talk(2917, 3); talk(2906, 2); talk(2906, 3); talk(2915, 1); talk(2915, 3); talk(2911, 1); talk(2911, 2)
        talk(2913, 2); has(6747); talk(2913, 2); talk(2911, 3); stage(k, 50)
        obj(6282, 3551, 4947, "Enter"); wait(2); at(2722, 4911); obj(6372, 2721, 4884, "Climb-up"); wait(3); at(3491, 3090, d = 2)
        talk(2902); talk(1907); stage(k, 60); relog(); stage(k, 60)
        for ((id, x, y) in listOf(Triple(10246, 3467, 3123), Triple(10247, 3478, 3082), Triple(10248, 3472, 3092), Triple(10248, 3500, 3084))) {
            if (p.holds(6749)) break
            tele(when (x) { 3467 -> 3469; 3478 -> 3477; 3472 -> 3473; else -> 3502 }, when (x) { 3467 -> 3122; 3478 -> 3081; 3472 -> 3094; else -> 3084 })
            obj(id, x, y, "Look-in"); say()
        }
        has(6749); item(6749, "Read"); say()
        // Furnace work, then Matthew reads the book.
        tele(3275, 3185); give(2355); use(2355, 11666); ok(p.interfaceManager.opened?.id == 438, "the silver casting screen opens"); button(438, 59); wait(6); has(6748)
        tele(2722, 4908); obj(6364, 2720, 4912, "Enter"); wait(2); at(3552, 4948); p.inventory.remove(Item(6749)); talk(2911); stage(k, 60); give(6749); talk(2911); stage(k, 80); talk(2911)
        val w = words(); ok(w.toSet().size == 5, "five different words"); item(6748, "Chant"); wait(1)
        talk(2904, 2); p.inventory.remove(Item(6748)); talk(2904, 1); stage(k, 80); give(6748)
        talk(2904, 1, *w.reversed().toIntArray()); stage(k, 80); said("wrong"); talk(2904, 1, *w); stage(k, 90)
        take(6748); has(6748, 2); talk(2911, 2); talk(2911, 1); talk(2913); p.inventory.remove(Item(6747)); talk(2913, 1); has(6747)
        // Eight people are needed.
        obj(6282, 3551, 4947, "Enter"); say(); at(2722, 4911); ok(core.api.getVarbit(p, 1372) == 90, "Eric lies under the roof"); take(6748); has(6748, 3)
        walk(2722, 4893); talk(2910, 1, 3, 2); has(6748, 4)
        obj(6372, 2721, 4884, "Climb-up"); wait(3); talk(2902); has(6748, 3); talk(1907); give(4619); useNpc(4619, 1907); say(); talk(1907); stage(k, 90)
        tele(3271, 3157); val spare = p.inventory.getAmount(6748); p.inventory.remove(Item(6748, spare)); repeat(3) { p.inventory.remove(Item(6748)) }; talk(2899, 1); stage(k, 90); give(6748); give(6748); talk(2899, 3); stage(k, 95); has(6748)
        relog(); stage(k, 95)
        // The second ritual, in the book's order, and the demon.
        tele(2722, 4908); obj(6364, 2720, 4912, "Enter"); wait(2); talk(2899); talk(2902); talk(2927); talk(2910)
        val home = p.inventory.toArray().filterNotNull().first { it.id == 6745 }; ok(home.amount == 1, "carrying the black sword"); equip(6745); p.equipment.remove(Item(6745)); give(1277); equip(1277); talk(2911, 1); stage(k, 95); said("Where's your sword"); give(6745)
        talk(2911, 1, *w, *w.reversed().toIntArray()); ok(p.cell() != null, "the ritual takes place in a private room"); stage(k, 95); wait(1); ok(p.fighting(), "Agrith Naar attacks")
        val foe = p.getAttribute<Foe>("lwq:foe"); foe.skills.lifepoints = 13; p.skills.heal(99)
        for (i in 1..40) { if (foe.skills.lifepoints <= 12 && synchronized(msgs) { msgs.any { it.contains("wounds close") } }) break; if (!p.properties.combatPulse.isAttacking) p.attack(foe); p.skills.heal(99); wait(1) }
        ok(!foe.dead && p.fighting(), "another sword cannot finish the demon"); said("wounds close")
        equip(6745); val x = p.skills.getExperience(Skills.STRENGTH); val b = p.questRepository.points
        kill(); wait(4); say(2); finished(k); points(b, 1); ok(p.equipment.get(3)?.id == 6746, "Silverlight became Darklight"); ok(p.skills.getExperience(Skills.STRENGTH) - x >= 10000.0, "10000 Strength XP")
        ok(p.cell() == null, "back in the real throne room"); talk(2913); talk(2917)
    }
}
