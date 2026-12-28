package lwqtest
import local.quests.*
import local.quests.content.*

object TMountain : QuestTest(MountainDaughter) {
    override suspend fun T.play() {
        val k = MountainDaughter
        for (i in intArrayOf(954, 1265, 1351, 960)) give(i)
        tele(2763, 3666); obj(5842, 2765, 3666, "Push"); say(); at(2763, 3666, d = 2)
        use(954, 5842, 2765, 3666); say(); wait(3); at(2766, 3663)
        walk(2804, 3673); obj(5889, 2805, 3673, "Open"); npc(1807); say(1, 1, 1); stage(k, 10)
        obj(5889, 2805, 3673, "Open"); walk(2803, 3672); obj(5883, 2806, 3662, "Dig-up"); has(4490)
        walk(2771, 3678); obj(5848, 2772, 3679, "Climb"); said("smooth"); close()
        use(4490, 5848, 2772, 3679); obj(5848, 2772, 3679, "Climb"); wait(4); at(2772, 3684)
        obj(5849, 2773, 3688, "Jump-across"); said("pole"); close(); give(4494)
        obj(5849, 2773, 3688, "Jump-across"); wait(3); at(2773, 3691)
        obj(5850, 2775, 3691, "Jump-across"); wait(3); at(2778, 3691)
        obj(5897, "Listen-to"); say(2, 2, 1, 1); stage(k, 20)
        // back off the island by the same route
        obj(5851, 2777, 3691, "Jump-across"); wait(3); obj(5849, 2773, 3688, "Jump-across"); wait(3); obj(5848, 2772, 3679, "Climb"); wait(4); at(2771, 3678)
        tele(2810, 3672); npc(1807); say(2, 1); npc(1807); say(3, 1)
        npc(1294.let { 1807 }); say(4)
        tele(2810, 3680); talk(1810)
        tele(2716, 3665); talk(1809, 2)
        tele(2658, 3671); talk(1294, 1, 1)
        relog(); stage(k, 20)
        tele(2800, 3667); obj(5893, 2800, 3665, "Go-through"); wait(3)
        use(1265, 5895, 2799, 3660); say(); has(4487)
        tele(2658, 3671); talk(1294, 1); has(4484); hasNot(4487)
        tele(2716, 3665); talk(1809); hasNot(4484)
        tele(2810, 3672); talk(1807, 2); stage(k, 20)
        tele(2849, 3496); obj(5856, 2849, 3497, "Pick-from"); said("gloves"); close()
        give(1059); equip(1059); obj(5856, 2849, 3497, "Pick-from"); say(); item(4485, "Eat"); say(); has(4486)
        tele(2810, 3672); talk(1807, 3); stage(k, 40)
        tele(2799, 3703); obj(5904, 2802, 3703, "Chop down"); wait(6); obj(5905, 2802, 3703, "Step-over"); wait(4); at(2803, 3703)
        obj(5904, 2807, 3703, "Chop down"); wait(6); obj(5905, 2807, 3703, "Step-over"); wait(4); at(2808, 3703)
        obj(5857, 2809, 3703, "Enter"); wait(2); at(2807, 10104)
        walk(2790, 10083, 90); npc(1812); say(1, 2, 3, 2, 2, 1); kill()
        take(4488)
        obj(5858, 2805, 10104, "Exit"); wait(2); at(2808, 3703)
        tele(2810, 3672); talk(1807, 1, 1); stage(k, 60)
        tele(2766, 3676); talk(1808); has(4489)
        tele(2797, 3670); take(4492, 2798, 3671); has(4492); give(4492, 4)
        tele(2782, 3692); item(4488, "Bury"); say(); stage(k, 70)
        use(4492, 5861, 2783, 3694); say(); finished(k); has(4502); hasNot(4492)
        tele(2761, 3657); obj(5847, 2760, 3658, "Climb-over"); wait(3); at(2761, 3660)
    }
}
object Tests { val all: List<QuestTest> = listOf(
    TMountain, TElid,
    TOlafsQuest,
    TDeviousMinds,
    TThroneOfMiscellania,
    TShadesOfMortton,
    THorrorFromTheDeep,
    THauntedMine,
    TInSearchOfTheMyreque,
    TElementalWorkshopTwo,
    TGardenOfTranquillity,
    TDeathToTheDorgeshuun,
    TGhostsAhoy,
    TMythsOfTheWhiteLands,
    TTaiBwoWannaiTrio,
    TWanted,
    TBetweenARock,
    TTrollRomance,
    TTailOfTwoCats,
    TMeetingHistory,
    TEadgarsRuse,
    TFairytaleOne,
    TTheFeud,
    TIcthlarinsLittleHelper,
    TShadowOfTheStorm,
) }
