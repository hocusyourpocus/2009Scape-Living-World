package local.quests.content

import content.data.Quests
import core.api.*
import core.game.event.EventHook
import core.game.event.NPCKillEvent
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.shops.Shop
import core.game.shops.ShopItem
import local.quests.*

object ShadesOfMortton : LwQuest(Quests.SHADES_OF_MORTTON, 3, 110), EventHook<NPCKillEvent> {
    override val key = "shades"
    override val start = "Search the shelf in the ruined house in south-west !!Mort'ton?? and read the diary."
    override val log = listOf(
        10 to "Mix ashes into unfinished tarromin potions. Try Serum 207 on !!Razmire?? in the shop.",
        20 to "Kill five Loar shades and bring all five remains to !!Razmire??.",
        30 to "Give a dose and a sample to !!Ulsquire?? in the house east of the shop.",
        40 to "Ask Ulsquire about the bones and the temple.",
        50 to "Repair the temple to the north-east. Light the altar and bless olive oil in the flame.",
        60 to "Oil logs and lay them on a funeral pyre west of town. Add Loar remains and light it.",
        70 to "Tell Ulsquire about the spirit I saw.",
        100 to "I restored the fire of Flamtaer and showed Mort'ton how to free its dead.")

    private const val BOOK = 3395
    private const val BONES = 3396
    private const val RAZ = 1253
    private const val ULS = 1251
    private val serum = ids(3408, 3410, 3412, 3414)
    private val permanent = ids(3416, 3417, 3418, 3419)
    private val oil = ids(3422, 3424, 3426, 3428)
    private val sacred = ids(3430, 3432, 3434, 3436)

    override fun extra(p: Player) = when (at(p)) {
        20 -> listOf("Shades slain: ${flag(p, "kills")}/5.")
        50 -> listOf("Temple repairs: ${flag(p, "repair")}%. Sanctity: ${flag(p, "sanctity")}%.")
        else -> emptyList()
    }

    override fun reward(r: Reward) {
        r.icon(3432)
        r.xp(Skills.HERBLORE, 2000)
        r.xp(Skills.CRAFTING, 2000)
        r.text("Shade burning and access to the catacombs")
    }

    override fun onLogin(p: Player) {
        if (has(p, "site")) later(2) { if (p.isActive) reclaim(p) }
        p.unhook(this)
        p.hook(NPCKillEvent::class.java, this)
    }

    override fun process(entity: Entity, event: NPCKillEvent) {
        val p = entity as? Player ?: return
        if (event.npc.id !in 1240..1241 || at(p) != 20) return
        val count = flag(p, "kills")
        if (count < 5) {
            flag(p, "kills", count + 1)
            p.msg("Loar shades slain for Razmire: ${count + 1}/5.")
        }
    }

    override fun hooks(on: Hooks) {
        // Private catalogue entries let the server restock both shops.
        core.game.shops.Shops.shopsById[-2 * index] = general
        core.game.shops.Shops.shopsById[-2 * index - 1] = builders
        spawnItem(229, 3482, 3279)
        spawnItem(229, 3483, 3279)
        on.obj(4066, opt = "search") { p, _ -> p.tell("Someone has gnawed the arrow pointing to Mort'ton.") }
        on.obj(4062, opt = "search") { p, o ->
            if (o.location != at(3481, 3279)) return@obj false
            if (p.owns(BOOK)) p.msg("The shelf is bare.")
            else if (p.room()) {
                p.give(BOOK)
                p.msg("A book comes away with the mould. Herbi Flax has signed the cover.")
            }
            true
        }
        on.obj(4064, opt = "search") { p, o ->
            if (o.location != at(3482, 3278)) return@obj false
            if (has(p, "herbs")) p.msg("Only splinters remain.")
            else if (p.room(3)) {
                p.give(203, 2)
                p.give(1533)
                flag(p, "herbs", 1)
            }
            true
        }
        on.item(BOOK, opt = "read") { p, _ -> scene(p) {
            say("Flax's diary. Day six. The temple fire is out. This morning my neighbour tried to eat the latch off my gate.")
            if (at(p) == 0 && checkStart(p)) to(p, 10)
            say("Trial 207. Tarromin in water, then cold ashes. Razmire remembered my name for a little while. Tomorrow I'll try the flame at Flamtaer, if it ever burns again.")
        } }
        on.useOnObj(ids(229), ids(4063)) { p, _, _ -> p.swap(229, 227) }
        on.useOnItem(592, 227) { p, _, _ -> combine(p, 592, 227, 3406) }
        for ((a, b) in listOf(95 to 592, 3406 to 253)) on.useOnItem(a, b) { p, _, _ ->
            when {
                at(p) == 0 && !p.questRepository.isComplete(quest) -> p.tell("You haven't learned this formula.")
                p.now(Skills.HERBLORE) < 15 -> p.tell("You need 15 Herblore.")
                else -> {
                    if (combine(p, a, b, 3410)) rewardXP(p, Skills.HERBLORE, 50.0)
                    true
                }
            }
        }
        on.useOnNpc(serum + permanent, ids(RAZ, ULS)) { p, i, n ->
            if (!local(n) || at(p) == 0 && !p.questRepository.isComplete(quest)) return@useOnNpc false
            val doses = if (i.id in serum) serum else permanent
            if (has(p, "cured${n.id}")) return@useOnNpc p.tell("Their eyes are already clear.")
            if (!p.swap(i.id, doses.getOrElse(doses.indexOf(i.id) + 1) { 229 })) return@useOnNpc true
            if (i.id in permanent) flag(p, "cured${n.id}", 1)
            else p.setAttribute("shades:${n.id}", System.currentTimeMillis() + 180000L)
            speak(p, n)
        }
        val villagers = ids(1257, 1258, 1261, 1262)
        on.useOnNpc(serum + permanent, villagers) { p, i, n ->
            if (!p.questRepository.isComplete(quest) || n.inCombat()) return@useOnNpc false
            val doses = if (i.id in serum) serum else permanent
            if (p.swap(i.id, doses.getOrElse(doses.indexOf(i.id) + 1) { 229 })) {
                val form = ids(1255, 1256, 1259, 1260)[villagers.indexOf(n.id)]
                transformNpc(n, form, if (i.id in serum) 100 else 500)
                p.msg("The villager blinks and lets go of your sleeve.")
            }
            true
        }
        on.npc(RAZ, ULS) { p, n ->
            if (!local(n) || !awake(p, n)) false else speak(p, n)
        }
        on.useOnNpc(ids(BONES), ids(RAZ, ULS)) { p, _, n ->
            local(n) && awake(p, n) && speak(p, n)
        }
        temple(on)
    }

    private fun combine(p: Player, a: Int, b: Int, product: Int): Boolean {
        if (!p.holdsAll(a, b) || !p.take(a)) return false
        return p.swap(b, product)
    }

    // Two wandering villagers share Ulsquire's id.
    private fun local(n: NPC) = n.id == RAZ || n.location == at(3496, 3289)
    private fun awake(p: Player, n: NPC) = has(p, "cured${n.id}") ||
        getAttribute(p, "shades:${n.id}", 0L) > System.currentTimeMillis()

    private fun speak(p: Player, n: NPC) = talk(p, n) {
        when {
            n.id == RAZ && at(p) == 10 -> while (true) {
                when (ask("Your name?", "Where am I?", "Why the biting?", "What are those shadows?", "Who else can help?")) {
                    1 -> npc("Razmire Keelgan. I keep the shop. I seem to have eaten my pencil.")
                    2 -> npc("Mort'ton. We used to sell stone all down the river.")
                    3 -> npc("When the fire died the mist came down. After that I recall a taste of wood.")
                    5 -> { npc("Our priest lives east of here."); break }
                    4 -> {
                        npc("Loar shades. I need to see what's inside one. Can you bring down five and collect the remains?")
                        when (ask("I'll hunt five.", "Some other time.", "One more thing...")) {
                            1 -> { to(p, 20); npc("Keep all five sets of bones for me."); break }
                            2 -> break
                        }
                    }
                }
            }
            n.id == RAZ && at(p) == 20 -> {
                if (flag(p, "kills") < 5 || !p.holds(BONES, 5)) {
                    npc("You've killed ${flag(p, "kills")} of five. I'll need all five sets here together.")
                    return@talk
                }
                if (!p.take(BONES, 2)) return@talk
                to(p, 30)
                npc("I'll keep two to compare. Take a third to Ulsquire, our priest, east of here.")
                shops()
            }
            n.id == RAZ -> shops()
            at(p) < 30 -> npc("Try the shopkeeper first. He's seen the shadows up close.")
            at(p) == 30 -> {
                if (p.take(BONES)) {
                    to(p, 40)
                    npc("There's a mark under the soot. Give me a moment to brush it clean.")
                } else npc("Bring me some Loar remains to examine.")
            }
            else -> priest()
        }
    }

    private val general by lazy {
        Shop("Razmire General Store", ids(3424, 2347, 590, 1931, 1935, 1735, 1925, 1923, 1887, 1755, 550, 9003)
            .map { ShopItem(it, 100) }.toTypedArray(), true)
    }
    private val builders by lazy {
        Shop("Razmire Building Supplies", arrayOf(ShopItem(8837, 500), ShopItem(3420, 500),
            ShopItem(1941, 2500), ShopItem(3678, 10), ShopItem(960, 100)))
    }

    private suspend fun Talk.shops() {
        var shop = if (at(p) < 60) ask("Everyday goods, please.", "Building supplies, please.",
            "I've a question.", "Goodbye.") else ask("Everyday goods, please.", "Building supplies, please.", "Goodbye.")
        if (shop == 3 && at(p) < 60) {
            while (true) when (ask("Where do shades come from?", "What about Flamtaer?",
                "Can the cure last?", "May I shop?", "Goodbye.")) {
                1 -> npc("Every night I watch them seep up through the paving.")
                2 -> npc("Take a hammer, five beams, five limestone bricks and twenty-five measures of paste to the broken walls.")
                3 -> npc("Try heating your brew in the sacred fire.")
                4 -> { shop = ask("Everyday goods, please.", "Building supplies, please.", "Goodbye."); break }
                5 -> return
            }
        }
        if (shop in 1..2) (if (shop == 1) general else builders).openFor(p)
    }

    private suspend fun Talk.priest() {
        if (at(p) == 70) {
            me("A figure rose out of the smoke. It looked back at me, then walked away on the air.")
            npc("When I was small we rang a bell for each one. I'd best find the rope. There'll be plenty of ringing tonight.")
            complete(p)
            return
        }
        if (done(p)) { npc("Hear that bell? Another neighbour on the road home."); return }
        if (at(p) >= 60) {
            npc("Lay oiled logs on a funeral pyre, add the remains and strike a spark. A key may appear on the stone stand.")
            return
        }
        while (true) when (ask("What did the bones tell you?", "Why is the temple important?",
            "Can I make a lasting cure?", "Where do I begin?", "That's enough for now.")) {
            1 -> {
                flag(p, "bones", 1)
                npc("A mason's mark. I knew the man who carved it. These shades are our own dead, still waiting for their funerals.")
            }
            2 -> {
                if (has(p, "bones")) to(p, 50)
                npc("Flamtaer's flame blessed the oil for our pyres. Mend the walls north-east of here, light the altar and hold olive oil over it.")
            }
            3 -> npc("Earn twenty sanctity and hold Serum 207 to the flame. The blessing should bind it.")
            4 -> npc("Razmire sells oil and building materials. Bring a hammer and tinderbox.")
            5 -> return
        }
    }

    private fun temple(on: Hooks) {
        on.obj(4068, 4079, opt = "repair") { p, _ ->
            if (at(p) < 50 && !p.questRepository.isComplete(quest)) return@obj p.tell("Ask Ulsquire what happened to the temple first.")
            if (p.now(Skills.CRAFTING) < 20 || !p.holds(2347) && !p.holds(3678))
                return@obj p.tell("You need a hammer and 20 Crafting.")
            if (!p.holdsAll(8837, 3420) || !p.holds(1941, 5))
                return@obj p.tell("Each repair takes a beam, a limestone brick and five swamp paste.")
            p.take(8837); p.take(3420); p.take(1941, 5)
            val repair = minOf(100, flag(p, "repair") + 20)
            flag(p, "repair", repair)
            flag(p, "sanctity", minOf(100, flag(p, "sanctity") + 6))
            animate(p, 898)
            p.msg("Temple repaired: $repair%. Sanctity: ${flag(p, "sanctity")}%.")
            if (repair == 100) {
                val altar = getScenery(at(3506, 3316))
                if (altar?.id == 4092) swapFor(altar, 4091, -1)
            }
            true
        }
        on.obj(4091, opt = "light") { p, o -> light(p, o) }
        on.useOnObj(ids(590), ids(4091, 4092)) { p, _, o -> light(p, o) }
        on.useOnObj(oil + serum, ids(4090)) { p, i, _ ->
            val blessOil = i.id in oil
            val cost = if (blessOil) 10 else 20
            if (flag(p, "sanctity") < cost) return@useOnObj p.tell("Earn $cost sanctity by repairing the temple.")
            val result = if (blessOil) sacred[oil.indexOf(i.id)] else permanent[serum.indexOf(i.id)]
            if (p.swap(i.id, result)) {
                flag(p, "sanctity", flag(p, "sanctity") - cost)
                if (blessOil && at(p) == 50) to(p, 60)
                p.msg("The flame leaves a bead of gold floating in the vial.")
            }
            true
        }
        for ((index, id) in sacred.take(3).withIndex()) on.useOnItem(id, 1511) { p, _, _ ->
            if (at(p) < 50 && !p.questRepository.isComplete(quest)) return@useOnItem false
            if (p.now(Skills.FIREMAKING) < 5) return@useOnItem p.tell("You need 5 Firemaking.")
            if (p.swap(id, sacred.getOrElse(index + 2) { 229 }) && p.swap(1511, 3438)) {
                rewardXP(p, Skills.FIREMAKING, 10.0)
                if (at(p) == 50) to(p, 60)
            }
            true
        }
        funeral(on)
    }

    private fun light(p: Player, o: Scenery): Boolean {
        if (flag(p, "repair") < 100) return p.tell("The draught through the walls blows out the spark.")
        if (!p.holds(590) || p.now(Skills.FIREMAKING) < 5) return p.tell("You need a tinderbox and 5 Firemaking.")
        swapFor(o, 4090, 300)
        p.msg("A white flame springs up in the bowl.")
        return true
    }

    // An abandoned pyre must not reserve a public site. Keep the deposit
    // in saved flags until it fits in the player's pack again.
    private fun reclaim(p: Player) {
        if (!has(p, "site") || !p.room(if (has(p, "laid")) 2 else 1)) return
        p.give(3438)
        if (has(p, "laid")) p.give(BONES)
        flag(p, "site", 0)
        flag(p, "laid", 0)
        p.msg("You recover the materials from your unfinished pyre.")
    }

    private fun funeral(on: Hooks) {
        fun site(o: Scenery) = o.location.x * 10000 + o.location.y
        on.useOnObj(ids(3438), ids(4093)) { p, _, o ->
            if (at(p) < 50 && !p.questRepository.isComplete(quest)) return@useOnObj false
            if (has(p, "site")) {
                if (p.getAttribute<Any?>("shades:pyre") == null) reclaim(p)
                else p.msg("Finish the pyre you started first.")
                return@useOnObj true
            }
            if (p.take(3438)) {
                flag(p, "site", site(o))
                swapFor(o, 4094, -1)
                val token = Any()
                p.setAttribute("shades:pyre", token)
                fun release() {
                    if (p.getAttribute<Any?>("shades:pyre") !== token) return
                    p.removeAttribute("shades:pyre")
                    val pyre = getScenery(o.location)
                    if (pyre != null && pyre.id in ids(4094, 4100)) swapFor(pyre, 4093, -1)
                }
                registerLogoutListener(p, "shades:pyre") { release() }
                later(300) {
                    if (p.isActive && p.getAttribute<Any?>("shades:pyre") === token) {
                        release()
                        reclaim(p)
                    }
                }
                p.msg("The logs fit snugly between the stones.")
            }
            true
        }
        on.useOnObj(ids(BONES), ids(4094)) { p, _, o ->
            if (p.getAttribute<Any?>("shades:pyre") == null || flag(p, "site") != site(o)) return@useOnObj p.tell("Someone else is tending this pyre.")
            if (p.take(BONES)) {
                flag(p, "laid", 1)
                swapFor(o, 4100, -1)
            }
            true
        }
        fun burn(p: Player, o: Scenery): Boolean {
            if (p.getAttribute<Any?>("shades:pyre") == null || flag(p, "site") != site(o) || !has(p, "laid")) return p.tell("This isn't your pyre.")
            if (!p.holds(590) || p.now(Skills.FIREMAKING) < 5) return p.tell("You need a tinderbox and 5 Firemaking.")
            flag(p, "site", 0)
            flag(p, "laid", 0)
            clearLogoutListener(p, "shades:pyre")
            p.removeAttribute("shades:pyre")
            swapFor(o, 4093, -1)
            rewardXP(p, Skills.FIREMAKING, 50.0)
            rewardXP(p, Skills.PRAYER, 25.0)
            if (at(p) in 50..60) to(p, 70)
            val spirit = place(1242, o.location.x, o.location.y)
            later(5) { spirit.clear() }
            val stand = listOf(-1 to 0, 0 to -1, 3 to 0, 0 to 3)
                .map { (x, y) -> o.location.transform(x, y, 0) }
                .firstOrNull { getScenery(it)?.id == 4065 } ?: o.location
            drop(p, (3450..3452).random(), stand.x, stand.y)
            return p.tell("The smoke gathers into a man's shape. As he steps clear of the fire a bronze key falls from his hand.")
        }
        on.obj(4100, opt = "light") { p, o -> burn(p, o) }
        on.useOnObj(ids(590), ids(4100)) { p, _, o -> burn(p, o) }
        on.obj(31294, opt = "open") { p, _ ->
            if (!p.questRepository.isComplete(quest) || (3450..3469).none { p.holds(it) })
                p.tell("You need a shade key and the blessing of Ulsquire.")
            else climb(p, 3493, 9725, 0)
        }
        on.obj(34947, opt = "open") { p, _ -> climb(p, 3484, 3323, 0, true) }
        on.useOnNpc(ids(BOOK), ids(638)) { p, _, n ->
            if (!done(p) || has(p, "bonus")) return@useOnNpc false
            talk(p, n) {
                if (p.take(BOOK)) {
                    flag(p, "bonus", 1)
                    rewardXP(p, Skills.HERBLORE, 335.0)
                    npc("Flax used to send me a page every winter. Look here, he measured the ashes before they cooled. Let me show you why.")
                }
            }
        }
    }
}
