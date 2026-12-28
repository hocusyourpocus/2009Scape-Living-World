from pathlib import Path
import shutil
root=Path('econ')
def f(file):return Path(file).read_text()
def write(name,s): (root/(name+'.js')).write_text(s)
x=f('../rares21/econ/test.js')
write('clothing',x[x.index('var AI='):x.index('function instruct')]+x[x.index('var sh=T.getShopsByNpc()'):x.index('var mode=String')]+f('../rares21/econ/final21.js')+'\nload("../../econ/swords.js")\n')
x=f('../move21/econ/test.js')
for test in ['seers','action','tele','verify']:
 shutil.copyfile('../move21/econ/'+test+'.js',root/(test+'.js'))
write('mobility',x[x.index('var AI='):x.index('exit(0)')].replace("java.lang.System.getProperty('move21','base')","'full'")+'\n load("../../econ/action.js")\nif(failed)throw Error("movement")\nprint("FULL_PASS",completed)\n')
def merchant(i):return f('../shop21/econ/1_'+str(i)+'.js')
shutil.copyfile('../shop21/routes.json','routes.json')
source=f('../shop21/econ/test.js')
setup=source[source.index('var shopList='):source.index('for(var iRound=')]
setup+="""
var byKey={},routes=read('routes.json'),npcs=repo.getNpcs().iterator(),wanted={}
Object.keys(routes).forEach(function(k){var t=k.split(',');wanted[[t[0],routes[k].start[0],routes[k].start[1],t[3]].join(',')]=k})
while(npcs.hasNext()){
 var npc=npcs.next()
 if(npc&&npc.getProperties().getSpawnLocation()){
 var key=wanted[npc.getId()+','+tile(npc.getProperties().getSpawnLocation())]
 if(key)byKey[key]=npc
 }
}
var blade=byKey['551,3210,3400,0'],asst=byKey['552,3206,3400,0']
"""
setup+=merchant(1)[merchant(1).index('var PP='):].split("print('ORDER'")[0]+merchant(2).split("print('HANDLER'")[0]+merchant(3).split("print('API'")[0]+merchant(4)[merchant(4).index('function scanSwords'):].split("if(testTrade(byKey")[0]
setup+='\n'+merchant(5).split('scanAll(1200)')[0]+merchant(6)+'\n'+merchant(8)+'\n'+merchant(7).replace("print('TRADES',n.getId(),count,visited.length)","print('TRADES',n.getId(),count,visited.length);assert(count===visited.length,'trade')")+'\nprint("SELLERS_PASSED")\n'
write('swords',setup)

