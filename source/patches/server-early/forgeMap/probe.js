var cache=J('core.cache.Cache').getIndexes()[5],X=J('core.game.system.config.XteaParser').Companion
var defs={},regions=[],bin=new java.io.DataOutputStream(new java.io.BufferedOutputStream(new java.io.FileOutputStream('../../cache.bin'))),ids=Java.from(SD.getDefinitions().keySet().toArray())
print('NDEFS',ids.length)
for each(var id in ids){
 var d=SD.forId(id),ch=d.getChildrenIds(),opt=d.getOptions()
 defs[id]={name:String(d.getName()||''),options:opt?Java.from(opt).map(function(a){return a?String(a).toLowerCase():''}):[],varbit:d.getVarbitID(),config:d.getConfigId(),children:ch?Java.from(ch):[],sx:d.getSizeX(),sy:d.getSizeY(),clip:d.getClipType()}
}
save('defs.json',defs);print('DEFS done')
var listed={},row
for each(row in JSON.parse(String(new java.lang.String(Files.readAllBytes(Paths.get('data/configs/xteas.json'))))).xteas)listed[+row.regionId]=true
function write(b){bin.writeInt(b?b.length:0);if(b&&b.length)bin.write(b)}
for(var x=0;x<256;x++)for(var y=0;y<256;y++){
 var k=256*x+y,m=cache.getArchiveId('m'+x+'_'+y),l=cache.getArchiveId('l'+x+'_'+y)
 if(m<0&&l<0&&!listed[k])continue
 var terrain=null,scenery=null,em='',el=''
 if(m>=0)try{terrain=cache.getCacheFile().getContainerUnpackedData(m)}catch(e){em=String(e).slice(0,65)}
 if(l>=0)try{scenery=cache.getFileData(l,0,X.getRegionXTEA(k))}catch(e){el=String(e).slice(0,65)}
 write(terrain);write(scenery)
 regions.push({region:k,m:m,l:l,listed:!!listed[k],terrain:terrain?terrain.length:0,scenery:scenery?scenery.length:0,errorM:em,errorL:el})
 if(regions.length%250===0)print('REGIONS',regions.length)
}
bin.close();save('index.json',regions);print('DONE',regions.length)

