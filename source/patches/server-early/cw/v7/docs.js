const fs=require('fs')
let s=fs.readFileSync('../v6/CastleWars-v6/README.txt','utf8').replaceAll('\r','')
.replace('Castle Wars V6 |','Castle Wars V7 |').replaceAll('V5','V6').replace('CastleWars-v6-backup','CastleWars-v7-backup')
.replace('six bots per team','25 bots per team')
.replace('Configure new match opens the V6 team editor.', 'Configure new match opens the team editor.')
.replace('Each side can have up\nto ten bots. Choose at least one opponent. Counts exclude your character.',`The full preset gives you
24 allies against 25 enemies. The menu reserves your own slot and counts
only bots in the role editor. Your side can have 0 to 24 bots and the other
side 1 to 25. Choose Fill team to reach that side's limit. The default
lineup is 8 melee, 8 archers and 8 mages plus you. The other team has one
extra melee fighter. Joining a running match replaces a bot on your side.
Leaving a full match restores the bot, preserving the clock and score.
The lobby visitors are separate from the 50 combatants.`)
.replace('::minibots castlewars 20  Start a fresh 20-bot game on blue.',`::minibots castlewars 50  Start a fresh 25 vs 25 game as blue.
::minibots castlewars     Same full match. Smaller even bot counts from
                          2 to 48 retain the previous command behavior.`)
fs.writeFileSync('CastleWars-v7/README.txt',s)
