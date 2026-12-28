block('var Ap5=J(', 'var Crypt5=J(',script('../course21/pyramid21.js'))
key='// Direct trade for ordinary Living World bots.'
change(key,script('../rares21/rare21.js')+'\n'+key)
shop='core/game/shops/Shop.class'
shopdata=Path('../rares21/Shop21.class').read_bytes()
with zipfile.ZipFile(jar) as z:assert digest(z.read(shop))=='9E5819959B2ADB48994128F28F11991B0A5007D3660AED17078BFF05A2348C3B'
assert digest(shopdata)=='25D4C1BF21481C61A32A27B42B15BF7A37AF4749E67FDE1C915EE311868A5270'
native(shop,shopdata)
change('[[2724,3493,0],[2716,3469,0],[2715,3471,1],[2711,3471,1]]','[[2724,3493,0],[2716,3472,0],[2715,3472,0],[2714,3470,0],[2714,3470,1],[2711,3471,1]]')
block(' if(pos.getZ()!==dest[2]){',' var way=PF.find(pos,spot(dest))',""" if(i===5&&pos.getZ()===0&&pos.getY()===3472&&dest[1]===3472&&Math.abs(pos.getX()-dest[0])===1){
  var door21=RM2.getObject(0,2716,3472,25819)
  if(door21&&door21.isActive()&&door21.isRenderable()){
   J('core.game.global.action.DoorActionHandler').handleDoor(v.b,door21)
   v.delay=time+6;return
  }
 }
 if(pos.getZ()!==dest[2]){
  if(i===5&&closeTo(pos,[2714,3470,pos.getZ()],0)&&dest[0]===2714&&dest[1]===3470&&Math.abs(pos.getZ()-dest[2])===1){
   var z21=pos.getZ(),ladder21=RM2.getObject(z21,2715,3470,z21===0?25938:25939)
   if(ladder21&&ladder21.isActive()&&ladder21.isRenderable()&&!v.b.getLocks().isInteractionLocked()){
    ladder21.getInteraction().handle(v.b,ladder21.getInteraction().get(0));v.delay=time+6;return
   }
  }
 }else{
 pathBudget--""")
import re
orig=(base20/'World20.js').read_text()
def names21(src):return set(re.findall(r'function ([\w$]+)\(',src))
assert not names21(orig)-names21(s),names21(orig)-names21(s)

