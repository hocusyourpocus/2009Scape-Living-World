package local.quests

import content.data.Quests
import core.api.*
import core.game.component.Component
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.player.link.quest.QuestRepository
import core.game.node.entity.skill.Skills
import core.game.requirement.*

/**
 * Base for the quests supplied by the quest patch.
 *
 * Every quest keeps two values. The played stage ([at]) is what the quest's own scripts use.
 * The access stage ([getStage]) is what the rest of the game sees: characters that existed before
 * the patch keep the completed state they already had, so nothing they could reach is locked again.
 */
abstract class LwQuest(q: Quests, points: Int, vararg val buttons: Int) :
    Quest(q, 20000 + buttons[0], buttons[0], points, 101, 0, 0, 0) {

    /** Short name used for saved attributes. Never change it once released. */
    abstract val key: String

    /** Shown in the journal before the quest is started. */
    abstract val start: String

    /** Journal text by stage: the entry with the highest stage not above the current one is the current objective. */
    abstract val log: List<Pair<Int, String>>

    /** Registers interactions. Called once while the world starts. */
    abstract fun hooks(on: Hooks)

    /** Items, experience and other rewards. Runs once, on completion. */
    abstract fun reward(r: Reward)

    open val requirements: List<Requirement>
        get() = QuestRequirements.values().firstOrNull { it.quest == quest }?.requirements?.toList() ?: emptyList()

    // ---- progress ----
    fun at(p: Player): Int = p.questRepository.questList[index] ?: 0
    fun to(p: Player, stage: Int) {
        if (stage <= at(p)) return
        p.questRepository.questList[index] = stage
        flag(p, KEPT, stage)
        p.questRepository.syncronizeTab(p)
        onStage(p, stage)
    }
    open fun onStage(p: Player, stage: Int) {}
    open fun onLogin(p: Player) {}
    /**
     * Older game versions drop these quests' stages when they save, but keep saved attributes.
     * The second copy brings progress back after a character has been played on an older version.
     */
    fun restore(p: Player): Boolean {
        val kept = flag(p, KEPT)
        if (kept <= at(p)) { if (at(p) > kept) flag(p, KEPT, at(p)); return false }
        p.questRepository.questList[index] = kept
        return true
    }
    fun begun(p: Player) = at(p) in 1..99
    fun done(p: Player) = at(p) >= 100
    fun flag(p: Player, name: String): Int = getAttribute(p, "/save:lwq:$key:$name", 0)
    fun flag(p: Player, name: String, value: Int) = p.setAttribute("/save:lwq:$key:$name", value)
    fun has(p: Player, name: String) = flag(p, name) != 0

    fun canStart(p: Player): Boolean = missing(p).isEmpty()
    fun missing(p: Player): List<String> = requirements.filter { !met(p, it) }.map { describe(it) }
    /** True when ready; otherwise tells the player what is missing. */
    fun checkStart(p: Player): Boolean {
        val m = missing(p)
        if (m.isEmpty()) return true
        p.sendMessage("You do not meet the requirements to start ${quest.questName}.")
        m.take(4).forEach { p.sendMessage("You need: $it.") }
        return false
    }
    fun met(p: Player, r: Requirement): Boolean = when (r) {
        is SkillReq -> getStatLevel(p, r.skillId) >= r.level
        is QuestReq -> p.questRepository.isComplete(r.questReq.quest)
        is QPReq -> p.questRepository.points >= minOf(r.amount, p.questRepository.availablePoints)
        else -> true
    }
    fun describe(r: Requirement): String = when (r) {
        is SkillReq -> "level ${r.level} ${Skills.SKILL_NAME[r.skillId]}"
        is QuestReq -> "${r.questReq.quest.questName} completed"
        is QPReq -> "${r.amount} quest points"
        else -> "another requirement"
    }

    // ---- core Quest contract ----
    override fun newInstance(o: Any?): Quest = this
    override fun getStage(p: Player): Int = p.questRepository.getStage(this)
    override fun setStage(p: Player, stage: Int) = to(p, stage)
    override fun start(p: Player) = to(p, 10)
    override fun hasRequirements(p: Player) = canStart(p)
    override fun getConfig(p: Player, stage: Int) = intArrayOf(101, p.questRepository.points)
    override fun updateVarps(p: Player) {
        val s = at(p)
        val colour = if (s >= 100) "00ff00" else if (s > 0) "ffff00" else if (Legacy.is_(p, this)) "00ff00" else "ff0000"
        for (b in buttons) p.packetDispatch.sendString("<col=$colour>${quest.questName}</col>", 274, b)
    }
    override fun drawJournal(p: Player, stage: Int) {
        super.drawJournal(p, stage)
        var n = 11
        fun put(text: String, crossed: Boolean = false) {
            var open = false
            for (l in wrap(text, 56)) {
                // A highlighted phrase can run over a line break.
                val shown = (if (open) "!!" else "") + l
                open = shown.lastIndexOf("!!") > shown.lastIndexOf("??")
                line(p, shown, n++, crossed)
            }
        }
        val s = at(p)
        if (s == 0) {
            if (Legacy.is_(p, this)) {
                put("This character already had !!${quest.questName}?? marked as")
                put("complete, so its areas and rewards stay open to you.")
                put("You can still play the quest for its story and rewards.")
                n++
            }
            put(start)
            if (requirements.isNotEmpty()) {
                n++; put("To start this quest I need:")
                for (r in requirements) put(describe(r).replaceFirstChar { it.uppercase() }, met(p, r))
            }
        } else {
            val now = log.lastOrNull { it.first <= s }?.first ?: -1
            for ((st, text) in log) if (st <= s) put(text, st < now || s >= 100)
            extra(p).forEach { put(it) }
            if (s >= 100) { n++; line(p, "<col=FF0000>QUEST COMPLETE!</col>", n++, false) }
        }
        limitScrolling(p, n, true)
    }
    /** Extra objective lines for the current stage, such as items still needed. */
    open fun extra(p: Player): List<String> = emptyList()

    override fun finish(p: Player) = complete(p)
    fun complete(p: Player) {
        if (done(p)) return
        val counted = getStage(p) >= 100
        p.questRepository.questList[index] = 100
        flag(p, KEPT, 100)
        if (!counted) p.questRepository.incrementPoints(questPoints)
        p.questRepository.syncronizeTab(p)
        for (i in 0..17) if (i != 9 && i != 3 && i != 6) p.packetDispatch.sendString("", REWARD_COMPONENT, i)
        val r = Reward(p)
        r.lines += "$questPoints Quest Point" + if (questPoints == 1) "" else "s"
        reward(r)
        p.interfaceManager.open(Component(REWARD_COMPONENT))
        p.packetDispatch.sendString("${p.questRepository.points}", REWARD_COMPONENT, 7)
        p.packetDispatch.sendString("You have completed ${quest.questName}!", REWARD_COMPONENT, 4)
        r.lines.take(7).forEachIndexed { i, t -> drawReward(p, t, 8 + i + if (i >= 1) 1 else 0) }
        if (r.icon > 0) p.packetDispatch.sendItemZoomOnInterface(r.icon, 240, REWARD_COMPONENT, 5)
        p.sendMessage("Congratulations! Quest complete!")
        playJingle(p, intArrayOf(152, 153, 154).random())
        onStage(p, 100)
    }
    override fun toString() = "LwQuest(${quest.questName})"
}

class Reward(val p: Player) {
    val lines = ArrayList<String>()
    var icon = -1
    fun icon(id: Int) { icon = id }
    fun text(t: String) { lines += t }
    fun xp(skill: Int, amount: Number) {
        rewardXP(p, skill, amount.toDouble())
        lines += "%,d %s XP".format(amount.toLong(), Skills.SKILL_NAME[skill])
    }
    fun item(id: Int, n: Int = 1, label: String? = null) {
        p.give(id, n)
        lines += label ?: ((if (n > 1) "%,d x ".format(n) else "") + getItemName(id))
        if (icon < 0) icon = id
    }
}

private const val KEPT = "played-stage"

/** Separates characters that predate the patch from new ones. */
object Legacy {
    const val INDEX = 29999
    /**
     * Game 12.10 supplied the first set of quests. Characters created there had the later ones completed for them,
     * so those also need this second mark (2 = created when the later quests were already playable).
     */
    const val LATER = 29998
    private val later: Set<Int> by lazy { Catalogue.later.map { it.index }.toSet() }
    /** The rule for the first set: residents, and any character without the marker, keep the completed state they had. */
    fun is_(p: Player) = p.questRepository.questList[INDEX] != 2
    /** True when [q] was already completed for this character. Residents and unmarked characters keep everything. */
    fun is_(p: Player, q: LwQuest) = stages(p.questRepository.questList, q.index)
    @JvmStatic fun stages(m: Map<Int, Int>, index: Int) = m[INDEX] != 2 || (index in later && m[LATER] != 2)
    fun login(p: Player) {
        if (p.isArtificial) return
        val m = p.questRepository.questList
        if (m.containsKey(INDEX)) return
        val file = java.io.File(core.ServerConstants.PLAYER_SAVE_PATH + p.name + ".json")
        val fresh = !file.exists() || (!getAttribute(p, "tutorial:complete", false) && p.skills.totalLevel <= 60)
        m[INDEX] = if (fresh) 2 else 1
        m[LATER] = m.getValue(INDEX)
        p.questRepository.syncPoints()
    }
}
