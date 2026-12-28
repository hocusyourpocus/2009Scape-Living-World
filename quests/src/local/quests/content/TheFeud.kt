package local.quests.content

import core.game.interaction.IntType
import content.data.Quests
import core.api.*
import core.game.interaction.DestinationFlag
import core.game.interaction.InterfaceListeners
import core.game.interaction.MovementPulse
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.map.RegionManager
import core.game.world.map.path.Pathfinder
import local.quests.*

object TheFeud : LwQuest(Quests.THE_FEUD, 1, 59) {
    override val key = "feud"
    override val start = "I can start this quest by speaking to !!Ali Morrisane?? in !!Al Kharid??."
    override val log = listOf(
        10 to "Ali Morrisane wants me to find his nephew, Ali, in !!Pollnivneach??. One of the !!drinkers?? at the Asp & Snake might talk, for a price.",
        20 to "The nephew crossed the town's two gangs. I should ask a !!Menaphite?? in the south and a !!bandit?? in the north about their feud.",
        30 to "It all began with a stolen camel. !!Ali the Camel Man?? could sell me two to make peace with.",
        40 to "I should give one camel receipt to the !!Menaphites?? and the other to the !!bandits??.",
        50 to "Neither gang wants peace. I could learn more by joining one. I should speak to a !!Menaphite Thug??, or to !!Ali the Operator??.",
        60 to "Ali the Operator wants me to pick the pockets of !!three villagers??.",
        62 to "The villagers are on their guard. I should ask !!Ali the Operator?? for advice.",
        64 to "I could pay a !!street urchin?? to distract a villager while I pick his pocket.",
        66 to "That trick won't work twice. I should ask !!Ali the Operator?? for another.",
        68 to "I must !!lure?? a villager indoors, away from the others, !!knock him out?? with the blackjack, and pick his pocket.",
        70 to "I have robbed three villagers. I should report to !!Ali the Operator??.",
        72 to "I must steal the !!jewels?? from the mayor's villa. A disguise and gloves would help me watch it from behind the big cactus.",
        74 to "There's a traitor among the Menaphites. A !!Menaphite Thug?? might know who.",
        75 to "It's !!Traitorous Ali??. I should tell Ali the Operator.",
        76 to "Traitorous Ali must die quietly. The !!barman?? knows his habits, and !!Ali the Hag??, west of town, knows her poisons.",
        78 to "I have poisoned Traitorous Ali's beer. I should tell !!Ali the Operator??.",
        80 to "The !!Menaphite Leader?? wants to see me outside his tent.",
        82 to "The Menaphites are finished. I should see what the !!villagers?? think.",
        84 to "The bandits have the town to themselves now. I should find their !!leader?? in the north-west, by the rug merchant.",
        86 to "The bandits are leaving. I should ask a !!villager?? about Ali's nephew.",
        88 to "The villagers say I should ask the !!mayor??.",
        90 to "The nephew is safe. I should tell !!Ali Morrisane??.",
        100 to "Pollnivneach is free of its gangs, and it's all thanks to a very persistent salesman."
    )
    private const val MORRISANE = 1862
    private const val DRUNK = 1863
    private const val BARMAN = 1864
    private const val CAMELMAN = 1867
    private const val MAYOR = 1870
    private const val HAG = 1871
    private const val CHARMER = 1872
    private const val OPERATOR = 1902
    private const val THUG = 1905
    private const val BANDIT = 6388
    private const val URCHIN = 6357
    private const val MLEADER = 1901
    private const val BLEADER = 1878
    private const val BEER = 1917
    private const val KEYS = 4589
    private const val JEWELS = 4590
    private const val DISGUISE = 4611
    private const val BLACKJACK = 4599
    private const val DUNG = 4601
    private const val RECEIPT = 4603
    private const val POISON = 4604
    private const val CHARM = 4605
    private const val BASKET = 4606
    private const val FULL = 4607
    private const val SAUCE = 4610
    private val villagers = intArrayOf(1890, 1894, 1898)
    private val noisy = intArrayOf(7462, 7461, 7460, 7459, 7458, 7457, 7456, 7455, 7454, 1580, 1063, 1065, 2487, 2489, 2491, 6708)
    private val code = intArrayOf(1, 1, 2, 3, 5, 8)

    override fun extra(p: Player): List<String> = when (at(p)) {
        10 -> listOf("Beers bought for Drunken Ali: ${flag(p, "beers")} of 3.")
        20 -> listOfNotNull(if (has(p, "thug")) "The Menaphites blame the bandits." else null, if (has(p, "bandit")) "The bandits blame the Menaphites." else null)
        72 -> listOfNotNull(if (has(p, "watched")) "The villa is empty. The jewels must be upstairs." else null)
        76 -> listOfNotNull(
            if (has(p, "table")) "His beer is on the table in the Asp & Snake." else null,
            when (flag(p, "hag")) { 1 -> "The Hag needs a !!live snake??. The !!snake charmer?? behind the bar may help."; 2 -> "The Hag needs fresh !!camel dung??. Something hot in the camels' trough might hurry things along."; 3 -> "I have the poison."; else -> null })
        else -> emptyList()
    }
    override fun reward(r: Reward) {
        r.xp(Skills.THIEVING, 15000)
        r.item(995, 500)
        r.text("The oak blackjack and desert disguise")
        r.text("Pickpocketing in Pollnivneach")
        r.icon(BLACKJACK)
    }

    private fun morrisane(p: Player, n: NPC): Boolean {
        if (done(p)) return false
        return talk(p, n) {
            when (at(p)) {
                0 -> {
                    if (ask("You look like a man with a problem.", "I'd like to talk about something else.") == 2) return@talk usual(p, n)
                    npc("My friend, you see straight into my heart! I have the greatest business in the world, and nobody to help me run it.")
                    npc("There is my nephew, Ali. A fine boy! He went to Pollnivneach to sell a few things, and I've heard nothing from him since. If somebody were to find him for me...")
                    if (ask("I'm really too busy.", "All right, I'll look for him.") == 1) return@talk npc("Too busy for family? I shall weep, but quietly. I have customers.")
                    if (p.level(Skills.THIEVING) < 30 || !checkStart(p)) return@talk npc("On second thoughts, Pollnivneach is a town for light fingers. Come back when you have a thieving level of 30.")
                    to(p, 10)
                    npc("Wonderful! Go south through the Shantay Pass, or take one of my excellent carpets. Ask for Ali. You can't miss him.")
                }
                in 10..89 -> {
                    npc("Have you found my nephew?")
                    me("Not yet. Everybody in Pollnivneach is called Ali.")
                    npc("Of course! It's a very good name.")
                }
                90 -> {
                    me("Your nephew is safe. He upset two gangs, and the mayor had to smuggle him out of town. I got rid of the gangs, too.")
                    npc("Gone? Both of them? So a person could visit Pollnivneach on, say, a carpet, and spend money there, and not be robbed?")
                    me("I suppose so.")
                    npc("Magnificent! I have forty nephews waiting to open shops! I've been trying to get those thugs out for years. It's terrible for tourism.")
                    me("Hang on. You knew about the gangs? Was your nephew ever in trouble at all?")
                    npc("My friend, a good salesman never tells a lie. He only tells you the part that you'll enjoy. Here, take something for your trouble.")
                    if (p.room() || p.holds(995)) complete(p)
                }
            }
        }
    }

    private fun drunk(p: Player, n: NPC, beer: Boolean = false) = talk(p, n) {
        if (at(p) != 10) return@talk npc(if (at(p) > 10) "You're my besht friend. Did I tell you 'bout my camel?" else "Hic. Shtop moving about like that.")
        if (!beer) me("I'm looking for somebody called Ali. Morrisane's nephew.")
        if (!p.holds(BEER)) {
            npc(if (has(p, "beers")) "My throat'sh gone dry again. It'sh the desert." else "Can't remember. Too thirshty. Beer helpsh.")
            return@talk
        }
        if (ask("Give him a beer.", "Keep the beer.", speak = false) == 2 || !p.take(BEER)) return@talk
        flag(p, "beers", flag(p, "beers") + 1)
        when (flag(p, "beers")) {
            1 -> npc("Ahhh. Ali, you shay? I know a lot of Alish. Might be able to narrow it down. Might need another.")
            2 -> npc("Morrishane'sh nephew! Little fellow. Sold thingsh. Sold them to the wrong people. One more and I'll tell you who.")
            else -> {
                npc("He'sh in trouble with the gangs. Both of 'em! The Menaphites and the bandits. They hate each other, and he shold the same thing to both.")
                npc("Nobody'll talk 'bout him while that'sh going on. You want Ali, you short out the feud.")
                to(p, 20)
            }
        }
    }

    private fun thug(p: Player, n: NPC): Boolean {
        if (at(p) < 20) return talk(p, n) { npc("Keep walking, stranger. This is Menaphite ground.") }
        if (done(p) || at(p) > 82) return talk(p, n) { npc("You! We had everything, before you came. Enjoy your little town.") }
        return talk(p, n) {
            when (at(p)) {
                20 -> {
                    me("Why are you and the bandits fighting?")
                    npc("They started it! They came in the night and stole a camel. A Menaphite camel! She was called Precious.")
                    me("All this is about a camel?")
                    npc("It's about HONOUR. If those dogs brought us a camel, on their knees, then perhaps we could talk.")
                    flag(p, "thug", 1)
                    if (has(p, "bandit")) to(p, 30)
                }
                30 -> npc("No camel, no peace.")
                40 -> {
                    if (has(p, "gaveThug")) return@talk npc("Ten camels! Until then, get out of my sight.")
                    if (!p.holds(RECEIPT)) return@talk npc("Words are cheap. Camels aren't.")
                    me("The bandits would like to give you a camel, as a peace offering. Here's the receipt.")
                    npc("A receipt? From the DISCOUNT camel shop? They insult us with a cut-price camel! We want ten, at the full price!")
                    if (!p.take(RECEIPT)) return@talk
                    flag(p, "gaveThug", 1)
                    if (has(p, "gaveBandit")) to(p, 50)
                }
                50 -> {
                    me("I'd like to join you.")
                    npc("You? Ha! Talk to Ali the Operator, in the tent. He decides who's useful.")
                }
                74 -> {
                    me("The Operator thinks there's a traitor. Have you noticed anything?")
                    npc("There's Traitorous Ali.")
                    me("That does sound promising.")
                    npc("He says it's an old family name. But he's got new sandals, and nobody here gets paid enough for new sandals.")
                    to(p, 75)
                }
                else -> npc("You're the new one, eh? Do as the Operator says and you'll last longer than the previous one.")
            }
        }
    }
    private fun bandit(p: Player, n: NPC): Boolean {
        if (at(p) < 20 || at(p) > 40 && at(p) < 82 || at(p) > 82) return false
        return talk(p, n) {
            when (at(p)) {
                20 -> {
                    me("What's your quarrel with the Menaphites?")
                    npc("Thieves! They pinched one of our camels. Lovely old thing, he was. Stank like a drain. We've been at it ever since.")
                    me("They say that you stole theirs.")
                    npc("Well, we HAD to, after that. Tell you what, if they gave us a camel then we'd think about calling it quits.")
                    flag(p, "bandit", 1)
                    if (has(p, "thug")) to(p, 30)
                }
                30 -> npc("They owe us a camel. Nothing to say till we get it.")
                40 -> {
                    if (has(p, "gaveBandit")) return@talk npc("Ten camels, or no deal. Hop it.")
                    if (!p.holds(RECEIPT)) return@talk npc("They owe us a camel. Nothing to say till we get it.")
                    me("The Menaphites want to make peace, and they're giving you a camel. Here's the receipt.")
                    npc("What's this? HALF PRICE? They think we're worth half a camel? You go back and tell them it's ten camels now, and no discount!")
                    if (!p.take(RECEIPT)) return@talk
                    flag(p, "gaveBandit", 1)
                    if (has(p, "gaveThug")) to(p, 50)
                }
                82 -> npc("You're the one who saw off the Menaphite boss! Are you going to do the rest of them? Go on!")
            }
        }
    }

    private fun camelman(p: Player, n: NPC): Boolean {
        if (at(p) !in 30..40) return false
        return talk(p, n) {
            if (at(p) == 40) {
                val owed = 2 - (if (has(p, "gaveThug")) 1 else 0) - (if (has(p, "gaveBandit")) 1 else 0)
                val got = amountInInventory(p, RECEIPT) + amountInBank(p, RECEIPT)
                if (got >= owed) return@talk npc("Sandy and Lumps send their love. Take good care of those receipts.")
                if (p.room(owed - got)) { p.give(RECEIPT, owed - got); npc("Lost the receipts? I'll write them out again. No camel leaves without its paperwork.") }
                return@talk
            }
            npc("Welcome to my discount camel store! What can I do for you?")
            if (ask("I'd like to buy two camels.", "I'd like to talk about something else.") == 2) return@talk usual(p, n)
            npc("Two! You have the look of a camel person. I can offer you Sandy and Lumps. Sandy bites, and Lumps leans. How much will you give me for the pair?")
            while (true) {
                val price = when (ask("One gold piece.", "Five hundred gold.", "One thousand gold.", "I've changed my mind.")) {
                    1 -> { npc("One? Lumps heard that. Look at his face. Try again."); continue }
                    2 -> 500
                    3 -> 1000
                    else -> return@talk
                }
                if (!p.holds(995, price)) return@talk npc("I'd love to oblige, but you don't seem to have it. Even a discount has limits.")
                if (!p.room(2) || !p.take(995, price)) return@talk
                p.give(RECEIPT, 2)
                to(p, 40)
                item(RECEIPT, "Ali the Camel Man gives you two receipts.")
                npc(if (price == 1000) "Between you and me, I'd have taken five hundred. Enjoy your camels!" else "A pleasure! Give the receipts to the new owners and they can collect them any time.")
                return@talk
            }
        }
    }

    private fun operator(p: Player, n: NPC): Boolean {
        if (at(p) < 50) return false
        return talk(p, n) {
            when (at(p)) {
                50 -> {
                    me("I want to join the Menaphites.")
                    npc("Do you, now? Everybody wants to be somebody. We need people who can take what isn't theirs, and nobody the wiser.")
                    npc("Bring me proof. Go into town and pick the pockets of three villagers. Then we'll see what you are.")
                    to(p, 60)
                }
                60 -> npc("Three villagers. Three pockets. Even you can count to three.")
                62 -> {
                    me("I've robbed one, but now they're all watching me.")
                    npc("Of course they are. You walked up and put your hand in a man's pocket. Give them something else to look at! The street children will do anything for a coin.")
                    to(p, 64)
                }
                64 -> npc("Pay a child to make a fuss, then come up behind. Must I draw you a picture?")
                66 -> {
                    me("That's two. But the villagers won't fall for the urchin again.")
                    npc("Then stop being clever and start being thorough. Get one by himself, somewhere indoors, and introduce him to this.")
                    if (!p.room()) return@talk
                    p.give(BLACKJACK)
                    to(p, 68)
                    item(BLACKJACK, "Ali the Operator hands you a blackjack.")
                    npc("Lure him in, knock him out, empty his pockets. In that order. You'd be surprised how many people get it wrong.")
                }
                68 -> if (p.owns(BLACKJACK)) npc("Lure, knock out, rob. And not in the street!")
                    else if (p.room()) { p.give(BLACKJACK); npc("You LOST it? What sort of thief gets robbed? Here.") }
                70 -> {
                    me("Three villagers, three pockets.")
                    npc("Not bad. Now for something worth stealing. The mayor's wife has a set of jewels, and I would like them. They're in the villa, east of here.")
                    if (!p.room()) return@talk
                    p.give(KEYS)
                    to(p, 72)
                    item(KEYS, "Ali the Operator gives you some keys. He doesn't say where he got them.")
                    npc("Make sure that nobody's at home. And cover your face and your hands, or they'll know who did it.")
                }
                72 -> {
                    if (p.holds(JEWELS)) {
                        me("One set of jewels.")
                        npc("Oh, very nice. Very nice! You have a future with us. Now, a delicate matter. Somebody has been telling the bandits our plans.")
                        if (!p.take(JEWELS)) return@talk
                        to(p, 74)
                        npc("There's a traitor, and I want his name. The men won't tell me, but they might gossip to you.")
                        return@talk
                    }
                    if (!p.owns(KEYS) && p.room()) { p.give(KEYS); npc("You've lost the keys? I had a spare. I always have a spare.") }
                    else npc("The villa, to the east. Watch it before you go in. The big cactus is good cover, for somebody who isn't dressed like you.")
                }
                74 -> npc("Go and talk to the men. Somebody knows who it is.")
                75 -> {
                    me("They say it's Traitorous Ali.")
                    npc("Traitorous Ali? But I trusted him! Well. He must have an accident. No blood, no noise, and nothing that leads back to me.")
                    to(p, 76)
                    npc("He drinks at the Asp & Snake. Everybody has to drink something.")
                }
                76 -> npc("Is he dead yet? No? Then why are you here?")
                78 -> {
                    me("It's done. He won't be telling anybody anything.")
                    npc("I heard. Something he drank, they say. Such a shame. The boss has noticed you, and he doesn't notice many. He's outside, behind the tent. Go and see him, and stand up straight.")
                    to(p, 80)
                }
                80 -> npc("The boss is waiting. He doesn't like to.")
                else -> {
                    npc("You've ruined everything. I had such plans for this town!")
                    when (ask("I wanted the town for myself.", "Somebody has to stand up to people like your boss.", "Sorry about that. Can we still be friends?")) {
                        1 -> npc("Ah! I should have seen it. I'd have done just the same.")
                        2 -> {
                            npc("Most people find it easier to do as they're told.")
                            me("There'll be another one along soon enough, I expect.")
                            npc("It won't be the same. Leave me alone. I want to sulk.")
                        }
                        3 -> npc("No! Go away. I'm sulking.")
                    }
                }
            }
        }
    }

    private fun leader(p: Player, n: NPC) = talk(p, n) {
        if (at(p) != 80) return@talk
        npc("So, you're the one who gets things done. Do you know what this town is? It's a doorstep. First Pollnivneach, then Al Kharid, and then everything there is.")
        npc("I could use you. You'd have a kingdom of your own, a small one. What do you say?")
        when (ask("I came here to find Ali, not to conquer the world.", "No. I'm putting a stop to this.")) {
            1 -> npc("Then you're no use to me, and you know too much.")
            2 -> npc("You? You'll never touch me. I have people for that.")
        }
        npc("Guards! Get rid of this one.")
        if (p.fighting() || at(p) != 80) return@talk
        Foe(1906, at(3337, 2945), p, 80, 60, maxHit = 9) { f ->
            drop(p, 4600, f.location.x, f.location.y)
            to(p, 82)
            scene(p) {
                npc(MLEADER, "This isn't over! I'll have my revenge, on you and your doorstep!")
                say("The Menaphite Leader vanishes in a puff of smoke.")
                me("I still don't know where Ali's nephew is. Perhaps the villagers will be grateful enough to tell me.")
            }
        }.begin()
    }
    private fun chief(p: Player, n: NPC) = talk(p, n) {
        if (at(p) != 84) return@talk
        npc("Well, if it isn't my favourite adventurer! You cleared out the Menaphites for me, and now I've got the place to myself. I ought to send you flowers.")
        me("Take your men and leave this town, or I'll clear you out as well.")
        npc("Ha! Tell you what. You beat my best man and we'll go. If he beats you, we stay, and we sell your boots.")
        me("You'd better start packing.")
        if (p.fighting() || at(p) != 84) return@talk
        Foe(1885, at(3353, 3002), p, 75, 55, maxHit = 9) { f ->
            if (p.holds(4600)) drop(p, 1331, f.location.x, f.location.y)
            to(p, 86)
            scene(p) {
                me("Now get out. And tell me what you've done with Ali Morrisane's nephew!")
                npc(BLEADER, "Him? We never had him! I think you've been had, my friend. Ask the people in town. We're off, we're off! You wouldn't want a job, would you?")
            }
        }.begin()
    }

    private fun villager(p: Player, n: NPC) = talk(p, n) {
        when (at(p)) {
            82 -> {
                npc("Oh, it's you. Haven't you done enough?")
                me("I got rid of the Menaphites! I thought that you'd be pleased.")
                npc("And who do you think kept the bandits quiet? They had each other to worry about. Now they've only got us!")
                to(p, 84)
                if (ask("How can I put it right?", "I'll see to it.") == 1) npc("Get rid of the other lot! Their leader hangs about in the north-west, near the rug merchant.")
                else npc("You'd better.")
            }
            84 -> npc("The bandit leader's in the north-west, near the rug merchant. Off you go, hero.")
            86 -> {
                me("The bandits are leaving. Now, will somebody PLEASE tell me where Ali's nephew is?")
                npc("You robbed us, you clobbered us, and you brought your war here, and now you'd like a favour? Ask the mayor. It's his job to be polite.")
                to(p, 88)
            }
            in 60..80 -> npc("Hands where I can see them.")
            in 88..100 -> npc("It's nice and quiet now. I didn't say thank you. I said that it's quiet.")
            else -> npc("There's trouble in this town, and I don't talk about it. Good day.")
        }
    }

    private fun mayor(p: Player, n: NPC): Boolean {
        if (at(p) < 72) return false
        return talk(p, n) {
            when (at(p)) {
                in 72..81 -> npc("Not now, please. Such a crime wave! Even my own house isn't safe. My poor wife's jewels!")
                82, 84, 86 -> {
                    npc("I'm beginning to wish that nobody had asked for your help. We had two gangs, and now we have one with nobody to stop it.")
                    me("I'll fix it. I promise.")
                    npc("That's exactly what worries me.")
                }
                88 -> {
                    npc("They've gone! Both of them. I won't pretend that I liked your methods, but it's the first quiet morning for years. Thank you.")
                    me("I only came here to find Ali Morrisane's nephew.")
                    npc("Oh, that Ali! He sold something or other to each of the gangs, and it didn't work, so I had him smuggled out of town. He's quite safe. When I last heard, he and forty friends were planning some sort of a trading empire.")
                    npc("Do tell his uncle that I'm sorry about it all. I only wish I knew who took my wife's jewels.")
                    me("You might ask Ali the Operator.")
                    npc("Really? How would you know that?")
                    me("Adventurer's intuition.")
                    to(p, 90)
                }
                90 -> npc("Have you told Ali Morrisane yet? He must be so worried about the boy.")
                else -> npc("Welcome back! Not a stolen camel in weeks. People have begun to complain about the noise that the peace makes.")
            }
        }
    }

    private fun barman(p: Player, n: NPC): Boolean {
        if (at(p) != 76) return false
        return talk(p, n) {
            if (ask("I'm looking for Traitorous Ali.", "I'd like a drink.") == 2) return@talk usual(p, n)
            npc("You've just missed him. He'll be back. He's left his beer on the table there, and he's never wasted one yet.")
            flag(p, "table", 1)
        }
    }

    private fun hag(p: Player, n: NPC): Boolean {
        if (at(p) !in 76..78) return false
        return talk(p, n) {
            if (at(p) == 78) return@talk npc("What is it now? I'm busy. I've turned people into frogs for less.")
            when (flag(p, "hag")) {
                0 -> {
                    me("I need something that would stop a man talking. Permanently.")
                    npc("Poison? You came to the right old woman. I'll need venom, and I like it fresh. Bring me a live snake, and don't squash it.")
                    flag(p, "hag", 1)
                }
                1 -> {
                    if (!p.holds(FULL)) return@talk npc("Where's my snake? A live one, mind. That charmer behind the inn is always leaving his things about.")
                    me("I've got your snake.")
                    if (!p.take(FULL)) return@talk
                    flag(p, "hag", 2)
                    npc("Who's a pretty boy, then? Now I need something to hide the taste. Camel dung! It has to be fresh. Still steaming, if you please.")
                    me("That HIDES the taste?")
                    npc("You haven't tasted the beer in that place.")
                }
                2 -> {
                    if (!p.holds(DUNG)) return@talk npc("Fresh camel dung, in a bucket. Feed them something hot and stand well back.")
                    if (!p.take(DUNG)) return@talk
                    p.give(1925); p.give(POISON)
                    flag(p, "hag", 3)
                    item(POISON, "The Hag stirs, spits and strains, and hands you a small bottle.")
                    npc("He has to swallow it, mind. It's no good splashing it on him. And you never met me.")
                }
                else -> if (p.owns(POISON)) npc("You have what you came for. Go away.") else {
                    npc("What do you want now?")
                    if (ask("I've lost the poison.", "Could I have some more?") == 1) { if (p.room()) { p.give(POISON); npc("Lost it? I'd stay away from the well, if I were you. Take this one.") } }
                    else npc("More? What are you doing, painting a fence with it? One's enough for anybody.")
                }
            }
        }
    }

    // ---- Pockets ----
    private fun caught(p: Player, n: NPC, why: String): Boolean {
        n.sendChat("Thief! Get your hands off me!")
        animate(n, 422); animate(p, 424)
        n.faceTemporary(p, 3)
        impact(p, 1 + (0..1).random())
        stun(p, 4)
        return p.tell(why)
    }
    private fun nabbed(p: Player, coins: Int, stage: Int, text: String) {
        animate(p, 881)
        p.give(995, coins)
        rewardXP(p, Skills.THIEVING, 8.0)
        if (stage > 0) { to(p, stage); p.tell(text) } else p.msg(text)
    }
    private fun pocket(p: Player, n: NPC): Boolean {
        if (p.level(Skills.THIEVING) < 30) return p.tell("You need a Thieving level of 30 to pick a villager's pocket.")
        if (at(p) < 60 && getStage(p) < 100) return caught(p, n, "The villagers of Pollnivneach have had plenty of practice with thieves.")
        val out = n.getAttribute("feud:out", 0) > GameWorld.ticks
        return when (at(p)) {
            60 -> { nabbed(p, 5, 62, "You slip a few coins from the villager's pocket. He shouts for his friends, and now everybody is watching you."); true }
            62 -> caught(p, n, "The villager was expecting you. Ali the Operator might have some advice.")
            64 -> if (n.getAttribute("feud:for", "") == p.name && n.getAttribute("feud:until", 0) > GameWorld.ticks) {
                clearHintIcon(p); n.removeAttribute("feud:until")
                nabbed(p, 10, 66, "While the urchin tugs at his sleeve, you empty the villager's pocket. That makes two."); true
            } else caught(p, n, "The villager was watching you. You need somebody to distract him.")
            66 -> caught(p, n, "The villagers are wise to that trick now. Ali the Operator might know another.")
            68 -> if (out) { nabbed(p, 15, 70, "The villager snores gently as you go through his pockets. That's all three."); true }
                else caught(p, n, "You need to knock the villager out first, somewhere quiet.")
            else -> {
                if (out || (0..99).random() < 40 + p.level(Skills.THIEVING) / 2) { nabbed(p, 5, 0, "You pick the villager's pocket."); true }
                else { n.sendChat("Thief!"); animate(p, 424); impact(p, 2); stun(p, 4); p.msg("You fail to pick the villager's pocket."); true }
            }
        }
    }
    private fun urchin(p: Player, n: NPC): Boolean {
        if (at(p) != 64) return false
        return talk(p, n) {
            me("Would you like to earn some money?")
            npc("Always! Who's getting robbed?")
            me("I only need you to distract somebody for a moment.")
            npc("Ten coins, and I'll do my crying face. It's really good.")
            if (ask("Here you are.", "That's daylight robbery!") == 2) return@talk npc("Yeah! It's a good town for it.")
            if (!p.holds(995, 10)) return@talk npc("You've got no money? You're worse at this than I am.")
            val v = RegionManager.getLocalNpcs(n.location, 14).filter { it.id in villagers }.minByOrNull { it.location.getDistance(n.location) }
                ?: return@talk npc("There's nobody about. I'm not crying for nothing. Wait till one comes past.")
            if (!p.take(995, 10)) return@talk
            v.setAttribute("feud:for", p.name)
            v.setAttribute("feud:until", GameWorld.ticks + 60)
            v.walkingQueue.reset()
            v.lock(60)
            registerHintIcon(p, v)
            later(60) { if (p.isActive) clearHintIcon(p) }
            n.sendChat("Waaah! Mister! I lost my camel!")
            npc("Watch this. He's all yours!")
        }
    }
    private fun alone(p: Player, n: NPC) = RegionManager.getLocalNpcs(n.location, 7).none { it !== n && (it.id in villagers || it.id == URCHIN || it.id == MAYOR) && Pathfinder.find(it, n, false, Pathfinder.PROJECTILE).isSuccessful }
    private fun lure(p: Player, n: NPC): Boolean {
        if (at(p) < 68 && getStage(p) < 100) return p.think("I don't have any reason to go anywhere with him.")
        return talk(p, n) {
            me("Psst! I've found something you ought to see. It's just in here.")
            if ((0..99).random() < 20) return@talk npc("I wasn't born yesterday. Clear off.")
            npc("Really? Is it a camel? Lead the way!")
            // Only one at a time will come along.
            p.getAttribute<NPC?>("feud:led")?.removeAttribute("feud:with")
            p.setAttribute("feud:led", n)
            n.setAttribute("feud:with", GameWorld.ticks + 100)
            n.setAttribute("no-spawn-return", true)
            n.pulseManager.run(object : MovementPulse(n, p, DestinationFlag.FOLLOW_ENTITY) {
                override fun pulse() = false
                override fun update(): Boolean = if (n.getAttribute("feud:with", 0) < GameWorld.ticks || !p.isActive) { n.removeAttribute("no-spawn-return"); stop(); true } else super.update()
            })
        }
    }
    private fun clobber(p: Player, n: NPC): Boolean {
        if (at(p) < 68 && getStage(p) < 100) return p.think("There's no need for that.")
        if (p.equipment[3]?.id !in listOf(BLACKJACK, 4600, 6408, 6410, 6412, 6414, 6416, 6418, 6420)) return p.tell("You need to be holding a blackjack.")
        if (!alone(p, n)) return p.tell("Somebody might see you. Lure him indoors, out of sight of the others.")
        animate(p, 401)
        if ((0..99).random() < 25 && at(p) != 68) { n.sendChat("Ow! Help!"); n.attack(p); return true }
        n.setAttribute("feud:out", GameWorld.ticks + 12)
        n.pulseManager.clear(); n.walkingQueue.reset(); n.lock(12)
        n.removeAttribute("feud:with")
        animate(n, 838)
        n.sendChat("Zzzzzz")
        p.msg("You bop the villager on the back of the head.")
        later(12) { n.removeAttribute("no-spawn-return"); if (n.isActive) animate(n, -1) }
        return true
    }

    // ---- The villa ----
    private fun villa(p: Player): Boolean {
        val out = p.location.x <= 3370
        if (out && !done(p) && !has(p, "watched")) return p.tell(if (at(p) == 72) "Somebody could be at home. You should watch the place for a while first." else "The door is locked.")
        if (out && at(p) == 72 && !p.holds(KEYS)) return p.tell("The door is locked, and you don't have the keys with you.")
        if (out) p.go(3372, 2971) else p.go(3369, 2971)
        return true
    }
    private fun hide(p: Player): Boolean {
        if (at(p) != 72 || has(p, "watched")) return p.think("It's a big cactus. I'm not going any closer than I need to.")
        if (!p.wearing(DISGUISE)) return p.think("Anybody could recognise me. I need something to cover my face. A headpiece and a false beard ought to do it.")
        val g = p.equipment[9]?.id
        if (g == null) return p.think("That's a lot of spines. I need gloves for this, and it would be as well not to leave any fingerprints.")
        if (g in noisy) return p.think("These gloves won't do. I need an ordinary pair.")
        return scene(p) {
            wait(3)
            say("You crouch behind the cactus and watch the villa. A servant leaves with a basket. The mayor's wife leaves, talking. The mayor leaves, not listening.")
            flag(p, "watched", 1)
            me("I think that's all of them. Now's my chance.")
        }
    }
    private fun safe(p: Player): Boolean {
        if (at(p) != 72 || p.owns(JEWELS)) return p.tell("A pleasant landscape, a little crooked.")
        return scene(p) {
            say("You swing the picture aside. There's a safe behind it, with a dial numbered from one to nine.")
            p.setAttribute("feud:dial", 0)
            wait(1)
            shut330(p)
        }
    }
    private fun shut330(p: Player) = later(1) { if (p.isActive) openInterface(p, 330) }

    private fun trough(p: Player): Boolean {
        if (at(p) != 76 || flag(p, "hag") != 2) return p.think("The camels haven't done anything to deserve that.")
        if (!p.take(SAUCE)) return true
        p.msg("You pour the sauce into the trough. A camel takes a mouthful, and its eyes go very wide.")
        later(4) {
            val here = at(3341, 2961)
            if (RegionManager.getObject(here)?.id !in listOf(6257, 6258)) SceneryBuilder.add(Scenery(if ((0..2).random() == 0) 6258 else 6257, here, 10, 0), 100)
        }
        return true
    }

    override fun hooks(on: Hooks) {
        listOf(3358 to 2976, 3362 to 2972, 3360 to 2962, 3366 to 2983, 3357 to 2966, 3355 to 2978).forEachIndexed { i, (x, y) -> place(villagers[i % 3], x, y, roam = 6) }
        object : NPC(MLEADER, at(3336, 2944)) { override fun isHidden(player: Player) = at(player) != 80 }.also { it.isNeverWalks = true; it.init() }
        object : NPC(BLEADER, at(3352, 3003)) { override fun isHidden(player: Player) = at(player) !in 82..84 }.also { it.isNeverWalks = true; it.init() }

        on.npc(MORRISANE) { p, n -> morrisane(p, n) }
        on.npc(DRUNK) { p, n -> drunk(p, n) }
        on.useOnNpc(intArrayOf(BEER), intArrayOf(DRUNK)) { p, _, n -> drunk(p, n, true) }
        on.npc(THUG) { p, n -> thug(p, n) }
        on.npc(BANDIT) { p, n -> bandit(p, n) }
        on.useOnNpc(intArrayOf(RECEIPT), intArrayOf(THUG)) { p, _, n -> thug(p, n) }
        on.useOnNpc(intArrayOf(RECEIPT), intArrayOf(BANDIT)) { p, _, n -> bandit(p, n) }
        on.npc(CAMELMAN) { p, n -> camelman(p, n) }
        on.npc(OPERATOR) { p, n -> operator(p, n) }
        on.npc(MLEADER) { p, n -> leader(p, n) }
        on.npc(BLEADER) { p, n -> chief(p, n) }
        on.npc(*villagers) { p, n -> villager(p, n) }
        on.npc(*villagers, opt = "pickpocket") { p, n -> pocket(p, n) }
        on.npc(*villagers, opt = "lure") { p, n -> lure(p, n) }
        on.npc(*villagers, opt = "knock-out") { p, n -> clobber(p, n) }
        on.npc(URCHIN) { p, n -> urchin(p, n) }
        on.npc(MAYOR) { p, n -> mayor(p, n) }
        // He stays behind his counter, so customers talk to him across it.
        on.reach(BARMAN, type = IntType.NPC) { _, _ -> at(3361, 2956) }
        on.npc(BARMAN) { p, n -> barman(p, n) }
        on.npc(HAG) { p, n -> hag(p, n) }
        on.useOnNpc(intArrayOf(FULL, DUNG), intArrayOf(HAG)) { p, _, n -> hag(p, n) }
        on.npc(CHARMER) { p, n -> talk(p, n) { npc("Shhh! He's nearly asleep. The pot's there, if you've enjoyed the music.") } }

        on.useOnItem(4591, 4593) { p, _, _ ->
            if (p.take(4591) && p.take(4593)) { p.give(DISGUISE); p.msg("You fix the beard to the headpiece. Your own mother wouldn't know you.") }
            true
        }
        on.obj(6277, opt = "hide-behind") { p, _ -> hide(p) }
        on.obj(6238, 6240, opt = "open") { p, _ -> villa(p) }
        on.useOnObj(intArrayOf(KEYS), intArrayOf(6238, 6240)) { p, _, _ -> villa(p) }
        on.obj(6275, opt = "search") { p, _ ->
            if (at(p) != 72) false else { if (!p.owns(4597) && p.room()) { p.give(4597); p.msg("You find a note among the papers.") } else p.msg("There's nothing else of interest."); true }
        }
        on.obj(6274, opt = "search") { p, _ ->
            if (at(p) != 72) false else { if (!p.owns(4598) && p.room()) { p.give(4598); p.msg("You find a note under the mattress.") } else p.msg("There's nothing else under the bed."); true }
        }
        on.item(4597, opt = "read") { p, _ -> p.tell("My dearest, you will keep forgetting the combination. Each number is the last two added together. I have put the first five where you will find them, if you ever make the bed.") }
        on.item(4598, opt = "read") { p, _ -> p.tell("1, 1, 2, 3, 5. And do work out the last one for yourself, dear.") }
        on.obj(6276, opt = "search") { p, _ -> safe(p) }
        InterfaceListeners.add(330) { p, _, _, b, _, _ ->
            if (b !in 4..13 || p.getAttribute("feud:dial", -1) < 0) return@add false
            val i = p.getAttribute("feud:dial", 0)
            if (b == 13) { p.setAttribute("feud:dial", 0); p.msg("You reset the mechanism."); return@add true }
            p.msg("You turn the dial to ${b - 3}.")
            // A wrong number spoils the attempt until the dial is reset.
            val ok = i < code.size && b - 3 == code[i]
            p.setAttribute("feud:dial", if (ok) i + 1 else 99)
            if (ok && i + 1 == code.size) {
                closeInterface(p)
                p.removeAttribute("feud:dial")
                if (at(p) == 72 && p.room()) { p.give(JEWELS); p.shows(JEWELS, "The safe clicks open, and you help yourself to the jewels.") }
            }
            true
        }

        on.useOnObj(intArrayOf(995), intArrayOf(6230)) { p, _, _ ->
            if (at(p) != 76 || p.owns(CHARM) && (p.owns(BASKET) || p.owns(FULL)) || !p.room(2)) return@useOnObj p.tell("You drop a coin in the pot. The snake charmer nods without missing a note.").also { p.take(995) }
            p.take(995)
            scene(p) {
                npc(CHARMER, "You liked it? Nobody ever likes it! Here, have my spare flute, and a basket. I've been trying to interest somebody for years.")
                if (!p.owns(CHARM)) p.give(CHARM)
                if (!p.owns(BASKET) && !p.owns(FULL)) p.give(BASKET)
            }
        }
        on.useOnNpc(intArrayOf(CHARM), intArrayOf(1874)) { p, _, n ->
            if (!p.holds(BASKET)) return@useOnNpc p.tell("You need something to put the snake in.")
            animate(p, 1877)
            if ((0..99).random() < 60) {
                p.swap(BASKET, FULL)
                p.msg("The snake sways to the music and slides into the basket.")
                n.startDeath(null)
            } else { p.msg("The snake doesn't care for your playing."); n.attack(p) }
            true
        }
        on.useOnObj(intArrayOf(SAUCE), intArrayOf(6255, 6256)) { p, _, _ -> trough(p) }
        on.obj(6257, opt = "pick-up") { p, o -> dung(p, o) }
        on.useOnObj(intArrayOf(1925), intArrayOf(6257, 6258, 6259)) { p, _, o -> dung(p, o) }
        on.obj(6258, 6259, opt = "pick-up") { p, o -> dung(p, o) }

        on.useOnObj(intArrayOf(POISON), intArrayOf(6246)) { p, _, _ ->
            if (at(p) != 76) false
            else if (!has(p, "table")) p.think("I ought to be sure whose beer that is. The barman might know.")
            else {
                if (p.take(POISON)) { animate(p, 827); to(p, 78); p.tell("You tip the poison into the beer. It fizzes, turns green, and then looks just like all the other beer in this place.") }
                true
            }
        }
        on.useOnObj(intArrayOf(SAUCE), intArrayOf(6246)) { p, _, _ -> p.think("That would only improve it.") }
        on.obj(6246, opt = "take-beer") { p, _ -> if (at(p) !in 74..78) false else p.think("I'd rather not. Not this one.") }
    }
    private fun dung(p: Player, o: Scenery): Boolean {
        if (o.id == 6258) { p.tell("This has come out bright green. It can't be healthy. You had better try again."); SceneryBuilder.remove(o); return true }
        if (!p.holds(1925)) return p.think("I'm not touching that without a bucket.")
        if (p.swap(1925, DUNG)) { SceneryBuilder.remove(o); p.msg("You shovel up the dung, holding your breath.") }
        return true
    }
}
