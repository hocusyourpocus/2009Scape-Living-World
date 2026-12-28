// A log is drawn with two ends and a clickable middle. Route the middle
// through the matching native shortcut without changing skill checks.
function fixLog12(id,left,right){
 var D=J('core.cache.def.impl.SceneryDefinition'),op='walk-across',a=D.getOptionHandler(left,op),b=D.getOptionHandler(right,op)
 if(!a||!b||D.getOptionHandler(id,op)||IL6.get(id,1,op))return
 if(String(a.getClass().getName())!=='content.global.skill.agility.shortcuts.LogBalanceShortcut'||a!==b)return
 D.forId(id).getHandlers().put(new java.lang.String('option:'+op),a)
}
fixLog12(9323,9322,9324)
fixLog12(35998,35997,35999)
