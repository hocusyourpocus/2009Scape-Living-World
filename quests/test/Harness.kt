package lwqtest

import core.api.*
import core.cache.crypto.*
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.PlayerDetails
import core.game.node.entity.skill.Skills
import core.game.node.item.*
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.*
import core.game.world.repository.Repository
import core.net.IoSession
import core.net.packet.*
import core.net.packet.`in`.Packet
import local.quests.*
import java.io.File
import java.nio.ByteBuffer
import kotlin.coroutines.*

class Fail(m: String) : RuntimeException(m)

class Sess(val out: (Int, String) -> Unit) : IoSession(null, null) {
    init { setIsaacPair(ISAACPair(ISAACCipher(IntArray(4)), ISAACCipher(IntArray(4)))) }
    override fun write(c: Any?, i: Boolean) { (c as? IoBuffer)?.let { b ->
        val bb = b.toByteBuffer().duplicate(); val n = bb.position(); val a = ByteArray(n); bb.position(0); bb.get(a)
        val s = StringBuilder(); var best = ""
        for (x in a) { if (x in 32..126) s.append(x.toInt().toChar()) else { if (s.length > best.length) best = s.toString(); s.clear() } }
        if (s.length > best.length) best = s.toString()
        if (best.length > 2) out(b.opcode(), best)
    } }
    override fun write(c: Any?) = write(c, true)
    override fun queue(b: ByteBuffer?) {}
    override fun write() {}
    override fun disconnect() {}
}

/** Drives one synthetic (non-bot) player through real packets, one server tick at a time. */
class T(val name: String) {
    val names = content.data.Quests.values().map { it.questName }.toSet()
    lateinit var p: Player
    var checks = 0; var next: Continuation<Unit>? = null; var until: () -> Boolean = { true }; var left = 0; var timeout = ""
    val lines = ArrayList<String>(); val msgs = ArrayList<String>()
    val transcript = File("transcripts").apply { mkdirs() }.resolve("$name.txt").printWriter()

    fun note(s: String) { transcript.println(s); transcript.flush() }
    fun login(user: String): Player {
        val d = PlayerDetails(user)
        d.session = Sess { op, s -> val t = s.replace(Regex("<[^>]*>"), ""); if (t.isNotBlank() && t != "Settlement" && op in intArrayOf(70, 171) && t !in names) { synchronized(msgs) { msgs += t }; if (op == 70 || true) note("   . $t") } }
        val pl = Player(d)
        core.game.node.entity.player.info.login.PlayerParser.parse(pl)?.let { parser ->
            Legacy.login(pl); QuestPatch.all.forEach { it.onLogin(pl) }
            parser.runContentHooks()
        }
        d.saveParsed = true
        pl.location = pl.location ?: Location.create(3222, 3218, 0)
        Repository.addPlayer(pl); pl.isActive = true
        try { pl.isPlaying = true } catch (e: Throwable) {}
        RegionManager.move(pl)
        pl.updateSceneGraph(true)
        core.game.node.entity.player.info.login.LoginConfiguration.configureGameWorld(pl)
        pl.session.lastPing = Long.MAX_VALUE
        pl.setAttribute("logged-in-fully", true)
        pl.setAttribute("/save:tutorial:complete", true)
        p = pl
        return pl
    }
    fun max(v: Int = 99) { for (i in 0 until 24) { p.skills.setStaticLevel(i, v); p.skills.setLevel(i, v); p.skills.addExperience(i, 0.0) }; p.skills.updateCombatLevel(); p.fullRestore() }
    suspend fun wait(n: Int) { var k = n; until("wait", n + 2) { k-- <= 0 } }
    suspend fun until(what: String, ticks: Int = 60, c: () -> Boolean) = suspendCoroutine<Unit> { until = c; left = ticks; timeout = what; next = it }
    fun ok(c: Boolean, what: String) { checks++; note((if (c) "PASS " else "FAIL ") + what); if (!c) throw Fail(what) }
    /** Playing as someone who already had every quest: they keep their points and are let in everywhere. */
    val oldHand get() = Legacy.is_(p, QuestPatch.all.first { it.key == name })
    fun points(before: Int, n: Int) = ok(p.questRepository.points == before + if (oldHand) 0 else n, if (oldHand) "no points counted twice" else "$n quest points")
    fun q(k: LwQuest) = k.at(p)
    fun stage(k: LwQuest, s: Int) = ok(k.at(p) == s, "${k.key} stage is $s (was ${k.at(p)})")
    fun has(id: Int, n: Int = 1) = ok(p.inventory.getAmount(id) >= n, "carrying $n x ${getItemName(id)}")
    fun hasNot(id: Int) = ok(p.inventory.getAmount(id) == 0, "not carrying ${getItemName(id)}")
    fun give(id: Int, n: Int = 1) { ok(p.inventory.add(Item(id, n)), "test gave $n x ${getItemName(id)}") }
    fun clearInv() = p.inventory.clear()
    fun clearInvExcept(vararg keep: Int) { for (i in p.inventory.toArray().filterNotNull()) if (i.id !in keep) p.inventory.remove(i) }
    suspend fun tele(x: Int, y: Int, z: Int = 0) { note("-- moved by test to $x,$y,$z"); close(); p.pulseManager.clear(); p.walkingQueue.reset(); p.properties.teleportLocation = Location.create(x, y, z); wait(3); ok(p.location == Location.create(x, y, z), "arrived ${p.location}") }
    suspend fun walk(x: Int, y: Int, max: Int = 60) { PacketProcessor.enqueue(Packet.WorldspaceWalk(p, x, y, true)); var n = 0; until("walk to $x,$y from ${p.location}", max) { if (++n % 6 == 0 && idle() && (p.location.x != x || p.location.y != y)) PacketProcessor.enqueue(Packet.WorldspaceWalk(p, x, y, true)); p.location.x == x && p.location.y == y } } // clicks again after being stopped, as a player would
    fun at(x: Int, y: Int, z: Int = 0, d: Int = 0) = ok(p.location.z == z && p.location.withinDistance(Location.create(x, y, z), d), "at $x,$y,$z (is ${p.location})")
    suspend fun close() { if (p.interfaceManager.isOpened) PacketProcessor.enqueue(Packet.CloseIface(p)); p.dialogueInterpreter.close(); p.interfaceManager.closeChatbox(); wait(1) }
    fun chat(): Int = p.interfaceManager.chatbox?.id ?: -1
    fun isTalking() = p.dialogueInterpreter.dialogue != null
    fun idle() = !p.pulseManager.hasPulseRunning() && !p.locks.isMovementLocked && !p.locks.isInteractionLocked && !p.walkingQueue.isMoving
    fun findNpc(id: Int): NPC = Repository.npcs.filterNotNull().filter { (it.id == id || it.getShownNPC(p).id == id) && it.location.z == p.location.z && it.location.withinDistance(p.location, 25) && it.isActive }.minByOrNull { it.location.getDistance(p.location) } ?: throw Fail("no npc $id near ${p.location}")
    private fun optIndex(n: Node, opt: String): Int = n.interaction.options.indexOfFirst { it != null && it.name.equals(opt, true) }.also { if (it < 0) throw Fail("no option $opt on $n: ${n.interaction.options.map { o -> o?.name }}") }
    suspend fun npc(id: Int, opt: String = "Talk-to") {
        // People wander, and one that steps behind a wall has to be clicked again, as a player would.
        for (tries in 1..4) { synchronized(msgs) { msgs.removeAll { it.contains("I can't reach that") } }; click(id, opt); if (isTalking() || synchronized(msgs) { msgs.none { it.contains("I can't reach that") } }) return; wait(6) }
    }
    private suspend fun click(id: Int, opt: String) { val n = findNpc(id); note("> $opt ${n.name}"); PacketProcessor.enqueue(Packet.NpcAction(p, optIndex(n.getShownNPC(p), opt), n.index)); settle() }
    /** Clicks scenery and waits for the player to arrive and act. */
    suspend fun obj(id: Int, x: Int, y: Int, opt: String) {
        val o = RegionManager.getObject(p.location.z, x, y, id) ?: RegionManager.getObject(p.location.z, x, y) ?: throw Fail("no object $id at $x,$y,${p.location.z}")
        note("> $opt ${o.getChild(p).name} (${o.id}) at $x,$y")
        PacketProcessor.enqueue(Packet.SceneryAction(p, optIndex(o.getChild(p), opt), o.id, x, y)); settle()
    }
    suspend fun obj(id: Int, opt: String) { val o = findObj(id); obj(o.id, o.location.x, o.location.y, opt) }
    fun findObj(id: Int): Scenery {
        val l = p.location; var best: Scenery? = null; var bd = 1e9
        for (dx in -15..15) for (dy in -15..15) for (o in objs(l.x + dx, l.y + dy, l.z)) if (o.id == id || o.getChild(p).id == id) { val d = Math.hypot(dx.toDouble(), dy.toDouble()); if (d < bd) { bd = d; best = o } }
        return best ?: throw Fail("no object $id near $l")
    }
    fun objs(x: Int, y: Int, z: Int): List<Scenery> = (0..0).mapNotNull { RegionManager.getObject(z, x, y) }
    fun slot(id: Int) = p.inventory.getSlot(Item(id)).also { if (it < 0) throw Fail("test does not hold ${getItemName(id)}") }
    suspend fun use(item: Int, objId: Int, x: Int, y: Int) { val o = RegionManager.getObject(p.location.z, x, y, objId) ?: RegionManager.getObject(p.location.z, x, y) ?: throw Fail("no object $objId at $x,$y"); note("> use ${getItemName(item)} on ${o.getChild(p).name}"); PacketProcessor.enqueue(Packet.UseWithScenery(p, item, slot(item), o.id, x, y)); settle() }
    suspend fun use(item: Int, objId: Int) { val o = findObj(objId); use(item, o.id, o.location.x, o.location.y) }
    suspend fun useNpc(item: Int, id: Int) {
        for (tries in 1..4) {
            synchronized(msgs) { msgs.removeAll { it.contains("I can't reach that") } }
            val n = findNpc(id); note("> use ${getItemName(item)} on ${n.name}"); PacketProcessor.enqueue(Packet.UseWithNpc(p, item, n.index, 149, slot(item))); settle()
            if (synchronized(msgs) { msgs.none { it.contains("I can't reach that") } }) return; wait(6)
        }
    }
    suspend fun mix(a: Int, b: Int) { note("> use ${getItemName(a)} on ${getItemName(b)}"); val sb = if (a == b) p.inventory.toArray().indexOfLast { it?.id == b } else slot(b); PacketProcessor.enqueue(Packet.UseWithItem(p, a, b, slot(a), sb, 149, 149, 0, 0)); settle() }
    suspend fun item(id: Int, opt: String) { val i = p.inventory.get(slot(id)); note("> $opt ${i.name}"); PacketProcessor.enqueue(Packet.ItemAction(p, optIndex(i, opt), id, slot(id), 149, 0)); settle() }
    suspend fun equip(id: Int) { val i = p.inventory.get(slot(id)); val o = i.interaction.options.first { it != null && it.name.lowercase() in listOf("wield", "wear", "equip") }.name; item(id, o); ok(inEquipment(p, id), "wearing ${i.name}") }
    suspend fun take(id: Int, x: Int, y: Int) { note("> take ${getItemName(id)}"); PacketProcessor.enqueue(Packet.GroundItemAction(p, 2, id, x, y)); settle() }
    suspend fun take(id: Int) {
        val g = GroundItemManager.getItems().filter { it.id == id && it.location.z == p.location.z && it.location.withinDistance(p.location, 20) }.minByOrNull { it.location.getDistance(p.location) } ?: throw Fail("no ${getItemName(id)} on the ground near ${p.location}")
        take(id, g.location.x, g.location.y); has(id)
    }
    /** Casts a modern spell on an item lying on the ground. */
    suspend fun castGround(spell: Int, id: Int, x: Int, y: Int) { note("> cast spell $spell on ${getItemName(id)}"); PacketProcessor.enqueue(Packet.ComponentGroundItemAction(p, 192, spell, -1, id, x, y)); settle(); wait(6) }
    suspend fun settle() { wait(1); until("action at ${p.location} (talking=${isTalking()})", 80) { isTalking() || idle() || p.interfaceManager.isOpened }; wait(1) }
    suspend fun button(iface: Int, child: Int, slot: Int = -1, item: Int = -1, op: Int = 155) { PacketProcessor.enqueue(Packet.IfAction(p, op, 0, iface, child, slot, item)); wait(2) }
    suspend fun type(v: Any) { PacketProcessor.enqueue(Packet.InputPromptResponse(p, v)); wait(2) }

    /** Clicks through a conversation using the given choice numbers, in order. All of them must be used. */
    suspend fun say(vararg picks: Int, partial: Boolean = false) {
        var k = 0; var guard = 0; var quiet = 0
        until("conversation to open (last: ${msgs.takeLast(3)})", 25) { isTalking() }
        while (guard++ < 600) {
            if (!isTalking()) { if (idle() || quiet++ > 60) { wait(1); if (!isTalking()) break } else wait(1); continue }
            quiet = 0
            val c = chat()
            if (c in intArrayOf(228, 230, 232, 234)) {
                if (k >= picks.size) { if (partial) return; throw Fail("unexpected choice: ${msgs.takeLast(6)}") }
                val n = picks[k++]; if (n > (c - 224) / 2) throw Fail("choice $n not offered: ${msgs.takeLast(6)}")
                note("   > choice $n"); PacketProcessor.enqueue(Packet.ContinueOption(p, c, n + 1, -1, 132))
            } else PacketProcessor.enqueue(Packet.ContinueOption(p, c, if (c in 241..244) c - 237 else 3, -1, 132))
            wait(1)
        }
        if (guard >= 600) throw Fail("conversation never ended: chatbox=${chat()} hp=${p.skills.lifepoints} combat=${p.inCombat()} near=${findLocalNPCs(p.location, 6).map { it.name + it.id + it.properties.combatPulse.isAttacking }}")
        ok(k == picks.size, "all ${picks.size} choices used")
    }
    suspend fun talk(id: Int, vararg picks: Int) { npc(id); say(*picks) }
    /** Kills the player's current quest opponent with ordinary damage events. */
    suspend fun kill(maxTicks: Int = 200, fair: Boolean = true) {
        val f = p.getAttribute<Foe?>("lwq:foe") ?: throw Fail("no quest opponent")
        note("> fight ${f.name}")
        ok(!f.isAttackable(Player(PlayerDetails("someone")), core.game.node.entity.combat.CombatStyle.MELEE, false), "only the quest player can attack ${f.name}")
        if (fair) {
            val hp = f.skills.lifepoints; p.skills.lifepoints = 99; var hurt = false; var struck = false; var t = 0
            PacketProcessor.enqueue(Packet.NpcAction(p, optIndex(f, "Attack"), f.index))
            until("${f.name} and the player to exchange blows (foe hp ${f.skills.lifepoints}/$hp, player hit=$hurt)", 150) {
                if (f.dead || f.skills.lifepoints < hp) struck = true
                if (p.skills.lifepoints < 99) hurt = true
                if (f.properties.combatPulse.isAttacking) t += 0
                if (p.skills.lifepoints < 50) p.skills.lifepoints = 99
                t++
                struck && (hurt || t > 25) }
            ok(struck, "the player can hurt ${f.name}"); note("   ${f.name} hurt the player: $hurt")
        }
        var n = 0
        while (!f.dead && n++ < maxTicks / 2) { p.skills.lifepoints = p.skills.maximumLifepoints; f.impactHandler.manualHit(p, 15, core.game.node.entity.combat.ImpactHandler.HitsplatType.NORMAL); wait(2) }
        ok(f.dead, "${f.name} defeated"); wait(4)
    }
    fun said(t: String) = ok(synchronized(msgs) { msgs.takeLast(60).any { it.contains(t, true) } }, "text shown: $t")
    fun forget() = synchronized(msgs) { msgs.clear() }
    /** Saves the character, removes it from the world, and loads it again from disk. */
    suspend fun relog() {
        close(); val name = p.name; note("-- relog"); val old = p
        core.game.node.entity.player.info.login.PlayerSaver(old).save()
        old.finishClear(); Repository.removePlayer(old); wait(2)
        login(name); wait(2)
    }
    suspend fun finished(k: LwQuest) { stage(k, 100); ok(p.questRepository.isComplete(k.quest), "world sees ${k.key} as complete"); wait(1); close(); k.drawJournal(p, 100) }
}

/** The test for one quest. */
abstract class QuestTest(val quest: LwQuest) { abstract suspend fun T.play(); open val legacy = false }

object Main {
    @JvmStatic fun main(a: Array<String>) {
        val want = (System.getProperty("lwq.only") ?: "").split(",").filter { it.isNotBlank() }
        core.Server.main(arrayOf())
        Thread { var last = -1; while (true) { Thread.sleep(8000); if (GameWorld.ticks == last && System.getProperty("lwq.dump") == null) { println("LWQ STALLED"); Thread.sleep(200); Runtime.getRuntime().halt(3) }; last = GameWorld.ticks } }.apply { isDaemon = true }.start()
        GameWorld.Pulser.submit(object : Pulse(1) {
            var up = 0; var list: Iterator<QuestTest>? = null; var t: T? = null; var cur: QuestTest? = null; var good = 0; var bad = 0; var began = 0L
            override fun pulse(): Boolean {
                if (QuestPatch.all.isEmpty() || !core.game.node.entity.player.link.quest.QuestRepository.getQuests().values.any { it is LwQuest }) return false
                if (up++ < 5) return false
                if (System.getProperty("lwq.dump") != null) { dump(); Runtime.getRuntime().halt(0) }
                if (list == null) list = Tests.all.filter { want.isEmpty() || it.quest.key in want }.iterator()
                val x = t
                if (x != null && x.next != null) {
                    var hit = false
                    try { hit = x.until() } catch (e: Throwable) { hit = true }
                    if (hit) { val c = x.next!!; x.next = null; c.resume(Unit) }
                    else if (--x.left <= 0) { val c = x.next!!; x.next = null; c.resumeWithException(Fail("timed out: ${x.timeout}")) }
                    return false
                }
                if (x != null) return false
                if (!list!!.hasNext()) { println("LWQ DONE pass=$good fail=$bad"); Runtime.getRuntime().halt(if (bad > 0) 1 else 0) }
                val c = list!!.next(); cur = c; began = System.currentTimeMillis()
                val tt = T(c.quest.key); t = tt
                val body: suspend T.() -> Unit = {
                    login("lwq" + c.quest.key.take(8)); val mode = System.getProperty("lwq.legacy") ?: if (c.legacy) "1" else "" // "1": from before the quests, "1210": made on Game 12.10
                    p.questRepository.questList[Legacy.INDEX] = if (mode == "1") 1 else 2
                    when (mode) { "" -> p.questRepository.questList[Legacy.LATER] = 2; "1" -> p.questRepository.questList[Legacy.LATER] = 1; else -> p.questRepository.questList.remove(Legacy.LATER) }
                    p.location = Location.create(3222, 3218, 0); max(); 
                    for (r in c.quest.requirements) grant(this, r)
                    p.questRepository.syncPoints()
                    if (p.questRepository.points < 200) p.questRepository.incrementPoints(200)
                    c.quest.drawJournal(p, 0)
                    val me = this; with(c) { me.play() }
                    if (c.quest.at(p) == 100) { relog(); ok(c.quest.at(p) == 100, "completion kept after saving and loading") }
                }
                body.startCoroutine(tt, object : Continuation<Unit> {
                    override val context: CoroutineContext = EmptyCoroutineContext
                    override fun resumeWith(r: Result<Unit>) {
                        val e = r.exceptionOrNull()
                        val dt = System.currentTimeMillis() - began
                        if (e == null) { good++; println("LWQ PASS ${c.quest.key} checks=${tt.checks} ms=$dt") }
                        else { bad++; println("LWQ FAIL ${c.quest.key} after ${tt.checks} checks: ${e.message} at ${try { tt.p.location } catch (z: Throwable) { null }} stage ${try { c.quest.at(tt.p) } catch (z: Throwable) { null }} last=${tt.msgs.takeLast(4)}"); if (e !is Fail) e.printStackTrace(); else println("   " + e.stackTrace.filter { it.className.startsWith("lwqtest") && !it.className.contains("lwqtest.T") }.take(2)) }
                        try { tt.p.finishClear(); Repository.removePlayer(tt.p) } catch (z: Throwable) {}
                        t = null
                    }
                })
                return false
            }
        })
    }
    fun grant(t: T, r: core.game.requirement.Requirement) {
        if (r is core.game.requirement.QuestReq) {
            val q = core.game.node.entity.player.link.quest.QuestRepository.getQuests()[r.questReq.quest] ?: return
            t.p.questRepository.questList[q.index] = 100
            for (x in r.questReq.requirements) grant(t, x)
        }
    }
    fun dump() {
        java.io.DataOutputStream(File("clip.bin").outputStream().buffered(1 shl 20)).use { o ->
            for (rx in 0..127) for (ry in 0..255) {
                val id = (rx shl 8) or ry
                val r = try { RegionManager.forId(id).also { Region.load(it) } } catch (e: Throwable) { continue }
                if (!r.isLoaded) continue
                val f = RegionManager.getFlags(id, false)
                if (f.all { it == -1 || it == 0 }) continue
                o.writeInt(id); for (v in f) o.writeInt(v)
            }
        }
        println("LWQ DUMPED")
    }
}
