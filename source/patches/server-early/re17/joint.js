const fs=require('fs'),read=f=>fs.readFileSync('../econ/'+f+'.js','utf8')
const nat=read('nat17cohort').replace('nat17same.js','joint17same.js').replace("print('NAT17 COHORT',cohort17.length)","print('NAT17 COHORT',cohort17.length);all17(100,'joint17extra',null,cohort17);")
const same=read('nat17same').replaceAll('../nat17cohort/','../joint17rows/')
fs.mkdirSync('../econ/joint17rows',{recursive:true})
fs.writeFileSync('../econ/joint17same.js',same)
fs.writeFileSync('../econ/joint17.js',"load('../simtest.js');advance(3);load('../../re17/modules17.js');load('../all17driver.js');\n"+nat)

