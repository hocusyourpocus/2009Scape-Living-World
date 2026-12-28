const {fs,read,sha,check,edit}=require('../move21/helper')
const q='core/game/node/entity/impl/WalkingQueue',sig='(II)V'
const patches=['StileShortcut$defineListeners$1','StileShortcut$defineListeners$1$1','PyramidPlunderMinigame$defineListeners$1$1'].map(name=>{
 const {r,ref,output}=edit(name,sha(read(name).b))
 let count=0
 for(let m of r.methods)if(['invoke','pulse'].includes(m.name)){
  for(let i=0;i+2<m.code.length;i++)if(m.code[i]===182&&r.show(m.code.readUInt16BE(i+1))===q+' addPath '+sig){
   ref(q,'nativeStile21',sig).copy(m.code,i+1)
   count++
  }
 }
 check(count===1,'Unexpected step count '+name);return output()
})
fs.writeFileSync('hurdles.json',JSON.stringify(patches,null,2))
