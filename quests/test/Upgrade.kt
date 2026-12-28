package lwqtest

import core.game.node.entity.player.Player
import core.game.node.entity.player.info.PlayerDetails
import core.game.node.entity.player.info.login.PlayerParser
import core.game.node.entity.player.info.login.PlayerSaver
import core.game.node.entity.player.link.quest.QuestRepository
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import java.util.function.Consumer

/** Loads, reports and saves one character with the real login listeners. Runs on any game version, with or without the quests. */
object Upgrade {
    @JvmStatic fun main(a: Array<String>) {
        core.Server.main(arrayOf())
        GameWorld.Pulser.submit(object : Pulse(10) {
            override fun pulse(): Boolean {
                try { for (job in a) one(job.substringBefore(':'), job.substringAfter(':', "").split(',').filter { it.isNotBlank() }) }
                catch (e: Throwable) { println("UPG ERROR $e"); e.printStackTrace() }
                println("UPG END"); Runtime.getRuntime().halt(0); return true
            }
        })
    }
    fun one(name: String, steps: List<String>) {
        val d = PlayerDetails(name); d.session = Sess { _, _ -> }
        val p = Player(d)
        val parser = PlayerParser.parse(p)
        if (p.location == null) p.location = Location.create(3222, 3218, 0)
        GameWorld.loginListeners.forEach(Consumer { it.login(p) })
        parser?.runContentHooks()
        d.saveParsed = true
        core.game.world.repository.Repository.addPlayer(p); p.isActive = true
        try { p.isPlaying = true } catch (e: Throwable) {}
        core.game.world.map.RegionManager.move(p); p.updateSceneGraph(true)
        core.game.node.entity.player.info.login.LoginConfiguration.configureGameWorld(p)
        for (s in steps) when (s) {
            "adult" -> { p.setAttribute("/save:tutorial:complete", true); for (i in 0 until 24) { p.skills.setStaticLevel(i, 80); p.skills.setLevel(i, 80) } }
            else -> UpgradeSteps.run(p, s)
        }
        val r = p.questRepository
        val quests = QuestRepository.getQuests().values.sortedBy { it.index }
        // Quest slots from 20000 up are the ones the base game does not have.
        val open = quests.filter { it.index >= 20000 }.filter { r.getStage(it) < 100 }.joinToString(" ") { "${it.quest.name}=${r.getStage(it)}" }
        println("UPG $name points=${r.points} complete=${quests.count { r.getStage(it) >= 100 }}/${quests.size} items=${p.inventory.toArray().filterNotNull().joinToString { "${it.id}x${it.amount}" }} open=[$open]")
        if (QuestRepository.getQuests().values.any { it.javaClass.name.startsWith("local.quests.") }) UpgradeSteps.show(p)
        PlayerSaver(p).save()
        p.finishClear(); core.game.world.repository.Repository.removePlayer(p)
    }
}
object UpgradeSteps {
    fun run(p: Player, s: String) {
        val q = local.quests.QuestPatch.all.first { it.key == s.substringBefore('=') }
        val v = s.substringAfter('=')
        if (v == "done") q.complete(p) else q.to(p, v.toInt())
        q.flag(p, "probe", 7)
    }
    fun show(p: Player) = println("UPG   played: marks=${p.questRepository.questList[29999]}/${p.questRepository.questList[29998]} " + local.quests.QuestPatch.all.filter { it.at(p) > 0 }.joinToString(" ") { "${it.key}=${it.at(p)}/probe${it.flag(p, "probe")}" })
}
