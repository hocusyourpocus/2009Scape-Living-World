const fs=require('fs'),crypto=require('crypto'),assert=require('assert')
const read=f=>fs.readFileSync(f+'.js','utf8').replace(/^\ufeff/,'')
const modules=['emotes','core','puzzles','travel','rescues','visits','box','hazards','dispatch','nativefix']
const code=modules.map(read).join('\n;\n')
assert(!/[^\x01-\x7f]/.test(code))
const base=read('base')
const js=base+'\n;(function(){var G=Java.type("core.game.world.GameWorld"),Boot=Java.extend(Java.type("core.game.system.task.Pulse"),{pulse:function(){try{'+code+'\n;print("[Encounters] Ready")}catch(e){print("[Encounters] Boot failed "+e+" "+e.stack)}return true}});G.getPulser().submit(new Boot(1))})();\n'
fs.writeFileSync('market.js',js)
fs.writeFileSync('modules17.js',code)
require('./compiler')
fs.writeFileSync('module17.json',JSON.stringify(Object.fromEntries(modules.map(k=>[k,crypto.createHash('sha256').update(read(k)).digest('hex')]))))
console.log('Event source length',code.length)

