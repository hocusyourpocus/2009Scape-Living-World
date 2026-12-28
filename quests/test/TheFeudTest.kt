package lwqtest

import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.game.world.repository.Repository
import local.quests.*
import local.quests.content.TheFeud

object TTheFeud : QuestTest(TheFeud) {
    override suspend fun T.play() {
        val k = TheFeud; val V = intArrayOf(1890, 1894, 1898)
        give(995, 5000)
        tele(3303, 3211); talk(1862, 1, 1); stage(k, 0); talk(1862, 1, 2); stage(k, 10); talk(1862)
        tele(3359, 2957); talk(1863); give(1917, 3); talk(1863, 2); talk(1863, 1); useNpc(1917, 1863); say(1); stage(k, 10); talk(1863, 1); stage(k, 20)
        tele(3334, 2951); talk(1905); talk(1905); tele(3368, 2997); talk(6388); stage(k, 30); talk(6388)
        tele(3347, 2967); talk(1867, 1, 1, 4); talk(1867, 1, 2); stage(k, 40); has(4603, 2)
        p.inventory.remove(core.game.node.item.Item(4603)); talk(1867); has(4603, 2); talk(1867)
        tele(3334, 2951); talk(1905); talk(1905); tele(3368, 2997); useNpc(4603, 6388); say(); stage(k, 50)
        tele(3334, 2951); talk(1905); talk(1902); stage(k, 60); talk(1902); relog(); stage(k, 60)
        tele(3359, 2972); npc(V.first { v -> near(v) }, "Pickpocket"); say(); stage(k, 62)
        wait(5); npc(V.first { v -> near(v) }, "Pickpocket"); say(); stage(k, 62); wait(5)
        tele(3334, 2951); talk(1902); stage(k, 64)
        tele(3359, 2972); for (i in 1..12) { if (k.at(p) != 64) break; talk(6357, 1); wait(1); val v = Repository.npcs.filterNotNull().firstOrNull { it.getAttribute("feud:for", "") == p.name && it.getAttribute("feud:until", 0) > GameWorld.ticks }; if (v != null) { npc(v.id, "Pickpocket"); say(); wait(4) } else wait(5) }
        stage(k, 66)
        tele(3334, 2951); talk(1902); stage(k, 68); has(4599); talk(1902); equip(4599)
        // Lead a villager away from the others, then check that he really does come along.
        tele(3358, 2972)
        for (i in 1..10) { if ((p.getAttribute<core.game.node.entity.npc.NPC?>("feud:led")?.getAttribute("feud:with", 0) ?: 0) > GameWorld.ticks) break; npc(V.first { near(it) }, "Lure"); say(); wait(1) }
        val f = p.getAttribute<core.game.node.entity.npc.NPC?>("feud:led") ?: throw Fail("nobody was lured")
        val from = p.location; walk(3360, 2969); for (i in 1..20) { if (f.location.withinDistance(p.location, 3)) break; wait(1) }; ok(f.location.withinDistance(p.location, 3), "the villager follows (from $from, he is at ${f.location})")
        f.teleport(local.quests.at(3345, 2949)); tele(3344, 2949); wait(3); npc(f.id, "Knock-Out"); wait(1); npc(f.id, "Pickpocket"); say(); stage(k, 70)
        tele(3334, 2951); talk(1902); stage(k, 72); has(4589); talk(1902)
        tele(3363, 2965); obj(6277, "Hide-behind"); say(); give(4591); give(4593); mix(4591, 4593); has(4611); equip(4611); obj(6277, "Hide-behind"); say(); give(1059); equip(1059)
        tele(3369, 2970); obj(6238, 3370, 2971, "Open"); say(); at(3370, 2971, d = 1)
        tele(3363, 2965); obj(6277, "Hide-behind"); wait(4); say(); tele(3369, 2970); obj(6238, 3370, 2971, "Open"); wait(1); at(3372, 2971)
        obj(6275, "Search"); has(4597); item(4597, "Read"); say(); tele(3372, 2977, 1)
        tele(3372, 2973, 1); obj(6274, "Search"); has(4598); item(4598, "Read"); say()
        obj(6276, "Search"); say(); wait(4); for (c in listOf(1, 2)) button(330, c + 3); button(330, 13); for (c in listOf(1, 1, 2, 3, 5)) button(330, c + 3); hasNot(4590); button(330, 11); say(); has(4590)
        tele(3334, 2951); talk(1902); stage(k, 74); hasNot(4590); talk(1902); talk(1905); stage(k, 75); talk(1902); stage(k, 76)
        tele(3361, 2956); talk(1864, 1); tele(3345, 2985); talk(1871); talk(1871)
        tele(3355, 2954); use(995, 6230, 3355, 2953); say(); has(4605); has(4606)
        tele(3329, 2955); for (i in 1..12) { if (p.inventory.getAmount(4607) > 0) break; useNpc(4605, 1874); wait(4) }; has(4607)
        tele(3345, 2985); talk(1871); hasNot(4607); talk(1871)
        give(4610, 12); give(1925); tele(3339, 2961)
        for (i in 1..12) { use(4610, 6255, 3339, 2962); wait(6); val o = core.game.world.map.RegionManager.getObject(0, 3341, 2961)!!; obj(o.id, 3341, 2961, "Pick-up"); wait(3); if (p.inventory.getAmount(4601) > 0) break }
        has(4601); tele(3345, 2985); talk(1871); has(4604)
        tele(3357, 2958); if (p.inventory.getAmount(4610) > 0) { use(4610, 6246, 3356, 2957); say() }; use(4604, 6246, 3356, 2957); say(); stage(k, 78); relog(); stage(k, 78)
        tele(3334, 2951); talk(1902); stage(k, 80); talk(1902); tele(3338, 2943); talk(1901, 2); kill(); say(); stage(k, 82)
        tele(3334, 2951); talk(1902, 2); tele(3368, 2997); talk(6388); tele(3372, 2973); talk(1870)
        tele(3359, 2972); talk(V.first { near(it) }, 1); stage(k, 84)
        tele(3351, 3001); talk(1878); kill(); say(); stage(k, 86)
        tele(3359, 2972); talk(V.first { near(it) }); stage(k, 88); tele(3372, 2973); talk(1870); stage(k, 90); talk(1870)
        val a = p.skills.getExperience(Skills.THIEVING); val b = p.questRepository.points
        tele(3303, 3211); talk(1862); finished(k); points(b, 1); ok(p.skills.getExperience(Skills.THIEVING) - a == 15000.0, "15000 Thieving XP")
        tele(3359, 2972); npc(V.first { near(it) }, "Pickpocket"); talk(V.first { near(it) })
    }
    private fun T.near(id: Int) = Repository.npcs.filterNotNull().any { it.id == id && it.location.withinDistance(p.location, 14) }
}
