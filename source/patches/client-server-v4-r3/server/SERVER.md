# Server V4 offline integration

The installer transforms 20 classes in the chosen local JAR, verifies those classes plus two unchanged economy and bank dependencies, and adds 10 classes under `lw4/server/`. It checks exact SHA-256 digests for these source classes. A signed, already patched or incompatible JAR is refused. The output must be a new file. No account migration or separate balance is created.

## World population

The world reads its own `world.enable_bots` and `world.max_adv_bots` values. Disabled or nonpositive limits prevent new artificial players. A positive limit applies to the combined artificial roster. Real players do not use that allowance. For example, enabling bots with a limit of 500 permits up to 500 artificial players. The resident controller can choose fewer according to available profiles and schedules. A changed limit does not evict actors already in play.

The local economy used to pursue a separate target of 1,800 online residents. Each source now checks available space before constructing actors. The server checks again under the roster lock before adding an artificial player. If the shooting-star or Pest Control crew would not fit, the server skips just the crew and continues the event. Legacy arrivals share a daemon timer. Integrated worlds with the unified resident controller skip competing legacy spawners. Neither the saved profiles nor the supplied `Autonomy11.js` controller and its switch are rewritten. The patch never contacts another JVM.

## Session writes

The original `IoSession.queue` and `IoSession.write` discarded the result of a one-second lock attempt. On timeout or interruption they could access a shared queue and unlock another thread’s lock. Each method now acquires the session’s own lock and releases it in a finally block. Partial writes retain the buffer position and request the same selector write interest as before. Disconnect cleanup runs after release. This applies to every connection, including cache downloads that occur before login.

## What changes in a paired session

- A real player opts in through `::lwv4hello`. Map commands sent before that point have no effect. `::lwv4map` renews a 30-second lease. `::lwv4idle` ends it. Ordinary commands still use the native command handler.
- A private game message reports `LWV4|P|gp|status|automatic` on the handshake, a delayed retry or a change. PIN and unavailable states mask the amount. An activity lock disables access. The existing `::pouch` interface and original transaction code handle all movements of GP.
- Drops with a native stack value of at least 100,000 use warning interface 94. Pet summoning stays on the normal path. Existing destroy and dissolve warnings keep their original questions. The confirmation checks actor, live window, item identity, count, charge, location and time. The queued drop checks session, locks, location and stack again on its execution tick.
- Room removal, furniture removal, pet release and familiar dismissal retain their native interface 228 question and Yes/No choices. Each approval is valid once, for up to 60 seconds, in the opening player session, location and dialogue. A replaced room, rotated room, changed decoration, different familiar or modified cargo cancels approval. The ordinary close-interface packet now invalidates both item and protected dialogue approvals, including Escape. Existing room and exit-portal protections still make the final decision. A confirmed pack animal dismissal still puts the cargo on the ground for its owner.
- High alchemy keeps the original eligibility, casting and payment rules. V4 does not add a second prompt there. The guarded actions are limited to those listed above. Other quest, shop, spell, trade and item-specific scripts retain their own checks.
- Search stays active while withdrawing and depositing. Ordinary bank opening, tab changes and closing keep their usual behaviour. A successful custom withdrawal saves its requested X amount in the character's normal saved attributes as `lw-v4-last-withdraw`. Deposits do not overwrite that value. Native controls still decide when to reuse it.
- The map uses the stock thinking gesture 857. Browsing a native store uses nod 855. Both play once at low priority and stop on interruption. The server registers the pose after movement and before the native update mask closes. Nearby players receive the transition. A player arriving while the gesture is still active receives it through the standard synchronized mask. Missing animations leave the player idle. There is no handheld map prop.
- Artificial residents receive a short visual nod only after the ordinary native shop has opened, including a shop opened and closed by one 1.4 purchase routine. A pending nod expires after one tick and the visible interval ends by the third tick after opening. Moving, leaving the spot, combat, damage, travel, death, cutscenes and existing actions take priority. The nod only updates the native animation mask. It does not touch resident clocks, action locks, purchase decisions, controller settings, banking or UI capability flags. No simulated map use is added.
- Public and overhead bot text is set before the game distributes that update to nearby players. This affects all observers on a patched server. The economy passes the complete reply to the shared chat handler. Up to 80 characters pass through unchanged. Longer text is shortened to a complete thought when possible. If that fails it uses a brief neutral response, so some details can be lost. An upstream 1.4 reply generator can still shorten its own text before this stage. Human chat, private messages, scripted NPC dialogue and system text are untouched.

## Test scope

`OfflineChecks` creates in-memory Player fixtures, uses the native BankContainer and dialogue classes, and extracts only the built-in purse handler from an identified V12.8 economy class. It supplies fixture definitions for coin stacks, varbits, animation durations, combat and Wilderness conditions. Tests deny file writes and network requests in their JVM. They never run the economy startup script, a game world or a bot process. The 62 assertions on each build are independent of the broader 67-case client checklist.

- `PopulationChecks` verifies 18 admission conditions, including disabled and zero limits, full event crews and simultaneous requests for the last slot.
- `FlowChecks` verifies 27 additional cases. These include the native pouch callbacks, repeated clicks, changing inventory, explicit bank quantity reuse, a JSON save and restore using the original attribute codecs, pose interruptions and matching forced and public chat.
- `ResidentScriptChecks` inspects the event branches and parses the reconstructed economy and skirmish scripts without starting them. It verifies 10 conditions, including the unchanged resident controller.
- `InstallerChecks` compares every unaffected entry byte for byte, checks 20 edits and 10 additions, and verifies refusal of duplicate installs, existing outputs and incompatible classes.
- `WriterChecks` makes nine checks using a memory channel and the real JS5 reference writer. Both queue and flush wait past the old timeout. The interrupted, concurrent, partial-write and failed-channel cases use no socket.
- `NativeCases` makes 109 checks on original item, packet, shop, death, save, bank, dialogue and update-mask code. See the case notes below.
- `ProtectionChecks` adds 18 checks for native combat flags, pack-animal dismissal and ground cargo, portal and garden vetoes, ordinary drops, unpaired players and a quantity change between Yes and the next tick.
- `SkillCases` exercises six checks on native catch, cook, XP and saved inventory.
- `StageReview` makes 30 assertions and reports 20 further observations. It captures native item-warning packet contexts on the original inventory listener and its companion method. It drives the actual packet processor, player tick, command parser, shop opening, initial observer and synchronized late observer. Its 100 map-to-shop cycles require 857, 855 and reset in that order. The final line must report zero gaps and zero assertion failures.
- `StageTransitions` exercises 43 additional checks including the exact 1,000/200 GP starting example, an interrupted transaction, inventory and ledger restoration together, travel and restricted activity, a repeated custom withdrawal of 14, familiar timeout, replaced dialogue, furniture cancellation and interruptions using the native player tick. Its memory-only PlayerDetails substitutes the final disk write. The original save and restore codecs run.
- `CandidateChecks` exercises the separate installer allowlist with the control, both tested enabled and disabled pairs, a re-compressed equivalent, a single-byte mutation and an invalid archive.

The Java 11 Nashorn deprecation notice during script fixtures is expected. Empty synthetic UI definitions can produce informational tab initialization messages in the death and dismissal cases. Each run checks its final success line and process exit code.

### Candidate evidence

The current evidence folder is `verified-204008`. The server matches the integrated 1.4 candidate in stage 204008 byte for byte, SHA-256 `821B7A1C1CFBEEC14C28FD4B6DA2B21D1C7DC2F5A7F4D03315B5A635CD836553`. The earlier 201832 server left the native chatbox live after Escape and attempted to register activity masks after the update was closed. Compare the preserved `activity-next/Stage201832.log` with the new `StageReview-Latest-enabled.log`. Older files in the source directory remain historical records. The release matrix uses a clean compilation of the installer and hooks.

The seven inputs passed 338 assertions each, plus 20 positive observations per input. `Matrix.log` records 2,366 formal assertions across those seven inputs. `Candidates.log` records eight independent acceptance checks. `Assessment.md` records remaining client and live-world observations. The separate `Prompts-v3.log` and `Prompts-v4.log` captures match all 20 decoded native widgets in groups 94 and 228. This compares interface metadata, including button text, fonts, bounds and colors.

### Case notes

These fixtures run in separate offline JVMs. They use synthetic actors, item and NPC definitions, and disposable JSON in memory. They do not boot a game, change a disk save, run the 1.4 controller or initiate a socket connection. Native option texts, option order and component IDs are preserved. An in-memory observer and software raster cannot verify a physical display, network timing, a real player login, a populated housing region rebuild or a live camera.

| Cases | Evidence from the enabled integrated 1.4 input |
| --- | --- |
| A04, F07, F09 | `Wire-raw.log` and `Wire-v4.log` use the original and patched local `sendLine` functions, native 530 public and forced masks and a memory observer. The V3 and V4 clients supply their own WordPack decoder, chat history and local font. The original helper took 78 characters before the masks. The 113-character sentence became 78 characters at 424 pixels, and 100 Ws became 78 at 702 pixels. V4 delivered a complete 21-character sentence and a 38-character fallback. A human’s 100 Ws remained intact. Eight alternating human and bot lines plus a warning retained their order. The V4 software raster kept eight captions apart across 99 changes in projected screen position at 390 and 512 pixels. |
| C01 | `Skills-Latest-enabled.log` restores an experienced character, catches a shrimp with a net using `FishingPulse.reward`, and cooks it using `StandardCookingPulse.start`. Native skill and core-data JSON codecs restored inventory at each stage. Fishing rose from 1,154 to 1,164. Cooking rose from 273,742 to 273,772. `XpBridge.log` feeds each snapshot twice to the actual V4 tracker in memory. Session gains are 0, 10, 40 and 40 after restoration. A new session returns to zero gain. The fixture uses a fishing spot, nearby range and the native reward roll. It skips world navigation and UI input. |
| D03 | `Native-Latest-enabled.log` tests three native purchases for 5, 6 and 6 GP while toggling automatic collection off and back on. It checks income destination, payment, final owner messages and the preference after a save round-trip. |
| D04 | `Protection-Latest-enabled.log` applies `CombatPulse.setCombatFlags` and checks the ordinary combat timer. `Native-Latest-enabled.log` covers both transfer directions under trade, PIN and Wilderness restrictions. At (3100, 3670) a skulled fixture lost 100 loose GP and kept 900 protected GP, including the same history, through `DeathTask.getContainers` and `DeathTask.stop`. Applying the native respawn destination (3222, 3218) restored access. |
| D05 | Maximum balance, overflow, full inventory, repeated presses and an interrupted withdrawal use the original purse script. Native save attributes load into a fresh actor with the confirmed balance and matching ledger. |
| D06–D08 | Real `PacketProcessor` and `ScriptProcessor` paths exercise ordinary and high-value drops, destroy and dissolve, No, close, logout, slot replacement, quantity, charge, Yes and replay. Original high alchemy rejects coins and credits 600 GP for a qualifying test item. Familiar and construction tests use the native option dialogues. These check original targets, replacements, a changed decoration, changed cargo, single-use approval, and protected last portal and garden. They do not rebuild a populated house. |
| D09–D12 | Native bank tests preserve the active tab, transfer a custom seven, repeat it on another stack and change it to four. They exercise deposits, noted items, one free slot, a full inventory, exhausted stock, oversized requests, shifted slots, owner persistence, another character and a PIN lock during input. Search query text and scroll position are client-side. |
| F01–F03 | A legacy observer receives the stock mask bytes for animations 857 and 855, the reset ID −1, and no duplicate start. Walking, incoming combat, teleport, logout and a higher-priority animation interrupt correctly. A missing definition emits no gesture. This verifies bytes sent to the observer. |
| F10 | The forced and public text match. Resetting updates and restoring or switching the player produces no stale speech masks. Transport reconnection and on-screen history are separate client checks. |

## Developer reproduction

With JDK 11 on PATH, run these commands from the server patch source directory against a disposable copy in the current directory called `input.jar`. The test process exits after its assertions. Use a fresh destination each time.

```powershell
$exports = 'java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED'
javac -J-XX:ActiveProcessorCount=2 -proc:none --release 11 -cp input.jar -d hooks src/lw4/server/ServerV4.java src/lw4/server/Population.java src/lw4/server/ActionGuard.java src/lw4/server/SafeWrites.java
javac -J-XX:ActiveProcessorCount=2 -proc:none --add-exports $exports -d tool PatchServer.java PopulationPatch.java ActionPatch.java
java -XX:ActiveProcessorCount=2 -Xverify:all --add-exports $exports -cp tool PatchServer input.jar offline.jar hooks
javac -J-XX:ActiveProcessorCount=2 -proc:none --release 11 -cp offline.jar -d testing tests/lw4/server/OfflineChecks.java tests/lw4/server/FlowChecks.java tests/lw4/server/PopulationChecks.java tests/lw4/server/NativeCases.java tests/lw4/server/ProtectionChecks.java tests/lw4/server/WriterChecks.java tests/lw4/server/SkillCases.java tests/lw4/server/StageReview.java tests/lw4/server/StageTransitions.java
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.OfflineChecks
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.FlowChecks
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.PopulationChecks
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.NativeCases
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.ProtectionChecks
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.WriterChecks
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.SkillCases
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.StageReview
java -XX:ActiveProcessorCount=2 -Xverify:all -cp 'testing;offline.jar' lw4.server.StageTransitions
javac -J-XX:ActiveProcessorCount=2 -proc:none --add-exports $exports -cp tool -d testing tests/InstallerChecks.java tests/ResidentScriptChecks.java
java -XX:ActiveProcessorCount=2 -Xverify:all --add-exports $exports -cp 'tool;testing' InstallerChecks input.jar offline.jar hooks
java -XX:ActiveProcessorCount=2 -Xverify:all --add-exports $exports -cp 'tool;testing' ResidentScriptChecks input.jar offline.jar
```

For the additional in-memory observer checks, use local copies of the V3 and V4 clients, the matching 1.4 raw and patched server copies, the test `V4SkillCache` class on the QA classpath, and a disposable local cache. These checks access the cache read-only.

```powershell
javac -J-XX:ActiveProcessorCount=1 -proc:none --release 11 -cp 'testing;client-v4.jar;offline.jar;qa-classes' -d testing tests/ChatWire.java tests/XpBridge.java tests/NativePrompts.java
java -XX:ActiveProcessorCount=1 -Xverify:all '-Djava.awt.headless=true' -cp 'client-v3.jar;qa-classes;testing' rt4.NativePrompts cache > Prompts-v3.log
java -XX:ActiveProcessorCount=1 -Xverify:all '-Djava.awt.headless=true' -cp 'client-v4.jar;qa-classes;testing' rt4.NativePrompts cache > Prompts-v4.log
Compare-Object (Get-Content Prompts-v3.log) (Get-Content Prompts-v4.log)
java -XX:ActiveProcessorCount=1 -Xverify:all '-Djava.awt.headless=true' -cp 'client-v3.jar;input.jar;qa-classes;testing' rt4.ChatWire cache raw
java -XX:ActiveProcessorCount=1 -Xverify:all '-Djava.awt.headless=true' -cp 'client-v4.jar;offline.jar;qa-classes;testing' rt4.ChatWire cache v4
java -XX:ActiveProcessorCount=1 -Xverify:all '-Djava.awt.headless=true' -cp 'testing;offline.jar;client-v4.jar' rt4.XpBridge
```
