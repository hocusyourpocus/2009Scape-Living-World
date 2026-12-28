package local.quests

import core.api.LoginListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.QuestRepository

/** Installs the quests. Called by AutoCompletedQuest once every ordinary plugin has loaded. */
object QuestPatch {
    val all: List<LwQuest> = Catalogue.quests
    @JvmStatic fun install() {
        for (q in all) {
            check(!QuestRepository.getQuests().containsKey(q.quest)) { "Quest already registered: ${q.quest}" }
            QuestRepository.register(q)
        }
        val on = Hooks()
        for (q in all) q.hooks(on)
        println("[Quest Patch] ${all.size} playable quests, ${Hooks.count} interactions")
    }
    @JvmStatic fun access(stages: Map<Int, Int>, index: Int): Int =
        if (Legacy.stages(stages, index)) 100 else stages[index] ?: 0
}

/** Found and registered by the server's own content scan. */
class QuestLogin : LoginListener {
    override fun login(player: Player) {
        if (player.isArtificial) return
        Legacy.login(player)
        if (QuestPatch.all.count { it.restore(player) } > 0) player.questRepository.syncPoints()
        QuestPatch.all.forEach { it.onLogin(player) }
    }
}
