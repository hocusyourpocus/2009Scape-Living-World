package local.quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.EmptyPlugin
import core.game.dialogue.FacialExpression
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import kotlin.coroutines.*

typealias Face = FacialExpression
private val CHOICES = intArrayOf(228, 230, 232, 234)

/**
 * A conversation or short scripted scene, written top to bottom.
 * Walking away or closing the chatbox abandons whatever has not been said yet, as in the original game.
 */
class Talk(val p: Player, val n: NPC?, private val script: suspend Talk.() -> Unit) : DialogueFile() {
    private var next: Continuation<Int>? = null
    private var begun = false
    private var waiting = false
    private var over = false
    private var options = 0

    override fun handle(componentID: Int, buttonID: Int) {
        if (over) { shut(); return }
        if (!begun) {
            begun = true
            script.startCoroutine(this, object : Continuation<Unit> {
                override val context: CoroutineContext = EmptyCoroutineContext
                override fun resumeWith(result: Result<Unit>) {
                    over = true
                    result.exceptionOrNull()?.printStackTrace()
                    if (!waiting) shut()
                    p.unlock()
                }
            })
            return
        }
        // A late click on the previous page must not pick an answer the player never read.
        val choosing = componentID in CHOICES
        if ((options > 0) != choosing || options > 0 && buttonID !in 1..options) return
        options = 0
        val c = next ?: return
        next = null
        c.resume(buttonID)
    }
    private fun shut() {
        val i = p.dialogueInterpreter
        if (i.dialogue?.file === this) i.close()
    }
    private suspend fun pause(): Int = suspendCoroutine { next = it }

    private suspend fun pages(text: String, show: (Array<String>) -> Unit) {
        for (page in wrap(text).chunked(4)) { show(page.toTypedArray()); pause() }
    }
    /** The character being spoken to says something. */
    suspend fun npc(text: String, face: FacialExpression? = null) =
        pages(text) { interpreter!!.sendDialogues(n, face ?: calm(n!!.id), *it) }
    /** Another character says something. */
    suspend fun npc(id: Int, text: String, face: FacialExpression? = null) =
        pages(text) { interpreter!!.sendDialogues(id, face ?: calm(id), *it) }
    /** Expression used when a line gives none, for creatures whose chat heads need the older set. */
    var mood: FacialExpression? = null
    private fun calm(id: Int) = mood ?: if (id > 8591) FacialExpression.OLD_NORMAL else FacialExpression.FRIENDLY
    /** The player says something. */
    suspend fun me(text: String, face: FacialExpression? = null) =
        pages(text) { interpreter!!.sendDialogues(p, face, *it) }
    /** Narration. */
    suspend fun say(text: String) = pages(text) { interpreter!!.sendDialogue(*it) }
    suspend fun item(id: Int, text: String) { sendItemDialogue(p, id, text); pause() }
    /** Offers choices in the original order and returns the number picked, from 1. The player speaks the choice. */
    suspend fun ask(vararg o: String, title: String = "Select an Option", speak: Boolean = true): Int {
        if (o.size == 1) { if (speak) me(o[0]); return 1 }
        interpreter!!.sendOptions(title, *o)
        options = o.size
        val r = pause()
        if (speak) me(o[r - 1])
        return r
    }
    /** Closes the chatbox and carries on after a delay, holding the player in place. */
    suspend fun wait(ticks: Int) {
        waiting = true
        shut()
        p.lock(ticks + 2)
        val me = this
        GameWorld.Pulser.submit(object : Pulse(maxOf(1, ticks)) {
            override fun pulse(): Boolean {
                if (!p.isActive) return true
                waiting = false
                val c = next ?: return true
                next = null
                val plugin = EmptyPlugin(p, me)
                p.dialogueInterpreter.dialogue = plugin
                (plugin as core.game.dialogue.DialoguePlugin).file = me
                me.dialoguePlugin = plugin
                c.resume(0)
                return true
            }
        })
        pause()
    }
    suspend fun walk(x: Int, y: Int, ticks: Int) {
        forceWalk(p, core.game.world.map.Location.create(x, y, p.location.z), "smart"); wait(ticks)
    }
    suspend fun anim(id: Int, ticks: Int = 2) { animate(p, id); wait(ticks) }
    suspend fun input(prompt: String, numeric: Boolean = false): Any {
        var v: Any = ""
        waiting = true; shut(); waiting = false
        val me = this
        sendInputDialogue(p, numeric, prompt) { r ->
            v = r
            val plugin = EmptyPlugin(p, me); p.dialogueInterpreter.dialogue = plugin; (plugin as core.game.dialogue.DialoguePlugin).file = me; me.dialoguePlugin = plugin
            val c = next; next = null; c?.resume(0)
        }
        pause()
        return v
    }
}

fun talk(p: Player, n: NPC?, s: suspend Talk.() -> Unit): Boolean {
    p.dialogueInterpreter.close()
    val t = Talk(p, n, s)
    if (n != null) { p.dialogueInterpreter.open(t, n); n.setDialoguePlayer(p); n.walkingQueue.reset() }
    else p.dialogueInterpreter.open(t)
    return true
}
/** Hands the click over to the character's everyday conversation once this one has closed. */
fun usual(p: Player, n: NPC) = later(1) { if (p.isActive) p.dialogueInterpreter.open(n.id, n) }
/** A scripted action with no other speaker. */
fun scene(p: Player, s: suspend Talk.() -> Unit) = talk(p, null, s)

/** Breaks text into chatbox lines, ignoring colour tags when measuring. */
fun wrap(text: String, limit: Int = 52): List<String> {
    val out = ArrayList<String>(); val line = StringBuilder(); var n = 0
    for (word in text.split(" ")) {
        val w = word.replace(Regex("<[^>]*>|!!|\\?\\?"), "").length
        if (n > 0 && n + 1 + w > limit) { out += line.toString(); line.clear(); n = 0 }
        if (n > 0) { line.append(' '); n++ }
        line.append(word); n += w
    }
    if (line.isNotEmpty()) out += line.toString()
    return out
}
