package lwqtest

import content.region.kandarin.barcrawl.BarcrawlManager
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.spell.CombatSpell
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.*

object THorrorFromTheDeep : QuestTest(HorrorFromTheDeep) {
    override suspend fun T.play() {
        val k = HorrorFromTheDeep
        BarcrawlManager().login(p)
        give(960,2)
        give(1539,60)
        for (id in ids(2347,1939,590,1775,554,555,556,557,1277,882)) give(id)
        tele(2509,3635)
        obj(4577,"Walk-through"); if (oldHand) { wait(3); tele(2509,3635) } else say(); stage(k,0)
        talk(1336,1,1,1); stage(k,0)
        BarcrawlManager.getInstance(p).bars.fill(true)
        talk(1336,1,1,1,3); stage(k,10)
        walk(2540,3625); walk(2570,3610)
        use(960,4615,2596,3608); has(1539,30)
        obj(4615,2596,3608,"Cross"); wait(4); at(2599,3608)
        use(960,4616,2598,3608); hasNot(1539); hasNot(960)
        tele(2544,3569)
        obj(2116,2545,3569,"Open"); wait(4)
        walk(2552,3561); obj(20210,2552,3559,"Squeeze-through"); wait(6)
        walk(2540,3547); talk(607,1); has(3848)
        item(3848,"Drop"); hasNot(3848); talk(607,1); has(3848)
        obj(20210,2552,3559,"Squeeze-through"); wait(6)
        walk(2546,3569); obj(2116,2545,3569,"Open"); wait(4)
        tele(2599,3608)
        obj(4616,2598,3608,"Cross"); wait(4); at(2595,3608)
        walk(2570,3610); walk(2540,3625); walk(2509,3635)
        talk(1336); stage(k,20)
        obj(4577,"Walk-through"); wait(3); at(2445,4596)
        obj(4383,"Climb"); say(); stage(k,30)
        obj(4568,"Climb-up"); wait(3); talk(1337)
        obj(4617,"Search"); say(4)
        for (id in 3845..3847) { has(id); item(id,"Read"); say() }
        obj(4569,"Climb-up"); wait(3)
        use(590,4588); say(); stage(k,30)
        for (id in ids(1939,590,1775)) { use(id,4588); say() }
        stage(k,40); has(590); hasNot(1775)
        obj(4570,"Climb-down"); wait(3)
        obj(4569,"Climb-down"); wait(3)
        obj(4383,"Climb"); wait(3); at(2519,4619,1)
        obj(4544,2515,4627,"Study"); ok(p.interfaceManager.isOpened,"wall panel"); close()
        use(1277,4544,2515,4627); say(2); has(1277)
        for (id in ids(554,555,556,557,1277,882)) {
            use(id,4544,2515,4627); say(1); hasNot(id)
            if (id == 556) { relog(); stage(k,40) }
        }
        stage(k,50)
        obj(4545,2516,4627,"Open"); wait(3)
        obj(4485,"Climb"); wait(3); at(2515,4632)
        talk(1335); kill(); stage(k,60)
        val qp = p.questRepository.points
        val skills = ids(Skills.RANGE, Skills.MAGIC, Skills.STRENGTH)
        val before = skills.map { p.skills.getExperience(it) }
        talk(1335)
        val mother = p.getAttribute<Foe>("lwq:foe")
        fun probe(style: CombatStyle, spell: Int = 0): Int {
            val hit = BattleState(p,mother)
            hit.style = style
            if (spell != 0) hit.spell = SpellBook.MODERN.getSpell(spell) as CombatSpell
            hit.maximumHit = 8
            hit.estimatedHit = 4
            mother.checkImpact(hit)
            return hit.estimatedHit
        }
        var hurt = false
        for (form in 0..5) {
            until("form $form",40) {
                if (p.skills.lifepoints < 99) hurt = true
                p.skills.lifepoints = 99
                mother.id == 1351+form
            }
            val damage = when (form) {
                5 -> probe(CombatStyle.MELEE)
                4 -> probe(CombatStyle.RANGE)
                else -> probe(CombatStyle.MAGIC,ids(1,4,8,6)[form])
            }
            ok(damage == 8,"weakness for form $form")
            ok(probe(if (form==5) CombatStyle.RANGE else CombatStyle.MELEE) <= 0,"resistance for form $form")
        }
        note("Mother dealt damage during colour cycle: $hurt")
        kill(maxTicks=300)
        finished(k); has(3849)
        points(qp, 2)
        skills.forEachIndexed { i,s -> ok(p.skills.getExperience(s)-before[i] >= 4662,"reward for $s") }
        obj(4412,"Climb"); wait(3); at(2510,3644)
        obj(4568,"Climb-up"); wait(3)
        talk(1334,1,1); has(3839); hasNot(3849)
        obj(4569,"Climb-down"); wait(3)
        obj(4383,"Climb"); wait(3); at(2519,9995,1)
        obj(4545,2516,10003,"Open"); wait(3)
        obj(4485,"Climb"); wait(3); at(2515,10008)
        obj(4413,"Climb"); wait(3); at(2515,10005,1)
        obj(4546,2513,10003,"Open"); wait(3)
        obj(4412,"Climb"); wait(3); at(2510,3644)
        obj(4577,"Walk-through"); wait(3); at(2509,3635)
        obj(4577,"Walk-through"); wait(3); at(2509,3636)
    }
}
