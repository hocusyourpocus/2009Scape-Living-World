const fs=require('fs'),assert=require('assert/strict')
const out='Encounters/',r='Review/',e='../econ/'
const read=f=>fs.readFileSync(f,'utf8')
const text=(file,v)=>fs.writeFileSync(out+file,v.trim().replace(/\r?\n/g,'\r\n')+'\r\n')
const groups=[
['General','mime','Mime','Watch the performer, then copy four gestures. Locked emotes still work inside the challenge.','PuzzleNotes'],
['General','pinball','Pinball','Tag the indicated pillar ten times and leave through the south exit. A wrong post resets your score.','PuzzleNotes'],
['General','beekeeper','Bee Keeper','Arrange the hive from the roof down. Check the order before choosing Build.','PuzzleNotes'],
['General','molly','Evil Twin','Check Molly\x27s clothes. Use the crane to grab her matching twin. You have two attempts.','RescueNotes'],
['General','prison','Prison Pete','Pull the lever, match the balloon and hand Pete a key. Open three locks. The puzzle takes place where Pete meets you.','RescueNotes'],
['General','frog','Royal frogs','Look for the crown, break the spell and use the token on Thessalia at the Varrock clothes shop. Choose a frog mask or one of two outfits.'],
['General','jekyll','Dr Jekyll and Mr Hyde','Offer the requested clean herb for a potion, ask about the trade, or keep the doctor waiting to meet Hyde. You can calm him down or leave.'],
['General','guard','Security Guard','Pick a safe answer to a short question. A wrong choice lets you try again. No account details are required.'],
['General','hand',"Cap\x27n Hand",'Clear up the sailor\x27s mistaken identity and accept his apology for gems or coins.'],
['General','gift','Mysterious Old Man','Ask about the parcel, accept it or decline. Possible gifts include coins and gems.'],
['Prayer','grave','Gravedigger','Check each coffin\x27s contents against the symbol on a headstone. Return to Leo after all five are matched.','RescueNotes'],
['Magic','abyss','Lost and Found','Find the appendage that looks different. Pull it to go back. The timer uses recent Magic experience.','TravelNotes'],
['Woodcutting','ent','Ent','Stop chopping or work through the repair options. Personal equipment stays intact.','dispatch'],
['Mining','rock','Exploding rock','Respond to the warning before mining again. The repair choices do not damage your real pickaxe.','dispatch'],
['Fishing','bigfish','Big fish','Recover the displaced equipment, then select the correct tool.','dispatch'],
['Fishing','whirlpool','Whirlpool','Avoid the disturbed water or recover the tool through the menu.','dispatch'],
['Farming','arnav',"Cap\x27n Arnav\x27s Chest",'Use the three wheels to match the middle symbols to the labels. You can try two different combinations.','TravelNotes'],
['Farming','spade','Loose spade head','Find the missing part and choose the spade handle to put it back together.','dispatch'],
['Farming','rake','Loose rake head','Recover the loose head and select the rake handle.','dispatch'],
['Thieving','gas','Poison gas','Available near a chest after Thieving XP. Choose clear air or wait at a safe distance. This version causes no damage.'],
['Manual only','box','Strange box','Match the numbers and shapes. Up to three puzzle copies can accumulate without filling your backpack.','BoxNotes'],
['Manual only','pickhead','Flying pickaxe head','Find the missing pick head and repair the tool. This older encounter is available for practice.','dispatch']]
const log=read(e+'pkg17.log')
for(let t of ['RELEASE17 COMPLETE','TIMER17 PASS 48 52','PACK17 PASS 9720 100','EMOTE17 PASS 100 actors'])assert(log.includes(t))
assert(!/Boot failed|RUN17 ERROR/.test(log))
const counts=read(out+r+'Variation.csv').trim().replaceAll('"','').split(/\r?\n/).slice(1).map(row=>row.split(','))
assert.equal(counts.length,22);assert(groups.every(row=>counts.some(x=>x[0]===row[1])))
fs.copyFileSync(e+'emote17Results.csv',out+r+'emote17Results.csv')
const ts=read(e+'timer17.jsonl').trim().split(/\r?\n/).map(JSON.parse)
assert.equal(ts.length,100)
text(r+'Timer.csv',['Test actor,Last trained skill ID,Result,Next execution'].concat(ts.map(x=>[x.id,x.skill,x.type,x.next].join(','))).join('\n'))
text('README.txt',`2009Scape Singleplayer    /    Random Events V9
Windows offline patch    /    20 December 2026

INSTALL

1. Finish any active event. Log out and close Singleplayer and its server.
2. Extract the whole ZIP into the directory containing launch.bat. Keep
   the Files folder inside Encounters. Open Encounters and double-click
   Install.cmd. If prompted, choose the intended Singleplayer folder.
   You can also drag the desired folder onto Install.cmd.
3. Look for "Installed and verified Random Events V9." Run Verify.cmd
   at any time to check the installed version. Launch as usual.

The installer accepts the tested Windows V8 server or its original clean
release. Starting fresh also installs the combined V8 changes. The game,
players, settings and economy database are not distributed in this patch.
An unrecognized version is rejected without changing the game.

PLAY

No command is needed for normal random encounters. Continue playing and
training. A timer chooses opportunities roughly 30 to 90 minutes apart.
Restricted areas, combat, active interfaces and existing events can extend
the wait. Additional events offer a choice to help or decline. There are
about 36 seconds to accept an invitation and nine minutes for a new puzzle.

For commands, enable Cheats in Singleplayer settings. On your character
type ::allemotes or ::unlockemotes once. The unlocks save normally.
Wear a compatible skillcape to perform the Skillcape emote.

Open Encounters.html for instructions and a reference for all 22 additions.
To preview an encounter immediately, try ::randomevent mime outside combat.
Use ::randomevent for the complete key list. For an added encounter use
::randomevent resume or ::randomevent leave if you need to get back.
Preview commands grant real items and unlocks. Use a test character if
you do not want those rewards on your usual character.

BACKUP AND UNINSTALL

Keep game\\Encounters-backup. It holds your previous server, plus player
files and market data when those files existed. Keep it private. Close
Singleplayer and its server, then double-click Uninstall.cmd to restore
the exact server from before this update. On V8 this returns to V8. On
a fresh installation it restores the original game. Uninstall leaves your
current characters, emotes, inventory, trades and settings in place.
Complete or leave active events before rolling back.

GUIDES

Encounters.html          Event guide and shortcuts
Release-notes.txt        Changes, sources and limitations
Review\\Tests.txt         Results and scope of the server tests
Review\\Complete-run.csv  One row per profile and encounter
Review\\assets.csv        Local definition and model checks
`)
text('Release-notes.txt',`2009Scape Singleplayer    /    Random Events V9

EMOTES

Added ::allemotes and ::unlockemotes. Both unlock the 45 emotes defined
by this build on the current character. The command checks administrator
permissions, refreshes the emote display and does not change quest stages.
The Skillcape animation still requires a suitable equipped cape.

RANDOM EVENTS

The server automatically paused the regular event timer for administrators.
That automatic pause is removed. Existing pauses, restricted zones and
active-event checks remain. Ambient world bots keep their existing routines.
Twenty additions can be offered during normal play. Two older challenges
are available through the optional command. The 21 original server events
are retained, including the configurable Candlelight event.

${groups.map(v=>v[2]+'  /  '+v[0]+'  /  ::randomevent '+v[1]).join('\n')}

Training a qualifying skill within 250 game ticks affects which event can
appear. The timer does not roll once per individual skill action. Special
cases include chests for the gas event and recent Magic XP for Lost and
Found. Natural events and command previews are separate. The original
server event commands and minigames remain installed.

FIXES

* The Surprise Exam now rejects a leftover exit assignment from a previous
  exam. Three correct answers are required before earning another book.
* Quiz Master now resets the streak on a wrong answer. Four consecutive
  answers are required, consistent with the instructions shown to players.
* Added checks against repeated rewards and late or duplicate answers.
* Added return handling for cancelled travel and interrupted challenges.
* Improved Pinball targets and cleanup of personal hint arrows.
* Added exchange of a frog token used on Thessalia for a mask or outfit.

KNOWN LIMITS

This release adapts early 2009 mechanics to the local server. Event timing,
rewards, menus and penalties can differ from the historical game. New
challenges can be declined. Existing hostile events still carry combat
risk. Do not assume that every original event is harmless.

The stock Prison Pete room is missing usable static scenery, so his puzzle
uses the nearby balloons and the original clue panel at the player's
location. Items such as coffins, keys, loose parts and extra boxes stay in
the puzzle. Skill hazards use protected tools. The new Jekyll, captain,
frog and gas encounters use dialogue or retry choices in place of some
historical punishments. There is no hostile Hyde combat or permanent
tool damage. New rewards follow local rules. The graphics, mouse input
and every possible map position have not been checked in a desktop client.

The Strange box and flying pickaxe head are deliberately manual extras.
The flying hatchet event was retired before this era and several cached
items are labelled Picture. Older replaced or unsupported events such as
Watchman, Dr Ford and Tangle Vine were not added. This review does not
establish that every variant from every point in 2009 can be reproduced.

HISTORICAL BASIS

The target is the early 2009 build, before the changes of 25 February.
The later random-event gift-box overhaul is outside this release.
The guides below cover multiple eras. Their mechanics were compared with
the available local NPCs, items, scenery and interfaces.

2009Scape project history
https://2009scape.org/site/game_guide/about2009scape.html
Jagex update of 25 February 2009, archived by the RuneScape Wiki
https://runescape.wiki/w/Update:Random_Event_Update_and_More
Tip.It event guide and frog token reference
https://www.tip.it/runescape/pages/view/random_events.htm
https://www.tip.it/runescape/items/view/4176-frog-token
Event history and discontinued events
https://runescape.wiki/w/Random_event
https://runescape.wiki/w/Jekyll_and_Hyde
https://runescape.wiki/w/Update:Game_Improvements_(July_2007)

See Review for event-specific gameplay notes, test detail and asset checks.
`)
text(r+'Tests.txt',`Random Events V9   /   Test record

100 simulated players    43 event types    4,300 passed server scenarios

A combined run reused the same 100 distinct artificial player IDs across
all 22 additions and 21 existing events. The group included 34 melee, 33
ranged and 33 magic profiles. Complete-run.csv identifies each player
and event. Tests ran in sequence, with controlled state and inventory
resets. No character from the active game was used.

The combined run loaded the same event scripts under a test harness
to give the drivers access to puzzle state. The server used the patched
timer and Quiz Master code. Separate runs checked the packaged program
and its actual command and timer entry points.

ADDED EVENTS

2,200 completions. The drivers recorded 24,247 steps, including 4,203
wrong or invalid choices. Some tests also checked stale callbacks,
out-of-range indices and duplicate input separately. A recorded step may
be a state check, movement, reopen, packet or direct server callback.

Sixteen events had 100 different recorded interaction sequences each.
Short encounters had fewer. These are distinct sequences of actions, not
a claim that there are 100 different solutions. See Variation.csv and
Choices.csv. The other reports describe independent runs and may use
different seeds. Do not add their totals to the combined run.

EXISTING EVENTS

2,100 successful scenarios. Hostile encounters count defeat or successful
escape as appropriate. NativeTests.txt explains controlled combat damage,
placement in the Maze, supplied hunt results and other shortcuts.
NativeTests.csv contains the separate 2,100-case compiled-server rerun.

PACKAGED SERVER

A clean copy was updated with Install.cmd and started with the supplied
Java runtime. The release checks used the ordinary interface and command
handlers. All 100 test characters declined every new invitation, rejected
stale offers, exchanged frog tokens, completed the captain encounter
and left a travel event. The roster passed 9,720 assertions.

The emote run checked all 45 button IDs across 100 characters. Each actor
underwent invalid input, a repeat command, save and load, and a double
click. Permission checks included regular characters with Cheats off.

For 100 administrator test profiles, the original timer was brought due
without preselecting an event. Each received one encounter. 48 received
an added invitation and 52 saw an existing event. This is a smoke test
of dispatch. It is not a frequency estimate. Timer.csv records the run.

No visual desktop automation, real-time 90-minute wait, simultaneous
100-client load test or exhaustive map test was performed.
`)
fs.writeFileSync('guide-data.json',JSON.stringify(groups))

