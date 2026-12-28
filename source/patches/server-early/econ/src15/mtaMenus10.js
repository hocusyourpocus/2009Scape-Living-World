// Additional Mage Training Arena item actions. Use the server's own
// progress-hat dialogue and book UI, reading the player's saved balances.
function mtaBook10(p){
 var path='content.global.handlers.iface.',Book=J(path+'BookInterface').Companion,Line=J(path+'BookLine'),Page=J(path+'Page'),Spread=J(path+'PageSet')
 var points=p.getSavedData().getActivityData()
 function column(first,rows){
   return new Page(Java.to(rows.map(function(s,i){return new Line(s,first+i)}),path+'BookLine[]'))
 }
 var left=column(38,[
 'Telekinetic Theatre',
 'Use Telekinetic Grab to',
 'pull the statue through',
 'the maze. Stand on the',
 'side you want it to go.',
 'Points held: '+points.getPizazzPoints(0),
 '',
 'Alchemists\' Playground',
 'Search the cupboards.',
 'Alch valuable items and',
 'put coins in the coin',
 'collector before leaving.',
 'Points held: '+points.getPizazzPoints(1)])
 var right=column(53,[
 'Enchanting Chamber',
 'Collect shapes and cast',
 'enchant spells. Watch',
 'for the bonus shape and',
 'deposit the orbs.',
 'Points held: '+points.getPizazzPoints(2),
 '',
 'Creature Graveyard',
 'Gather bones and cast',
 'Bones to Bananas. Eat',
 'to keep your health up.',
 'Put fruit in the chute.',
 'Points held: '+points.getPizazzPoints(3)])
 var pages=Java.to([new Spread(Java.to([left,right],path+'Page[]'))],path+'PageSet[]')
 var cb=Java.extend(J('kotlin.jvm.functions.Function3'),{invoke:function(actor,page,button){
   Book.pageSetup(actor,27,'Mage Training Arena',pages,true)
   Book.clearModelsOnPage(actor,27)
   return java.lang.Boolean.TRUE
 }})
 Book.openBook(p,27,new cb())
}
;[6886,6887].forEach(function(id){
 listen9(id,0,'talk-to',function(p){
   if(!p.getInventory().getAmount(id))return
   p.getDialogueInterpreter().open(3096,Java.to([],'java.lang.Object[]'))
 })
})
listen9(6891,0,'read',function(p){if(p.getInventory().getAmount(6891))mtaBook10(p)})

