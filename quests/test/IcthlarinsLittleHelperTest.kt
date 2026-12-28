package lwqtest

import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import local.quests.*
import local.quests.content.IcthlarinsLittleHelper

object TIcthlarinsLittleHelper : QuestTest(IcthlarinsLittleHelper) {
    private suspend fun T.cat() { if (p.cat() != null) return; if (!p.holds(1561)) give(1561); p.familiarManager.summon(Item(1561), true); wait(2); ok(p.cat() != null, "cat is following") }
    private suspend fun T.solve() { button(147, 5); button(147, 30); for (i in listOf(0, 6, 12, 18, 22)) button(147, 5 + i) }
    override suspend fun T.play() {
        val k = IcthlarinsLittleHelper
        tele(3314, 2848)
        talk(2006, 2); stage(k, 0); cat(); talk(2006, 2); stage(k, 0); talk(2006, 1); stage(k, 10)
        talk(2006); stage(k, 10); said("rid of that cat")
        p.familiarManager.dismiss(); wait(1); talk(2006); stage(k, 10); give(1823); give(590); talk(2006); stage(k, 20)
        val j = (4678..4681).first { p.holds(it) }; hasNot(1823); hasNot(590)
        ok(core.api.getVarbit(p, 395) == 1, "the way through the rocks is open")
        for (c in listOf(1980, 1981, 1982, 1983, 5279, 1988, 1986)) { when (c) { 1980 -> tele(3281, 2754); 1981 -> tele(3314, 2773); 1982 -> tele(3311, 2782); 1983 -> tele(3310, 2788); 5279 -> tele(3298, 2805); 1988 -> tele(3280, 2772); else -> tele(3281, 2770) }; talk(c) }
        tele(3293, 2789); talk(2014); p.inventory.remove(Item(j)); talk(2014); has(j)
        tele(3298, 2797); talk(1990); stage(k, 20)
        if (!oldHand) { tele(3283, 2808); obj(20391, 3283, 2809, "Open"); say(); ok(p.location.y <= 2809, "the gate stays shut") }
        tele(3320, 2796); obj(6620, 3321, 2796, "Climb-through"); wait(3); at(3323, 2856); obj(6623, 3323, 2857, "Enter"); wait(3); at(3320, 2796)
        // First memory: the traps, the pit and the tile puzzle.
        tele(3294, 2782); obj(6614, 3294, 2778, "Touch"); wait(4); say(); at(3276, 9171)
        obj(6645, 3277, 9172, "Climb-up"); say(2); at(3277, 9171, d = 2)
        walk(3287, 9170); p.skills.heal(99); val hp = p.skills.lifepoints; walk(3288, 9170); wait(9); ok(p.skills.lifepoints < hp, "standing by a crusher hurts"); p.skills.heal(99)
        walk(3307, 9171); walk(3309, 9172); wait(5); at(3276, 9171); said("gives way")
        walk(3307, 9171); walk(3309, 9174); walk(3310, 9176); wait(5); at(3276, 9171)
        walk(3307, 9171); walk(3310, 9176); at(3310, 9176); p.skills.heal(99)
        p.isActive; tele(3309, 9189); walk(3291, 9190); p.skills.heal(99)
        p.settings.updateRunEnergy(95.0); obj(6632, 3291, 9194, "Jump-across"); say(); at(3291, 9193)
        p.settings.updateRunEnergy(-100.0); obj(6632, 3291, 9194, "Jump-across"); wait(4); at(3291, 9198)
        obj(6643, 3280, 9199, "Open"); ok(p.interfaceManager.opened?.id == 147, "the tile puzzle opens"); solve(); wait(3); say(); stage(k, 30); at(3294, 2782, d = 1); has(j)
        // The Sphinx: one wrong answer costs a cat, then the right one.
        tele(3298, 2797); talk(1990); stage(k, 30); cat(); talk(1990, 2); stage(k, 30); talk(1990, 1, 5); stage(k, 30); talk(1990, 1, 2, 2); stage(k, 30)
        obj(6614, 3294, 2778, "Open"); say(); stage(k, 30); tele(3298, 2797)
        talk(1990, 1, 1, 1, 1, 2, 3); stage(k, 40); ok(p.cat() == null, "the Sphinx kept the cat"); has(4691)
        p.inventory.remove(Item(4691)); talk(1990, 3); has(4691)
        tele(3281, 2770); talk(1986, 2, 3, 4, 1); stage(k, 50); hasNot(4691)
        // Second memory: the jar and its guardian.
        tele(3294, 2782); if (p.cat() != null) p.familiarManager.dismiss(); obj(6614, 3294, 2778, "Open"); say(); at(3294, 2781, d = 1); cat(); obj(6614, 3294, 2778, "Open"); wait(2); at(3276, 9171)
        tele(3296, 9193); obj(6632, 3296, 9194, "Jump-across"); wait(6); say(); at(3283, 9195); ok(k.has(p, "memory"), "remembering the west chamber")
        val i = j - 4678; val o = (i + 1) % 4
        obj(6635 + 2 * o, 3286, listOf(9194, 9195, 9196, 9193)[o], "Take"); say()
        obj(6635 + 2 * i, 3286, listOf(9194, 9195, 9196, 9193)[i], "Take"); wait(2); ok(p.fighting(), "a guardian appears"); kill(); wait(2)
        obj(6635 + 2 * i, 3286, listOf(9194, 9195, 9196, 9193)[i], "Take"); wait(2); say(); stage(k, 54); at(3291, 9198)
        relog(); stage(k, 54); at(3291, 9198)
        obj(6643, 3280, 9199, "Open"); solve(); wait(2); at(3280, 9198); walk(3284, 9195); item(j, "Drop"); say(); stage(k, 60); hasNot(j)
        obj(6643, 3280, 9199, "Open"); wait(2); at(3280, 9200); obj(6632, 3291, 9196, "Jump-across"); wait(4); at(3291, 9193, d = 5)
        tele(3281, 2770); talk(1986, 4); stage(k, 62); talk(1986, 1, 4)
        // Helping the Embalmer and the Carpenter.
        tele(3281, 2754); talk(1980, 1, 2, 3, 4); tele(3311, 2782); talk(1982, 2); give(995, 30); talk(1982, 1); has(4684); hasNot(995)
        tele(3275, 2853); give(1925); use(1925, 6605, 3275, 2854); has(4693); tele(3304, 2757); use(4693, 6606, 3305, 2756); has(4689); has(1925); give(4687)
        tele(3281, 2754); talk(1980); hasNot(4689); hasNot(4687); hasNot(4684); talk(1980); stage(k, 62)
        tele(3314, 2773); talk(1981); give(1519); talk(1981); has(4682); stage(k, 70); p.inventory.remove(Item(4682)); talk(1981); has(4682)
        tele(3283, 2808); obj(20391, 3283, 2809, "Open"); wait(2); ok(p.location.y >= 2810, "the guards let me through now (at ${p.location})")
        tele(3281, 2770); talk(1986); stage(k, 72)
        // Third memory and the ceremony.
        cat(); tele(3294, 2782); obj(6614, 3294, 2778, "Open"); wait(2); tele(3296, 9193); obj(6632, 3296, 9194, "Jump-across"); wait(6); say(); at(3306, 9197); has(4683)
        use(4683, 6644, 3305, 9195); say(); stage(k, 72); obj(6630, 3303, 9199, "Search"); wait(2); say(); hasNot(4683); stage(k, 74); at(3296, 9198)
        obj(6643, 3306, 9199, "Open"); wait(2); say(); stage(k, 76); ok(p.fighting(), "the possessed priest attacks"); kill(); wait(2); stage(k, 80)
        talk(1986); stage(k, 84); hasNot(4682); obj(6643, 3306, 9199, "Open"); say(); stage(k, 90)
        val a = p.skills.getExperience(Skills.THIEVING); val b = p.questRepository.points
        tele(3281, 2770); talk(1986); finished(k); points(b, 2); has(4677); ok(p.skills.getExperience(Skills.THIEVING) - a == 4500.0, "4500 Thieving XP")
        talk(1986); tele(3294, 2782); obj(6614, 3294, 2778, "Open"); say(); at(3294, 2781, d = 1)
    }
}
