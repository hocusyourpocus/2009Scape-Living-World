package lwqtest
import local.quests.*
import local.quests.content.*

object TElid : QuestTest(SpiritsOfTheElid) {
    override suspend fun T.play() {
        val k = SpiritsOfTheElid
        tele(3442, 2914); talk(3040, 2); stage(k, 0)
        talk(3040, 1, 1, 2, 1); stage(k, 10); talk(3040, 2)
        tele(3422, 2936); talk(3029, 1, 1); stage(k, 20); has(6793); item(6793, "Read"); say()
        tele(3422, 2927); obj(10382, 3420, 2927, "Open"); obj(10385, 3420, 2927, "Search"); say(); has(6788); has(6789)
        give(1733); give(1734, 2); mix(1733, 6788); mix(1734, 6789); has(6786); has(6787); hasNot(1734)
        give(563); give(556); tele(3429, 2928); talk(3044, 4)
        take(6792, 3432, 2928); said("reach"); close()
        castGround(19, 6792, 3432, 2928); has(6792); hasNot(563)
        // the cave: too early without the robes
        give(954, 3); tele(3372, 3129); use(954, 6382, 3369, 3132); wait(3); at(3349, 9536)
        walk(3353, 9543); obj(10427, 3353, 9544, "Open"); said("robes"); close(); at(3353, 9543, d = 1)
        equip(6786); equip(6787); use(6792, 10427, 3353, 9544); wait(3); at(3353, 9545)
        relog(); stage(k, 20)
        walk(3354, 9556); obj(10423, 3354, 9558, "Open"); said("will not move"); close()
        walk(3365, 9544); obj(10420, 3365, 9542, "Open"); kill(); obj(10420, 3365, 9542, "Open"); wait(3); at(3365, 9541)
        obj(10399, "Clear"); say(); obj(10420, 3365, 9542, "Open"); wait(3); at(3365, 9543)
        walk(3372, 9547); obj(10421, 3374, 9547, "Open"); kill(); obj(10421, 3374, 9547, "Open"); wait(3); at(3375, 9547)
        obj(10396, "Clear"); said("pickaxe"); close(); give(1265); obj(10396, "Clear"); say(); obj(10421, 3374, 9547, "Open"); wait(3)
        walk(3370, 9554); obj(10419, 3372, 9556, "Open"); kill(); obj(10419, 3372, 9556, "Open"); wait(3); at(3373, 9556)
        give(841); use(841, 10393, 3376, 9556); say(); obj(10419, 3372, 9556, "Open"); wait(3); at(3371, 9556)
        obj(10423, 3354, 9558, "Open"); wait(3); at(3354, 9559)
        walk(3368, 9585, 90); talk(3023, 3, 5, 4, 1); stage(k, 40); talk(3025, 3)
        obj(10423, 3354, 9558, "Open"); wait(3); at(3354, 9557); obj(10427, 3353, 9544, "Open"); wait(3); obj(10417, "Leave"); at(3372, 3129)
        tele(3442, 2914); talk(3040, 1); stage(k, 50)
        tele(3371, 2905); use(954, 10416, 3373, 2905); said("light source"); close(); has(954, 2)
        give(4531); use(954, 10416, 3373, 2905); wait(3); at(3373, 9304)
        walk(3371, 9311); obj(10431, 3371, 9312, "Open"); wait(3); at(3371, 9313)
        talk(3022, 1, 1, 2, 3); stage(k, 60); talk(3022, 1)
        obj(10431, 3371, 9312, "Open"); wait(3); obj(10434, 3373, 9305, "Climb"); wait(3); at(3372, 2905)
        tele(3441, 2914); take(6790); at(3437, 2914); give(946); walk(3441, 2914); mix(946, 6790); said("see you"); close(); useNpc(946, 3040); say()
        walk(3435, 2914); mix(946, 6790); say(); has(6791)
        tele(3371, 2905); obj(10416, 3373, 2905, "Climb-down"); wait(3); at(3373, 9304); hasNot(6785)
        walk(3371, 9311); obj(10431, 3371, 9312, "Open"); wait(3); talk(3022); stage(k, 70); has(6785); hasNot(6791)
        obj(10431, 3371, 9312, "Open"); wait(3); obj(10434, 3373, 9305, "Climb"); wait(3)
        tele(3426, 2928); use(6785, 10389, 3426, 2930); say(); finished(k); hasNot(6785)
        p.skills.setPrayerPoints(1.0); obj(10389, 3426, 2930, "Pray-at"); ok(p.skills.prayerPoints > 90, "the shrine restores prayer")
        tele(3442, 2914); talk(3040)
    }
}
