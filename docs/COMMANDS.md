# Living World command guide

**Living World V12.9 · Launcher 0.2.9 · Client V4 R3 · Cognitive Bots 1.6**

Type one command into the normal in-game chat box and press **Enter**. Include both colons. For example, `::loc` shows where you are and `::commandsearch loc` finds commands containing `loc`. To search this page, press **Ctrl+F** and type the command name.

## Set the world bot count

1. Stop the game. Select your own offline world in **Single Player**, then open **World Settings**. Check **enable bots**. For an ordinary local character, also check **i want to cheat** to allow administrator commands. This setting grants broad powers. Use it only in a private offline world.
2. Set the bot cap at least as high as your intended count, then choose **Save world settings**. The stock cap is 100. Launcher 0.2.9 labels this field **Legacy adventure bot cap** and accepts 0–500. Start the world again.
3. Once the world has loaded, enter `::worldbots` to check the current world’s active count and saved target.
4. Enter `::worldbots 50` to request 50 bots. Replace `50` with any whole number from **0 to 1800**, without commas. For example, `::worldbots 100` requests 100. Wait for the queued-target message.
5. Check `::worldbots` again after the world processes the request. To change the count, send the command again with another number. `::worldbots 0` stops new arrivals toward this target.

**The number is a target.** Minigame participants share the same population. Logins follow schedules, and lowering the target lets existing sessions finish. Use the launcher’s normal shutdown and restart if you want a fresh population after lowering it. Start small and increase gradually if performance stays smooth.

If you get no response just after login, wait for residents and the economy to finish loading. If commands still do nothing, check that you saved the setting for the right world and restarted. A higher chat target cannot override the bot cap or available player slots. Once the change has saved, you can stop the game normally and turn **i want to cheat** off again. Other worlds keep their own settings.

## How to read the tables

- Replace `<name>` or `<id>` with a value. Square brackets mark optional arguments. Leave the brackets out. A slash separates alternatives. Pick one option, such as `on` or `off`. Use one space between arguments. For a command that takes a single player-name argument, use underscores for spaces where supported.
- **Player**, **Mod** and **Admin** show the normal server permission levels. Fresh worlds can restrict even Player commands. Use the offline setting above for registered commands. It does not change your actual account rank, the in-game help filter or client plugin permissions.
- **Client** and **Plugin** commands depend on your installed client, plugins and graphics mode. A local action may also produce an unrecognized-command message from the server.
- **Back up your world with the game closed before experimenting.** Use a disposable copy for changes to skills, quests, inventories, accounts and server settings. A launcher rollback does not undo in-game changes. Never post private credentials, unedited logs or player files in a public issue.

## Jump to a section

[Chat and help](#chat-and-help) · [Residents and bots](#residents-and-bots) · [Travel](#travel) · [Events and minigames](#events-and-minigames) · [Quests](#quests) · [Character and combat](#character-and-combat) · [Items and economy](#items-and-economy) · [Skilling](#skilling) · [Client and plugins](#client-and-plugins) · [World administration](#world-administration) · [Development tools](#development-tools) · [Legacy tools](#legacy-tools)

## Chat and help

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::commands [page]` | Player | Browse the commands visible to your character. Start with `::commands 1`. |
| `::commandsearch <text> [--chat]` | Player | Search the command list. Example `::commandsearch quest --chat` prints matches in chat. |
| `::rules` | Player | Read the server rules. |
| `::confirmrules <code>` | Player | Confirm the code shown by the rules prompt. This is unrelated to a bank PIN. |
| `::reply` | Player | Open a reply to the last private message. Tab is the keyboard shortcut. |
| `::muteglobal` | Player | Toggle global chat. |
| `::xface` | Player | Close the current interface or dialogue. |
| `::stats [player]` | Player | View your statistics book or another player’s. |
| `::players` | Mod | List online players. |
| `::debug` | Player | Toggle character debug output. |

## Residents and bots

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::worldbots [count]` | Admin | Check the count or queue a target of 0–1800. See [bot count instructions](#set-the-world-bot-count). |
| `::living [action]` | Admin | List local activities. Use `nearby` to locate a resident, `quiet` to mute local announcements or `on` to resume them. |
| `::resident` | Admin | Inspect the nearest town resident within six tiles, including job, level, funds and errands. |
| `::bond [action]` | Admin | Greet a bot within six tiles. `help` hands over one requested item. `rival` starts a rivalry. |
| `::bonds` | Admin | Show your strongest contacts, trust and trade counts. |
| `::barter [action]` | Admin | Stand within two tiles of a resident and run `::barter` for a quote. Follow with `::barter buy` or `::barter sell` to exchange one unit. |
| `::wagon [item-id] [buy]` | Admin | Locate the travelling market, then get a price with an item ID. Repeat with `buy` to purchase while the quote is valid. |
| `::botinfo <bot-name>` | Player | Look up a bot’s debug details. |
| `::botcognition [action]` | Admin | Inspect decisions and social counters. Use `profile <name>` for one resident, `team` or `group` for your session, `leave` to leave it, or `on` and `off` to change cognition for the world. |
| `::botai [profile <name>]` | Admin | Show population, pathfinding, decision and save counters. Add a single profile name to inspect it. |
| `::livingworld13 [on/off <feature>]` | Admin | Show flags in order or queue one setting. Choices are `cognition`, `population`, `market`, `trading` and `telemetry`. Example `::livingworld13 on population`. |
| `::livingworld14 [status/spotlight]` | Admin | Inspect the unified population or use `::livingworld14 spotlight` to see the featured activity and reward multiplier. |
| `::botprogress` | Admin | View skill attempts, XP gains, restrictions, purchases, combat and identity counters. |
| `::botfarm` | Admin | Check resident farming and progression counters. |
| `::botherb` | Admin | Check resident Herblore activity. |
| `::botessence` | Admin | Check rune essence gathering. |
| `::botrunecrafting` | Admin | Check resident Runecrafting activity. |
| `::botabyss` | Admin | Inspect high-level Abyss trips for Runecrafting. |
| `::botsummon` | Admin | Check Summoning activity. |
| `::botcombat` | Admin | Check combat loadout counters. |
| `::gamebots` | Admin | Explain why separate minigame crews were retired. Residents now choose their own activities. |
| `::minibots status` | Admin | Check Castle Wars practice state. The old `::minibots castlewars 50` start command directs you to the normal lobby portal on this build. |
| `::party` | Admin | Check patrol availability. Dedicated patrols are retired. Use `::botcognition team` for an active training team. |

## Travel

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::loc` | Player | Print current tile, plane and region details. |
| `::pos`, `::coords` | Player | These older shortcuts point you to `::loc`. |
| `::region` | Player | Show the current region ID. |
| `::home` | Admin | Teleport to the configured home location. |
| `::to <destination>` | Admin | Travel by name. Try `::to varrock`, `::to ge`, `::to taverley` or `::to minigames`. See the destination list below. |
| `::tele <x> <y> [plane]` | Admin | Teleport to world coordinates, for example `::tele 3210 3424 0`. Also accepts a packed coordinate `plane_regionX_regionY_localX_localY`. |
| `::teleobj <regionX_regionY> <name>` | Admin | Teleport to the first matching object in a region. |
| `::teleto <player>` | Admin | Move to another player. |
| `::teletome <player>` | Admin | Bring another player to your tile. |
| `::tostar` | Admin | Travel next to the current shooting star. |
| `::routes [stop] [info]` | Admin | List stops, inspect a stop with `::routes varrock info`, or travel from within nine tiles of a different stop. Seers and Ardougne require five story renown. |
| `::farmchest` | Admin | Find the three closest farming chest locations. |

### Named destinations

Type `::to` followed by one name. `::to games` and `::to minigames` list activity shortcuts. Full activity names and the following aliases work. Finish combat or an active round first. Some destinations lead close to the Wilderness.

| Destination | Names and shortcuts |
| --- | --- |
| Blast Furnace | `blast`, `bf`, `blastfurnace` |
| Warriors Guild | `guild`, `wg`, `warriors`, `warriorsguild`, `warrior` |
| Brimhaven Agility Arena | `brim`, `aa`, `brimhaven`, `brimhavenarena`, `agilityarena` |
| Vinesweeper | `vines`, `vine`, `vinesweeper`, `vs` |
| Puro-Puro | `puro`, `puropuro`, `implings` |
| Agility Pyramid | `pyramid`, `ap`, `agilitypyramid` |
| Barrows | `barrows`, `barrow` |
| Pyramid Plunder | `plunder`, `pp`, `pyramidplunder` |
| Mage Training Arena | `mta`, `magetraining`, `magetrainingarena` |
| Sorceress Garden | `garden`, `sg`, `sorceress`, `sorceressgarden`, `sorceresssgarden` |
| Treasure Trails bank | `clues`, `tt`, `cluescroll`, `treasuretrails`, `trails` |
| Fight Caves | `caves`, `fc`, `fightcave`, `fightcaves`, `jad` |
| Clan Wars | `clanwars`, `clw`, `clans`, `clanwar` |
| Castle Wars | `castlewars`, `cw`, `cwars`, `castlewar` |
| Pest Control | `pest`, `pc`, `pestcontrol`, `void` |
| Novice boat | `novice`, `pcn`, `pcnovice` |
| Intermediate boat | `intermediate`, `pci`, `pcintermediate` |
| Veteran boat | `veteran`, `pcv`, `pcveteran` |
| Fight Pits | `pits`, `fp`, `fightpits` |
| Duel Arena | `duel`, `da`, `duels`, `duelarena` |
| Fishing Trawler | `trawler`, `ft`, `fishingtrawler` |
| Mage Arena bank | `magearena`, `ma`, `kolodion` |
| Gnome Restaurant | `gnomefood`, `gnomerestaurant`, `gnomecooking` |
| Champions Challenge | `champions`, `championschallenge` |
| All Fired Up | `beacons`, `allfiredup`, `afu` |
| Falconry | `falconry`, `falcon` |
| Tears of Guthix | `tears`, `tog`, `tearsofguthix` |

**Other built-in names** include `corp`, `corporal`, `corporeal`, `al kharid`, `alkharid`, `kharid`, `lumbridge`, `lumby`, `wizard tower`, `wizards tower`, `tower`, `wizards`, `draynor`, `draynor village`, `port sarim`, `sarim`, `rimmington`, `fally`, `falador`, `taverley`, `barbarian village`, `barb`, `varrock`, `grand exchange`, `ge`, `karamja`, `tzhaar`, `shilo village`, `shilo`, `yanille`, `ardougne`, `ardy`, `gnome stronghold`, `gnome`, `camelot`, `cammy`, `seers`, `catherby`, `rellekka`, `trollheim`, `godwars`, `gwd`, `god wars`, `bounty hunter`, `bh`, `mage`, `arena`, `king black dragon`, `kbd`, `digsite`, `canifis`, `slayer tower`, `slayer`, `kalphite queen`, `kq`, `kalphite hive`, `kalphite`, `nardah`, `uzer`, `pollnivneach`, `poln`, `sophanem`, `burthorpe`, `burthorp`, `edge`, `edgeville`, `bedabin`, `bkf`, `black knights fortress`, `monastery`, `zanaris`, `ectofuntus`, `ecto`, `tower of life lower`, `test area`, `quest the golem 1`, `dorgeshuun`, `dorg`, `brine rats`, `piscatoris`, `mountain camp`, `clocktower`, `waterbirth`, `dks`, `castle`. The activity lookup has priority where names overlap.

## Events and minigames

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::events` | Admin | See the current local event, previous result, top scores and next meeting point. |
| `::rally` | Admin | Travel to the current event’s meeting lobby. |
| `::festival [check]` | Admin | View the seasonal tour. Use `::festival check` at the indicated stop. Complete all three stops for a badge and renown. |
| `::league [action]` | Admin | Use `::league help` for choices. `join Ember`, `join Tide`, `join Oak` or `join Frost` selects a team. `leave`, `me`, `clans`, `events`, `war`, `top [page]` and `roster <team> [page]` manage membership and standings. `invites on` or `invites off` changes notifications. `invite` requests an invitation and `accept` travels to it. |
| `::leaders [top/roster/clans] [page/team]` | Admin | Show league rankings. Try `::leaders top 2` or `::leaders roster Ember`. |
| `::warjoin` | Admin | Join during league match preparation near the Clan Wars lobby. Leave clan chat first and be on a participating team. |
| `::warleave` | Admin | Return from your league match to the hall. |
| `::caller [off]` | Admin | Select a match caller to highlight orders. Repeat to change caller or add `off` to clear. |
| `::wildbots [option]` | Admin | Check Wilderness patrols. `areas`, `stats` or `find [area]` give details. The older target setting accepts 0–64, `on` (54) or `off`. `hunt` permits ambushes and **item loss**. `passive` prevents new ambushes without ending fights. |
| `::wildgame [option]` | Admin | Show standings or enter `fog`, `clay` or `spar` near the appropriate entrance. `leave` exits where allowed. **Risk of item loss.** `risk` confirms entry at the dangerous portal within 30 seconds. |
| `::fog [action]` | Admin | Fist of Guthix. Use `join` near 1719,5598. Try `status`, `stone`, `heal`, `orb`, `hide`, `portal`, `melee`, `range` or `magic` as your role allows. `leave` forfeits. |
| `::sc [action]` | Admin | Stealing Creation. Use `join` empty-handed near 3133,3635. Try `guide`, `gather`, `make tool`, `use tool`, `eat`, `bag`, `deposit`, `take <kind>`, `fight`, `steal`, `stop` or `status`. `leave` forfeits. |

### Fist of Guthix and Stealing Creation rewards

Use `::fog balance` or `::sc balance` to check rewards. Add `shop [page]` to browse, `buy <id>` to spend tokens or points near the vendor, `repair <id>` for repairs or `charges <id>` to inspect an item in your inventory. Use `::fog claim` to collect pending tokens. Stealing Creation also accepts `::sc transform <id> <type>` and `::sc revert <id>`.

### Practice and random events

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::brewpractice [leave]` | Admin | Open a Trouble Brewing practice door at 3802,3015 or 3823,3015. Check supplies, start the drill or leave when idle. |
| `::bacall [action]` | Admin | Choose a Barbarian Assault practice room or open the call menu. `tell-<answer>` submits a call, `look-in` checks supplies, `empty` loads eggs, `medic` clears fatigue with a dose and `leave` exits. |
| `::denleave` | Admin | Exit the Rogues’ Den practice course. |
| `::orbs [barrier/leave]` | Admin | Join practice at Vief or Acantha in the Runecrafting Guild. Show progress, place a barrier or leave. |
| `::randomevent [name/resume/leave]` | Admin | List local encounters. In a safe area, supply one of the displayed names to start. Resume an accepted encounter or leave it. |
| `::revent [-p] <player> [-e <event>]` | Admin | Trigger a random event for a player. Add `-e` to choose an event. |
| `::hrevent [-p] <player> [-e <event>]` | Admin | Trigger a holiday random event for a player. |
| `::forcehrevents [event]` | Admin | Force holiday random events on, optionally selecting one. |
| `::stophrevents` | Admin | Stop holiday random events. |
| `::toggle-giftmas` | Admin | Toggle the Giftmas seasonal event. |
| `::wheel` | Player | Spin the April Fools wheel while the event is active. |
| `::spawnpenguin <number>` | Admin | Add a weekly penguin spawn by index from 0 to 64. |
| `::renewpenguins` | Admin | Replace the week’s penguin locations. |
| `::submit` | Admin | Rebuild and start the shooting star event immediately. |
| `::resetsprite` | Admin | Clear your star sprite reward cooldown. |
| `::setpestpoints <points> [player]` | Admin | Replace your Pest Control points or another player’s total. |
| `::rolltrawlerloot <count>` | Admin | Test the Fishing Trawler loot roll the requested number of times. |

## Quests

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::quests` | Player | Open the quest implementation list. |
| `::quest [-p <player>] [filter]` | Admin | Find quest indices and stages for yourself or a player. Example `::quest cook`. |
| `::questinfo <title-or-index>` | Admin | Check stage, quest points, start, gates and test-kit availability. |
| `::story [action]` | Admin | Check a local chapter or use `list`, `start <number>` and `next [answer]`. Use `forge` or `escort` when prompted. `skip` ends a scene. `scenes off` or `scenes on` changes cameras. With developer mode on, `go` travels to a marked stop. |
| `::allquest` | Admin | **Changes progression.** Complete quests for this character, including completion-only entries. |
| `::freequests` | Admin | Complete unfinished free quests only. |
| `::setqueststage <index> <stage>` | Admin | **Changes progression.** Set the stage found via `::quest`. Other quest flags and rewards can become inconsistent. |
| `::readyew` | Admin | Prepare the Elemental Workshop I furnace test at stage 95. |
| `::resetew` | Admin | Reset Elemental Workshop I progress and travel to the start. |
| `::anmacs` | Admin | Start the Anma cutscene test. |
| `::completediaries` | Admin | Mark all achievement diaries complete. |
| `::cleardiary` | Admin | **Reset** all achievement diary progress. |
| `::setplaqueread <true/false>` | Admin | Set whether the Stronghold of Player Safety plaques have been read. |
| `::setplayerstrong <0-4>` | Admin | Set Stronghold of Player Safety test progress. |

### Quest testing

Use `::devmode on` first for the commands below. Turn it off when finished.

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::questdebug` | Admin | Toggle quest-stage and event tracing. |
| `::queststart <title-or-index>` | Admin | Travel near the mapped starting NPC if one is available. |
| `::questitems <title-or-index>` | Admin | Receive missing test materials if a kit exists and you have room. |
| `::questreset <title-or-index> [confirm]` | Admin | Preview an unfinished quest reset. Add `confirm` to reset its stage only. Quest-specific flags remain. |
| `::savepoint` | Admin | Remember quest stages for this session only. Inventory and rewards are excluded. |
| `::restorepoint [confirm]` | Admin | Preview changed stages. Add `confirm` to restore them. Changes involving completion require an offline backup. |

## Character and combat

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::appearance` | Admin | Open the character appearance editor. |
| `::makeover` | Mod | Open the makeover interface. |
| `::allemotes`, `::unlockemotes` | Admin | Unlock all emotes on this character. |
| `::allmusic` | Admin | Unlock all music tracks on this character. |
| `::addxp <skill> <xp> [player]` | Admin | Award XP using a skill name or number. Example `::addxp fishing 500`. |
| `::setlevel <skill> <level> [player]` | Admin | Set one skill level. Example `::setlevel fishing 40`. |
| `::max [player]` | Admin | Set all skills to level 99 for yourself or the named player. |
| `::noobme [player]` | Admin | **Reset skills** to starting levels. With no name this affects your character. |
| `::spellbook <0-2>` | Admin | Choose Modern (0), Ancient (1) or Lunar (2) spells. |
| `::god` | Admin | Toggle protection against damage. |
| `::1hit` | Admin | Toggle one-hit kills. |
| `::allowaggro [true/false]` | Admin | Toggle or explicitly set whether aggressive NPCs attack an administrator. |
| `::infinitespecial [true/false]` | Admin | Toggle or set unlimited special attack energy. |
| `::infinitespecialmove [true/false]` | Admin | Toggle or set unlimited familiar special move points. |
| `::calcaccuracy <npc-id>` | Player | Estimate your current chance of hitting that NPC. |
| `::calcdefence <npc-id>` | Player | Calculate melee, ranged and magic defence values against that NPC. |
| `::calcmaxhit` | Player | Check your current maximum hit. |
| `::invis` | Admin | Toggle your character’s visibility to others. |
| `::pnpc <npc-id>` | Mod | Change your character’s appearance to an NPC. |
| `::mrboneswildride <player>` | Admin | Toggle a novelty minecart ride effect for that player. |
| `::barrage <radius>` | Admin | Cast a weak nonlethal barrage on nearby players. Maximum radius 50. |
| `::poison <player> <damage>` | Admin | Apply poison with the indicated initial damage. **Can cause death.** |
| `::killme` | Admin | **Kills your character.** Use only with a disposable save. |
| `::forcegravedeath` | Admin | **Kills your character** to test grave creation and item recovery. |

## Items and economy

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::bank` | Admin | Open your bank. |
| `::pouch` | Player | Open deposits, withdrawals, auto-deposit and money pouch history. |
| `::gp16` | Player | Client-facing pouch inspection request. For normal transactions use `::pouch`. |
| `::claimcoins` | Player | Claim deferred coin awards when there is room. |
| `::ge <mode>` | Player | Check Grand Exchange orders using `buying`, `selling`, `search`, `bots` or `botsearch`. Follow the search prompt. `::ge mute` toggles GE notices. |
| `::economy [option]` | Admin | Inspect the local economy. Try `::economy help`, `::economy 1511` or `::economy price bow string`. See additional modes below. |

### Local economy options

Use one option after `::economy`. Inspect activity with `stats`, `settings`, `ledger`, `events`, `shortage`, `offers` or `suppliers`. Look up workers with `near`, `workers <1-40>` or `find <name>`. To change settings, use `chat on`, `chat replies` or `chat off`. The `schedule`, `demand`, `cycle`, `industry`, `merchants`, `reserve` and `castle` settings take `on` or `off`. Use `games` to inspect Castle Wars and Pest Control. The old `pest` crew setting redirects to the unified population. The older `population <0-40>` option concerns economy workers. Use `::worldbots` for the world population.

### Items and shops

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::itemsearch <name>` | Player | Find item IDs by name. Example `::itemsearch tinderbox`. |
| `::item <item-id> [amount]` | Admin | Spawn an item stack in your inventory. Example `::item 1511 5` adds five logs. |
| `::items <first-id> <last-id> [amount]` | Admin | Spawn a range of items. Keep the range small and leave free inventory slots. |
| `::giveitem <player> <item-id> [amount]` | Admin | Give the player the specified item stack. |
| `::removeitem <container> <player> <item-id> <amount>` | Admin | **Remove items.** Choose `bank`, `inventory` or `equipment`. |
| `::removeitemall <player> <item-id>` | Admin | **Remove every copy** of the item from the player. |
| `::empty` | Admin | **Delete your inventory contents.** |
| `::emptybank` | Admin | **Delete your bank contents.** |
| `::fillbank` | Admin | Fill your bank with sequential test items. |
| `::charge <slot-or-id> [flag] [value]` | Admin | Read item charges. Flag `d` reads distinct charges. `s` sets the internal count and `sd` sets distinct charges. Example `::charge ring d`. |
| `::meleegear [pvp]` | Admin | Request high-level melee equipment. Add `pvp` for the PvP set. |
| `::rangegear [pvp]` | Admin | Request high-level ranged equipment. Add `pvp` for the PvP set. |
| `::magegear [pvp]` | Admin | Request high-level magic equipment. Add `pvp` for the PvP set. |
| `::potato` | Admin | Receive the rotten potato administrator tool. Its menu can change characters and world state. |
| `::pohstorableitems [type]` | Admin | List storage types or supply one to add matching player-owned-house items to the bank. |
| `::rolldrops <npc-id> <rolls> [true/false]` | Admin | Simulate NPC loot. Adding `true` places rolled items in the bank. |
| `::bury <true/false> [message]` | Admin | **Bury your entire inventory** at your current location for treasure hunters. Use `true` to hide your name. |
| `::buryitem <item-id> <true/false> [message]` | Admin | Bury a specific item at your tile. Use `true` to hide your name. |
| `::burymessage <message>` | Admin | Hide a message on the current tile. |
| `::shop` | Player | Open the credit shop if supported by the world. |
| `::openshop <shop-id>` | Admin | Open the specified shop. |
| `::addcredits` | Admin | Grant your account 100 shop credits. |
| `::allowge <item-id>` | Admin | Allow the item to be traded on the GE. |
| `::bange <item-id>` | Admin | Block the item from GE trading. |
| `::addbotoffer <item-id> <amount>` | Admin | Create a GE bot sell offer for that item and quantity. |

## Skilling

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::farmkit` | Admin | Receive a set of farming supplies. |
| `::grow` | Admin | Advance all your planted crops by one growth stage. |
| `::diseasecrops` | Admin | Make all your crops diseased. |
| `::finishbins` | Admin | Complete active compost bins. |
| `::resetbins` | Admin | Reset your compost bins to their initial states. |
| `::brewkit <0-10>` | Admin | Request brewing supplies for the selected recipe index. |
| `::brew <0-3>` | Admin | Advance brewing. Use 0 for a natural step, 1 for a good step without maturity, 2 for a good step with maturity or 3 for a bad step. |
| `::runekit` | Admin | Receive 1,000 of each rune type. |
| `::humidifykit` | Admin | Receive supplies for testing Humidify. |
| `::petrate <0-2>` | Admin | Set pet hunger and growth to off (0), normal (1) or accelerated test mode (2). |
| `::implings` | Admin | List active implings and spawners. |
| `::instachop` | Admin | Enable the single-log tree felling test. |
| `::clearjob` | Admin | Clear your current job assignment. |
| `::setslayertask <npc-id> [count]` | Admin | Assign yourself a Slayer target and optional kill count. |
| `::setslayerpoints <points>` | Admin | Replace your Slayer points total. |
| `::finishtask` | Admin | Spawn a finisher NPC for completing the current Slayer task. |

## Client and plugins

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::lwstatus` | Client | Show frame, entity and heap summaries. |
| `::lwdiag` | Client | Write a local report to `livingworld-client-diagnostics.txt`. Review it before sharing. |
| `::lwoverlay` | Client | Toggle the local diagnostics overlay. |
| `::lwxp` | Client | Show observed session XP and XP per hour. |
| `::lwmap` | Client | Report world-map coverage. |
| `::lwserverstatus` | Client | Read the local server status summary when available. |
| `::lwprice <item-id>` | Client | Look up one unit’s price in the local feed. Example `::lwprice 1511`. |
| `::lwpricesreload` | Client | Reload the local item price feed. |
| `::playedtime` | Plugin | Show elapsed play time with LoginTimer. |
| `::systime` | Plugin | Show the system clock with LoginTimer. |
| `::notime` | Plugin | Hide the LoginTimer display. |
| `::mmdebug` | Plugin | Toggle MiniMenuQOL menu debugging. |
| `::cameradebug` | Plugin | Toggle BasicInputQOL camera diagnostics. Requires client JMod privileges. |
| `::mousedebug` | Plugin | Toggle BasicInputQOL mouse diagnostics. Requires client JMod privileges. |
| `::fpson`, `::fpsoff` | Client | Show or hide the FPS overlay, respectively. |
| `::fps <number>` | Client | Request a frame-rate target where supported. The normal client mode may ignore this. |
| `::wm0`, `::wm1`, `::wm2`, `::wm3` | Client | Request standard detail, fixed HD, resizable HD or fullscreen HD, respectively. Fullscreen requests 1024 × 768 and depends on the display. |
| `::setparticles <level>` | Client | Save the particle setting. Use 0, 1 or 2. |
| `::tween` | Client | Toggle forced animation interpolation. |
| `::shiftclick` | Client | Toggle the legacy Shift-click option. |
| `::reloadplugins` | Client | Reload installed client plugins during the session. |
| `::gc` | Client | Request client garbage collection and display memory use. May cause a pause. |
| `::mm` | Client | Run the client memory cleanup and comparison test. |
| `::pcachesize` | Client | Show the client cache size counter. |
| `::cardmem` | Client | Print HD graphics memory counters to the client console. |
| `::rect_debug <level>` | Client | Set the rectangle debug display level. Use 0 to clear. |
| `::qa_op_test` | Client | Enable the client’s QA menu-operation test for this session. |
| `::replacecanvas` | Client | Request a fresh display canvas. |
| `::rebuild` | Client | Request a rebuild of the client scene. |
| `::clientdrop` | Client | **Disconnect test.** Drop the current game connection. |
| `::clientjs5drop`, `::serverjs5drop` | Client | **Disconnect tests.** Quit or drop the cache connection, respectively. Loading may stop. |
| `::breakcon` | Client | **Disconnect test.** Interrupt client networking. |
| `::errortest` | Client | **Crash test.** Deliberately raise a client exception. Use only in a disposable session. |

## World administration

**Use only on a world you administer.** Many moderation and account actions depend on server services that are absent in normal offline play.

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::announce <message>` | Admin | Send a News message to the world. |
| `::kick <player>` | Mod | Disconnect the named player. |
| `::jail <seconds> <player>` | Mod | Move the player to the Varrock jail cells for the given period. |
| `::mute <player> <duration>` | Mod | Mute a player. Append `s`, `m`, `h` or `d` to a number for seconds, minutes, hours or days. |
| `::ban <player> <duration>` | Admin | Ban that account. Durations use the same units as mute. |
| `::ipban <address> <duration>` | Admin | Block a network address for that duration. Can also block other people sharing it. |
| `::makeadmin [player]` | Admin | Grant permanent admin rights to the target or yourself if omitted. |
| `::dropadmin` | Admin | **Permanently remove your own administrator rights.** You may lose access to management commands. |
| `::resetpassword` | Player | Start the in-game password dialogue where accounts support it. The dialogue ignores letter case. |
| `::setpasswordother <player> <new-value>` | Admin | Change another account’s password on an authorized account server. Text can be logged. Never use a real or reused password here. The built-in usage label gives the wrong command name. |
| `::modcr <player> <amount>` | Mod | Adjust that player’s credit balance. |
| `::csvmodcr <filename>` | Admin | Apply bulk credits from a prepared CSV in the server data directory. Review the file before running. |
| `::permadeath [player]` | Admin | **Erases the target character’s save. Omitting the name wipes your own save.** No ordinary undo. |
| `::update [seconds]` | Admin | Schedule the server update countdown. This does not download a launcher release. |
| `::cancelupdate` | Admin | Cancel an active server update countdown. |
| `::shutdown` | Admin | **Immediately terminate the server process.** Use normal launcher shutdown to protect saves during ordinary play. |
| `::reloadjson` | Admin | Reload the server JSON configurations. |
| `::setsaveversion <version>` | Admin | **Overrides your save version.** Migration testing only. Can make a character unusable. |
| `::listrevs` | Admin | Log IDs and positions of tracked revenants. |
| `::clearrevs` | Admin | Despawn all revenants. |
| `::setrevcap <count>` | Admin | Change the revenant spawn cap. |

## Development tools

### Inspection and map overlays

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::devhelp` | Admin | List the Living World developer tools. |
| `::devmode [on/off]` | Admin | Toggle the local interaction tools or choose a setting. This does not grant account privileges. |
| `::inspect [on/off]` | Admin | Inspect the next interaction, or enable continuous inspection with `::inspect on`. |
| `::gaps` | Admin | With developer mode on, show recent interaction-handler candidates. |
| `::trace` | Admin | With developer mode and quest tracing on, show the latest recorded events. |
| `::findnpc <text-or-id>` | Admin | With developer mode on, look up NPC IDs and known locations. |
| `::finditem <text-or-id>` | Admin | With developer mode on, search item definitions. |
| `::findobject <text-or-id>` | Admin | With developer mode on, search scenery definitions. |
| `::findanim <id>` | Admin | With developer mode on, preview a known animation while idle. |
| `::findgfx <id>` | Admin | With developer mode on, preview a known graphic while idle. |
| `::getattribute [player] <key>` | Admin | Inspect a character attribute. Omit the player for your own. |
| `::setattribute [player] <key> <value>` | Admin | Replace a simple character attribute. Back up the world first. |
| `::timers` | Admin | Print timer details. |
| `::log` | Admin | Append the current coordinates to the location buffer. |
| `::logdone` | Admin | Copy the location buffer to the clipboard and clear it. |
| `::dumpappearance` | Mod | Copy your appearance and equipment as JSON to the clipboard. |
| `::drawchunks` | Admin | Visualize the current map chunk boundary. |
| `::drawregions` | Admin | Visualize the current region boundary. |
| `::drawclipping` | Admin | Visualize collision flags for the current region. |
| `::drawintersect` | Admin | Visualize a predicted intersection with an NPC. |
| `::drawroute` | Admin | Visualize the path your character takes. |

### Spawning and scenery

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::npcsearch <name>` | Player | Find NPC IDs by name, including child definitions. |
| `::npc <npc-id> [count] [true/false]` | Admin | Spawn NPCs at your tile. The final argument controls walking. Start with one. |
| `::getnpcparent <npc-id>` | Admin | Find the parent definition for a child NPC. |
| `::object <object-id> [type] [rotation]` | Admin | Spawn scenery on the current tile. If you add one optional number it is the rotation. |
| `::objectgrid <first-id> <last-id> <type> <rotation>` | Admin | Create a ten-wide grid of scenery IDs. Use only in an empty test area. |
| `::findobjs <region-id> <object-id>` | Admin | Find matching scenery locations in the given region. |
| `::getobjectvarp <object-id>` | Admin | Identify the variable controlling an object’s state. |
| `::toadzone` | Mod | Run the Chompy Bird bloated-toad creation test. |
| `::toadbomb` | Admin | Run the corresponding toad removal test. |

### Animation, sound and camera

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::anim <id>` | Admin | Play one animation on your character. |
| `::anims <first> <last> [duration]` | Admin | Preview an animation range with an optional delay between entries. |
| `::loopanim <id> <count>` | Admin | Repeat an animation a set number of times. |
| `::npcanim <id> [last-id]` | Admin | Play an animation or range on nearby NPCs. |
| `::ranim <id>` | Admin | Replace your walking and idle render animation set. |
| `::ranimreset` | Admin | Restore your default render animation set. |
| `::expression <id>` | Admin | Preview a chathead expression from this ID. |
| `::playid <music-id>` | Player | Play an installed track by its music ID. |
| `::playsong <track-id>` | Player | Play an installed track by its numeric track index. |
| `::playjingle <jingle-id>` | Player | Play an installed jingle by ID. |
| `::audio <id> [loops]` | Admin | Play a local sound effect with an optional loop count. |
| `::globalaudio <id> <radius> <player-or-location>` | Admin | Play a positional sound within up to 15 tiles. Supply a player name or three numbers for X, Y and plane. |
| `::poscam <x> <y> [height]` | Admin | Position the camera using region-local coordinates. |
| `::movcam <x> <y> [height speed]` | Admin | Move the camera toward region-local coordinates. |
| `::rotcam <x> <y> [height speed]` | Admin | Rotate the camera toward a region-local point. |
| `::shakecam <type> [jitter amplitude frequency speed]` | Admin | Test camera shake. Use type 0–4. Keep values low and use `::resetcam` to clear. |
| `::resetcam` | Admin | Reset the camera. |
| `::fmstart` | Admin | Record the current tile as the start of a forced-movement test. |
| `::fmend` | Admin | Record the current tile as the end. |
| `::fmanim <id>` | Admin | Select the forced-movement animation. |
| `::fmspeed <speed>` | Admin | Set the initial speed in client cycles between steps. |
| `::fmspeedend <speed>` | Admin | Set the ending speed for the test. |
| `::testfm` | Admin | Run the configured movement from the saved start to the end. |

### Interfaces and variables

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::models` | Admin | Open the model viewer toolkit. |
| `::iface <id>` | Admin | Open the chosen interface. |
| `::ifaces <first> <last> [duration]` | Admin | Preview a range of interfaces with an optional delay. |
| `::iftriggers <id>` | Admin | List known triggers for an interface. |
| `::listifmodels <id>` | Admin | List default interface models and child indices. |
| `::listiftext <id>` | Admin | List interface text and child indices. |
| `::testpacket` | Admin | Send the reset-interface packet to your client. |
| `::cs2 <script-id> [args]` | Admin | Run a client script with the corresponding arguments. Use only known scripts in a test world. |
| `::shopscript <object>` | Admin | Test shop script 25 with the supplied object and fixed argument 92. |
| `::struct <id>` | Admin | Log a cache struct definition. |
| `::datamap <id>` | Admin | Log a cache data map definition. |
| `::dumpstructs` | Admin | Write cache structs to `structs.txt`. |
| `::dumpdatamaps` | Admin | Write cache data maps to `datamaps.txt`. |
| `::define_varbit <id>` | Admin | Inspect a bit-field definition. |
| `::varbits <varp-id>` | Admin | List bit fields assigned to this player variable. |
| `::getvarbit <id>` | Admin | Read the current bit-field value. |
| `::setvarbit <id> <value>` | Admin | Write one bit field. |
| `::setvarbits <first> <last> <value>` | Admin | Write a range of bit fields. Use a copy of your world. |
| `::setvarc <id> <value>` | Admin | Set a client variable. |
| `::setvarp <id> <bit-offset> <value>` | Admin | Write a player variable starting at the specified bit offset. |
| `::setconfig <id> <value>` | Admin | Legacy raw player-variable write. Prefer the specific varp or varbit command. |
| `::sconfigrange <first> <end>` | Admin | **Bulk overwrite.** Set player variables to the maximum signed integer from first up to, but excluding, end. |
| `::sconfigrange0 <first> <end>` | Admin | **Bulk overwrite.** Set the same half-open range to zero. |

## Legacy tools

These commands use older administrator-only handlers. A local command setting may leave these restricted. Modern handlers take precedence for `::anim`, `::npc`, `::pnpc` and `::invis`. Use short, explicit ranges for loops. Defaults can run thousands of entries.

| Command | Access | What it does and how to use it |
| --- | --- | --- |
| `::make <kind> <format>` | Admin | Export cache definitions. Choose `item`, `object` or `npc`, then `list` or `doc`. |
| `::mapredo` | Admin | Run the fixed-area map regeneration test. Can write local map data. |
| `::findobj <id>` | Admin | Search the legacy fixed region sample for a scenery ID. |
| `::invisible`, `::seti` | Admin | Toggle player visibility. |
| `::maxkc` | Admin | Set Barrows kill progress and show tunnel information. |
| `::1hko` | Admin | Toggle the one-hit kill flag. |
| `::emote <id> [delay]` | Admin | Play the animation with an optional delay. |
| `::remote <id>`, `::render <id>` | Admin | Set the character’s render animations. |
| `::normalwalk` | Admin | Restore default movement animations. |
| `::graphics <id> [height delay]`, `::graphic <id> [height delay]`, `::gfx <id> [height delay]` | Admin | Show a graphic on your character. |
| `::visual <animation-id> <graphic-id> [height]`, `::sync <animation-id> <graphic-id> [height]` | Admin | Play an animation and graphic together. |
| `::pos_graphic <id> <x> <y> [plane height delay]`, `::pos_gfx <id> <x> <y> [plane height delay]`, `::lgfx <id> <x> <y> [plane height delay]`, `::position_gfx <id> <x> <y> [plane height delay]` | Admin | Show a graphic at map coordinates. |
| `::npcsquad <id> [width height]` | Admin | Spawn a formation of aggressive NPCs. Use small dimensions. |
| `::teleallowed` | Admin | Check whether teleporting is permitted at your location. |
| `::oib` | Admin | Open the information bars. |
| `::char` | Admin | Open the character design screen. |
| `::savenpc` | Admin | Reserved command. The handler returns immediately and saves nothing. |
| `::objwithanim <object-id> <animation-id>` | Admin | Add scenery at your location and send an animation. |
| `::objanim <x> <y> <animation-id>`, `::object_anim <x> <y> <animation-id>`, `::objectanim <x> <y> <animation-id>`, `::oa <x> <y> <animation-id>`, `::obj_anim <x> <y> <animation-id>` | Admin | Animate existing scenery at that tile on your current plane. |
| `::inter <id>`, `::interface <id>`, `::component <id>` | Admin | Open an interface by ID. |
| `::ti` | Admin | Show interface 90, child 87, via a fixed visibility test. |
| `::iconfig <interface> <child> <true/false>`, `::inter_config <interface> <child> <true/false>` | Admin | Hide the child with `true` or show it with `false`. |
| `::loop_varposition <id> [value]` | Admin | Run the old variable-position sweep on test UI state. |
| `::loop_anim_on_i <start-id>` | Admin | Cycle interface animation IDs from this number. |
| `::send_i_anim <id>` | Admin | Legacy animation test with inconsistent argument indexing. Use `::loop_anim_on_i` for previews if this fails. |
| `::loop_inter <first> [last]` | Admin | Cycle through interface IDs. |
| `::loop_iconfig <first> [last]` | Admin | Cycle through interface configuration entries. |
| `::loop_itemoni <first> [last]` | Admin | Cycle through item display entries on an interface. |
| `::config_loop <first> <end> <value>`, `::loop_config <first> <end> <value>` | Admin | Bulk set player variables from first up to, but excluding, end. |
| `::string <interface> <child> <text>` | Admin | Replace the text on a child component. |
| `::loop_string <interface> <min> <max>`, `::string_loop <interface> <min> <max>` | Admin | Label a range of interface child text fields. |
| `::loop_oa <first> [last]` | Admin | Sweep scenery animation IDs. |
| `::loop_anim <first> [last]` | Admin | Sweep player animation IDs. |
| `::loop_gfx <first> [last]` | Admin | Sweep graphic IDs. |
| `::removenpc` | Admin | Toggle the NPC removal flag. |
| `::itemoni <interface> <child> [item-id]` | Admin | Display an item model on an interface child. The default item ID is 1038. |
| `::hit <damage>` | Admin | Apply a hit to yourself. **Can kill your character.** |
| `::noclip` | Admin | Toggle the server collision test flag. The client also clears local collision flags. Reload the scene afterward because local and server movement can differ. |
| `::disabledisease` | Admin | Toggle the legacy disease prevention flag. |

## Scope and limitations

This guide lists **358 distinct command names**, including aliases, retired commands and reserved entries. The server registry has 264 names. Three older server handlers add 56, the client adds 32 and bundled plugins add six. Internal client-to-server messages such as the map and idle handshakes run automatically.

The list was checked against a separate test world and the shipped handlers. The server accepted a queued target of 50 and saved that number in the test world. The online population depends on schedules and world limits. Commands that erase data, affect accounts, interrupt connections or deliberately crash the client were identified by inspection. Their inclusion is for reference. Modified worlds and third-party plugins can behave differently.
