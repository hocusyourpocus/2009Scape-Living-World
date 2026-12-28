function emerald11(){
 var C=J('content.global.skill.crafting.gem.Gems'),e=C.EMERALD
 if(e.getExp()!==67||e.getLevel()!==27||e.getUncut().getId()!==1621||e.getGem().getId()!==1605)return
 var f=Java.from(C.class.getDeclaredFields()).filter(function(t){return t.getType()===java.lang.Double.TYPE&&!java.lang.reflect.Modifier.isStatic(t.getModifiers())})
 if(f.length!==1)return
 f[0].setAccessible(true)
 if(f[0].getDouble(e)===67)f[0].setDouble(e,67.5)
}
try{emerald11()}catch(err){print('Emerald value unchanged: '+err)}

