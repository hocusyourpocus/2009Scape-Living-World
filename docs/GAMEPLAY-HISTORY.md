# Gameplay and server development history

[Back to changelog](../CHANGELOG.md) · [Bug fixes and testing](TESTING-AND-KNOWN-ISSUES.md)

Reviewed through December 26, 2026. These notes summarize the historical single-player project, not a compatibility promise. Most updates were narrow, fingerprint-checked server overlays with a rollback copy, rather than full replacement distributions. For current setup instructions, see the [installation guide](INSTALLATION.md).

## 1. Early local gameplay and Castle Wars

The original development goal was an offline world that feels populated even when there is only one human player. Early work included administrative convenience commands, a Free Quests utility and local Castle Wars practice. The early Free Quests command invoked existing completion routines for eligible registered free quests; it did not install new quests or complete them merely by installing the patch. Live reward and side-effect testing was not exhaustive.

| Version or phase | Changes and problems addressed |
| --- | --- |
| Castle Practice / early V1 | Small local practice arena with artificial opponents and capture scoring. |
| Castle Wars V2 | Actual health and player attack interactions, consumable ammunition/food/runes, respawns, timed outcomes and ticket collection. This was still a simplified ground-floor game. |
| V3 | Separate protected team spawn rooms on the upper floors; broader bot patrol/defence and mapped obstacle routes, tunnels and doors. Assisted crossings were still required in places. |
| V4 | Clickable Pass barriers, actual Capture interactions and wielded flag, equipment recovery, catapult supply and targeting/reload. |
| V5 | Blue/red team portals and random green portal; configurable melee, ranged and mage bot composition; Thieving-based enemy side-door entry with a retry delay. |
| V6 | Persistent bot-only rounds while the server runs; join active match or configure new one; both teams' bots capture; scoreboard and on-screen score/time; varied equipment and standard/Ancient Magicks; bot catapult operators. Patch addressed broken leave flow and match supplies, barricades, rope/climbing, exit and flag handling reported after V5. |
| V7 | Raised the arena to 25 combatants per side, including the player; joining a running full team replaces a bot and leaving restores it without resetting the match. |

The V5 follow-up identified inventory leakage on exit, a leave portal that did not respond, failed barricade placement, a wall disappearing during rope interaction, absent/incorrect scoreboard behavior, and the need for genuine bot capture, more varied gear and finite catapult reload/supplies. Later packages addressed these systems; the owner reported improvements in navigation, starts, catapults, barriers, flag wielding/scoring and leave behavior. Historical tests were not exhaustive for every possible combination. These were local practice adaptations, not a claim of exact parity with another game's version.

## 2. Living World population, economy and activity expansion

The early Hybrid GE V1 work preceded Living World, which extended the existing offline exchange with a hybrid economy and local bot activity. Existing eligible worker state could migrate, and open orders and previous sales were retained. The first release supported up to 40 specialist workers with staggered shifts and supply roles. Supply/demand uses world and worker activity, with finite market funds and stock for ordinary production; it is not a guarantee of player-item resale. A 500-active-actor target followed, including existing crews and specialist jobs. Residents had local routes, work cycles, purchases, jobs and context-sensitive nearby replies. Early town work was economic simulation rather than each resident executing every native skill action.

Living World 500's isolated 900-tick test observed 499–500 active AI after warm-up, 2,778 completed route legs and real market activity. It checked target and crew restoration after restart and a sample of chat variations. Pest Control victory and graphical performance were not established at this stage.

| Version | Added or expanded |
| --- | --- |
| Living World V2 | Fight Pits, friendly Duel Arena, Fishing Trawler and veteran Pest Control crews; persistent roster/records, player participation and reward counters. The accelerated combined test observed 50 completed friendly bot duels, a successful trawler voyage and Pest Control rewards. |
| V3 | Blast Furnace, Warriors' Guild, Brimhaven Agility Arena, Vinesweeper, Puro-Puro and Agility Pyramid activities. |
| V4 | Barrows, Pyramid Plunder, Mage Training Arena (enchanting), Sorceress's Garden, Treasure Trails and Fight Caves crews. |
| V5 | Persistent local clan/league membership, competition/rivalries, recruitment and invitations, activity records and convenient travel controls. |
| V5.1 | Revised Fight Caves supplies, native reward counting and independent runs. A counted cape requires an actual native award. A natural complete Jad journey is still not generally certified. |

V5 and V5.1 bundled V3–V5 functionality over V2. Early routines used supplied gear, stage repositioning and simplified objective algorithms. Examples include skipping some maze or obstacle routes and reading state directly. They must not be confused with later native-action trials. See the experimental work below for the effort to replace these shortcuts.

## 3. Wild Frontier and the cumulative V8 build

Wild Frontier was a separate patch series built on the preceding local world. The project examined deep-Wilderness attacks that appeared in menus but did not execute, restricted areas, red skull behavior, inactive player challenges and Bounty Hunter craters. Actual native PvP, combat equipment/runes, combat-level rules and death/loot risk remain important.

| Version | Development changes |
| --- | --- |
| Frontier Preview / Wild Frontier V1 | Wilderness patrols, optional ambushes, native combat checks; Mage Arena, Wilderness agility, green dragons, individual beacon and low/middle Bounty Hunter activities. The red skull was traced to enhanced deep-Wilderness rules; it was not simply removed. High Bounty Hunter combat was initially excluded because it failed. |
| V2–V3 | Local Fist of Guthix and Stealing Creation practice with bots, player entry, scoring, token/point shops and selected equipment/reward effects; safe and dangerous free-for-all work and native PvP checks. Some interfaces, spell/reward effects and arena mechanics remained simplified. |
| V4 | Expanded point-and-click interactions for Castle Wars, Fist of Guthix, Stealing Creation, Clan Wars, Duel Arena, Puro-Puro, Mage Training Arena, Trouble Brewing, Barbarian Assault, Great Orb Project, Rogues' Den and selected NPC services. A practice handler is not a complete minigame implementation. |
| V5 | Roster accounting, stale session cleanup and safe activity returns, Fishing Trawler reward claiming, Fight Caves wave cleanup, Barrows loadout rotation, 18 targeted Close controls and emerald-cutting XP correction. |
| V6 | Navigation and obstacle checks, original-text local quest adaptations and offline guide for six quest entries; not the missing original quests in full. |
| V7 | Quest journal improvements, right-click player challenge flow, Clan Wars portal/interaction fixes and wider world interaction review; includes a historical 216-case test record. |
| V8 | Player-owned house construction, room/furniture/flatpack handling, estate agents, servants, portal destinations, dungeon/oubliette and trapdoor behavior, plus a searchable offline construction guide. |
| All-in-One V8 | Consolidated 31 earlier compatible changes into a fresh-copy installation workflow with rollback. Includes farm bank/exchange access infrastructure; integration QA checked 33 farm chest placements. |

A later V10.10 Bounty Hunter QA exercise separately checked all nine configured high-crater regions and native targeting/attack/exit. This does not establish that every live PvP location and reward loop works. The map and dungeon limitations remain listed in [testing status](TESTING-AND-KNOWN-ISSUES.md).

## 4. Encounters and the V10 series

| Build | Changes and fixes |
| --- | --- |
| Encounters V9 | Local random-event activities, individual participation, return paths and guides. Subsequent work improved cleanup and reward checks rather than claiming every historical event was present. |
| V10 / V10.1 Direct Trading | Point-and-click trading with residents and workers, price/quantity confirmation, personal inventory/coin checks, actual settlement, friendship pricing, stale-confirmation rejection and rounding correction. Also adjusted hybrid price pressure and certain activity reward/late-turn-in checks. |
| V10.2 Workshop | Fixed inaccessible smithing near Varrock east bank, worker positions and station reachability, Edgeville furnace turn-taking, and specific anvil/furnace interaction and quest-gate issues. |
| V10.3 and cumulative Patch 01 | Restrained shopkeeper movement, clipping-aware bot movement improvements, wearable cosmetic shop additions at Thessalia, workshops and event/emote fixes. Wrong-answer reset, duplicate event rewards, late answers, interrupted travel, Pinball cleanup and frog-token exchange were addressed. |
| V10.4 | Lumbridge farm worker/activity loop and location corrections, including the reported repeated bone-burying behavior. |
| V10.5 | Worker delivery/action routines, accessible fishing/cooking/essence/spinning/water routes, recovery from stale travel state, home teleport and Clan Wars return fixes, canoe/other travel restrictions. |
| V10.6 | House Options no longer wrongly redirects a visit because of stale Clan Wars state; house rebuild/arrival, leaving and dungeon stairs improvements. Connected dungeon rooms, challenge traps and guardians, constrained treasure reward funded by the house owner. Sales advertisements limited to the GE and customer areas of 38 banks; direct trade and ordinary chat still allowed elsewhere. |
| V10.7 | Repeatable supply of 138 basic goods via ordinary GE buy orders, with normal pricing/order constraints; Farming amulets can take players to 45 mapped working plots, respecting restrictions. |
| V10.8 | Protected money pouch with safe deposit/withdraw access from banking/equipment-related menus and supported payment handling. No new minimap icon. Balance and transaction history persist. The pouch is protected through death, including Wilderness deaths, but is locked for deposits, withdrawals and spending there; loose Wilderness coins remain subject to ordinary loss. Supported income can be deposited automatically and eligible payments can use the pouch. |
| V10.9 | A Garden supplier at each of 45 working farm plots, basic equipment and nine seeds through level 10, improving access to crop inputs; higher-level seeds are not guaranteed. |
| V10.10 | Taverley Summoning shop expanded to 40 entries, including 11 charm types and early recipe supplies; charms can stack up to 1,000,000 per supported type; safer pouch capacity and Phoenix recipe correction. Five GE-area skill merchants for Crafting, Farming, Slayer, Fishing and Mining/Smithing tools. |
| V10.10 maintenance | Specific reported items, NPC, shop, book, resource and challenge bugs; map loading repair investigation and quest availability review. See the [full issue index](TESTING-AND-KNOWN-ISSUES.md). |

Other quality-of-life work included farm bank/exchange chests, toolbelt research, wider skilling stock, wearable cosmetic rares, teleport shortcuts and equipment/administrative convenience. Only documented packaged features should be treated as implemented. The unlimited-basic-goods GE does not create unlimited demand for player sales; ordinary high-level supplies and other shop stock retain their own rules. A complete toolbelt, always-correct personal bot item valuation and globally guaranteed no-clipping movement are not certified by this history.

## 5. Quests and unlocks

The V10.10 audit recorded 71 previously implemented quest entries and 78 unavailable registered entries. An optional completion-only series was prepared to allow access to relevant local gameplay without supplying missing quest journeys.

- V1: automatically and reversibly marked the 78 unavailable keys complete; no quest rewards or points for those skipped entries.
- V2: added the 142 virtual quest points associated with skipped entries, with existing native points preserved and no repeated award on login.
- V3: additional compatibility/unlock handling and superseded the earlier completion versions. The configured maximum was 276 quest points (142 skipped + up to 134 native), not a count of quests actually played.
- Existing implemented quests were intended to keep their ordinary progression and reward handling. Some prerequisites and features have independent gates; a completion flag does not implement missing dialogue, regions, items or mechanics.

Separate development explored missing quest inventory, dialogue compatibility and a local build pipeline. An incomplete dialogue/compatibility checkpoint is not a new playable quest release. This project history contains no copied quest scripts.

## 6. Autonomous progression V11–V12.8

### V11.1–V11.6

The combined patch raised the population target from the common 500 setting to 1,800, with human slots reserved and a bounded scheduler. Individually persisted profiles retain preferences, skill/inventory observations and rewards/goal information. Residents use actual native mining, woodcutting and fishing and can bank and trade real gathered resources. Native melee, tool acquisition, local pathing, interaction history, nearby relationships, context-sensitive replies and invitations were expanded. Specialist crews were retained and tracked; this was not one independent general AI per bot, nor universal skill/quest/minigame support.

### V12 progression and identity repair

| Build | Changes |
| --- | --- |
| V12 | Expanded resident skill-priority curriculum, native XP actions and activity-interest tracking; bundled earlier quest completion and V11 dependencies for verified baselines. Early tests found a Firemaking dispatch problem and duplicate/possibly inconsistent identity observations. |
| V12.1 | Corrected false collision reports and guarded identity allocation and profile lookup, with real-server regression checks. |
| V12.2 | Native Farming foundation: crop stages, seeds, harvest, disease/dead-crop recovery, banking and stock-aware supply. |
| V12.3 | Native seedlings and trees, fruit trees, bushes and specialty plots, including native dig-up and health checks. |
| Level-99 add-on | Global news once at a genuine level-up to 99, bounded bot notification inbox, no repeated announcement on mere login or restore. |
| V12.4 | Native compost bins, farmer payments/protection, tool-leprechaun storage, persisted stock/timers and improved patch-rotation choices; includes level-99 announcements. |
| V12.5 | Farming controller for all 45 mapped patches and 61 plantable definitions, level 1–99 native XP tests, finite seed support, seed reservation, scarecrow routing and continued service checks. |
| V12.6 (Progression Preview) | Herblore, Summoning, Runecrafting, Hunter and Slayer work: recipe matrices, native inputs, travel, appropriate prerequisites, tasks/equipment/finishing actions. |
| V12.7 | Native essence mining and Abyss/altar travel, Hunter barehand butterfly eligibility and waterskins, Slayer gear/tasks/cave navigation, Construction house/rooms/furniture/save handling, scheduled registration for Puro-Puro, Pyramid Plunder and Mage Training Arena. |
| V12.8 | Further native objective integration: Vinesweeper visible-number inference, Blast Furnace per-bot state and paid ore, Treasure Trails manager and owner-only rewards, Fight Caves prayer/supply handling, Warriors' Guild recovery, Barrows tunnel/chest tests, Sorceress's Garden routes and native Agility Pyramid sale. |

V12.6–V12.8 used real underlying actions and XP checks in isolated fixtures, sometimes with deliberately accelerated progression, seeded supplies, eligible accounts and QA-only XP multipliers. This is not evidence that every bot trained naturally to 99 in every skill. V12.8 includes 8/8 combined Vinesweeper/Blast Furnace checks, 13 observed native guild kills, 65 tokens, two scheduled Garden fruit harvests and a native Pyramid sale fixture. Its Fight Caves trial reached 21 waves in one combined run and checked visible Jad cues, but not a complete natural victory. Separate Barrows chest and clue fixtures earned native rewards; the complete naturally generated journeys were not established. V12.8 verified supported V12.5, V12.6 and V12.7 upgrades plus byte-exact rollback on copies; it deferred extended 1,800-bot stability testing.

## 7. Experimental V13–V18 — not production

These development branches sought to unite separate bot systems into persistent, self-directed residents. They are documented here so the research and limitations are not lost. They are **not** a replacement for the packaged V12.8 gameplay update.

| Development stage | Research and observed progress | Remaining limits |
| --- | --- | --- |
| V13 experimental preview | Bounded local memory/relationships, grounded conversations, native buying/selling and finite market accounting; opt-in design; staged 500–1,500 population test with isolated data. | Not general purpose AI, no proof of universal cognition, complete progression or economy balance. |
| V14 unified population and spotlight | Same persistent residents selected for native activities; retirement of independent test crews; rotating proposed 48 simulated-hour activity spotlight with capped bonus rules, native barter and context-driven selection. | Native membership observed, no completed rewarded spotlight game demonstrated. Retiring legacy crews can remove previously available activities. |
| V15–V16 | Earned XP and item provenance tracking, native resource collection/training, reserve handling, skill selection and fairness, training-route graph, discovery, cooldown and native trade settlement work. Short staged 500/750/1,000/1,250/1,500 tests completed for both builds. | Same-account all-skill journeys, full activity routes, native match reward/bonus and long-term stability remain unproven. |
| V17 experimental | Native tool/bait selection, mining, woodcutting, fishing, leather/smelting routes and stalled-action recovery. Focused 100-resident test; additional native skill milestones. | The focused milestone run was close to its test heap limit; no equivalent full staged benchmark. Across distinct builds XP was observed in 19 of 24 skills, not full coverage. |
| V18 experimental | Wanted-item native purchase mode with real carried coins and escrow; settlement, confirmation and cancellation restore checks. Five targeted native checks and 404 pure-policy assertions passed. | Focused 100-resident fixture only; wider load and disconnect/reconnect trade conservation not established. |

The 30-, 90- and 365-day market experiments were abstract planning models, not actual months of native gameplay. No modeled market snapshot or test character data was imported into the player's world. The experiments did not establish a balanced economy, all 24 skills progressing from their legal start to 99, or all minigames completed with earned rewards by unified residents. Actual multi-month native history, approved migration, completed activity and reward validation, and safe graphical interaction/restart testing are required before a production release. Developer-only checkpoint archives are not installable patches.

## 8. More information

- [Client and launcher history](CLIENT-AND-LAUNCHER-HISTORY.md)
- [Bug fixes, verification and current open issues](TESTING-AND-KNOWN-ISSUES.md)
- [Latest stable release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/latest)
- [Live issue tracker](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues)

## V12.9 and Cognitive Bots 1.6

This release integrates Client V4 R3, the companion server and local resident behavior. Residents can participate in trading, social activity and minigames within a shared world population. Adjust the saved population target using [the world bot command](COMMANDS.md#set-the-world-bot-count). Use `::worldbots` to compare the target with the current population, including participants in activities.

The update adjusts long-walk time budgets, treats moving residents as busy for trading and corrects Waterbirth route selection. Combat and environmental hazards still affect residents. Long trips across White Wolf Mountain can end in death. Large populations can also increase server tick times. See [V12.9 release checks](TESTING-AND-KNOWN-ISSUES.md#v129-release-checks).
