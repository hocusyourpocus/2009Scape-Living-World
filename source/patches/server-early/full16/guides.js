const fs=require('fs'),vm=require('vm'),A=require('assert/strict')
const dest='AllInOne/',source='../econ/',rev='Review/'
const out=(f,s)=>fs.writeFileSync(dest+f,s.replace(/\r?\n/g,'\r\n'))
const read=f=>fs.readFileSync(source+f,'utf8')
const copy=(from,f)=>fs.copyFileSync(source+from,dest+f)
const stages=require('./stages16.json')
A.equal(stages.omitted.length,0)
A.equal(stages.rows.length,21)
out(rev+'VersionHistory.csv','Snapshot before named installer (final row is current),JAR entries,Changed or added entries vs original,Removed entries vs original,SHA-256\n'+stages.rows.map(r=>r.join(',')).join('\n')+'\n')
for(let f of fs.readdirSync(source+'WildFrontier8/Review')){
 if(f==='Installer.txt')continue
 A(/^[\w-]+\.(?:txt|csv|json|jsonl)$/i.test(f))
 copy('WildFrontier8/Review/'+f,rev+f)
}
for(let f of ['clan13Notes.txt','duel13Notes.txt','house13moves.txt','Quest-index.csv'])copy('WildFrontier7/Review/'+f,rev+f)
copy('WildFrontier4/Review/Farm-sites.csv',rev+'Farm-sites.csv')
copy('LivingWorldV51/ACTIVITY-NOTES.txt',rev+'ACTIVITY-NOTES.txt')
copy('Frontier/Guide/Commands.txt',rev+'Frontier.txt')
const world=read('WildFrontier4/README.txt').replace(/\r/g,'')
out(rev+'Activities.txt',`Offline activities   /   Tips from Wild Frontier IV

Use the portals and right-click menus in Play.html for the current
Duel Arena, Fist of Guthix, Stealing Creation and Clan Wars controls.
If you want the full Wilderness roster, enable Cheats in Singleplayer
and use ::wildbots 54. Check ::wildbots stats after a minute.

`+world.slice(world.indexOf('\nBounty Hunter\n')+1,world.indexOf('\nWhat the review covers')))
out(rev+'Economy.txt',`Living World   /   Getting started with the hybrid exchange

Trade through the normal Grand Exchange or a farming chest. Keep in
mind that a buy or sell offer may fill in stages or sit open. The
simulation stores market activity in the local exchange database.

The following shortcuts are optional. Use Cheats in Singleplayer
settings for admin commands.

`+read('LivingWorld/START-HERE.txt').split('FIRST THINGS TO TRY')[1].split('CHANGING THE LOAD')[0].trim()+'\n')
out(rev+'Findings.txt','ARCHIVED V8 TESTS    /    See Checks.txt for the fresh installation tests.\nThe V7 installation below describes a previous test environment only.\n\n'+read('WildFrontier8/Review/Findings.txt'))
out(rev+'Travel.txt','Living World travel and clan commands  |  Optional shortcuts\n\nTRAVEL\n'+read('LivingWorldV51/START-HERE.txt').split(/\r?\nTRAVEL\r?\n/).at(-1))
out('Construction.html',read('WildFrontier8/Construction.html').replace('<footer>','<footer><a href="Play.html">Back to player guide</a> &middot; '))
const extra=`<details open><summary>Castle Wars</summary>
<p>Turn on Cheats in Singleplayer settings for the custom bot setup. At the lobby, use the blue portal for Saradomin, red for Zamorak or green for a random side. Set each team size and the melee, ranged and magic mix, then start the game. For 25 a side, your team has room for 24 bots plus you.</p>
<p>Start in the team's spawn room. Use the barrier to go out, take the opposing flag and return to your own stand to score. Use the spawn room exit portal to get back to the lobby.</p></details>
<details><summary>Living World, trading and clans</summary>
<p>Give the server a few minutes to populate the world. The target is 500 simulated players. Extra teams may join temporarily. Use the Grand Exchange as usual. Offers depend on prices and supply, so they can stay open.</p>
<p>Try greeting a nearby bot or visit a minigame. See <a href="Review/ACTIVITY-NOTES.txt">how crews play</a> for what the bots simulate. The <a href="Review/Travel.txt">travel and clan reference</a> lists optional shortcuts.</p></details>
<details><summary>Trading, stories and other activities</summary>
<p>For ideas, see <a href="Review/Economy.txt">trading and talking to workers</a> and <a href="Review/Activities.txt">minigames, farm banking and the Wilderness</a>.</p>
<p>The eight Frontier stories are separate from the quest journal. Type <strong>::story list</strong> with Cheats enabled to see the chapters. The <a href="Review/Frontier.txt">Frontier reference</a> also covers companions, events, routes and development tools. Try commands that change items or quest progress on a separate test character.</p></details>
<details><summary>Wilderness and farming</summary>
<p>Expect player combat in the Wilderness. Take only items you can afford to lose. For safer checks, look for the bank and Grand Exchange chest near a farming patch or compost bin. Multiple nearby patches can share one of the 33 chests. <a href="Review/Farm-sites.csv">Chest coordinates by patch</a></p></details>
<details><summary>Optional test commands</summary>
<p>With Cheats turned on, use <strong>::worldbots</strong> or <strong>::economy</strong> to check the world and market. Separate equipment commands are <strong>::meleegear</strong>, <strong>::rangegear</strong> and <strong>::magegear</strong>.</p>
<p class="warn">Use <strong>::freequests</strong> only on a character where you want to complete the 18 supported free quests. It changes progress. Uninstalling the mod does not rewind a character.</p></details>
`
let html=read('WildFrontier7/Guide.html').replaceAll('Wild Frontier VII','2009Scape All-in-One').replace('&nbsp; V7','&nbsp; V8').replace('<h1>Wild Frontier</h1>','<h1>Player guide</h1>').replace('<nav>','<nav><a href="Construction.html">Construction</a>').replace('<details open><summary>Duel Arena',extra+'<details><summary>Duel Arena')
.replace('The existing house system passed purchase, building, saving, re-entry and moving tests.','For a new servant, build two bedrooms with a bed in each. Use the <a href="Construction.html">Construction guide</a> to find furniture, materials and levels.')
.replace(/<section id="testing">[\s\S]*?<\/section><footer>/,`<section id="testing"><h2>Test results</h2>
<p><a href="Review/Checks.txt">Fresh install tests</a> &middot; <a href="Review/Findings.txt">Earlier V8 tests and limits</a> &middot; <a href="Review/World216.csv">World interactions</a> &middot; <a href="Review/Quest-index.csv">Quest table</a> &middot; <a href="Review/ChangedClasses.csv">Server changes</a></p>
</section><footer>`)
out('Play.html',html)
out('README.txt',`2009Scape Singleplayer   /   All-in-One through Wild Frontier V8
Windows offline edition   /   20 December 2026

INSTALL ON A FRESH COPY

1. Keep your existing game separate. Close the client, launcher and
   local server. Use the original Windows Singleplayer build shown below.
   You can install before the first launch. No older patch is required.

2. Extract the whole ZIP into the folder containing launch.bat. With
   the usual layout, AllInOne and game are beside each other. Keep the
   Files folder inside AllInOne. Do not run the installer from the ZIP.

3. Open AllInOne and double-click Install.cmd. If a folder picker opens,
   select your fresh Singleplayer folder containing launch.bat. You can
   also drag that folder onto Install.cmd to choose it explicitly.
   Look for "Installed and verified all 31 changes through Wild Frontier V8."
   "Already present" means that copy has the complete tested server.

4. Start Singleplayer as usual. For optional admin commands and the
   Castle Wars bot setup, turn on Cheats in Singleplayer settings.
   The installer preserves your local settings and prints a reminder
   for any that differ from those tested. No in-game command is needed
   to install or activate the update.

The original launch.bat uses unquoted paths and terminates java.exe
processes on exit. Use a simple folder such as C:\\Games\\ScapeTest and
close other Java programs before using that launcher.

QUICK CHECK

Double-click Verify.cmd to check the installed server without changing
anything. Start a new character. Allow a few minutes for bots to appear.
Check the quest journal and try the Castle Wars lobby setup. For a full
game, use 24 bots plus yourself against 25. Try a Grand Exchange offer.
An offer can remain open when its price or available stock is unsuitable.

Open Play.html for activities and the searchable quest journal.
Open Construction.html for building recipes and the servant guide.
Review\\Checks.txt describes this release test. Other files in Review
include earlier results for particular features and their known limits.

BACKUPS AND UNINSTALL

The installer changes game\\server.jar and stores backups in
game\\AllInOne-backup. Keep that folder. It holds the original server
and copies of game\\data\\players and the exchange database if present.
Keep these private. Uninstall.cmd restores the original program only.
Current characters, inventory, trades and settings stay as they are.
This does not undo in-game actions. Back up the whole game separately
if you want to rewind everything. To remove this update, close the
game and local server and double-click Uninstall.cmd. You can only
restore an installation that has a verified All-in-One backup.

COMPATIBILITY

This ZIP is a patch. Supply your original Windows Singleplayer release.
The base game, player files, preloaded economy and personal settings are
excluded. An unsupported server build, damaged update or locked database
stops installation. For a busy database, close the server normally and
wait for shutdown. Keep the database and any journal files intact.

The installer checks these SHA-256 values automatically.
Original server
${stages.rows[0][4]}
Complete server through V8
${stages.rows.at(-1)[4]}
`)

